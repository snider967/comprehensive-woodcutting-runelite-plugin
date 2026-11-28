package com.comprehensivewoodcutting.ui;

import com.comprehensivewoodcutting.PriceMode;
import com.comprehensivewoodcutting.data.TreeType;
import com.comprehensivewoodcutting.goals.GoalProgress;
import com.comprehensivewoodcutting.persistence.SessionRecord;
import com.comprehensivewoodcutting.tracking.Rates;
import com.comprehensivewoodcutting.tracking.Totals;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.PluginPanel;
import net.runelite.client.ui.components.ProgressBar;
import net.runelite.client.util.QuantityFormatter;

/**
 * The sidebar panel: live session, goals, and history. All methods run on the Swing thread.
 */
public class WoodcuttingPanel extends PluginPanel
{
	private static final DateTimeFormatter SESSION_DATE = DateTimeFormatter.ofPattern("MMM d, HH:mm");
	private static final Color BAR_FILL = new Color(46, 160, 67);
	private static final Color BAR_TRACK = ColorScheme.MEDIUM_GRAY_COLOR;

	private final PanelListener listener;

	private final JLabel status = new JLabel();
	private final JPanel sessionRows = section();
	private final JPanel treeRows = section();
	private final JPanel goalRows = section();
	private final JPanel lifetimeRows = section();
	private final JPanel historyRows = section();
	private final JLabel pageLabel = new JLabel("", SwingConstants.CENTER);
	private final JButton previousPage = new JButton("<");
	private final JButton nextPage = new JButton(">");

	private List<SessionRecord> history = Collections.emptyList();
	private int pageSize = 10;
	private int page;

	private List<String> shownGoalIds;
	private final List<ProgressBar> goalBars = new ArrayList<>();

	public WoodcuttingPanel(PanelListener listener)
	{
		this.listener = listener;
		setBorder(new EmptyBorder(8, 8, 8, 8));
		setLayout(new GridBagLayout());

		JLabel title = new JLabel("Comprehensive Woodcutting");
		title.setFont(FontManager.getRunescapeBoldFont());
		title.setForeground(Color.WHITE);

		status.setFont(FontManager.getRunescapeSmallFont());
		status.setForeground(ColorScheme.LIGHT_GRAY_COLOR);

		JButton reset = new JButton("Reset session");
		reset.setToolTipText("End the current session and save it to history");
		reset.addActionListener(e -> listener.resetSession());

		JButton addGoal = new JButton("Add goal");
		addGoal.addActionListener(e -> GoalDialog.show(this, listener));

		JButton export = new JButton("Export CSV");
		export.setToolTipText("Save every past session to a CSV file");
		export.addActionListener(e -> listener.exportCsv());

		previousPage.addActionListener(e -> showPage(page - 1));
		nextPage.addActionListener(e -> showPage(page + 1));
		JPanel pager = new JPanel(new BorderLayout());
		pager.add(previousPage, BorderLayout.WEST);
		pager.add(pageLabel, BorderLayout.CENTER);
		pager.add(nextPage, BorderLayout.EAST);

		GridBagConstraints c = new GridBagConstraints();
		c.fill = GridBagConstraints.HORIZONTAL;
		c.weightx = 1;
		c.gridx = 0;
		c.gridy = 0;
		c.insets = new Insets(0, 0, 6, 0);

		add(title, c);
		addRow(status, c);
		addRow(header("Current session"), c);
		addRow(sessionRows, c);
		addRow(treeRows, c);
		addRow(reset, c);
		addRow(header("Goals"), c);
		addRow(goalRows, c);
		addRow(addGoal, c);
		addRow(header("Lifetime"), c);
		addRow(lifetimeRows, c);
		addRow(header("History"), c);
		addRow(historyRows, c);
		addRow(pager, c);
		addRow(export, c);

		showPage(0);
	}

	public void update(PanelSnapshot snapshot)
	{
		status.setText(!snapshot.isLoggedIn() ? "Log in to start tracking."
			: snapshot.isSessionRunning() ? "Tracking." : "Start chopping to begin a session.");

		updateSession(snapshot);
		updateTrees(snapshot);
		updateGoals(snapshot.getGoals());
		updateLifetime(snapshot.getLifetime(), snapshot.getPriceMode());
	}

	/**
	 * @param newestFirst saved sessions, most recent first
	 */
	public void setHistory(List<SessionRecord> newestFirst, int pageSize)
	{
		this.history = newestFirst;
		this.pageSize = Math.max(1, pageSize);
		showPage(page);
	}

	private void updateSession(PanelSnapshot s)
	{
		Totals session = s.getSession();
		sessionRows.removeAll();
		sessionRows.add(row("Time", Rates.format(s.getElapsed())));
		sessionRows.add(row("Active", Rates.format(s.getActive())));
		sessionRows.add(row("XP", number(session.getXp()) + "  (" + number(s.getXpPerHour()) + "/hr)"));
		sessionRows.add(row("Logs", number(session.getTotalLogs()) + "  (" + number(s.getLogsPerHour()) + "/hr)"));
		if (s.getPriceMode() != PriceMode.HIDDEN)
		{
			sessionRows.add(row("GP", number(gp(session, s.getPriceMode())) + "  (" + number(s.getGpPerHour()) + "/hr)"));
		}
		sessionRows.add(row("Nests", nests(session)));
		if (session.getForestryEvents() > 0)
		{
			sessionRows.add(row("Forestry events", number(session.getForestryEvents())));
		}
		if (s.getNextLevel() > 0)
		{
			sessionRows.add(row("Level " + s.getNextLevel() + " in", Rates.format(s.getNextLevelEta())));
		}
		sessionRows.revalidate();
		sessionRows.repaint();
	}

	private void updateTrees(PanelSnapshot s)
	{
		Map<TreeType, Integer> logs = s.getSession().getLogs();
		treeRows.removeAll();
		treeRows.setVisible(!logs.isEmpty());
		for (Map.Entry<TreeType, Integer> entry : logs.entrySet())
		{
			long perHour = Rates.perHour(entry.getValue(), s.getRateTime());
			treeRows.add(row(entry.getKey().getDisplayName(), number(entry.getValue()) + "  (" + number(perHour) + "/hr)"));
		}
		treeRows.revalidate();
		treeRows.repaint();
	}

	private void updateGoals(List<GoalProgress> goals)
	{
		List<String> ids = new ArrayList<>();
		for (GoalProgress progress : goals)
		{
			ids.add(progress.getGoal().getId());
		}

		if (!ids.equals(shownGoalIds))
		{
			shownGoalIds = ids;
			goalRows.removeAll();
			goalBars.clear();
			if (goals.isEmpty())
			{
				goalRows.add(muted("No goals yet."));
			}
			for (GoalProgress progress : goals)
			{
				ProgressBar bar = new ProgressBar();
				bar.setMaximumValue(100);
				bar.setForeground(BAR_FILL);
				bar.setBackground(BAR_TRACK);
				bar.setPreferredSize(new Dimension(0, 16));
				goalBars.add(bar);

				JButton remove = new JButton("x");
				remove.setToolTipText("Remove goal");
				remove.setMargin(new Insets(0, 4, 0, 4));
				String id = progress.getGoal().getId();
				remove.addActionListener(e -> listener.removeGoal(id));

				JLabel name = new JLabel(progress.getGoal().describe());
				name.setFont(FontManager.getRunescapeSmallFont());

				JPanel top = new JPanel(new BorderLayout());
				top.setOpaque(false);
				top.add(name, BorderLayout.CENTER);
				top.add(remove, BorderLayout.EAST);

				JPanel goalPanel = new JPanel(new BorderLayout(0, 2));
				goalPanel.setOpaque(false);
				goalPanel.add(top, BorderLayout.NORTH);
				goalPanel.add(bar, BorderLayout.CENTER);
				goalRows.add(goalPanel);
			}
			goalRows.revalidate();
		}

		for (int i = 0; i < goals.size(); i++)
		{
			GoalProgress progress = goals.get(i);
			ProgressBar bar = goalBars.get(i);
			bar.setValue(progress.getPercent());
			bar.setLeftLabel(progress.getPercent() + "%");
			bar.setRightLabel(progress.isComplete() ? "Done!" : Rates.format(progress.getEta()));
			bar.setCenterLabel(progress.isComplete() ? "" : number(progress.getRemaining()) + " left");
		}
		goalRows.repaint();
	}

	private void updateLifetime(Totals lifetime, PriceMode priceMode)
	{
		lifetimeRows.removeAll();
		lifetimeRows.add(row("Sessions", number(lifetime.getSessions())));
		lifetimeRows.add(row("Time", Rates.format(Duration.ofMillis(lifetime.getMillis()))));
		lifetimeRows.add(row("Active", Rates.format(Duration.ofMillis(lifetime.getActiveMillis()))));
		lifetimeRows.add(row("XP", number(lifetime.getXp())));
		lifetimeRows.add(row("Logs", number(lifetime.getTotalLogs())));
		if (priceMode != PriceMode.HIDDEN)
		{
			lifetimeRows.add(row("GP", number(gp(lifetime, priceMode))));
		}
		lifetimeRows.add(row("Nests", nests(lifetime)));
		lifetimeRows.add(row("Forestry events", number(lifetime.getForestryEvents())));
		lifetimeRows.revalidate();
		lifetimeRows.repaint();
	}

	private void showPage(int requested)
	{
		int pages = Math.max(1, (history.size() + pageSize - 1) / pageSize);
		page = Math.max(0, Math.min(requested, pages - 1));

		historyRows.removeAll();
		if (history.isEmpty())
		{
			historyRows.add(muted("No saved sessions yet. Sessions save when you log out or reset."));
		}
		int from = page * pageSize;
		int to = Math.min(history.size(), from + pageSize);
		ZoneId zone = ZoneId.systemDefault();
		for (SessionRecord record : history.subList(from, to))
		{
			Duration length = Duration.ofMillis(Math.max(0, record.getEndMillis() - record.getStartMillis()));
			JPanel card = new JPanel(new GridLayout(0, 1));
			card.setOpaque(false);
			card.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, ColorScheme.MEDIUM_GRAY_COLOR));
			JLabel when = new JLabel(SESSION_DATE.format(Instant.ofEpochMilli(record.getStartMillis()).atZone(zone))
				+ "  -  " + Rates.format(length));
			when.setForeground(Color.WHITE);
			when.setFont(FontManager.getRunescapeSmallFont());
			card.add(when);
			card.add(muted(number(record.getXp()) + " XP, " + number(record.totalLogs()) + " logs, "
				+ number(record.getNests()) + " nests"));
			historyRows.add(card);
		}

		pageLabel.setText("Page " + (page + 1) + " of " + pages);
		previousPage.setEnabled(page > 0);
		nextPage.setEnabled(page < pages - 1);
		historyRows.revalidate();
		historyRows.repaint();
	}

	private void addRow(java.awt.Component component, GridBagConstraints c)
	{
		c.gridy++;
		add(component, c);
	}

	/**
	 * Nest count with a breakdown by kind, e.g. "3 (2 seed, 1 clue)".
	 */
	private static String nests(Totals totals)
	{
		StringBuilder sb = new StringBuilder(number(totals.getNests()));
		if (!totals.getNestTypes().isEmpty())
		{
			List<String> parts = new ArrayList<>();
			totals.getNestTypes().forEach((type, count) -> parts.add(count + " " + type.getLabel()));
			sb.append(" (").append(String.join(", ", parts)).append(")");
		}
		return sb.toString();
	}

	private static long gp(Totals totals, PriceMode mode)
	{
		return mode == PriceMode.HIGH_ALCH ? totals.getHaValue() : totals.getGeValue();
	}

	private static String number(long value)
	{
		return QuantityFormatter.formatNumber(value);
	}

	private static JPanel section()
	{
		JPanel panel = new JPanel(new GridLayout(0, 1, 0, 4));
		panel.setBackground(ColorScheme.DARKER_GRAY_COLOR);
		panel.setBorder(new EmptyBorder(6, 8, 6, 8));
		return panel;
	}

	private static JLabel header(String text)
	{
		JLabel label = new JLabel(text);
		label.setFont(FontManager.getRunescapeBoldFont());
		label.setForeground(ColorScheme.BRAND_ORANGE);
		return label;
	}

	private static JLabel muted(String text)
	{
		JLabel label = new JLabel("<html>" + text + "</html>");
		label.setFont(FontManager.getRunescapeSmallFont());
		label.setForeground(ColorScheme.LIGHT_GRAY_COLOR);
		return label;
	}

	private static JPanel row(String key, String value)
	{
		JPanel row = new JPanel(new BorderLayout());
		row.setOpaque(false);
		JLabel k = new JLabel(key);
		k.setFont(FontManager.getRunescapeSmallFont());
		k.setForeground(ColorScheme.LIGHT_GRAY_COLOR);
		JLabel v = new JLabel(Objects.toString(value, ""));
		v.setFont(FontManager.getRunescapeSmallFont());
		v.setForeground(Color.WHITE);
		row.add(k, BorderLayout.WEST);
		row.add(v, BorderLayout.EAST);
		return row;
	}
}

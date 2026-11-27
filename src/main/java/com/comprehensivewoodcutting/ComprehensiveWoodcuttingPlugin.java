package com.comprehensivewoodcutting;

import com.comprehensivewoodcutting.data.TreeType;
import com.comprehensivewoodcutting.data.WoodcuttingAnimations;
import com.comprehensivewoodcutting.goals.Goal;
import com.comprehensivewoodcutting.goals.GoalEvaluator;
import com.comprehensivewoodcutting.goals.GoalProgress;
import com.comprehensivewoodcutting.goals.GoalScope;
import com.comprehensivewoodcutting.goals.GoalType;
import com.comprehensivewoodcutting.persistence.CsvExporter;
import com.comprehensivewoodcutting.persistence.SessionHistoryStore;
import com.comprehensivewoodcutting.persistence.SessionRecord;
import com.comprehensivewoodcutting.tracking.ChopStateTracker;
import com.comprehensivewoodcutting.tracking.InventoryLogDiff;
import com.comprehensivewoodcutting.tracking.LogAttribution;
import com.comprehensivewoodcutting.tracking.Rates;
import com.comprehensivewoodcutting.tracking.SessionTracker;
import com.comprehensivewoodcutting.tracking.Totals;
import com.comprehensivewoodcutting.tracking.WoodcuttingSession;
import com.comprehensivewoodcutting.ui.PanelIcon;
import com.comprehensivewoodcutting.ui.PanelListener;
import com.comprehensivewoodcutting.ui.PanelSnapshot;
import com.comprehensivewoodcutting.ui.WoodcuttingPanel;
import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;
import com.google.inject.Provides;
import java.lang.reflect.Type;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ScheduledExecutorService;
import javax.inject.Inject;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.Experience;
import net.runelite.api.GameState;
import net.runelite.api.Item;
import net.runelite.api.ItemContainer;
import net.runelite.api.Player;
import net.runelite.api.Skill;
import net.runelite.api.events.ChatMessage;
import net.runelite.api.events.CommandExecuted;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.ItemContainerChanged;
import net.runelite.api.events.MenuOptionClicked;
import net.runelite.api.events.StatChanged;
import net.runelite.api.gameval.InventoryID;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.events.RuneScapeProfileChanged;
import net.runelite.client.game.ItemManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;
import net.runelite.client.util.Filepath;
import net.runelite.client.util.QuantityFormatter;
import net.runelite.client.util.Text;

@Slf4j
@PluginDescriptor(
	name = "Vivian's Comprehensive Woodcutting",
	description = "Session stats, goals, history, tree highlights, respawn timers, Forestry helper and alerts",
	tags = {"woodcutting", "wc", "forestry", "trees", "logs", "skilling"},
	internalName = "comprehensivewoodcutting"
)
public class ComprehensiveWoodcuttingPlugin extends Plugin
{
	private static final String NEST_MESSAGE = "A bird's nest falls out of the tree";
	private static final String STATS_COMMAND = "cwstats";
	private static final String RESET_COMMAND = "cwreset";
	private static final Type GOAL_LIST = new TypeToken<List<Goal>>()
	{
	}.getType();

	@Inject
	private Client client;

	@Inject
	private ClientThread clientThread;

	@Inject
	private ComprehensiveWoodcuttingConfig config;

	@Inject
	private ConfigManager configManager;

	@Inject
	private ClientToolbar clientToolbar;

	@Inject
	private ItemManager itemManager;

	@Inject
	private ScheduledExecutorService executor;

	@Inject
	private Gson gson;

	private final ChopStateTracker chopState = new ChopStateTracker();
	private final InventoryLogDiff inventoryDiff = new InventoryLogDiff();
	private final SessionTracker sessions = new SessionTracker(Clock.systemUTC());
	private final LogAttribution logAttribution = new LogAttribution();
	private final List<Goal> goals = new CopyOnWriteArrayList<>();

	private SessionHistoryStore historyStore;
	private WoodcuttingPanel panel;
	private NavigationButton navButton;

	/**
	 * The tree the player last clicked "Chop down" on, used for logs that skip the inventory.
	 */
	private TreeType currentTree;

	/**
	 * True from a world hop starting until logged in again.
	 */
	private boolean hopping;

	/**
	 * Woodcutting XP at the last StatChanged, or -1 before the first one after login.
	 */
	private int lastXp = -1;

	/**
	 * The logged-in account, or -1. Kept after logout so the finished session saves to the right file.
	 */
	private long accountHash = -1;

	/**
	 * Saved sessions for {@link #accountHash}, newest first, and their sum. Client thread only.
	 */
	private List<SessionRecord> history = new ArrayList<>();
	private Totals historyTotals = new Totals();

	@Override
	protected void startUp() throws Exception
	{
		historyStore = new SessionHistoryStore(getPluginDirectory(), gson);

		panel = new WoodcuttingPanel(new Listener());
		navButton = NavigationButton.builder()
			.tooltip("Comprehensive Woodcutting")
			.icon(PanelIcon.create())
			.priority(6)
			.panel(panel)
			.build();
		if (config.showPanel())
		{
			clientToolbar.addNavigation(navButton);
		}

		// If the plugin is turned on while logged in, take baselines and load data now
		clientThread.invoke(() ->
		{
			if (client.getGameState() == GameState.LOGGED_IN)
			{
				lastXp = client.getSkillExperience(Skill.WOODCUTTING);
				snapshotInventory(client.getItemContainer(InventoryID.INV));
				onAccountLoggedIn();
				loadGoals();
			}
		});
	}

	@Override
	protected void shutDown() throws Exception
	{
		saveSession(sessions.endSession());
		resetBaselines();
		clientToolbar.removeNavigation(navButton);
		panel = null;
		navButton = null;
		goals.clear();
		accountHash = -1;
		history = new ArrayList<>();
		historyTotals = new Totals();
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		GameState state = event.getGameState();
		log.debug("Game state: {} (hopping: {})", state, hopping);

		// Only a real logout ends the session. As a safeguard, a login screen seen during a world hop
		// (between HOPPING and the next LOGGED_IN) is not treated as a logout.
		if (state == GameState.HOPPING)
		{
			hopping = true;
		}
		else if (state == GameState.LOGGED_IN)
		{
			hopping = false;
			onAccountLoggedIn();
		}
		else if (state == GameState.LOGIN_SCREEN && !hopping)
		{
			saveSession(sessions.endSession());
			resetBaselines();
			pushSnapshot();
		}
	}

	@Subscribe
	public void onRuneScapeProfileChanged(RuneScapeProfileChanged event)
	{
		loadGoals();
	}

	@Subscribe
	public void onConfigChanged(ConfigChanged event)
	{
		if (!ComprehensiveWoodcuttingConfig.GROUP.equals(event.getGroup()))
		{
			return;
		}
		if ("showPanel".equals(event.getKey()))
		{
			if (config.showPanel())
			{
				clientToolbar.addNavigation(navButton);
			}
			else
			{
				clientToolbar.removeNavigation(navButton);
			}
		}
		else if ("historyPageSize".equals(event.getKey()))
		{
			clientThread.invoke(this::pushHistory);
		}
	}

	@Subscribe
	public void onGameTick(GameTick event)
	{
		Player player = client.getLocalPlayer();
		boolean chopping = player != null && WoodcuttingAnimations.isChopping(player.getAnimation());
		chopState.onTick(client.getTickCount(), chopping);

		Map<TreeType, Integer> logs = logAttribution.settle(chopState.isChopping(), currentTree);
		for (Map.Entry<TreeType, Integer> entry : logs.entrySet())
		{
			TreeType type = entry.getKey();
			long ge = itemManager.getItemPrice(type.getLogItemId());
			long ha = itemManager.getItemComposition(type.getLogItemId()).getHaPrice();
			sessions.recordLogs(type, entry.getValue(), ge, ha);
			debug("+" + entry.getValue() + " " + type.getDisplayName() + " logs (session total: "
				+ sessions.getCurrent().getLogs().get(type) + ")");
		}

		pushSnapshot();
	}

	@Subscribe
	public void onMenuOptionClicked(MenuOptionClicked event)
	{
		String option = event.getMenuOption();
		if (option == null || !(option.startsWith("Chop") || option.equals("Cut")))
		{
			return;
		}
		String target = Text.removeTags(event.getMenuTarget());
		currentTree = TreeType.fromTreeName(target);
		if (currentTree == null)
		{
			debug("Chopping \"" + target + "\" (not a tree the plugin knows)");
		}
	}

	@Subscribe
	public void onStatChanged(StatChanged event)
	{
		if (event.getSkill() != Skill.WOODCUTTING)
		{
			return;
		}

		int xp = event.getXp();
		if (lastXp >= 0 && xp > lastXp)
		{
			int gained = xp - lastXp;
			sessions.recordXp(gained);
			logAttribution.onXpDrop();
			debug("+" + QuantityFormatter.formatNumber(gained) + " Woodcutting XP (session total: "
				+ QuantityFormatter.formatNumber(sessions.getCurrent().getXpGained()) + ")");
		}
		lastXp = xp;
	}

	@Subscribe
	public void onItemContainerChanged(ItemContainerChanged event)
	{
		if (event.getContainerId() != InventoryID.INV)
		{
			return;
		}

		// Counted at the next game tick, and only while chopping, so withdrawing logs from the bank doesn't count
		Map<TreeType, Integer> gained = snapshotInventory(event.getItemContainer());
		for (Map.Entry<TreeType, Integer> entry : gained.entrySet())
		{
			logAttribution.onInventoryGain(entry.getKey(), entry.getValue());
		}
	}

	@Subscribe
	public void onChatMessage(ChatMessage event)
	{
		if (event.getType() != ChatMessageType.GAMEMESSAGE && event.getType() != ChatMessageType.SPAM)
		{
			return;
		}
		if (event.getMessage().contains(NEST_MESSAGE))
		{
			sessions.recordNest();
			debug("Bird's nest counted (session total: " + sessions.getCurrent().getNests() + ")");
		}
	}

	@Subscribe
	public void onCommandExecuted(CommandExecuted event)
	{
		if (STATS_COMMAND.equalsIgnoreCase(event.getCommand()))
		{
			chat(summary());
		}
		else if (RESET_COMMAND.equalsIgnoreCase(event.getCommand()))
		{
			saveSession(sessions.endSession());
			chat("Woodcutting session reset and saved to history.");
		}
	}

	// ---- Accounts, history and goals ----

	private void onAccountLoggedIn()
	{
		long hash = client.getAccountHash();
		if (hash == -1 || hash == accountHash)
		{
			return;
		}
		accountHash = hash;
		history = new ArrayList<>();
		historyTotals = new Totals();
		pushHistory();

		executor.execute(() ->
		{
			try
			{
				List<SessionRecord> loaded = historyStore.load(hash);
				clientThread.invoke(() -> applyLoadedHistory(hash, loaded));
			}
			catch (Exception e)
			{
				log.warn("Couldn't load woodcutting history", e);
			}
		});
	}

	private void applyLoadedHistory(long hash, List<SessionRecord> oldestFirst)
	{
		if (hash != accountHash)
		{
			return;
		}
		List<SessionRecord> newestFirst = new ArrayList<>(oldestFirst);
		Collections.reverse(newestFirst);
		// Keep anything saved while the file was loading
		newestFirst.addAll(0, history);
		history = newestFirst;

		Totals totals = new Totals();
		for (SessionRecord record : history)
		{
			totals = totals.plus(Totals.of(record));
		}
		historyTotals = totals;
		pushHistory();
	}

	private void saveSession(WoodcuttingSession finished)
	{
		if (finished == null || finished.getTotalLogs() == 0 && finished.getXpGained() == 0 && finished.getNests() == 0)
		{
			return;
		}
		log.debug("Saving session: {} XP, {} logs, {} nests",
			finished.getXpGained(), finished.getTotalLogs(), finished.getNests());
		if (accountHash == -1)
		{
			log.warn("Not saving woodcutting session: no account");
			return;
		}

		SessionRecord record = SessionRecord.of(finished);
		history.add(0, record);
		historyTotals = historyTotals.plus(Totals.of(record));
		pushHistory();

		long hash = accountHash;
		executor.execute(() ->
		{
			try
			{
				historyStore.append(hash, record);
			}
			catch (Exception e)
			{
				log.warn("Couldn't save woodcutting session", e);
			}
		});
	}

	private void loadGoals()
	{
		goals.clear();
		String json = configManager.getRSProfileConfiguration(ComprehensiveWoodcuttingConfig.GROUP,
			ComprehensiveWoodcuttingConfig.GOALS_KEY);
		if (json == null || json.isEmpty())
		{
			return;
		}
		try
		{
			List<Goal> loaded = gson.fromJson(json, GOAL_LIST);
			if (loaded != null)
			{
				for (Goal goal : loaded)
				{
					if (goal != null && goal.getType() != null)
					{
						goals.add(goal);
					}
				}
			}
		}
		catch (JsonParseException e)
		{
			log.warn("Couldn't read saved goals", e);
		}
	}

	private void saveGoals()
	{
		configManager.setRSProfileConfiguration(ComprehensiveWoodcuttingConfig.GROUP,
			ComprehensiveWoodcuttingConfig.GOALS_KEY, gson.toJson(new ArrayList<>(goals), GOAL_LIST));
	}

	private Totals overallTotals(Instant now)
	{
		return historyTotals.plus(Totals.of(sessions.getCurrent(), now));
	}

	// ---- Panel ----

	private void pushSnapshot()
	{
		WoodcuttingPanel target = panel;
		if (target == null)
		{
			return;
		}

		Instant now = sessions.now();
		WoodcuttingSession current = sessions.getCurrent();
		Totals session = Totals.of(current, now);
		Totals overall = overallTotals(now);
		Duration elapsed = current == null ? Duration.ZERO : current.getElapsed(now);
		PriceMode priceMode = config.priceMode();
		long xpPerHour = Rates.perHour(session.getXp(), elapsed);
		long gp = priceMode == PriceMode.HIGH_ALCH ? session.getHaValue() : session.getGeValue();

		boolean loggedIn = client.getGameState() == GameState.LOGGED_IN;
		long skillXp = loggedIn ? client.getSkillExperience(Skill.WOODCUTTING) : 0;
		int level = Experience.getLevelForXp((int) skillXp);
		int nextLevel = loggedIn && level < Experience.MAX_REAL_LEVEL ? level + 1 : 0;
		Duration nextLevelEta = nextLevel == 0 ? null
			: Rates.timeToGain(Experience.getXpForLevel(nextLevel) - skillXp, xpPerHour);

		List<GoalProgress> progress = new ArrayList<>();
		for (Goal goal : goals)
		{
			progress.add(GoalEvaluator.evaluate(goal, skillXp, session, overall, elapsed, priceMode));
		}

		PanelSnapshot snapshot = PanelSnapshot.builder()
			.loggedIn(loggedIn)
			.sessionRunning(current != null)
			.elapsed(elapsed)
			.session(session)
			.lifetime(overall)
			.xpPerHour(xpPerHour)
			.logsPerHour(Rates.perHour(session.getTotalLogs(), elapsed))
			.gpPerHour(Rates.perHour(gp, elapsed))
			.priceMode(priceMode)
			.nextLevel(nextLevel)
			.nextLevelEta(nextLevelEta)
			.goals(progress)
			.build();
		SwingUtilities.invokeLater(() -> target.update(snapshot));
	}

	private void pushHistory()
	{
		WoodcuttingPanel target = panel;
		if (target == null)
		{
			return;
		}
		List<SessionRecord> copy = new ArrayList<>(history);
		int pageSize = config.historyPageSize();
		SwingUtilities.invokeLater(() -> target.setHistory(copy, pageSize));
		pushSnapshot();
	}

	/**
	 * Panel button actions. These arrive on the Swing thread, so game state work is handed to the client thread.
	 */
	private class Listener implements PanelListener
	{
		@Override
		public void resetSession()
		{
			clientThread.invoke(() -> saveSession(sessions.endSession()));
		}

		@Override
		public void addGoal(GoalType type, GoalScope scope, TreeType tree, long target)
		{
			if (client.getGameState() != GameState.LOGGED_IN)
			{
				JOptionPane.showMessageDialog(panel, "Log in first, so the goal is saved to the right account.",
					"Add goal", JOptionPane.INFORMATION_MESSAGE);
				return;
			}
			clientThread.invoke(() ->
			{
				Goal draft = Goal.create(type, scope, tree, target, 0);
				long baseline = 0;
				if (type == GoalType.LEVEL || type == GoalType.TOTAL_XP)
				{
					baseline = client.getSkillExperience(Skill.WOODCUTTING);
				}
				else if (scope == GoalScope.ACROSS_SESSIONS)
				{
					baseline = GoalEvaluator.metric(draft, overallTotals(sessions.now()), config.priceMode());
				}
				draft.setBaseline(baseline);
				goals.add(draft);
				saveGoals();
				pushSnapshot();
			});
		}

		@Override
		public void removeGoal(String goalId)
		{
			clientThread.invoke(() ->
			{
				goals.removeIf(goal -> goalId.equals(goal.getId()));
				saveGoals();
				pushSnapshot();
			});
		}

		@Override
		public void exportCsv()
		{
			clientThread.invoke(() ->
			{
				List<SessionRecord> oldestFirst = new ArrayList<>(history);
				Collections.reverse(oldestFirst);
				SwingUtilities.invokeLater(() -> chooseAndExport(oldestFirst));
			});
		}
	}

	private void chooseAndExport(List<SessionRecord> oldestFirst)
	{
		if (oldestFirst.isEmpty())
		{
			JOptionPane.showMessageDialog(panel, "There are no saved sessions to export yet.",
				"Export CSV", JOptionPane.INFORMATION_MESSAGE);
			return;
		}

		List<Filepath> chosen = new Filepath.Chooser()
			.setIsSave()
			.setAcceptsFiles()
			.setDialogTitle("Export woodcutting history")
			.addExtensionFilter("CSV files", "csv")
			.setDefaultExtension("csv")
			.setFileName("woodcutting-history-" + LocalDate.now() + ".csv")
			.showDialog(panel);
		if (chosen == null || chosen.isEmpty())
		{
			return;
		}

		Filepath file = chosen.get(0);
		String csv = CsvExporter.toCsv(oldestFirst, ZoneId.systemDefault());
		executor.execute(() ->
		{
			String message;
			try
			{
				file.write(csv);
				message = "Exported " + oldestFirst.size() + " sessions to " + file.getFileName() + ".";
			}
			catch (Exception e)
			{
				log.warn("Couldn't export woodcutting history", e);
				message = "Couldn't write the file: " + e.getMessage();
			}
			String result = message;
			SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(panel, result, "Export CSV",
				JOptionPane.INFORMATION_MESSAGE));
		});
	}

	// ---- Helpers ----

	private Map<TreeType, Integer> snapshotInventory(ItemContainer container)
	{
		Item[] items = container == null ? new Item[0] : container.getItems();
		int[] ids = new int[items.length];
		int[] quantities = new int[items.length];
		for (int i = 0; i < items.length; i++)
		{
			ids[i] = items[i].getId();
			quantities[i] = items[i].getQuantity();
		}
		return inventoryDiff.update(ids, quantities);
	}

	private String summary()
	{
		WoodcuttingSession session = sessions.getCurrent();
		if (session == null)
		{
			return "No woodcutting session yet. Chop something!";
		}

		Duration elapsed = session.getElapsed(sessions.now());
		long xpPerHour = Rates.perHour(session.getXpGained(), elapsed);
		long logsPerHour = Rates.perHour(session.getTotalLogs(), elapsed);

		StringBuilder sb = new StringBuilder()
			.append("Session ").append(Rates.format(elapsed))
			.append(" | ").append(QuantityFormatter.formatNumber(session.getXpGained())).append(" XP (")
			.append(QuantityFormatter.formatNumber(xpPerHour)).append("/hr)")
			.append(" | ").append(session.getTotalLogs()).append(" logs (")
			.append(QuantityFormatter.formatNumber(logsPerHour)).append("/hr)")
			.append(" | ").append(session.getNests()).append(" nests");

		int xp = client.getSkillExperience(Skill.WOODCUTTING);
		int level = Experience.getLevelForXp(xp);
		if (level < Experience.MAX_REAL_LEVEL)
		{
			long remaining = Experience.getXpForLevel(level + 1) - xp;
			sb.append(" | level ").append(level + 1).append(" in ")
				.append(Rates.format(Rates.timeToGain(remaining, xpPerHour)));
		}
		return sb.toString();
	}

	private void resetBaselines()
	{
		lastXp = -1;
		currentTree = null;
		logAttribution.settle(false, null);
		inventoryDiff.reset();
		chopState.reset();
	}

	private void debug(String message)
	{
		log.debug(message);
		if (config.debugMessages())
		{
			chat(message);
		}
	}

	private void chat(String message)
	{
		client.addChatMessage(ChatMessageType.GAMEMESSAGE, "", "[CW] " + message, null);
	}

	@Provides
	ComprehensiveWoodcuttingConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(ComprehensiveWoodcuttingConfig.class);
	}
}

package com.comprehensivewoodcutting.ui;

import com.comprehensivewoodcutting.data.TreeType;
import com.comprehensivewoodcutting.goals.GoalScope;
import com.comprehensivewoodcutting.goals.GoalType;
import java.awt.Component;
import java.awt.GridLayout;
import java.util.Locale;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import net.runelite.api.Experience;

/**
 * The "Add goal" form.
 */
final class GoalDialog
{
	private GoalDialog()
	{
	}

	static void show(Component parent, PanelListener listener)
	{
		JComboBox<GoalType> type = new JComboBox<>(GoalType.values());
		JComboBox<GoalScope> scope = new JComboBox<>(GoalScope.values());
		JComboBox<TreeType> tree = new JComboBox<>(TreeType.values());
		JTextField target = new JTextField();
		JLabel targetLabel = new JLabel();

		Runnable sync = () ->
		{
			GoalType selected = (GoalType) type.getSelectedItem();
			scope.setEnabled(selected != null && selected.isScoped());
			tree.setEnabled(selected == GoalType.LOGS_OF_TYPE);
			targetLabel.setText(targetLabelFor(selected));
		};
		type.addActionListener(e -> sync.run());
		sync.run();

		JPanel form = new JPanel(new GridLayout(0, 1, 0, 4));
		form.add(new JLabel("Goal"));
		form.add(type);
		form.add(new JLabel("Counts"));
		form.add(scope);
		form.add(new JLabel("Tree"));
		form.add(tree);
		form.add(targetLabel);
		form.add(target);

		while (true)
		{
			int result = JOptionPane.showConfirmDialog(parent, form, "Add goal",
				JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
			if (result != JOptionPane.OK_OPTION)
			{
				return;
			}

			GoalType selected = (GoalType) type.getSelectedItem();
			long value = parseAmount(target.getText());
			String error = validate(selected, value);
			if (error != null)
			{
				JOptionPane.showMessageDialog(parent, error, "Add goal", JOptionPane.WARNING_MESSAGE);
				continue;
			}

			listener.addGoal(selected, (GoalScope) scope.getSelectedItem(), (TreeType) tree.getSelectedItem(), value);
			return;
		}
	}

	private static String targetLabelFor(GoalType type)
	{
		if (type == null)
		{
			return "Target";
		}
		switch (type)
		{
			case LEVEL:
				return "Target level (up to " + Experience.MAX_VIRT_LEVEL + ")";
			case TOTAL_XP:
				return "Target total XP (e.g. 13m)";
			case TIME:
				return "Minutes";
			default:
				return "Amount (e.g. 500, 25k, 1.5m)";
		}
	}

	private static String validate(GoalType type, long value)
	{
		if (type == null)
		{
			return "Pick a goal type.";
		}
		if (value <= 0)
		{
			return "Enter a number above 0.";
		}
		if (type == GoalType.LEVEL && (value < 2 || value > Experience.MAX_VIRT_LEVEL))
		{
			return "Level must be between 2 and " + Experience.MAX_VIRT_LEVEL + ".";
		}
		if (type == GoalType.TOTAL_XP && value > Experience.MAX_SKILL_XP)
		{
			return "Total XP can't be more than " + String.format("%,d", Experience.MAX_SKILL_XP) + ".";
		}
		return null;
	}

	/**
	 * Parses amounts like "500", "1,500", "25k" or "1.5m". Returns -1 if it can't.
	 */
	static long parseAmount(String text)
	{
		if (text == null)
		{
			return -1;
		}
		String s = text.trim().toLowerCase(Locale.ROOT).replace(",", "").replace("_", "");
		if (s.isEmpty())
		{
			return -1;
		}
		long multiplier = 1;
		char last = s.charAt(s.length() - 1);
		if (last == 'k' || last == 'm' || last == 'b')
		{
			multiplier = last == 'k' ? 1_000 : last == 'm' ? 1_000_000 : 1_000_000_000;
			s = s.substring(0, s.length() - 1);
		}
		try
		{
			double value = Double.parseDouble(s) * multiplier;
			return value > Long.MAX_VALUE ? -1 : Math.round(value);
		}
		catch (NumberFormatException e)
		{
			return -1;
		}
	}
}

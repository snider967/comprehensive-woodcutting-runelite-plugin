package com.comprehensivewoodcutting;

import com.comprehensivewoodcutting.ui.HighlightStyle;
import com.comprehensivewoodcutting.ui.TimerStyle;
import com.comprehensivewoodcutting.ui.TreeHighlightMode;
import java.awt.Color;
import net.runelite.client.config.Alpha;
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;
import net.runelite.client.config.Notification;
import net.runelite.client.config.Range;

@ConfigGroup(ComprehensiveWoodcuttingConfig.GROUP)
public interface ComprehensiveWoodcuttingConfig extends Config
{
	String GROUP = "comprehensivewoodcutting";

	/**
	 * Per-account (RS profile) key holding the goals as JSON. Edited from the panel, not the settings page.
	 */
	String GOALS_KEY = "goals";

	@ConfigSection(name = "Panel", description = "Sidebar panel settings", position = 0)
	String panelSection = "panel";

	@ConfigSection(name = "Alerts", description = "Notifications while woodcutting", position = 1)
	String alertsSection = "alerts";

	@ConfigSection(name = "Tree highlights", description = "Highlighting trees in the world", position = 2)
	String treesSection = "trees";

	@ConfigSection(name = "Respawn timers", description = "Timers on tree stumps", position = 3)
	String timersSection = "timers";

	@ConfigSection(name = "Forestry", description = "Forestry event helper", position = 4)
	String forestrySection = "forestry";

	@ConfigSection(name = "Debug", description = "Settings for testing the plugin", position = 99, closedByDefault = true)
	String debugSection = "debug";

	// ---- Panel ----

	@ConfigItem(keyName = "showPanel", name = "Show sidebar panel",
		description = "Add the Comprehensive Woodcutting panel to the sidebar",
		section = panelSection, position = 0)
	default boolean showPanel()
	{
		return true;
	}

	@ConfigItem(keyName = "priceMode", name = "GP value", description = "How logs are valued for GP and GP/hr",
		section = panelSection, position = 1)
	default PriceMode priceMode()
	{
		return PriceMode.GRAND_EXCHANGE;
	}

	@ConfigItem(keyName = "rateBasis", name = "Rates based on",
		description = "Whether per-hour rates and ETAs use active time (chopping and Forestry) or the whole session including breaks",
		section = panelSection, position = 3)
	default RateBasis rateBasis()
	{
		return RateBasis.ACTIVE;
	}

	@ConfigItem(keyName = "showStatsOverlay", name = "In-game stats box",
		description = "Show a small box with session time, XP/hr and logs/hr over the game view",
		section = panelSection, position = 4)
	default boolean showStatsOverlay()
	{
		return false;
	}

	@ConfigItem(keyName = "historyPageSize", name = "Sessions per history page",
		description = "How many past sessions to show at once in the panel",
		section = panelSection, position = 2)
	default int historyPageSize()
	{
		return 10;
	}

	// ---- Alerts ----

	@ConfigItem(keyName = "idleNotification", name = "Stopped chopping",
		description = "Notify when you stop chopping (tree fell, full inventory, or anything else)",
		section = alertsSection, position = 0)
	default Notification idleNotification()
	{
		return Notification.ON;
	}

	@Range(min = 0, max = 60)
	@ConfigItem(keyName = "idleDelaySeconds", name = "Stopped chopping delay",
		description = "Seconds without chopping before the alert, so walking to the next tree doesn't trigger it",
		section = alertsSection, position = 0)
	default int idleDelaySeconds()
	{
		return 3;
	}

	@ConfigItem(keyName = "inventoryFullNotification", name = "Inventory full",
		description = "Notify when your inventory fills up while chopping",
		section = alertsSection, position = 1)
	default Notification inventoryFullNotification()
	{
		return Notification.ON;
	}

	@ConfigItem(keyName = "treeDepletedNotification", name = "Tree fell",
		description = "Notify when the tree you're chopping turns into a stump",
		section = alertsSection, position = 2)
	default Notification treeDepletedNotification()
	{
		return Notification.OFF;
	}

	@ConfigItem(keyName = "nestNotification", name = "Bird's nest",
		description = "Notify when a bird's nest drops",
		section = alertsSection, position = 3)
	default Notification nestNotification()
	{
		return Notification.ON;
	}

	@ConfigItem(keyName = "clueNestNotification", name = "Clue nest",
		description = "Notify when the nest that dropped is a clue nest",
		section = alertsSection, position = 3)
	default Notification clueNestNotification()
	{
		return Notification.ON;
	}

	@ConfigItem(keyName = "levelUpNotification", name = "Level up",
		description = "Notify when you gain a Woodcutting level",
		section = alertsSection, position = 4)
	default Notification levelUpNotification()
	{
		return Notification.OFF;
	}

	@ConfigItem(keyName = "goalNotification", name = "Goal complete",
		description = "Notify when one of your goals is completed",
		section = alertsSection, position = 5)
	default Notification goalNotification()
	{
		return Notification.ON;
	}

	@ConfigItem(keyName = "forestryNotification", name = "Forestry event",
		description = "Notify when a Forestry event starts",
		section = alertsSection, position = 6)
	default Notification forestryNotification()
	{
		return Notification.ON;
	}

	// ---- Tree highlights ----

	@ConfigItem(keyName = "treeHighlightMode", name = "Highlight trees",
		description = "Which trees to highlight. Colours depend on whether your Woodcutting level (with boosts) can cut them",
		section = treesSection, position = 0)
	default TreeHighlightMode treeHighlightMode()
	{
		return TreeHighlightMode.CUTTABLE;
	}

	@ConfigItem(keyName = "highlightNormalTrees", name = "Include normal trees",
		description = "Also highlight regular, dead, evergreen and jungle trees (there are a lot of them)",
		section = treesSection, position = 1)
	default boolean highlightNormalTrees()
	{
		return false;
	}

	@ConfigItem(keyName = "highlightStyle", name = "Style", description = "How trees are highlighted",
		section = treesSection, position = 2)
	default HighlightStyle highlightStyle()
	{
		return HighlightStyle.OUTLINE;
	}

	@Alpha
	@ConfigItem(keyName = "cuttableColor", name = "Can cut colour", description = "Colour for trees you can cut",
		section = treesSection, position = 3)
	default Color cuttableColor()
	{
		return new Color(46, 204, 64, 200);
	}

	@Alpha
	@ConfigItem(keyName = "tooLowColor", name = "Level too low colour", description = "Colour for trees you can't cut yet",
		section = treesSection, position = 4)
	default Color tooLowColor()
	{
		return new Color(231, 76, 60, 200);
	}

	@Range(min = 1, max = 6)
	@ConfigItem(keyName = "outlineWidth", name = "Outline width", description = "Width of the outline style",
		section = treesSection, position = 5)
	default int outlineWidth()
	{
		return 2;
	}

	@ConfigItem(keyName = "minimapDots", name = "Minimap dots", description = "Show highlighted trees on the minimap",
		section = treesSection, position = 6)
	default boolean minimapDots()
	{
		return false;
	}

	// ---- Respawn timers ----

	@ConfigItem(keyName = "showRespawnTimers", name = "Show respawn timers",
		description = "Show when stumps will grow back. Uses the game's own respawn time, so it's exact",
		section = timersSection, position = 0)
	default boolean showRespawnTimers()
	{
		return true;
	}

	@ConfigItem(keyName = "timerStyle", name = "Style", description = "How respawn timers are shown",
		section = timersSection, position = 1)
	default TimerStyle timerStyle()
	{
		return TimerStyle.BOTH;
	}

	@Alpha
	@ConfigItem(keyName = "timerColor", name = "Timer colour", description = "Colour of the respawn timer",
		section = timersSection, position = 2)
	default Color timerColor()
	{
		return new Color(241, 196, 15, 200);
	}

	@Alpha
	@ConfigItem(keyName = "timerSoonColor", name = "Respawning soon colour",
		description = "Colour once the tree is about to grow back (last 10 seconds)",
		section = timersSection, position = 3)
	default Color timerSoonColor()
	{
		return new Color(46, 204, 64, 220);
	}

	// ---- Forestry ----

	@ConfigItem(keyName = "forestryInfoBox", name = "Event info box",
		description = "Show the current Forestry event, how long it has left, and what to do",
		section = forestrySection, position = 0)
	default boolean forestryInfoBox()
	{
		return true;
	}

	@ConfigItem(keyName = "forestryHighlights", name = "Highlight event objects",
		description = "Highlight what matters in each event: roots, traps, nests, matching bushes, the correct ritual circle and so on",
		section = forestrySection, position = 1)
	default boolean forestryHighlights()
	{
		return true;
	}

	@ConfigItem(keyName = "forestryEntHints", name = "Entling pruning hints",
		description = "Show which prune option each entling is asking for",
		section = forestrySection, position = 2)
	default boolean forestryEntHints()
	{
		return true;
	}

	@Alpha
	@ConfigItem(keyName = "forestryColor", name = "Highlight colour", description = "Colour for Forestry highlights",
		section = forestrySection, position = 3)
	default Color forestryColor()
	{
		return new Color(0, 200, 255, 200);
	}

	// ---- Debug ----

	@ConfigItem(keyName = "debugMessages", name = "Debug chat messages",
		description = "Print a [CW] chat message for each log, XP drop and nest the plugin counts",
		section = debugSection, position = 0)
	default boolean debugMessages()
	{
		return false;
	}
}

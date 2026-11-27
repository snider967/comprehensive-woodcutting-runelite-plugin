package com.comprehensivewoodcutting;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;

@ConfigGroup(ComprehensiveWoodcuttingConfig.GROUP)
public interface ComprehensiveWoodcuttingConfig extends Config
{
	String GROUP = "comprehensivewoodcutting";

	/**
	 * Per-account (RS profile) key holding the goals as JSON. Edited from the panel, not the settings page.
	 */
	String GOALS_KEY = "goals";

	@ConfigSection(
		name = "Panel",
		description = "Sidebar panel settings",
		position = 0
	)
	String panelSection = "panel";

	@ConfigSection(
		name = "Debug",
		description = "Settings for testing the plugin",
		position = 99,
		closedByDefault = true
	)
	String debugSection = "debug";

	@ConfigItem(
		keyName = "showPanel",
		name = "Show sidebar panel",
		description = "Add the Comprehensive Woodcutting panel to the sidebar",
		section = panelSection,
		position = 0
	)
	default boolean showPanel()
	{
		return true;
	}

	@ConfigItem(
		keyName = "priceMode",
		name = "GP value",
		description = "How logs are valued for GP and GP/hr",
		section = panelSection,
		position = 1
	)
	default PriceMode priceMode()
	{
		return PriceMode.GRAND_EXCHANGE;
	}

	@ConfigItem(
		keyName = "historyPageSize",
		name = "Sessions per history page",
		description = "How many past sessions to show at once in the panel",
		section = panelSection,
		position = 2
	)
	default int historyPageSize()
	{
		return 10;
	}

	@ConfigItem(
		keyName = "debugMessages",
		name = "Debug chat messages",
		description = "Print a [CW] chat message for each log, XP drop and nest the plugin counts",
		section = debugSection,
		position = 0
	)
	default boolean debugMessages()
	{
		return false;
	}
}

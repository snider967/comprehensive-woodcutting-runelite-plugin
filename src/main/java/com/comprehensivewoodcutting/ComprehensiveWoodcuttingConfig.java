package com.comprehensivewoodcutting;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;

@ConfigGroup(ComprehensiveWoodcuttingConfig.GROUP)
public interface ComprehensiveWoodcuttingConfig extends Config
{
	String GROUP = "comprehensivewoodcutting";

	@ConfigItem(
		keyName = "debugMessages",
		name = "Debug chat messages",
		description = "Print a chat message for each log, XP drop and nest the plugin counts (temporary, for testing Phase 1)"
	)
	default boolean debugMessages()
	{
		return true;
	}
}

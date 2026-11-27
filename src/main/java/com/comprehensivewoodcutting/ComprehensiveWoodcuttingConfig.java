package com.comprehensivewoodcutting;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;

@ConfigGroup(ComprehensiveWoodcuttingConfig.GROUP)
public interface ComprehensiveWoodcuttingConfig extends Config
{
	String GROUP = "comprehensivewoodcutting";

	@ConfigItem(
		keyName = "showLoginMessage",
		name = "Show login message",
		description = "Print a chat message on login confirming the plugin is loaded (temporary, for Phase 0)"
	)
	default boolean showLoginMessage()
	{
		return true;
	}
}

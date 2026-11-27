package com.comprehensivewoodcutting;

import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;

/**
 * Launches the RuneLite dev client with this plugin loaded. Run with: ./gradlew run
 */
public class ComprehensiveWoodcuttingPluginTest
{
	public static void main(String[] args) throws Exception
	{
		ExternalPluginManager.loadBuiltin(ComprehensiveWoodcuttingPlugin.class);
		RuneLite.main(args);
	}
}

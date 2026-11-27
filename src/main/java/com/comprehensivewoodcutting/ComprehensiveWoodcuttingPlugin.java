package com.comprehensivewoodcutting;

import com.google.inject.Provides;
import javax.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.events.GameStateChanged;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;

@Slf4j
@PluginDescriptor(
	name = "Vivian's Comprehensive Woodcutting",
	description = "Session stats, goals, history, tree highlights, respawn timers, Forestry helper and alerts",
	tags = {"woodcutting", "wc", "forestry", "trees", "logs", "skilling"},
	internalName = "comprehensivewoodcutting"
)
public class ComprehensiveWoodcuttingPlugin extends Plugin
{
	@Inject
	private Client client;

	@Inject
	private ComprehensiveWoodcuttingConfig config;

	@Override
	protected void startUp() throws Exception
	{
		log.debug("Comprehensive Woodcutting started");
	}

	@Override
	protected void shutDown() throws Exception
	{
		log.debug("Comprehensive Woodcutting stopped");
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		if (event.getGameState() == GameState.LOGGED_IN && config.showLoginMessage())
		{
			client.addChatMessage(ChatMessageType.GAMEMESSAGE, "",
				"Vivian's Comprehensive Woodcutting is loaded.", null);
		}
	}

	@Provides
	ComprehensiveWoodcuttingConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(ComprehensiveWoodcuttingConfig.class);
	}
}

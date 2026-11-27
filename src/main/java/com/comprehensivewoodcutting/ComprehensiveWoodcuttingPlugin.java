package com.comprehensivewoodcutting;

import com.comprehensivewoodcutting.data.TreeType;
import com.comprehensivewoodcutting.data.WoodcuttingAnimations;
import com.comprehensivewoodcutting.tracking.ChopStateTracker;
import com.comprehensivewoodcutting.tracking.InventoryLogDiff;
import com.comprehensivewoodcutting.tracking.LogAttribution;
import com.comprehensivewoodcutting.tracking.Rates;
import com.comprehensivewoodcutting.tracking.SessionTracker;
import com.comprehensivewoodcutting.tracking.WoodcuttingSession;
import com.google.inject.Provides;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import javax.inject.Inject;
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
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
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

	@Inject
	private Client client;

	@Inject
	private ClientThread clientThread;

	@Inject
	private ComprehensiveWoodcuttingConfig config;

	private final ChopStateTracker chopState = new ChopStateTracker();
	private final InventoryLogDiff inventoryDiff = new InventoryLogDiff();
	private final SessionTracker sessions = new SessionTracker(Clock.systemUTC());
	private final LogAttribution logAttribution = new LogAttribution();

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

	@Override
	protected void startUp() throws Exception
	{
		// If the plugin is turned on while logged in, take baselines now so the first drop isn't lost
		clientThread.invoke(() ->
		{
			if (client.getGameState() == GameState.LOGGED_IN)
			{
				lastXp = client.getSkillExperience(Skill.WOODCUTTING);
				snapshotInventory(client.getItemContainer(InventoryID.INV));
			}
		});
	}

	@Override
	protected void shutDown() throws Exception
	{
		sessions.endSession();
		resetBaselines();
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
		}
		else if (state == GameState.LOGIN_SCREEN && !hopping)
		{
			WoodcuttingSession finished = sessions.endSession();
			if (finished != null)
			{
				log.debug("Session ended on logout: {} XP, {} logs, {} nests",
					finished.getXpGained(), finished.getTotalLogs(), finished.getNests());
			}
			resetBaselines();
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
			sessions.recordLogs(entry.getKey(), entry.getValue());
			debug("+" + entry.getValue() + " " + entry.getKey().getDisplayName() + " logs (session total: "
				+ sessions.getCurrent().getLogs().get(entry.getKey()) + ")");
		}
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
			sessions.endSession();
			chat("Woodcutting session reset.");
		}
	}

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

		Instant now = sessions.now();
		Duration elapsed = session.getElapsed(now);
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

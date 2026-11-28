package com.comprehensivewoodcutting.tracking;

import com.comprehensivewoodcutting.data.TreeType;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import javax.inject.Singleton;
import net.runelite.api.GameObject;

/**
 * Trees in the loaded scene and stumps that are counting down. Updated from object spawn events
 * on the client thread; read by the overlays every frame. One shared instance per plugin.
 */
@Singleton
public class TreeTracker
{
	private final Map<GameObject, TreeType> trees = new HashMap<>();
	private volatile Map<GameObject, TreeType> treesView = Collections.emptyMap();
	private final List<TreeRespawn> respawns = new CopyOnWriteArrayList<>();

	public void addTree(GameObject object, TreeType type)
	{
		trees.put(object, type);
		treesView = Collections.unmodifiableMap(new HashMap<>(trees));
	}

	public void removeTree(GameObject object)
	{
		if (trees.remove(object) != null)
		{
			treesView = Collections.unmodifiableMap(new HashMap<>(trees));
		}
	}

	/**
	 * @return a snapshot of the trees in the scene, safe to read from any thread
	 */
	public Map<GameObject, TreeType> getTrees()
	{
		return treesView;
	}

	public void addRespawn(TreeRespawn respawn)
	{
		respawns.removeIf(r -> r.getLocation().equals(respawn.getLocation()));
		respawns.add(respawn);
	}

	public List<TreeRespawn> getRespawns()
	{
		return respawns;
	}

	/**
	 * Drops finished timers.
	 */
	public void expire(long nowMillis)
	{
		List<TreeRespawn> done = new ArrayList<>();
		for (TreeRespawn respawn : respawns)
		{
			if (respawn.isExpired(nowMillis))
			{
				done.add(respawn);
			}
		}
		respawns.removeAll(done);
	}

	/**
	 * Called when the scene reloads: every tree will spawn again.
	 */
	public void clearTrees()
	{
		trees.clear();
		treesView = Collections.emptyMap();
	}

	public void clearAll()
	{
		clearTrees();
		respawns.clear();
	}
}

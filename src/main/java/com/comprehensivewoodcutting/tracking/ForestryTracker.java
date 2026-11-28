package com.comprehensivewoodcutting.tracking;

import com.comprehensivewoodcutting.data.ForestryEvent;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;
import javax.inject.Singleton;

/**
 * Tracks which Forestry events are active from the NPCs and objects that belong to them.
 * An event starts when its first entity spawns and ends when its last one despawns.
 * <p>
 * Entities are plain objects (NPCs or game objects) so this class has no client dependency and can be tested.
 * Written on the client thread; overlays read the snapshot views.
 */
@Singleton
public class ForestryTracker
{
	/**
	 * After a scene reload, an event that comes back within this window is the same event, not a new one.
	 */
	static final long RELOAD_GRACE_MILLIS = 10_000;

	private final Map<Object, ForestryEvent> entities = new IdentityHashMap<>();
	private final Map<ForestryEvent, Long> starts = new EnumMap<>(ForestryEvent.class);
	private final Map<ForestryEvent, Long> beforeReload = new EnumMap<>(ForestryEvent.class);
	private long reloadMillis = Long.MIN_VALUE;

	private volatile Map<Object, ForestryEvent> entitiesView = Collections.emptyMap();
	private volatile Map<ForestryEvent, Long> startsView = Collections.emptyMap();
	private volatile Map<Object, String> entlingHints = Collections.emptyMap();

	/**
	 * @return true if this entity started a new event (worth a notification)
	 */
	public boolean add(Object entity, ForestryEvent event, long nowMillis)
	{
		entities.put(entity, event);
		boolean started = false;
		if (!starts.containsKey(event))
		{
			Long previous = beforeReload.remove(event);
			if (previous != null && nowMillis - reloadMillis <= RELOAD_GRACE_MILLIS)
			{
				starts.put(event, previous);
			}
			else
			{
				starts.put(event, nowMillis);
				started = true;
			}
		}
		publish();
		return started;
	}

	public void remove(Object entity)
	{
		ForestryEvent event = entities.remove(entity);
		if (event == null)
		{
			return;
		}
		if (!entities.containsValue(event))
		{
			starts.remove(event);
		}
		if (entlingHints.containsKey(entity))
		{
			Map<Object, String> hints = new IdentityHashMap<>(entlingHints);
			hints.remove(entity);
			entlingHints = hints;
		}
		publish();
	}

	public void setEntlingHint(Object entling, String hint)
	{
		Map<Object, String> hints = new IdentityHashMap<>(entlingHints);
		if (hint == null)
		{
			hints.remove(entling);
		}
		else
		{
			hints.put(entling, hint);
		}
		entlingHints = hints;
	}

	/**
	 * The scene is reloading and every entity will spawn again. Remember running events so they
	 * don't count as new when they reappear.
	 */
	public void sceneReloading(long nowMillis)
	{
		beforeReload.clear();
		beforeReload.putAll(starts);
		reloadMillis = nowMillis;
		entities.clear();
		starts.clear();
		entlingHints = Collections.emptyMap();
		publish();
	}

	public void clear()
	{
		entities.clear();
		starts.clear();
		beforeReload.clear();
		entlingHints = Collections.emptyMap();
		publish();
	}

	public Map<Object, ForestryEvent> getEntities()
	{
		return entitiesView;
	}

	/**
	 * @return active events and when each started (epoch millis)
	 */
	public Map<ForestryEvent, Long> getActiveEvents()
	{
		return startsView;
	}

	public Map<Object, String> getEntlingHints()
	{
		return entlingHints;
	}

	public Set<ForestryEvent> activeEventSet()
	{
		return startsView.keySet();
	}

	private void publish()
	{
		entitiesView = Collections.unmodifiableMap(new IdentityHashMap<>(entities));
		startsView = Collections.unmodifiableMap(new HashMap<>(starts));
	}
}

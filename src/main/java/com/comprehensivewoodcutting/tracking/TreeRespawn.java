package com.comprehensivewoodcutting.tracking;

import lombok.Value;
import net.runelite.api.coords.WorldPoint;

/**
 * A stump that will grow back. Times come from the game, so the countdown is exact.
 */
@Value
public class TreeRespawn
{
	private static final long SOON_MILLIS = 10_000;

	/**
	 * South-west tile of the stump.
	 */
	WorldPoint location;
	int sizeX;
	int sizeY;
	long startMillis;
	long durationMillis;

	public long remainingMillis(long nowMillis)
	{
		return Math.max(0, startMillis + durationMillis - nowMillis);
	}

	/**
	 * @return fraction of the respawn time that has passed, 0 to 1
	 */
	public double progress(long nowMillis)
	{
		if (durationMillis <= 0)
		{
			return 1;
		}
		return Math.min(1, Math.max(0, (nowMillis - startMillis) / (double) durationMillis));
	}

	public boolean isSoon(long nowMillis)
	{
		return remainingMillis(nowMillis) <= SOON_MILLIS;
	}

	public boolean isExpired(long nowMillis)
	{
		return remainingMillis(nowMillis) <= 0;
	}

	/**
	 * @return whether a world tile is within this stump's footprint, give or take {@code margin} tiles
	 */
	public boolean covers(WorldPoint point, int margin)
	{
		return point.getPlane() == location.getPlane()
			&& point.getX() >= location.getX() - margin && point.getX() < location.getX() + sizeX + margin
			&& point.getY() >= location.getY() - margin && point.getY() < location.getY() + sizeY + margin;
	}
}

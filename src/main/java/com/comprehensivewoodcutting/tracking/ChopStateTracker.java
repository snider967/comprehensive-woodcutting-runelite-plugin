package com.comprehensivewoodcutting.tracking;

/**
 * Works out whether the player is chopping, tick by tick.
 * <p>
 * The chopping animation briefly drops out between swings, so the player counts as chopping
 * until {@link #GRACE_TICKS} ticks have passed without a chopping animation.
 */
public class ChopStateTracker
{
	static final int GRACE_TICKS = 3;

	private int lastChopTick = Integer.MIN_VALUE;
	private int currentTick;

	/**
	 * Call once per game tick.
	 *
	 * @param tick              the client's tick count
	 * @param choppingAnimation whether the local player's current animation is a woodcutting one
	 */
	public void onTick(int tick, boolean choppingAnimation)
	{
		currentTick = tick;
		if (choppingAnimation)
		{
			lastChopTick = tick;
		}
	}

	public boolean isChopping()
	{
		return lastChopTick != Integer.MIN_VALUE && currentTick - lastChopTick <= GRACE_TICKS;
	}

	/**
	 * @return whether a chopping animation was seen within the last {@code ticks} ticks
	 */
	public boolean choppedWithin(int ticks)
	{
		return lastChopTick != Integer.MIN_VALUE && currentTick - lastChopTick <= ticks;
	}

	public void reset()
	{
		lastChopTick = Integer.MIN_VALUE;
		currentTick = 0;
	}
}

package com.comprehensivewoodcutting.tracking;

import com.comprehensivewoodcutting.goals.GoalProgress;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Turns continuous state into one-off alert moments, so each alert fires once per change
 * instead of every tick.
 */
public class AlertTracker
{
	private boolean wasChopping;
	private int idleTicks;
	private boolean wasFull;
	private int lastLevel = -1;
	private final Set<String> completedGoals = new HashSet<>();
	private boolean goalsSeeded;

	/**
	 * @param delayTicks how many ticks of not chopping count as idle, so walking to the next tree doesn't alert
	 * @return true once, when the player has been idle for {@code delayTicks} after chopping
	 */
	public boolean stoppedChopping(boolean chopping, int delayTicks)
	{
		if (chopping)
		{
			wasChopping = true;
			idleTicks = 0;
			return false;
		}
		if (wasChopping && ++idleTicks >= delayTicks)
		{
			wasChopping = false;
			return true;
		}
		return false;
	}

	/**
	 * @return true when the inventory becomes full while chopping; fires again only after it stops being full
	 */
	public boolean inventoryFilled(boolean full, boolean chopping)
	{
		boolean filled = full && !wasFull && chopping;
		if (!full || filled)
		{
			wasFull = full;
		}
		return filled;
	}

	/**
	 * @return true when the level goes up. The first level seen after login only sets the baseline.
	 */
	public boolean leveledUp(int level)
	{
		boolean up = lastLevel > 0 && level > lastLevel;
		lastLevel = level;
		return up;
	}

	/**
	 * @return goals that became complete since the last call. The first call after {@link #resetGoals()}
	 * only records which goals are already done, so loading old completed goals doesn't alert.
	 */
	public List<GoalProgress> newlyCompleted(List<GoalProgress> progress)
	{
		List<GoalProgress> fresh = new ArrayList<>();
		for (GoalProgress p : progress)
		{
			String id = p.getGoal().getId();
			if (p.isComplete())
			{
				if (completedGoals.add(id) && goalsSeeded)
				{
					fresh.add(p);
				}
			}
			else
			{
				completedGoals.remove(id);
			}
		}
		goalsSeeded = true;
		return fresh;
	}

	public void resetGoals()
	{
		completedGoals.clear();
		goalsSeeded = false;
	}

	public void reset()
	{
		wasChopping = false;
		idleTicks = 0;
		wasFull = false;
		lastLevel = -1;
		resetGoals();
	}
}

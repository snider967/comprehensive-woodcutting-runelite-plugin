package com.comprehensivewoodcutting.goals;

import com.comprehensivewoodcutting.data.TreeType;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * A goal the player has set. Saved per account as JSON.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Goal
{
	private String id;
	private GoalType type;
	private GoalScope scope;
	/**
	 * Only used by {@link GoalType#LOGS_OF_TYPE}.
	 */
	private TreeType tree;
	/**
	 * Target level, total XP, or amount to gain (minutes for {@link GoalType#TIME}).
	 */
	private long target;
	/**
	 * The starting point when the goal was set: Woodcutting XP for level and total XP goals,
	 * the across-sessions total for across-sessions goals, 0 for session goals.
	 */
	private long baseline;

	public static Goal create(GoalType type, GoalScope scope, TreeType tree, long target, long baseline)
	{
		return new Goal(UUID.randomUUID().toString(), type, type.isScoped() ? scope : null,
			type == GoalType.LOGS_OF_TYPE ? tree : null, target, baseline);
	}

	public String describe()
	{
		String what;
		switch (type)
		{
			case LEVEL:
				return "Level " + target;
			case TOTAL_XP:
				return String.format("%,d total XP", target);
			case XP_GAINED:
				what = String.format("%,d XP", target);
				break;
			case LOGS:
				what = String.format("%,d logs", target);
				break;
			case LOGS_OF_TYPE:
				what = String.format("%,d %s logs", target, tree == null ? "?" : tree.getDisplayName());
				break;
			case TIME:
				what = target + " min active";
				break;
			case GP:
				what = String.format("%,d GP", target);
				break;
			case NESTS:
				what = target + " nests";
				break;
			case FORESTRY_EVENTS:
				what = target + " Forestry events";
				break;
			default:
				what = String.valueOf(target);
		}
		return what + (scope == GoalScope.SESSION ? " (session)" : "");
	}
}

package com.comprehensivewoodcutting.ui;

import com.comprehensivewoodcutting.data.TreeType;
import com.comprehensivewoodcutting.goals.GoalScope;
import com.comprehensivewoodcutting.goals.GoalType;

/**
 * Actions the panel asks the plugin to perform. Called on the Swing thread.
 */
public interface PanelListener
{
	void resetSession();

	void addGoal(GoalType type, GoalScope scope, TreeType tree, long target);

	void removeGoal(String goalId);

	void exportCsv();
}

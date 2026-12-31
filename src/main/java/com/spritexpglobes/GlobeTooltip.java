package com.spritexpglobes;

import java.awt.Color;
import java.awt.Dimension;
import javax.inject.Inject;
import net.runelite.api.Experience;
import net.runelite.api.Skill;
import net.runelite.client.plugins.xptracker.XpTrackerService;
import net.runelite.client.ui.overlay.components.LineComponent;
import net.runelite.client.ui.overlay.components.PanelComponent;
import net.runelite.client.ui.overlay.tooltip.Tooltip;
import net.runelite.client.ui.overlay.tooltip.TooltipManager;
import net.runelite.client.util.QuantityFormatter;

/**
 * Shows XP details for a skill next to the mouse.
 */
class GlobeTooltip
{
	private static final int WIDTH = 150;

	private final XpTrackerService xpTrackerService;
	private final TooltipManager tooltipManager;
	// Reused between frames, as a panel sizes its background to fit what it drew in the last one
	private final PanelComponent panel = new PanelComponent();
	private final Tooltip tooltip = new Tooltip(panel);

	@Inject
	GlobeTooltip(XpTrackerService xpTrackerService, TooltipManager tooltipManager)
	{
		this.xpTrackerService = xpTrackerService;
		this.tooltipManager = tooltipManager;
		panel.setPreferredSize(new Dimension(WIDTH, 0));
	}

	void show(Skill skill, int xp)
	{
		panel.getChildren().clear();
		panel.getChildren().add(LineComponent.builder()
			.left(skill.getName())
			.right(Integer.toString(Experience.getLevelForXp(xp)))
			.build());
		addLine("Current XP:", QuantityFormatter.formatNumber(xp));

		final int xpLeft = LevelProgress.nextLevelXp(xp) - xp;
		final int xpPerHour = xpTrackerService.getXpHr(skill);
		if (xpLeft > 0)
		{
			addLine("XP left:", QuantityFormatter.formatNumber(xpLeft));

			final int goalActionsLeft = xpTrackerService.getActionsLeft(skill);
			final int goalXpLeft = xpTrackerService.getEndGoalXp(skill) - xp;
			// The tracker doesn't have an estimate until it has seen an XP gain
			if (goalActionsLeft != Integer.MAX_VALUE && goalActionsLeft > 0 && goalXpLeft > 0)
			{
				addLine("Actions left:", QuantityFormatter.formatNumber(
					actionsLeft(xpLeft, goalActionsLeft, goalXpLeft)));
			}
		}

		if (xpPerHour > 0)
		{
			addLine("XP per hour:", QuantityFormatter.formatNumber(xpPerHour));
			if (xpLeft > 0)
			{
				addLine("Time left:", formatTime(60L * xpLeft / xpPerHour));
			}
		}

		tooltipManager.add(tooltip);
	}

	private void addLine(String label, String value)
	{
		panel.getChildren().add(LineComponent.builder()
			.left(label)
			.leftColor(Color.ORANGE)
			.right(value)
			.build());
	}

	/**
	 * The tracker counts actions to the player's goal, which can be further away than the next level
	 * that the globe shows. This scales its count down to match.
	 */
	static long actionsLeft(int xpLeft, int goalActionsLeft, int goalXpLeft)
	{
		return (long) Math.ceil((double) xpLeft * goalActionsLeft / goalXpLeft);
	}

	static String formatTime(long minutes)
	{
		if (minutes < 1)
		{
			return "< 1m";
		}

		final long hours = minutes / 60;
		if (hours >= 24)
		{
			return hours / 24 + "d " + hours % 24 + "h";
		}
		return hours > 0 ? hours + "h " + minutes % 60 + "m" : minutes + "m";
	}
}

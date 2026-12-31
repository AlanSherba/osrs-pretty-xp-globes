package com.spritexpglobes;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.Range;
import net.runelite.client.config.Units;

@ConfigGroup("sprite-xp-globes")
public interface SpriteXpGlobesConfig extends Config
{
	@ConfigItem(
		keyName = "style",
		name = "Style",
		description = "How the globes look.",
		position = 0
	)
	default GlobeStyle style()
	{
		return GlobeStyle.LARGE;
	}

	@ConfigItem(
		keyName = "displayTime",
		name = "Display time",
		description = "How long a globe stays on screen after its bar has finished moving.",
		position = 1
	)
	@Range(min = 1, max = 60)
	@Units(Units.SECONDS)
	default int displayTime()
	{
		return 5;
	}

	@ConfigItem(
		keyName = "showTooltips",
		name = "Show tooltips",
		description = "Show XP details next to the mouse when hovering over a globe.",
		position = 2
	)
	default boolean showTooltips()
	{
		return true;
	}
}

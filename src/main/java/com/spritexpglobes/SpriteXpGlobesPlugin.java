package com.spritexpglobes;

import com.google.inject.Provides;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import javax.inject.Inject;
import lombok.AccessLevel;
import lombok.Getter;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.Skill;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.StatChanged;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDependency;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.plugins.xptracker.XpTrackerPlugin;
import net.runelite.client.ui.overlay.OverlayManager;

@PluginDescriptor(
	name = "Sprite XP Globes",
	description = "Sprite-based XP globes with an animated progress bar",
	tags = {"xp", "experience", "globes", "orbs", "levels", "overlay"},
	conflicts = "XP Globes"
)
@PluginDependency(XpTrackerPlugin.class)
public class SpriteXpGlobesPlugin extends Plugin
{
	@Inject
	private Client client;

	@Inject
	private ClientThread clientThread;

	@Inject
	private OverlayManager overlayManager;

	@Inject
	private SpriteXpGlobesOverlay overlay;

	// Both of these are only used on the client thread
	private final Map<Skill, Integer> lastXp = new EnumMap<>(Skill.class);
	@Getter(AccessLevel.PACKAGE)
	private final List<XpGlobe> globes = new ArrayList<>();

	@Provides
	SpriteXpGlobesConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(SpriteXpGlobesConfig.class);
	}

	@Override
	protected void startUp()
	{
		clientThread.invoke(() ->
		{
			reset();
			// If already logged in, there won't be an initial StatChanged to tell us the current XP
			if (client.getGameState() == GameState.LOGGED_IN)
			{
				for (Skill skill : Skill.values())
				{
					lastXp.put(skill, client.getSkillExperience(skill));
				}
			}
		});
		overlayManager.add(overlay);
	}

	@Override
	protected void shutDown()
	{
		overlayManager.remove(overlay);
		clientThread.invoke(this::reset);
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		// XP is sent again after these, and may be for a different character or type of world
		if (event.getGameState() == GameState.LOGGING_IN || event.getGameState() == GameState.HOPPING)
		{
			reset();
		}
	}

	@Subscribe
	public void onStatChanged(StatChanged event)
	{
		final int xp = event.getXp();
		final Integer previousXp = lastXp.put(event.getSkill(), xp);

		// The first event after logging in is the current XP, and boosts and drains don't change XP
		if (previousXp != null && xp > previousXp)
		{
			showGlobe(event.getSkill(), previousXp, xp);
		}
	}

	private void showGlobe(Skill skill, int previousXp, int xp)
	{
		final long now = now();
		final double progress = LevelProgress.fromXp(xp);
		for (XpGlobe globe : globes)
		{
			if (globe.getSkill() == skill)
			{
				globe.gain(progress, now);
				return;
			}
		}

		globes.add(new XpGlobe(skill, LevelProgress.fromXp(previousXp), progress, now));
		globes.sort(Comparator.comparing(XpGlobe::getSkill));
	}

	private void reset()
	{
		lastXp.clear();
		globes.clear();
	}

	int getXp(Skill skill)
	{
		return lastXp.getOrDefault(skill, 0);
	}

	static long now()
	{
		return TimeUnit.NANOSECONDS.toMillis(System.nanoTime());
	}
}

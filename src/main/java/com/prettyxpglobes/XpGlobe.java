package com.prettyxpglobes;

import java.awt.image.BufferedImage;
import lombok.Getter;
import net.runelite.api.Skill;

/**
 * A globe that is currently on screen. Its state is worked out from when it was last shown,
 * so it looks the same at any frame rate. All times are in milliseconds.
 */
class XpGlobe
{
	static final int BAR_TIME = 1000;
	static final int FADE_OUT_TIME = 600;

	@Getter
	private final Skill skill;
	private long shownTime;

	// The bar's movement, as level progress
	private long barStartTime;
	private double from;
	private double to;

	// The last image drawn, and what it was drawn with
	@Getter
	private BufferedImage image;
	private GlobeRenderer drawnRenderer;
	private double drawnProgress;
	private boolean drawnPercentage;

	XpGlobe(Skill skill, double from, double to, long now)
	{
		this.skill = skill;
		moveBar(from, to, now);
		this.shownTime = now;
	}

	/**
	 * Moves the bar on from wherever it is now, and keeps the globe on screen for longer.
	 */
	void gain(double to, long now)
	{
		moveBar(levelProgressAt(now), to, now);
		keepVisible(now);
	}

	/**
	 * Restarts the display time, showing the globe fully again if it had started to fade out.
	 */
	void keepVisible(long now)
	{
		shownTime = now;
	}

	private void moveBar(double from, double to, long now)
	{
		// When gaining several levels at once, only go around the globe for the last of them
		final double levelsSkipped = Math.max(0, Math.floor(to) - Math.floor(from) - 1);

		this.from = from + levelsSkipped;
		this.to = to;
		this.barStartTime = now;
	}

	private double levelProgressAt(long now)
	{
		final double remaining = 1 - clamp((double) (now - barStartTime) / BAR_TIME);
		// Cubic ease out. Working back from the target means it ends there exactly, without rounding errors
		return to - (to - from) * remaining * remaining * remaining;
	}

	/**
	 * How full the bar is, from 0 to 1.
	 */
	double progressAt(long now)
	{
		return LevelProgress.fraction(levelProgressAt(now));
	}

	double opacityAt(long now, long displayTime)
	{
		final long fadeOutStart = shownTime + BAR_TIME + displayTime;
		return 1 - clamp((double) (now - fadeOutStart) / FADE_OUT_TIME);
	}

	boolean isExpired(long now, long displayTime)
	{
		return now - shownTime >= BAR_TIME + displayTime + FADE_OUT_TIME;
	}

	/**
	 * Updates the globe's image, which only needs redrawing when something about it has changed.
	 */
	void redraw(GlobeRenderer renderer, long now, boolean showPercentage)
	{
		final double progress = progressAt(now);
		if (renderer == drawnRenderer && progress == drawnProgress && showPercentage == drawnPercentage)
		{
			return;
		}

		if (renderer != drawnRenderer)
		{
			image = renderer.createImage();
		}
		renderer.draw(image, skill, progress, showPercentage);
		drawnRenderer = renderer;
		drawnProgress = progress;
		drawnPercentage = showPercentage;
	}

	private static double clamp(double value)
	{
		return Math.max(0, Math.min(1, value));
	}
}

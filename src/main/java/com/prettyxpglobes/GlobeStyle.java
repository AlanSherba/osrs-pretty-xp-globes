package com.prettyxpglobes;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * The looks that a globe can have. To add one, add its sprites to the resources and a constant here.
 * <p>
 * Globe sprites are square, with a round groove for the bar that is 3px wide. Pointer sprites have the pointer
 * centered in them, and are placed so that they end 2px below the globe. Styles can share a pointer.
 */
@Getter(AccessLevel.PACKAGE)
@RequiredArgsConstructor
public enum GlobeStyle
{
	// The constant names are saved in the config, so renaming one resets it for anyone using it
	LARGE("Large",
		// Globe sprite, size, padding, groove radius
		"globe_large.png", 48, 2, 18,
		// Bar width
		1.75,
		// Pointer sprite, width
		"pointer_large.png", 6,
		// Small icons, icon scale
		false, 0.76,
		// Percentage format
		"%d%%"),
	SMALL("Small",
		// Globe sprite, size, padding, groove radius
		"globe_small.png", 34, 1, 12,
		// Bar width
		1.5,
		// Pointer sprite, width
		"pointer_small.png", 4,
		// Small icons, icon scale
		true, 0.875,
		// Percentage format, which has no room for a percent sign
		"%d");

	private final String name;

	private final String globeSprite;
	/** Width and height of the globe sprite, including its padding. */
	private final int size;
	/** Empty space on each side of the globe in its sprite. */
	private final int padding;
	/** Distance from the center of the globe sprite to the outer edge of the groove for the bar. */
	private final int grooveRadius;

	/** The bar is drawn inwards from the outer edge of the groove, so a thinner bar leaves more space inside it. */
	private final double barWidth;

	private final String pointerSprite;
	/** Width of the pointer, not including the padding in its sprite. */
	private final int pointerWidth;

	/** Whether to use RuneLite's 16x16 skill icons, which stay clearer at small sizes, or the 25x25 ones. */
	private final boolean smallIcons;
	private final double iconScale;

	private final String percentageFormat;

	@Override
	public String toString()
	{
		return name;
	}
}

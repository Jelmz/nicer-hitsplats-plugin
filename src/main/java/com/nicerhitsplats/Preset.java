package com.nicerhitsplats;

import com.google.common.collect.ImmutableMap;
import com.nicerhitsplats.NicerHitsplatsConfig.Entrance;
import com.nicerhitsplats.NicerHitsplatsConfig.IconSize;
import com.nicerhitsplats.NicerHitsplatsConfig.Side;
import com.nicerhitsplats.NicerHitsplatsConfig.Style;
import com.nicerhitsplats.NicerHitsplatsConfig.Typeface;
import java.util.Map;
import lombok.Getter;

/**
 * Ready-made looks. They leave colours and what to show alone, as those are a matter of taste rather than of style.
 */
@Getter
enum Preset
{
	CLEAN("Clean", "Simple floating numbers. The original look.",
		look(Style.FLOATING, Typeface.MODERN, 20, true, true, true, IconSize.NORMAL, 1),
		motion(true, Entrance.POP, 100, 100)),
	CLASSIC("Classic", "Badges in the RuneScape font that stay put, like the game's own",
		look(Style.PILL, Typeface.RUNESCAPE, 16, false, false, true, IconSize.NORMAL, 1),
		motion(false, Entrance.NONE, 0, 100)),
	BIG_AND_BOLD("Big and bold", "Large numbers that slam in and stay longer",
		look(Style.FLOATING, Typeface.MODERN, 30, true, true, true, IconSize.NORMAL, 2),
		motion(true, Entrance.SLAM, 120, 130)),
	MINIMAL("Minimal", "Small numbers without icons that fade in and out",
		look(Style.FLOATING, Typeface.MODERN, 14, false, false, false, IconSize.NORMAL, 1),
		motion(true, Entrance.FADE, 50, 80));

	private final String label;
	private final String description;
	/**
	 * Setting names and their values.
	 */
	private final Map<String, Object> settings;

	Preset(String label, String description, Map<String, Object> look, Map<String, Object> motion)
	{
		this.label = label;
		this.description = description;
		this.settings = ImmutableMap.<String, Object>builder().putAll(look).putAll(motion).build();
	}

	private static Map<String, Object> look(Style style, Typeface typeface, int size, boolean emphasiseMax,
		boolean growWithDamage, boolean icons, IconSize iconSize, int outlineThickness)
	{
		return ImmutableMap.<String, Object>builder()
			.put("style", style)
			.put("typeface", typeface)
			.put("fontSize", size)
			.put("emphasiseMax", emphasiseMax)
			.put("growWithDamage", growWithDamage)
			.put("showIcons", icons)
			.put("iconSide", Side.LEFT)
			.put("iconSize", iconSize)
			.put("outlineThickness", outlineThickness)
			.build();
	}

	private static Map<String, Object> motion(boolean animate, Entrance entrance, int floatDistance, int duration)
	{
		return ImmutableMap.of("animate", animate, "entrance", entrance, "floatDistance", floatDistance, "duration", duration);
	}
}

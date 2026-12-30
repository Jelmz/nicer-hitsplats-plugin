package com.nicerhitsplats;

import java.awt.Color;
import java.awt.Font;
import lombok.RequiredArgsConstructor;
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;
import net.runelite.client.config.Range;
import net.runelite.client.config.Units;
import net.runelite.client.ui.FontManager;

@ConfigGroup(NicerHitsplatsConfig.GROUP)
public interface NicerHitsplatsConfig extends Config
{
	String GROUP = "nicer-hitsplats";

	int PIXEL_FONT_SIZE = 16;
	int SMALL_PIXEL_FONT_SIZE = 12;

	@RequiredArgsConstructor
	enum Style
	{
		FLOATING("Floating"),
		PILL("Pill");

		private final String label;

		@Override
		public String toString()
		{
			return label;
		}
	}

	@RequiredArgsConstructor
	enum Typeface
	{
		MODERN("Modern"),
		RUNESCAPE("RuneScape");

		private final String label;

		Font font(int size)
		{
			if (this == MODERN)
			{
				return new Font(Font.SANS_SERIF, Font.BOLD, size);
			}
			return size < PIXEL_FONT_SIZE
				? FontManager.getRunescapeSmallFont()
				: FontManager.getRunescapeBoldFont().deriveFont((float) size);
		}

		/**
		 * The RuneScape font is made of square pixels, which only line up with the screen's at certain sizes.
		 *
		 * @return the nearest size at which the font is sharp
		 */
		int sharpSize(double size)
		{
			if (this == MODERN)
			{
				return Math.max(8, (int) Math.round(size));
			}
			return size < 12.5 ? SMALL_PIXEL_FONT_SIZE : Math.max(1, (int) Math.round(size / PIXEL_FONT_SIZE)) * PIXEL_FONT_SIZE;
		}

		@Override
		public String toString()
		{
			return label;
		}
	}

	@RequiredArgsConstructor
	enum MissText
	{
		ZERO("0"),
		WORD("Miss"),
		HIDDEN("Hidden");

		private final String label;

		@Override
		public String toString()
		{
			return label;
		}
	}

	@RequiredArgsConstructor
	enum Entrance
	{
		POP("Pop"),
		SLAM("Slam"),
		FADE("Fade in"),
		NONE("None");

		private final String label;

		@Override
		public String toString()
		{
			return label;
		}
	}

	@RequiredArgsConstructor
	enum Side
	{
		LEFT("Left"),
		RIGHT("Right");

		private final String label;

		@Override
		public String toString()
		{
			return label;
		}
	}

	@RequiredArgsConstructor
	enum IconSize
	{
		NORMAL("Normal"),
		LARGE("Large");

		private final String label;

		@Override
		public String toString()
		{
			return label;
		}
	}

	@RequiredArgsConstructor
	enum SmallHits
	{
		SHRINK("Shrink"),
		HIDE("Hide");

		private final String label;

		@Override
		public String toString()
		{
			return label;
		}
	}

	@ConfigSection(
		name = "Look",
		description = "Font, size and icons",
		position = 0
	)
	String LOOK = "look";

	@ConfigItem(
		keyName = "style",
		name = "Style",
		description = "Floating numbers rise off the target. Pills stay put on a dark badge.",
		section = LOOK,
		position = 0
	)
	default Style style()
	{
		return Style.FLOATING;
	}

	@ConfigItem(
		keyName = "typeface",
		name = "Font",
		description = "The font used for the numbers",
		section = LOOK,
		position = 1
	)
	default Typeface typeface()
	{
		return Typeface.MODERN;
	}

	@Range(min = 10, max = 48)
	@ConfigItem(
		keyName = "fontSize",
		name = "Size",
		description = "The size of the numbers. The RuneScape font only comes in small, 16, 32 and 48, to keep it sharp.",
		section = LOOK,
		position = 2
	)
	default int fontSize()
	{
		return 20;
	}

	@ConfigItem(
		keyName = "emphasiseMax",
		name = "Bigger max hits",
		description = "Draw your max hits larger. Needs max hit hitsplats turned on in the game settings.",
		section = LOOK,
		position = 3
	)
	default boolean emphasiseMax()
	{
		return true;
	}

	@ConfigItem(
		keyName = "growWithDamage",
		name = "Grow with damage",
		description = "Draw bigger hits larger",
		section = LOOK,
		position = 4
	)
	default boolean growWithDamage()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showIcons",
		name = "Icons",
		description = "Show a small symbol beside hits: a sword, bow or wizard hat for the attack style, a shield for a miss and so on",
		section = LOOK,
		position = 5
	)
	default boolean showIcons()
	{
		return true;
	}

	@ConfigItem(
		keyName = "iconSide",
		name = "Icon side",
		description = "Which side of the number the icon goes on",
		section = LOOK,
		position = 6
	)
	default Side iconSide()
	{
		return Side.LEFT;
	}

	@ConfigItem(
		keyName = "iconSize",
		name = "Icon size",
		description = "How big the icons are",
		section = LOOK,
		position = 7
	)
	default IconSize iconSize()
	{
		return IconSize.NORMAL;
	}

	@ConfigSection(
		name = "Animation",
		description = "How numbers appear, move and disappear",
		position = 1
	)
	String ANIMATION = "animation";

	@ConfigItem(
		keyName = "animate",
		name = "Animate",
		description = "When off, numbers simply appear and disappear",
		section = ANIMATION,
		position = 0
	)
	default boolean animate()
	{
		return true;
	}

	@ConfigItem(
		keyName = "entrance",
		name = "Entrance",
		description = "How numbers appear",
		section = ANIMATION,
		position = 1
	)
	default Entrance entrance()
	{
		return Entrance.POP;
	}

	@Range(max = 300)
	@Units(Units.PERCENT)
	@ConfigItem(
		keyName = "floatDistance",
		name = "Float distance",
		description = "How far numbers rise. 0 keeps them in place.",
		section = ANIMATION,
		position = 2
	)
	default int floatDistance()
	{
		return 100;
	}

	@Range(min = 50, max = 250)
	@Units(Units.PERCENT)
	@ConfigItem(
		keyName = "duration",
		name = "Time on screen",
		description = "How long numbers stay, compared to the original hitsplats",
		section = ANIMATION,
		position = 3
	)
	default int duration()
	{
		return 100;
	}

	@ConfigSection(
		name = "Attack styles",
		description = "What hits were dealt with",
		position = 2
	)
	String STYLES = "styles";

	@ConfigItem(
		keyName = "outlineStyles",
		name = "Attack style outline",
		description = "Outline damage dealt by players in the colour of the attack style used",
		section = STYLES,
		position = 0
	)
	default boolean outlineStyles()
	{
		return true;
	}

	@Range(min = 1, max = 4)
	@ConfigItem(
		keyName = "outlineThickness",
		name = "Outline thickness",
		description = "How thick the attack style outline is, in pixels",
		section = STYLES,
		position = 1
	)
	default int outlineThickness()
	{
		return 1;
	}

	@ConfigItem(
		keyName = "showSpecials",
		name = "Special attack icon",
		description = "Show a lightning bolt on hits from your special attacks",
		section = STYLES,
		position = 2
	)
	default boolean showSpecials()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showHelpers",
		name = "Cannon and thrall icons",
		description = "Give hits from cannons and thralls their own icon and outline",
		section = STYLES,
		position = 3
	)
	default boolean showHelpers()
	{
		return true;
	}

	@ConfigSection(
		name = "What to show",
		description = "Tidy up busy fights",
		position = 3
	)
	String CLUTTER = "clutter";

	@ConfigItem(
		keyName = "missText",
		name = "Misses",
		description = "What to show when a hit does no damage",
		section = CLUTTER,
		position = 0
	)
	default MissText missText()
	{
		return MissText.ZERO;
	}

	@Range(max = 99)
	@ConfigItem(
		keyName = "smallHitsBelow",
		name = "Small hits below",
		description = "Damage below this counts as a small hit. 0 turns this off. Never applies to your max hits.",
		section = CLUTTER,
		position = 1
	)
	default int smallHitsBelow()
	{
		return 0;
	}

	@ConfigItem(
		keyName = "smallHits",
		name = "Small hits",
		description = "What to do with small hits",
		section = CLUTTER,
		position = 2
	)
	default SmallHits smallHits()
	{
		return SmallHits.SHRINK;
	}

	@ConfigItem(
		keyName = "showOthers",
		name = "Show other players' hits",
		description = "Show hits you are not involved in. When off they are hidden completely.",
		section = CLUTTER,
		position = 3
	)
	default boolean showOthers()
	{
		return true;
	}

	@Range(min = 50, max = 100)
	@Units(Units.PERCENT)
	@ConfigItem(
		keyName = "othersSize",
		name = "Other players' size",
		description = "The size of hits you are not involved in, compared to yours",
		section = CLUTTER,
		position = 4
	)
	default int othersSize()
	{
		return 100;
	}

	@Range(min = 10, max = 100)
	@Units(Units.PERCENT)
	@ConfigItem(
		keyName = "othersOpacity",
		name = "Other players' opacity",
		description = "How solid hits you are not involved in are. Lower is more see-through.",
		section = CLUTTER,
		position = 5
	)
	default int othersOpacity()
	{
		return 100;
	}

	@ConfigSection(
		name = "Colours",
		description = "Number, outline and icon colours",
		position = 4,
		closedByDefault = true
	)
	String COLOURS = "colours";

	@ConfigItem(
		keyName = "dealtColour",
		name = "Damage to monsters",
		description = "Colour of damage dealt to monsters, by you or anyone else",
		section = COLOURS,
		position = 0
	)
	default Color dealtColour()
	{
		return new Color(0xFFD95C);
	}

	@ConfigItem(
		keyName = "maxColour",
		name = "Max hit",
		description = "Colour of your max hits",
		section = COLOURS,
		position = 1
	)
	default Color maxColour()
	{
		return new Color(0xFF8A24);
	}

	@ConfigItem(
		keyName = "takenColour",
		name = "Damage to players",
		description = "Colour of damage dealt to you and other players",
		section = COLOURS,
		position = 2
	)
	default Color takenColour()
	{
		return new Color(0xFF5252);
	}

	@ConfigItem(
		keyName = "missColour",
		name = "Miss",
		description = "Colour of hits that do no damage",
		section = COLOURS,
		position = 3
	)
	default Color missColour()
	{
		return new Color(0x82B8F0);
	}

	@ConfigItem(
		keyName = "healColour",
		name = "Heal",
		description = "Colour of healing",
		section = COLOURS,
		position = 4
	)
	default Color healColour()
	{
		return new Color(0x62E695);
	}

	@ConfigItem(
		keyName = "meleeColour",
		name = "Melee",
		description = "Outline and icon colour of melee hits",
		section = COLOURS,
		position = 5
	)
	default Color meleeColour()
	{
		return new Color(0xFF3B30);
	}

	@ConfigItem(
		keyName = "rangedColour",
		name = "Ranged",
		description = "Outline and icon colour of ranged hits",
		section = COLOURS,
		position = 6
	)
	default Color rangedColour()
	{
		return new Color(0x3DDC4B);
	}

	@ConfigItem(
		keyName = "magicColour",
		name = "Magic",
		description = "Outline and icon colour of magic hits",
		section = COLOURS,
		position = 7
	)
	default Color magicColour()
	{
		return new Color(0x3D9BFF);
	}

	@ConfigItem(
		keyName = "cannonColour",
		name = "Cannon",
		description = "Outline colour of cannon hits",
		section = COLOURS,
		position = 8
	)
	default Color cannonColour()
	{
		return new Color(0xAEB9C7);
	}

	@ConfigItem(
		keyName = "thrallColour",
		name = "Thrall",
		description = "Outline and icon colour of thrall hits",
		section = COLOURS,
		position = 9
	)
	default Color thrallColour()
	{
		return new Color(0xB06BFF);
	}

	@ConfigSection(
		name = "Effect colours",
		description = "Colours of poison, burns and other special hits",
		position = 5,
		closedByDefault = true
	)
	String EFFECT_COLOURS = "effect_colours";

	@ConfigItem(
		keyName = "poisonColour",
		name = "Poison",
		description = "Colour of poison hits",
		section = EFFECT_COLOURS,
		position = 0
	)
	default Color poisonColour()
	{
		return new Color(0x7BD944);
	}

	@ConfigItem(
		keyName = "venomColour",
		name = "Venom",
		description = "Colour of venom hits",
		section = EFFECT_COLOURS,
		position = 1
	)
	default Color venomColour()
	{
		return new Color(0x35B58F);
	}

	@ConfigItem(
		keyName = "diseaseColour",
		name = "Disease",
		description = "Colour of disease hits",
		section = EFFECT_COLOURS,
		position = 2
	)
	default Color diseaseColour()
	{
		return new Color(0xC9A23A);
	}

	@ConfigItem(
		keyName = "bleedColour",
		name = "Bleed",
		description = "Colour of bleed hits",
		section = EFFECT_COLOURS,
		position = 3
	)
	default Color bleedColour()
	{
		return new Color(0xD8315B);
	}

	@ConfigItem(
		keyName = "burnColour",
		name = "Burn",
		description = "Colour of burn hits",
		section = EFFECT_COLOURS,
		position = 4
	)
	default Color burnColour()
	{
		return new Color(0xFF6A2B);
	}

	@ConfigItem(
		keyName = "corruptionColour",
		name = "Corruption",
		description = "Colour of corruption hits",
		section = EFFECT_COLOURS,
		position = 5
	)
	default Color corruptionColour()
	{
		return new Color(0xA66BFF);
	}

	@ConfigItem(
		keyName = "prayerColour",
		name = "Prayer drain",
		description = "Colour of prayer drain hits",
		section = EFFECT_COLOURS,
		position = 6
	)
	default Color prayerColour()
	{
		return new Color(0x6FE3E1);
	}

	@ConfigItem(
		keyName = "sanityColour",
		name = "Sanity",
		description = "Colour of sanity hits",
		section = EFFECT_COLOURS,
		position = 7
	)
	default Color sanityColour()
	{
		return new Color(0xD59BFF);
	}

	@ConfigItem(
		keyName = "shieldColour",
		name = "Shield",
		description = "Colour of shield hits",
		section = EFFECT_COLOURS,
		position = 8
	)
	default Color shieldColour()
	{
		return new Color(0x4FD6F2);
	}

	@ConfigItem(
		keyName = "armourColour",
		name = "Armour",
		description = "Colour of armour hits",
		section = EFFECT_COLOURS,
		position = 9
	)
	default Color armourColour()
	{
		return new Color(0xF2A44F);
	}

	@ConfigItem(
		keyName = "chargeColour",
		name = "Charge up",
		description = "Colour of charge up hits",
		section = EFFECT_COLOURS,
		position = 10
	)
	default Color chargeColour()
	{
		return new Color(0xF5EE6B);
	}

	@ConfigItem(
		keyName = "unchargeColour",
		name = "Charge down",
		description = "Colour of charge down hits",
		section = EFFECT_COLOURS,
		position = 11
	)
	default Color unchargeColour()
	{
		return new Color(0xF2F2F2);
	}

	@ConfigItem(
		keyName = "poiseColour",
		name = "Poise",
		description = "Colour of poise hits",
		section = EFFECT_COLOURS,
		position = 12
	)
	default Color poiseColour()
	{
		return new Color(0xC7B299);
	}

	@ConfigSection(
		name = "Other",
		description = "Side panel, and getting on with other plugins",
		position = 6
	)
	String OTHER = "other";

	@ConfigItem(
		keyName = "sidePanel",
		name = "Side panel",
		description = "Show a button in the sidebar for presets and a live preview",
		section = OTHER,
		position = 0
	)
	default boolean sidePanel()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showWhenHidden",
		name = "Show when overheads are hidden",
		description = "Also show numbers on characters whose overheads another plugin hides, such as Hitsplat Customizer.",
		section = OTHER,
		position = 1
	)
	default boolean showWhenHidden()
	{
		return false;
	}

	@Range(max = 20)
	@ConfigItem(
		keyName = "eraseMargin",
		name = "Cleanup margin",
		description = "Raise this if you see edges of the original hitsplats. Lower it if parts of health bars go missing.",
		section = OTHER,
		position = 2
	)
	default int eraseMargin()
	{
		return 2;
	}
}

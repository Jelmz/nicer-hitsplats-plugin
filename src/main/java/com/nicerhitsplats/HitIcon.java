package com.nicerhitsplats;

import java.awt.Color;
import java.awt.image.BufferedImage;

/**
 * Small symbols shown beside a number. They are drawn pixel by pixel, as anything smoother turns to mush at this size.
 */
enum HitIcon
{
	SWORD(
		"............WWW",
		"...........WSSG",
		"..........WSSG.",
		".........WSSG..",
		"........WSSG...",
		".......WSSG....",
		"......WSSG.....",
		".LL..WSSG......",
		".L##WSSG.......",
		"..###SG........",
		"...###.........",
		"..bBD##........",
		".bB..D#D.......",
		"##....DD.......",
		"#D............."),
	BOW(
		"...........SSWW",
		".LLLLLL.....SSS",
		"..T..D#LL...bGG",
		"...T...D#L.b..G",
		"....T...D#b....",
		".....T...b#L...",
		"......T.b.D#L..",
		".......b...DL..",
		"......b.T...#L.",
		".....b...T..DL.",
		"....b.....T..L.",
		".L.b.......T.L.",
		"L#b.........TL.",
		".b#D.........L.",
		"b.D............"),
	WIZARD_HAT(
		".........###...",
		".......L####D..",
		"......L##D.DD..",
		"......L##D.....",
		".....L###D.....",
		".....L#Y##D....",
		"....L#YYY#D....",
		"....L##Y##D....",
		"...L######D....",
		"...L#######D...",
		"...yYYYYYYYy...",
		"..L########D...",
		"LL###########DD",
		".L##########DD.",
		"...DDDDDDDDD..."),
	CANNONBALL(
		".........Y.Y...",
		"..........WY...",
		".........bY.Y..",
		"........b......",
		".....SSSb......",
		"...SSSSSSS.....",
		"..SSWWSSSSG....",
		".SSWWSSSSSGG...",
		".SSWSSSSSSGG...",
		".SSSSSSSSGGG...",
		".SSSSSSSSGGG...",
		"..SSSSSSGGG....",
		"..GSSSGGGGG....",
		"...GGGGGGG.....",
		".....GGG......."),
	SKULL(
		"....LLLLL....",
		"..LLWWWWLL#..",
		".LWWWWWWWLL#.",
		".LWWWWWWWWL#.",
		"LWWWWWWWWWL##",
		"LWKKKWWKKKL##",
		"LWKKKWWKKKL##",
		"LWKKKWWKKKL##",
		".LWWWKKWWL##.",
		".LLWWKKWL###.",
		"..LWWWWWL##..",
		"..LWKWKWL#D..",
		"..LWKWKWL#D..",
		"...LLLL##D..."),
	BOLT(
		".......WYYY..",
		"......WYYY...",
		".....WYYY....",
		".....WYYY....",
		"....WYYY.....",
		"...WYYYYYYYY.",
		"..WYYYYYYYy..",
		"..yyyyWYYy...",
		".....WYYy....",
		".....WYy.....",
		"....WYYy.....",
		"....WYy......",
		"...WYy.......",
		"...Yy........",
		"...y........."),
	STAR(
		".......L.......",
		"......L##......",
		"......L##......",
		".....LL###.....",
		".....LL###.....",
		"LLLLLL######DDD",
		".LLLL######DDD.",
		"..LLL#####DDD..",
		"...LL####DDD...",
		"...LL####DDD...",
		"..LL#######DD..",
		"..LL###.###DD..",
		".LL##.....##DD.",
		".L#.........DD."),
	SHIELD(
		"WSSSSSSSSSSSG",
		"SLLLLL#####DG",
		"SLLL##W####DG",
		"SLL###W###DDG",
		"SL#WWWWWWW#DG",
		"SL####W###DDG",
		"SL####W###DDG",
		"SL####W###DDG",
		".SL###W##DDG.",
		".SL###W##DDG.",
		"..SL#####DG..",
		"...SL###DG...",
		"....SL#DG....",
		".....SDG.....",
		"......G......"),
	HEART(
		"..LLL.....###..",
		".LWWL#...#####.",
		"LWWL###.######D",
		"LWL##########DD",
		"LL###########DD",
		"L############DD",
		".L##########DD.",
		"..#########DD..",
		"...#######DD...",
		"....#####DD....",
		".....###DD.....",
		"......#DD......",
		".......D......."),
	DROP(
		".....L.....",
		".....L#....",
		"....L##....",
		"....L##D...",
		"...L###D...",
		"...L####D..",
		"..L#####D..",
		".L#######D.",
		".LW######D.",
		"LWW#######D",
		"LWW######DD",
		"LW#######DD",
		".L######DD.",
		"..###DDDD..",
		"....DDD...."),
	FLAME(
		".....#......",
		".....##.....",
		"....###.....",
		"....####....",
		"#..##L##..#.",
		"##.#LL###.##",
		"#####YL#####",
		"###LYYL####D",
		"##LLYYYL###D",
		"##LYYYYL###D",
		"##LYWWYYL#DD",
		"###YWWWYL#D.",
		".##LYWWYL#D.",
		"..##LYYL#D..",
		"...######..."),
	SPARKLE(
		".......L.......",
		".......L.......",
		".......L.......",
		"......LL#......",
		"......LW#......",
		".....LLW##.....",
		"...LLLWWW###...",
		"LLLLWWWWWWW####",
		"...L##WWW#DD...",
		".....##W#D.....",
		"......##D......",
		"......##D......",
		".......D.......",
		".......D.......",
		".......D.......");

	private static final Color STEEL = new Color(0xC3CFDB);
	private static final Color DARK_STEEL = new Color(0x7F8FA3);
	private static final Color STRING = new Color(0xF1E9D2);
	private static final Color WOOD = new Color(0xC98A4B);
	private static final Color DARK_WOOD = new Color(0x8A5729);
	private static final Color GOLD = new Color(0xFFD84A);
	private static final Color DARK_GOLD = new Color(0xD19A1E);

	private final String[] rows;
	private final PixelShape shape;

	HitIcon(String... rows)
	{
		this.rows = rows;
		shape = new PixelShape(rows[0].length(), rows.length);
		for (int y = 0; y < rows.length; y++)
		{
			for (int x = 0; x < rows[y].length(); x++)
			{
				shape.set(x, y, rows[y].charAt(x) != '.');
			}
		}
	}

	/**
	 * @return everything the icon covers, whatever the colour
	 */
	PixelShape getShape()
	{
		return shape;
	}

	/**
	 * @param tint the icon's main colour, which some pixels use a lighter or darker shade of
	 * @param times size of each of the icon's pixels
	 */
	void paint(BufferedImage image, int left, int top, int times, Color tint)
	{
		for (int y = 0; y < shape.getHeight() * times; y++)
		{
			for (int x = 0; x < shape.getWidth() * times; x++)
			{
				char pixel = rows[y / times].charAt(x / times);
				if (pixel != '.')
				{
					image.setRGB(left + x, top + y, colour(pixel, tint).getRGB() | 0xFF000000);
				}
			}
		}
	}

	private static Color colour(char pixel, Color tint)
	{
		switch (pixel)
		{
			case 'L':
				return SplatPainter.mix(tint, Color.WHITE, 0.45);
			case 'D':
				return SplatPainter.mix(tint, Color.BLACK, 0.35);
			case 'W':
				return Color.WHITE;
			case 'S':
				return STEEL;
			case 'G':
				return DARK_STEEL;
			case 'K':
				return SplatPainter.OUTLINE;
			case 'T':
				return STRING;
			case 'b':
				return WOOD;
			case 'B':
				return DARK_WOOD;
			case 'Y':
				return GOLD;
			case 'y':
				return DARK_GOLD;
			default:
				return tint;
		}
	}
}

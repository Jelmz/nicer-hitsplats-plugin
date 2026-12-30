package com.nicerhitsplats;

import java.awt.Rectangle;

/**
 * A copy of part of the game's frame, taken so that it can be put back later in the same frame.
 */
class PixelPatch
{
	private final Rectangle area;
	private final int[] saved;

	PixelPatch(int[] pixels, int width, int height, Rectangle wanted)
	{
		area = wanted.intersection(new Rectangle(width, height));
		saved = new int[area.isEmpty() ? 0 : area.width * area.height];
		copy(pixels, width, height, true);
	}

	void restore(int[] pixels, int width, int height)
	{
		copy(pixels, width, height, false);
	}

	private void copy(int[] pixels, int width, int height, boolean save)
	{
		if (saved.length == 0 || area.x + area.width > width || area.y + area.height > height)
		{
			return;
		}

		for (int row = 0; row < area.height; row++)
		{
			int frame = (area.y + row) * width + area.x;
			int patch = row * area.width;
			if (save)
			{
				System.arraycopy(pixels, frame, saved, patch, area.width);
			}
			else
			{
				System.arraycopy(saved, patch, pixels, frame, area.width);
			}
		}
	}
}

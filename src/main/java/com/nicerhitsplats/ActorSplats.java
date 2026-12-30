package com.nicerhitsplats;

/**
 * Mirrors how the game assigns hits to its four on-screen positions, so that we know where each original
 * hitsplat is. The API reports hits but not their position.
 */
class ActorSplats
{
	static final int SLOTS = 4;

	/**
	 * Offsets, in pixels, of each position from the middle of the actor.
	 */
	static final int[] OFFSET_X = {0, 0, -15, 15};
	static final int[] OFFSET_Y = {0, -20, -10, -10};

	private final Splat[] slots = new Splat[SLOTS];
	private int next;

	void add(Splat splat, int cycle)
	{
		if (isEmpty(cycle))
		{
			next = 0;
		}

		for (int i = 0; i < SLOTS; i++)
		{
			int slot = next;
			next = (next + 1) % SLOTS;
			if (get(slot, cycle) == null)
			{
				slots[slot] = splat;
				return;
			}
		}

		// All positions are taken: a bigger hit replaces the smallest one, otherwise it isn't shown
		int smallest = 0;
		for (int i = 1; i < SLOTS; i++)
		{
			if (slots[i].getAmount() < slots[smallest].getAmount())
			{
				smallest = i;
			}
		}
		if (splat.getAmount() > slots[smallest].getAmount())
		{
			slots[smallest] = splat;
		}
	}

	/**
	 * @return the hit we show in a position, or null if there is none
	 */
	Splat getShown(int slot, int cycle)
	{
		Splat splat = slots[slot];
		return splat != null && splat.getShownUntil() > cycle ? splat : null;
	}

	/**
	 * @return whether neither we nor the game have anything left to show
	 */
	boolean isFinished(int cycle)
	{
		for (int i = 0; i < SLOTS; i++)
		{
			if (get(i, cycle) != null || getShown(i, cycle) != null)
			{
				return false;
			}
		}
		return true;
	}

	/**
	 * @return the hit the game shows in a position, or null if there is none
	 */
	Splat get(int slot, int cycle)
	{
		Splat splat = slots[slot];
		return splat != null && splat.getEndCycle() > cycle ? splat : null;
	}

	boolean isEmpty(int cycle)
	{
		for (int i = 0; i < SLOTS; i++)
		{
			if (get(i, cycle) != null)
			{
				return false;
			}
		}
		return true;
	}
}

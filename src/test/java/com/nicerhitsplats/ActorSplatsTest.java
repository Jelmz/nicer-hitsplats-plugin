package com.nicerhitsplats;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class ActorSplatsTest
{
	private final ActorSplats splats = new ActorSplats();

	private static Splat hit(int amount, int endCycle)
	{
		return new Splat(16, amount, Cause.UNKNOWN, false, endCycle, endCycle, 0, 1);
	}

	@Test
	public void fillsPositionsInOrder()
	{
		for (int i = 0; i < ActorSplats.SLOTS; i++)
		{
			splats.add(hit(i + 1, 70), 0);
		}
		for (int i = 0; i < ActorSplats.SLOTS; i++)
		{
			assertEquals(i + 1, splats.get(i, 0).getAmount());
		}
	}

	@Test
	public void keepsMovingOnWhileAnyHitIsShowing()
	{
		splats.add(hit(1, 70), 0);
		splats.add(hit(2, 100), 30);
		splats.add(hit(3, 150), 80);
		assertNull(splats.get(0, 80));
		assertEquals(3, splats.get(2, 80).getAmount());
	}

	@Test
	public void startsAgainOnceEverythingHasExpired()
	{
		splats.add(hit(1, 70), 0);
		assertTrue(splats.isEmpty(70));
		splats.add(hit(2, 170), 100);
		assertEquals(2, splats.get(0, 100).getAmount());
	}

	@Test
	public void onlyABiggerHitReplacesWhenFull()
	{
		for (int amount : new int[]{5, 2, 8, 9})
		{
			splats.add(hit(amount, 70), 0);
		}
		splats.add(hit(1, 70), 0);
		assertEquals(2, splats.get(1, 0).getAmount());
		splats.add(hit(3, 70), 0);
		assertEquals(3, splats.get(1, 0).getAmount());
	}

	@Test
	public void keepsShowingAfterTheGameStops()
	{
		splats.add(new Splat(16, 5, Cause.UNKNOWN, false, 70, 140, 0, 1), 0);
		assertNull(splats.get(0, 100));
		assertEquals(5, splats.getShown(0, 100).getAmount());
		assertTrue(splats.isEmpty(100));
		assertFalse(splats.isFinished(100));
		assertTrue(splats.isFinished(140));
	}
}

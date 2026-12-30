package com.nicerhitsplats;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.runelite.api.Actor;

/**
 * Remembers recent attacks. The game doesn't say what caused a hit, and arrows and spells take a while to land, so a
 * hit is matched to the attack that should be landing closest to that moment.
 */
class AttackLog
{
	/**
	 * How far off, in game ticks, a hit can be from when we expected it.
	 */
	private static final int TOLERANCE = 2;
	private static final int MAX_AGE = 8;
	private static final int MAX_DISTANCE = 10;

	private final List<Attack> attacks = new ArrayList<>();

	@Getter
	@RequiredArgsConstructor
	static class Attack
	{
		/**
		 * Null for a cannon.
		 */
		private final Actor attacker;
		private final Actor target;
		private final AttackStyle style;
		private final int tick;
		private final int landsOn;
		/**
		 * If the style is known for a fact, rather than worked out from what the attacker looks like.
		 */
		private final boolean certain;
		private boolean special;

		/**
		 * Who this has already explained a hit on. One attack can hit several targets, or one target several times.
		 */
		private final Set<Actor> explained = Collections.newSetFromMap(new IdentityHashMap<>());

		/**
		 * Cannons and thralls only ever hit once per attack.
		 */
		boolean isHelper()
		{
			return style == AttackStyle.CANNON || style == AttackStyle.THRALL;
		}
	}

	/**
	 * Adds an attack by a player.
	 */
	void add(Actor attacker, Actor target, AttackStyle style, int distance, boolean certain, int tick)
	{
		boolean special = false;
		for (Attack attack : attacks)
		{
			if (attack.attacker == attacker && attack.tick == tick && !attack.isHelper())
			{
				if (attack.certain && !certain)
				{
					return;
				}
				special = attack.special;
				attacks.remove(attack);
				break;
			}
		}
		Attack attack = new Attack(attacker, target, style, tick, tick + delay(style, distance), certain);
		attack.special = special;
		attacks.add(attack);
	}

	/**
	 * Adds an attack by a cannon or thrall.
	 */
	void addHelper(Actor attacker, Actor target, AttackStyle helper, int tick, int landsOn)
	{
		attacks.add(new Attack(attacker, target, helper, tick, landsOn, true));
	}

	/**
	 * Marks the attack someone made this tick as a special attack.
	 */
	void markSpecial(Actor attacker, int tick)
	{
		for (Attack attack : attacks)
		{
			if (attack.attacker == attacker && attack.tick == tick && !attack.isHelper())
			{
				attack.special = true;
			}
		}
	}

	/**
	 * @return the attack that best explains a hit landing on someone now, or null if there is none
	 */
	Attack find(Actor target, Predicate<Attack> filter, int tick)
	{
		Attack best = null;
		int bestScore = Integer.MAX_VALUE;
		for (Attack attack : attacks)
		{
			int off = Math.abs(attack.landsOn - tick);
			if (off > (attack.style == AttackStyle.CANNON ? 1 : TOLERANCE) || !filter.test(attack))
			{
				continue;
			}
			// With two hits at once, the second is more likely from something that hasn't hit yet. That is worth being
			// one tick off, but not two, as some attacks do hit more than once.
			int score = off * 2 + (attack.explained.contains(target) ? 3 : 0);
			if (score < bestScore || score == bestScore && !attack.isHelper())
			{
				best = attack;
				bestScore = score;
			}
		}

		if (best != null)
		{
			best.explained.add(target);
			if (best.isHelper())
			{
				attacks.remove(best);
			}
		}
		return best;
	}

	void removeOld(int tick)
	{
		attacks.removeIf(attack -> tick - attack.tick > MAX_AGE);
	}

	void clear()
	{
		attacks.clear();
	}

	static int delay(AttackStyle style, int distance)
	{
		int tiles = Math.max(1, Math.min(MAX_DISTANCE, distance));
		switch (style)
		{
			case RANGED:
				return 1 + (3 + tiles) / 6;
			case MAGIC:
				return 1 + (1 + tiles) / 3;
			default:
				return 1;
		}
	}
}

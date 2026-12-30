package com.nicerhitsplats;

import lombok.Value;

/**
 * One hit, as the game is showing it.
 */
@Value
class Splat
{
	int type;
	int amount;
	Cause cause;
	/**
	 * If the player using the client is not involved in it.
	 */
	boolean others;
	/**
	 * Game cycle at which the game stops drawing it.
	 */
	int endCycle;
	/**
	 * Game cycle at which we stop drawing it.
	 */
	int shownUntil;
	long startNanos;
	long durationNanos;
}

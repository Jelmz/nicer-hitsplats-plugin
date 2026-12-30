package com.nicerhitsplats;

import lombok.Value;

/**
 * What a hit was dealt with.
 */
@Value
class Cause
{
	static final Cause UNKNOWN = new Cause(null, false);

	/**
	 * Null if we can't tell, or if it isn't from an attack.
	 */
	AttackStyle style;
	boolean special;
}

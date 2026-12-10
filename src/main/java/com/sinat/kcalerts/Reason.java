package com.sinat.kcalerts;

import lombok.Value;

/** Why a kill count is special, e.g. "Nice" (a meme label) or "Trips" (matching digits). */
@Value
class Reason
{
	String label;

	/**
	 * The label as an alert title: "Nice" becomes "Nice!", but labels that already end in a symbol,
	 * like ¯\_(o_o)_/¯ or "Leet!!", are left alone.
	 */
	String title()
	{
		return Character.isLetterOrDigit(label.charAt(label.length() - 1)) ? label + "!" : label;
	}
}

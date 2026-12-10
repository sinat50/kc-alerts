package com.sinat.kcalerts;

import lombok.Value;

/** One alert, e.g. title "Nice!" with detail "Zulrah KC: 69". */
@Value
class Alert
{
	String title;
	String detail;

	/** Single-line form for the chatbox and desktop notifications. */
	String text()
	{
		return title + " " + detail;
	}
}

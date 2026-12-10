package com.sinat.kcalerts;

import java.util.ArrayList;
import java.util.List;

/**
 * Decides which alerts a kill count produces. Kept free of RuneLite dependencies so it can be unit tested.
 */
final class Alerts
{
	private Alerts()
	{
	}

	/**
	 * @param source what the count is for, e.g. "Zulrah" or "Barrows chest"
	 * @return the alerts to send, in order; empty if the count isn't special
	 */
	static List<Alert> forKillCount(String source, int count, KcAlertsConfig config)
	{
		// Rebuilt per KC message (a few per minute at most) so config edits apply instantly.
		SpecialNumberMatcher matcher = new SpecialNumberMatcher(config);
		List<Alert> alerts = new ArrayList<>(2);

		String reason = matcher.describe(count);
		if (reason != null)
		{
			alerts.add(new Alert(exclaim(reason), String.format("%s KC: %,d", source, count)));
		}

		if (config.warnBefore())
		{
			int next = count + 1;
			String nextReason = matcher.describe(next);
			if (nextReason != null)
			{
				alerts.add(new Alert("Heads up!", String.format("Next %s KC is %,d (%s)", source, next, nextReason)));
			}
		}

		return alerts;
	}

	/** "Nice" becomes "Nice!", but labels like ¯\_(o_o)_/¯ or "Leet!!" are left alone. */
	static String exclaim(String reason)
	{
		return Character.isLetterOrDigit(reason.charAt(reason.length() - 1)) ? reason + "!" : reason;
	}
}

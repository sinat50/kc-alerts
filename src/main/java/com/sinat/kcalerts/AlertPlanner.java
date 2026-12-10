package com.sinat.kcalerts;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Decides which alerts a kill count produces. Kept free of RuneLite dependencies so it can be unit tested.
 */
final class AlertPlanner
{
	private AlertPlanner()
	{
	}

	/**
	 * @return the alerts to send, in order; empty if neither this count nor (with heads-up on) the next is special
	 */
	static List<Alert> alertsFor(KillCountParser.KillCount kc, KcAlertsConfig config)
	{
		// Rebuilt per KC message (a few per minute at most) so config edits apply instantly.
		SpecialNumberMatcher matcher = new SpecialNumberMatcher(config);
		List<Alert> alerts = new ArrayList<>(2);

		matcher.describe(kc.getCount()).ifPresent(reason ->
			alerts.add(new Alert(reason.title(), String.format("%s KC: %,d", kc.getSource(), kc.getCount()))));

		if (config.warnBefore())
		{
			int next = kc.getCount() + 1;
			Optional<Reason> nextReason = matcher.describe(next);
			nextReason.ifPresent(reason -> alerts.add(new Alert("Heads up!",
				String.format("Next %s KC is %,d (%s)", kc.getSource(), next, reason.getLabel()))));
		}

		return alerts;
	}
}

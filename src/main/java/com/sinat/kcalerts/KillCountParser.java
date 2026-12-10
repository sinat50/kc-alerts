package com.sinat.kcalerts;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.Value;

/**
 * Pulls the boss name and kill count out of the game's own KC chat messages.
 * Kept free of RuneLite dependencies so it can be unit tested on its own.
 */
final class KillCountParser
{
	/*
	 * Same pattern RuneLite's built-in Chat Commands plugin uses to record !kc. It runs on the raw message
	 * (colour tags intact) and requires the count to be coloured, which keeps it from matching unrelated
	 * "Your ... is: 5" messages. Examples (tags omitted):
	 *   Your Zulrah kill count is: 420.
	 *   Your Barrows chest count is: 69.
	 *   Your completed Chambers of Xeric count is: 222.
	 *   Your completion count for Tempoross is: 50.
	 *   Your subdued Wintertodt count is: 500.
	 *   Your Seers' Village Rooftop lap count is: 111.
	 */
	private static final Pattern KC_PATTERN = Pattern.compile(
		"Your (?:completion count for |subdued |completed )?(?:<col=[0-9a-f]{6}>)?(?<boss>.+?)(?:</col>)? "
			+ "(?<post>(?:(?:kill|harvest|lap|completion|success|Total Ticket) )?(?:count )?)is: ?"
			+ "(?:<col=[0-9a-f]{6}>|@.+?@)(?<kc>[0-9,]+)</col>");

	private static final Pattern TAG = Pattern.compile("<[^>]*>");

	@Value
	static class KillCount
	{
		String boss;
		int count;
		/** True for agility course lap counts rather than a boss/activity. */
		boolean lap;
	}

	private KillCountParser()
	{
	}

	/**
	 * @param message the raw chat message, colour tags included
	 * @return the parsed kill count, or null if this isn't a KC message
	 */
	static KillCount parse(String message)
	{
		if (message == null)
		{
			return null;
		}

		Matcher m = KC_PATTERN.matcher(message);
		if (!m.find())
		{
			return null;
		}

		int count;
		try
		{
			count = Integer.parseInt(m.group("kc").replace(",", ""));
		}
		catch (NumberFormatException e)
		{
			return null;
		}

		String boss = TAG.matcher(m.group("boss")).replaceAll("").trim();
		boolean lap = m.group("post").startsWith("lap ");
		return new KillCount(boss, count, lap);
	}
}

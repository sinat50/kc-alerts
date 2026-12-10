package com.sinat.kcalerts;

import java.util.Optional;
import java.util.OptionalInt;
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
	 * "Your ... is: 5" messages. The "suffix" group is the wording between the name and "is:", e.g.
	 * "kill count " or "lap count ". Examples (tags omitted):
	 *   Your Zulrah kill count is: 420.
	 *   Your Barrows chest count is: 69.
	 *   Your completed Chambers of Xeric count is: 222.
	 *   Your completion count for Tempoross is: 50.
	 *   Your subdued Wintertodt count is: 500.
	 *   Your Seers' Village Rooftop lap count is: 111.
	 */
	private static final Pattern KC_PATTERN = Pattern.compile(
		"Your (?:completion count for |subdued |completed )?(?:<col=[0-9a-f]{6}>)?(?<source>.+?)(?:</col>)? "
			+ "(?<suffix>(?:(?:kill|harvest|lap|completion|success|Total Ticket) )?(?:count )?)is: ?"
			+ "(?:<col=[0-9a-f]{6}>|@.+?@)(?<count>[0-9,]+)</col>");

	private static final Pattern TAG = Pattern.compile("<[^>]*>");

	@Value
	static class KillCount
	{
		/** What the count is for: a boss, raid, minigame or agility course, e.g. "Barrows chest". */
		String source;
		int count;
		/** True for agility course lap counts rather than a boss/activity. */
		boolean lap;
	}

	private KillCountParser()
	{
	}

	/**
	 * @param message the raw chat message, colour tags included
	 * @return the parsed kill count, or empty if this isn't a KC message
	 */
	static Optional<KillCount> parse(String message)
	{
		if (message == null)
		{
			return Optional.empty();
		}

		Matcher m = KC_PATTERN.matcher(message);
		if (!m.find())
		{
			return Optional.empty();
		}

		OptionalInt count = parseCount(m.group("count"));
		if (!count.isPresent())
		{
			return Optional.empty();
		}

		String source = TAG.matcher(m.group("source")).replaceAll("").trim();
		boolean lap = m.group("suffix").startsWith("lap ");
		return Optional.of(new KillCount(source, count.getAsInt(), lap));
	}

	/** Parses a count as the game writes it, e.g. "1,337"; empty if it isn't a number. */
	static OptionalInt parseCount(String text)
	{
		try
		{
			return OptionalInt.of(Integer.parseInt(text.trim().replace(",", "")));
		}
		catch (NumberFormatException e)
		{
			return OptionalInt.empty();
		}
	}
}

package com.sinat.kcalerts;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;

/**
 * Pure number logic: decides whether a kill count is "special" and why, based on the user's settings.
 * Kept free of RuneLite dependencies so it can be unit tested on its own.
 */
final class SpecialNumberMatcher
{
	/** Internet names for a number made of one repeated digit, indexed by digit count. */
	private static final String[] MATCHING_DIGIT_NAMES = {
		null, null, "Dubs", "Trips", "Quads", "Quints", "Sextuple", "Septuple", "Octuple",
	};

	/** Shortest number that can count as matching digits, a straight or a palindrome. */
	private static final int MIN_PATTERN_DIGITS = 2;

	private static final int MIN_STRAIGHT_DIGITS = 3;

	private final KcAlertsConfig config;
	private final Map<Integer, String> memeNumbers;

	SpecialNumberMatcher(KcAlertsConfig config)
	{
		this.config = config;
		this.memeNumbers = parseMemeList(config.memeList());
	}

	/**
	 * @return why the count is special (e.g. "Nice" or "Trips"), or empty if it's an ordinary number
	 */
	Optional<Reason> describe(int count)
	{
		if (count <= 0)
		{
			return Optional.empty();
		}

		if (config.memeEnabled() && memeNumbers.containsKey(count))
		{
			String label = memeNumbers.get(count);
			return reason(label.isEmpty() ? "Meme number" : label);
		}

		String digits = Integer.toString(count);

		if (config.matchingDigitsEnabled() && hasAtLeast(digits, config.matchingDigitsMinDigits())
			&& isMatchingDigits(digits))
		{
			return reason(matchingDigitName(digits.length()));
		}

		if (config.straightsEnabled() && hasAtLeast(digits, MIN_STRAIGHT_DIGITS) && isStraight(digits))
		{
			return reason("Straight");
		}

		if (config.palindromeEnabled() && hasAtLeast(digits, config.palindromeMinDigits()) && isPalindrome(digits))
		{
			return reason("Palindrome");
		}

		int interval = config.roundInterval();
		if (config.roundEnabled() && interval > 0 && count % interval == 0)
		{
			return reason("Milestone");
		}

		return Optional.empty();
	}

	private static Optional<Reason> reason(String label)
	{
		return Optional.of(new Reason(label));
	}

	/**
	 * Length check shared by the digit patterns. Never below 2, since saved settings can bypass @Range.
	 */
	private static boolean hasAtLeast(String digits, int minDigits)
	{
		return digits.length() >= Math.max(MIN_PATTERN_DIGITS, minDigits);
	}

	/** 2 digits is "Dubs", 3 is "Trips", 4 is "Quads" and so on. */
	static String matchingDigitName(int digitCount)
	{
		return digitCount < MATCHING_DIGIT_NAMES.length ? MATCHING_DIGIT_NAMES[digitCount] : digitCount + " of a kind";
	}

	/** Every digit the same: 222, 5555. */
	static boolean isMatchingDigits(String digits)
	{
		for (int i = 1; i < digits.length(); i++)
		{
			if (digits.charAt(i) != digits.charAt(0))
			{
				return false;
			}
		}
		return true;
	}

	/** Consecutive digits counting up or down: 123, 4567, 987, 6543. */
	static boolean isStraight(String digits)
	{
		int step = digits.charAt(1) - digits.charAt(0);
		if (step != 1 && step != -1)
		{
			return false;
		}
		for (int i = 2; i < digits.length(); i++)
		{
			if (digits.charAt(i) - digits.charAt(i - 1) != step)
			{
				return false;
			}
		}
		return true;
	}

	/** Reads the same backwards: 1221, 12321. */
	static boolean isPalindrome(String digits)
	{
		return new StringBuilder(digits).reverse().toString().equals(digits);
	}

	/**
	 * Parses "69:Nice, 420:Blaze it, 666" into {69=Nice, 420=Blaze it, 666=""}.
	 * Bad entries are skipped rather than breaking the whole list.
	 */
	static Map<Integer, String> parseMemeList(String list)
	{
		Map<Integer, String> memes = new LinkedHashMap<>();
		if (list == null)
		{
			return memes;
		}
		for (String entry : list.split("[,\\n]"))
		{
			entry = entry.trim();
			if (entry.isEmpty())
			{
				continue;
			}
			String number = entry;
			String label = "";
			int colon = entry.indexOf(':');
			if (colon >= 0)
			{
				number = entry.substring(0, colon);
				label = entry.substring(colon + 1).trim();
			}
			OptionalInt count = KillCountParser.parseCount(number);
			if (count.isPresent() && count.getAsInt() > 0)
			{
				memes.put(count.getAsInt(), label);
			}
		}
		return memes;
	}
}

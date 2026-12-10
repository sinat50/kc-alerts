package com.sinat.kcalerts;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Pure number logic: decides whether a kill count is "special" and why, based on the user's settings.
 * Kept free of RuneLite dependencies so it can be unit tested on its own.
 */
final class SpecialNumberMatcher
{
	private final KcAlertsConfig config;
	private final Map<Integer, String> memeNumbers;

	SpecialNumberMatcher(KcAlertsConfig config)
	{
		this.config = config;
		this.memeNumbers = parseMemeList(config.memeList());
	}

	/**
	 * @return a short reason like "Nice" or "Repdigit", or null if the number isn't special.
	 */
	String describe(int kc)
	{
		if (kc <= 0)
		{
			return null;
		}

		if (config.memeEnabled() && memeNumbers.containsKey(kc))
		{
			String label = memeNumbers.get(kc);
			return label.isEmpty() ? "Meme number" : label;
		}

		String s = Integer.toString(kc);

		if (config.repdigitEnabled() && s.length() >= Math.max(2, config.repdigitMinDigits()) && isRepdigit(s))
		{
			return "Repdigit";
		}

		if (config.sequentialEnabled() && s.length() >= 3 && isSequential(s))
		{
			return "Straight";
		}

		if (config.palindromeEnabled() && s.length() >= Math.max(2, config.palindromeMinDigits()) && isPalindrome(s))
		{
			return "Palindrome";
		}

		int interval = config.roundInterval();
		if (config.roundEnabled() && interval > 0 && kc % interval == 0)
		{
			return "Milestone";
		}

		return null;
	}

	static boolean isRepdigit(String s)
	{
		for (int i = 1; i < s.length(); i++)
		{
			if (s.charAt(i) != s.charAt(0))
			{
				return false;
			}
		}
		return true;
	}

	/** 123, 4567, 987, 6543 etc. */
	static boolean isSequential(String s)
	{
		int step = s.charAt(1) - s.charAt(0);
		if (step != 1 && step != -1)
		{
			return false;
		}
		for (int i = 2; i < s.length(); i++)
		{
			if (s.charAt(i) - s.charAt(i - 1) != step)
			{
				return false;
			}
		}
		return true;
	}

	static boolean isPalindrome(String s)
	{
		return new StringBuilder(s).reverse().toString().equals(s);
	}

	/**
	 * Parses "69:Nice, 420:Blaze it, 666" into {69=Nice, 420=Blaze it, 666=""}.
	 * Bad entries are skipped rather than breaking the whole list.
	 */
	static Map<Integer, String> parseMemeList(String list)
	{
		Map<Integer, String> out = new LinkedHashMap<>();
		if (list == null)
		{
			return out;
		}
		for (String entry : list.split("[,\\n]"))
		{
			entry = entry.trim();
			if (entry.isEmpty())
			{
				continue;
			}
			String num = entry;
			String label = "";
			int colon = entry.indexOf(':');
			if (colon >= 0)
			{
				num = entry.substring(0, colon).trim();
				label = entry.substring(colon + 1).trim();
			}
			try
			{
				int n = Integer.parseInt(num);
				if (n > 0)
				{
					out.put(n, label);
				}
			}
			catch (NumberFormatException ignored)
			{
				// skip junk entries
			}
		}
		return out;
	}
}

package com.sinat.kcalerts;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Pure number logic: decides whether a kill count is "special" and why.
 * Kept free of RuneLite dependencies so it can be unit tested on its own.
 */
public final class MilestoneMatcher
{
	private final boolean memeEnabled;
	private final Map<Integer, String> memeNumbers;
	private final boolean repdigitEnabled;
	private final int repdigitMinDigits;
	private final boolean sequentialEnabled;
	private final boolean palindromeEnabled;
	private final int palindromeMinDigits;
	private final boolean roundEnabled;
	private final int roundInterval;

	public MilestoneMatcher(
		boolean memeEnabled, String memeList,
		boolean repdigitEnabled, int repdigitMinDigits,
		boolean sequentialEnabled,
		boolean palindromeEnabled, int palindromeMinDigits,
		boolean roundEnabled, int roundInterval)
	{
		this.memeEnabled = memeEnabled;
		this.memeNumbers = parseMemeList(memeList);
		this.repdigitEnabled = repdigitEnabled;
		this.repdigitMinDigits = Math.max(2, repdigitMinDigits);
		this.sequentialEnabled = sequentialEnabled;
		this.palindromeEnabled = palindromeEnabled;
		this.palindromeMinDigits = Math.max(2, palindromeMinDigits);
		this.roundEnabled = roundEnabled;
		this.roundInterval = roundInterval;
	}

	/**
	 * @return a short reason like "Nice" or "Repdigit", or null if the number isn't special.
	 */
	public String describe(int kc)
	{
		if (kc <= 0)
		{
			return null;
		}

		if (memeEnabled && memeNumbers.containsKey(kc))
		{
			String label = memeNumbers.get(kc);
			return label.isEmpty() ? "Meme number" : label;
		}

		String s = Integer.toString(kc);

		if (repdigitEnabled && s.length() >= repdigitMinDigits && isRepdigit(s))
		{
			return "Repdigit";
		}

		if (sequentialEnabled && s.length() >= 3 && isSequential(s))
		{
			return "Straight";
		}

		if (palindromeEnabled && s.length() >= palindromeMinDigits && isPalindrome(s))
		{
			return "Palindrome";
		}

		if (roundEnabled && roundInterval > 0 && kc % roundInterval == 0)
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

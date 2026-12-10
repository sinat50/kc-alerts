package com.sinat.kcalerts;

/**
 * A KcAlertsConfig for tests: starts with the real defaults (what a fresh install sees),
 * and each test changes only the fields it cares about.
 */
class TestConfig implements KcAlertsConfig
{
	private static final KcAlertsConfig DEFAULTS = new KcAlertsConfig()
	{
	};

	boolean memeEnabled = DEFAULTS.memeEnabled();
	String memeList = DEFAULTS.memeList();
	boolean matchingDigitsEnabled = DEFAULTS.matchingDigitsEnabled();
	int matchingDigitsMinDigits = DEFAULTS.matchingDigitsMinDigits();
	boolean straightsEnabled = DEFAULTS.straightsEnabled();
	boolean palindromeEnabled = DEFAULTS.palindromeEnabled();
	int palindromeMinDigits = DEFAULTS.palindromeMinDigits();
	boolean roundEnabled = DEFAULTS.roundEnabled();
	int roundInterval = DEFAULTS.roundInterval();
	boolean warnBefore = DEFAULTS.warnBefore();

	@Override
	public boolean memeEnabled()
	{
		return memeEnabled;
	}

	@Override
	public String memeList()
	{
		return memeList;
	}

	@Override
	public boolean matchingDigitsEnabled()
	{
		return matchingDigitsEnabled;
	}

	@Override
	public int matchingDigitsMinDigits()
	{
		return matchingDigitsMinDigits;
	}

	@Override
	public boolean straightsEnabled()
	{
		return straightsEnabled;
	}

	@Override
	public boolean palindromeEnabled()
	{
		return palindromeEnabled;
	}

	@Override
	public int palindromeMinDigits()
	{
		return palindromeMinDigits;
	}

	@Override
	public boolean roundEnabled()
	{
		return roundEnabled;
	}

	@Override
	public int roundInterval()
	{
		return roundInterval;
	}

	@Override
	public boolean warnBefore()
	{
		return warnBefore;
	}
}

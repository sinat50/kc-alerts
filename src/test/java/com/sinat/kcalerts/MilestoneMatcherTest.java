package com.sinat.kcalerts;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public class MilestoneMatcherTest
{
	private static final String MEMES = "69:Nice, 420:Blaze it, 666, 1337:Leet";

	private final MilestoneMatcher defaults = new MilestoneMatcher(
		true, MEMES, true, 3, true, false, 4, false, 100);

	@Test
	public void memes()
	{
		assertEquals("Nice", defaults.describe(69));
		assertEquals("Blaze it", defaults.describe(420));
		assertEquals("Meme number", defaults.describe(666)); // meme list wins over repdigit
		assertEquals("Leet", defaults.describe(1337));
	}

	@Test
	public void repdigits()
	{
		assertEquals("Repdigit", defaults.describe(222));
		assertEquals("Repdigit", defaults.describe(5555));
		assertNull(defaults.describe(22)); // below min digits
		assertNull(defaults.describe(7));
	}

	@Test
	public void straights()
	{
		assertEquals("Straight", defaults.describe(123));
		assertEquals("Straight", defaults.describe(6543));
		assertNull(defaults.describe(135));
		assertNull(defaults.describe(12)); // too short
	}

	@Test
	public void ordinaryNumbers()
	{
		assertNull(defaults.describe(100));
		assertNull(defaults.describe(421));
		assertNull(defaults.describe(0));
	}

	@Test
	public void optionalPatterns()
	{
		MilestoneMatcher all = new MilestoneMatcher(true, "", true, 2, true, true, 4, true, 500);
		assertEquals("Repdigit", all.describe(11));
		assertEquals("Palindrome", all.describe(1221));
		assertNull(all.describe(121)); // palindrome too short
		assertEquals("Milestone", all.describe(1500));
	}

	@Test
	public void parseIsForgiving()
	{
		assertEquals(3, MilestoneMatcher.parseMemeList("69, banana, 420:x,, 1000, -5").size());
	}

	@Test
	public void defaultMemeList()
	{
		String defaults = new KcAlertsConfig()
		{
		}.memeList();
		MilestoneMatcher m = new MilestoneMatcher(true, defaults, false, 3, false, false, 4, false, 100);
		assertEquals("\u00af\\_(o_o)_/\u00af", m.describe(67));
		assertEquals("Nice", m.describe(69));
		assertNull(m.describe(68));
	}

	@Test
	public void exclaim()
	{
		assertEquals("Nice!", KcAlertsPlugin.exclaim("Nice"));
		assertEquals("Repdigit!", KcAlertsPlugin.exclaim("Repdigit"));
		assertEquals("\u00af\\_(\u30c4)_/\u00af", KcAlertsPlugin.exclaim("\u00af\\_(\u30c4)_/\u00af"));
	}
}

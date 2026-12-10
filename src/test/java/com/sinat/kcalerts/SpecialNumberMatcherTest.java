package com.sinat.kcalerts;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public class SpecialNumberMatcherTest
{
	private final TestConfig config = new TestConfig();

	/** The reason's label, or null for an ordinary number (keeps the assertions short). */
	private String describe(int count)
	{
		return new SpecialNumberMatcher(config).describe(count).map(Reason::getLabel).orElse(null);
	}

	@Test
	public void defaultMemeList()
	{
		assertEquals("¯\\_(o_o)_/¯", describe(67));
		assertEquals("Nice", describe(69));
		assertEquals("Blaze it", describe(420));
		assertEquals("Spooky", describe(666)); // meme list wins over matching digits
		assertNull(describe(68));
	}

	@Test
	public void unlabelledMemeNumber()
	{
		config.memeList = "69:Nice, 666";
		assertEquals("Meme number", describe(666));
	}

	@Test
	public void memesCanBeTurnedOff()
	{
		config.memeEnabled = false;
		assertNull(describe(69));
	}

	@Test
	public void matchingDigitsAreNamedByLength()
	{
		assertEquals("Trips", describe(222));
		assertEquals("Quads", describe(5555));
		assertEquals("Quints", describe(77777));
		assertEquals("Sextuple", describe(111111));
		assertNull(describe(22)); // below the default 3-digit minimum
		assertNull(describe(7));

		config.matchingDigitsMinDigits = 2;
		assertEquals("Dubs", describe(22));
	}

	@Test
	public void matchingDigitNamesBeyondTheList()
	{
		assertEquals("Octuple", SpecialNumberMatcher.matchingDigitName(8));
		assertEquals("9 of a kind", SpecialNumberMatcher.matchingDigitName(9));
	}

	@Test
	public void straights()
	{
		assertEquals("Straight", describe(123));
		assertEquals("Straight", describe(6543));
		assertNull(describe(135));
		assertNull(describe(12)); // too short
	}

	@Test
	public void ordinaryNumbers()
	{
		assertNull(describe(100)); // round milestones are off by default
		assertNull(describe(421));
		assertNull(describe(0));
	}

	@Test
	public void palindromesWhenEnabled()
	{
		assertNull(describe(1221)); // off by default

		config.palindromeEnabled = true;
		assertEquals("Palindrome", describe(1221));
		assertNull(describe(121)); // below the default 4-digit minimum
	}

	@Test
	public void roundMilestonesWhenEnabled()
	{
		config.roundEnabled = true;
		config.roundInterval = 500;
		assertEquals("Milestone", describe(1500));
		assertNull(describe(1501));
	}

	@Test
	public void parseIsForgiving()
	{
		assertEquals(3, SpecialNumberMatcher.parseMemeList("69, banana, 420:x,, 1000, -5").size());
	}
}

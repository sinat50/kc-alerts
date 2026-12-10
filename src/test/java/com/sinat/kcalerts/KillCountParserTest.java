package com.sinat.kcalerts;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class KillCountParserTest
{
	@Test
	public void bossKillCounts()
	{
		assertKc("Your Zulrah kill count is: <col=ff0000>420</col>.", "Zulrah", 420);
		assertKc("Your Barrows chest count is: <col=ff0000>69</col>.", "Barrows chest", 69);
		assertKc("Your Gauntlet completion count is: <col=ff0000>50</col>.", "Gauntlet", 50);
		assertKc("Your Hespori harvest count is: <col=ff0000>77</col>.", "Hespori", 77);
	}

	@Test
	public void prefixedForms()
	{
		assertKc("Your completed Chambers of Xeric count is: <col=ff0000>222</col>.", "Chambers of Xeric", 222);
		assertKc("Your completed Tombs of Amascut: Expert Mode count is: <col=ff0000>5</col>.",
			"Tombs of Amascut: Expert Mode", 5);
		assertKc("Your subdued Wintertodt count is: <col=ff0000>1,337</col>.", "Wintertodt", 1337);
		// No "count" after the name: the old tag-stripping pattern missed this one
		assertKc("Your completion count for Tempoross is: <col=ff0000>69</col>.", "Tempoross", 69);
	}

	@Test
	public void colouredBossName()
	{
		assertKc("Your <col=ff0000>Vorkath</col> kill count is: <col=ff0000>111</col>.", "Vorkath", 111);
	}

	@Test
	public void agilityLapsAreFlagged()
	{
		KillCountParser.KillCount kc = KillCountParser.parse(
			"Your Seers' Village Rooftop lap count is: <col=ff0000>111</col>.").orElseThrow(AssertionError::new);
		assertEquals("Seers' Village Rooftop", kc.getSource());
		assertEquals(111, kc.getCount());
		assertTrue(kc.isLap());
		assertFalse(KillCountParser.parse("Your Zulrah kill count is: <col=ff0000>1</col>.").get().isLap());
	}

	@Test
	public void ignoresOtherMessages()
	{
		assertFalse(KillCountParser.parse("You have a funny feeling like you're being followed.").isPresent());
		// Plain number with no colour tag: not a game KC message
		assertFalse(KillCountParser.parse("Your Zulrah kill count is: 420.").isPresent());
		// Our own alert text must never re-trigger the parser
		assertFalse(KillCountParser.parse("[KC Alerts] Nice! Zulrah KC: 69").isPresent());
		assertFalse(KillCountParser.parse(null).isPresent());
	}

	@Test
	public void parseCount()
	{
		assertEquals(1337, KillCountParser.parseCount("1,337").getAsInt());
		assertEquals(69, KillCountParser.parseCount(" 69 ").getAsInt());
		assertFalse(KillCountParser.parseCount("banana").isPresent());
	}

	private static void assertKc(String msg, String source, int count)
	{
		KillCountParser.KillCount kc = KillCountParser.parse(msg).orElseThrow(() -> new AssertionError(msg));
		assertEquals(source, kc.getSource());
		assertEquals(count, kc.getCount());
		assertFalse(kc.isLap());
	}
}

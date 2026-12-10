package com.sinat.kcalerts;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.Test;

public class AlertPlannerTest
{
	private final TestConfig config = new TestConfig();

	private List<Alert> alertsFor(String source, int count)
	{
		return AlertPlanner.alertsFor(new KillCountParser.KillCount(source, count, false), config);
	}

	@Test
	public void specialKillCount()
	{
		assertEquals(Collections.singletonList(new Alert("Nice!", "Zulrah KC: 69")), alertsFor("Zulrah", 69));
	}

	@Test
	public void tripsAlert()
	{
		assertEquals(Collections.singletonList(new Alert("Trips!", "Vorkath KC: 222")), alertsFor("Vorkath", 222));
	}

	@Test
	public void symbolLabelGetsNoExclamationMark()
	{
		assertEquals("¯\\_(o_o)_/¯", alertsFor("Zulrah", 67).get(0).getTitle());
	}

	@Test
	public void ordinaryKillCount()
	{
		assertTrue(alertsFor("Zulrah", 70).isEmpty());
	}

	@Test
	public void largeCountsGetThousandsSeparators()
	{
		assertEquals("Vorkath KC: 1,337", alertsFor("Vorkath", 1337).get(0).getDetail());
	}

	@Test
	public void headsUpIsOffByDefault()
	{
		assertTrue(alertsFor("Zulrah", 68).isEmpty());
	}

	@Test
	public void headsUpWarnsAboutTheNextKill()
	{
		config.warnBefore = true;
		assertEquals(Collections.singletonList(new Alert("Heads up!", "Next Zulrah KC is 69 (Nice)")),
			alertsFor("Zulrah", 68));
	}

	@Test
	public void specialKillAndSpecialNextKill()
	{
		// 122 is made special via the meme list, and the next kill (123) is a straight
		config.warnBefore = true;
		config.memeList = "122:Twenty-two";
		assertEquals(Arrays.asList(
				new Alert("Twenty-two!", "Zulrah KC: 122"),
				new Alert("Heads up!", "Next Zulrah KC is 123 (Straight)")),
			alertsFor("Zulrah", 122));
	}
}

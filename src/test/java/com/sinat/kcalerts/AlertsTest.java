package com.sinat.kcalerts;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import org.junit.Test;

public class AlertsTest
{
	private final TestConfig config = new TestConfig();

	@Test
	public void specialKillCount()
	{
		assertEquals(Collections.singletonList(new Alert("Nice!", "Zulrah KC: 69")),
			Alerts.forKillCount("Zulrah", 69, config));
	}

	@Test
	public void tripsAlert()
	{
		assertEquals(Collections.singletonList(new Alert("Trips!", "Vorkath KC: 222")),
			Alerts.forKillCount("Vorkath", 222, config));
	}

	@Test
	public void ordinaryKillCount()
	{
		assertTrue(Alerts.forKillCount("Zulrah", 70, config).isEmpty());
	}

	@Test
	public void largeCountsGetThousandsSeparators()
	{
		assertEquals("Vorkath KC: 1,337", Alerts.forKillCount("Vorkath", 1337, config).get(0).getDetail());
	}

	@Test
	public void headsUpIsOffByDefault()
	{
		assertTrue(Alerts.forKillCount("Zulrah", 68, config).isEmpty());
	}

	@Test
	public void headsUpWarnsAboutTheNextKill()
	{
		config.warnBefore = true;
		assertEquals(Collections.singletonList(new Alert("Heads up!", "Next Zulrah KC is 69 (Nice)")),
			Alerts.forKillCount("Zulrah", 68, config));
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
			Alerts.forKillCount("Zulrah", 122, config));
	}

	@Test
	public void exclaim()
	{
		assertEquals("Nice!", Alerts.exclaim("Nice"));
		assertEquals("Trips!", Alerts.exclaim("Trips"));
		assertEquals("Leet!!", Alerts.exclaim("Leet!!"));
		// The 67 default ends in a symbol, so it's left as-is rather than becoming ¯\_(o_o)_/¯!
		assertEquals("¯\\_(o_o)_/¯", Alerts.exclaim("¯\\_(o_o)_/¯"));
	}
}

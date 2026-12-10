package com.sinat.kcalerts;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class ReasonTest
{
	@Test
	public void wordsGetAnExclamationMark()
	{
		assertEquals("Nice!", new Reason("Nice").title());
		assertEquals("Trips!", new Reason("Trips").title());
	}

	@Test
	public void labelsEndingInASymbolAreLeftAlone()
	{
		assertEquals("Leet!!", new Reason("Leet!!").title());
		// The 67 default: ¯\_(o_o)_/¯ rather than ¯\_(o_o)_/¯!
		assertEquals("¯\\_(o_o)_/¯", new Reason("¯\\_(o_o)_/¯").title());
	}
}

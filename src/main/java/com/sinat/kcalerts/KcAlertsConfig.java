package com.sinat.kcalerts;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;
import net.runelite.client.config.Notification;
import net.runelite.client.config.Range;

@ConfigGroup(KcAlertsConfig.GROUP)
public interface KcAlertsConfig extends Config
{
	String GROUP = "kcalerts";

	@ConfigSection(name = "Numbers", description = "Which kill counts count as special", position = 0)
	String numbersSection = "numbers";

	@ConfigSection(name = "Alerts", description = "How you get told", position = 1)
	String alertsSection = "alerts";

	// ---- Numbers ----

	@ConfigItem(keyName = "memeEnabled", name = "Meme numbers", description = "Alert on the numbers in the list below",
		section = numbersSection, position = 0)
	default boolean memeEnabled()
	{
		return true;
	}

	@ConfigItem(keyName = "memeList", name = "Meme list",
		description = "Comma-separated. Optional label after a colon, e.g. 69:Nice, 420:Blaze it",
		section = numbersSection, position = 1)
	default String memeList()
	{
		return "67:¯\\_(o_o)_/¯, 69:Nice, 420:Blaze it, 666:Spooky, 777:Jackpot, 1337:Leet, 6969:Double nice, 8008:Calculator, 42069:Legendary";
	}

	@ConfigItem(keyName = "repdigitEnabled", name = "Matching digits", description = "Dubs, trips, quads: the same digit repeated, like 222 or 5555",
		section = numbersSection, position = 2)
	default boolean matchingDigitsEnabled()
	{
		return true;
	}

	@Range(min = 2, max = 6)
	@ConfigItem(keyName = "repdigitMinDigits", name = "Min matching digits",
		description = "2 = also alert on dubs (11, 22, 33...); 3 = start at trips (111)",
		section = numbersSection, position = 3)
	default int matchingDigitsMinDigits()
	{
		return 3;
	}

	@ConfigItem(keyName = "sequentialEnabled", name = "Straights", description = "Runs like 123, 1234, 987, 6543",
		section = numbersSection, position = 4)
	default boolean straightsEnabled()
	{
		return true;
	}

	@ConfigItem(keyName = "palindromeEnabled", name = "Palindromes", description = "Reads the same backwards, like 1221 or 12321",
		section = numbersSection, position = 5)
	default boolean palindromeEnabled()
	{
		return false;
	}

	@Range(min = 2, max = 6)
	@ConfigItem(keyName = "palindromeMinDigits", name = "Palindrome min digits", description = "Shortest palindrome to alert on",
		section = numbersSection, position = 6)
	default int palindromeMinDigits()
	{
		return 4;
	}

	@ConfigItem(keyName = "roundEnabled", name = "Round milestones", description = "Every N kills (100, 200, 300...)",
		section = numbersSection, position = 7)
	default boolean roundEnabled()
	{
		return false;
	}

	@Range(min = 1)
	@ConfigItem(keyName = "roundInterval", name = "Round interval", description = "Alert every this many kills",
		section = numbersSection, position = 8)
	default int roundInterval()
	{
		return 100;
	}

	// ---- Alerts ----

	@ConfigItem(keyName = "chatMessage", name = "Chat message", description = "Post a highlighted message in the chatbox",
		section = alertsSection, position = 0)
	default boolean chatMessage()
	{
		return true;
	}

	@ConfigItem(keyName = "notification", name = "Desktop notification",
		description = "Send a RuneLite notification. Right-click the toggle to customise sound, flash, etc.",
		section = alertsSection, position = 1)
	default Notification notification()
	{
		return Notification.ON;
	}

	@ConfigItem(keyName = "popup", name = "Pop-up",
		description = "Show the game's notification pop-up, like the collection log one",
		section = alertsSection, position = 2)
	default boolean popup()
	{
		return true;
	}

	@ConfigItem(keyName = "warnBefore", name = "Heads-up one kill early",
		description = "Tell you when your NEXT kill will be special, so you can get your screenshot ready",
		section = alertsSection, position = 3)
	default boolean warnBefore()
	{
		return false;
	}

	@ConfigItem(keyName = "includeLaps", name = "Agility laps",
		description = "Also alert on agility course lap counts, not just boss and activity kill counts",
		section = alertsSection, position = 4)
	default boolean includeLaps()
	{
		return false;
	}
}

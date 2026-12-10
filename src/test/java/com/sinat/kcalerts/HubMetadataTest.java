package com.sinat.kcalerts;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Map;
import java.util.Properties;
import net.runelite.client.plugins.PluginDescriptor;
import org.junit.Test;

/**
 * The Plugin Hub reads runelite-plugin.properties while the client reads @PluginDescriptor, and the README
 * repeats the default meme list. These tests fail if the copies drift apart.
 */
public class HubMetadataTest
{
	private static final PluginDescriptor DESCRIPTOR = KcAlertsPlugin.class.getAnnotation(PluginDescriptor.class);

	private static Properties hubProperties() throws IOException
	{
		Properties properties = new Properties();
		try (Reader reader = Files.newBufferedReader(Paths.get("runelite-plugin.properties"), StandardCharsets.UTF_8))
		{
			properties.load(reader);
		}
		return properties;
	}

	@Test
	public void hubDescriptionMatchesPlugin() throws IOException
	{
		assertEquals(DESCRIPTOR.description(), hubProperties().getProperty("description"));
	}

	@Test
	public void hubTagsMatchPlugin() throws IOException
	{
		assertEquals(String.join(",", DESCRIPTOR.tags()), hubProperties().getProperty("tags"));
	}

	@Test
	public void hubDisplayNameMatchesPlugin() throws IOException
	{
		assertEquals(DESCRIPTOR.name(), hubProperties().getProperty("displayName"));
	}

	@Test
	public void readmeListsTheDefaultMemeNumbers() throws IOException
	{
		String readme = new String(Files.readAllBytes(Paths.get("README.md")), StandardCharsets.UTF_8);
		Map<Integer, String> defaults = SpecialNumberMatcher.parseMemeList(new TestConfig().memeList());
		for (Map.Entry<Integer, String> meme : defaults.entrySet())
		{
			String row = "| " + meme.getKey() + " | " + markdownEscape(meme.getValue()) + " |";
			assertTrue("README.md is missing the default meme row: " + row, readme.contains(row));
		}
	}

	/** How the README writes a label: backslashes and underscores are escaped so Markdown shows them. */
	private static String markdownEscape(String label)
	{
		return label.replace("\\", "\\\\").replace("_", "\\_");
	}
}

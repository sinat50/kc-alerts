package com.sinat.kcalerts;

import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;

/** Run this main() (or ./gradlew run) to launch RuneLite with the plugin loaded. */
public class KcAlertsPluginTest
{
	public static void main(String[] args) throws Exception
	{
		ExternalPluginManager.loadBuiltin(KcAlertsPlugin.class);
		RuneLite.main(args);
	}
}

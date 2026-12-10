package com.sinat.kcalerts;

import com.google.inject.Provides;
import java.util.Arrays;
import javax.inject.Inject;
import javax.inject.Named;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.ChatMessageType;
import net.runelite.api.events.ChatMessage;
import net.runelite.api.GameState;
import net.runelite.api.events.CommandExecuted;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.client.Notifier;
import net.runelite.client.chat.ChatColorType;
import net.runelite.client.chat.ChatMessageBuilder;
import net.runelite.client.chat.ChatMessageManager;
import net.runelite.client.chat.QueuedMessage;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;

@Slf4j
@PluginDescriptor(
	name = "KC Alerts",
	description = "Alerts you when your kill count hits a fun number: 69, 420, repdigits like 222 or 5555, and more",
	tags = {"boss", "kill", "count", "kc", "milestone", "repdigit", "meme", "69", "420"}
)
public class KcAlertsPlugin extends Plugin
{
	@Inject
	private KcAlertsConfig config;

	@Inject
	private ChatMessageManager chatMessageManager;

	@Inject
	private Notifier notifier;

	@Inject
	private KcAlertsPopup popup;

	@Inject
	@Named("developerMode")
	private boolean developerMode;

	@Provides
	KcAlertsConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(KcAlertsConfig.class);
	}

	@Override
	protected void shutDown()
	{
		popup.clear();
	}

	@Subscribe
	public void onGameTick(GameTick event)
	{
		popup.showNext();
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		// Don't carry queued pop-ups across logouts or world hops
		if (event.getGameState() != GameState.LOGGED_IN)
		{
			popup.clear();
		}
	}

	@Subscribe
	public void onChatMessage(ChatMessage event)
	{
		if (event.getType() != ChatMessageType.GAMEMESSAGE && event.getType() != ChatMessageType.SPAM)
		{
			return;
		}

		KillCountParser.KillCount kc = KillCountParser.parse(event.getMessage());
		if (kc == null || (kc.isLap() && !config.includeLaps()))
		{
			return;
		}

		log.debug("KC message: {} = {}", kc.getBoss(), kc.getCount());
		handleKillCount(kc.getBoss(), kc.getCount());
	}

	/**
	 * Developer-mode only: "::kctest 69" (or "::kctest 69 Zulrah") pretends you just got that KC,
	 * so alerts can be previewed without killing anything. Never active for Plugin Hub users.
	 */
	@Subscribe
	public void onCommandExecuted(CommandExecuted event)
	{
		if (!developerMode || !"kctest".equalsIgnoreCase(event.getCommand()))
		{
			return;
		}

		String[] args = event.getArguments();
		int count;
		try
		{
			count = args.length > 0 ? Integer.parseInt(args[0].replace(",", "")) : 69;
		}
		catch (NumberFormatException e)
		{
			return;
		}
		String boss = args.length > 1 ? String.join(" ", Arrays.copyOfRange(args, 1, args.length)) : "Zulrah";
		handleKillCount(boss, count);
	}

	private void handleKillCount(String boss, int count)
	{
		MilestoneMatcher matcher = buildMatcher();

		String reason = matcher.describe(count);
		if (reason != null)
		{
			alert(exclaim(reason), String.format("%s KC: %,d", boss, count));
		}

		if (config.warnBefore())
		{
			int next = count + 1;
			String nextReason = matcher.describe(next);
			if (nextReason != null)
			{
				alert("Heads up!", String.format("Next %s KC is %,d (%s)", boss, next, nextReason));
			}
		}
	}

	/** "Nice" becomes "Nice!", but labels like ¯\_(o_o)_/¯ or "Leet!!" are left alone. */
	static String exclaim(String reason)
	{
		return Character.isLetterOrDigit(reason.charAt(reason.length() - 1)) ? reason + "!" : reason;
	}

	private MilestoneMatcher buildMatcher()
	{
		// Rebuilt per KC message (a few per minute at most) so config edits apply instantly.
		return new MilestoneMatcher(
			config.memeEnabled(), config.memeList(),
			config.repdigitEnabled(), config.repdigitMinDigits(),
			config.sequentialEnabled(),
			config.palindromeEnabled(), config.palindromeMinDigits(),
			config.roundEnabled(), config.roundInterval());
	}

	private void alert(String title, String detail)
	{
		String text = title + " " + detail;

		if (config.chatMessage())
		{
			chatMessageManager.queue(QueuedMessage.builder()
				.type(ChatMessageType.GAMEMESSAGE)
				.runeLiteFormattedMessage(new ChatMessageBuilder()
					.append(ChatColorType.HIGHLIGHT)
					.append("[KC Alerts] ")
					.append(ChatColorType.NORMAL)
					.append(text)
					.build())
				.build());
		}

		if (config.popup())
		{
			popup.show(title, detail);
		}

		notifier.notify(config.notification(), text);
	}
}

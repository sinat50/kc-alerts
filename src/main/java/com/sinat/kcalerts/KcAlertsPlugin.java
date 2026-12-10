package com.sinat.kcalerts;

import com.google.inject.Provides;
import java.util.Arrays;
import java.util.OptionalInt;
import javax.inject.Inject;
import javax.inject.Named;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.ChatMessageType;
import net.runelite.api.GameState;
import net.runelite.api.events.ChatMessage;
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
	description = "Alerts you when your kill count hits a fun number: 69, 420, trips like 222, quads like 5555 and more",
	tags = {"boss", "kill", "count", "kc", "milestone", "repdigit", "dubs", "trips", "quads", "meme", "69", "420"}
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

		KillCountParser.parse(event.getMessage())
			.filter(kc -> !kc.isLap() || config.includeLaps())
			.ifPresent(kc ->
			{
				log.debug("KC message: {} = {}", kc.getSource(), kc.getCount());
				handleKillCount(kc);
			});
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
		OptionalInt count = args.length > 0 ? KillCountParser.parseCount(args[0]) : OptionalInt.of(69);
		if (!count.isPresent())
		{
			return;
		}
		String source = args.length > 1 ? String.join(" ", Arrays.copyOfRange(args, 1, args.length)) : "Zulrah";
		handleKillCount(new KillCountParser.KillCount(source, count.getAsInt(), false));
	}

	private void handleKillCount(KillCountParser.KillCount kc)
	{
		AlertPlanner.alertsFor(kc, config).forEach(this::send);
	}

	private void send(Alert alert)
	{
		if (config.chatMessage())
		{
			chatMessageManager.queue(QueuedMessage.builder()
				.type(ChatMessageType.GAMEMESSAGE)
				.runeLiteFormattedMessage(new ChatMessageBuilder()
					.append(ChatColorType.HIGHLIGHT)
					.append("[KC Alerts] ")
					.append(ChatColorType.NORMAL)
					.append(alert.text())
					.build())
				.build());
		}

		popup.show(alert);

		notifier.notify(config.notification(), alert.text());
	}
}

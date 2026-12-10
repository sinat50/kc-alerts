package com.sinat.kcalerts;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import javax.inject.Inject;
import javax.inject.Singleton;
import lombok.Value;
import net.runelite.api.Client;
import net.runelite.api.WidgetNode;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.VarbitID;
import net.runelite.api.widgets.Widget;
import net.runelite.api.widgets.WidgetModalMode;
import net.runelite.client.callback.ClientThread;

/**
 * Shows alerts using the game's own notification pop-up, the same one the collection log and
 * combat achievements use. Pop-ups are queued so they never cover one that's already showing.
 * show() and showNext() must be called on the client thread.
 */
@Singleton
class KcAlertsPopup
{
	/** The game's notification_display_init script: (title, body, title colour or -1 for default). */
	private static final int NOTIFICATION_DISPLAY_INIT = 3343;

	@Value
	private static class Popup
	{
		String title;
		String body;
	}

	// Concurrent because shutDown() clears it from the Swing thread
	private final Queue<Popup> queue = new ConcurrentLinkedQueue<>();

	@Inject
	private Client client;

	@Inject
	private ClientThread clientThread;

	void show(String title, String body)
	{
		queue.add(new Popup(title, body));
		showNext();
	}

	void clear()
	{
		queue.clear();
	}

	/** Call every game tick so queued pop-ups appear once the previous one has finished. */
	void showNext()
	{
		// Something (ours, collection log, combat achievement...) is already on screen: wait for it
		if (queue.isEmpty() || client.getWidget(InterfaceID.NotificationDisplay.CONTAINER) != null)
		{
			return;
		}

		Popup popup = queue.poll();
		WidgetNode node = client.openInterface(notificationSlot(), InterfaceID.NOTIFICATION_DISPLAY,
			WidgetModalMode.MODAL_CLICKTHROUGH);
		Widget container = client.getWidget(InterfaceID.NotificationDisplay.CONTAINER);
		client.runScript(NOTIFICATION_DISPLAY_INIT, popup.getTitle(), popup.getBody(), -1);

		// The game's script animates the pop-up in and out; close the interface once it's done.
		clientThread.invokeLater(() ->
		{
			if (container != null && container.getWidth() > 0)
			{
				return false;
			}
			client.closeInterface(node, true);
			return true;
		});
	}

	/** Each screen layout has its own slot for notification pop-ups. */
	private int notificationSlot()
	{
		if (!client.isResized())
		{
			return InterfaceID.Toplevel.NOTIFICATIONS;
		}
		return client.getVarbitValue(VarbitID.RESIZABLE_STONE_ARRANGEMENT) == 1
			? InterfaceID.ToplevelPreEoc.NOTIFICATIONS
			: InterfaceID.ToplevelOsrsStretch.NOTIFICATIONS;
	}
}

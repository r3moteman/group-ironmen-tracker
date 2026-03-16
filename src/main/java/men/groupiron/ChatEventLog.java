package men.groupiron;

import net.runelite.api.ChatMessageType;
import net.runelite.api.events.ChatMessage;
import net.runelite.client.util.Text;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Collects all chat messages and queues them to be sent out via the API
 * under the key "chat_log".
 *
 * Each entry is a map with:
 *   player    - the local player name (who observed the message)
 *   timestamp - epoch seconds
 *   type      - ChatMessageType name (e.g. PUBLICCHAT, CLAN, FRIENDSCHAT, etc.)
 *   sender    - the name of whoever sent the message (may be empty)
 *   message   - cleaned message text
 */
public class ChatEventLog {

    private final CopyOnWriteArrayList<Map<String, Object>> pendingMessages = new CopyOnWriteArrayList<>();

    public void onChatMessage(String localPlayerName, ChatMessage event) {
        ChatMessageType type = event.getType();

        // Filter out engine/system noise that is rarely useful
        if (type == ChatMessageType.UNKNOWN || type == ChatMessageType.LOGINLOGOUTNOTIFICATION) {
            return;
        }

        Map<String, Object> entry = new HashMap<>();
        entry.put("player", localPlayerName);
        entry.put("timestamp", Instant.now().getEpochSecond());
        entry.put("type", type.name());

        String sender = event.getName();
        if (sender != null && !sender.isEmpty()) {
            entry.put("sender", Text.removeTags(sender));
        } else {
            entry.put("sender", "");
        }

        entry.put("message", Text.removeTags(event.getMessage()));
        pendingMessages.add(entry);
    }

    /** Drains all pending messages into the output map under "chat_log". */
    public void consumeEvents(Map<String, Object> output) {
        if (pendingMessages.isEmpty()) return;
        List<Map<String, Object>> toSend = new ArrayList<>(pendingMessages);
        pendingMessages.removeAll(toSend);
        output.put("chat_log", toSend);
    }
}

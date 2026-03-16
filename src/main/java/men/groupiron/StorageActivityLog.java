package men.groupiron;

import net.runelite.api.Item;
import net.runelite.api.ItemContainer;
import net.runelite.client.game.ItemManager;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Tracks group storage (shared bank) open/close diff events and queues them
 * for emission via the main HTTP payload under the key "storage_log".
 *
 * Each event is a map with:
 *   player    - player name
 *   timestamp - epoch seconds
 *   deposited - list of [itemId, qty, ...] for items deposited (+qty)
 *   withdrawn - list of [itemId, qty, ...] for items withdrawn (+qty)
 */
public class StorageActivityLog {

    private final ItemManager itemManager;
    // Snapshot of the shared bank at the time the player opened the storage
    private List<SimpleStorageItem> snapshotOnOpen = Collections.emptyList();
    // Pending events not yet sent
    private final CopyOnWriteArrayList<Map<String, Object>> pendingEvents = new CopyOnWriteArrayList<>();

    public StorageActivityLog(ItemManager itemManager) {
        this.itemManager = itemManager;
    }

    /** Called when the group storage widget loads. Captures current state. */
    public void onStorageOpened(ItemContainer container) {
        if (container == null) {
            snapshotOnOpen = Collections.emptyList();
            return;
        }
        snapshotOnOpen = buildItemList(container);
    }

    /**
     * Called when the group storage widget closes with a save.
     * Diffs current inventory state vs snapshot to compute what was deposited/withdrawn.
     */
    public void onStorageClosed(String playerName, ItemContainer storageContainer) {
        if (storageContainer == null) return;

        List<SimpleStorageItem> afterState = buildItemList(storageContainer);
        List<SimpleStorageItem> before = canonicalize(snapshotOnOpen);
        List<SimpleStorageItem> after = canonicalize(afterState);

        List<Integer> deposited = new ArrayList<>();
        List<Integer> withdrawn = new ArrayList<>();

        Map<Integer, Integer> beforeMap = new HashMap<>();
        Map<Integer, Integer> afterMap = new HashMap<>();
        for (SimpleStorageItem i : before) beforeMap.put(i.itemId, i.quantity);
        for (SimpleStorageItem i : after) afterMap.put(i.itemId, i.quantity);

        // Items that increased in the bank = deposited
        for (Map.Entry<Integer, Integer> e : afterMap.entrySet()) {
            int diff = e.getValue() - beforeMap.getOrDefault(e.getKey(), 0);
            if (diff > 0) {
                deposited.add(e.getKey());
                deposited.add(diff);
            }
        }
        // Items that decreased in the bank = withdrawn
        for (Map.Entry<Integer, Integer> e : beforeMap.entrySet()) {
            int diff = e.getValue() - afterMap.getOrDefault(e.getKey(), 0);
            if (diff > 0) {
                withdrawn.add(e.getKey());
                withdrawn.add(diff);
            }
        }

        if (!deposited.isEmpty() || !withdrawn.isEmpty()) {
            Map<String, Object> event = new HashMap<>();
            event.put("player", playerName);
            event.put("timestamp", Instant.now().getEpochSecond());
            event.put("deposited", deposited);
            event.put("withdrawn", withdrawn);
            pendingEvents.add(event);
        }

        snapshotOnOpen = Collections.emptyList();
    }

    /** Drains pending events into the provided output map and returns them. */
    public void consumeEvents(Map<String, Object> output) {
        if (pendingEvents.isEmpty()) return;
        List<Map<String, Object>> toSend = new ArrayList<>(pendingEvents);
        pendingEvents.removeAll(toSend);
        output.put("storage_log", toSend);
    }

    // ------------------------------------------------------------------ //

    private List<SimpleStorageItem> buildItemList(ItemContainer container) {
        List<SimpleStorageItem> result = new ArrayList<>();
        for (Item item : container.getItems()) {
            if (item == null) continue;
            int id = item.getId();
            int qty = item.getQuantity();
            if (id < 0 || qty <= 0) continue;
            boolean isPlaceholder = itemManager.getItemComposition(id).getPlaceholderTemplateId() != -1;
            if (!isPlaceholder) {
                result.add(new SimpleStorageItem(itemManager.canonicalize(id), qty));
            }
        }
        return result;
    }

    private List<SimpleStorageItem> canonicalize(List<SimpleStorageItem> items) {
        Map<Integer, Integer> merged = new HashMap<>();
        for (SimpleStorageItem i : items) {
            merged.merge(i.itemId, i.quantity, Integer::sum);
        }
        List<SimpleStorageItem> result = new ArrayList<>();
        for (Map.Entry<Integer, Integer> e : merged.entrySet()) {
            result.add(new SimpleStorageItem(e.getKey(), e.getValue()));
        }
        return result;
    }

    private static class SimpleStorageItem {
        final int itemId;
        final int quantity;

        SimpleStorageItem(int itemId, int quantity) {
            this.itemId = itemId;
            this.quantity = quantity;
        }
    }
}

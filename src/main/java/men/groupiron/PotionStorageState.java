package men.groupiron;

import java.util.ArrayList;
import java.util.List;

/**
 * Tracks the Mastering Mixology Potion Storage — the bank-side potion locker
 * unlocked from the Mixology Rewards shop.
 *
 * The potion storage is NOT a separate ItemContainer. Jagex serves it as a
 * virtual bank tab: its items are populated into the bank widget by the client
 * script POTIONSTORE_BUILD (ScriptID 7882 as of current revisions).
 *
 * We capture a snapshot whenever that script fires by reading the bank widget
 * items while the potion store tab is active. Construction is done externally
 * in GroupIronmenTrackerPlugin#onScriptPostFired, which passes a pre-built
 * list of ItemContainerItems read from the widget.
 *
 * Payload key: "potion_storage", flat [id, qty, ...] format.
 */
public class PotionStorageState implements ConsumableState {
    private final List<ItemContainerItem> items;
    private transient final String playerName;

    public PotionStorageState(String playerName, List<ItemContainerItem> items) {
        this.playerName = playerName;
        this.items = new ArrayList<>(items);
    }

    @Override
    public Object get() {
        List<Integer> result = new ArrayList<>(items.size() * 2);
        for (ItemContainerItem item : items) {
            result.add(item.getId());
            result.add(item.getQuantity());
        }
        return result;
    }

    @Override
    public String whoOwnsThis() {
        return playerName;
    }

    @Override
    public boolean equals(Object o) {
        if (o == this) return true;
        if (!(o instanceof PotionStorageState)) return false;
        PotionStorageState other = (PotionStorageState) o;
        if (other.items.size() != items.size()) return false;
        for (int i = 0; i < items.size(); i++) {
            if (!items.get(i).equals(other.items.get(i))) return false;
        }
        return true;
    }
}

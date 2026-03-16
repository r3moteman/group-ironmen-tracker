package men.groupiron;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;

@ConfigGroup("GroupIronmenTracker")
public interface GroupIronmenTrackerConfig extends Config {
    @ConfigSection(
            name = "Group Config",
            description = "Enter the group details you created on the website here",
            position = 0
    )
    String groupSection = "GroupSection";

    @ConfigSection(
            name = "Self Hosted Config",
            description = "Configure your connection to a self hosted server",
            position = 1,
            closedByDefault = true
    )
    String connectionSection = "ConnectionSection";

    @ConfigItem(
            keyName = "groupName",
            name = "Group Name (on the website)",
            description = "This is the group name you provided on the website when creating your group",
            section = groupSection
    )
    default String groupName() {
        return "";
    }

    @ConfigItem(
            keyName = "groupToken",
            name = "Group Token",
            description = "Secret token for your group provided by the website. Get this from the member which created the group on the site, or create a new one by visiting the site.",
            secret = true,
            section = groupSection
    )
    default String authorizationToken() {
        return "";
    }

    @ConfigSection(
            name = "Data Collection",
            description = "Toggle which data types are collected and sent",
            position = 2,
            closedByDefault = true
    )
    String dataSection = "DataSection";

    @ConfigItem(
            keyName = "trackPotionStorage",
            name = "Track Potion Storage",
            description = "Track the contents of the Mastering Mixology potion storage (unlocked via the Mixology Rewards shop)",
            section = dataSection
    )
    default boolean trackPotionStorage() {
        return true;
    }

    @ConfigItem(
            keyName = "trackStorageActivityLog",
            name = "Track Group Storage Activity Log",
            description = "Log deposits and withdrawals from the group shared storage",
            section = dataSection
    )
    default boolean trackStorageActivityLog() {
        return true;
    }

    @ConfigItem(
            keyName = "trackBossData",
            name = "Track Boss / Activity Data",
            description = "Send boss kill counts and slayer data",
            section = dataSection
    )
    default boolean trackBossData() {
        return true;
    }

    @ConfigItem(
            keyName = "trackChatLog",
            name = "Track Chat Messages",
            description = "Send all observed chat messages (public, clan, friends chat, etc.)",
            section = dataSection
    )
    default boolean trackChatLog() {
        return true;
    }

    @ConfigItem(
            keyName = "baseUrlOverride",
            name = "Server base URL override (leave blank to use public server)",
            description = "Overrides the public server URL used to send data. Only change this if you are hosting your own server.",
            section = connectionSection
    )
    default String baseUrlOverride() {
        return "";
    }
}

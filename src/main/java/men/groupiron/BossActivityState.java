package men.groupiron;

import net.runelite.api.Client;
import net.runelite.api.Skill;

import java.util.HashMap;
import java.util.Map;

/**
 * Tracks boss kill counts and activity data sourced from varbits/varps.
 *
 * Kill counts in OSRS are stored as varbits. The standard approach is to read
 * the Adventure Log / Slayer log varbits. We capture the most commonly tracked
 * bosses via their known varbit IDs.
 *
 * The payload key is "boss_data" and contains a flat map of boss_name -> kc.
 *
 * Note: Jagex stores KC in varbits; some newer bosses use their own dedicated
 * varbits. This list covers the main ones as of current game versions.
 */
public class BossActivityState implements ConsumableState {

    private transient final String playerName;
    private final Map<String, Integer> killCounts = new HashMap<>();
    private final int slayerPoints;
    private final int slayerStreak;

    // Known KC varbits (boss name -> varbit ID)
    // Source: https://github.com/runelite/runelite/blob/master/runelite-api/src/main/java/net/runelite/api/gameval/VarbitID.java
    private static final Map<String, Integer> BOSS_VARBITS = new HashMap<String, Integer>() {{
        put("abyssal_sire",         2143);
        put("alchemical_hydra",     6367);
        put("amoxliatl",            12169);
        put("araxxor",              12227);
        put("artio",                10075);
        put("barrows_chests",       453);
        put("callisto",             2140);
        put("calvarion",            10076);
        put("cerberus",             2145);
        put("chambers_of_xeric",    5858);
        put("chambers_of_xeric_cm", 5860);
        put("chaos_elemental",      2061);
        put("chaos_fanatic",        2062);
        put("commander_zilyana",    2098);
        put("corporeal_beast",      2063);
        put("crazy_archaeologist",  2064);
        put("dagannoth_prime",      2066);
        put("dagannoth_rex",        2067);
        put("dagannoth_supreme",    2065);
        put("deranged_archaeologist",2069);
        put("duke_sucellus",        10048);
        put("general_graardor",     2099);
        put("giant_mole",           2060);
        put("grotesque_guardians",  6348);
        put("hespori",              4355);
        put("kalphite_queen",       2059);
        put("king_black_dragon",    2058);
        put("kraken",               2147);
        put("kreearra",             2097);
        put("kril_tsutsaroth",      2100);
        put("lunar_chests",         12163);
        put("mimic",                3208);
        put("nex",                  11173);
        put("nightmare",            8403);
        put("phosanis_nightmare",   9418);
        put("obor",                 3506);
        put("phantom_muspah",       10057);
        put("sarachnis",            4304);
        put("scorpia",              2141);
        put("scurrius",             10992);
        put("skotizo",              3241);
        put("sol_heredit",          12070);
        put("spindel",              10074);
        put("tempoross",            8610);
        put("the_gauntlet",         9043);
        put("the_corrupted_gauntlet",9045);
        put("the_hueycoatl",        12169);
        put("the_leviathan",        10049);
        put("the_whisperer",        10051);
        put("theatre_of_blood",     8193);
        put("theatre_of_blood_hm",  9168);
        put("thermonuclear_smoke_devil", 2148);
        put("tombs_of_amascut",     13941);
        put("tombs_of_amascut_e",   13943);
        put("tzkal_zuk",            4099);
        put("tztok_jad",            2448);
        put("vardorvis",            10052);
        put("venenatis",            2142);
        put("vetion",               2144);
        put("vorkath",              9784);
        put("wintertodt",           3815);
        put("zalcano",              8981);
        put("zulrah",               2295);
    }};

    private static final int VARB_SLAYER_POINTS  = 4068;
    private static final int VARB_SLAYER_STREAK  = 4070;

    public BossActivityState(String playerName, Client client) {
        this.playerName = playerName;
        for (Map.Entry<String, Integer> entry : BOSS_VARBITS.entrySet()) {
            int kc = client.getVarbitValue(entry.getValue());
            if (kc > 0) {
                killCounts.put(entry.getKey(), kc);
            }
        }
        slayerPoints = client.getVarbitValue(VARB_SLAYER_POINTS);
        slayerStreak = client.getVarbitValue(VARB_SLAYER_STREAK);
    }

    @Override
    public Object get() {
        Map<String, Object> result = new HashMap<>(killCounts);
        result.put("slayer_points", slayerPoints);
        result.put("slayer_streak", slayerStreak);
        return result;
    }

    @Override
    public String whoOwnsThis() {
        return playerName;
    }

    @Override
    public boolean equals(Object o) {
        if (o == this) return true;
        if (!(o instanceof BossActivityState)) return false;
        BossActivityState other = (BossActivityState) o;
        return other.killCounts.equals(killCounts)
                && other.slayerPoints == slayerPoints
                && other.slayerStreak == slayerStreak;
    }
}

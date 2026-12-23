package unknownbuild.core;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Properties;

import cpw.mods.fml.common.FMLLog;

/**
 * Global progression state, stored in unknown_build/session.dat (plain
 * key=value text). It lives in the game folder, outside any world, so it
 * survives deleting a save. The mod only ever touches its own folder.
 *
 * The tier (0-5) is the menu intensity level. Phases map onto tiers as
 * documented in the project bible.
 */
public final class SessionManager {

    public static final int MAX_TIER = 5;

    private static File folder;
    private static File file;
    private static final Properties data = new Properties();

    private static int launches;
    private static int tier;
    private static int closeLaunches;
    private static long playSeconds;
    private static long previousSessionMillis;
    private static boolean dirty;

    private SessionManager() {
    }

    /** Called once from preInit. gameDir is the .minecraft folder. */
    public static void init(File gameDir) {
        folder = new File(gameDir, "unknown_build");
        if (!folder.exists() && !folder.mkdirs()) {
            FMLLog.warning("[UNKNOWN BUILD] Could not create folder %s", folder.getAbsolutePath());
        }
        file = new File(folder, "session.dat");
        load();

        previousSessionMillis = getLong("lastSession", 0L);
        launches = (int) getLong("launches", 0L) + 1;
        tier = clampTier((int) getLong("tier", 0L));
        playSeconds = getLong("playSeconds", 0L);
        closeLaunches = (int) getLong("closeLaunches", 0L);
        if (tier >= MAX_TIER) {
            closeLaunches++;
        }
        dirty = true;
        save();

        // Save the last few seconds of play when the game closes.
        Runtime.getRuntime().addShutdownHook(new Thread() {
            @Override
            public void run() {
                save();
            }
        });
    }

    public static File getFolder() {
        return folder;
    }

    public static int getLaunches() {
        return launches;
    }

    public static int getTier() {
        return tier;
    }

    /** How many launches have happened while at the final tier. */
    public static int getCloseLaunches() {
        return closeLaunches;
    }

    public static long getPlaySeconds() {
        return playSeconds;
    }

    /** Millis of the previous launch, or 0 on the first run. */
    public static long getPreviousSessionMillis() {
        return previousSessionMillis;
    }

    /** Raises the tier. It never goes down here. */
    public static void advanceTo(int newTier) {
        int t = clampTier(newTier);
        if (t > tier) {
            tier = t;
            dirty = true;
        }
    }

    public static void addPlaySeconds(long seconds) {
        playSeconds += seconds;
        dirty = true;
        // Placeholder milestone: tier 1 after 30 minutes of play.
        // Later systems (events, story) raise the tier from real discoveries.
        if (playSeconds >= 1800L) {
            advanceTo(1);
        }
    }

    public static void save() {
        if (file == null || !dirty) {
            return;
        }
        data.setProperty("launches", Long.toString(launches));
        data.setProperty("tier", Integer.toString(tier));
        data.setProperty("playSeconds", Long.toString(playSeconds));
        data.setProperty("closeLaunches", Integer.toString(closeLaunches));
        data.setProperty("lastSession", Long.toString(System.currentTimeMillis()));
        OutputStream out = null;
        try {
            out = new FileOutputStream(file);
            data.store(out, "Build 422");
            dirty = false;
        } catch (IOException e) {
            FMLLog.warning("[UNKNOWN BUILD] Could not write session.dat: %s", e.toString());
        } finally {
            if (out != null) {
                try {
                    out.close();
                } catch (IOException ignored) {
                }
            }
        }
    }

    private static void load() {
        if (!file.exists()) {
            return;
        }
        InputStream in = null;
        try {
            in = new FileInputStream(file);
            data.load(in);
        } catch (IOException e) {
            FMLLog.warning("[UNKNOWN BUILD] Could not read session.dat: %s", e.toString());
        } finally {
            if (in != null) {
                try {
                    in.close();
                } catch (IOException ignored) {
                }
            }
        }
    }

    private static long getLong(String key, long def) {
        String v = data.getProperty(key);
        if (v == null) {
            return def;
        }
        try {
            return Long.parseLong(v.trim());
        } catch (NumberFormatException e) {
            return def;
        }
    }

    private static int clampTier(int t) {
        if (t < 0) {
            return 0;
        }
        return t > MAX_TIER ? MAX_TIER : t;
    }
}

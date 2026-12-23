package unknownbuild.menu;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Anomalous splash texts, grouped by menu tier (see the project bible). */
public final class SplashTexts {

    private static final String[][] BY_TIER = new String[][] {
        // tier 0: vanilla only
        {},
        // tier 1
        { "Welcome back.", "Session recovered.", "Build 422" },
        // tier 2
        { "Unknown version detected.", "Are you alone?", "This world remembers." },
        // tier 3
        { "Something is missing.", "Why did you return?", "Wonderland is waiting." },
        // tier 4
        { "Don't look behind you.", "Expected players: 2" },
        // tier 5
        { "You were not the first.", "Expected players: 2", "Don't look behind you." }
    };

    private SplashTexts() {
    }

    /**
     * Returns an anomalous splash for the tier, or null to keep the vanilla
     * one. Higher tiers still mix in vanilla splashes so the pattern is not
     * obvious.
     */
    public static String pick(int tier, Random rand) {
        if (tier <= 0 || tier >= BY_TIER.length) {
            return null;
        }
        if (rand.nextInt(100) >= 60) {
            return null;
        }
        List<String> pool = new ArrayList<String>();
        for (int t = 1; t <= tier; t++) {
            for (String s : BY_TIER[t]) {
                pool.add(s);
            }
        }
        if (pool.isEmpty()) {
            return null;
        }
        return pool.get(rand.nextInt(pool.size()));
    }
}

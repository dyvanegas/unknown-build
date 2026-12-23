package unknownbuild.core;

import java.io.File;

import net.minecraftforge.common.config.Configuration;

/** Player-facing switches so weak computers can turn effects off. */
public final class UBConfig {

    public static boolean menuAnomalies = true;
    public static boolean visualEffects = true;

    public static boolean herobrineEnabled = true;
    public static boolean shrinesEnabled = true;
    public static boolean crossesEnabled = true;

    /** Average minutes between random Herobrine sightings. */
    public static int herobrineMinutes = 8;
    /** Average minutes between flights of floating crosses. */
    public static int crossMinutes = 6;
    /** One shrine per this many chunks, on average. */
    public static int shrineRarity = 90;

    private UBConfig() {
    }

    public static void load(File configFile) {
        Configuration cfg = new Configuration(configFile);
        try {
            cfg.load();
            menuAnomalies = cfg.getBoolean("menuAnomalies", "effects", true,
                    "Splash texts and the distant silhouette in the main menu.");
            visualEffects = cfg.getBoolean("visualEffects", "effects", true,
                    "Simulated visual glitches and floating crosses. Turn off on slow computers.");

            herobrineEnabled = cfg.getBoolean("herobrineEnabled", "herobrine", true,
                    "Random Herobrine sightings.");
            shrinesEnabled = cfg.getBoolean("shrinesEnabled", "herobrine", true,
                    "Summoning shrines generated in new chunks of the Overworld.");
            herobrineMinutes = cfg.getInt("minutesBetweenSightings", "herobrine", 8, 1, 120,
                    "Average minutes of play between random sightings.");
            shrineRarity = cfg.getInt("shrineRarity", "herobrine", 90, 20, 1000,
                    "One shrine per this many new chunks on average. Higher means rarer.");

            crossesEnabled = cfg.getBoolean("crossesEnabled", "sky", true,
                    "Crosses drifting across the sky.");
            crossMinutes = cfg.getInt("minutesBetweenCrossFlights", "sky", 6, 1, 120,
                    "Average minutes between flights of floating crosses.");
        } finally {
            if (cfg.hasChanged()) {
                cfg.save();
            }
        }
    }
}

package unknownbuild.proxy;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.FMLLog;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.registry.EntityRegistry;
import cpw.mods.fml.common.registry.GameRegistry;
import unknownbuild.UnknownBuild;
import unknownbuild.core.UBConfig;
import unknownbuild.entity.EntityHerobrine;
import unknownbuild.events.HerobrineSpawner;
import unknownbuild.world.ShrineGenerator;

/**
 * Everything that must exist on the logical server: configuration, the
 * Herobrine entity, the sighting logic and the shrine generator. In single
 * player this runs on the integrated server; it also lets the mod load on a
 * dedicated server without touching any client class.
 */
public class CommonProxy {

    public void preInit(FMLPreInitializationEvent event) {
        UBConfig.load(event.getSuggestedConfigurationFile());

        // Id 0, tracked up to 80 blocks so the far sightings are visible.
        EntityRegistry.registerModEntity(EntityHerobrine.class, "Herobrine", 0,
                UnknownBuild.instance, 80, 3, false);
    }

    public void init(FMLInitializationEvent event) {
        FMLCommonHandler.instance().bus().register(new HerobrineSpawner());
        GameRegistry.registerWorldGenerator(new ShrineGenerator(), 5);
        FMLLog.info("[UNKNOWN BUILD] Common systems loaded: Herobrine, shrines.");
    }
}

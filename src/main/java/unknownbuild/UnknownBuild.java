package unknownbuild;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.Mod.EventHandler;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import unknownbuild.proxy.CommonProxy;

/**
 * UNKNOWN BUILD - main class. Minecraft 1.7.10 only.
 * The work is split by side: CommonProxy (server logic) and ClientProxy
 * (menu, sky, renderer, ARG files). acceptableRemoteVersions = "*" lets a
 * client with this mod join a server that does not have it.
 */
@Mod(modid = UnknownBuild.MODID,
     name = "UNKNOWN BUILD",
     version = UnknownBuild.VERSION,
     acceptedMinecraftVersions = "[1.7.10]",
     acceptableRemoteVersions = "*")
public class UnknownBuild {

    public static final String MODID = "unknownbuild";
    public static final String VERSION = "0.2.0";

    @Mod.Instance(MODID)
    public static UnknownBuild instance;

    @SidedProxy(clientSide = "unknownbuild.proxy.ClientProxy",
                serverSide = "unknownbuild.proxy.CommonProxy")
    public static CommonProxy proxy;

    @EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        proxy.preInit(event);
    }

    @EventHandler
    public void init(FMLInitializationEvent event) {
        proxy.init(event);
    }
}

package unknownbuild.proxy;

import net.minecraft.client.Minecraft;
import net.minecraftforge.common.MinecraftForge;
import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.FMLLog;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import unknownbuild.arg.ArgFiles;
import unknownbuild.core.PlaytimeTracker;
import unknownbuild.core.SessionManager;
import unknownbuild.entity.EntityHerobrine;
import unknownbuild.entity.RenderHerobrine;
import unknownbuild.events.CrossSky;
import unknownbuild.menu.MenuHandler;

/** Client-only systems: session file, menu, crosses in the sky, renderer. */
public class ClientProxy extends CommonProxy {

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        SessionManager.init(Minecraft.getMinecraft().mcDataDir);
        ArgFiles.writeFirstRunFiles(SessionManager.getFolder());
    }

    @Override
    public void init(FMLInitializationEvent event) {
        super.init(event);

        MinecraftForge.EVENT_BUS.register(new MenuHandler());

        CrossSky crossSky = new CrossSky();
        MinecraftForge.EVENT_BUS.register(crossSky);             // RenderWorldLastEvent
        FMLCommonHandler.instance().bus().register(crossSky);    // ClientTickEvent
        FMLCommonHandler.instance().bus().register(new PlaytimeTracker());

        RenderingRegistry.registerEntityRenderingHandler(
                EntityHerobrine.class, new RenderHerobrine());

        FMLLog.info("[UNKNOWN BUILD] Build 422 loaded. Tier %d, launch %d.",
                SessionManager.getTier(), SessionManager.getLaunches());
    }
}

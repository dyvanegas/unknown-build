package unknownbuild.core;

import net.minecraft.client.Minecraft;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/**
 * Counts seconds spent inside a world. Runs one tiny check per second,
 * and saves session.dat once a minute.
 */
public class PlaytimeTracker {

    private int ticks;
    private int secondsSinceSave;

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        if (++ticks < 20) {
            return;
        }
        ticks = 0;

        Minecraft mc = Minecraft.getMinecraft();
        if (mc.theWorld == null || mc.thePlayer == null) {
            return;
        }
        SessionManager.addPlaySeconds(1L);
        if (++secondsSinceSave >= 60) {
            secondsSinceSave = 0;
            SessionManager.save();
        }
    }
}

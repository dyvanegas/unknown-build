package unknownbuild.menu;

import net.minecraft.client.gui.GuiMainMenu;
import net.minecraftforge.client.event.GuiOpenEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/** Swaps the vanilla main menu for the UNKNOWN BUILD one. */
public class MenuHandler {

    @SubscribeEvent
    public void onGuiOpen(GuiOpenEvent event) {
        // Exact class check: never wrap a menu another mod already replaced.
        if (event.gui != null && event.gui.getClass() == GuiMainMenu.class) {
            event.gui = new GuiUnknownMainMenu();
        }
    }
}

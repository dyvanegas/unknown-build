package unknownbuild.menu;

import java.util.Random;

import net.minecraft.client.gui.GuiMainMenu;
import cpw.mods.fml.common.FMLLog;
import cpw.mods.fml.relauncher.ReflectionHelper;
import unknownbuild.core.SessionManager;
import unknownbuild.core.UBConfig;

/**
 * The classic 1.7.10 main menu with progressive anomalies. It extends the
 * vanilla class, so buttons, font, panorama and layout stay original.
 *
 * Tier 0: nothing changes.
 * Tier 1+: anomalous splash texts.
 * Tier 2+: a faint, distant silhouette at the edge of the screen.
 */
public class GuiUnknownMainMenu extends GuiMainMenu {

    private static boolean splashFailureLogged;

    private final Random rand = new Random();

    @Override
    public void initGui() {
        super.initGui();
        applySplash();
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        super.drawScreen(mouseX, mouseY, partialTicks);
        drawSilhouette();
    }

    private void applySplash() {
        if (!UBConfig.menuAnomalies) {
            return;
        }
        String text = SplashTexts.pick(SessionManager.getTier(), rand);
        if (text == null) {
            return;
        }
        try {
            // GuiMainMenu.splashText is private. Dev name first, then the obfuscated name.
            ReflectionHelper.setPrivateValue(GuiMainMenu.class, this, text,
                    "splashText", "field_73975_c");
        } catch (RuntimeException e) {
            if (!splashFailureLogged) {
                splashFailureLogged = true;
                FMLLog.warning("[UNKNOWN BUILD] Could not set the splash text: %s", e.toString());
            }
        }
    }

    /**
     * A thin figure drawn with plain rectangles, so no texture is needed.
     * It stays at the far left or right edge, away from the buttons, and
     * gets a little bigger on each launch at the last tier.
     */
    private void drawSilhouette() {
        int tier = SessionManager.getTier();
        if (!UBConfig.menuAnomalies || tier < 2) {
            return;
        }

        int alpha = tier == 2 ? 0x28 : (tier == 3 ? 0x40 : 0x58);
        int color = alpha << 24; // black with alpha

        int u = 1;
        if (tier >= SessionManager.MAX_TIER) {
            u = 1 + Math.min(2, SessionManager.getCloseLaunches() / 2);
        }

        boolean left = (SessionManager.getLaunches() % 2) == 0;
        int x = left ? this.width / 12 : this.width - this.width / 12 - 7 * u;
        int y = this.height - 40 - 26 * u;

        // head, slightly narrower than the body
        drawRect(x + u, y, x + 5 * u, y + 4 * u, color);
        // body
        drawRect(x, y + 4 * u, x + 6 * u, y + 16 * u, color);
        // long arms hanging past the hips
        drawRect(x - u, y + 4 * u, x, y + 18 * u, color);
        drawRect(x + 6 * u, y + 4 * u, x + 7 * u, y + 18 * u, color);
        // legs
        drawRect(x + u, y + 16 * u, x + 3 * u, y + 26 * u, color);
        drawRect(x + 3 * u, y + 16 * u, x + 5 * u, y + 26 * u, color);
    }
}

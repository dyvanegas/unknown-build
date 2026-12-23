package unknownbuild.events;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.EntityLivingBase;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import org.lwjgl.opengl.GL11;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import unknownbuild.core.UBConfig;

/**
 * Flat crosses that drift slowly across the Overworld sky. Pure client-side
 * drawing: a few coloured quads per cross, no textures, no entities, no
 * packets. A flight of 1 to 3 crosses starts about every UBConfig.crossMinutes
 * of play, lasts around two minutes, and fades in and out.
 */
public class CrossSky {

    private static class Cross {
        double x, y, z;
        double vx, vz;
        int age;
        int maxAge;
        float scale;
    }

    private static final int FLIGHT_TICKS = 2400;
    private static final int FADE_TICKS = 100;

    private final List<Cross> crosses = new ArrayList<Cross>();
    private final Random rand = new Random();
    private int secondTimer;

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.theWorld == null || mc.thePlayer == null || !isEnabled()
                || mc.theWorld.provider.dimensionId != 0) {
            crosses.clear();
            return;
        }

        Iterator<Cross> it = crosses.iterator();
        while (it.hasNext()) {
            Cross c = it.next();
            c.age++;
            c.x += c.vx;
            c.z += c.vz;
            double dx = c.x - mc.thePlayer.posX;
            double dz = c.z - mc.thePlayer.posZ;
            if (c.age >= c.maxAge || dx * dx + dz * dz > 230.0D * 230.0D) {
                it.remove();
            }
        }

        if (++secondTimer < 20) {
            return;
        }
        secondTimer = 0;
        if (crosses.isEmpty() && rand.nextInt(Math.max(1, UBConfig.crossMinutes * 60)) == 0) {
            startFlight(mc);
        }
    }

    private boolean isEnabled() {
        return UBConfig.crossesEnabled && UBConfig.visualEffects;
    }

    private void startFlight(Minecraft mc) {
        int count = 1 + rand.nextInt(3);
        double base = rand.nextDouble() * Math.PI * 2.0D;
        double dist = 70.0D + rand.nextDouble() * 25.0D;
        double dir = rand.nextBoolean() ? 1.0D : -1.0D;
        double speed = 0.05D + rand.nextDouble() * 0.03D;
        for (int i = 0; i < count; i++) {
            double a = base + (i - (count - 1) / 2.0D) * 0.4D;
            Cross c = new Cross();
            c.x = mc.thePlayer.posX + Math.cos(a) * dist;
            c.z = mc.thePlayer.posZ + Math.sin(a) * dist;
            c.y = Math.min(mc.thePlayer.posY + 45.0D + rand.nextDouble() * 30.0D, 240.0D);
            c.vx = -Math.sin(a) * speed * dir;
            c.vz = Math.cos(a) * speed * dir;
            c.maxAge = FLIGHT_TICKS;
            c.scale = 1.1F + rand.nextFloat() * 0.5F;
            crosses.add(c);
        }
    }

    @SubscribeEvent
    public void onRenderWorldLast(RenderWorldLastEvent event) {
        if (crosses.isEmpty()) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        EntityLivingBase view = mc.renderViewEntity;
        if (view == null || mc.theWorld == null) {
            return;
        }
        float pt = event.partialTicks;
        double camX = view.lastTickPosX + (view.posX - view.lastTickPosX) * pt;
        double camY = view.lastTickPosY + (view.posY - view.lastTickPosY) * pt;
        double camZ = view.lastTickPosZ + (view.posZ - view.lastTickPosZ) * pt;

        // Dark against the day sky, pale against the night sky.
        float sun = mc.theWorld.getSunBrightness(pt);
        int gray = 16 + (int) ((1.0F - sun) * 208.0F);
        if (gray > 255) {
            gray = 255;
        }

        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glDisable(GL11.GL_FOG);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glDepthMask(false);

        for (Cross c : crosses) {
            float fade = Math.min(1.0F, Math.min(
                    (c.age + pt) / FADE_TICKS, (c.maxAge - c.age - pt) / FADE_TICKS));
            if (fade <= 0.0F) {
                continue;
            }
            double px = c.x + c.vx * pt;
            double pz = c.z + c.vz * pt;
            float yaw = (float) (Math.atan2(camX - px, camZ - pz) * 180.0D / Math.PI);

            GL11.glPushMatrix();
            GL11.glTranslated(px - camX, c.y - camY, pz - camZ);
            GL11.glRotatef(yaw, 0.0F, 1.0F, 0.0F);
            GL11.glScalef(c.scale, c.scale, c.scale);

            Tessellator t = Tessellator.instance;
            t.startDrawingQuads();
            t.setColorRGBA(gray, gray, gray, (int) (230.0F * fade));
            quad(t, -0.8F, -8.0F, 0.8F, 8.0F);   // upright
            quad(t, -4.5F, 2.5F, 4.5F, 4.1F);    // crossbar
            t.draw();

            GL11.glPopMatrix();
        }
        GL11.glPopAttrib();
    }

    private static void quad(Tessellator t, float x1, float y1, float x2, float y2) {
        t.addVertex(x1, y1, 0.0D);
        t.addVertex(x1, y2, 0.0D);
        t.addVertex(x2, y2, 0.0D);
        t.addVertex(x2, y1, 0.0D);
    }
}

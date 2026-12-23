package unknownbuild.events;

import java.util.List;
import java.util.Random;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;
import unknownbuild.core.UBConfig;
import unknownbuild.entity.EntityHerobrine;
import unknownbuild.world.ShrineData;

/**
 * Decides when a Herobrine sighting happens. Two sources:
 * 1. Random: roughly once per UBConfig.herobrineMinutes of play.
 * 2. Shrines: walking within 20 blocks of an intact shrine makes him appear
 *    on the far side of it (once per in-game day per shrine).
 *
 * Rules: server side only, Overworld only, one sighting at a time, and at
 * least 3 minutes between sightings. Checks run once every 5 seconds.
 */
public class HerobrineSpawner {

    private static final long MIN_GAP_TICKS = 3600L;
    private static final long SHRINE_COOLDOWN_TICKS = 24000L;
    private static final double SHRINE_TRIGGER_DISTANCE = 20.0D;

    private long lastSightingTick = -MIN_GAP_TICKS;

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.side != Side.SERVER) {
            return;
        }
        if (!UBConfig.herobrineEnabled) {
            return;
        }
        EntityPlayer player = event.player;
        World world = player.worldObj;
        if (world.provider.dimensionId != 0 || player.ticksExisted % 100 != 0) {
            return;
        }

        long now = world.getTotalWorldTime();
        if (now < lastSightingTick) {
            lastSightingTick = now - MIN_GAP_TICKS; // the world clock went backwards (new world)
        }
        if (now - lastSightingTick < MIN_GAP_TICKS || hasHerobrine(world, player)) {
            return;
        }

        if (UBConfig.shrinesEnabled && triggerNearbyShrine(world, player, now)) {
            return;
        }

        // 12 checks per minute.
        int odds = Math.max(1, UBConfig.herobrineMinutes * 12);
        if (world.rand.nextInt(odds) == 0) {
            double angle = world.rand.nextDouble() * Math.PI * 2.0D;
            double dist = 28.0D + world.rand.nextInt(18);
            double x = player.posX + Math.cos(angle) * dist;
            double z = player.posZ + Math.sin(angle) * dist;
            if (spawnAt(world, x, z)) {
                lastSightingTick = now;
            }
        }
    }

    private boolean hasHerobrine(World world, EntityPlayer player) {
        List list = world.getEntitiesWithinAABB(EntityHerobrine.class,
                player.boundingBox.expand(128.0D, 128.0D, 128.0D));
        return !list.isEmpty();
    }

    private boolean triggerNearbyShrine(World world, EntityPlayer player, long now) {
        ShrineData data = ShrineData.get(world);
        for (long[] s : data.getShrines()) {
            int sx = (int) s[0];
            int sy = (int) s[1];
            int sz = (int) s[2];
            double dx = sx + 0.5D - player.posX;
            double dz = sz + 0.5D - player.posZ;
            double dist = Math.sqrt(dx * dx + dz * dz);
            if (dist > SHRINE_TRIGGER_DISTANCE || Math.abs(sy - player.posY) > 16.0D) {
                continue;
            }
            if (s[3] != 0L && now - s[3] < SHRINE_COOLDOWN_TICKS) {
                continue;
            }
            // The shrine must still be intact: netherrack topped with a redstone torch.
            if (world.getBlock(sx, sy, sz) != Blocks.netherrack
                    || world.getBlock(sx, sy + 1, sz) != Blocks.redstone_torch) {
                continue;
            }
            // Appear 7 blocks past the shrine, as seen from the player.
            double len = Math.max(0.001D, dist);
            double x = sx + 0.5D + (dx / len) * 7.0D;
            double z = sz + 0.5D + (dz / len) * 7.0D;
            if (spawnAt(world, x, z)) {
                s[3] = now == 0L ? 1L : now;
                data.markDirty();
                lastSightingTick = now;
                return true;
            }
        }
        return false;
    }

    /** Spawns a sighting on the ground at x,z if the spot is loaded and dry. */
    private boolean spawnAt(World world, double xd, double zd) {
        int x = (int) Math.floor(xd);
        int z = (int) Math.floor(zd);
        if (!world.blockExists(x, 64, z)) {
            return false;
        }
        int y = world.getTopSolidOrLiquidBlock(x, z);
        if (y < 2 || world.getBlock(x, y - 1, z).getMaterial().isLiquid()) {
            return false;
        }
        EntityHerobrine h = new EntityHerobrine(world);
        h.setLocationAndAngles(x + 0.5D, y, z + 0.5D, new Random().nextFloat() * 360.0F, 0.0F);
        world.spawnEntityInWorld(h);
        return true;
    }
}

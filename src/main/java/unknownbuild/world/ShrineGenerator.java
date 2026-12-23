package unknownbuild.world;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;
import cpw.mods.fml.common.FMLLog;
import cpw.mods.fml.common.IWorldGenerator;
import unknownbuild.core.UBConfig;

/**
 * Generates small summoning shrines in the Overworld:
 * a 5x5 mossy cobblestone floor, a netherrack block topped with a redstone
 * torch in the middle, and a gold block at each corner. About one per
 * UBConfig.shrineRarity new chunks.
 *
 * The structure is centred at chunk*16 + 16 (+/-2), so it stays inside the
 * area that 1.7.10 guarantees is loaded while a chunk is being populated.
 */
public class ShrineGenerator implements IWorldGenerator {

    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world,
            IChunkProvider chunkGenerator, IChunkProvider chunkProvider) {
        if (!UBConfig.shrinesEnabled || world.provider.dimensionId != 0) {
            return;
        }
        if (random.nextInt(UBConfig.shrineRarity) != 0) {
            return;
        }

        int cx = chunkX * 16 + 16 + random.nextInt(5) - 2;
        int cz = chunkZ * 16 + 16 + random.nextInt(5) - 2;
        int y = world.getTopSolidOrLiquidBlock(cx, cz);
        if (y < 6 || y > 200 || isLiquidBelow(world, cx, y, cz)) {
            return;
        }

        // Only on reasonably flat dry ground.
        for (int dx = -2; dx <= 2; dx += 4) {
            for (int dz = -2; dz <= 2; dz += 4) {
                int yy = world.getTopSolidOrLiquidBlock(cx + dx, cz + dz);
                if (Math.abs(yy - y) > 2 || isLiquidBelow(world, cx + dx, yy, cz + dz)) {
                    return;
                }
            }
        }

        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                int x = cx + dx;
                int z = cz + dz;
                // Floor, with a little support underneath on uneven ground.
                world.setBlock(x, y - 1, z, Blocks.mossy_cobblestone, 0, 2);
                for (int yy = y - 2; yy >= y - 4 && world.isAirBlock(x, yy, z); yy--) {
                    world.setBlock(x, yy, z, Blocks.dirt, 0, 2);
                }
                // Clear the space above.
                for (int yy = y; yy <= y + 3; yy++) {
                    if (!world.isAirBlock(x, yy, z)) {
                        world.setBlockToAir(x, yy, z);
                    }
                }
            }
        }

        world.setBlock(cx, y, cz, Blocks.netherrack, 0, 2);
        world.setBlock(cx, y + 1, cz, Blocks.redstone_torch, 5, 2);
        world.setBlock(cx - 2, y, cz - 2, Blocks.gold_block, 0, 2);
        world.setBlock(cx + 2, y, cz - 2, Blocks.gold_block, 0, 2);
        world.setBlock(cx - 2, y, cz + 2, Blocks.gold_block, 0, 2);
        world.setBlock(cx + 2, y, cz + 2, Blocks.gold_block, 0, 2);

        ShrineData.get(world).addShrine(cx, y, cz);
        FMLLog.info("[UNKNOWN BUILD] Shrine generated at %d %d %d", cx, y, cz);
    }

    private static boolean isLiquidBelow(World world, int x, int y, int z) {
        Block b = world.getBlock(x, y - 1, z);
        return b.getMaterial().isLiquid();
    }
}

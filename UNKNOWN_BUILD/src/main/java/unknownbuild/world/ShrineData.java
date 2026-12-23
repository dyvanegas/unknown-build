package unknownbuild.world;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.World;
import net.minecraft.world.WorldSavedData;
import net.minecraft.world.storage.MapStorage;

/**
 * Positions of generated shrines, saved with the world. Each entry is
 * {x, y, z, lastTriggerTick}. A lastTriggerTick of 0 means never triggered.
 * (y is the netherrack block; the redstone torch sits at y + 1.)
 */
public class ShrineData extends WorldSavedData {

    public static final String NAME = "unknownbuild_shrines";

    private final List<long[]> shrines = new ArrayList<long[]>();

    /** Forge's MapStorage creates this class by reflection with the name. */
    public ShrineData(String name) {
        super(name);
    }

    public static ShrineData get(World world) {
        MapStorage storage = world.perWorldStorage;
        ShrineData data = (ShrineData) storage.loadData(ShrineData.class, NAME);
        if (data == null) {
            data = new ShrineData(NAME);
            storage.setData(NAME, data);
        }
        return data;
    }

    public List<long[]> getShrines() {
        return shrines;
    }

    public void addShrine(int x, int y, int z) {
        shrines.add(new long[] { x, y, z, 0L });
        this.markDirty();
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        shrines.clear();
        NBTTagList list = tag.getTagList("shrines", 10);
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound t = list.getCompoundTagAt(i);
            shrines.add(new long[] {
                    t.getInteger("x"), t.getInteger("y"), t.getInteger("z"), t.getLong("t") });
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        NBTTagList list = new NBTTagList();
        for (long[] s : shrines) {
            NBTTagCompound t = new NBTTagCompound();
            t.setInteger("x", (int) s[0]);
            t.setInteger("y", (int) s[1]);
            t.setInteger("z", (int) s[2]);
            t.setLong("t", s[3]);
            list.appendTag(t);
        }
        tag.setTag("shrines", list);
    }
}

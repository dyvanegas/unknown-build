package unknownbuild.entity;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

/**
 * A Herobrine sighting. It never moves and never attacks. It stares at the
 * nearest player and vanishes when looked at for about 2.5 seconds, when the
 * player gets within 9 blocks, when hit, or after 30 seconds. It is never
 * saved to disk, so it cannot be waiting in a chunk when the world reloads.
 */
public class EntityHerobrine extends EntityLiving {

    private static final int MAX_LIFE_TICKS = 600;
    private static final int LOOK_TICKS_TO_VANISH = 50;
    private static final double VANISH_DISTANCE = 9.0D;

    private int lookTicks;

    public EntityHerobrine(World world) {
        super(world);
        this.setSize(0.6F, 1.8F);
        this.isImmuneToFire = true;
        this.experienceValue = 0;
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(20.0D);
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.0D);
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (this.worldObj.isRemote) {
            return;
        }
        if (this.ticksExisted > MAX_LIFE_TICKS) {
            this.setDead();
            return;
        }

        EntityPlayer player = this.worldObj.getClosestPlayerToEntity(this, 96.0D);
        if (player == null) {
            this.setDead();
            return;
        }

        this.faceEntity(player, 30.0F, 30.0F);
        this.rotationYawHead = this.rotationYaw;
        this.renderYawOffset = this.rotationYaw;

        if (this.getDistanceToEntity(player) < VANISH_DISTANCE) {
            this.setDead();
            return;
        }

        if (isBeingLookedAt(player)) {
            if (++this.lookTicks > LOOK_TICKS_TO_VANISH) {
                this.setDead();
            }
        } else if (this.lookTicks > 0) {
            this.lookTicks--;
        }
    }

    private boolean isBeingLookedAt(EntityPlayer player) {
        Vec3 look = player.getLook(1.0F);
        double dx = this.posX - player.posX;
        double dy = (this.posY + this.getEyeHeight()) - (player.posY + player.getEyeHeight());
        double dz = this.posZ - player.posZ;
        double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (len < 0.001D) {
            return true;
        }
        double dot = (look.xCoord * dx + look.yCoord * dy + look.zCoord * dz) / len;
        return dot > 0.96D && player.canEntityBeSeen(this);
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        // Any hit from a player makes it vanish; it never takes damage.
        if (source.getEntity() instanceof EntityPlayer && !this.worldObj.isRemote) {
            this.setDead();
        }
        return false;
    }

    @Override
    public boolean canBePushed() {
        return false;
    }

    /** Never saved: a sighting does not survive leaving the world. */
    @Override
    public boolean writeToNBTOptional(NBTTagCompound tag) {
        return false;
    }
}

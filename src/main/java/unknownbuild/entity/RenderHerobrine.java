package unknownbuild.entity;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

/** Standard biped model with a 64x32 skin (white eyes). Client only. */
public class RenderHerobrine extends RenderLiving {

    private static final ResourceLocation TEXTURE =
            new ResourceLocation("unknownbuild", "textures/entity/herobrine.png");

    public RenderHerobrine() {
        super(new ModelBiped(), 0.5F);
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return TEXTURE;
    }
}

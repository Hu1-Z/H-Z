package net.petemc.mutantszombies.client.renderer;

import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;
import net.petemc.mutantszombies.client.model.SplitHeadZombieModel;
import net.petemc.mutantszombies.entity.SplitHeadZombieEntity;
import org.jetbrains.annotations.NotNull;

public class SplitHeadZombieRenderer extends MobRenderer<SplitHeadZombieEntity, SplitHeadZombieModel<SplitHeadZombieEntity>> {
   public SplitHeadZombieRenderer(Context context) {
      super(context, new SplitHeadZombieModel(context.bakeLayer(SplitHeadZombieModel.LAYER_LOCATION)), 1.3F);
   }

   @NotNull
   public ResourceLocation getTextureLocation(@NotNull SplitHeadZombieEntity pEntity) {
      return ResourceLocation.fromNamespaceAndPath("mutantszombies", "textures/entities/splitheadzombie.png");
   }
}

package net.petemc.mutantszombies.client.renderer;

import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;
import net.petemc.mutantszombies.client.model.MutantBruteModel;
import net.petemc.mutantszombies.entity.MutantBruteEntity;
import org.jetbrains.annotations.NotNull;

public class MutantBruteRenderer extends MobRenderer<MutantBruteEntity, MutantBruteModel<MutantBruteEntity>> {
   public MutantBruteRenderer(Context context) {
      super(context, new MutantBruteModel(context.bakeLayer(MutantBruteModel.LAYER_LOCATION)), 1.3F);
   }

   @NotNull
   public ResourceLocation getTextureLocation(@NotNull MutantBruteEntity pEntity) {
      return ResourceLocation.fromNamespaceAndPath("mutantszombies", "textures/entities/mutantbrute.png");
   }
}

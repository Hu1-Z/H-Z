package org.teacon.xkdeco.client.model;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableList.Builder;
import it.unimi.dsi.fastutil.ints.IntList;
import it.unimi.dsi.fastutil.ints.IntListIterator;
import java.util.Collection;
import java.util.List;
import java.util.function.Function;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.BlockModelRotation;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import org.teacon.xkdeco.XKDeco;
import snownee.kiwi.util.NotNullByDefault;

@NotNullByDefault
public class AirDuctModel implements UnbakedModel {
   private final ResourceLocation straight;
   private final ResourceLocation corner;
   private final ResourceLocation cover;
   private final ResourceLocation frame;

   public AirDuctModel(ResourceLocation straight, ResourceLocation corner, ResourceLocation cover, ResourceLocation frame) {
      this.straight = straight;
      this.corner = corner;
      this.cover = cover;
      this.frame = frame;
   }

   public Collection<ResourceLocation> getDependencies() {
      return List.of(this.straight, this.corner, this.cover, this.frame);
   }

   public void resolveParents(Function<ResourceLocation, UnbakedModel> pResolver) {
      this.getDependencies().stream().map(pResolver).forEach($ -> $.resolveParents(pResolver));
   }

   @Nullable
   public BakedModel bake(ModelBaker pBaker, Function<Material, TextureAtlasSprite> pSpriteGetter, ModelState pState) {
      Builder<BakedModel> straightModels = ImmutableList.builder();

      for (BlockModelRotation rotation : List.of(BlockModelRotation.X90_Y90, BlockModelRotation.X0_Y0, BlockModelRotation.X90_Y0)) {
         BakedModel baked = pBaker.bake(this.straight, rotation);
         if (baked == null) {
            XKDeco.LOGGER.warn("Failed to bake air duct model: {}", this.straight);
            return null;
         }

         straightModels.add(baked);
      }

      Builder<BakedModel> cornerModels = ImmutableList.builder();
      IntListIterator var12 = IntList.of(0, 90, 270).iterator();

      while (var12.hasNext()) {
         int x = (Integer)var12.next();
         IntListIterator y = IntList.of(new int[]{0, 90, 180, 270}).iterator();

         while (y.hasNext()) {
            int yx = (Integer)y.next();
            BakedModel baked = pBaker.bake(this.corner, BlockModelRotation.by(x, yx));
            if (baked == null) {
               XKDeco.LOGGER.warn("Failed to bake air duct model: {}", this.corner);
               return null;
            }

            cornerModels.add(baked);
         }
      }

      Builder<BakedModel> coverModels = ImmutableList.builder();
      IntListIterator var15 = IntList.of(270, 90).iterator();

      while (var15.hasNext()) {
         int x = (Integer)var15.next();
         BakedModel baked = pBaker.bake(this.cover, BlockModelRotation.by(x, 0));
         if (baked == null) {
            XKDeco.LOGGER.warn("Failed to bake air duct model: {}", this.cover);
            return null;
         }

         coverModels.add(baked);
      }

      var15 = IntList.of(new int[]{180, 0, 90, 270}).iterator();

      while (var15.hasNext()) {
         int y = (Integer)var15.next();
         BakedModel baked = pBaker.bake(this.cover, BlockModelRotation.by(0, y));
         if (baked == null) {
            XKDeco.LOGGER.warn("Failed to bake air duct model: {}", this.cover);
            return null;
         }

         coverModels.add(baked);
      }

      BakedModel frameModel = pBaker.bake(this.frame, BlockModelRotation.X0_Y0);
      if (frameModel == null) {
         XKDeco.LOGGER.warn("Failed to bake air duct model: {}", this.frame);
         return null;
      } else {
         return new AirDuctBakedModel(straightModels.build(), cornerModels.build(), coverModels.build(), frameModel);
      }
   }
}

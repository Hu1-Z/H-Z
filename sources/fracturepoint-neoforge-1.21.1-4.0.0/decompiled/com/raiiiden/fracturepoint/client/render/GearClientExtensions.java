package com.raiiiden.fracturepoint.client.render;

import java.util.function.Supplier;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

public final class GearClientExtensions {
   private GearClientExtensions() {
   }

   public static IClientItemExtensions geoItem(final Supplier<ResourceLocation> model, final Supplier<ResourceLocation> texture) {
      return new IClientItemExtensions() {
         private StaticGeoItemRenderer renderer;

         public BlockEntityWithoutLevelRenderer getCustomRenderer() {
            if (this.renderer == null) {
               this.renderer = new StaticGeoItemRenderer(model.get(), texture.get());
            }

            return this.renderer;
         }
      };
   }

   public static IClientItemExtensions geoItem(final Supplier<ResourceLocation> model, final Supplier<ResourceLocation> texture, final Supplier<float[]> centre) {
      return new IClientItemExtensions() {
         private StaticGeoItemRenderer renderer;

         public BlockEntityWithoutLevelRenderer getCustomRenderer() {
            if (this.renderer == null) {
               this.renderer = new StaticGeoItemRenderer(model.get(), texture.get(), centre.get());
            }

            return this.renderer;
         }
      };
   }

   public static IClientItemExtensions centredGeoItem(final Supplier<ResourceLocation> model, final Supplier<ResourceLocation> texture) {
      return new IClientItemExtensions() {
         private StaticGeoItemRenderer renderer;

         public BlockEntityWithoutLevelRenderer getCustomRenderer() {
            if (this.renderer == null) {
               this.renderer = StaticGeoItemRenderer.centred(model.get(), texture.get());
            }

            return this.renderer;
         }
      };
   }

   public static IClientItemExtensions shield() {
      return new IClientItemExtensions() {
         private FsbShieldRenderer renderer;

         public BlockEntityWithoutLevelRenderer getCustomRenderer() {
            if (this.renderer == null) {
               this.renderer = new FsbShieldRenderer();
            }

            return this.renderer;
         }
      };
   }

   public static IClientItemExtensions patch() {
      return new IClientItemExtensions() {
         private PatchItemRenderer renderer;

         public BlockEntityWithoutLevelRenderer getCustomRenderer() {
            if (this.renderer == null) {
               this.renderer = new PatchItemRenderer();
            }

            return this.renderer;
         }
      };
   }
}

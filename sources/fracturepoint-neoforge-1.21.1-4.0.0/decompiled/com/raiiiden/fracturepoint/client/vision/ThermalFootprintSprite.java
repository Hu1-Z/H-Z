package com.raiiiden.fracturepoint.client.vision;

import com.raiiiden.fracturepoint.mixin.client.ParticleEngineAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.client.event.TextureAtlasStitchedEvent;

@EventBusSubscriber(modid = "fracturepoint", bus = Bus.MOD, value = Dist.CLIENT)
public final class ThermalFootprintSprite {
   private static final ResourceLocation SPRITE_ID = ResourceLocation.fromNamespaceAndPath("fracturepoint", "thermal_footprint");
   private static TextureAtlasSprite sprite;

   private ThermalFootprintSprite() {
   }

   public static TextureAtlasSprite get() {
      if (sprite != null) {
         return sprite;
      } else {
         Minecraft minecraft = Minecraft.getInstance();
         if (minecraft.particleEngine == null) {
            return null;
         } else {
            TextureAtlas atlas = ((ParticleEngineAccessor)minecraft.particleEngine).fracturepoint$getTextureAtlas();
            TextureAtlasSprite found = atlas.getSprite(SPRITE_ID);
            if (found != null && !MissingTextureAtlasSprite.getLocation().equals(found.contents().name())) {
               sprite = found;
               return sprite;
            } else {
               return null;
            }
         }
      }
   }

   @SubscribeEvent
   public static void onAtlasStitched(TextureAtlasStitchedEvent event) {
      if (event.getAtlas().location().equals(TextureAtlas.LOCATION_PARTICLES)) {
         sprite = null;
      }
   }
}

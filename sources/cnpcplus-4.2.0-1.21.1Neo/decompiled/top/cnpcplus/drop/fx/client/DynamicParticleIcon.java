package top.cnpcplus.drop.fx.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;

final class DynamicParticleIcon {
   private DynamicParticleIcon() {
   }

   static boolean tryBlit(GuiGraphics g, int x, int y, String particleId) {
      try {
         Minecraft mc = Minecraft.getInstance();
         ParticleEngine engine = mc.particleEngine;
         if (engine == null) {
            return false;
         }

         ResourceLocation id = ResourceLocation.tryParse(particleId);
         if (id == null) {
            return false;
         }

         if (((ParticleEngineSpriteAccess)engine).cnpcplus$getSpriteSets().get(id) instanceof SpriteSet set) {
            TextureAtlasSprite sprite = set.get(0, 1);
            if (sprite == null) {
               return false;
            }

            g.blit(x, y, 8, 8, 0, sprite);
            return true;
         } else {
            return false;
         }
      } catch (Throwable t) {
         return false;
      }
   }
}

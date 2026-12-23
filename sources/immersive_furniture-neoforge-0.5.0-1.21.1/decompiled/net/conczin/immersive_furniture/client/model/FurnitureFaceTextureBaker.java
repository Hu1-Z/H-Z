package net.conczin.immersive_furniture.client.model;

import com.mojang.blaze3d.platform.NativeImage;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.conczin.immersive_furniture.client.Utils;
import net.conczin.immersive_furniture.config.Config;
import net.conczin.immersive_furniture.data.ElementRotation;
import net.conczin.immersive_furniture.data.FurnitureData;
import net.conczin.immersive_furniture.data.ModelUtils;
import net.conczin.immersive_furniture.data.TransparencyType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.BlockElementFace;
import net.minecraft.client.renderer.block.model.BlockFaceUV;
import net.minecraft.core.Direction;
import org.joml.Vector2i;
import org.joml.Vector3f;
import org.joml.Vector3i;

final class FurnitureFaceTextureBaker {
   private final DynamicAtlas atlas;
   private final boolean inEditor;
   private final boolean storeTextures;
   private final List<FurnitureData.Element> elements;
   private final Map<Integer, AmbientOcclusion> ambientOcclusion = new HashMap<>();

   FurnitureFaceTextureBaker(DynamicAtlas atlas, boolean inEditor, boolean storeTextures, List<FurnitureData.Element> elements) {
      this.atlas = atlas;
      this.inEditor = inEditor;
      this.storeTextures = inEditor || storeTextures;
      this.elements = elements;
   }

   BlockElementFace bake(FurnitureData.Element element, Direction direction, int state, Direction cullDirection, int tintIndex) {
      Vector2i dimensions = ModelUtils.getFaceDimensions(element, direction);
      int padding = this.getPadding();
      DynamicAtlas.Quad quad = this.atlas
         .allocate((int)(Math.ceil((double)dimensions.x / padding) * padding), (int)(Math.ceil((double)dimensions.y / padding) * padding));
      if (quad.w() > 0 && quad.h() > 0) {
         this.writeTexture(element, direction, state, dimensions, quad);
      }

      float uvScale = 16.0F / this.atlas.size;
      return new BlockElementFace(
         cullDirection,
         tintIndex,
         "0",
         new BlockFaceUV(new float[]{quad.x() * uvScale, quad.y() * uvScale, (quad.x() + dimensions.x()) * uvScale, (quad.y() + dimensions.y()) * uvScale}, 0)
      );
   }

   private int getPadding() {
      if (this.atlas != DynamicAtlas.BAKED) {
         return 1;
      }

      int mipLevel = (Integer)Minecraft.getInstance().options.mipmapLevels().get();
      int pressureReduction = this.atlas.getUsage() > 0.75 ? 2 : (this.atlas.getUsage() > 0.5 ? 1 : 0);
      return 1 << Math.max(0, Math.min(mipLevel - pressureReduction, Config.getInstance().maxMipLevel));
   }

   private void writeTexture(FurnitureData.Element element, Direction direction, int state, Vector2i dimensions, DynamicAtlas.Quad quad) {
      NativeImage pixels = this.atlas.getPixels();
      assert pixels != null;
      int[] baked = this.inEditor ? null : element.bakedTextures.get(direction, state);
      boolean useBaked = baked != null && baked.length == dimensions.x * dimensions.y;
      if (!useBaked) {
         baked = new int[dimensions.x * dimensions.y];
      }

      boolean useAmbientOcclusion = !useBaked && element.emission != 15;
      ElementRotation rotation = element.getRotation();
      Vector3f normal = useAmbientOcclusion ? ModelUtils.getElementRotation(rotation).transform(direction.step()) : null;
      AmbientOcclusion.Sampler aoSampler = useAmbientOcclusion ? this.getAmbientOcclusion(state).createSampler(normal) : null;
      Vector3f center = useBaked ? null : element.getCenter();
      Vector3f position = useAmbientOcclusion ? new Vector3f() : null;
      Vector3i integerPosition = useAmbientOcclusion ? new Vector3i() : null;
      FurnitureData.LightMaterialEffect lightEffect = element.material.lightEffect;

      for (int x = 0; x < dimensions.x; x++) {
         for (int y = 0; y < dimensions.y; y++) {
            int index = x + y * dimensions.x;
            int color = useBaked
               ? baked[index]
               : this.shadePixel(element, direction, dimensions, x, y, rotation, center, lightEffect, aoSampler, position, integerPosition);
            baked[index] = color;
            pixels.setPixelRGBA(quad.x() + x, quad.y() + y, color);
         }
      }

      padTexture(pixels, dimensions, quad);
      this.atlas.setDirty();
      if (this.storeTextures && !useBaked) {
         element.bakedTextures.put(direction, state, baked);
      }
   }

   private int shadePixel(
      FurnitureData.Element element,
      Direction direction,
      Vector2i dimensions,
      int x,
      int y,
      ElementRotation rotation,
      Vector3f center,
      FurnitureData.LightMaterialEffect effect,
      AmbientOcclusion.Sampler aoSampler,
      Vector3f position,
      Vector3i integerPosition
   ) {
      int sourceColor = MaterialSource.fromCube(element.material, direction, center, x, y, dimensions.x, dimensions.y);
      int r = sourceColor >> 16 & 0xFF;
      int g = sourceColor >> 8 & 0xFF;
      int b = sourceColor & 0xFF;
      int a = sourceColor >>> 24;
      float[] hsv = Utils.rgbToHsv(r / 255.0F, g / 255.0F, b / 255.0F);
      if (Math.abs(effect.hue) >= 1.0F) {
         hsv[0] = positiveModulo(effect.hue * 1.8F, 360.0F);
      }

      hsv[1] = Math.max(0.0F, Math.min(1.0F, hsv[1] + effect.saturation * 0.01F));
      hsv[2] = Math.max(0.0F, Math.min(1.0F, hsv[2] + effect.value * 0.01F));
      float[] rgb = Utils.hsvToRgbRaw(hsv[0], hsv[1], hsv[2]);
      r = (int)(rgb[0] * 255.0F);
      g = (int)(rgb[1] * 255.0F);
      b = (int)(rgb[2] * 255.0F);
      float light = 1.0F;
      float roundness = effect.roundness / 75.0F;
      if (roundness != 0.0F) {
         light = quantize(x, y, getLight(x, y, dimensions));
         light = light * roundness + (1.0F - roundness * 0.5F);
      }

      light += effect.brightness / 100.0F;
      if (aoSampler != null) {
         position.set(ModelUtils.to3D(element, direction, x, y, integerPosition));
         ModelUtils.applyElementRotation(position, rotation);
         float ambientLight = Math.min(1.0F, Math.max(0.0F, 1.0F - aoSampler.sample(position) * 1.5F));
         float emission = element.emission / 15.0F;
         light *= ambientLight * (1.0F - emission) + emission;
      }

      float contrast = effect.contrast / 100.0F;
      r = applyContrast(r, contrast, light);
      g = applyContrast(g, contrast, light);
      b = applyContrast(b, contrast, light);
      return a << 24 | r << 16 | g << 8 | b;
   }

   private AmbientOcclusion getAmbientOcclusion(int state) {
      return this.ambientOcclusion.computeIfAbsent(state, ignored -> {
         AmbientOcclusion ao = new AmbientOcclusion();

         for (FurnitureData.Element element : this.elements) {
            if (element.type == FurnitureData.ElementType.ELEMENT && element.isMasked(state)) {
               ao.place(element, element.material.transparency == TransparencyType.SOLID ? 1.0F : 0.25F);
            }
         }

         return ao;
      });
   }

   private static void padTexture(NativeImage pixels, Vector2i dimensions, DynamicAtlas.Quad quad) {
      for (int x = dimensions.x(); x < quad.w(); x++) {
         for (int y = 0; y < dimensions.y(); y++) {
            pixels.setPixelRGBA(quad.x() + x, quad.y() + y, pixels.getPixelRGBA(quad.x() + x - 1, quad.y() + y));
         }
      }

      for (int y = dimensions.y(); y < quad.h(); y++) {
         for (int x = 0; x < quad.w(); x++) {
            pixels.setPixelRGBA(quad.x() + x, quad.y() + y, pixels.getPixelRGBA(quad.x() + x, quad.y() + y - 1));
         }
      }
   }

   private static int applyContrast(int color, float contrast, float light) {
      return (int)Math.max(0.0, Math.min(255.0, ((color - 128) * (1.0F + contrast) + 128.0F) * light));
   }

   private static float positiveModulo(float value, float modulus) {
      return (value % modulus + modulus) % modulus;
   }

   private static float getLight(int x, int y, Vector2i dimensions) {
      float rx = x / (dimensions.x - 1.0F) * 2.0F - 1.0F;
      float ry = y / (dimensions.y - 1.0F) * 2.0F - 1.0F;
      float r = 1.0F - Math.max(Math.abs(rx), Math.abs(ry)) * 0.95F;
      float dist = Math.max(0.0F, 1.0F - (float)Math.sqrt(rx * rx + ry * ry) / 1.42F);
      return (float)Math.sqrt(r * (1.0F - r) + dist * r);
   }

   private static float quantize(int x, int y, float light) {
      int levels = 8;
      int hash = x * 668265261 ^ y * -2048144789;
      hash ^= hash >>> 16;
      hash *= -2048144789;
      hash ^= hash >>> 13;
      hash *= -1028477387;
      hash ^= hash >>> 16;
      float n = (float)(hash & 4294967295L) / 4.2949673E9F;
      return (float)Math.round(light * levels + n) / levels;
   }
}

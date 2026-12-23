package com.moulberry.axiom.operations;

import com.moulberry.axiom.BlueNoiseArray;
import com.moulberry.axiom.block_maps.BlockColourMap;
import com.moulberry.axiom.clipboard.Selection;
import com.moulberry.axiom.clipboard.SelectionBuffer;
import com.moulberry.axiom.render.regions.ChunkedBlockRegion;
import com.moulberry.axiom.utils.BlockHelper;
import com.moulberry.axiom.utils.BlockWithFloat;
import com.moulberry.axiom.utils.RegionHelper;
import com.moulberry.axiom.world_modification.HistoryEntry;
import java.text.NumberFormat;
import java.util.List;
import net.minecraft.class_1937;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_310;
import net.minecraft.class_638;
import net.minecraft.class_2338.class_2339;

public class AutoshadeOperation {
   public static void autoshade(
      boolean sunShade,
      boolean ambientShade,
      AutoshadeShading shading,
      float globalIllumination,
      float dither,
      List<BlockWithFloat> customPalette,
      int paletteFlags
   ) {
      SelectionBuffer selectionBuffer = Selection.getSelectionBuffer();
      globalIllumination = Math.max(0.0F, Math.min(1.0F, globalIllumination));
      dither = Math.max(0.0F, Math.min(1.0F, dither));
      if (selectionBuffer instanceof SelectionBuffer.AABB aabb) {
         autoshadeAABB(aabb, sunShade, ambientShade, shading, globalIllumination, dither, customPalette, paletteFlags);
      } else if (selectionBuffer instanceof SelectionBuffer.Set set) {
         autoshadeSet(set, sunShade, ambientShade, shading, globalIllumination, dither, customPalette, paletteFlags);
      }
   }

   private static void autoshadeSet(
      SelectionBuffer.Set set,
      boolean sunShade,
      boolean ambientShade,
      AutoshadeShading shading,
      float globalIllumination,
      float dither,
      List<BlockWithFloat> customPalette,
      int paletteFlags
   ) {
      class_638 world = class_310.method_1551().field_1687;
      if (world != null) {
         if (sunShade || ambientShade) {
            class_2339 mutableBlockPos = new class_2339();
            ChunkedBlockRegion blockRegion = new ChunkedBlockRegion();
            float customPaletteTotal = 0.0F;
            if (customPalette != null) {
               for (BlockWithFloat blockWithFloat : customPalette) {
                  customPaletteTotal += blockWithFloat.percentage()[0];
               }
            }

            float customPaletteTotalF = customPaletteTotal;
            set.selectionRegion
               .forEach(
                  (x, y, z) -> {
                     class_2680 shadedBlock = getShadedBlock(
                        world,
                        x,
                        y,
                        z,
                        mutableBlockPos,
                        sunShade,
                        ambientShade,
                        shading,
                        globalIllumination,
                        dither,
                        customPalette,
                        customPaletteTotalF,
                        paletteFlags
                     );
                     if (shadedBlock != null) {
                        blockRegion.addBlock(x, y, z, shadedBlock);
                     }
                  }
               );
            String blockCountString = NumberFormat.getNumberInstance().format(blockRegion.count());
            RegionHelper.pushBlockRegionChange(blockRegion, "Autoshade (" + blockCountString + " blocks)", HistoryEntry.MODIFIER_SELECT_ON_BACKSTEP);
         }
      }
   }

   private static void autoshadeAABB(
      SelectionBuffer.AABB aabb,
      boolean sunShade,
      boolean ambientShade,
      AutoshadeShading shading,
      float globalIllumination,
      float dither,
      List<BlockWithFloat> customPalette,
      int paletteFlags
   ) {
      class_638 world = class_310.method_1551().field_1687;
      if (world != null) {
         if (sunShade || ambientShade) {
            class_2339 mutableBlockPos = new class_2339();
            ChunkedBlockRegion blockRegion = new ChunkedBlockRegion();
            float customPaletteTotal = 0.0F;
            if (customPalette != null) {
               for (BlockWithFloat blockWithFloat : customPalette) {
                  customPaletteTotal += blockWithFloat.percentage()[0];
               }
            }

            int minX = aabb.min().method_10263();
            int minY = aabb.min().method_10264();
            int minZ = aabb.min().method_10260();
            int maxX = aabb.max().method_10263();
            int maxY = aabb.max().method_10264();
            int maxZ = aabb.max().method_10260();

            for (int x = minX; x <= maxX; x++) {
               for (int y = minY; y <= maxY; y++) {
                  for (int z = minZ; z <= maxZ; z++) {
                     class_2680 shadedBlock = getShadedBlock(
                        world,
                        x,
                        y,
                        z,
                        mutableBlockPos,
                        sunShade,
                        ambientShade,
                        shading,
                        globalIllumination,
                        dither,
                        customPalette,
                        customPaletteTotal,
                        paletteFlags
                     );
                     if (shadedBlock != null) {
                        blockRegion.addBlock(x, y, z, shadedBlock);
                     }
                  }
               }
            }

            String blockCountString = NumberFormat.getNumberInstance().format(blockRegion.count());
            RegionHelper.pushBlockRegionChange(blockRegion, "Autoshade (" + blockCountString + " blocks)", HistoryEntry.MODIFIER_SELECT_ON_BACKSTEP);
         }
      }
   }

   private static class_2680 getShadedBlock(
      class_1937 world,
      int x,
      int y,
      int z,
      class_2339 mutableBlockPos,
      boolean sunShade,
      boolean ambientShade,
      AutoshadeShading shading,
      float globalIllumination,
      float dither,
      List<BlockWithFloat> customPalette,
      float customPaletteTotal,
      int paletteFlags
   ) {
      class_2680 block = world.method_8320(mutableBlockPos.method_10103(x, y, z));
      if (!BlockHelper.hasCollision(block)) {
         return null;
      }

      class_243 lab = BlockColourMap.getLab(block.method_26204());
      if (lab == null) {
         return block;
      }

      if (BlockHelper.hasCollision(world.method_8320(mutableBlockPos.method_10103(x + 1, y, z)))
         && BlockHelper.hasCollision(world.method_8320(mutableBlockPos.method_10103(x - 1, y, z)))
         && BlockHelper.hasCollision(world.method_8320(mutableBlockPos.method_10103(x, y + 1, z)))
         && BlockHelper.hasCollision(world.method_8320(mutableBlockPos.method_10103(x, y - 1, z)))
         && BlockHelper.hasCollision(world.method_8320(mutableBlockPos.method_10103(x, y, z + 1)))
         && BlockHelper.hasCollision(world.method_8320(mutableBlockPos.method_10103(x, y, z - 1)))) {
         return block;
      }

      float offsetX = 0.0F;
      float offsetY = 0.0F;
      float offsetZ = 0.0F;
      float filled = 0.0F;
      float total = 0.0F;

      for (int xo = -8; xo <= 8; xo++) {
         for (int yo = -8; yo <= 8; yo++) {
            for (int zo = -8; zo <= 8; zo++) {
               int distSq = xo * xo + yo * yo + zo * zo;
               if (distSq <= 72) {
                  total++;
                  class_2680 neighbor = world.method_8320(mutableBlockPos.method_10103(x + xo, y + yo, z + zo));
                  if (BlockHelper.hasCollision(neighbor)) {
                     float factor = 1.0F / (float)Math.max(1.0, Math.sqrt(distSq));
                     filled++;
                     offsetX -= xo * factor;
                     offsetY -= yo * factor;
                     offsetZ -= zo * factor;
                  }
               }
            }
         }
      }

      float shade = 1.0F;
      if (ambientShade) {
         float ambientFactor = Math.min(1.0F, Math.max(0.0F, 2.0F * (1.0F - filled / total)));
         shade *= Math.max(globalIllumination, ambientFactor * ambientFactor);
      }

      if (sunShade && (offsetX != 0.0F || offsetY != 0.0F || offsetZ != 0.0F)) {
         float invNormalLength = 1.0F / (float)Math.sqrt(offsetX * offsetX + offsetY * offsetY + offsetZ * offsetZ);
         float normalX = offsetX * invNormalLength;
         float normalY = offsetY * invNormalLength;
         float normalZ = offsetZ * invNormalLength;
         float sunDot = 0.0F;

         for (class_243 vector : shading.vectors) {
            double newSunDot = vector.field_1352 * normalX + vector.field_1351 * normalY + vector.field_1350 * normalZ;
            sunDot = (float)Math.max(sunDot, newSunDot * 0.5 + 0.5);
         }

         for (AutoshadeShading.PositionWithIntensity position : shading.positions) {
            double deltaX = position.x() - (x + 0.5);
            double deltaY = position.y() - (y + 0.5);
            double deltaZ = position.z() - (z + 0.5);
            double deltaDist = (float)Math.sqrt(deltaX * deltaX + deltaY * deltaY + deltaZ * deltaZ);
            double newSunDot = deltaX / deltaDist * normalX + deltaY / deltaDist * normalY + deltaZ / deltaDist * normalZ;
            sunDot = (float)Math.max(sunDot, (newSunDot * 0.5 + 0.5) * Math.sqrt(position.intensity()));
         }

         shade *= Math.max(globalIllumination, sunDot);
      }

      if (shade < 0.0F) {
         shade = 0.0F;
      }

      if (shade > 1.0F) {
         shade = 1.0F;
      }

      if (dither > 0.01) {
         float noise = BlueNoiseArray.NOISE[(x & 31) + (y & 31) * 32 + (z & 31) * 32 * 32];
         shade += noise * dither - dither / 2.0F;
         if (shade < 0.0F) {
            shade = 0.0F;
         }

         if (shade > 1.0F) {
            shade = 1.0F;
         }
      }

      if (customPalette == null) {
         double lightness = lab.field_1352 * shade;
         return BlockColourMap.getNearestLab(lightness, lab.field_1351, lab.field_1350, paletteFlags);
      }

      float shadeTimesTotal = shade * customPaletteTotal;
      class_2680 shadedBlock = null;

      for (BlockWithFloat blockWithFloat : customPalette) {
         shadeTimesTotal -= blockWithFloat.percentage()[0];
         if (shadeTimesTotal <= 0.0F) {
            shadedBlock = blockWithFloat.blockState().getVanillaState();
            break;
         }
      }

      if (shadedBlock == null) {
         shadedBlock = customPalette.get(customPalette.size() - 1).blockState().getVanillaState();
      }

      return shadedBlock;
   }
}

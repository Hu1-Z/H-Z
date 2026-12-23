package com.alcatrazescapee.primalwinter.client;

import com.alcatrazescapee.primalwinter.blocks.PrimalWinterBlocks;
import com.alcatrazescapee.primalwinter.platform.XPlatform;
import com.alcatrazescapee.primalwinter.platform.client.BlockColorCallback;
import com.alcatrazescapee.primalwinter.platform.client.FogColorCallback;
import com.alcatrazescapee.primalwinter.platform.client.FogDensityCallback;
import com.alcatrazescapee.primalwinter.platform.client.ItemColorCallback;
import com.alcatrazescapee.primalwinter.platform.client.ParticleProviderCallback;
import com.alcatrazescapee.primalwinter.platform.client.XPlatformClient;
import java.util.function.Supplier;
import net.minecraft.Util;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.FoliageColor;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FogType;

public final class ClientEventHandler {
   private static float prevFogDensity = -1.0F;
   private static long prevFogTick = -1L;

   public static void setupClient() {
      cutout(PrimalWinterBlocks.SNOWY_MANGROVE_ROOTS);
      cutout(PrimalWinterBlocks.SNOWY_VINE);
      cutout(PrimalWinterBlocks.SNOWY_SUGAR_CANE);
      cutout(PrimalWinterBlocks.SNOWY_CACTUS);
      cutout(PrimalWinterBlocks.SNOWY_BAMBOO);
      cutout(PrimalWinterBlocks.SNOWY_LILY_PAD);
   }

   private static void cutout(Supplier<Block> block) {
      XPlatformClient.INSTANCE.setRenderType(block.get(), RenderType.cutout());
   }

   public static void setupBlockColors(BlockColorCallback colors) {
      colors.accept((state, world, pos, tintIndex) -> tintIndex == 0 ? FoliageColor.getEvergreenColor() : 0, PrimalWinterBlocks.SNOWY_SPRUCE_LEAVES.get());
      colors.accept((state, world, pos, tintIndex) -> tintIndex == 0 ? FoliageColor.getBirchColor() : 0, PrimalWinterBlocks.SNOWY_BIRCH_LEAVES.get());
      colors.accept(
         (state, world, pos, tintIndex) -> {
            if (tintIndex != 0) {
               return 16777215;
            } else {
               return world != null && pos != null ? BiomeColors.getAverageFoliageColor(world, pos) : FoliageColor.getDefaultColor();
            }
         },
         PrimalWinterBlocks.SNOWY_OAK_LEAVES.get(),
         PrimalWinterBlocks.SNOWY_DARK_OAK_LEAVES.get(),
         PrimalWinterBlocks.SNOWY_JUNGLE_LEAVES.get(),
         PrimalWinterBlocks.SNOWY_ACACIA_LEAVES.get(),
         PrimalWinterBlocks.SNOWY_MANGROVE_LEAVES.get(),
         PrimalWinterBlocks.SNOWY_VINE.get()
      );
   }

   public static void setupItemColors(ItemColorCallback colors) {
      colors.accept(
         (stack, tintIndex) -> {
            if (tintIndex == 0) {
               BlockState state = ((BlockItem)stack.getItem()).getBlock().defaultBlockState();
               return Minecraft.getInstance().getBlockColors().getColor(state, null, null, tintIndex);
            } else {
               return 16777215;
            }
         },
         (ItemLike)PrimalWinterBlocks.SNOWY_VINE.get(),
         (ItemLike)PrimalWinterBlocks.SNOWY_OAK_LEAVES.get(),
         (ItemLike)PrimalWinterBlocks.SNOWY_SPRUCE_LEAVES.get(),
         (ItemLike)PrimalWinterBlocks.SNOWY_BIRCH_LEAVES.get(),
         (ItemLike)PrimalWinterBlocks.SNOWY_JUNGLE_LEAVES.get(),
         (ItemLike)PrimalWinterBlocks.SNOWY_ACACIA_LEAVES.get(),
         (ItemLike)PrimalWinterBlocks.SNOWY_DARK_OAK_LEAVES.get()
      );
   }

   public static void setupParticleFactories(ParticleProviderCallback particles) {
      particles.accept((ParticleType)PrimalWinterAmbience.SNOW.get(), SnowParticle.Provider::new);
   }

   public static void renderFogColors(Camera camera, float partialTick, FogColorCallback callback) {
      if (camera.getEntity() instanceof Player player && camera.getFluidInCamera() == FogType.NONE && prevFogDensity > 0.0F) {
         float angle = player.level().getSunAngle(partialTick);
         float height = Mth.cos(angle);
         float delta = Mth.clamp((height + 0.4F) / 0.8F, 0.0F, 1.0F);
         int colorDay = XPlatform.INSTANCE.config().fogColorDay.getAsInt();
         int colorNight = XPlatform.INSTANCE.config().fogColorNight.getAsInt();
         float red = (colorDay >> 16 & 0xFF) * delta + (colorNight >> 16 & 0xFF) * (1.0F - delta);
         float green = (colorDay >> 8 & 0xFF) * delta + (colorNight >> 8 & 0xFF) * (1.0F - delta);
         float blue = (colorDay & 0xFF) * delta + (colorNight & 0xFF) * (1.0F - delta);
         callback.accept(red / 255.0F, green / 255.0F, blue / 255.0F);
      }
   }

   public static void renderFogDensity(Camera camera, FogDensityCallback callback) {
      if (camera.getEntity() instanceof Player player) {
         long thisTick = Util.getMillis();
         boolean firstTick = prevFogTick == -1L;
         float deltaTick = firstTick ? 1.0E10F : (float)(thisTick - prevFogTick) * 5.0E-5F;
         prevFogTick = thisTick;
         float expectedFogDensity = 0.0F;
         Level level = player.level();
         if (XPlatform.INSTANCE.config().isWinterDimension(level.dimension())) {
            int light = level.getBrightness(LightLayer.SKY, BlockPos.containing(player.getEyePosition()));
            expectedFogDensity = Mth.clampedMap(light, 0.0F, 15.0F, 0.0F, 1.0F);
         }

         float renderDistanceAdjustment = 192.0F / Minecraft.getInstance().gameRenderer.getRenderDistance();
         if (expectedFogDensity > prevFogDensity) {
            prevFogDensity = Math.min(prevFogDensity + 4.0F * deltaTick, expectedFogDensity);
         } else if (expectedFogDensity < prevFogDensity) {
            prevFogDensity = Math.max(prevFogDensity - deltaTick, expectedFogDensity);
         }

         if (camera.getFluidInCamera() != FogType.NONE) {
            prevFogDensity = -1.0F;
            prevFogTick = -1L;
         }

         if (prevFogDensity > 0.0F) {
            float scaledDelta = 1.0F - (1.0F - prevFogDensity) * (1.0F - prevFogDensity);
            float fogDensity = (float)XPlatform.INSTANCE.config().fogDensity.getAsDouble();
            float farPlaneScale = Mth.lerp(scaledDelta, 1.0F, fogDensity) * renderDistanceAdjustment;
            float nearPlaneScale = Mth.lerp(scaledDelta, 1.0F, 0.3F * fogDensity) * renderDistanceAdjustment;
            callback.accept(nearPlaneScale, farPlaneScale);
         }
      }
   }
}

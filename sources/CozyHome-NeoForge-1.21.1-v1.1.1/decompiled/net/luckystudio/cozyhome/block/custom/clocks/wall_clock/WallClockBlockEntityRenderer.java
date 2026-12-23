package net.luckystudio.cozyhome.block.custom.clocks.wall_clock;

import com.google.common.collect.Maps;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.Map;
import net.luckystudio.cozyhome.block.util.ModProperties;
import net.luckystudio.cozyhome.client.ModEntityModelLayers;
import net.minecraft.Util;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;

public class WallClockBlockEntityRenderer implements BlockEntityRenderer<WallClockBlockEntity> {
   private final WallClockModel wall_clock;
   private static final Map<WallClockBlock.ClockType, ResourceLocation> grandfather_clock_TEXTURES = (Map<WallClockBlock.ClockType, ResourceLocation>)Util.make(
      Maps.newHashMap(), map -> {
         map.put(WallClockBlock.Type.OAK, ResourceLocation.fromNamespaceAndPath("cozyhome", "textures/block/wall_clock/oak_wall_clock.png"));
         map.put(WallClockBlock.Type.SPRUCE, ResourceLocation.fromNamespaceAndPath("cozyhome", "textures/block/wall_clock/spruce_wall_clock.png"));
         map.put(WallClockBlock.Type.BIRCH, ResourceLocation.fromNamespaceAndPath("cozyhome", "textures/block/wall_clock/birch_wall_clock.png"));
         map.put(WallClockBlock.Type.JUNGLE, ResourceLocation.fromNamespaceAndPath("cozyhome", "textures/block/wall_clock/jungle_wall_clock.png"));
         map.put(WallClockBlock.Type.ACACIA, ResourceLocation.fromNamespaceAndPath("cozyhome", "textures/block/wall_clock/acacia_wall_clock.png"));
         map.put(WallClockBlock.Type.DARK_OAK, ResourceLocation.fromNamespaceAndPath("cozyhome", "textures/block/wall_clock/dark_oak_wall_clock.png"));
         map.put(WallClockBlock.Type.MANGROVE, ResourceLocation.fromNamespaceAndPath("cozyhome", "textures/block/wall_clock/mangrove_wall_clock.png"));
         map.put(WallClockBlock.Type.CHERRY, ResourceLocation.fromNamespaceAndPath("cozyhome", "textures/block/wall_clock/cherry_wall_clock.png"));
         map.put(WallClockBlock.Type.BAMBOO, ResourceLocation.fromNamespaceAndPath("cozyhome", "textures/block/wall_clock/bamboo_wall_clock.png"));
         map.put(WallClockBlock.Type.CRIMSON, ResourceLocation.fromNamespaceAndPath("cozyhome", "textures/block/wall_clock/crimson_wall_clock.png"));
         map.put(WallClockBlock.Type.WARPED, ResourceLocation.fromNamespaceAndPath("cozyhome", "textures/block/wall_clock/warped_wall_clock.png"));
         map.put(WallClockBlock.Type.QUARTZ, ResourceLocation.fromNamespaceAndPath("cozyhome", "textures/block/wall_clock/quartz_wall_clock_hands.png"));
         map.put(WallClockBlock.Type.PRINCESS, ResourceLocation.fromNamespaceAndPath("cozyhome", "textures/block/wall_clock/princess_wall_clock.png"));
         map.put(WallClockBlock.Type.IRON, ResourceLocation.fromNamespaceAndPath("cozyhome", "textures/block/wall_clock/iron_wall_clock.png"));
         map.put(WallClockBlock.Type.GLASS, ResourceLocation.fromNamespaceAndPath("cozyhome", "textures/block/wall_clock/glass_wall_clock.png"));
         map.put(WallClockBlock.Type.UNDEAD, ResourceLocation.fromNamespaceAndPath("cozyhome", "textures/block/wall_clock/undead_wall_clock.png"));
         map.put(WallClockBlock.Type.OMINOUS, ResourceLocation.fromNamespaceAndPath("cozyhome", "textures/block/wall_clock/ominous_wall_clock_inactive.png"));
      }
   );

   public int getViewDistance() {
      return 64;
   }

   public WallClockBlockEntityRenderer(Context ctx) {
      this.wall_clock = new WallClockModel(ctx.bakeLayer(ModEntityModelLayers.WALL_CLOCK));
   }

   public void render(WallClockBlockEntity entity, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int light, int overlay) {
      BlockState blockState = entity.getBlockState();
      matrices.pushPose();
      matrices.translate(0.5, 1.5, 0.5);
      matrices.mulPose(Axis.XP.rotationDegrees(180.0F));
      matrices.mulPose(Axis.YP.rotationDegrees(ModProperties.setSeatRotationFromFacing(entity.getBlockState())));
      WallClockBlock.ClockType clockType = ((WallClockBlock)blockState.getBlock()).getClockType();
      float interpolatedHourAngle = lerpAngleDegrees(tickDelta, entity.lastHourHandAngle, entity.currentHourHandAngle);
      float interpolatedMinuteAngle = lerpAngleDegrees(tickDelta, entity.lastMinuteHandAngle, entity.currentMinuteHandAngle);
      this.wall_clock.setAngles(interpolatedHourAngle * (float) (Math.PI / 180.0), interpolatedMinuteAngle * (float) (Math.PI / 180.0));
      RenderType clockRenderLayer = getClockRenderLayer(clockType);
      VertexConsumer clockVertexConsumer = vertexConsumers.getBuffer(clockRenderLayer);
      if (clockType == WallClockBlock.Type.QUARTZ) {
         matrices.translate(0.0, 0.0, -0.015625);
         this.wall_clock.renderHands(matrices, clockVertexConsumer, light, overlay);
      } else {
         this.wall_clock.renderToBuffer(matrices, clockVertexConsumer, light, overlay);
      }

      matrices.popPose();
   }

   private static float lerpAngleDegrees(float tickDelta, float start, float end) {
      return start + tickDelta * Mth.wrapDegrees(end - start);
   }

   public static RenderType getClockRenderLayer(WallClockBlock.ClockType type) {
      ResourceLocation identifier = grandfather_clock_TEXTURES.get(type);
      return RenderType.entityCutoutNoCullZOffset(identifier);
   }
}

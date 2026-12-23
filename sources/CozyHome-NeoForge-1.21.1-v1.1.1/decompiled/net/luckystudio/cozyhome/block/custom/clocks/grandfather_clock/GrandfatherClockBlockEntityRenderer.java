package net.luckystudio.cozyhome.block.custom.clocks.grandfather_clock;

import com.google.common.collect.Maps;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.Map;
import net.luckystudio.cozyhome.block.util.ModProperties;
import net.luckystudio.cozyhome.block.util.enums.TripleTallBlock;
import net.luckystudio.cozyhome.client.ModEntityModelLayers;
import net.minecraft.Util;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.RotationSegment;

public class GrandfatherClockBlockEntityRenderer implements BlockEntityRenderer<GrandfatherClockBlockEntity> {
   private static final ResourceLocation QUARTZ_DIAL_TEXTURE = ResourceLocation.fromNamespaceAndPath(
      "cozyhome", "textures/block/grandfather_clock/quartz_grandfather_clock_dial.png"
   );
   private final GrandfatherClockModel grandfatherClock;
   private final QuartzGrandfatherClockDialModel quartzDial;
   private static final Map<GrandfatherClockBlock.GrandfatherClockType, ResourceLocation> TEXTURES = (Map<GrandfatherClockBlock.GrandfatherClockType, ResourceLocation>)Util.make(
      Maps.newHashMap(),
      map -> {
         map.put(
            GrandfatherClockBlock.Type.OAK, ResourceLocation.fromNamespaceAndPath("cozyhome", "textures/block/grandfather_clock/oak_grandfather_clock.png")
         );
         map.put(
            GrandfatherClockBlock.Type.SPRUCE,
            ResourceLocation.fromNamespaceAndPath("cozyhome", "textures/block/grandfather_clock/spruce_grandfather_clock.png")
         );
         map.put(
            GrandfatherClockBlock.Type.BIRCH, ResourceLocation.fromNamespaceAndPath("cozyhome", "textures/block/grandfather_clock/birch_grandfather_clock.png")
         );
         map.put(
            GrandfatherClockBlock.Type.JUNGLE,
            ResourceLocation.fromNamespaceAndPath("cozyhome", "textures/block/grandfather_clock/jungle_grandfather_clock.png")
         );
         map.put(
            GrandfatherClockBlock.Type.ACACIA,
            ResourceLocation.fromNamespaceAndPath("cozyhome", "textures/block/grandfather_clock/acacia_grandfather_clock.png")
         );
         map.put(
            GrandfatherClockBlock.Type.DARK_OAK,
            ResourceLocation.fromNamespaceAndPath("cozyhome", "textures/block/grandfather_clock/dark_oak_grandfather_clock.png")
         );
         map.put(
            GrandfatherClockBlock.Type.MANGROVE,
            ResourceLocation.fromNamespaceAndPath("cozyhome", "textures/block/grandfather_clock/mangrove_grandfather_clock.png")
         );
         map.put(
            GrandfatherClockBlock.Type.CHERRY,
            ResourceLocation.fromNamespaceAndPath("cozyhome", "textures/block/grandfather_clock/cherry_grandfather_clock.png")
         );
         map.put(
            GrandfatherClockBlock.Type.BAMBOO,
            ResourceLocation.fromNamespaceAndPath("cozyhome", "textures/block/grandfather_clock/bamboo_grandfather_clock.png")
         );
         map.put(
            GrandfatherClockBlock.Type.CRIMSON,
            ResourceLocation.fromNamespaceAndPath("cozyhome", "textures/block/grandfather_clock/crimson_grandfather_clock.png")
         );
         map.put(
            GrandfatherClockBlock.Type.WARPED,
            ResourceLocation.fromNamespaceAndPath("cozyhome", "textures/block/grandfather_clock/warped_grandfather_clock.png")
         );
         map.put(
            GrandfatherClockBlock.Type.QUARTZ,
            ResourceLocation.fromNamespaceAndPath("cozyhome", "textures/block/grandfather_clock/quartz_grandfather_clock.png")
         );
         map.put(
            GrandfatherClockBlock.Type.PRINCESS,
            ResourceLocation.fromNamespaceAndPath("cozyhome", "textures/block/grandfather_clock/princess_grandfather_clock.png")
         );
         map.put(
            GrandfatherClockBlock.Type.IRON, ResourceLocation.fromNamespaceAndPath("cozyhome", "textures/block/grandfather_clock/iron_grandfather_clock.png")
         );
         map.put(
            GrandfatherClockBlock.Type.GLASS, ResourceLocation.fromNamespaceAndPath("cozyhome", "textures/block/grandfather_clock/glass_grandfather_clock.png")
         );
         map.put(
            GrandfatherClockBlock.Type.UNDEAD,
            ResourceLocation.fromNamespaceAndPath("cozyhome", "textures/block/grandfather_clock/undead_grandfather_clock.png")
         );
         map.put(
            GrandfatherClockBlock.Type.OMINOUS,
            ResourceLocation.fromNamespaceAndPath("cozyhome", "textures/block/grandfather_clock/ominous_grandfather_clock_inactive.png")
         );
      }
   );

   public int getViewDistance() {
      return 64;
   }

   public GrandfatherClockBlockEntityRenderer(Context ctx) {
      this.grandfatherClock = new GrandfatherClockModel(ctx.bakeLayer(ModEntityModelLayers.GRANDFATHER_CLOCK));
      this.quartzDial = new QuartzGrandfatherClockDialModel(ctx.bakeLayer(ModEntityModelLayers.QUARTZ_GRANDFATHER_CLOCK_DIAL));
   }

   public void render(GrandfatherClockBlockEntity entity, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int light, int overlay) {
      BlockState blockState = entity.getBlockState();
      if (blockState.getValue(ModProperties.TRIPLE_TALL_BLOCK) == TripleTallBlock.TOP) {
         matrices.pushPose();
         matrices.translate(0.5, -0.5, 0.5);
         matrices.mulPose(Axis.XP.rotationDegrees(180.0F));
         GrandfatherClockBlock.GrandfatherClockType clockType = ((GrandfatherClockBlock)blockState.getBlock()).getGrandfatherClockType();
         float renderRotation = clockType == GrandfatherClockBlock.Type.QUARTZ
            ? RotationSegment.convertToDegrees((Integer)blockState.getValue(BlockStateProperties.ROTATION_16))
            : ModProperties.setSeatRotationFromRotation(blockState);
         matrices.mulPose(Axis.YP.rotationDegrees(renderRotation));
         float hourAngle = lerpAngleDegrees(tickDelta, entity.lastHourHandAngle, entity.currentHourHandAngle);
         float minuteAngle = lerpAngleDegrees(tickDelta, entity.lastMinuteHandAngle, entity.currentMinuteHandAngle);
         float pendulumAngle = Mth.lerp(tickDelta, entity.lastPendulumAngle, entity.currentPendulumAngle);
         this.grandfatherClock
            .setAngles(hourAngle * (float) (Math.PI / 180.0), minuteAngle * (float) (Math.PI / 180.0), pendulumAngle * (float) (Math.PI / 180.0));
         VertexConsumer clockVertices = vertexConsumers.getBuffer(getGrandfatherClockRenderLayer(clockType, blockState));
         if (clockType == GrandfatherClockBlock.Type.QUARTZ) {
            matrices.translate(0.0, -0.1875, -0.078125);
            VertexConsumer dialVertices = vertexConsumers.getBuffer(RenderType.entityCutoutNoCullZOffset(QUARTZ_DIAL_TEXTURE));
            this.quartzDial.renderToBuffer(matrices, dialVertices, light, overlay);
            this.grandfatherClock.renderHands(matrices, clockVertices, light, overlay);
         } else {
            this.grandfatherClock.renderToBuffer(matrices, clockVertices, light, overlay);
         }

         matrices.popPose();
      }
   }

   private static float lerpAngleDegrees(float tickDelta, float start, float end) {
      return start + tickDelta * Mth.wrapDegrees(end - start);
   }

   public static RenderType getGrandfatherClockRenderLayer(GrandfatherClockBlock.GrandfatherClockType type, BlockState blockState) {
      ResourceLocation identifier;
      if (type == GrandfatherClockBlock.Type.OMINOUS) {
         identifier = blockState.getValue(BlockStateProperties.TRIGGERED)
            ? ResourceLocation.fromNamespaceAndPath("cozyhome", "textures/block/grandfather_clock/ominous_grandfather_clock_active.png")
            : ResourceLocation.fromNamespaceAndPath("cozyhome", "textures/block/grandfather_clock/ominous_grandfather_clock_inactive.png");
      } else {
         identifier = TEXTURES.get(type);
      }

      return RenderType.entityCutoutNoCullZOffset(identifier);
   }
}

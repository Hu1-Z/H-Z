package com.cookiecraftmods.mdm.client.clock;

import com.cookiecraftmods.mdm.block.HorizontalFurnitureBlock;
import com.cookiecraftmods.mdm.block.WoodenWallClockBlock;
import com.cookiecraftmods.mdm.block.entity.WallClockBlockEntity;
import com.cookiecraftmods.mdm.placement.PrecisePlacement;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;

public final class WallClockRenderer implements BlockEntityRenderer<WallClockBlockEntity> {
   private final ClockHandMesh[] hands = ClockPlatform.loadHands();

   public WallClockRenderer(Context context) {
   }

   public void render(WallClockBlockEntity clock, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
      if (clock.getLevel() != null) {
         boolean wooden = clock.getBlockState().getBlock() instanceof WoodenWallClockBlock;
         long time = ClockPlatform.time(clock);
         pose.pushPose();
         Vec3 placementOffset = PrecisePlacement.offset(clock.getLevel(), clock.getBlockPos());
         pose.translate(placementOffset.x, placementOffset.y, placementOffset.z);
         pose.translate(0.5, 0.5, 0.5);
         pose.mulPose(Axis.YP.rotationDegrees(-((Direction)clock.getBlockState().getValue(HorizontalFurnitureBlock.FACING)).toYRot() + 180.0F));
         pose.translate(-0.5, -0.5, -0.5);

         for (int i = 0; i < 2; i++) {
            ClockHandMesh hand = this.hands[(wooden ? 2 : 0) + i];
            pose.pushPose();
            pose.translate(0.5, 0.5, hand.pivotZ() - i * 0.001);
            pose.mulPose(Axis.ZP.rotationDegrees(hand.uprightRotation() + (i == 0 ? ClockTime.hourAngle(time) : ClockTime.minuteAngle(time))));
            ClockPlatform.draw(hand, pose.last(), buffers.getBuffer(ClockPlatform.layer(wooden)), light);
            pose.popPose();
         }

         pose.popPose();
      }
   }
}

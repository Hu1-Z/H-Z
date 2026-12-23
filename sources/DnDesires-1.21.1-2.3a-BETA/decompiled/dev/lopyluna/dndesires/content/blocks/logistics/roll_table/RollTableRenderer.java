package dev.lopyluna.dndesires.content.blocks.logistics.roll_table;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.AllTags.AllItemTags;
import com.simibubi.create.content.kinetics.belt.BeltHelper;
import com.simibubi.create.content.kinetics.belt.transport.TransportedItemStack;
import com.simibubi.create.foundation.blockEntity.renderer.SmartBlockEntityRenderer;
import dev.engine_room.flywheel.lib.transform.PoseTransformStack;
import dev.engine_room.flywheel.lib.transform.TransformStack;
import java.util.Random;
import net.createmod.catnip.math.VecHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public class RollTableRenderer extends SmartBlockEntityRenderer<RollTableBE> {
   public RollTableRenderer(Context context) {
      super(context);
   }

   protected void renderSafe(RollTableBE be, float partialTicks, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
      super.renderSafe(be, partialTicks, ms, buffer, light, overlay);
      this.renderItem(be, partialTicks, ms, buffer, light, overlay);
   }

   protected void renderItem(RollTableBE be, float partialTicks, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
      TransportedItemStack transported = be.heldItem;
      if (transported != null) {
         PoseTransformStack msr = TransformStack.of(ms);
         Vec3 itemPosition = VecHelper.getCenterOf(be.getBlockPos());
         Direction insertedFrom = transported.insertedFrom;
         if (insertedFrom.getAxis().isHorizontal()) {
            ms.pushPose();
            ms.translate(0.5F, 0.9375F, 0.5F);
            msr.nudge(0);
            float offset = Mth.lerp(partialTicks, transported.prevBeltPosition, transported.beltPosition);
            float sideOffset = Mth.lerp(partialTicks, transported.prevSideOffset, transported.sideOffset);
            Vec3 offsetVec = Vec3.atLowerCornerOf(insertedFrom.getOpposite().getNormal()).scale(0.5F - offset);
            ms.translate(offsetVec.x, offsetVec.y, offsetVec.z);
            boolean alongX = insertedFrom.getClockWise().getAxis() == Axis.X;
            if (!alongX) {
               sideOffset *= -1.0F;
            }

            ms.translate(alongX ? sideOffset : 0.0F, 0.0F, alongX ? 0.0F : sideOffset);
            ItemStack itemStack = transported.stack;
            Random r = new Random(0L);
            ItemRenderer itemRenderer = Minecraft.getInstance().getItemRenderer();
            int count = Mth.log2(itemStack.getCount()) / 2;
            boolean renderUpright = BeltHelper.isItemUpright(itemStack);
            BakedModel bakedModel = itemRenderer.getModel(itemStack, null, null, 0);
            boolean blockItem = bakedModel.isGui3d();
            if (renderUpright) {
               ms.translate(0.0, 0.09375, 0.0);
            }

            boolean packages = itemStack.is(AllItemTags.PACKAGES.tag);
            if (packages) {
               ms.translate(0.0F, 0.125F, 0.0F);
               ms.scale(4.0F, 4.0F, 4.0F);
            }

            int positive = insertedFrom.getAxisDirection().getStep();
            float verticalAngle = positive * offset * 360.0F;
            if (insertedFrom.getAxis() != Axis.X) {
               msr.rotateXDegrees(verticalAngle);
            }

            if (insertedFrom.getAxis() != Axis.Z) {
               msr.rotateZDegrees(-verticalAngle);
            }

            if (renderUpright) {
               Entity renderViewEntity = Minecraft.getInstance().cameraEntity;
               if (renderViewEntity != null) {
                  Vec3 positionVec = renderViewEntity.position();
                  Vec3 vectorForOffset = itemPosition.add(offsetVec);
                  Vec3 diff = vectorForOffset.subtract(positionVec);
                  if (insertedFrom.getAxis() != Axis.X) {
                     diff = VecHelper.rotate(diff, verticalAngle, Axis.X);
                  }

                  if (insertedFrom.getAxis() != Axis.Z) {
                     diff = VecHelper.rotate(diff, -verticalAngle, Axis.Z);
                  }

                  float yRot = (float)Mth.atan2(diff.z, -diff.x);
                  ms.mulPose(com.mojang.math.Axis.YP.rotation((float)(yRot - (Math.PI / 2))));
               }

               ms.translate(0.0F, 0.0F, -0.0625F);
            }

            for (int i = 0; i <= count; i++) {
               ms.pushPose();
               if (blockItem) {
                  ms.translate(r.nextFloat() * 0.0625F * i, 0.0F, r.nextFloat() * 0.0625F * i);
               }

               ms.scale(0.5F, 0.5F, 0.5F);
               if (!blockItem && !renderUpright) {
                  msr.rotateXDegrees(90.0F);
               }

               if (packages) {
                  ms.translate(0.0F, 0.125F, 0.0F);
               }

               itemRenderer.render(itemStack, ItemDisplayContext.FIXED, false, ms, buffer, light, overlay, bakedModel);
               ms.popPose();
               if (!renderUpright) {
                  if (!blockItem) {
                     msr.rotateYDegrees(10.0F);
                  }

                  ms.translate(0.0, blockItem ? 0.015625 : 0.0625, 0.0);
               } else {
                  ms.translate(0.0F, 0.0F, -0.0625F);
               }
            }

            ms.popPose();
         }
      }
   }
}

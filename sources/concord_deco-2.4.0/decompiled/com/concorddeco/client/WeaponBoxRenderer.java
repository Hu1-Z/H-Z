package com.concorddeco.client;

import com.concorddeco.block.DecoStructureBlock;
import com.concorddeco.block.WeaponBoxBlock;
import com.concorddeco.block.entity.AnimatedBlockEntity;
import com.concorddeco.block.entity.WeaponBoxBlockEntity;
import com.concorddeco.compat.GunMods;
import com.concorddeco.init.DecoBlock;
import com.concorddeco.shape.DecoShape;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class WeaponBoxRenderer implements BlockEntityRenderer<AnimatedBlockEntity> {
   private static final float FLAT_SCALE = 1.2F;
   private static final float BLOCK_SCALE = 0.3F;
   private static final double GUN_LENGTH = 1.375;
   private static final double GUN_HEIGHT = 0.3875;
   private static final double GUN_FLOOR = 2.3;
   private static final float TACZ_SCALE = 0.3F;
   private static final double TACZ_MIDDLE = 5.5;
   private static final double FLOOR = 2.0;
   private final AnimatedBlockRenderer box;

   public AABB getRenderBoundingBox(AnimatedBlockEntity entity) {
      return entity.renderBounds();
   }

   public WeaponBoxRenderer(DecoBlock definition) {
      this.box = new AnimatedBlockRenderer(definition);
   }

   public void render(AnimatedBlockEntity animatable, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
      this.box.render(animatable, partialTick, pose, buffers, light, overlay);
      if (animatable instanceof WeaponBoxBlockEntity box && !box.isEmpty()) {
         Direction facing = box.getBlockState().hasProperty(DecoStructureBlock.FACING)
            ? (Direction)box.getBlockState().getValue(DecoStructureBlock.FACING)
            : Direction.NORTH;
         Vec3 along = DecoShape.point(1.0, 0.0, 0.0, facing).subtract(DecoShape.point(0.0, 0.0, 0.0, facing));
         float yaw = (float)Math.atan2(-along.z, along.x);
         ItemRenderer items = Minecraft.getInstance().getItemRenderer();

         for (int slot = 0; slot < 3; slot++) {
            ItemStack stack = box.item(slot);
            if (!stack.isEmpty()) {
               if (GunMods.isGun(stack)) {
                  renderGun(items, box, stack, facing, yaw, slot, pose, buffers, light);
               } else {
                  BakedModel model = items.getModel(stack, box.getLevel(), null, slot);
                  boolean flat = !model.isGui3d();
                  Vec3 at = flat ? WeaponBoxBlock.slotCentre(BlockPos.ZERO, facing, slot) : DecoShape.point(16.0, 4.4F, WeaponBoxBlock.SLOT_Z[slot], facing);
                  pose.pushPose();
                  pose.translate(at.x, at.y, at.z);
                  pose.mulPose(Axis.YP.rotation(yaw));
                  if (flat) {
                     pose.mulPose(Axis.XP.rotationDegrees(-90.0F));
                     pose.mulPose(Axis.ZP.rotationDegrees(-45.0F));
                     pose.scale(1.2F, 1.2F, 1.2F);
                  } else {
                     pose.scale(0.3F, 0.3F, 0.3F);
                  }

                  items.render(stack, ItemDisplayContext.NONE, false, pose, buffers, light, OverlayTexture.NO_OVERLAY, model);
                  pose.popPose();
               }
            }
         }
      }
   }

   private static void renderGun(
      ItemRenderer items,
      WeaponBoxBlockEntity box,
      ItemStack stack,
      Direction facing,
      float yaw,
      int slot,
      PoseStack pose,
      MultiBufferSource buffers,
      int light
   ) {
      int seed = (int)box.getBlockPos().asLong() + slot;
      float height = GunPose.height(stack, 1.375, 0.3875);
      pose.pushPose();
      if (height >= 0.0F) {
         Vec3 at = DecoShape.point(16.0, 2.3, WeaponBoxBlock.SLOT_Z[slot], facing).add(0.0, height / 2.0, 0.0);
         pose.translate(at.x, at.y, at.z);
         pose.mulPose(Axis.YP.rotation(yaw));
         GunPose.render(stack, 1.375, 0.3875, pose, buffers, light, seed);
      } else if (GunMods.isTaczGun(stack)) {
         Vec3 at = DecoShape.point(16.0, 5.5, WeaponBoxBlock.SLOT_Z[slot], facing);
         pose.translate(at.x, at.y, at.z);
         pose.mulPose(Axis.YP.rotation(yaw));
         pose.scale(0.3F, 0.3F, 0.3F);
         items.renderStatic(stack, ItemDisplayContext.FIXED, light, OverlayTexture.NO_OVERLAY, pose, buffers, box.getLevel(), seed);
      }

      pose.popPose();
   }

   public boolean shouldRenderOffScreen(AnimatedBlockEntity animatable) {
      return this.box.shouldRenderOffScreen(animatable);
   }

   public int getViewDistance() {
      return this.box.getViewDistance();
   }
}

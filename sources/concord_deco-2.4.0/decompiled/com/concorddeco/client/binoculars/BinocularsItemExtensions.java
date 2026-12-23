package com.concorddeco.client.binoculars;

import com.concorddeco.item.BinocularsItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel.ArmPose;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class BinocularsItemExtensions implements IClientItemExtensions {
   public static final BinocularsItemExtensions INSTANCE = new BinocularsItemExtensions();
   private static final Matrix4f AT_THE_EYES = new Matrix4f().translation(0.0F, 0.35F, -0.3F);

   private BinocularsItemExtensions() {
   }

   public ArmPose getArmPose(LivingEntity entity, InteractionHand hand, ItemStack stack) {
      return BinocularsItem.isLookingThrough(entity) && entity.getUsedItemHand() == hand ? ArmPose.SPYGLASS : null;
   }

   public boolean applyForgeHandTransform(
      PoseStack poseStack, LocalPlayer player, HumanoidArm arm, ItemStack itemInHand, float partialTick, float equipProcess, float swingProcess
   ) {
      boolean usingThis = BinocularsItem.isLookingThrough(player) && player.getUseItem() == itemInHand;
      float lift = BinocularsClient.lift(partialTick);
      if (!usingThis && lift <= 0.0F) {
         return false;
      }

      boolean right = arm == HumanoidArm.RIGHT;
      float side = right ? 1.0F : -1.0F;
      Vector3f from = new Vector3f(side * 0.56F, -0.52F + equipProcess * -0.6F, -0.72F);
      BakedModel model = Minecraft.getInstance().getItemRenderer().getItemModelShaper().getItemModel(itemInHand);
      PoseStack display = new PoseStack();
      model.applyTransform(right ? ItemDisplayContext.FIRST_PERSON_RIGHT_HAND : ItemDisplayContext.FIRST_PERSON_LEFT_HAND, display, !right);
      Matrix4f to = new Matrix4f(AT_THE_EYES).mul(display.last().pose().invert(new Matrix4f()));
      Vector3f toTranslation = to.getTranslation(new Vector3f());
      Quaternionf toRotation = to.getNormalizedRotation(new Quaternionf());
      float toScale = to.getScale(new Vector3f()).x();
      float t = lift * lift * (3.0F - 2.0F * lift);
      float arc = Mth.sin(t * (float) Math.PI);
      poseStack.translate(
         Mth.lerp(t, from.x(), toTranslation.x()),
         Mth.lerp(t, from.y(), toTranslation.y()) + arc * 0.06F,
         Mth.lerp(t, from.z(), toTranslation.z()) + arc * 0.04F
      );
      poseStack.mulPose(new Quaternionf().slerp(toRotation, t));
      poseStack.mulPose(Axis.XP.rotationDegrees(arc * 8.0F));
      float scale = Mth.lerp(t, 1.0F, toScale);
      poseStack.scale(scale, scale, scale);
      return true;
   }
}

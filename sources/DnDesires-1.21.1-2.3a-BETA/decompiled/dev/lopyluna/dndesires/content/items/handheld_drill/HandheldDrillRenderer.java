package dev.lopyluna.dndesires.content.items.handheld_drill;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.foundation.item.render.CustomRenderedItemModel;
import com.simibubi.create.foundation.item.render.CustomRenderedItemModelRenderer;
import com.simibubi.create.foundation.item.render.PartialItemModelRenderer;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.lopyluna.dndesires.DnDesires;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.animation.LerpedFloat;
import net.createmod.catnip.animation.LerpedFloat.Chaser;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class HandheldDrillRenderer extends CustomRenderedItemModelRenderer {
   protected static final PartialModel COG = PartialModel.of(DnDesires.loc("item/handheld_drill/cog"));
   protected static final PartialModel DRILL = PartialModel.of(DnDesires.loc("item/handheld_drill/drill"));
   LerpedFloat lerpSwing = LerpedFloat.linear();

   protected void render(
      ItemStack stack,
      CustomRenderedItemModel model,
      PartialItemModelRenderer renderer,
      ItemDisplayContext transformType,
      PoseStack ms,
      MultiBufferSource buffer,
      int light,
      int overlay
   ) {
      renderer.render(model.getOriginalModel(), light);
      float angle = 0.5F;
      Minecraft mc = Minecraft.getInstance();
      if (mc.player instanceof LocalPlayer player) {
         ItemStack hand = player.getMainHandItem();
         boolean inMainHand = ItemStack.isSameItemSameComponents(hand, stack) && stack.equals(hand) && stack.hashCode() == hand.hashCode();
         boolean held = mc.options.keyAttack.isDown() || mc.options.keyAttack.consumeClick();
         boolean playerHeldKey = player.getPersistentData().getBoolean("HandheldSawKey");
         if (inMainHand) {
            angle += held ? 2.5F : 0.5F;
         }

         if (playerHeldKey) {
            angle *= 2.0F;
         }

         this.lerpSwing.chase((this.lerpSwing.getValue() + angle) % 36000.0F, 0.03125, Chaser.EXP);
         this.lerpSwing.tickChaser();
         angle = this.lerpSwing.getValue(AnimationTickHolder.getPartialTicks()) % 360.0F;
         angle *= -2.0F;
      }

      ms.pushPose();
      ms.mulPose(Axis.ZP.rotationDegrees(angle));
      renderer.render(COG.get(), light);
      ms.popPose();
      ms.pushPose();
      ms.mulPose(Axis.ZP.rotationDegrees(-angle));
      renderer.render(DRILL.get(), light);
      ms.popPose();
   }
}

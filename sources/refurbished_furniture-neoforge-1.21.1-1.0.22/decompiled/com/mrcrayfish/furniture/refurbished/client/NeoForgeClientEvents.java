package com.mrcrayfish.furniture.refurbished.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mrcrayfish.furniture.refurbished.core.ModItems;
import com.mrcrayfish.furniture.refurbished.platform.ClientServices;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.InputEvent.InteractionKeyMappingTriggered;
import net.neoforged.neoforge.client.event.RenderHighlightEvent.Block;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage;

@EventBusSubscriber(modid = "refurbished_furniture", value = Dist.CLIENT)
public class NeoForgeClientEvents {
   @SubscribeEvent
   private static void onKeyTriggered(InteractionKeyMappingTriggered event) {
      Minecraft mc = Minecraft.getInstance();
      if (event.getKeyMapping() == mc.options.keyAttack
         && mc.player != null
         && mc.level != null
         && mc.player.getMainHandItem().is((Item)ModItems.WRENCH.get())
         && LinkHandler.get().onWrenchLeftClick(mc.level)) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   private static void onRenderLevelStage(RenderLevelStageEvent event) {
      if (event.getStage() == Stage.AFTER_BLOCK_ENTITIES) {
         Minecraft mc = Minecraft.getInstance();
         if (mc.player != null && mc.level != null) {
            PoseStack stack = event.getPoseStack();
            stack.pushPose();
            Vec3 view = event.getCamera().getPosition();
            stack.translate(-view.x(), -view.y(), -view.z());
            float deltaTick = event.getPartialTick().getGameTimeDeltaPartialTick(true);
            LinkHandler.get().render(mc.player, stack, mc.renderBuffers().bufferSource(), deltaTick);
            ToolAnimationRenderer.get().render(mc.level, stack, mc.renderBuffers().bufferSource(), deltaTick);
            DeferredElectricRenderer.get().draw(stack);
            stack.popPose();
            mc.renderBuffers().bufferSource().endBatch(ClientServices.PLATFORM.getTelevisionScreenRenderType(CustomSheets.TV_CHANNELS_SHEET));
         }
      }
   }

   @SubscribeEvent
   private static void onDrawHighlight(Block event) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.player != null) {
         ItemStack stack = mc.player.getItemInHand(InteractionHand.MAIN_HAND);
         if (stack.is((Item)ModItems.WRENCH.get())) {
            event.setCanceled(true);
         }
      }
   }
}

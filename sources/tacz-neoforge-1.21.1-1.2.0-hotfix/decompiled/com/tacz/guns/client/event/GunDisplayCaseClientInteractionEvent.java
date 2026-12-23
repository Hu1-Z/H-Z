package com.tacz.guns.client.event;

import com.tacz.guns.api.item.IGun;
import com.tacz.guns.block.GunDisplayCaseBlock;
import com.tacz.guns.client.gui.overlay.DisplayCaseLockHintOverlay;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.InputEvent.Key;
import net.neoforged.neoforge.client.event.InputEvent.MouseButton.Post;

@EventBusSubscriber(Dist.CLIENT)
public class GunDisplayCaseClientInteractionEvent {
   @SubscribeEvent
   public static void onUseKey(Key event) {
      Minecraft minecraft = Minecraft.getInstance();
      LocalPlayer player = minecraft.player;
      if (player != null && !player.isSpectator() && event.getAction() == 1 && minecraft.options.keyUse.matches(event.getKey(), event.getScanCode())) {
         if (player.getMainHandItem().isEmpty() && !player.isShiftKeyDown()) {
            showHintForTarget(minecraft, false);
         }
      }
   }

   @SubscribeEvent
   public static void onUseMouse(Post event) {
      Minecraft minecraft = Minecraft.getInstance();
      LocalPlayer player = minecraft.player;
      if (player != null && !player.isSpectator() && event.getAction() == 1 && minecraft.options.keyUse.matchesMouse(event.getButton())) {
         if (player.getMainHandItem().isEmpty() && !player.isShiftKeyDown()) {
            showHintForTarget(minecraft, false);
         }
      }
   }

   public static void showHintForTarget(Minecraft minecraft, boolean lockedOnly) {
      if (minecraft.hitResult instanceof BlockHitResult hit && hit.getType() == Type.BLOCK && minecraft.level != null) {
         BlockState state = minecraft.level.getBlockState(hit.getBlockPos());
         if (state.getBlock() instanceof GunDisplayCaseBlock) {
            boolean locked = (Boolean)state.getValue(GunDisplayCaseBlock.LOCKED);
            if (!lockedOnly || locked) {
               DisplayCaseLockHintOverlay.show(createHint(locked, minecraft));
            }
         }
      }
   }

   private static Component createHint(boolean locked, Minecraft minecraft) {
      String shiftKey = minecraft.options.keyShift.getTranslatedKeyMessage().getString();
      String useKey = minecraft.options.keyUse.getTranslatedKeyMessage().getString();
      String chord = shiftKey + " + " + useKey;
      return Component.translatable(locked ? "gui.tacz.display_case.locked_hint" : "gui.tacz.display_case.unlocked_hint", new Object[]{chord});
   }

   public static boolean holdingGun(LocalPlayer player) {
      return player.getMainHandItem().getItem() instanceof IGun;
   }
}

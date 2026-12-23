package com.atsuishio.superbwarfare.client.model.item;

import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.item.gun.special.RepairToolItem;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.animation.AnimationState;

public class RepairToolItemModel extends CustomGunModel<RepairToolItem> {
   public void setCustomAnimations(RepairToolItem animatable, long instanceId, AnimationState<RepairToolItem> animationState) {
      Player player = Minecraft.getInstance().player;
      if (player != null) {
         ItemStack stack = player.getMainHandItem();
         if (!this.shouldCancelRender(stack, animationState)) {
            ClientEventHandler.gunRootMove(this.getAnimationProcessor(), 3.0F, 0.0F, 0.0F, false);
         }
      }
   }
}

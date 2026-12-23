package com.raiiiden.packengine.event;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public record CommandEvent(String command, int permission) implements UseAction {
   @Override
   public void execute(Player user, LivingEntity target, ItemStack stack) {
      if (target.getServer() != null) {
         target.getServer()
            .getCommands()
            .performPrefixedCommand(target.createCommandSourceStack().withSuppressedOutput().withPermission(this.permission), this.command);
      }
   }
}

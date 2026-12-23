package top.cnpcplus.interact;

import bin.cnpcplus.config.CnpcPlusConfig;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import noppes.npcs.CustomItems;
import noppes.npcs.entity.EntityNPCInterface;
import top.cnpcplus.config.ServerConfigAccess;

public final class InteractPriority {
   private InteractPriority() {
   }

   public static boolean itemWins(Player player, Entity target, InteractionHand hand) {
      if (player == null || hand == null || !(target instanceof EntityNPCInterface)) {
         return false;
      } else if (ServerConfigAccess.bool(CnpcPlusConfig.INTERACT_ITEM_PRIORITY, true) && !player.isShiftKeyDown()) {
         ItemStack stack = player.getItemInHand(hand);
         return !stack.isEmpty() && !isCnpcTool(stack) ? stack.getUseAnimation() != UseAnim.NONE : false;
      } else {
         return false;
      }
   }

   private static boolean isCnpcTool(ItemStack stack) {
      Item item = stack.getItem();
      return item == CustomItems.wand
         || item == CustomItems.cloner
         || item == CustomItems.mount
         || item == CustomItems.scripter
         || item == CustomItems.moving
         || item == CustomItems.soulstoneEmpty
         || item == CustomItems.nbt_book;
   }
}

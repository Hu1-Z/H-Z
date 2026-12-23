package dev.rilith.swinginglanterns.client.render;

import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;

public final class LanternHitEnchantments {
   private LanternHitEnchantments() {
   }

   public static int knockbackLevel(Player player) {
      if (player == null) {
         return 0;
      }

      ItemStack stack = player.getMainHandItem();
      if (stack != null && !stack.isEmpty()) {
         ItemEnchantments enchantments = stack.getEnchantments();
         if (enchantments != null && !enchantments.isEmpty()) {
            for (Entry<Holder<Enchantment>> entry : enchantments.entrySet()) {
               if (((Holder)entry.getKey()).is(Enchantments.KNOCKBACK)) {
                  return entry.getIntValue();
               }
            }

            return 0;
         } else {
            return 0;
         }
      } else {
         return 0;
      }
   }
}

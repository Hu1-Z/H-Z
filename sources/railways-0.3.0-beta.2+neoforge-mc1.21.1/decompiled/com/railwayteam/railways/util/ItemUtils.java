package com.railwayteam.railways.util;

import com.railwayteam.railways.util.neoforge.ItemUtilsImpl;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Contract;

public class ItemUtils {
   @Contract
   public static boolean blocksEndermanView(ItemStack stack, Player wearer, EnderMan enderman) {
      return ItemUtilsImpl.blocksEndermanView(stack, wearer, enderman);
   }

   public static void copyStackData(ItemStack source, ItemStack target) {
      target.applyComponents(source.getComponentsPatch());
   }

   public static InteractionHand oppositeHand(InteractionHand hand) {
      return hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
   }

   public static boolean isUnbreakable(ItemStack stack) {
      return stack.has(DataComponents.UNBREAKABLE);
   }
}

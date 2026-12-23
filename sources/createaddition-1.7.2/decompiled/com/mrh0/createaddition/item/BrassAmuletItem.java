package com.mrh0.createaddition.item;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.Level;

public class BrassAmuletItem extends Item {
   public BrassAmuletItem(Properties props) {
      super(props.stacksTo(1));
   }

   public void inventoryTick(ItemStack stack, Level level, Entity entity, int pSlotId, boolean pIsSelected) {
      if (entity instanceof Player player) {
         if (player.getFoodData().getSaturationLevel() > 1.0F) {
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 3, 0, true, true, true));
         }
      }
   }
}

package net.mcreator.createstuffadditions.item;

import java.util.List;
import net.mcreator.createstuffadditions.procedures.CopperMagnetItemInHandTickProcedure;
import net.mcreator.createstuffadditions.procedures.LocalizationHandlerProcedure;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class CopperMagnetItem extends Item {
   public CopperMagnetItem() {
      super(new Properties().stacksTo(1).rarity(Rarity.COMMON));
   }

   public UseAnim getUseAnimation(ItemStack itemstack) {
      return UseAnim.EAT;
   }

   @OnlyIn(Dist.CLIENT)
   public void appendHoverText(ItemStack itemstack, TooltipContext context, List<Component> list, TooltipFlag flag) {
      super.appendHoverText(itemstack, context, list, flag);
      if (Screen.hasShiftDown()) {
         list.add(Component.literal(Component.translatable("item_desc.holdshift").getString().replace("§7", "§f") + ""));
         list.add(Component.literal(" "));
         list.addAll(LocalizationHandlerProcedure.execute(Component.translatable("item_desc.copper_magnet.desc").getString(), 0));
         list.add(Component.literal(" "));
         list.add(Component.literal(Component.translatable("item_desc.used").getString()));
         list.addAll(LocalizationHandlerProcedure.execute(Component.translatable("item_desc.copper_magnet.desc2").getString(), 1));
      } else {
         list.add(Component.literal(Component.translatable("item_desc.holdshift").getString() + ""));
      }
   }

   public void inventoryTick(ItemStack itemstack, Level world, Entity entity, int slot, boolean selected) {
      super.inventoryTick(itemstack, world, entity, slot, selected);
      if (selected) {
         CopperMagnetItemInHandTickProcedure.execute(world, entity);
      }
   }
}

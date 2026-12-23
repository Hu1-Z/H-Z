package net.mcreator.createstuffadditions.item;

import java.util.List;
import net.mcreator.createstuffadditions.network.CreateSaModVariables;
import net.mcreator.createstuffadditions.procedures.LargeFillingTankRightclickedProcedure;
import net.mcreator.createstuffadditions.procedures.LocalizationHandlerProcedure;
import net.mcreator.createstuffadditions.procedures.SmallFillingTankItemInInventoryTickProcedure;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.capabilities.Capabilities.FluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;

public class MediumFillingTankItem extends Item {
   private final int baseCapacity = 16000;

   public MediumFillingTankItem() {
      super(new Properties().stacksTo(1).rarity(Rarity.COMMON));
   }

   public boolean isBarVisible(ItemStack stack) {
      return true;
   }

   @OnlyIn(Dist.CLIENT)
   public int getBarWidth(ItemStack stack) {
      Entity entity = Minecraft.getInstance().player != null ? Minecraft.getInstance().player : null;
      IFluidHandlerItem handler = (IFluidHandlerItem)stack.getCapability(FluidHandler.ITEM);
      if (handler == null) {
         return 0;
      }

      int amount = Math.round(handler.getFluidInTank(0).getAmount() * 0.1F);
      float capacity = 1600.0F;
      if (entity != null) {
         capacity = (float)Math.round(CreateSaModVariables.MapVariables.get(entity.level()).mediumTankCapacity);
      }

      int width = (int)(amount / capacity * 13.0F);
      return Math.min(width, 13);
   }

   public int getBarColor(ItemStack stack) {
      return 8361684;
   }

   @OnlyIn(Dist.CLIENT)
   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> list, TooltipFlag flag) {
      Level world = context.level();
      IFluidHandlerItem handler = (IFluidHandlerItem)stack.getCapability(FluidHandler.ITEM);
      int stored = 0;
      if (handler != null) {
         stored = Math.round(handler.getFluidInTank(0).getAmount() * 0.1F);
      }

      int max = world != null ? (int)Math.round(CreateSaModVariables.MapVariables.get(world).mediumTankCapacity) : this.baseCapacity / 10;
      if (Screen.hasShiftDown()) {
         list.add(Component.translatable("item_desc.holdshift"));
         list.add(Component.literal(Component.translatable("item_desc.water").getString() + " §8" + stored + "/" + max));
         list.add(Component.literal(" "));
         list.addAll(LocalizationHandlerProcedure.execute(Component.translatable("item_desc.filling_tank.desc").getString(), 0));
         list.add(Component.literal(" "));
         list.add(Component.translatable("item_desc.filling_tank.right_click"));
         list.addAll(LocalizationHandlerProcedure.execute(Component.translatable("item_desc.filling_tank.desc2").getString(), 1));
      } else {
         list.add(Component.translatable("item_desc.holdshift"));
         list.add(Component.literal(Component.translatable("item_desc.water").getString() + " §8" + stored + "/" + max));
      }
   }

   public InteractionResultHolder<ItemStack> use(Level world, Player player, InteractionHand hand) {
      InteractionResultHolder<ItemStack> result = super.use(world, player, hand);
      ItemStack stack = (ItemStack)result.getObject();
      LargeFillingTankRightclickedProcedure.execute(world, player.getX(), player.getY(), player.getZ(), player, stack);
      return result;
   }

   public void inventoryTick(ItemStack stack, Level world, Entity entity, int slot, boolean selected) {
      super.inventoryTick(stack, world, entity, slot, selected);
      SmallFillingTankItemInInventoryTickProcedure.execute(world, entity.getX(), entity.getY(), entity.getZ(), entity, stack);
   }
}

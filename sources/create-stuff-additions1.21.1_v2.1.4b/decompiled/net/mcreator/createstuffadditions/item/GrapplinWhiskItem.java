package net.mcreator.createstuffadditions.item;

import com.simibubi.create.foundation.item.CustomArmPoseItem;
import com.simibubi.create.foundation.item.render.SimpleCustomRenderer;
import java.util.List;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.mcreator.createstuffadditions.item.renderer.GrapplinWhiskItemRenderer;
import net.mcreator.createstuffadditions.network.CreateSaModVariables;
import net.mcreator.createstuffadditions.procedures.GrapplinWhiskItemInHandTickProcedure;
import net.mcreator.createstuffadditions.procedures.GrapplinWhiskRightclickedProcedure;
import net.mcreator.createstuffadditions.procedures.LocalizationHandlerProcedure;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.model.HumanoidModel.ArmPose;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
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
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.capabilities.Capabilities.FluidHandler;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;

public class GrapplinWhiskItem extends Item implements CustomArmPoseItem {
   public GrapplinWhiskItem() {
      super(new Properties().stacksTo(1).rarity(Rarity.COMMON));
   }

   public boolean isEnchantable(ItemStack stack) {
      return true;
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
         capacity = (float)Math.round(CreateSaModVariables.MapVariables.get(entity.level()).gadgetCapacity);
      }

      int width = (int)(amount / capacity * 13.0F);
      return Math.min(width, 13);
   }

   public int getBarColor(ItemStack stack) {
      return 16099696;
   }

   @OnlyIn(Dist.CLIENT)
   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> list, TooltipFlag flag) {
      Level world = context.level();
      IFluidHandlerItem handler = (IFluidHandlerItem)stack.getCapability(FluidHandler.ITEM);
      int fuel = 0;
      if (handler != null) {
         fuel = Math.round(handler.getFluidInTank(0).getAmount() * 0.1F);
      }

      int max = world != null ? (int)Math.round(CreateSaModVariables.MapVariables.get(world).gadgetCapacity) : 1600;
      if (Screen.hasShiftDown()) {
         list.add(Component.literal(Component.translatable("item_desc.holdshift").getString().replace("§7", "§f")));
         list.add(Component.literal(Component.translatable("item_desc.fuel").getString() + " §8" + fuel + "/" + max));
         list.add(Component.literal(" "));
         list.addAll(LocalizationHandlerProcedure.execute(Component.translatable("item_desc.grapplin_whisk.desc").getString(), 0));
         list.add(Component.literal(" "));
         list.add(Component.literal(Component.translatable("item_desc.used").getString()));
         list.addAll(LocalizationHandlerProcedure.execute(Component.translatable("item_desc.grapplin_whisk.desc2").getString(), 1));
      } else {
         list.add(Component.translatable("item_desc.holdshift"));
         list.add(Component.literal(Component.translatable("item_desc.fuel").getString() + " §8" + fuel + "/" + max));
      }

      super.appendHoverText(stack, context, list, flag);
   }

   public InteractionResultHolder<ItemStack> use(Level world, Player entity, InteractionHand hand) {
      InteractionResultHolder<ItemStack> ar = super.use(world, entity, hand);
      GrapplinWhiskRightclickedProcedure.execute(world, entity, (ItemStack)ar.getObject());
      return ar;
   }

   protected void playSound(Player player, SoundEvent soundEvent) {
      player.playSound(soundEvent, 0.8F, 0.8F + player.level().getRandom().nextFloat() * 0.1F);
   }

   public void inventoryTick(ItemStack itemstack, Level world, Entity entity, int slot, boolean selected) {
      super.inventoryTick(itemstack, world, entity, slot, selected);
      if (selected) {
         GrapplinWhiskItemInHandTickProcedure.execute(world, entity.getX(), entity.getY(), entity.getZ(), entity, itemstack);
      }
   }

   public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
      return false;
   }

   @Nullable
   public ArmPose getArmPose(ItemStack stack, AbstractClientPlayer player, InteractionHand hand) {
      return player.getUsedItemHand() == hand
            && ((CustomData)stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).copyTag().getBoolean("tagHooked")
         ? ArmPose.BOW_AND_ARROW
         : ArmPose.ITEM;
   }

   @OnlyIn(Dist.CLIENT)
   public void initializeClient(Consumer<IClientItemExtensions> consumer) {
      consumer.accept(SimpleCustomRenderer.create(this, new GrapplinWhiskItemRenderer()));
   }
}

package net.mcreator.createstuffadditions.item;

import com.simibubi.create.foundation.item.render.SimpleCustomRenderer;
import java.util.List;
import java.util.function.Consumer;
import net.mcreator.createstuffadditions.init.CreateSaModItems;
import net.mcreator.createstuffadditions.item.renderer.PortableDrillItemRenderer;
import net.mcreator.createstuffadditions.network.CreateSaModVariables;
import net.mcreator.createstuffadditions.procedures.LocalizationHandlerProcedure;
import net.mcreator.createstuffadditions.procedures.PortableDrillBlockDestroyedWithToolProcedure;
import net.mcreator.createstuffadditions.procedures.PortableDrillToolInHandTickProcedure;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.capabilities.Capabilities.FluidHandler;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.ItemAbility;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;

@EventBusSubscriber(bus = Bus.MOD)
public class PortableDrillItem extends TieredItem {
   private static final Tier TOOL_TIER = new Tier() {
      public int getUses() {
         return 0;
      }

      public float getSpeed() {
         return 20.0F;
      }

      public float getAttackDamageBonus() {
         return 0.0F;
      }

      public TagKey<Block> getIncorrectBlocksForDrops() {
         return BlockTags.INCORRECT_FOR_IRON_TOOL;
      }

      public int getEnchantmentValue() {
         return 0;
      }

      public Ingredient getRepairIngredient() {
         return Ingredient.of(new ItemStack[]{new ItemStack(Blocks.ANDESITE), new ItemStack(Items.IRON_INGOT)});
      }
   };

   public PortableDrillItem() {
      super(
         TOOL_TIER,
         new Properties()
            .attributes(
               ItemAttributeModifiers.builder()
                  .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_ID, 4.0, Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                  .add(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID, -2.8, Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                  .build()
            )
      );
   }

   @SubscribeEvent
   public static void handleToolDamage(ModifyDefaultComponentsEvent event) {
      event.modify((ItemLike)CreateSaModItems.PORTABLE_DRILL.get(), builder -> builder.remove(DataComponents.MAX_DAMAGE));
   }

   public boolean isCorrectToolForDrops(ItemStack itemstack, BlockState blockstate) {
      return !blockstate.is(BlockTags.NEEDS_DIAMOND_TOOL);
   }

   public boolean canPerformAction(ItemStack stack, ItemAbility toolAction) {
      return ItemAbilities.DEFAULT_AXE_ACTIONS.contains(toolAction)
         || ItemAbilities.DEFAULT_HOE_ACTIONS.contains(toolAction)
         || ItemAbilities.DEFAULT_SHOVEL_ACTIONS.contains(toolAction)
         || ItemAbilities.DEFAULT_PICKAXE_ACTIONS.contains(toolAction)
         || ItemAbilities.DEFAULT_SWORD_ACTIONS.contains(toolAction);
   }

   public float getDestroySpeed(ItemStack itemstack, BlockState blockstate) {
      return 20.0F;
   }

   public boolean mineBlock(ItemStack itemstack, Level world, BlockState blockstate, BlockPos pos, LivingEntity entity) {
      itemstack.hurtAndBreak(1, entity, LivingEntity.getSlotForHand(entity.getUsedItemHand()));
      PortableDrillBlockDestroyedWithToolProcedure.execute(world, pos.getX(), pos.getY(), pos.getZ(), blockstate, entity, itemstack);
      return true;
   }

   public boolean hurtEnemy(ItemStack itemstack, LivingEntity entity, LivingEntity sourceentity) {
      itemstack.hurtAndBreak(2, entity, LivingEntity.getSlotForHand(entity.getUsedItemHand()));
      return true;
   }

   public boolean isEnchantable(ItemStack stack) {
      return true;
   }

   public boolean isBarVisible(ItemStack stack) {
      return false;
   }

   public int getBarColor(ItemStack stack) {
      return 16777215;
   }

   @OnlyIn(Dist.CLIENT)
   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> list, TooltipFlag flag) {
      Level world = context.level();
      IFluidHandlerItem handler = (IFluidHandlerItem)stack.getCapability(FluidHandler.ITEM);
      int fuel = 0;
      int water = 0;
      if (handler != null) {
         fuel = Math.round(handler.getFluidInTank(0).getAmount() * 0.1F);
         water = Math.round(handler.getFluidInTank(1).getAmount() * 0.1F);
      }

      int max = world != null ? (int)Math.round(CreateSaModVariables.MapVariables.get(world).gadgetCapacity) : 1600;
      if (Screen.hasShiftDown()) {
         list.add(Component.translatable("item_desc.holdshift"));
         list.add(Component.literal(Component.translatable("item_desc.fuel").getString() + " §8" + fuel + "/" + max));
         list.add(Component.literal(Component.translatable("item_desc.water").getString() + " §8" + water + "/" + max));
         list.add(Component.literal(" "));
         list.addAll(LocalizationHandlerProcedure.execute(Component.translatable("item_desc.portable_drill.desc").getString(), 0));
      } else {
         list.add(Component.translatable("item_desc.holdshift"));
         list.add(Component.literal(Component.translatable("item_desc.fuel").getString() + " §8" + fuel + "/" + max));
         list.add(Component.literal(Component.translatable("item_desc.water").getString() + " §8" + water + "/" + max));
      }

      super.appendHoverText(stack, context, list, flag);
   }

   public boolean onEntitySwing(ItemStack stack, LivingEntity entity) {
      return true;
   }

   @OnlyIn(Dist.CLIENT)
   public void initializeClient(Consumer<IClientItemExtensions> consumer) {
      consumer.accept(SimpleCustomRenderer.create(this, new PortableDrillItemRenderer()));
   }

   public void inventoryTick(ItemStack itemstack, Level world, Entity entity, int slot, boolean selected) {
      super.inventoryTick(itemstack, world, entity, slot, selected);
      if (selected) {
         PortableDrillToolInHandTickProcedure.execute(entity, itemstack);
      }
   }
}

package com.yuushya.item;

import com.yuushya.registries.YuushyaRegistries;
import com.yuushya.registries.YuushyaRegistryData;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.StonecutterMenu;
import net.minecraft.world.inventory.tooltip.BundleTooltip;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

public class TemplateBlockItem extends AbstractYuushyaItem {
   public String templateType;
   private final YuushyaRegistryData.Block block;
   private final List<YuushyaRegistryData.Block> usageList;

   public TemplateBlockItem(Properties properties, Integer tipLines, String templateType) {
      super(properties, tipLines);
      this.templateType = templateType;
      this.block = YuushyaRegistries.BlockTemplate.get(templateType);
      this.usageList = YuushyaRegistries.getTemplateUsageList(this.block);
   }

   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand usedHand) {
      if (level.isClientSide) {
         return InteractionResultHolder.success(player.getItemInHand(usedHand));
      }

      ItemStack itemStack = player.getItemInHand(usedHand).copy();
      if (player.isCreative()) {
         player.setItemInHand(usedHand, ItemStack.EMPTY);
      } else {
         player.getItemInHand(usedHand).setCount(0);
      }

      player.openMenu(this.getMenuProvider(level, player.blockPosition(), itemStack));
      player.awardStat(Stats.INTERACT_WITH_STONECUTTER);
      return InteractionResultHolder.consume(player.getItemInHand(usedHand));
   }

   public InteractionResult useOn(UseOnContext useOnContext) {
      Player player = useOnContext.getPlayer();
      Level level = useOnContext.getLevel();
      InteractionHand hand = useOnContext.getHand();
      BlockPos blockPos = useOnContext.getClickedPos();
      if (hand == InteractionHand.MAIN_HAND) {
         ItemStack itemStackOffHand = player.getItemInHand(InteractionHand.OFF_HAND);
         if (itemStackOffHand.isEmpty()) {
            if (level.isClientSide) {
               return InteractionResult.SUCCESS;
            }

            ItemStack itemStack = player.getItemInHand(hand).copy();
            if (player.isCreative()) {
               player.setItemInHand(hand, ItemStack.EMPTY);
            } else {
               player.getItemInHand(hand).setCount(0);
            }

            player.openMenu(this.getMenuProvider(level, player.blockPosition(), itemStack));
            player.awardStat(Stats.INTERACT_WITH_STONECUTTER);
            return InteractionResult.CONSUME;
         }

         if (itemStackOffHand.getItem() instanceof BlockItem blockItem) {
            ResourceLocation resourceLocation = BuiltInRegistries.BLOCK.getKey(blockItem.getBlock());
            if (resourceLocation.getNamespace().equals("yuushya")) {
               YuushyaRegistryData.Block blockFind = YuushyaRegistries.BlockALL.get(resourceLocation.getPath());
               if (blockFind != null && this.usageList.contains(blockFind)) {
                  BlockItem replaceBlockItem = (BlockItem)YuushyaRegistries.ITEMS.get(this.templateType + "_" + resourceLocation.getPath()).get();
                  return replaceBlockItem.useOn(useOnContext);
               }
            } else {
               YuushyaRegistryData.Block blockFind = YuushyaRegistries.BlockRemain.get(resourceLocation.toString());
               if (blockFind != null && this.usageList.contains(blockFind)) {
                  BlockItem replaceBlockItem = (BlockItem)YuushyaRegistries.ITEMS.get(this.templateType + "_" + resourceLocation.getPath()).get();
                  return replaceBlockItem.useOn(useOnContext);
               }
            }
         }
      }

      return InteractionResult.PASS;
   }

   public static StonecutterMenu getStonecutterMenu(int i, Inventory inventory, Level level, BlockPos pos, ItemStack itemStack) {
      return new StonecutterMenu(i, inventory, ContainerLevelAccess.create(level, pos)) {
         {
            this.getSlot(0).set(itemStack);
         }

         public boolean stillValid(Player _player) {
            return !this.container.getItem(0).isEmpty();
         }
      };
   }

   public MenuProvider getMenuProvider(Level level, BlockPos pos, ItemStack itemStack) {
      return new SimpleMenuProvider((i, inventory, _player) -> getStonecutterMenu(i, inventory, level, pos, itemStack), this.getDescription());
   }

   public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
      NonNullList<ItemStack> nonNullList = NonNullList.create();

      for (YuushyaRegistryData.Block block : this.usageList) {
         ResourceLocation resourceLocation = block.classType.equals("remain")
            ? ResourceLocation.parse(block.name)
            : ResourceLocation.fromNamespaceAndPath("yuushya", block.name);
         nonNullList.add(
            ((Block)BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath("yuushya", this.block.name + "_" + resourceLocation.getPath())))
               .asItem()
               .getDefaultInstance()
         );
      }

      return Optional.of(new BundleTooltip(new BundleContents(nonNullList)));
   }

   @Override
   public void appendHoverText(ItemStack itemStack, TooltipContext context, List<Component> tooltips, TooltipFlag tooltipFlag) {
      super.appendHoverText(itemStack, context, tooltips, tooltipFlag);
   }

   public boolean isFoil(ItemStack stack) {
      return true;
   }
}

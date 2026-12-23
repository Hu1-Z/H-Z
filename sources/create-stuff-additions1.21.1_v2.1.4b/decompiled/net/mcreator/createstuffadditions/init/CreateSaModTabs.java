package net.mcreator.createstuffadditions.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class CreateSaModTabs {
   public static final DeferredRegister<CreativeModeTab> REGISTRY = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, "create_sa");
   public static final DeferredHolder<CreativeModeTab, CreativeModeTab> CREATE_STUFF_ADDITIONS_TAB = REGISTRY.register(
      "create_stuff_additions_tab",
      () -> CreativeModeTab.builder()
         .title(Component.translatable("item_group.create_sa.create_stuff_additions_tab"))
         .icon(() -> new ItemStack((ItemLike)CreateSaModItems.COPPER_MAGNET.get()))
         .displayItems((parameters, tabData) -> {
            tabData.accept((ItemLike)CreateSaModItems.STEAM_ENGINE.get());
            tabData.accept((ItemLike)CreateSaModItems.HEAT_ENGINE.get());
            tabData.accept((ItemLike)CreateSaModItems.HYDRAULIC_ENGINE.get());
            tabData.accept((ItemLike)CreateSaModItems.BRASS_JETPACK_CHESTPLATE.get());
            tabData.accept((ItemLike)CreateSaModItems.ANDESITE_JETPACK_CHESTPLATE.get());
            tabData.accept((ItemLike)CreateSaModItems.COPPER_JETPACK_CHESTPLATE.get());
            tabData.accept((ItemLike)CreateSaModItems.BRASS_EXOSKELETON_CHESTPLATE.get());
            tabData.accept((ItemLike)CreateSaModItems.ANDESITE_EXOSKELETON_CHESTPLATE.get());
            tabData.accept((ItemLike)CreateSaModItems.COPPER_EXOSKELETON_CHESTPLATE.get());
            tabData.accept((ItemLike)CreateSaModItems.SMALL_FILLING_TANK.get());
            tabData.accept((ItemLike)CreateSaModItems.MEDIUM_FILLING_TANK.get());
            tabData.accept((ItemLike)CreateSaModItems.LARGE_FILLING_TANK.get());
            tabData.accept((ItemLike)CreateSaModItems.DRONE_CONTROLLER.get());
            tabData.accept((ItemLike)CreateSaModItems.BLAZING_PICKAXE.get());
            tabData.accept((ItemLike)CreateSaModItems.BLAZING_SHOVEL.get());
            tabData.accept((ItemLike)CreateSaModItems.BLAZING_AXE.get());
            tabData.accept((ItemLike)CreateSaModItems.BLAZING_CLEAVER.get());
            tabData.accept((ItemLike)CreateSaModItems.BRASS_DRONE_ITEM.get());
            tabData.accept((ItemLike)CreateSaModItems.COPPER_MAGNET.get());
            tabData.accept((ItemLike)CreateSaModItems.BRASS_DRILL_HEAD.get());
            tabData.accept((ItemLike)CreateSaModItems.FAN_COMPONENT.get());
            tabData.accept((ItemLike)CreateSaModItems.VAULT_COMPONENT.get());
            tabData.accept((ItemLike)CreateSaModItems.ROSE_QUARTZ_PICKAXE.get());
            tabData.accept((ItemLike)CreateSaModItems.ROSE_QUARTZ_SHOVEL.get());
            tabData.accept((ItemLike)CreateSaModItems.ROSE_QUARTZ_AXE.get());
            tabData.accept((ItemLike)CreateSaModItems.ROSE_QUARTZ_SWORD.get());
            tabData.accept((ItemLike)CreateSaModItems.ZINC_HANDLE.get());
            tabData.accept((ItemLike)CreateSaModItems.BRASS_HELMET.get());
            tabData.accept((ItemLike)CreateSaModItems.BRASS_CHESTPLATE.get());
            tabData.accept((ItemLike)CreateSaModItems.BRASS_LEGGINGS.get());
            tabData.accept((ItemLike)CreateSaModItems.BRASS_BOOTS.get());
            tabData.accept((ItemLike)CreateSaModItems.BRASS_PICKAXE.get());
            tabData.accept((ItemLike)CreateSaModItems.BRASS_AXE.get());
            tabData.accept((ItemLike)CreateSaModItems.BRASS_SWORD.get());
            tabData.accept((ItemLike)CreateSaModItems.BRASS_SHOVEL.get());
            tabData.accept((ItemLike)CreateSaModItems.BRASS_HOE.get());
            tabData.accept((ItemLike)CreateSaModItems.ZINC_HELMET.get());
            tabData.accept((ItemLike)CreateSaModItems.ZINC_CHESTPLATE.get());
            tabData.accept((ItemLike)CreateSaModItems.ZINC_LEGGINGS.get());
            tabData.accept((ItemLike)CreateSaModItems.ZINC_BOOTS.get());
            tabData.accept((ItemLike)CreateSaModItems.ZINC_PICKAXE.get());
            tabData.accept((ItemLike)CreateSaModItems.ZINC_AXE.get());
            tabData.accept((ItemLike)CreateSaModItems.ZINC_SWORD.get());
            tabData.accept((ItemLike)CreateSaModItems.ZINC_SHOVEL.get());
            tabData.accept((ItemLike)CreateSaModItems.ZINC_HOE.get());
            tabData.accept((ItemLike)CreateSaModItems.COPPER_HELMET.get());
            tabData.accept((ItemLike)CreateSaModItems.COPPER_CHESTPLATE.get());
            tabData.accept((ItemLike)CreateSaModItems.COPPER_LEGGINGS.get());
            tabData.accept((ItemLike)CreateSaModItems.COPPER_BOOTS.get());
            tabData.accept((ItemLike)CreateSaModItems.COPPER_PICKAXE.get());
            tabData.accept((ItemLike)CreateSaModItems.COPPER_AXE.get());
            tabData.accept((ItemLike)CreateSaModItems.COPPER_SWORD.get());
            tabData.accept((ItemLike)CreateSaModItems.COPPER_SHOVEL.get());
            tabData.accept((ItemLike)CreateSaModItems.COPPER_HOE.get());
            tabData.accept((ItemLike)CreateSaModItems.SMALL_FUELING_TANK.get());
            tabData.accept((ItemLike)CreateSaModItems.MEDIUM_FUELING_TANK.get());
            tabData.accept((ItemLike)CreateSaModItems.LARGE_FUELING_TANK.get());
            tabData.accept((ItemLike)CreateSaModItems.FLAMETHROWER.get());
            tabData.accept((ItemLike)CreateSaModItems.EXPERIENCE_PICKAXE.get());
            tabData.accept((ItemLike)CreateSaModItems.EXPERIENCE_SHOVEL.get());
            tabData.accept((ItemLike)CreateSaModItems.EXPERIENCE_AXE.get());
            tabData.accept((ItemLike)CreateSaModItems.EXPERIENCE_SWORD.get());
            tabData.accept((ItemLike)CreateSaModItems.HEAP_OF_EXPERIENCE.get());
            tabData.accept((ItemLike)CreateSaModItems.SLIME_HELMET.get());
            tabData.accept((ItemLike)CreateSaModItems.SLIME_BOOTS.get());
            tabData.accept((ItemLike)CreateSaModItems.CREATIVE_FILLING_TANK.get());
            tabData.accept((ItemLike)CreateSaModItems.PORTABLE_DRILL.get());
            tabData.accept((ItemLike)CreateSaModItems.GRAPPLIN_WHISK.get());
            tabData.accept((ItemLike)CreateSaModItems.BLOCK_PICKER.get());
            tabData.accept(((Block)CreateSaModBlocks.BRASS_CUBE.get()).asItem());
            tabData.accept((ItemLike)CreateSaModItems.NETHERITE_JETPACK_CHESTPLATE.get());
            tabData.accept((ItemLike)CreateSaModItems.NETHERITE_EXOSKELETON_CHESTPLATE.get());
         })
         .build()
   );
}

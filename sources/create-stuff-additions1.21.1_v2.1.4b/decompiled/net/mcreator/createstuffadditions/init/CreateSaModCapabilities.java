package net.mcreator.createstuffadditions.init;

import net.mcreator.createstuffadditions.configuration.CreateSaConfigConfiguration;
import net.mcreator.createstuffadditions.item.CustomFluidHandlerItemStack;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.capabilities.Capabilities.FluidHandler;

@EventBusSubscriber(bus = Bus.MOD)
public class CreateSaModCapabilities {
   @SubscribeEvent
   public static void registerCaps(RegisterCapabilitiesEvent event) {
      TagKey<Fluid> waterFluidTag = FluidTags.WATER;
      TagKey<Fluid> fuelFluidTag = FluidTags.LAVA;
      int smallCapacity = (int)Math.round((Double)CreateSaConfigConfiguration.SMALLTANKCAPACITY.get()) * 10;
      int mediumCapacity = (int)Math.round((Double)CreateSaConfigConfiguration.MEDIUMTANKCAPACITY.get()) * 10;
      int largeCapacity = (int)Math.round((Double)CreateSaConfigConfiguration.LARGETANKCAPACITY.get()) * 10;
      int gadgetCapacity = (int)Math.round((Double)CreateSaConfigConfiguration.GADGETCAPACITY.get()) * 10;
      event.registerItem(
         FluidHandler.ITEM,
         (stack, context) -> new CustomFluidHandlerItemStack(stack, smallCapacity, waterFluidTag),
         new ItemLike[]{(ItemLike)CreateSaModItems.SMALL_FILLING_TANK.get()}
      );
      event.registerItem(
         FluidHandler.ITEM,
         (stack, context) -> new CustomFluidHandlerItemStack(stack, mediumCapacity, waterFluidTag),
         new ItemLike[]{(ItemLike)CreateSaModItems.MEDIUM_FILLING_TANK.get()}
      );
      event.registerItem(
         FluidHandler.ITEM,
         (stack, context) -> new CustomFluidHandlerItemStack(stack, largeCapacity, waterFluidTag),
         new ItemLike[]{(ItemLike)CreateSaModItems.LARGE_FILLING_TANK.get()}
      );
      event.registerItem(
         FluidHandler.ITEM,
         (stack, context) -> new CustomFluidHandlerItemStack(stack, smallCapacity, fuelFluidTag),
         new ItemLike[]{(ItemLike)CreateSaModItems.SMALL_FUELING_TANK.get()}
      );
      event.registerItem(
         FluidHandler.ITEM,
         (stack, context) -> new CustomFluidHandlerItemStack(stack, mediumCapacity, fuelFluidTag),
         new ItemLike[]{(ItemLike)CreateSaModItems.MEDIUM_FUELING_TANK.get()}
      );
      event.registerItem(
         FluidHandler.ITEM,
         (stack, context) -> new CustomFluidHandlerItemStack(stack, largeCapacity, fuelFluidTag),
         new ItemLike[]{(ItemLike)CreateSaModItems.LARGE_FUELING_TANK.get()}
      );
      event.registerItem(
         FluidHandler.ITEM,
         (stack, context) -> new CustomFluidHandlerItemStack(stack, gadgetCapacity, waterFluidTag),
         new ItemLike[]{(ItemLike)CreateSaModItems.BLOCK_PICKER.get()}
      );
      event.registerItem(
         FluidHandler.ITEM,
         (stack, context) -> new CustomFluidHandlerItemStack(stack, gadgetCapacity, waterFluidTag),
         new ItemLike[]{(ItemLike)CreateSaModItems.COPPER_JETPACK_CHESTPLATE.get()}
      );
      event.registerItem(
         FluidHandler.ITEM,
         (stack, context) -> new CustomFluidHandlerItemStack(stack, gadgetCapacity, waterFluidTag),
         new ItemLike[]{(ItemLike)CreateSaModItems.COPPER_EXOSKELETON_CHESTPLATE.get()}
      );
      event.registerItem(
         FluidHandler.ITEM,
         (stack, context) -> new CustomFluidHandlerItemStack(stack, gadgetCapacity, fuelFluidTag),
         new ItemLike[]{(ItemLike)CreateSaModItems.GRAPPLIN_WHISK.get()}
      );
      event.registerItem(
         FluidHandler.ITEM,
         (stack, context) -> new CustomFluidHandlerItemStack(stack, gadgetCapacity, fuelFluidTag),
         new ItemLike[]{(ItemLike)CreateSaModItems.FLAMETHROWER.get()}
      );
      event.registerItem(
         FluidHandler.ITEM,
         (stack, context) -> new CustomFluidHandlerItemStack(stack, gadgetCapacity, fuelFluidTag),
         new ItemLike[]{(ItemLike)CreateSaModItems.ANDESITE_JETPACK_CHESTPLATE.get()}
      );
      event.registerItem(
         FluidHandler.ITEM,
         (stack, context) -> new CustomFluidHandlerItemStack(stack, gadgetCapacity, fuelFluidTag),
         new ItemLike[]{(ItemLike)CreateSaModItems.ANDESITE_EXOSKELETON_CHESTPLATE.get()}
      );
      event.registerItem(
         FluidHandler.ITEM,
         (stack, context) -> new CustomFluidHandlerItemStack(stack, new int[]{gadgetCapacity, gadgetCapacity}, new TagKey[]{fuelFluidTag, waterFluidTag}),
         new ItemLike[]{(ItemLike)CreateSaModItems.PORTABLE_DRILL.get()}
      );
      event.registerItem(
         FluidHandler.ITEM,
         (stack, context) -> new CustomFluidHandlerItemStack(stack, new int[]{gadgetCapacity, gadgetCapacity}, new TagKey[]{fuelFluidTag, waterFluidTag}),
         new ItemLike[]{(ItemLike)CreateSaModItems.BRASS_JETPACK_CHESTPLATE.get()}
      );
      event.registerItem(
         FluidHandler.ITEM,
         (stack, context) -> new CustomFluidHandlerItemStack(stack, new int[]{gadgetCapacity, gadgetCapacity}, new TagKey[]{fuelFluidTag, waterFluidTag}),
         new ItemLike[]{(ItemLike)CreateSaModItems.BRASS_EXOSKELETON_CHESTPLATE.get()}
      );
      event.registerItem(
         FluidHandler.ITEM,
         (stack, context) -> new CustomFluidHandlerItemStack(stack, new int[]{gadgetCapacity, gadgetCapacity}, new TagKey[]{fuelFluidTag, waterFluidTag}),
         new ItemLike[]{(ItemLike)CreateSaModItems.NETHERITE_EXOSKELETON_CHESTPLATE.get()}
      );
      event.registerItem(
         FluidHandler.ITEM,
         (stack, context) -> new CustomFluidHandlerItemStack(stack, new int[]{gadgetCapacity, gadgetCapacity}, new TagKey[]{fuelFluidTag, waterFluidTag}),
         new ItemLike[]{(ItemLike)CreateSaModItems.NETHERITE_JETPACK_CHESTPLATE.get()}
      );
   }
}

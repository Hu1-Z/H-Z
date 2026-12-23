package com.tacz.guns.client.init;

import com.tacz.guns.block.entity.GunPegboardBlockEntity;
import com.tacz.guns.init.ModBlocks;
import com.tacz.guns.init.ModItems;
import com.tacz.guns.item.GunPegboardItem;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor.ARGB32;
import net.minecraft.world.level.ItemLike;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent.Block;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent.Item;

@EventBusSubscriber(modid = "tacz", bus = Bus.MOD, value = Dist.CLIENT)
public final class GunPegboardColors {
   @SubscribeEvent
   public static void blockColors(Block event) {
      event.register(
         (state, level, pos, tint) -> level != null
               && pos != null
               && level.getBlockEntity(pos) instanceof GunPegboardBlockEntity pegboard
               && pegboard.getColor() >= 0
            ? pegboard.getColor()
            : -1,
         new net.minecraft.world.level.block.Block[]{
            (net.minecraft.world.level.block.Block)ModBlocks.GUN_PEGBOARD.get(), (net.minecraft.world.level.block.Block)ModBlocks.GLOW_GUN_PEGBOARD.get()
         }
      );
   }

   @SubscribeEvent
   public static void itemColors(Item event) {
      event.register(
         (stack, tint) -> GunPegboardItem.hasCustomColor(stack) ? ARGB32.opaque(GunPegboardItem.getColor(stack)) : -1,
         new ItemLike[]{(ItemLike)ModItems.GUN_PEGBOARD.get(), (ItemLike)ModItems.GLOW_GUN_PEGBOARD.get()}
      );
   }

   @SubscribeEvent
   public static void setup(FMLClientSetupEvent event) {
      event.enqueueWork(
         () -> ItemProperties.register(
            (net.minecraft.world.item.Item)ModItems.GUN_PEGBOARD.get(),
            ResourceLocation.fromNamespaceAndPath("tacz", "dyed"),
            (stack, level, entity, seed) -> GunPegboardItem.hasCustomColor(stack) ? 1.0F : 0.0F
         )
      );
      event.enqueueWork(
         () -> ItemProperties.register(
            (net.minecraft.world.item.Item)ModItems.GLOW_GUN_PEGBOARD.get(),
            ResourceLocation.fromNamespaceAndPath("tacz", "dyed"),
            (stack, level, entity, seed) -> GunPegboardItem.hasCustomColor(stack) ? 1.0F : 0.0F
         )
      );
   }
}

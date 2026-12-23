package com.tacz.guns.client.event;

import com.tacz.guns.api.item.nbt.AmmoItemDataAccessor;
import com.tacz.guns.api.item.nbt.AttachmentItemDataAccessor;
import com.tacz.guns.api.item.nbt.BlockItemDataAccessor;
import com.tacz.guns.api.item.nbt.GunItemDataAccessor;
import com.tacz.guns.config.client.RenderConfig;
import com.tacz.guns.init.ModItems;
import com.tacz.guns.item.GunSmithTableItem;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

@EventBusSubscriber
public class TooltipEvent {
   @SubscribeEvent
   public static void onTooltip(ItemTooltipEvent event) {
      if (event.getFlags().isAdvanced() && (Boolean)RenderConfig.ENABLE_TACZ_ID_IN_TOOLTIP.get()) {
         if (event.getItemStack().getItem() instanceof GunItemDataAccessor item) {
            event.getToolTip().add(formatTooltip("GunId", item.getGunId(event.getItemStack())));
         } else if (event.getItemStack().getItem() instanceof AmmoItemDataAccessor item) {
            event.getToolTip().add(formatTooltip("AmmoId", item.getAmmoId(event.getItemStack())));
         } else if (event.getItemStack().getItem() instanceof AttachmentItemDataAccessor item) {
            event.getToolTip().add(formatTooltip("AttachmentId", item.getAttachmentId(event.getItemStack())));
         } else if (event.getItemStack().getItem() instanceof BlockItemDataAccessor item && !((GunSmithTableItem)ModItems.GUN_SMITH_TABLE.get()).equals(item)) {
            event.getToolTip().add(formatTooltip("BlockId", item.getBlockId(event.getItemStack())));
         }
      }
   }

   public static Component formatTooltip(String key, ResourceLocation value) {
      return Component.literal(String.format("%s: \"%s\"", key, value)).withStyle(ChatFormatting.DARK_GRAY);
   }
}

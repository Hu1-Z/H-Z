package com.raiiiden.fracturepoint.gear;

import com.raiiiden.fracturepoint.item.BatteryItem;
import com.raiiiden.fracturepoint.pack.ArmorDefinition;
import com.raiiiden.fracturepoint.pack.Gear;
import com.raiiiden.fracturepoint.pack.GearSlot;
import com.raiiiden.fracturepoint.plate.PlateCarrier;
import com.raiiiden.fracturepoint.plate.PlateData;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;

public final class GearTooltips {
   private GearTooltips() {
   }

   public static void appendGear(ItemStack stack, List<Component> tooltip) {
      ArmorDefinition armor = Gear.of(stack);
      if (armor != null) {
         ArmorDefinition definition = armor;
         MutableComponent where = Component.translatable(definition.category().translationKey());
         if (definition.curios().isEmpty() && definition.slot() == GearSlot.NONE) {
            where = where.append(Component.literal(" - none"));
         }

         tooltip.add(where.withStyle(ChatFormatting.DARK_GRAY));
         if (definition.storage() != null) {
            GearStorage.of(stack)
               .ifPresent(
                  storage -> tooltip.add(
                     Component.translatable(
                           "tooltip.fracturepoint.storage", new Object[]{storage.unlockedSlots(), GearStorage.tier(stack), storage.spec().maxTier()}
                        )
                        .withStyle(ChatFormatting.GRAY)
                  )
               );
         }

         if (definition.toggle() != null) {
            tooltip.add(
               Component.translatable(Visor.isOpen(stack) ? "tooltip.fracturepoint.visor.open" : "tooltip.fracturepoint.visor.closed")
                  .withStyle(ChatFormatting.DARK_GRAY)
            );
         }

         if (!definition.patchSlots().isEmpty()) {
            tooltip.add(
               Component.translatable("tooltip.fracturepoint.patches", new Object[]{PatchSlots.patches(stack).size(), definition.patchSlots().size()})
                  .withStyle(ChatFormatting.GRAY)
            );
         }
      }

      appendPlates(stack, tooltip);
      appendGoggles(stack, tooltip);
      appendFilter(stack, tooltip);
   }

   public static void appendPlates(ItemStack chest, List<Component> tooltip) {
      if (PlateCarrier.isCarrier(chest)) {
         tooltip.add(Component.translatable("tooltip.fracturepoint.carrier").withStyle(ChatFormatting.BLUE));

         for (PlateCarrier.Side side : PlateCarrier.Side.values()) {
            if (PlateCarrier.hasSide(chest, side)) {
               PlateData plate = PlateCarrier.get(chest, side);
               String key = side == PlateCarrier.Side.FRONT ? "tooltip.fracturepoint.carrier.front" : "tooltip.fracturepoint.carrier.back";
               if (plate != null && plate.tierDefinition() != null && plate.materialDefinition() != null) {
                  tooltip.add(
                     Component.translatable(
                           key,
                           new Object[]{
                              plate.tierDefinition().name(),
                              Component.literal(Math.round(plate.durability()) + "/" + Math.round(plate.maxDurability()))
                                 .withStyle(plate.isBroken() ? ChatFormatting.RED : ChatFormatting.WHITE)
                           }
                        )
                        .withStyle(ChatFormatting.GRAY)
                  );
               } else {
                  tooltip.add(
                     Component.translatable(key, new Object[]{Component.translatable("tooltip.fracturepoint.carrier.empty"), ""})
                        .withStyle(ChatFormatting.GRAY)
                  );
               }
            }
         }

         float weight = 0.0F;
         float speed = 0.0F;

         for (PlateCarrier.Side side : PlateCarrier.Side.values()) {
            PlateData plate = PlateCarrier.get(chest, side);
            if (plate != null && plate.materialDefinition() != null) {
               weight += plate.materialDefinition().weight();
               if (!plate.isBroken()) {
                  speed += plate.materialDefinition().speedModifier();
               }
            }
         }

         if (weight > 0.0F || speed != 0.0F) {
            tooltip.add(
               Component.translatable(
                     "tooltip.fracturepoint.carrier.load", new Object[]{Math.round(weight * 10.0F) / 10.0F, Math.round(speed * 1000.0F) / 10.0F + "%"}
                  )
                  .withStyle(ChatFormatting.DARK_GRAY)
            );
         }
      }
   }

   public static void appendGoggles(ItemStack helmet, List<Component> tooltip) {
      if (GoggleMount.canMount(helmet)) {
         ItemStack goggles = GoggleMount.goggles(helmet);
         tooltip.add(
            Component.translatable(
                  "tooltip.fracturepoint.mount.goggles",
                  new Object[]{goggles.isEmpty() ? Component.translatable("tooltip.fracturepoint.mount.none") : goggles.getHoverName()}
               )
               .withStyle(ChatFormatting.GRAY)
         );
         ItemStack battery = GoggleMount.battery(helmet);
         tooltip.add(
            Component.translatable(
                  "tooltip.fracturepoint.mount.battery",
                  new Object[]{
                     battery.isEmpty()
                        ? Component.translatable("tooltip.fracturepoint.mount.none")
                        : Component.literal(Math.round(100.0F * BatteryItem.energy(battery) / 50000.0F) + "%")
                  }
               )
               .withStyle(ChatFormatting.GRAY)
         );
      }
   }

   public static void appendFilter(ItemStack mask, List<Component> tooltip) {
      if (Respirator.isRespirator(mask)) {
         int left = Respirator.filterLeft(mask);
         tooltip.add(
            Component.translatable(
                  "tooltip.fracturepoint.filter.mask",
                  new Object[]{
                     left < 0
                        ? Component.translatable("tooltip.fracturepoint.mount.none")
                        : Component.literal(Math.round(100.0F * left / Respirator.capacity(mask)) + "%")
                  }
               )
               .withStyle(left <= 0 ? ChatFormatting.RED : ChatFormatting.GRAY)
         );
      }
   }

   public static Optional<TooltipComponent> image(ItemStack stack) {
      List<ItemStack> shown = new ArrayList<>();
      Optional<GearStorage> storage = GearStorage.of(stack);
      int columns;
      if (storage.isPresent()) {
         for (int i = 0; i < storage.get().unlockedSlots(); i++) {
            shown.add(storage.get().getStackInSlot(i));
         }

         columns = Math.min(9, Math.max(1, shown.size()));
      } else {
         if (!GoggleMount.canMount(stack)) {
            return Optional.empty();
         }

         shown.add(GoggleMount.goggles(stack));
         shown.add(GoggleMount.battery(stack));
         columns = 2;
      }

      return Optional.of(new GearTooltips.StoredItemsTooltip(List.copyOf(shown), columns));
   }

   public record StoredItemsTooltip(List<ItemStack> items, int columns) implements TooltipComponent {
   }
}

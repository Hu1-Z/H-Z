package com.raiiiden.fracturepoint.client.gui;

import com.raiiiden.fracturepoint.client.vision.VisionClient;
import com.raiiiden.fracturepoint.gear.GearStorage;
import com.raiiiden.fracturepoint.gear.GoggleMount;
import com.raiiiden.fracturepoint.item.BatteryItem;
import com.raiiiden.fracturepoint.pack.PackContent;
import com.raiiiden.fracturepoint.pack.PlateMaterial;
import com.raiiiden.fracturepoint.plate.PlateActions;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.EquipmentSlot;
import net.neoforged.neoforge.client.IItemDecorator;

public final class GearDecorations {
   public static final IItemDecorator BATTERY = (graphics, font, stack, x, y) -> {
      if (!GoggleMount.hasBattery(stack)) {
         return false;
      }

      int energy = BatteryItem.energy(GoggleMount.battery(stack));
      LocalPlayer player = Minecraft.getInstance().player;
      if (player != null && VisionClient.active() != null && VisionClient.liveEnergy() >= 0 && player.getItemBySlot(EquipmentSlot.HEAD) == stack) {
         energy = VisionClient.liveEnergy();
      }

      float charge = energy / 50000.0F;
      int red = (int)(255.0F * Math.min(1.0F, 2.0F * (1.0F - charge)));
      int green = (int)(255.0F * Math.min(1.0F, 2.0F * charge));
      bar(graphics, x, y, charge, 0xFF000000 | red << 16 | green << 8);
      return false;
   };
   public static final IItemDecorator STORAGE = (graphics, font, stack, x, y) -> {
      Optional<GearStorage> storage = GearStorage.of(stack);
      if (storage.isEmpty()) {
         return false;
      }

      int total = storage.get().totalCount();
      if (total <= 0) {
         return false;
      }

      int capacity = Math.max(1, storage.get().unlockedSlots() * storage.get().spec().maxStack());
      bar(graphics, x, y, Math.max(0.08F, (float)total / capacity), -10066177);
      return false;
   };
   public static final IItemDecorator PLATE = (graphics, font, stack, x, y) -> {
      PlateActions.InsertPlate plate = PlateActions.plateOf(stack);
      if (plate == null) {
         return false;
      }

      PlateMaterial material = PackContent.material(plate.material());
      if (material == null) {
         return false;
      }

      float integrity = PlateActions.durability(stack, material) / material.durability();
      if (integrity >= 1.0F) {
         return false;
      }

      int red = (int)(255.0F * Math.min(1.0F, 2.0F * (1.0F - integrity)));
      int green = (int)(255.0F * Math.min(1.0F, 2.0F * integrity));
      graphics.fill(RenderType.guiOverlay(), x + 2, y + 13, x + 15, y + 15, -16777216);
      graphics.fill(RenderType.guiOverlay(), x + 2, y + 13, x + 2 + Math.round(13.0F * integrity), y + 14, 0xFF000000 | red << 16 | green << 8);
      return false;
   };

   private GearDecorations() {
   }

   private static void bar(GuiGraphics graphics, int x, int y, float fraction, int color) {
      int width = Math.max(1, Math.min(13, Math.round(13.0F * fraction)));
      graphics.fill(RenderType.guiOverlay(), x + 2, y + 11, x + 15, y + 13, -16777216);
      graphics.fill(RenderType.guiOverlay(), x + 2, y + 11, x + 2 + width, y + 12, color);
   }
}

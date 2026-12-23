package com.raiiiden.fracturepoint.client.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import com.raiiiden.fracturepoint.FracturePoint;
import com.raiiiden.fracturepoint.config.FPConfig;
import com.raiiiden.fracturepoint.gear.GearMenus;
import com.raiiiden.fracturepoint.gear.LensGlass;
import com.raiiiden.fracturepoint.gear.Visor;
import com.raiiiden.fracturepoint.pack.ArmorDefinition;
import com.raiiiden.fracturepoint.pack.Gear;
import com.raiiiden.fracturepoint.pack.PlateMaterial;
import com.raiiiden.fracturepoint.plate.PlateCarrier;
import com.raiiiden.fracturepoint.plate.PlateData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw.Layer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

public final class GearHud {
   private static final ResourceLocation PLATE_ICON = FracturePoint.id("textures/gui/plate_icon.png");
   private static final int BAR_WIDTH = 36;
   public static final Layer PLATES = (graphics, delta) -> {
      int width = graphics.guiWidth();
      int height = graphics.guiHeight();
      Minecraft minecraft = Minecraft.getInstance();
      LocalPlayer player = minecraft.player;
      if (player != null && !minecraft.options.hideGui && !player.isCreative() && !player.isSpectator()) {
         if ((Boolean)FPConfig.PLATE_HUD.get()) {
            ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
            if (PlateCarrier.isCarrier(chest)) {
               boolean offhand = !player.getItemBySlot(EquipmentSlot.OFFHAND).isEmpty();
               graphics.blit(PLATE_ICON, width / 2 - 110 - (offhand ? 30 : 0), height - 20, 0.0F, 0.0F, 18, 18, 18, 18);
               int rows = (player.getAbsorptionAmount() > 0.0F ? 1 : 0) + (player.getArmorValue() > 0 ? 1 : 0);
               int barY = height - 45 - 9 * rows;
               drawBar(graphics, width / 2 - 36 - 54, barY, PlateCarrier.get(chest, PlateCarrier.Side.FRONT));
               drawBar(graphics, width / 2 - 46, barY, PlateCarrier.get(chest, PlateCarrier.Side.BACK));
            }
         }
      }
   };
   public static final Layer GEAR_OVERLAY = (graphics, delta) -> {
      int width = graphics.guiWidth();
      int height = graphics.guiHeight();
      Minecraft minecraft = Minecraft.getInstance();
      LocalPlayer player = minecraft.player;
      if (player != null && minecraft.options.getCameraType().isFirstPerson() && (Boolean)FPConfig.GEAR_OVERLAYS.get()) {
         float partialTick = delta.getGameTimeDeltaPartialTick(true);
         boolean weather = true;

         for (ItemStack stack : GearMenus.worn(player)) {
            ArmorDefinition armor = Gear.of(stack);
            if (armor != null) {
               ArmorDefinition.Overlay overlay = armor.overlay();
               if (overlay != null && (!overlay.hideWhenOpen() || !Visor.isOpen(stack))) {
                  if (overlay.glass() && (Boolean)FPConfig.VISOR_GLASS.get()) {
                     float wear = LensGlass.wear(stack);
                     boolean broken = LensGlass.broken(stack);
                     float seed = (armor.registryName().hashCode() & 65535) / 97.0F;
                     if (VisorGlass.draw(graphics, overlay, wear, LensGlass.impacts(stack), broken, seed, weather && !broken, partialTick)) {
                        if (!broken) {
                           weather = false;
                        }
                        continue;
                     }
                  }

                  if (overlay.texture() != null) {
                     VisorGlass.smooth(overlay.texture());
                     RenderSystem.enableBlend();
                     RenderSystem.defaultBlendFunc();
                     graphics.setColor(1.0F, 1.0F, 1.0F, overlay.opacity());
                     graphics.blit(overlay.texture(), 0, 0, 0.0F, 0.0F, width, height, width, height);
                     graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
                     RenderSystem.disableBlend();
                  }
               }
            }
         }
      }
   };

   private GearHud() {
   }

   private static void drawBar(GuiGraphics graphics, int x, int y, PlateData plate) {
      if (plate != null) {
         PlateMaterial material = plate.materialDefinition();
         int color = 0xFF000000 | (material == null ? 11184810 : material.color());
         graphics.fill(x, y, x + 36, y + 2, -15066582);
         graphics.fill(x, y, x + Math.round(plate.integrity() * 36.0F), y + 2, color);
      }
   }
}

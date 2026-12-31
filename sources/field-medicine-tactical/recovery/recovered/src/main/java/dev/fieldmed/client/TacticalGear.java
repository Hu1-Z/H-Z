package dev.fieldmed.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.raiiiden.fracturepoint.client.vision.VisionClient;
import com.raiiiden.fracturepoint.gear.GoggleMount;
import com.raiiiden.fracturepoint.gear.Visor;
import com.raiiiden.fracturepoint.network.FPNetwork;
import com.raiiiden.fracturepoint.network.FPNetwork.RemovePlate;
import com.raiiiden.fracturepoint.network.FPNetwork.ToggleVisor;
import com.raiiiden.fracturepoint.plate.PlateActions;
import com.raiiiden.fracturepoint.plate.PlateCarrier;
import com.raiiiden.fracturepoint.plate.PlateData;
import com.raiiiden.fracturepoint.plate.PlateCarrier.Side;
import dev.fieldmed.PlateStatus;
import dev.fieldmed.Pockets;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

final class TacticalGear {
   private TacticalGear() {
   }

   static ItemStack plate(ItemStack armor, boolean front) {
      return Pockets.FP ? TacticalGear.Bridge.plate(armor, front) : ItemStack.EMPTY;
   }

   static ItemStack goggles(ItemStack helmet) {
      return Pockets.FP ? TacticalGear.Bridge.goggles(helmet) : ItemStack.EMPTY;
   }

   static boolean visor(ItemStack helmet) {
      return Pockets.FP && TacticalGear.Bridge.visor(helmet);
   }

   static void removePlate(boolean front) {
      if (Pockets.FP) {
         TacticalGear.Bridge.removePlate(front);
      }
   }

   static void toggleVision() {
      if (Pockets.FP) {
         TacticalGear.Bridge.toggleVision();
      }
   }

   static void toggleVisor() {
      if (Pockets.FP) {
         TacticalGear.Bridge.toggleVisor();
      }
   }

   static void plateIndicators(GuiGraphics g, ItemStack armor, int x, int y, int w, int h, int gap) {
      if (Pockets.FP) {
         CompoundTag status = FieldMedicineClient.condition();
         float front = PlateStatus.resolve(status, armor, true);
         float back = PlateStatus.resolve(status, armor, false);
         if (front >= 0.0F || TacticalGear.Bridge.carrier(armor)) {
            TacticalUi.plateGauge(g, x, y, w, h, front, "F");
         }

         if (back >= 0.0F || TacticalGear.Bridge.carrier(armor)) {
            TacticalUi.plateGauge(g, x + w + gap, y, w, h, back, "B");
         }
      }
   }

   static void plateHud(GuiGraphics g, Player player) {
      int offhand = !player.getOffhandItem().isEmpty() && player.getMainArm() == HumanoidArm.RIGHT ? 30 : 0;
      float x = Math.max(2.0F, (float)g.guiWidth() / 2.0F - 91.0F - (float)offhand - 34.0F);
      float y = (float)(g.guiHeight() - 20);
      plateHudAt(g, player, x, y, 1.0F);
   }

   static void plateHudInventory(GuiGraphics g, Player player, float kitScale) {
      float x = (float)g.guiWidth() / 2.0F - 126.0F * kitScale;
      plateHudAt(g, player, Math.max(2.0F, x), (float)g.guiHeight() - 20.0F * kitScale, kitScale);
   }

   private static void plateHudAt(GuiGraphics g, Player player, float x, float y, float scale) {
      if (Pockets.FP && player != null && !player.isSpectator()) {
         CompoundTag state = FieldMedicineClient.condition();
         ItemStack armor = player.getItemBySlot(EquipmentSlot.CHEST);
         float front = PlateStatus.resolve(state, armor, true);
         float back = PlateStatus.resolve(state, armor, false);
         g.flush();
         g.pose().pushPose();

         try {
            g.pose().translate(x, y, 0.0F);
            g.pose().scale(scale, scale, 1.0F);
            RenderSystem.colorMask(true, true, true, true);
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            g.setColor(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.disableDepthTest();
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            TacticalUi.plateGauge(g, 0, 0, 13, 18, front, "F");
            TacticalUi.plateGauge(g, 16, 0, 13, 18, back, "B");
            g.flush();
         } finally {
            g.pose().popPose();
         }
      }
   }

   private static final class Bridge {
      static boolean carrier(ItemStack armor) {
         return !armor.isEmpty() && PlateCarrier.isCarrier(armor);
      }

      static ItemStack plate(ItemStack armor, boolean front) {
         if (!PlateCarrier.isCarrier(armor)) {
            return ItemStack.EMPTY;
         } else {
            PlateData data = PlateCarrier.get(armor, front ? Side.FRONT : Side.BACK);
            return data == null ? ItemStack.EMPTY : PlateActions.stackFor(data);
         }
      }

      static ItemStack goggles(ItemStack helmet) {
         return GoggleMount.canMount(helmet) ? GoggleMount.goggles(helmet) : ItemStack.EMPTY;
      }

      static boolean visor(ItemStack helmet) {
         return Visor.toggle(helmet) != null;
      }

      static void removePlate(boolean front) {
         FPNetwork.sendToServer(new RemovePlate(front ? Side.FRONT : Side.BACK));
      }

      static void toggleVision() {
         VisionClient.toggle();
      }

      static void toggleVisor() {
         FPNetwork.sendToServer(new ToggleVisor());
      }
   }
}

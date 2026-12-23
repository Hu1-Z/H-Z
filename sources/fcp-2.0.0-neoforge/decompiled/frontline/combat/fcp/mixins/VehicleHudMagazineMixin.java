package frontline.combat.fcp.mixins;

import com.atsuishio.superbwarfare.client.RenderHelper;
import com.atsuishio.superbwarfare.client.overlay.VehicleHudOverlay;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import frontline.combat.fcp.entity.vehicle.CamoEmplacementEntity;
import frontline.combat.fcp.entity.vehicle.VehicleInventory;
import frontline.combat.fcp.entity.vehicle.JohnDeere.FarmingVehicle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = VehicleHudOverlay.class, remap = false)
public abstract class VehicleHudMagazineMixin {
   private static final float FCP_SCALE = 0.2F;
   private static final float FCP_SBW_LARGE = 0.25F;
   private static final float FCP_SBW_SMALL = 0.125F;
   private static boolean fcp$emplacement = false;
   private static int fcp$reserveDigits = 0;
   private static final float FCP_SMALL_SLOT_DROP = 3.5F;
   private static final float FCP_LOADED_SHIFT_INFINITE = 1.5F;
   private static final float FCP_SHIFT_ONE_DIGIT = -1.5F;
   private static final float FCP_SHIFT_TWO_DIGIT = -2.5F;

   private static int fcp$digits(int value) {
      return value >= 10 ? 2 : 1;
   }

   private static float fcp$digitWidth(float scale) {
      return 20.0F * scale;
   }

   private static float fcp$glyphHeight(float scale) {
      return 30.0F * scale;
   }

   private static float fcp$centredY(float sbwY, boolean smallSlot) {
      float largeSlotY = smallSlot ? sbwY - 3.5F : sbwY;
      float centre = largeSlotY + fcp$glyphHeight(0.25F) / 2.0F;
      return centre - fcp$glyphHeight(0.2F) / 2.0F;
   }

   @Redirect(
      method = "renderWeaponInfo",
      at = @At(value = "INVOKE", target = "Lcom/atsuishio/superbwarfare/data/gun/GunData;countBackupAmmo(Lnet/minecraft/world/entity/Entity;)I")
   )
   private int fcp$markEmplacement(GunData data, Entity source) {
      fcp$emplacement = source instanceof CamoEmplacementEntity;
      fcp$reserveDigits = 0;
      return source instanceof VehicleInventory ? data.backupAmmoCount.get() : data.countBackupAmmo(source);
   }

   @Redirect(
      method = "renderWeaponInfo",
      at = @At(
         value = "INVOKE",
         target = "Lcom/atsuishio/superbwarfare/client/overlay/VehicleHudOverlay;renderNumber(Lnet/minecraft/client/gui/GuiGraphics;IZFFF)V",
         ordinal = 0
      )
   )
   private void fcp$reserveCapped(VehicleHudOverlay overlay, GuiGraphics g, int number, boolean percent, float x, float y, float scale) {
      this.fcp$draw(g, number, percent, x, y, scale, true);
   }

   @Redirect(
      method = "renderWeaponInfo",
      at = @At(
         value = "INVOKE",
         target = "Lcom/atsuishio/superbwarfare/client/overlay/VehicleHudOverlay;renderNumber(Lnet/minecraft/client/gui/GuiGraphics;IZFFF)V",
         ordinal = 1
      )
   )
   private void fcp$reserveNormal(VehicleHudOverlay overlay, GuiGraphics g, int number, boolean percent, float x, float y, float scale) {
      this.fcp$draw(g, number, percent, x, y, scale, true);
   }

   @Redirect(
      method = "renderWeaponInfo",
      at = @At(
         value = "INVOKE",
         target = "Lcom/atsuishio/superbwarfare/client/overlay/VehicleHudOverlay;renderNumber(Lnet/minecraft/client/gui/GuiGraphics;IZFFF)V",
         ordinal = 2
      )
   )
   private void fcp$loaded(VehicleHudOverlay overlay, GuiGraphics g, int number, boolean percent, float x, float y, float scale) {
      this.fcp$draw(g, number, percent, x, y, scale, false);
   }

   @Redirect(
      method = "renderWeaponInfo",
      at = @At(
         value = "INVOKE",
         target = "Lcom/atsuishio/superbwarfare/client/overlay/VehicleHudOverlay;renderNumber(Lnet/minecraft/client/gui/GuiGraphics;IZFFF)V",
         ordinal = 3
      )
   )
   private void fcp$loadedNoReserve(VehicleHudOverlay overlay, GuiGraphics g, int number, boolean percent, float x, float y, float scale) {
      if (!fcp$farmSwitch()) {
         fcp$renderNumber(g, number, percent, x, y, scale);
      }
   }

   private void fcp$draw(GuiGraphics g, int number, boolean percent, float x, float y, float sbwScale, boolean smallSlot) {
      if (!fcp$farmSwitch()) {
         if (!fcp$emplacement) {
            fcp$renderNumber(g, number, percent, x, y, sbwScale);
         } else {
            if (smallSlot) {
               fcp$reserveDigits = fcp$digits(number);
            }

            float rightEdgeFix = Math.max(0.0F, fcp$digitWidth(0.2F) - fcp$digitWidth(sbwScale));
            float infiniteFix = !smallSlot && fcp$reserveDigits <= 0 ? 1.5F : 0.0F;
            fcp$renderNumber(g, number, percent, x - rightEdgeFix + infiniteFix, fcp$centredY(y, smallSlot), 0.2F);
         }
      }
   }

   private static float fcp$fractionShift() {
      if (fcp$reserveDigits <= 0) {
         return 0.0F;
      } else {
         return fcp$reserveDigits >= 2 ? -2.5F : -1.5F;
      }
   }

   @Redirect(
      method = "renderWeaponInfo",
      at = @At(
         value = "INVOKE",
         target = "Lcom/atsuishio/superbwarfare/client/RenderHelper;preciseBlit(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/resources/ResourceLocation;FFFFFFFF)V"
      )
   )
   private void fcp$spaceFraction(
      GuiGraphics gui, ResourceLocation texture, float x, float y, float u, float v, float width, float height, float texWidth, float texHeight
   ) {
      if (!texture.getPath().endsWith("fraction.png") && !texture.getPath().endsWith("frame/number.png") || !fcp$farmSwitch()) {
         float drawX = x;
         if (fcp$emplacement && texture.getPath().endsWith("fraction.png")) {
            drawX = x + fcp$fractionShift();
         }

         RenderHelper.preciseBlit(gui, texture, drawX, y, u, v, width, height, texWidth, texHeight);
      }
   }

   private static boolean fcp$farmSwitch() {
      Player player = Minecraft.getInstance().player;
      return player != null && player.getVehicle() instanceof VehicleEntity vehicle && vehicle instanceof FarmingVehicle
         ? FarmingVehicle.isSwitchWeapon(vehicle.getGunName(vehicle.getSeatIndex(player)))
         : false;
   }

   private static void fcp$renderNumber(GuiGraphics guiGraphics, int number, boolean percent, float x, float y, float scale) {
      ResourceLocation numbers = ResourceLocation.fromNamespaceAndPath("superbwarfare", "textures/overlay/vehicle/weapon/frame/number.png");
      float pX = x;
      if (percent) {
         pX -= 32.0F * scale;
         RenderHelper.preciseBlit(
            guiGraphics, numbers, pX + 20.0F * scale, y, 100.0F, 200.0F * scale, 0.0F, 32.0F * scale, 30.0F * scale, 300.0F * scale, 30.0F * scale
         );
      }

      if (number == 0) {
         RenderHelper.preciseBlit(guiGraphics, numbers, pX, y, 100.0F, 0.0F, 0.0F, 20.0F * scale, 30.0F * scale, 300.0F * scale, 30.0F * scale);
      }

      for (int index = 0; number > 0; index++) {
         int digit = number % 10;
         RenderHelper.preciseBlit(
            guiGraphics, numbers, pX - index * 20 * scale, y, 100.0F, digit * 20 * scale, 0.0F, 20.0F * scale, 30.0F * scale, 300.0F * scale, 30.0F * scale
         );
         number /= 10;
      }
   }
}

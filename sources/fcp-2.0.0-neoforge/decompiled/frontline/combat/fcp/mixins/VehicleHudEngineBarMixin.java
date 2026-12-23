package frontline.combat.fcp.mixins;

import com.atsuishio.superbwarfare.client.RenderHelper;
import com.atsuishio.superbwarfare.client.overlay.RenderContext;
import com.atsuishio.superbwarfare.client.overlay.VehicleHudOverlay;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.mojang.blaze3d.systems.RenderSystem;
import frontline.combat.fcp.client.EngineHud;
import frontline.combat.fcp.client.EngineKeyHandler;
import frontline.combat.fcp.entity.vehicle.engine.EngineControl;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = VehicleHudOverlay.class, remap = false)
public abstract class VehicleHudEngineBarMixin {
   @Shadow
   @Final
   private static ResourceLocation VALUE_BAR;
   @Shadow
   @Final
   private static ResourceLocation VALUE_FRAME;
   private static final float FCP_ENGINE_BAR_WIDTH = 30.0F;

   @Shadow
   private int getArmorPlateCompatHeight(Player player) {
      throw new AssertionError();
   }

   @Inject(
      method = "render",
      at = @At(
         value = "INVOKE",
         target = "Lcom/atsuishio/superbwarfare/client/overlay/VehicleHudOverlay;renderWeaponInfo(Lnet/minecraft/client/gui/GuiGraphics;Lcom/atsuishio/superbwarfare/entity/vehicle/base/VehicleEntity;II)V"
      )
   )
   private void fcp$engineBar(RenderContext ctx, CallbackInfo ci) {
      Player player = ctx.getPlayer();
      if (player != null && player.getVehicle() instanceof VehicleEntity vehicle) {
         if (EngineControl.appliesTo(vehicle) && vehicle.getFirstPassenger() == player) {
            GuiGraphics g = ctx.getGuiGraphics();
            int y = ctx.getScreenHeight() - this.getArmorPlateCompatHeight(player);
            float x = 84.0F;
            byte state = EngineControl.state(vehicle);

            float fill = switch (state) {
               case 0 -> 0.0F;
               case 1 -> EngineKeyHandler.startProgress(vehicle, ctx.getPartialTick());
               default -> 1.0F;
            };
            Font font = Minecraft.getInstance().font;
            String key = EngineHud.keyLabel();
            float barX = x + Math.max(8, font.width(key)) + 2.0F;
            fcp$blitShort(g, VALUE_FRAME, barX, y - 12, 1.0F);
            if (fill > 0.0F) {
               fcp$blitShort(g, VALUE_BAR, barX, y - 12, fill);
            }

            g.drawString(font, key, (int)x, y - 13, 16777215, false);
            RenderSystem.enableBlend();
         }
      }
   }

   private static void fcp$blitShort(GuiGraphics g, ResourceLocation texture, float x, float y, float fill) {
      float half = 15.0F;
      float width = (int)(30.0F * fill);
      float left = Math.min(width, half);
      float right = width - left;
      if (left > 0.0F) {
         RenderHelper.preciseBlit(g, texture, x, y, 100.0F, 0.0F, 0.0F, left, 6.0F, 60.0F, 6.0F);
      }

      if (right > 0.0F) {
         RenderHelper.preciseBlit(g, texture, x + half, y, 100.0F, 60.0F - half, 0.0F, right, 6.0F, 60.0F, 6.0F);
      }
   }
}

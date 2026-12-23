package net.geforcemods.securitycraft.mixin.camera;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.platform.Window;
import net.geforcemods.securitycraft.blockentities.SecurityCameraBlockEntity;
import net.geforcemods.securitycraft.entity.camera.FrameFeedHandler;
import net.geforcemods.securitycraft.entity.camera.SecurityCamera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = GameRenderer.class, priority = 1100)
public class GameRendererMixin {
   @Shadow
   @Final
   Minecraft minecraft;

   @ModifyExpressionValue(method = "tickFov", at = @At(value = "CONSTANT", args = "floatValue=1.0F"))
   private float securitycraft$modifyInitialFValue(float original) {
      return this.minecraft.cameraEntity instanceof SecurityCamera cam ? cam.getZoomAmount() : original;
   }

   @Inject(method = "render", at = @At(value = "FIELD", target = "Lnet/minecraft/client/Options;hideGui:Z", opcode = 180))
   private void securitycraft$renderCameraTint(DeltaTracker deltaTracker, boolean renderLevel, CallbackInfo ci, @Local GuiGraphics guiGraphics) {
      if (this.minecraft.cameraEntity instanceof SecurityCamera) {
         Level level = this.minecraft.level;
         BlockPos pos = this.minecraft.cameraEntity.blockPosition();
         Window window = this.minecraft.getWindow();
         if (!(level.getBlockEntity(pos) instanceof SecurityCameraBlockEntity be)) {
            return;
         }

         ItemStack lens = be.getLensContainer().getItem(0);
         if (lens.has(DataComponents.DYED_COLOR)) {
            guiGraphics.fill(
               0,
               0,
               window.getGuiScaledWidth(),
               window.getGuiScaledHeight(),
               ((DyedItemColor)lens.get(DataComponents.DYED_COLOR)).rgb() + (be.getOpacity() << 24)
            );
         }
      }
   }

   @WrapOperation(method = "renderLevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;lerp(FFF)F"))
   private float securitycraft$disableFeedDistortion(float delta, float start, float end, Operation<Float> original) {
      return FrameFeedHandler.isCapturingCamera() ? 0.0F : (Float)original.call(new Object[]{delta, start, end});
   }

   @Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/GameRenderer;tryTakeScreenshotIfNeeded()V"))
   private void securitycraft$afterLevelRendering(DeltaTracker deltaTracker, boolean renderLevel, CallbackInfo ci) {
      FrameFeedHandler.captureFrameFeeds(deltaTracker);
   }

   @Inject(method = "pick", at = @At("HEAD"), cancellable = true)
   private void securitycraft$preventFramePick(float partialTicks, CallbackInfo ci) {
      if (FrameFeedHandler.isCapturingCamera()) {
         ci.cancel();
      }
   }
}

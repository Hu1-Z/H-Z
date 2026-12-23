package com.moulberry.axiom.mixin;

import com.llamalad7.mixinextras.injector.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.axiom.AxiomClient;
import com.moulberry.axiom.ContextMenuManager;
import com.moulberry.axiom.GeneralGameFeatures;
import com.moulberry.axiom.RayCaster;
import com.moulberry.axiom.UserAction;
import com.moulberry.axiom.VersionUtilsClient;
import com.moulberry.axiom.buildertools.BuilderToolManager;
import com.moulberry.axiom.capabilities.AngelPlacement;
import com.moulberry.axiom.capabilities.Bulldozer;
import com.moulberry.axiom.capabilities.Capability;
import com.moulberry.axiom.capabilities.FastPlace;
import com.moulberry.axiom.clipboard.Placement;
import com.moulberry.axiom.displayentity.DisplayEntityManipulator;
import com.moulberry.axiom.editor.EditorUI;
import com.moulberry.axiom.hooks.MinecraftExt;
import com.moulberry.axiom.marker.MarkerEntityManipulator;
import com.moulberry.axiom.render.BiomeOverlayRenderer;
import com.moulberry.axiom.render.ChunkRenderOverrider;
import com.moulberry.axiom.render.CollisionMeshOverlayRenderer;
import com.moulberry.axiom.render.ShaderManager;
import com.moulberry.axiom.screen.CreativeColourScreen;
import com.moulberry.axiom.screen.CreativeGradientScreen;
import com.moulberry.axiom.tools.ToolManager;
import net.minecraft.class_1041;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1661;
import net.minecraft.class_1747;
import net.minecraft.class_1799;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_2586;
import net.minecraft.class_2596;
import net.minecraft.class_276;
import net.minecraft.class_2846;
import net.minecraft.class_310;
import net.minecraft.class_315;
import net.minecraft.class_329;
import net.minecraft.class_437;
import net.minecraft.class_481;
import net.minecraft.class_490;
import net.minecraft.class_5455;
import net.minecraft.class_634;
import net.minecraft.class_636;
import net.minecraft.class_638;
import net.minecraft.class_746;
import net.minecraft.class_239.class_240;
import net.minecraft.class_2846.class_2847;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = class_310.class, priority = 1001)
public abstract class MixinMinecraft implements MinecraftExt {
   @Shadow
   private int field_1752;
   @Shadow
   @Final
   private class_1041 field_1704;
   @Shadow
   @Final
   public class_329 field_1705;
   @Shadow
   @Nullable
   public class_239 field_1765;
   @Shadow
   @Nullable
   public class_636 field_1761;
   @Shadow
   @Nullable
   public class_746 field_1724;
   @Shadow
   @Nullable
   public class_638 field_1687;
   @Shadow
   @Final
   public class_315 field_1690;
   @Shadow
   public int field_1771;
   @Unique
   private class_276 overrideMainRenderTarget = null;

   @Shadow
   public abstract class_1297 method_1560();

   @Shadow
   protected abstract void method_1499(class_1799 var1, class_2586 var2, class_5455 var3);

   @Shadow
   public abstract void method_29041(String var1);

   @Inject(method = "method_1511", at = @At("HEAD"), cancellable = true)
   public void pickBlockInfinite(CallbackInfo ci) {
      if (this.field_1765 == null || this.field_1765.method_17783() == class_240.field_1333) {
         if (Capability.INFINITE_REACH.isEnabled()) {
            class_243 eye = this.field_1724.method_5836(1.0F);
            class_243 view = this.field_1724.method_5828(1.0F);
            RayCaster.RaycastResult result = RayCaster.raycast(this.field_1687, eye, view, false, false);
            if (result != null
               && GeneralGameFeatures.tryAxiomPickBlock(
                  this.field_1724,
                  this.field_1687,
                  result.blockPos(),
                  true,
                  VersionUtilsClient.wasteFirstBoolean(class_310.method_1551(), class_437.method_25441()),
                  false
               )) {
               ci.cancel();
            }
         }
      }
   }

   @Inject(method = "method_1583", at = @At(value = "HEAD", target = "Lnet/minecraft/class_310;method_1583()V"), cancellable = true)
   public void startUseItem(CallbackInfo ci) {
      if (AxiomClient.isAxiomActive()) {
         if (!this.field_1761.method_2923() && !this.field_1724.method_3144()) {
            if (ContextMenuManager.getInstance().isActive()) {
               this.field_1752 = 4;
               ci.cancel();
            } else if (UserAction.RIGHT_MOUSE.call(null) == UserAction.ActionResult.USED_STOP) {
               this.field_1752 = 4;
               ci.cancel();
            } else if (FastPlace.handleFastPlace(this.field_1687, this.field_1724, this.field_1761)) {
               this.field_1752 = 4;
               ci.cancel();
            } else {
               for (class_1268 hand : class_1268.values()) {
                  class_1799 heldItem = this.field_1724.method_5998(hand);
                  if (heldItem.method_7909() instanceof class_1747) {
                     if (AngelPlacement.handlePlace(this.field_1687, this.field_1724, hand, heldItem)) {
                        this.field_1752 = 4;
                        ci.cancel();
                     }
                     break;
                  }
               }
            }
         }
      }
   }

   @Override
   public void axiom$pushMainRenderTarget(class_276 renderTarget) {
      this.overrideMainRenderTarget = renderTarget;
   }

   @Override
   public void axiom$popMainRenderTarget() {
      this.overrideMainRenderTarget = null;
   }

   @Inject(method = "method_1522", at = @At("HEAD"), cancellable = true)
   public void getMainRenderTarget(CallbackInfoReturnable<class_276> cir) {
      if (this.overrideMainRenderTarget != null) {
         cir.setReturnValue(this.overrideMainRenderTarget);
      }
   }

   @Override
   public void axiom$setRightClickDelay(int rightClickDelay) {
      this.field_1752 = rightClickDelay;
   }

   @Override
   public int axiom$getRightClickDelay() {
      return this.field_1752;
   }

   @Inject(method = "method_15993", at = @At("RETURN"))
   public void resizeDisplay(CallbackInfo ci) {
      ShaderManager.INSTANCE.onResolutionChanged(this.field_1704.method_4489(), this.field_1704.method_4506());
   }

   @Inject(method = "method_1590", at = @At("HEAD"), cancellable = true)
   public void continueAttack(boolean attacking, CallbackInfo ci) {
      if (AxiomClient.isAxiomActive()) {
         if (!BuilderToolManager.isToolSlotActive()
            && (!EditorUI.isActive() || !Placement.INSTANCE.isPlacing())
            && !ToolManager.isToolActive()
            && !DisplayEntityManipulator.hasActiveGizmo()
            && !MarkerEntityManipulator.hasActiveGizmo()) {
            class_1297 entity = this.method_1560();
            if (entity == null || entity != this.field_1724) {
               Bulldozer.resetInstabreakCountdown();
            } else if (!attacking) {
               Bulldozer.increaseInstabreakCountdown();
            } else if (Capability.BULLDOZER.isEnabled()) {
               if (this.field_1765 != null && this.field_1765.method_17783() == class_240.field_1332) {
                  if (this.field_1687 != null && this.field_1761 != null && this.field_1761.method_2920().method_8386()) {
                     if (Bulldozer.handleInstabreak(this.field_1687, this.field_1724, this.field_1761)) {
                        ci.cancel();
                     }
                  }
               }
            }
         } else {
            Bulldozer.resetInstabreakCountdown();
            ci.cancel();
            this.field_1771 = 5;
         }
      }
   }

   @Inject(method = "method_1536", at = @At("HEAD"), cancellable = true)
   public void startAttack(CallbackInfoReturnable<Boolean> ci) {
      if (AxiomClient.isAxiomActive()) {
         if (UserAction.LEFT_MOUSE.call(null) == UserAction.ActionResult.USED_STOP) {
            ci.setReturnValue(false);
            this.field_1771 = 5;
         }
      }
   }

   @Inject(method = "method_1481", at = @At("HEAD"))
   public void setLevel(CallbackInfo ci) {
      ChunkRenderOverrider.clear();
      BiomeOverlayRenderer.INSTANCE.clear();
      CollisionMeshOverlayRenderer.INSTANCE.clear();
   }

   @Inject(method = "method_1508", at = @At(value = "INVOKE", target = "Lnet/minecraft/class_310;method_1583()V", ordinal = 0, shift = Shift.BEFORE))
   public void onRightClick(CallbackInfo ci) {
      FastPlace.resetPlacedPositions();
   }

   @Redirect(method = "method_1508", at = @At(value = "FIELD", target = "Lnet/minecraft/class_1661;field_7545:I", opcode = 181))
   public void updateSelectedSlot(class_1661 instance, int value) {
      if (ContextMenuManager.getInstance().isActive()) {
         ContextMenuManager.getInstance().slotSelected(value);
      } else {
         BuilderToolManager.setToolSlotActive(false);
         DisplayEntityManipulator.disableActive();
         MarkerEntityManipulator.disableActive();
         this.field_1724.method_31548().field_7545 = value;
      }
   }

   @Inject(method = "method_1507", at = @At("HEAD"), require = 0)
   public void setScreen(class_437 screen, CallbackInfo ci) {
      if (screen instanceof class_490 || screen instanceof class_481) {
         GeneralGameFeatures.lastOpenedCustomCreativeTab = -1;
      } else if (screen instanceof CreativeColourScreen) {
         GeneralGameFeatures.lastOpenedCustomCreativeTab = 0;
      } else if (screen instanceof CreativeGradientScreen) {
         GeneralGameFeatures.lastOpenedCustomCreativeTab = 1;
      }
   }

   @WrapOperation(method = "method_1508", at = @At(value = "INVOKE", target = "Lnet/minecraft/class_310;method_1507(Lnet/minecraft/class_437;)V"), require = 0)
   public void handleKeybinds_setScreen(class_310 instance, class_437 screen, Operation<Void> original) {
      class_310 mc = (class_310)this;
      if (GeneralGameFeatures.lastOpenedCustomCreativeTab >= 0 && mc.field_1724 != null) {
         class_481 creativeModeInventoryScreen = null;
         if (screen instanceof class_490) {
            creativeModeInventoryScreen = new class_481(
               mc.field_1724, mc.field_1724.field_3944.method_45735(), (Boolean)mc.field_1690.method_47395().method_41753()
            );
         } else if (screen instanceof class_481 creativeScreen) {
            creativeModeInventoryScreen = creativeScreen;
         }

         if (creativeModeInventoryScreen != null) {
            if (GeneralGameFeatures.lastOpenedCustomCreativeTab == 0) {
               original.call(new Object[]{instance, new CreativeColourScreen(mc.field_1724, creativeModeInventoryScreen)});
               return;
            }

            if (GeneralGameFeatures.lastOpenedCustomCreativeTab == 1) {
               original.call(new Object[]{instance, new CreativeGradientScreen(mc.field_1724, creativeModeInventoryScreen)});
               return;
            }
         }
      }

      original.call(new Object[]{instance, screen});
   }

   @WrapWithCondition(method = "method_1508", at = @At(value = "INVOKE", target = "Lnet/minecraft/class_634;method_52787(Lnet/minecraft/class_2596;)V"))
   public boolean handleKeybindsSendPacket(class_634 instance, class_2596<?> packet) {
      return packet instanceof class_2846 serverboundPlayerActionPacket && serverboundPlayerActionPacket.method_12363() == class_2847.field_12969
         ? !BuilderToolManager.isToolSlotActive()
         : true;
   }

   @Inject(method = "method_1508", at = @At("HEAD"), cancellable = true)
   public void handleKeyboards(CallbackInfo ci) {
      if (EditorUI.isActive()) {
         if (this.field_1690.field_1890.method_1436()) {
            this.method_29041("");
         }

         if (this.field_1690.field_1845.method_1436()) {
            this.method_29041("/");
         }

         while (this.field_1690.field_1824.method_1436()) {
         }

         while (this.field_1690.field_1816.method_1436()) {
         }

         for (int i = 0; i < 9; i++) {
            while (this.field_1690.field_1852[i].method_1436()) {
            }
         }

         while (this.field_1690.field_26845.method_1436()) {
         }

         while (this.field_1690.field_1822.method_1436()) {
         }

         while (this.field_1690.field_1844.method_1436()) {
         }

         while (this.field_1690.field_1831.method_1436()) {
         }

         while (this.field_1690.field_1869.method_1436()) {
         }

         while (this.field_1690.field_1890.method_1436()) {
         }

         while (this.field_1690.field_1845.method_1436()) {
         }

         while (this.field_1690.field_1886.method_1436()) {
         }

         while (this.field_1690.field_1904.method_1436()) {
         }

         while (this.field_1690.field_1871.method_1436()) {
         }

         ci.cancel();
      } else if (BuilderToolManager.isToolSlotActive()) {
         while (this.field_1690.field_1831.method_1436()) {
         }

         while (this.field_1690.field_1869.method_1436()) {
         }
      }
   }

   @Override
   public void axiom$addCustomNbtData(class_1799 itemStack, class_2586 blockEntity, class_5455 registryAccess) {
      this.method_1499(itemStack, blockEntity, registryAccess);
   }
}

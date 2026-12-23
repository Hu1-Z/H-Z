package com.moulberry.axiom.mixin;

import com.moulberry.axiom.AxiomClient;
import com.moulberry.axiom.ClientEvents;
import com.moulberry.axiom.ContextMenuManager;
import com.moulberry.axiom.UserAction;
import com.moulberry.axiom.capabilities.ArcballCamera;
import com.moulberry.axiom.editor.EditorUI;
import com.moulberry.axiom.editor.MouseHandledBy;
import net.minecraft.class_310;
import net.minecraft.class_312;
import net.minecraft.class_3673;
import net.minecraft.class_3675.class_306;
import net.minecraft.class_3675.class_307;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_312.class)
public abstract class MixinMouseHandler {
   @Shadow
   @Final
   private class_310 field_1779;
   @Shadow
   private int field_1780;
   @Shadow
   private double field_1792;
   @Shadow
   private double field_1795;
   @Shadow
   private double field_1794;
   @Unique
   private double accumulatedXScroll;
   @Unique
   private double accumulatedYScroll;

   @Inject(method = "method_1601", at = @At("HEAD"), cancellable = true)
   private void onPress(long window, int button, int action, int mods, CallbackInfo ci) {
      if (AxiomClient.isAxiomActive()) {
         ContextMenuManager context = ContextMenuManager.getInstance();
         if (context.isActive()) {
            boolean clicked = action == 1;
            class_306 contextKey = ClientEvents.contextMenuKeyBind.field_1655;
            if (contextKey.method_1442() != class_307.field_1672 || contextKey.method_1444() != button) {
               double mouseX = this.field_1795 * this.field_1779.method_22683().method_4486() / this.field_1779.method_22683().method_4480();
               double mouseY = this.field_1794 * this.field_1779.method_22683().method_4502() / this.field_1779.method_22683().method_4507();
               if (clicked) {
                  this.field_1792 = class_3673.method_15974();
                  this.field_1780 = button;
                  context.mouseClicked(mouseX, mouseY, button);
               } else {
                  context.mouseReleased(mouseX, mouseY, button);
                  this.field_1780 = -1;
               }

               ci.cancel();
            }
         }
      }
   }

   @Inject(method = "method_1598", at = @At("HEAD"), cancellable = true)
   private void onScroll(long window, double xScroll, double yScroll, CallbackInfo ci) {
      if (AxiomClient.isAxiomActive() && class_310.method_1551().field_1705.field_2035.field_1755 == null) {
         double yScrollWithSens = (this.field_1779.field_1690.method_42439().method_41753() ? Math.signum(yScroll) : yScroll)
            * (Double)this.field_1779.field_1690.method_41806().method_41753();
         double xScrollWithSens = (this.field_1779.field_1690.method_42439().method_41753() ? Math.signum(xScroll) : xScroll)
            * (Double)this.field_1779.field_1690.method_41806().method_41753();
         if (this.accumulatedYScroll != 0.0 && Math.signum(yScrollWithSens) != Math.signum(this.accumulatedYScroll)) {
            this.accumulatedYScroll = 0.0;
         }

         this.accumulatedYScroll += yScrollWithSens;
         int yScrollI = (int)this.accumulatedYScroll;
         this.accumulatedYScroll -= yScrollI;
         if (this.accumulatedXScroll != 0.0 && Math.signum(xScrollWithSens) != Math.signum(this.accumulatedXScroll)) {
            this.accumulatedXScroll = 0.0;
         }

         this.accumulatedXScroll += xScrollWithSens;
         int xScrollI = (int)this.accumulatedXScroll;
         this.accumulatedXScroll -= xScrollI;
         if (xScrollI != 0 || yScrollI != 0) {
            if (ArcballCamera.isLocked() && yScrollI != 0) {
               ArcballCamera.addTargetDistance(yScrollI);
               ci.cancel();
               return;
            }

            if (ContextMenuManager.getInstance().isActive()) {
               double mx = this.field_1795 * this.field_1779.method_22683().method_4486() / this.field_1779.method_22683().method_4480();
               double my = this.field_1794 * this.field_1779.method_22683().method_4502() / this.field_1779.method_22683().method_4507();
               ContextMenuManager.getInstance().mouseScrolled(mx, my, xScrollI, yScrollI);
               ci.cancel();
               return;
            }

            UserAction.ScrollAmount scrollAmount = new UserAction.ScrollAmount(xScrollI, yScrollI);
            if (UserAction.SCROLL.call(scrollAmount) == UserAction.ActionResult.USED_STOP) {
               ci.cancel();
               return;
            }
         }

         if (EditorUI.isActive()) {
            ci.cancel();
         }
      }
   }

   @Inject(method = "method_1600", at = @At("HEAD"), cancellable = true)
   private void onMove(long window, double x, double y, CallbackInfo ci) {
      if (AxiomClient.isAxiomActive()) {
         ContextMenuManager context = ContextMenuManager.getInstance();
         if (context.isActive()) {
            if (window != class_310.method_1551().method_22683().method_4490()) {
               return;
            }

            double mouseX = x * this.field_1779.method_22683().method_4486() / this.field_1779.method_22683().method_4480();
            double mouseY = y * this.field_1779.method_22683().method_4502() / this.field_1779.method_22683().method_4507();
            context.mouseMoved(mouseX, mouseY);
            boolean pressed = this.field_1780 != -1 && this.field_1792 > 0.0;
            if (pressed) {
               double deltaX = (x - this.field_1795) * this.field_1779.method_22683().method_4486() / this.field_1779.method_22683().method_4480();
               double deltaY = (y - this.field_1794) * this.field_1779.method_22683().method_4502() / this.field_1779.method_22683().method_4507();
               context.mouseDragged(mouseX, mouseY, this.field_1780, deltaX, deltaY);
            }

            this.field_1795 = x;
            this.field_1794 = y;
            ci.cancel();
         }
      }
   }

   @Inject(method = "method_1613", at = @At("HEAD"), cancellable = true)
   public void isMouseGrabbed(CallbackInfoReturnable<Boolean> cir) {
      if (EditorUI.isActive() && EditorUI.imguiWindower.getMouseHandledBy() != MouseHandledBy.GAME) {
         cir.setReturnValue(false);
      }
   }

   @Inject(method = "method_1612", at = @At("HEAD"), cancellable = true)
   public void grabMouse(CallbackInfo ci) {
      if (EditorUI.isActive()) {
         ci.cancel();
      }
   }

   @Inject(method = "method_1610", at = @At("HEAD"), cancellable = true)
   public void releaseMouse(CallbackInfo ci) {
      if (EditorUI.isActive()) {
         ci.cancel();
      }
   }

   @Inject(method = "method_1606", at = @At("HEAD"), cancellable = true)
   public void onTurnPlayer(CallbackInfo ci) {
      if (class_310.method_1551().field_1724 == null) {
         ci.cancel();
      }
   }
}

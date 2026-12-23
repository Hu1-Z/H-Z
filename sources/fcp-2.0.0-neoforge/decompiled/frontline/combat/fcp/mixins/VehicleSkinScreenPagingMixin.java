package frontline.combat.fcp.mixins;

import com.atsuishio.superbwarfare.client.screens.VehicleSkinScreen;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = VehicleSkinScreen.class, remap = false)
public abstract class VehicleSkinScreenPagingMixin extends Screen {
   @Unique
   private boolean fcp$leakDropped;

   protected VehicleSkinScreenPagingMixin(Component title) {
      super(title);
   }

   @Inject(method = "registerButtons", at = @At("HEAD"), remap = false, require = 0)
   private void fcp$resetLeakGuard(CallbackInfo ci) {
      this.fcp$leakDropped = false;
   }

   @Redirect(
      method = "registerButtons",
      at = @At(
         value = "INVOKE",
         target = "Lcom/atsuishio/superbwarfare/client/screens/VehicleSkinScreen;addRenderableWidget(Lnet/minecraft/client/gui/components/events/GuiEventListener;)Lnet/minecraft/client/gui/components/events/GuiEventListener;",
         remap = true
      ),
      remap = false,
      require = 0
   )
   private GuiEventListener fcp$dropLeakedTile(VehicleSkinScreen screen, GuiEventListener widget) {
      if (!this.fcp$leakDropped && ((VehicleSkinScreen)this).getCurrentPage() > 0 && !"PageButton".equals(widget.getClass().getSimpleName())) {
         this.fcp$leakDropped = true;
         return widget;
      } else {
         return this.addRenderableWidget((AbstractWidget)widget);
      }
   }
}

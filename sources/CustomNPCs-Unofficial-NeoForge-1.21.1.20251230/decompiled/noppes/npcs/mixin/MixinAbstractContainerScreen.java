package noppes.npcs.mixin;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import noppes.npcs.client.gui.player.GuiMailmanWrite;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractContainerScreen.class)
public abstract class MixinAbstractContainerScreen extends Screen {
   @Shadow
   @Nullable
   protected Slot hoveredSlot;

   @Shadow
   protected abstract boolean checkHotbarKeyPressed(int var1, int var2);

   @Shadow
   protected abstract void slotClicked(Slot var1, int var2, int var3, ClickType var4);

   protected MixinAbstractContainerScreen(Component title) {
      super(title);
   }

   @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
   public void keyPressed(int p_97765_, int p_97766_, int p_97767_, CallbackInfoReturnable<Boolean> cir) {
      if (this instanceof GuiMailmanWrite) {
         if (super.keyPressed(p_97765_, p_97766_, p_97767_)) {
            cir.setReturnValue(true);
         } else if (this.minecraft.options.keyInventory.matches(p_97765_, p_97766_)) {
            this.onClose();
            cir.setReturnValue(true);
         } else {
            boolean handled = this.checkHotbarKeyPressed(p_97765_, p_97766_);
            if (this.hoveredSlot != null && this.hoveredSlot.hasItem()) {
               if (this.minecraft.options.keyPickItem.matches(p_97765_, p_97766_)) {
                  this.slotClicked(this.hoveredSlot, this.hoveredSlot.index, 0, ClickType.CLONE);
                  handled = true;
               } else if (this.minecraft.options.keyDrop.matches(p_97765_, p_97766_)) {
                  this.slotClicked(this.hoveredSlot, this.hoveredSlot.index, hasControlDown() ? 1 : 0, ClickType.THROW);
                  handled = true;
               }
            } else if (this.minecraft.options.keyDrop.matches(p_97765_, p_97766_)) {
               handled = true;
            }

            cir.setReturnValue(handled);
         }
      }
   }
}

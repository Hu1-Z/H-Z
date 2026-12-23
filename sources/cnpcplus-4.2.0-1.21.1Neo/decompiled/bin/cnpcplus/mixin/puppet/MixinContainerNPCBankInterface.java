package bin.cnpcplus.mixin.puppet;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import noppes.npcs.containers.ContainerNPCBankInterface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ContainerNPCBankInterface.class, remap = false)
public class MixinContainerNPCBankInterface {
   @Inject(method = "quickMoveStack", at = @At("HEAD"), cancellable = true)
   private void cnpcplus$quickMoveBank(Player player, int slotIndex, CallbackInfoReturnable<ItemStack> cir) {
      ContainerNPCBankInterface self = (ContainerNPCBankInterface)this;
      int bankSlots = self.getRowNumber() * 9;
      if (bankSlots <= 0) {
         cir.setReturnValue(ItemStack.EMPTY);
      } else {
         int bankStart = self.isAvailable() && !self.canBeUpgraded() ? 0 : 1;
         int bankEnd = bankStart + bankSlots;
         int playerStart = bankEnd;
         int playerEnd = self.slots.size();
         if (slotIndex >= 0 && slotIndex < playerEnd) {
            Slot slot = self.getSlot(slotIndex);
            if (!slot.hasItem()) {
               cir.setReturnValue(ItemStack.EMPTY);
            } else {
               ItemStack stack = slot.getItem();
               ItemStack original = stack.copy();
               ContainerMenuAccessor acc = (ContainerMenuAccessor)self;
               boolean moved;
               if (slotIndex >= bankStart && slotIndex < bankEnd) {
                  moved = acc.cnpcplus$moveItemStackTo(stack, playerStart, playerEnd, true);
               } else if (slotIndex >= playerStart && slotIndex < playerEnd) {
                  moved = acc.cnpcplus$moveItemStackTo(stack, bankStart, bankEnd, false);
               } else {
                  moved = false;
               }

               if (!moved) {
                  cir.setReturnValue(ItemStack.EMPTY);
               } else {
                  if (stack.isEmpty()) {
                     slot.set(ItemStack.EMPTY);
                  } else {
                     slot.setChanged();
                  }

                  cir.setReturnValue(original);
               }
            }
         } else {
            cir.setReturnValue(ItemStack.EMPTY);
         }
      }
   }
}

package dev.fieldmed.mixin;

import dev.fieldmed.ExternalPackAccess;
import dev.fieldmed.ExternalPocketAccess;
import dev.fieldmed.ExternalPocketLayout;
import dev.fieldmed.ExternalPockets;
import dev.fieldmed.Pockets;
import dev.fieldmed.StoragePack;
import dev.fieldmed.StoragePackLayout;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({AbstractContainerMenu.class})
abstract class ExternalPocketMenuMixin implements ExternalPocketAccess, ExternalPackAccess {
   @Unique
   private ExternalPockets fieldmed$external;
   @Unique
   private StoragePack fieldmed$storagePack;

   @Shadow
   protected abstract Slot addSlot(Slot var1);

   @Override
   public StoragePack fieldmed$pack() {
      return this.fieldmed$storagePack;
   }

   @Shadow
   protected abstract DataSlot addDataSlot(DataSlot var1);

   @Override
   public ExternalPockets fieldmed$pockets() {
      return this.fieldmed$external;
   }

   @ModifyVariable(
      method = {"addSlot"},
      at = @At("HEAD"),
      argsOnly = true
   )
   private Slot fieldmed$replaceMainInventory(Slot original) {
      AbstractContainerMenu menu = (AbstractContainerMenu)(Object)this;
      if (original.container instanceof Inventory inv && ExternalPockets.supports(menu)) {
         int index = original.getContainerSlot();
         if (index >= 0 && index < 9) {
            ((ExternalSlotPositionMixin)original).fieldmed$setY(174);
            return original;
         }

         if (!ExternalPocketLayout.isPocketIndex(index)) {
            return original;
         }

         if (this.fieldmed$external == null) {
            this.fieldmed$external = new ExternalPockets(inv);
            this.addDataSlot(this.fieldmed$external.data());
            this.addDataSlot(this.fieldmed$external.capacityData());
         }

         return this.fieldmed$external.wrap(original);
      }

      return original;
   }

   @Inject(
      method = {"addSlot"},
      at = {@At("RETURN")}
   )
   private void fieldmed$appendBackpack(Slot slot, CallbackInfoReturnable<Slot> cir) {
      AbstractContainerMenu menu = (AbstractContainerMenu)(Object)this;
      if (this.fieldmed$storagePack == null
         && this.fieldmed$external != null
         && ExternalPockets.storageMenu(menu)
         && slot.container instanceof Inventory inv
         && slot.getContainerSlot() == 8) {
         this.fieldmed$storagePack = new StoragePack(inv.player, this::addSlot, this::addDataSlot);
      }
   }

   @Inject(
      method = {"clickMenuButton"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void fieldmed$backpackButton(Player player, int id, CallbackInfoReturnable<Boolean> cir) {
      if (this.fieldmed$storagePack != null && StoragePackLayout.button(id)) {
         AbstractContainerMenu menu = (AbstractContainerMenu)(Object)this;
         boolean valid = player instanceof ServerPlayer
            && player.containerMenu == menu
            && menu.stillValid(player)
            && this.fieldmed$external.validMode()
            && menu.getCarried().isEmpty();
         cir.setReturnValue(valid && this.fieldmed$storagePack.button(id));
      }
   }

   @Inject(
      method = {"broadcastChanges"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void fieldmed$refresh(CallbackInfo ci) {
      if (this.fieldmed$external != null) {
         if (!this.fieldmed$external.validMode()) {
            if (this.fieldmed$external.owner() instanceof ServerPlayer p && p.containerMenu == (Object)this) {
               p.closeContainer();
            }

            ci.cancel();
         } else {
            this.fieldmed$external.refresh();
            if (this.fieldmed$storagePack != null) {
               this.fieldmed$storagePack.refresh();
            }
         }
      }
   }

   @Inject(
      method = {"broadcastFullState"},
      at = {@At("HEAD")}
   )
   private void fieldmed$refreshFull(CallbackInfo ci) {
      if (this.fieldmed$external != null) {
         this.fieldmed$external.refresh();
      }

      if (this.fieldmed$storagePack != null) {
         this.fieldmed$storagePack.refresh();
      }
   }

   @Inject(
      method = {"clicked"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void fieldmed$validateClick(int id, int button, ClickType type, Player player, CallbackInfo ci) {
      if (this.fieldmed$external != null) {
         if (!this.fieldmed$external.validMode()) {
            if (player instanceof ServerPlayer p && p.containerMenu == (Object)this) {
               p.closeContainer();
            }

            ci.cancel();
         } else {
            this.fieldmed$external.refresh();
            if (this.fieldmed$storagePack != null) {
               this.fieldmed$storagePack.refresh();
            }

            if (id >= 0) {
               AbstractContainerMenu menu = (AbstractContainerMenu)(Object)this;
               if (id < menu.slots.size()) {
                  Slot slot = menu.getSlot(id);
                  if ((slot instanceof ExternalPockets.PocketSlot || slot instanceof StoragePack.PackSlot) && !slot.isActive()) {
                     ci.cancel();
                  } else {
                     if (this.fieldmed$external.restricted() && type == ClickType.SWAP && !Pockets.allows(button, slot.getItem())) {
                        ci.cancel();
                     }
                  }
               }
            }
         }
      }
   }

   @Inject(
      method = {"clearContainer"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void fieldmed$returnIngredients(Player player, Container container, CallbackInfo ci) {
      if ((Object)this instanceof CraftingMenu && this.fieldmed$external != null && this.fieldmed$external.restricted() && player instanceof ServerPlayer server) {
         for (int i = 0; i < container.getContainerSize(); i++) {
            ItemStack stack = container.removeItemNoUpdate(i);
            if (!stack.isEmpty()) {
               if (server.isAlive() && server.connection.isAcceptingMessages()) {
                  Pockets.collect(server, stack);
               }

               if (!stack.isEmpty()) {
                  server.drop(stack, false);
               }
            }
         }

         ci.cancel();
      }
   }
}


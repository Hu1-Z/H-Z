package net.mehvahdjukaar.moonlight.core.mixins;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.mehvahdjukaar.moonlight.api.util.CartographyTableHelper;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CartographyTableMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(CartographyTableMenu.class)
public abstract class CartographyTableMenuMixin extends AbstractContainerMenu {
   protected CartographyTableMenuMixin(@Nullable MenuType<?> menuType, int containerId) {
      super(menuType, containerId);
   }

   @WrapOperation(
      method = "quickMoveStack",
      at = @At(value = "INVOKE", ordinal = 0, target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/world/item/Item;)Z")
   )
   private boolean moonlight$shiftClickIntoMapSlot(ItemStack stack, Item item, Operation<Boolean> original) {
      return original.call(new Object[]{stack, item}) ? true : !((Slot)this.slots.get(0)).hasItem() && CartographyTableHelper.isAllowed(0, stack);
   }

   @WrapOperation(
      method = "quickMoveStack",
      at = @At(value = "INVOKE", ordinal = 1, target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/world/item/Item;)Z")
   )
   private boolean moonlight$shiftClickIntoAdditionalSlot(ItemStack stack, Item item, Operation<Boolean> original) {
      return (Boolean)original.call(new Object[]{stack, item}) || CartographyTableHelper.isAllowed(1, stack);
   }
}

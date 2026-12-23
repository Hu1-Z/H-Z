package net.mehvahdjukaar.supplementaries.mixins;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import java.util.function.Predicate;
import net.mehvahdjukaar.supplementaries.common.entities.IQuiverEntity;
import net.mehvahdjukaar.supplementaries.common.items.QuiverItem;
import net.mehvahdjukaar.supplementaries.common.items.RopeArrowItem;
import net.mehvahdjukaar.supplementaries.common.items.SelectableContainerItem;
import net.mehvahdjukaar.supplementaries.common.items.SlingshotItem;
import net.mehvahdjukaar.supplementaries.common.items.components.QuiverContent;
import net.mehvahdjukaar.supplementaries.reg.ModComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ProjectileWeaponItem.class, priority = 1400)
public abstract class ProjectileWeaponItemMixin {
   @Inject(method = "getHeldProjectile", at = @At("HEAD"), cancellable = true)
   private static void supp$getProjectileInQuiver(LivingEntity shooter, Predicate<ItemStack> isAmmo, CallbackInfoReturnable<ItemStack> cir) {
      ItemStack stack = shooter.getItemInHand(InteractionHand.OFF_HAND);
      if (!isAmmo.test(stack)) {
         ItemStack quiverStack = null;
         if (stack.getItem() instanceof QuiverItem) {
            quiverStack = stack;
         }

         if (quiverStack == null) {
            if (shooter instanceof IQuiverEntity quiverEntity) {
               quiverStack = quiverEntity.supplementaries$getQuiver();
            } else {
               stack = shooter.getItemInHand(InteractionHand.MAIN_HAND);
               if (stack.getItem() instanceof QuiverItem) {
                  quiverStack = stack;
               }
            }
         }

         if (quiverStack != null) {
            QuiverContent data = (QuiverContent)quiverStack.get(ModComponents.QUIVER_CONTENT.get());
            if (data != null) {
               ItemStack arrow = data.getSelected(isAmmo);
               if (!arrow.isEmpty()) {
                  cir.setReturnValue(arrow.copyWithCount(1));
               }
            }
         }
      }
   }

   @WrapOperation(method = "useAmmo", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;split(I)Lnet/minecraft/world/item/ItemStack;"))
   private static ItemStack supp$shrinkQuiverArrow(ItemStack ammo, int amount, Operation<ItemStack> original, @Local(argsOnly = true) LivingEntity shooter) {
      if (shooter instanceof Player p && !p.getInventory().hasAnyMatching(s -> s == ammo)) {
         ItemStack q = QuiverItem.findActiveQuiver(shooter);
         if (!q.isEmpty()) {
            QuiverContent data = (QuiverContent)q.get(ModComponents.QUIVER_CONTENT.get());
            if (data != null) {
               ItemStack selectedCopy = data.getSelected();
               QuiverContent.Mutable mutable = data.toMutable();
               mutable.consumeSelected(amount);
               SelectableContainerItem.applySelectionEnchantments(q, mutable, shooter.getRandom());
               q.set(ModComponents.QUIVER_CONTENT.get(), mutable.toImmutable());
               return selectedCopy;
            }
         }
      }

      return (ItemStack)original.call(new Object[]{ammo, amount});
   }

   @WrapOperation(
      method = "draw",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/item/ProjectileWeaponItem;useAmmo(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/LivingEntity;Z)Lnet/minecraft/world/item/ItemStack;"
      )
   )
   private static ItemStack supp$preventFreeMultishot(
      ItemStack weapon,
      ItemStack ammo,
      LivingEntity shooter,
      boolean intangable,
      Operation<ItemStack> op,
      @Local(ordinal = 1, argsOnly = true) ItemStack actualAmmo
   ) {
      return !(weapon.getItem() instanceof SlingshotItem) && !(actualAmmo.getItem() instanceof RopeArrowItem)
         ? (ItemStack)op.call(new Object[]{weapon, ammo, shooter, intangable})
         : (ItemStack)op.call(new Object[]{weapon, actualAmmo, shooter, false});
   }
}

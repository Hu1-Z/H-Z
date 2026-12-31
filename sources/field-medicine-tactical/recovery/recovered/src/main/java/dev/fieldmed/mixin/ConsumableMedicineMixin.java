package dev.fieldmed.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import me.xjqsh.lrtactical.item.ConsumableItem;
import me.xjqsh.lrtactical.item.consumable.ConsumableData.RemoveEffectSelector;
import me.xjqsh.lrtactical.item.index.ConsumableIndex;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(
   value = {ConsumableItem.class},
   remap = false
)
abstract class ConsumableMedicineMixin {
   @WrapOperation(
      method = {"applyEffects"},
      at = {@At(
         value = "INVOKE",
         target = "Lme/xjqsh/lrtactical/item/ConsumableItem;removeEffect(Lnet/minecraft/world/entity/LivingEntity;Lme/xjqsh/lrtactical/item/consumable/ConsumableData$RemoveEffectSelector;)V"
      )}
   )
   private void fieldmed$limitEffectRemoval(
      ConsumableItem var1, LivingEntity var2, RemoveEffectSelector var3, Operation<Void> var4, LivingEntity var5, ItemStack var6, ConsumableIndex var7
   ) {
      ResourceLocation var8 = var7.getId();
      if (!(var2 instanceof ServerPlayer)
         || !var8.getNamespace().equals("lrtactical")
         || !var8.getPath().equals("ibuprofen") && !var8.getPath().equals("amoxycillin") && !var8.getPath().equals("amoxicillin")) {
         var4.call(new Object[]{var1, var2, var3});
      }
   }
}

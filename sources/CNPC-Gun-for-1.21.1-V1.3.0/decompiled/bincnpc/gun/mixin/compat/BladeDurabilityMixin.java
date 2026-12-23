package bincnpc.gun.mixin.compat;

import bincnpc.gun.common.combat.CombatService;
import java.util.function.Consumer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import noppes.npcs.entity.EntityNPCInterface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "mods.flammpfeil.slashblade.item.ItemSlashBlade", remap = false)
public abstract class BladeDurabilityMixin {
   @Inject(method = "damageItem", at = @At("HEAD"), cancellable = true, require = 0)
   private void cnpcgun$protect(ItemStack stack, int amount, LivingEntity entity, Consumer<Item> onBroken, CallbackInfoReturnable<Integer> cir) {
      if (entity instanceof EntityNPCInterface npc && !npc.level().isClientSide && CombatService.data(npc).config.bool("slashblade.protectDurability")) {
         cir.setReturnValue(0);
      }
   }
}

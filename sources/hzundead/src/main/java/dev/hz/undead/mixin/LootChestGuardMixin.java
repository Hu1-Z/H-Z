package dev.hz.undead.mixin;

import dev.hz.undead.Hearths;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Keep the configured timer/attachment, but skip the actual regeneration inside a base. */
@Pseudo
@Mixin(targets="dev.lootchest.admin.LootChestAdmin",remap=false)
abstract class LootChestGuardMixin {
    @Inject(method="keepActive",at=@At(value="INVOKE",target="Ldev/lootchest/admin/LootRule;generate(Lnet/neoforged/neoforge/items/IItemHandler;Lnet/minecraft/util/RandomSource;)V",remap=false),cancellable=true,remap=false)
    private static void hz$blockRefill(ServerLevel level,BlockPos pos,CallbackInfoReturnable<Boolean> cir){
        if(Hearths.blockLoot(level,pos))cir.setReturnValue(true);
    }
}

package dev.hz.undead.mixin;

import dev.hz.undead.Hearths;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Optional LootZones 1.2.0 integration. A registered claim blocks generation even when cold. */
@Pseudo
@Mixin(targets="dev.lootzones.Placement",remap=false)
abstract class LootZoneGuardMixin {
    @Inject(method="free",at=@At("HEAD"),cancellable=true,remap=false)
    private void hz$free(ServerLevel level,BlockPos pos,CallbackInfoReturnable<Boolean> cir){
        if(Hearths.blockLoot(level,pos))cir.setReturnValue(false);
    }
    @Inject(method="fits",at=@At("HEAD"),cancellable=true,remap=false)
    private void hz$fits(ServerLevel level,Map<BlockPos,BlockState> structure,CallbackInfoReturnable<Boolean> cir){
        if(structure.keySet().stream().anyMatch(pos->Hearths.blockLoot(level,pos)))cir.setReturnValue(false);
    }
    @Inject(method="fill",at=@At("HEAD"),cancellable=true,remap=false)
    private void hz$fill(ServerLevel level,BlockPos pos,IItemHandler inventory,CallbackInfo ci){
        if(Hearths.blockLoot(level,pos))ci.cancel();
    }
}

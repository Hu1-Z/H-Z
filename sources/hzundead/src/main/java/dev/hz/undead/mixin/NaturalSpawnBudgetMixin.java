package dev.hz.undead.mixin;
import dev.hz.undead.RegionalSpawnScope;
import dev.hz.undead.PopulationSpawnBudget;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.NaturalSpawner;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(NaturalSpawner.SpawnState.class)
abstract class NaturalSpawnBudgetMixin {
    @Inject(method="canSpawnForCategory",at=@At("RETURN"),cancellable=true)
    private void hz$regionalBudget(MobCategory category,ChunkPos pos,CallbackInfoReturnable<Boolean> cir){
        if(cir.getReturnValue()||category!=MobCategory.MONSTER||!RegionalSpawnScope.active())return;
        NaturalSpawner.SpawnState state=(NaturalSpawner.SpawnState)(Object)this;
        int vanilla=category.getMaxInstancesPerChunk()*state.getSpawnableChunkCount()/289;
        if(PopulationSpawnBudget.allow(state.getMobCategoryCounts().getInt(category),vanilla))cir.setReturnValue(true);
    }
}

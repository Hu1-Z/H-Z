package hz.performance.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets="pigcart.particlerain.particle.CustomParticle",remap=false)
abstract class ParticleStateMixin {
    @Unique private static final boolean hz$state = Boolean.parseBoolean(System.getProperty("hz.particle.state","true"));
    // Both calls in 4.0.4 read this.pos during a single position update.
    @WrapOperation(method="onPositionUpdate()V",at=@At(value="INVOKE",ordinal=1,
        target="Lnet/minecraft/client/multiplayer/ClientLevel;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;"),require=1)
    private BlockState hz$reuse(ClientLevel level, BlockPos pos, Operation<BlockState> original,
                                @Local(ordinal=0) BlockState state) {
        if (!hz$state) return original.call(level,pos);
        hz.performance.Metrics.PARTICLE_LOOKUP.inc();
        return state;
    }
}

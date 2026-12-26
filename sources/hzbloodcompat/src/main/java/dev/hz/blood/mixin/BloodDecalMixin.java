package dev.hz.blood.mixin;

import dev.hz.blood.BleedSync;
import dev.hz.blood.SnowSurface;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tailorworks.betterbloodoverlay_1_20_1.WoundRecord;

@Mixin(targets="tailorworks.betterbloodoverlay_1_20_1.BloodDecalManager",remap=false)
abstract class BloodDecalMixin {
    @Redirect(method="blockTopAt",at=@At(value="INVOKE",target="Lnet/minecraft/world/level/block/state/BlockState;getCollisionShape(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/phys/shapes/VoxelShape;",remap=false))
    private static VoxelShape hz$top(BlockState state,BlockGetter level,BlockPos pos){
        return SnowSurface.collision(state,level,pos);
    }

    /** One-shot wound spray; small drips, wounds, weapon cast-off and corpse effects remain intact. */
    @Inject(method="spawnWallSplats",at=@At("HEAD"),cancellable=true)
    private static void hz$gateImpact(ClientLevel level,LivingEntity target,WoundRecord wound,CallbackInfo ci){
        if(!BleedSync.permitsSpray(target))ci.cancel();
    }
}

package dev.hz.blood.mixin;

import dev.hz.blood.SnowSurface;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets="tailorworks.betterbloodoverlay_1_20_1.BloodSurfaces",remap=false)
abstract class BloodSurfaceMixin {
    // Both the stained surface and its neighbouring occlusion mask must use the same snow shape.
    @Redirect(method="computeMask",at=@At(value="INVOKE",target="Lnet/minecraft/world/level/block/state/BlockState;getCollisionShape(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/phys/shapes/VoxelShape;",remap=false),require=2,expect=2,allow=2)
    private static VoxelShape hz$surface(BlockState state, BlockGetter level, BlockPos pos){
        return SnowSurface.collision(state,level,pos);
    }
}

package dev.hz.blood.mixin;

import dev.hz.blood.SnowSurface;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.multiplayer.ClientLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(targets="tailorworks.betterbloodoverlay_1_20_1.BloodSurfaces",remap=false)
abstract class BloodSurfaceMixin {
    /** Reassociate overhanging high-step samples with the actual SRM stair block. */
    @ModifyVariable(method="faceFor",at=@At("HEAD"),argsOnly=true,index=1,require=1)
    private static BlockPos hz$stairOwner(BlockPos guessed,ClientLevel level,BlockPos original,Direction dir,Vec3 point){
        return SnowSurface.faceOwner(level,guessed,dir,point);
    }

    /** The liquid/color lookup must use the same owner as deposition. */
    @Redirect(method="floorFaceAt",at=@At(value="INVOKE",target="Lnet/minecraft/core/BlockPos;containing(DDD)Lnet/minecraft/core/BlockPos;",remap=false))
    private static BlockPos hz$floorOwner(double x,double y,double z,ClientLevel level,double originalX,double originalY,double originalZ){
        return SnowSurface.faceOwner(level,BlockPos.containing(x,y,z),Direction.UP,new Vec3(x,y,z));
    }

    // Both the stained surface and its neighbouring occlusion mask must use the same snow shape.
    @Redirect(method="computeMask",at=@At(value="INVOKE",target="Lnet/minecraft/world/level/block/state/BlockState;getCollisionShape(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/phys/shapes/VoxelShape;",remap=false),require=2,expect=2,allow=2)
    private static VoxelShape hz$surface(BlockState state, BlockGetter level, BlockPos pos){
        return SnowSurface.collision(state,level,pos);
    }
}

package dev.fieldmed.mixin;

import dev.fieldmed.SnowItemSurface;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockBehaviour.BlockStateBase;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Apply AFTER the underlying block and any SRM shape cache. No changes to
 * globally cached shapes, living entities, navigation or falling snow blocks.
 */
@Mixin(BlockStateBase.class)
abstract class SnowItemCollisionMixin {
    @Shadow protected abstract BlockState asState();

    @Inject(method="getCollisionShape(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/phys/shapes/CollisionContext;)Lnet/minecraft/world/phys/shapes/VoxelShape;",
            at=@At("RETURN"),cancellable=true)
    private void fieldmed$itemOnSnow(BlockGetter level,BlockPos pos,CollisionContext context,CallbackInfoReturnable<VoxelShape> cir){
        if(context instanceof EntityCollisionContext entity&&entity.getEntity() instanceof ItemEntity
            &&SnowItemSurface.layered(asState())){
            cir.setReturnValue(SnowItemSurface.withSurface(asState(),cir.getReturnValue()));
        }
    }
}

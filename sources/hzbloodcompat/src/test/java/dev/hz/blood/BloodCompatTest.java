package dev.hz.blood;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.core.Direction;

public final class BloodCompatTest {
    public static void main(String[] args){
        SharedConstants.tryDetectVersion(); Bootstrap.bootStrap();
        for(int i=1;i<=8;i++){
            var s=Blocks.SNOW.defaultBlockState().setValue(SnowLayerBlock.LAYERS,i);
            var shape=SnowSurface.collision(s,EmptyBlockGetter.INSTANCE,BlockPos.ZERO);
            if(shape.isEmpty() || Math.abs(shape.max(Direction.Axis.Y)-i/8.0)>1e-8)
                throw new AssertionError("Incorrect snow height at "+i);
        }
        for(var s:new net.minecraft.world.level.block.state.BlockState[]{Blocks.STONE.defaultBlockState(),Blocks.OAK_SLAB.defaultBlockState(),Blocks.AIR.defaultBlockState(),Blocks.WATER.defaultBlockState()}){
            var original=s.getCollisionShape(EmptyBlockGetter.INSTANCE,BlockPos.ZERO);
            if(SnowSurface.surface(s,original)!=original)throw new AssertionError("Unrelated collision changed");
        }
        for(int severity=-1;severity<=4;severity++){
            int clamped=BleedPolicy.clamp(severity);
            if(BleedPolicy.allows(true,clamped)!=(severity>0)||!BleedPolicy.allows(false,clamped))throw new AssertionError("Bleed gating");
        }
        System.out.println("8 real snow collision heights, unrelated shapes and bleeding gate pass.");
    }
}

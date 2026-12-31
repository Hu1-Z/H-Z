package dev.fieldmed;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Actual visual layer heights, shared by item-only collision and flat rendering. */
public final class SnowItemSurface {
    private static final VoxelShape[] FULL_HEIGHT=new VoxelShape[9];
    static{
        FULL_HEIGHT[0]=Shapes.empty();
        for(int i=1;i<=8;i++)FULL_HEIGHT[i]=Shapes.box(0,0,0,1,height(i),1);
    }
    private SnowItemSurface(){}
    public static double height(int layers){return SnowLayerHeight.of(layers);}
    public static boolean layered(BlockState state){
        return state.getBlock() instanceof SnowLayerBlock&&state.hasProperty(SnowLayerBlock.LAYERS);
    }
    public static VoxelShape withSurface(BlockState state,VoxelShape original){
        return layered(state)?Shapes.or(original,FULL_HEIGHT[state.getValue(SnowLayerBlock.LAYERS)]):original;
    }
    /** Only lift the renderer if interpolated feet are actually below the top. */
    public static double visualCorrection(BlockGetter level,BlockPos pos,double interpolatedY){
        double lift=0;
        for(int offset=0;offset<=1;offset++){
            BlockPos p=offset==0?pos:pos.below();
            BlockState state=level.getBlockState(p);
            if(layered(state)){
                double top=p.getY()+height(state.getValue(SnowLayerBlock.LAYERS));
                lift=Math.max(lift,Math.min(1.0,top-interpolatedY));
            }
        }
        return lift;
    }
}

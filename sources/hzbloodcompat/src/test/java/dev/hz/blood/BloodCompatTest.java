package dev.hz.blood;

import net.minecraft.SharedConstants;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class BloodCompatTest {
    private static void height(VoxelShape shape,double expected,String label){
        if(shape.isEmpty() || Math.abs(shape.max(Direction.Axis.Y)-expected)>1e-8)
            throw new AssertionError(label);
    }
    public static void main(String[] args){
        SharedConstants.tryDetectVersion();
        // No game registry in a plain JavaExec: use the same walking collision
        // geometry as snow (n-1)/8 and exercise the actual rendering helper.
        for(int i=1;i<=8;i++){
            VoxelShape original=i==1?Shapes.empty():Shapes.box(0,0,0,1,(i-1)/8.0,1);
            height(SnowSurface.visibleLayer(original,i,true),i/8.0,"snow height "+i);
            VoxelShape fence=Shapes.box(0.375,0,0.375,0.625,1.5,0.625);
            VoxelShape combined=SnowSurface.visibleLayer(fence,i,false);
            height(combined,1.5,"underlying geometry lost at "+i);
            VoxelShape visible=Shapes.box(0,0,0,1,i/8.0,1);
            if(Shapes.joinIsNotEmpty(visible,combined,net.minecraft.world.phys.shapes.BooleanOp.ONLY_FIRST))
                throw new AssertionError("snow surface missing at "+i);
        }
        for(VoxelShape original:new VoxelShape[]{Shapes.block(),Shapes.box(0,0,0,1,0.5,1),Shapes.empty()}){
            if(SnowSurface.visibleLayer(original,0,false)!=original)throw new AssertionError("Unrelated collision changed");
        }
        for(int severity=-1;severity<=4;severity++){
            int clamped=BleedPolicy.clamp(severity);
            if(BleedPolicy.allows(true,clamped)!=(severity>0)||!BleedPolicy.allows(false,clamped))throw new AssertionError("Bleed gating");
        }
        System.out.println("All 8 snow geometries, preserved combined shapes, ordinary shapes and bleeding gate pass.");
    }
}

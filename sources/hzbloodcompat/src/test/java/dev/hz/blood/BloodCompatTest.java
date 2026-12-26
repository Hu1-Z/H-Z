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
        for(int severity=-1;severity<=4;severity++){
            java.util.List<Integer> originalCalls=new java.util.ArrayList<>();
            BleedPolicy.repeatDrip(severity,originalCalls::add);
            int expected=Math.clamp(severity,0,3);
            if(originalCalls.size()!=expected || originalCalls.stream().anyMatch(level->level!=expected))
                throw new AssertionError("FieldMedicine visual drip copies/intensity "+severity);
        }
        // A single ordinary medical tick produces its unchanged 4/5/6 dust baseline per emission.
        int[] counts={0,4,10,18};
        for(int severity=0;severity<=3;severity++){
            int[] particles={0};
            BleedPolicy.repeatDrip(severity,level->particles[0]+=3+level);
            if(particles[0]!=counts[severity])throw new AssertionError("Particle multiplier "+severity);
        }
        System.out.println("All 8 snow geometries, preserved combined shapes, ordinary shapes, bleeding gate and I/II/III drip multipliers pass.");
    }
}

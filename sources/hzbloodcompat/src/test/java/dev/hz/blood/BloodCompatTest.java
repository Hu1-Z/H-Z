package dev.hz.blood;

import net.minecraft.SharedConstants;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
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
        // SRM 12.2.8: slab cap is 10/16, stairs have two independently hit-testable levels.
        VoxelShape slab=Shapes.box(0,0,0,1,0.625,1);
        height(slab,0.625,"snowy slab outline");
        var east=Shapes.box(0.5,0.125,0,1,1.125,1);
        var west=Shapes.box(0,0.125,0,0.5,1.125,1);
        var north=Shapes.box(0,0.125,0,1,1.125,0.5);
        var south=Shapes.box(0,0.125,0.5,1,1.125,1);
        var owner=new BlockPos(-7,60,11);
        VoxelShape[] profiles={east,west,north,south,
                Shapes.or(east,north),Shapes.or(east,south),Shapes.or(west,north),Shapes.or(west,south),
                Shapes.box(.5,.125,0,1,1.125,.5),Shapes.box(.5,.125,.5,1,1.125,1),
                Shapes.box(0,.125,0,.5,1.125,.5),Shapes.box(0,.125,.5,.5,1.125,1)};
        // Bit order: NW, NE, SW, SE. Expected independent of the clip implementation.
        int[] highMasks={0b1010,0b0101,0b0011,0b1100,0b1011,0b1110,0b0111,0b1101,
                0b0010,0b1000,0b0001,0b0100};
        for(int variant=0;variant<profiles.length;variant++){
            VoxelShape stair=Shapes.or(slab,profiles[variant]);
            height(stair,1.125,"snowy stair outline");
            for(int quadrant=0;quadrant<4;quadrant++){
                double x=(quadrant&1)==0?.25:.75, z=(quadrant&2)==0?.25:.75;
                boolean high=(highMasks[variant]&(1<<quadrant))!=0;
                Vec3 exact=new Vec3(owner.getX()+x,owner.getY()+1.125,owner.getZ()+z);
                var actual=stair.clip(exact.add(0,.475,0),exact.add(0,-1.135,0),owner);
                if(actual==null || Math.abs(actual.getLocation().y-owner.getY()-(high?1.125:.625))>1e-8)
                    throw new AssertionError("incorrect visible tread height");
                Vec3 impact=exact.add(0,-0.014,0);
                if(SnowSurface.matchesRaisedTop(stair,owner,impact)!=high)
                    throw new AssertionError("incorrect high/low stair owner selection");
                if(SnowSurface.matchesRaisedTop(stair,owner,exact.add(0,-0.10,0))!=high)
                    throw new AssertionError("incorrect inside-cap hit owner");
                if(SnowSurface.matchesRaisedTop(stair,owner,exact.add(0,0.10,0)))
                    throw new AssertionError("incorrect elevated owner match");
            }
        }
        // A cap that doesn't protrude above its block never steals a stain from the block above.
        if(SnowSurface.matchesRaisedTop(slab,owner,new Vec3(owner.getX()+.5,owner.getY()+1.125,owner.getZ()+.5)))
            throw new AssertionError("slab claimed upper-block hit");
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
        System.out.println("All 8 snow geometries, SRM slab/stair geometry and overhang owner tests, ordinary shapes, bleeding gate and I/II/III drip multipliers pass.");
    }
}

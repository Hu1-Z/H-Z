package dev.hz.undead;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Puddle-only top projection: visible snow is not necessarily the collidable snow.
 * No terrain or player collision changes, and no dependency on the blood mod. */
final class AcidSurface {
    static final double NO_FLOOR=Double.NaN, EPS=.008;
    private static final VoxelShape[] SNOW=new VoxelShape[9];
    static {SNOW[0]=Shapes.empty();for(int i=1;i<=8;i++)SNOW[i]=Shapes.box(0,0,0,1,i/8.0,1);}
    private AcidSurface(){}
    static boolean acceptable(double delta,boolean snow){return Double.isFinite(delta)&&delta>=-.28&&delta<=(snow?.42:.15);}
    static double boundary(double a,double end){return Math.min(end,(Math.floor(a*2+1e-7)+1)/2);}
    private static boolean srm(BlockState s){return BuiltInRegistries.BLOCK.getKey(s.getBlock()).getNamespace().equals("snowrealmagic");}
    private static int layers(BlockState s){
        if(s.getBlock() instanceof SnowLayerBlock&&s.hasProperty(SnowLayerBlock.LAYERS))return s.getValue(SnowLayerBlock.LAYERS);
        if(srm(s))for(var prop:s.getProperties())if(prop instanceof IntegerProperty p&&p.getName().equals("layers"))return Math.clamp(s.getValue(p),0,8);
        return 0;
    }
    /** Reference is the original collision surface, not the rendered snow top.
     * Only snow may lift appreciably; ordinary incompatible terrain cannot be painted. */
    static double top(Level l,double x,double reference,double z){
        BlockPos center=BlockPos.containing(x,reference,z);
        if(!l.hasChunkAt(center))return NO_FLOOR;
        double best=Double.NEGATIVE_INFINITY;
        for(int dy=-1;dy<=1;dy++){
            BlockPos p=center.offset(0,dy,0);
            var state=l.getBlockState(p);
            if(!state.getFluidState().isEmpty())continue;
            int n=layers(state);
            boolean snowyShape=srm(state)&&(BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath().equals("slab")
                    ||BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath().equals("stairs"));
            VoxelShape shape=state.getCollisionShape(l,p);
            if(snowyShape)shape=state.getShape(l,p);
            else if(n>0)shape=state.getBlock() instanceof SnowLayerBlock?SNOW[n]:Shapes.or(shape,SNOW[n]);
            if(shape.isEmpty())continue;
            Vec3 start=new Vec3(x,p.getY()+1.7,z),end=new Vec3(x,p.getY()-.03,z);
            var hit=shape.clip(start,end,p);
            if(hit==null||hit.getDirection()!=Direction.UP)continue;
            double y=hit.getLocation().y;
            // Shallow neighboring snow layers, including the SRM protruding cap.
            // Do not spread onto ordinary full-block steps, walls or an unrelated roof.
            double delta=y-reference;
            if(!acceptable(delta,n>0||snowyShape))continue;
            best=Math.max(best,y);
        }
        if(!Double.isFinite(best))return NO_FLOOR;
        // A higher real solid at this column would otherwise hide the decal; do not draw THROUGH it.
        var box=new net.minecraft.world.phys.AABB(x-.003,best+EPS,z-.003,x+.003,best+.04,z+.003);
        if(l.getBlockCollisions(null,box).iterator().hasNext()||!l.getFluidState(BlockPos.containing(x,best+EPS,z)).isEmpty())return NO_FLOOR;
        return best;
    }
}

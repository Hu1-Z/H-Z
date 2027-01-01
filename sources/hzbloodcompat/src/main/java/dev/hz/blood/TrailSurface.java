package dev.hz.blood;

import java.util.OptionalDouble;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

/** Deposits only on the real visible top, using the existing blood/snow shape policy.
 * A stroke crossing a stair, edge or different surface is shortened or discarded. */
final class TrailSurface {
    private static final double TOLERANCE=.028;
    private static OptionalDouble floor(Level level,double x,double y,double z){
        if(!level.hasChunkAt(BlockPos.containing(x,y,z)))return OptionalDouble.empty();
        Vec3 top=new Vec3(x,y+.67,z),bottom=new Vec3(x,y-.88,z);
        var hit=level.clip(SnowSurface.medicalDripContext(new ClipContext(top,bottom,
                ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,CollisionContext.empty())));
        if(hit.getType()!=HitResult.Type.BLOCK||hit.getDirection()!=Direction.UP)return OptionalDouble.empty();
        Vec3 v=hit.getLocation();
        BlockPos owner=SnowSurface.faceOwner(level,hit.getBlockPos(),Direction.UP,v);
        if(!level.hasChunkAt(owner)||!level.getFluidState(owner).isEmpty()
                ||!level.getFluidState(BlockPos.containing(v.add(0,.01,0))).isEmpty())return OptionalDouble.empty();
        // Confirm that the drawn surface is not below a solid object/player-sized cover.
        if(!Double.isFinite(v.y)||v.y<y-.88||v.y>y+.67)return OptionalDouble.empty();
        return OptionalDouble.of(v.y);
    }
    static boolean connected(Level level,TrailPath.Point a,TrailPath.Point b){
        if(a==null)return false;
        Vec3 from=new Vec3(a.x(),a.y()+.45,a.z()),to=new Vec3(b.x(),b.y()+.45,b.z());
        if(!level.hasChunkAt(BlockPos.containing(from))||!level.hasChunkAt(BlockPos.containing(to))
                ||a.horizontal(b)>TrailPath.MAX_STEP||Math.abs(a.y()-b.y())>TrailPath.MAX_RISE)return false;
        return level.clip(new ClipContext(from,to,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,CollisionContext.empty())).getType()==HitResult.Type.MISS;
    }
    static TrailStore.Mark fit(Level level,TrailPath.Stroke s,long id,long expires){
        var c=s.center();var y=floor(level,c.x(),c.y(),c.z());
        if(y.isEmpty())return null;
        for(float scale:new float[]{1f,.66f,.44f}){
            var m=new TrailStore.Mark(id,c.x(),y.getAsDouble(),c.z(),(float)s.ux(),(float)s.uz(),
                    (float)s.length()*scale,(float)s.width()*Math.max(.7f,scale),s.severity(),expires);
            if(m.valid()&&supported(level,m))return m;
        }
        return null;
    }
    static boolean supported(Level level,TrailStore.Mark m){
        var center=floor(level,m.x(),m.y(),m.z());
        if(center.isEmpty()||Math.abs(center.getAsDouble()-m.y())>TOLERANCE)return false;
        for(int i=0;i<4;i++){
            // Pull in only a numerical epsilon, not a full texture margin.
            double x=m.x()+.999*(m.cornerX(i)-m.x()),z=m.z()+.999*(m.cornerZ(i)-m.z());
            var y=floor(level,x,m.y(),z);
            if(y.isEmpty()||Math.abs(y.getAsDouble()-m.y())>TOLERANCE)return false;
        }
        return true;
    }
    static boolean pixelSupported(Level level,TrailStore.Mark m,TrailPixels.Pixel p){
        var y=floor(level,p.centerX(),m.y(),p.centerZ());
        return y.isPresent()&&Math.abs(y.getAsDouble()-m.y())<=TOLERANCE;
    }
    private TrailSurface(){}
}

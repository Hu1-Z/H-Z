package dev.hz.undead;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Center on BOTH open leaves, then follow collision-checked stair/snow surfaces.
 * No opening doors, teleport, block edits, or shrinking wide mutants. */
final class OpenDoorway {
    record Plan(List<Vec3> steps,boolean duck,Vec3 end){}
    private record Gate(Vec3 center,Vec3 forward,double cost){}
    private static final double STEP=.60;
    private static final double[] FOOT={0,-1,1};
    private OpenDoorway(){}
    private static Direction open(Mob m,BlockPos p){
        var s=m.level().getBlockState(p);
        return s.getBlock() instanceof DoorBlock && s.getValue(DoorBlock.OPEN)
                && s.getValue(DoorBlock.HALF)==DoubleBlockHalf.LOWER?s.getValue(DoorBlock.FACING):null;
    }
    static boolean clear(Mob m,EntityDimensions dims,Vec3 from,Vec3 to){
        var box=dims.makeBoundingBox(from).deflate(.006).expandTowards(to.subtract(from));
        var level=m.level();
        return NightVision.loaded(level,new Vec3(box.minX,0,box.minZ),new Vec3(box.maxX,0,box.maxZ))
                && Sanctuary.clear(level,from,to)&&level.getWorldBorder().isWithinBounds(box)
                &&!level.containsAnyLiquid(box)&&!level.getBlockCollisions(m,box).iterator().hasNext();
    }
    static Vec3 surface(Mob m,EntityDimensions dims,Vec3 from,Vec3 xz){
        double y=Double.NEGATIVE_INFINITY;
        double radius=Math.max(.02,dims.width()/2-.035);
        for(double a:FOOT)for(double b:FOOT){
            Vec3 bottom=new Vec3(xz.x+a*radius,from.y-STEP-.015,xz.z+b*radius);
            Vec3 top=bottom.add(0,2*STEP+.03,0);
            if(!NightVision.loaded(m.level(),top,bottom))return null;
            var hit=m.level().clip(new ClipContext(top,bottom,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,m));
            if(hit.getType()==HitResult.Type.BLOCK)y=Math.max(y,hit.getLocation().y);
        }
        if(!Double.isFinite(y)||Math.abs(y-from.y)>STEP+.006)return null;
        Vec3 dest=new Vec3(xz.x,y,xz.z);
        double h=Math.max(from.y,y);
        Vec3 up=new Vec3(from.x,h,from.z),across=new Vec3(dest.x,h,dest.z);
        if(!clear(m,dims,from,up)||!clear(m,dims,up,across)||!clear(m,dims,across,dest))return null;
        var body=dims.makeBoundingBox(dest).deflate(.025);
        if(!m.level().getBlockCollisions(m,new AABB(body.minX,y-.13,body.minZ,body.maxX,y+.003,body.maxZ)).iterator().hasNext())return null;
        return dest;
    }
    private static Vec3 trace(Mob m,EntityDimensions dims,Vec3 from,Vec3 to,List<Vec3> steps){
        int n=Math.max(1,(int)Math.ceil(from.subtract(to).horizontalDistance()/.23));
        Vec3 prev=from;
        for(int i=1;i<=n;i++){
            Vec3 p=surface(m,dims,prev,from.lerp(to,i/(double)n));
            if(p==null)return null;
            if(p.distanceToSqr(prev)>.0001)steps.add(p);
            prev=p;
        }
        return prev;
    }
    private static void gate(List<Gate> gates,Vec3 center,Vec3 forward,Vec3 here,Vec3 aim){
        double side=here.subtract(center).dot(forward);
        if(Math.abs(side)<.16||Math.abs(side)>4.4)return;
        Vec3 toward=side>0?forward.scale(-1):forward;
        if(aim.subtract(center).dot(toward)<.2)return;
        double cost=here.distanceToSqr(center)+.12*center.distanceToSqr(aim);
        gates.add(new Gate(center,toward,cost));
    }
    static Plan find(Mob m,Vec3 aim,EntityDimensions normal,EntityDimensions reduced){
        Vec3 here=m.position();BlockPos base=BlockPos.containing(here);
        if(!NightVision.loaded(m.level(),here.add(-5,0,-5),here.add(5,0,5)))return null;
        List<Gate> gates=new ArrayList<>();
        // Cheap block-state scan only after a world-wide traversal reservation.
        for(int dx=-3;dx<=3;dx++)for(int dz=-3;dz<=3;dz++)for(int dy=-1;dy<=2;dy++){
            BlockPos p=base.offset(dx,dy,dz);Direction facing=open(m,p);
            if(facing==null)continue;
            Vec3 center=Vec3.atBottomCenterOf(p);
            Vec3 forward=new Vec3(facing.getStepX(),0,facing.getStepZ());
            if(forward.lengthSqr()<.9)continue;
            Vec3 side=new Vec3(-forward.z,0,forward.x);
            // A pair's true center is the seam, not either half's block center.
            Direction adjacent=open(m,p.offset((int)side.x,0,(int)side.z));
            if(adjacent!=null && Math.abs(adjacent.getStepX())==Math.abs(facing.getStepX())
                    && Math.abs(adjacent.getStepZ())==Math.abs(facing.getStepZ()))
                gate(gates,center.add(side.scale(.5)),forward,here,aim);
            // The open leaf still occupies an edge of this cell. A centered
            // swept AABB can touch that leaf or the neighbouring closed leaf.
            // Probe both small offsets and keep only collision-checked routes.
            gate(gates,center,forward,here,aim);
            gate(gates,center.add(side.scale(.09375)),forward,here,aim);
            gate(gates,center.subtract(side.scale(.09375)),forward,here,aim);
        }
        gates.sort(Comparator.comparingDouble(Gate::cost));
        // Limit costly ray/sweep checks even in a dense row of doors.
        for(int i=0;i<Math.min(9,gates.size());i++){
            Gate g=gates.get(i);
            double distance=Math.max(.70,Math.min(3.2,-here.subtract(g.center).dot(g.forward)));
            Vec3 entry=g.center.subtract(g.forward.scale(distance));
            Vec3 end=g.center.add(g.forward.scale(1.05+Math.max(0,normal.width()/2-.45)));
            for(EntityDimensions dims:reduced==null?new EntityDimensions[]{normal}:new EntityDimensions[]{normal,reduced}){
                if(!clear(m,dims,here,here))continue;
                List<Vec3> steps=new ArrayList<>();
                Vec3 aligned=trace(m,dims,here,entry,steps);
                if(aligned==null)continue;
                Vec3 exit=trace(m,dims,aligned,end,steps);
                if(exit!=null && Math.abs(exit.y-g.center.y)<=STEP+.01 && !steps.isEmpty())
                    return new Plan(List.copyOf(steps),dims==reduced,exit);
            }
        }
        return null;
    }
}

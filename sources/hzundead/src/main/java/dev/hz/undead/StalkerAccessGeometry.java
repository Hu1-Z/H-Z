package dev.hz.undead;

import net.minecraft.world.level.ClipContext;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Geometry only: no target acquisition, no chunk loads, no moving through solid blocks. */
final class StalkerAccessGeometry {
    static final Vec3[] DIRECTIONS={new Vec3(1,0,0),new Vec3(-1,0,0),new Vec3(0,0,1),new Vec3(0,0,-1)};
    record Portal(Vec3 entry,Vec3 exit,Vec3 shaft,Vec3 lip,Vec3 inside) {
        Portal(Vec3 entry,Vec3 exit,Vec3 shaft){this(entry,exit,shaft,null,null);}
        boolean roof(){return shaft!=null;}
        boolean raised(){return lip!=null;}
    }
    private static final double[] FOOT={0,-.385,.385};
    private StalkerAccessGeometry(){}
    static boolean clear(NightStalker m,Vec3 a,Vec3 b,boolean low){
        AABB box=(low?NightStalker.LOW.makeBoundingBox(a):m.getDefaultDimensions(Pose.CROUCHING).makeBoundingBox(a))
                .deflate(.006).expandTowards(b.subtract(a));
        var level=m.level();
        return NightVision.loaded(level,new Vec3(box.minX,0,box.minZ),new Vec3(box.maxX,0,box.maxZ))
                && Sanctuary.clear(level,a,b) && level.getWorldBorder().isWithinBounds(box)
                && !level.containsAnyLiquid(box) && !level.getBlockCollisions(m,box).iterator().hasNext();
    }
    static boolean support(NightStalker m,Vec3 p){
        AABB box=NightStalker.LOW.makeBoundingBox(p).deflate(.025);
        return m.level().getBlockCollisions(m,new AABB(box.minX,p.y-.18,box.minZ,box.maxX,p.y+.002,box.maxZ)).iterator().hasNext();
    }
    private static Vec3 hitSurface(NightStalker m,double x,double z,double top,double bottom){
        Vec3 a=new Vec3(x,top,z),b=new Vec3(x,bottom,z);
        if(!NightVision.loaded(m.level(),a,b))return null;
        var hit=m.level().clip(new ClipContext(a,b,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,m));
        if(hit.getType()!=HitResult.Type.BLOCK)return null;
        return new Vec3(x,hit.getLocation().y,z);
    }
    static Vec3 surface(NightStalker m,double x,double z,double top,double bottom){
        Vec3 p=hitSurface(m,x,z,top,bottom);
        return p!=null&&support(m,p)?p:null;
    }
    private static Vec3 footprint(NightStalker m,Vec3 q){
        double highest=Double.NEGATIVE_INFINITY;
        for(double dx:FOOT)for(double dz:FOOT){
            Vec3 hit=hitSurface(m,q.x+dx,q.z+dz,q.y+.16,q.y-.19);
            if(hit!=null)highest=Math.max(highest,hit.y);
        }
        if(!Double.isFinite(highest))return null;
        Vec3 p=new Vec3(q.x,highest,q.z);return support(m,p)?p:null;
    }
    /** Check a supported corridor, including a shallow snow step. */
    static boolean walk(NightStalker m,Vec3 a,Vec3 b,boolean low){
        int n=Math.max(1,(int)Math.ceil(a.distanceTo(b)/.25));
        Vec3 prev=a;
        for(int i=1;i<=n;i++){
            Vec3 q=a.lerp(b,(double)i/n);
            Vec3 p=footprint(m,q);
            if(p==null || Math.abs(p.y-prev.y)>.16)return false;
            double h=Math.max(prev.y,p.y);
            Vec3 up=new Vec3(prev.x,h,prev.z),to=new Vec3(p.x,h,p.z);
            if(!clear(m,prev,up,low)||!clear(m,up,to,low)||!clear(m,to,p,low))return false;
            prev=p;
        }
        return true;
    }
    static Vec3 mouth(NightStalker m,Vec3 at){
        Vec3 floor=surface(m,at.x,at.z,at.y+.38,at.y-.38);
        return floor!=null&&clear(m,floor,floor,true)&&!clear(m,floor,floor,false)?floor:null;
    }
    static Portal ground(NightStalker m,Vec3 floor,Vec3 dir){
        Vec3 a=floor.subtract(dir),entry=surface(m,a.x,a.z,floor.y+.16,floor.y-.16);
        if(entry==null||!clear(m,entry,entry,false))return null;
        for(int n=1;n<=4;n++){
            Vec3 at=floor.add(dir.scale(n)),exit=surface(m,at.x,at.z,floor.y+.16,floor.y-.16);
            if(exit==null||!walk(m,entry,exit,true))return null;
            if(clear(m,exit,exit,false))return new Portal(entry,exit,null);
        }
        return null;
    }
    /** A window sill, not a jump target: climb outside the wall, then crawl across
     * the aperture and land on a checked interior floor (possibly lower). */
    static Portal raised(NightStalker m,Vec3 floor,Vec3 dir){
        Vec3 outside=floor.subtract(dir);
        Vec3 lip=new Vec3(outside.x,floor.y,outside.z);
        Vec3 entry=surface(m,outside.x,outside.z,floor.y-.65,floor.y-3.5);
        if(entry==null||floor.y-entry.y<.65||!clear(m,entry,entry,false)
                ||!clear(m,entry,lip,true)||!clear(m,lip,floor,true))return null;
        // A lintel above the aperture distinguishes a window from an open roof.
        if(clear(m,floor,floor.add(0,2.1,0),true))return null;
        // The entire ascent must have a wall within arm's reach.
        for(double y=entry.y;y<lip.y-.06;y+=.31){
            if(!wallContact(m,new Vec3(entry.x,y,entry.z),dir))return null;
        }
        Vec3 prev=floor;
        for(int n=1;n<=4;n++){
            Vec3 inside=floor.add(dir.scale(n));
            if(!clear(m,prev,inside,true))return null;
            Vec3 exit=surface(m,inside.x,inside.z,inside.y+.03,inside.y-2.6);
            if(exit==null||!clear(m,inside,exit,true))return null;
            if(clear(m,exit,exit,false))return new Portal(entry,exit,null,lip,inside);
            // Do not hover over an unsupported longer tunnel.
            if(Math.abs(exit.y-inside.y)>.16||!walk(m,prev,inside,true))return null;
            prev=inside;
        }
        return null;
    }
    static boolean wallContact(NightStalker m,Vec3 at,Vec3 dir){
        var box=NightStalker.LOW.makeBoundingBox(at).deflate(.008);
        // Include hands just below the feet at the final centimetres of a sill.
        return m.level().getBlockCollisions(m,box.move(dir.scale(.27)).move(0,-.045,0)).iterator().hasNext();
    }
    static boolean ordinaryClimb(NightStalker m,Vec3 target){
        Vec3 here=m.position(),delta=target.subtract(here).multiply(1,0,1);
        double height=target.y-here.y;
        if(height<1.1||height>10||delta.lengthSqr()<.04||delta.lengthSqr()>16)return false;
        Vec3 dir=delta.normalize();
        // Only prefer climbing at an actual wall, and only if the tall body can
        // move up without hitting an eave. Keep the existing overhang jump.
        if(!NightVision.loaded(m.level(),here,target)||!Sanctuary.clear(m.level(),here,target))return false;
        var body=Traversal.body(m,here);
        var feet=new AABB(body.minX,here.y+.12,body.minZ,body.maxX,here.y+.65,body.maxZ);
        if(!m.level().getBlockCollisions(m,feet.move(dir.scale(.35))).iterator().hasNext())return false;
        if(!Traversal.clear(m,here,here.add(0,height+.05,0)))return false;
        for(double y=.3;y<height-.4;y+=.5){
            if(!m.level().getBlockCollisions(m,feet.move(dir.scale(.35)).move(0,y,0)).iterator().hasNext())return false;
        }
        return true;
    }
    /** Find a genuine shaft in a roof, with an adjacent supported launch/approach tile. */
    static Portal roof(NightStalker m,Vec3 column,Vec3 target){
        Vec3 floor=surface(m,column.x,column.z,target.y+1.4,target.y-1.6);
        if(floor==null || floor.distanceToSqr(target)>25 || !clear(m,floor,floor,false))return null;
        Vec3[] rims=new Vec3[4];
        int count=0;
        for(int i=0;i<4;i++){
            Vec3 at=floor.add(DIRECTIONS[i]);
            Vec3 rim=surface(m,at.x,at.z,floor.y+8,floor.y+2.15);
            if(rim!=null && rim.y-floor.y<=7 && clear(m,rim,rim,false)){rims[i]=rim;count++;}
        }
        if(count<2)return null; // Avoid treating an ordinary cliff edge as a roof opening.
        Portal best=null;double cost=Double.MAX_VALUE;
        for(Vec3 rim:rims){
            if(rim==null)continue;
            boolean second=false;
            for(Vec3 other:rims)if(other!=null&&other!=rim&&Math.abs(other.y-rim.y)<=1.25)second=true;
            if(!second)continue;
            Vec3 shaft=new Vec3(floor.x,rim.y,floor.z);
            if(!clear(m,rim,shaft,true)||!clear(m,shaft,floor,true))continue;
            double d=m.position().distanceToSqr(rim)+.6*floor.distanceToSqr(target);
            if(d<cost){best=new Portal(rim,floor,shaft);cost=d;}
        }
        return best;
    }
}

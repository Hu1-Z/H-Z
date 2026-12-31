package dev.hz.undead;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

final class Traversal {
    private Traversal(){}
    static AABB body(Mob m,Vec3 at){return m.getBoundingBox().move(at.subtract(m.position())).deflate(.012);}
    static boolean clear(Mob m,Vec3 from,Vec3 to){
        var l=m.level();
        AABB box=body(m,from).expandTowards(to.subtract(from));
        return NightVision.loaded(l,new Vec3(box.minX,0,box.minZ),new Vec3(box.maxX,0,box.maxZ))
                && Sanctuary.clear(l,from,to) && l.getWorldBorder().isWithinBounds(box)
                && !l.getBlockCollisions(m,box).iterator().hasNext() && !l.containsAnyLiquid(box);
    }
    static boolean support(Mob m,Vec3 at){
        var box=body(m,at);
        var floor=new AABB(box.minX,at.y-.14,box.minZ,box.maxX,at.y+.004,box.maxZ);
        return m.level().getBlockCollisions(m,floor).iterator().hasNext();
    }
    static boolean groundedWalk(Mob m,Vec3 from,Vec3 to){
        int n=Math.max(1,(int)Math.ceil(from.distanceTo(to)/.35));Vec3 prev=from;
        for(int i=1;i<=n;i++){
            Vec3 p=from.lerp(to,i/(double)n);
            if(!clear(m,prev,p)||!support(m,p))return false;
            prev=p;
        }return true;
    }
}

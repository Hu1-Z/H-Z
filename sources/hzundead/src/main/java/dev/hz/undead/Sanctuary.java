package dev.hz.undead;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/** SAFE is a full-height exclusion boundary. Hearth protection remains spawn-only. */
final class Sanctuary {
    static boolean inside(Level level, BlockPos pos){
        return level instanceof ServerLevel l && l.dimension().equals(Level.OVERWORLD) && RegionData.get(l).safeAt(pos);
    }
    static boolean inside(Entity e){return inside(e.level(),e.blockPosition());}
    static boolean clear(Level level,Vec3 a,Vec3 b){
        return !(level instanceof ServerLevel l) || !l.dimension().equals(Level.OVERWORLD) || !RegionData.get(l).safeCrossing(a,b);
    }

    static void damage(LivingIncomingDamageEvent event){
        var victim=event.getEntity();
        var source=event.getSource().getEntity();
        var direct=event.getSource().getDirectEntity();
        if((source!=null && source.getType().is(Undead.INFECTED) && (inside(victim)||inside(source)||!clear(victim.level(),source.position(),victim.position())))
                || (direct!=null && direct.getType().is(Undead.INFECTED) && (inside(victim)||inside(direct)||!clear(victim.level(),direct.position(),victim.position()))))
            event.setCanceled(true);
    }

    static boolean enforce(ServerLevel l,NightThreat.Brain b){
        var mob=b.mob;
        Vec3 current=mob.position();
        Vec3 last=b.outside;
        if(!inside(mob) && (last==null || clear(l,last,current))){
            b.outside=current;
            if(mob.getTarget()!=null && inside(mob.getTarget())){
                mob.setTarget(null);b.clear();mob.getNavigation().stop();
            }
            if(b.memory!=null && inside(l,BlockPos.containing(b.memory)))b.clear();
            return true;
        }
        // Do not drop loot or refund spawn credits for residents stranded by a changed region.
        if(last==null || inside(l,BlockPos.containing(last)) || !NightVision.loaded(l,current,last)
                || !l.noCollision(mob,mob.getBoundingBox().move(last.subtract(current)))){
            Clinch.interrupt(mob);mob.discard();return false;
        }
        Clinch.interrupt(mob);
        mob.setTarget(null);b.clear();mob.getNavigation().stop();
        mob.setPos(last.x,last.y,last.z);
        mob.setDeltaMovement(Vec3.ZERO);mob.hasImpulse=true;
        b.siegeRetry=l.getGameTime()+40;
        return false;
    }
}

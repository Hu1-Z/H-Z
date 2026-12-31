package dev.hz.undead;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Emits a normal game explosion (including entity damage and the vanilla packet), but
 * does not remove vanilla terrain. Raid equipment separately accounts for structures. */
final class RaidExplosion {
    private static final ThreadLocal<Boolean> ACTIVE=ThreadLocal.withInitial(()->false);
    static boolean manualStructures(){return ACTIVE.get();}
    static int structureMultiplier(net.minecraft.world.level.Explosion explosion){
        var direct=explosion.getDirectSourceEntity();
        if(direct==null)return 1;
        var id=net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(direct.getType());
        return id.getNamespace().equals("lrtactical")&&(id.getPath().equals("explode_grenade")||id.getPath().equals("sticky_grenade_entity"))?2:1;
    }
    static void detonate(ServerLevel level, Entity source, Vec3 pos, float power){
        boolean previous=ACTIVE.get();
        ACTIVE.set(true);
        try {level.explode(source,pos.x,pos.y,pos.z,power,Level.ExplosionInteraction.NONE);}
        finally {if(previous)ACTIVE.set(true);else ACTIVE.remove();}
    }
}

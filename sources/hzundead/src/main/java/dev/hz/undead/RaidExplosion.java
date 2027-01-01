package dev.hz.undead;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import java.util.UUID;

/** Raid game effects and damage are server-owned. Structure damage is accounted once. */
public final class RaidExplosion {
    private static final ThreadLocal<Boolean> ACTIVE=ThreadLocal.withInitial(()->false);
    static final ResourceKey<DamageType> HEAVY_CLOSE=ResourceKey.create(Registries.DAMAGE_TYPE,ResourceLocation.fromNamespaceAndPath("hzundead","raid_bomb_close"));
    public static boolean manualStructures(){return ACTIVE.get();}
    static boolean lrGrenade(Entity entity){
        if(entity==null)return false;
        var id=BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
        return id.getNamespace().equals("lrtactical")&&(id.getPath().equals("explode_grenade")||id.getPath().equals("sticky_grenade_entity"));
    }
    static boolean lrFrag(Entity entity){return lrFragDamage(entity)>0;}
    static int lrFragDamage(Entity entity){
        if(entity==null)return 0;
        var id=BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
        if(!id.getNamespace().equals("lrtactical")||!id.getPath().equals("explode_grenade"))return 0;
        // The pinned LR projectile exposes getItem(); its IThrowable ID lives in
        // CUSTOM_DATA. Avoid a hard runtime dependency on an optional mod.
        try{
            Object value=entity.getClass().getMethod("getItem").invoke(entity);
            if(value instanceof net.minecraft.world.item.ItemStack stack){
                var data=stack.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA);
                return data==null?0:FortificationRules.lrFragDamage(data.copyTag().getString("ThrowableId"));
            }
        }catch(ReflectiveOperationException|LinkageError ignored){}
        return 0;
    }
    static int structureMultiplier(Explosion explosion){return lrGrenade(explosion.getDirectSourceEntity())?2:1;}
    static void livingDamage(LivingIncomingDamageEvent e){
        if(e.getEntity().level() instanceof ServerLevel&&e.getSource().is(DamageTypeTags.IS_EXPLOSION)&&lrFrag(e.getSource().getDirectEntity()))
            e.setAmount(e.getAmount()*FortificationRules.LR_LIVING_MULTIPLIER);
    }
    static void detonate(ServerLevel level, Entity source, Vec3 pos, float power){
        boolean previous=ACTIVE.get();
        ACTIVE.set(true);
        try {level.explode(source,pos.x,pos.y,pos.z,power,Level.ExplosionInteraction.NONE);}
        finally {if(previous)ACTIVE.set(true);else ACTIVE.remove();}
        RaidEffects.burst(level,pos,power);
    }
    static void heavy(ServerLevel l,Vec3 center,UUID actor){
        // A dedicated game damage type avoids converting the close-range hit into a
        // small localized wound. The normal blast still affects all other entities.
        final double close=3.0;
        var type=l.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(HEAVY_CLOSE);
        var attacker=l.getServer().getPlayerList().getPlayer(actor);
        var source=new DamageSource(type,null,attacker);
        Vec3 origin=center.add(0,.15,0);
        for(var p:l.getEntitiesOfClass(net.minecraft.server.level.ServerPlayer.class,new AABB(origin,origin).inflate(close),Raids::participant)){
            if(p.distanceToSqr(origin)>close*close)continue;
            var hit=l.clip(new ClipContext(origin,p.position().add(0,p.getBbHeight()*.5,0),ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p));
            if(hit.getType()==HitResult.Type.MISS)p.hurt(source,100f);
        }
        detonate(l,null,center,5f);
    }
}

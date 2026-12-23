package dev.hz.undead;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.MobSpawnEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

@Mod("hzundead")
public final class Undead {
    static final TagKey<EntityType<?>> INFECTED=TagKey.create(Registries.ENTITY_TYPE,ResourceLocation.fromNamespaceAndPath("hzundead","infected"));
    static final TagKey<EntityType<?>> ELITE=TagKey.create(Registries.ENTITY_TYPE,ResourceLocation.fromNamespaceAndPath("hzundead","elite"));
    public Undead() {
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST,this::spawn);
        NeoForge.EVENT_BUS.addListener(RegionCommands::register);
        NeoForge.EVENT_BUS.addListener((ServerStoppedEvent e)->RegionCommands.clear());
    }
    private static void deny(MobSpawnEvent.PositionCheck e) { e.setResult(MobSpawnEvent.PositionCheck.Result.FAIL); }
    private void spawn(MobSpawnEvent.PositionCheck e) {
        if(e.getResult()==MobSpawnEvent.PositionCheck.Result.FAIL || e.getSpawnType()!=MobSpawnType.NATURAL) return;
        ServerLevel level=e.getLevel().getLevel();
        if(!level.dimension().equals(Level.OVERWORLD))return;
        Mob mob=e.getEntity();
        if(mob.getType().getCategory()!=MobCategory.MONSTER)return;
        if(!mob.getType().is(INFECTED)){deny(e);return;}
        BlockPos pos=mob.blockPosition();
        RegionData.Region region=RegionData.get(level).at(pos);
        Preset preset=region==null?Preset.FOREST:region.preset();
        int cap=region==null?preset.density:region.density();
        if(cap<=0){deny(e);return;}
        boolean elite=mob.getType().is(ELITE);
        if(elite && (preset.eliteChance==0 || level.random.nextInt(100)>=preset.eliteChance)){deny(e);return;}
        long time=Math.floorMod(level.getDayTime(),24000L);
        if((time<12000 || time>=23000) && level.random.nextInt(5)!=0){deny(e);return;}
        for(ServerPlayer p:level.players()){
            if(!p.isAlive() || p.isSpectator() || p.isCreative())continue;
            if(p.distanceToSqr(mob)<32.0*32.0){deny(e);return;}
        }
        // Count only nearby loaded entities. No world scan, no forced chunk loads.
        AABB bounds=new AABB(pos).inflate(64,64,64);
        int weighted=0, elites=0;
        for(Mob other:level.getEntitiesOfClass(Mob.class,bounds,m->m.isAlive() && m.getType().is(INFECTED))){
            if(other.getType().is(ELITE)){weighted+=3;elites++;}else weighted++;
            if(weighted+(elite?3:1)>cap || (elite && elites>=1)){deny(e);return;}
        }
        // Never force success: keep Minecraft's placement and obstruction checks.
        if(weighted+(elite?3:1)>cap)deny(e);
    }
}

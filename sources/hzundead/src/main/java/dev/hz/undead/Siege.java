package dev.hz.undead;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.neoforged.neoforge.event.EventHooks;

/** Temporary cracks are shared by all attackers. No new persistent terrain damage format. */
final class Siege {
    static final TagKey<Block> PROTECTED=TagKey.create(Registries.BLOCK,ResourceLocation.fromNamespaceAndPath("hzundead","siege_protected"));
    private record Damage(BlockState state,int id,int points,long expires){}
    private final Map<BlockPos,Damage> cracks=new HashMap<>();
    private long tick=Long.MIN_VALUE;
    private int probes,traversals,roofs,hits,breaks,nextId=-1000;
    long totalHits,totalBreaks,totalTraversals,deniedTraversals,deniedGrief,deniedHook;
    private void reset(long now){
        if(tick!=now){tick=now;probes=traversals=roofs=hits=breaks=0;}
    }
    boolean probe(long now){reset(now);if(probes>=SiegeRules.MAX_PROBES)return false;probes++;return true;}
    boolean traverse(long now){reset(now);if(traversals>=2){deniedTraversals++;return false;}traversals++;totalTraversals++;return true;}
    boolean roof(long now){reset(now);if(roofs>=1)return false;roofs++;return true;}
    int active(){return cracks.size();}
    static BlockPos canonical(ServerLevel l,BlockPos pos){
        var state=l.getBlockState(pos);
        return state.getBlock() instanceof DoorBlock && state.getValue(DoorBlock.HALF)==DoubleBlockHalf.UPPER?pos.below():pos;
    }
    private static int hardness(BlockState state){
        if(state.is(PROTECTED))return 0;
        if(state.getBlock() instanceof DoorBlock && state.is(BlockTags.WOODEN_DOORS)
                && !state.getValue(DoorBlock.OPEN) && state.getValue(DoorBlock.HALF)==DoubleBlockHalf.LOWER)return SiegeRules.DOOR;
        var id=BuiltInRegistries.BLOCK.getKey(state.getBlock());
        return SiegeRules.glass(id.getNamespace(),id.getPath()) ? SiegeRules.GLASS:0;
    }
    static String denial(ServerLevel l,BlockPos pos){
        if(!l.hasChunkAt(pos)||!l.getWorldBorder().isWithinBounds(pos))return "unloaded/border";
        var state=l.getBlockState(pos);
        if(hardness(state)==0)return "not permitted wooden door/glass";
        if(!RegionData.get(l).siegeAt(pos))return "region siege=false / SAFE";
        if(HearthData.get(l).claimAt(pos)!=null)return "hearth claim";
        if(l.getBlockEntity(pos)!=null)return "block entity";
        if(state.getBlock() instanceof DoorBlock){
            BlockPos top=pos.above();
            var up=l.getBlockState(top);
            if(!up.is(state.getBlock())||up.getValue(DoorBlock.HALF)!=DoubleBlockHalf.UPPER||up.is(PROTECTED)||up.getValue(DoorBlock.OPEN))
                return "door halves mismatch/open/protected";
            if(!RegionData.get(l).siegeAt(top)||HearthData.get(l).claimAt(top)!=null||l.getBlockEntity(top)!=null)
                return "upper half protected";
        }
        return null;
    }
    static boolean permitted(ServerLevel l,BlockPos pos){return denial(l,pos)==null;}
    boolean hit(ServerLevel l,Mob mob,BlockPos pos,int amount,long now){
        reset(now);
        if(hits>=SiegeRules.MAX_HITS || !mob.isAlive() || Sanctuary.inside(mob)
                || !permitted(l,pos))return false;
        if(!EventHooks.canEntityGrief(l,mob)){deniedGrief++;return false;}
        BlockState state=l.getBlockState(pos);
        if(!state.canEntityDestroy(l,pos,mob) || !EventHooks.onEntityDestroyBlock(mob,pos,state)){
            deniedHook++;erase(l,pos);return false;
        }
        if(state.getBlock() instanceof DoorBlock){
            var above=pos.above();var upper=l.getBlockState(above);
            if(!upper.canEntityDestroy(l,above,mob)||!EventHooks.onEntityDestroyBlock(mob,above,upper)){
                deniedHook++;erase(l,pos);return false;
            }
        }
        int limit=hardness(state);
        Damage prior=cracks.get(pos);
        if(prior!=null && (prior.state!=state || now>=prior.expires)){erase(l,pos);prior=null;}
        if(prior==null && cracks.size()>=SiegeRules.MAX_ACTIVE)return false;
        int points=(prior==null?0:prior.points)+amount;
        if(points>=limit && breaks>=SiegeRules.MAX_BREAKS)return false;
        int id=prior==null?nextId--:prior.id;
        hits++;totalHits++;
        var sound=state.getSoundType();
        l.playSound(null,pos,sound.getHitSound(),SoundSource.HOSTILE,.8f,.9f+mob.getRandom().nextFloat()*.2f);
        if(points>=limit){
            l.destroyBlockProgress(id,pos,-1);
            cracks.remove(pos);
            breaks++;
            // Vanilla removes the matching other half of a wooden door.
            if(l.destroyBlock(pos,false,mob))totalBreaks++;
        }else{
            cracks.put(pos,new Damage(state,id,points,now+SiegeRules.EXPIRE));
            l.destroyBlockProgress(id,pos,SiegeRules.stage(points,limit));
        }
        return true;
    }
    private void erase(ServerLevel l,BlockPos pos){
        Damage old=cracks.remove(pos);if(old!=null)l.destroyBlockProgress(old.id,pos,-1);
    }
    void tick(ServerLevel l,long now){
        for(var it=cracks.entrySet().iterator();it.hasNext();){
            var e=it.next();
            if(now>=e.getValue().expires || !permitted(l,e.getKey()) || l.getBlockState(e.getKey())!=e.getValue().state){
                l.destroyBlockProgress(e.getValue().id,e.getKey(),-1);it.remove();
            }
        }
    }
}

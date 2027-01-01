package dev.hz.undead;

import java.util.*;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

final class ProtectionBlocks {
    private static final DeferredRegister.Blocks BLOCKS=DeferredRegister.createBlocks("hzundead");
    static final IntegerProperty CRACKS=IntegerProperty.create("damage",0,9);
    static final List<Supplier<Fortification>> TIERS=List.of(block("fortified_wood",0,Blocks.OAK_PLANKS),block("fortified_stone",1,Blocks.COBBLESTONE),
        block("fortified_brick",2,Blocks.BRICKS),block("fortified_concrete",3,Blocks.BLACK_CONCRETE),block("fortified_iron",4,Blocks.IRON_BLOCK));
    private static Supplier<Fortification> block(String id,int tier,Block appearance){
        return BLOCKS.register(id,()->new Fortification(tier,BlockBehaviour.Properties.ofFullCopy(appearance)
            .strength(-1,3600000).noLootTable().pushReaction(PushReaction.BLOCK)));
    }
    static class Fortification extends Block {
        final int tier;
        Fortification(int tier,Properties p){super(p);this.tier=tier;registerDefaultState(stateDefinition.any().setValue(CRACKS,0));}
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> builder){builder.add(CRACKS);}
        @Override protected void onRemove(BlockState old,Level level,BlockPos pos,BlockState next,boolean moving){
            if(level instanceof ServerLevel l&&!(next.getBlock() instanceof Fortification))ProtectionLedger.get(l).remove(pos);
            super.onRemove(old,level,pos,next,moving);
        }
    }
    static int tier(BlockState state){return state.getBlock() instanceof Fortification f?f.tier:-1;}
    static void register(IEventBus bus){
        BLOCKS.register(bus);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST,ProtectionBlocks::explosion);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGH,RaidExplosion::livingDamage);
        NeoForge.EVENT_BUS.addListener(BuildZones::place);
        NeoForge.EVENT_BUS.addListener(BuildZones::breaking);
        NeoForge.EVENT_BUS.addListener(BuildZones::piston);
        if(net.neoforged.fml.ModList.get().isLoaded("tacz"))Tacz.connect();
    }
    static boolean hasStructures(ServerLevel l,BlockPos hearth){
        for(BlockPos p:ProtectionLedger.get(l).nearby(hearth,HearthMath.HORIZONTAL))
            if(Raids.inside(hearth,p))return true;
        return false;
    }
    static boolean install(ServerLevel l,BlockPos p,int newTier){
        if(!l.setBlock(p,TIERS.get(newTier).get().defaultBlockState(),3))return false;
        ProtectionLedger.get(l).setHealth(p,newTier,FortificationRules.hp(newTier));return true;
    }
    static void damage(ServerLevel l,BlockPos p,int base){
        if(base<=0||!l.hasChunkAt(p))return;
        BlockState s=l.getBlockState(p);int level=tier(s);if(level<0)return;
        var ledger=ProtectionLedger.get(l);var data=HearthData.get(l);BlockPos claim=data.claimAt(p);
        adjust(l,p,-FortificationRules.impact(base,claim!=null&&data.building(claim)),true);
    }
    static void upkeep(ServerLevel l,BlockPos hearth,int delta){
        for(BlockPos p:ProtectionLedger.get(l).nearby(hearth,HearthMath.HORIZONTAL))
            if(Raids.inside(hearth,p)&&l.hasChunkAt(p))adjust(l,p,delta,false);
    }
    private static void adjust(ServerLevel l,BlockPos p,int delta,boolean notify){
        BlockState s=l.getBlockState(p);int level=tier(s);var ledger=ProtectionLedger.get(l);
        if(level<0){ledger.remove(p);return;}
        var data=HearthData.get(l);BlockPos claim=data.claimAt(p);
        int previous=ledger.health(p,level),hp=Math.min(FortificationRules.hp(level),previous+delta);
        if(hp==previous)return;
        if(hp<=0){
            if(!l.removeBlock(p,false))return;
            ledger.remove(p);l.levelEvent(2001,p,Block.getId(s));
            // Ownership is in SavedData; the hearth chunk need not be loaded.
            UUID owner=claim==null?null:data.owner(claim);
            if(notify&&owner!=null){
                var defender=l.getServer().getPlayerList().getPlayer(owner);
                if(defender!=null){
                    String message="Тревога: на вашей базе уничтожен защитный блок ("
                        +p.getX()+", "+p.getY()+", "+p.getZ()+")!";
                    defender.sendSystemMessage(net.minecraft.network.chat.Component.literal(message).withStyle(net.minecraft.ChatFormatting.RED));
                    Hearths.tell(defender,message);
                }
            }
        }
        else {ledger.setHealth(p,level,hp);l.setBlock(p,s.setValue(CRACKS,FortificationRules.cracks(hp,level)),3);}
    }
    private static boolean exposed(ServerLevel l,Vec3 center,BlockPos p){
        Vec3 dest=Vec3.atCenterOf(p);
        // Trace from a nearby air point when the burst originated inside its attachment block.
        var hit=l.clip(new ClipContext(center,dest,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,net.minecraft.world.phys.shapes.CollisionContext.empty()));
        return hit.getType()==HitResult.Type.MISS||hit.getBlockPos().equals(p);
    }
    private static void blast(ServerLevel l,Vec3 center,float radius,boolean charge,UUID attacker,int multiplier){
        if(!Hearths.overworld(l)||!Float.isFinite(radius)||radius<=0)return;
        int range=(int)Math.ceil(Math.min(16,Math.max(1.0,radius*1.5*multiplier)));
        var blocks=ProtectionLedger.get(l).nearby(BlockPos.containing(center),range);
        Map<BlockPos,Integer> hits=new HashMap<>();
        for(BlockPos p:blocks){
            if(!l.hasChunkAt(p))continue;
            if(tier(l.getBlockState(p))<0){ProtectionLedger.get(l).remove(p);continue;}
            double d=Vec3.atCenterOf(p).distanceTo(center);
            int points=charge?(int)Math.round(FortificationRules.CHARGE*Math.max(0,1-d/range)):FortificationRules.blast(radius,d,multiplier);
            if(points>0&&(charge||exposed(l,center,p)))hits.put(p,points);
        }
        hits.forEach((p,points)->{RaidCharges.registerRaid(l,HearthData.get(l).claimAt(p),attacker);damage(l,p,points);});
    }
    static void chargeBlast(ServerLevel l,Vec3 center){blast(l,center,4,true,null,1);}
    private static void explosion(ExplosionEvent.Detonate e){
        if(!(e.getLevel() instanceof ServerLevel l))return;
        e.getAffectedBlocks().removeIf(p->tier(l.getBlockState(p))>=0);
        if(!RaidExplosion.manualStructures()){
            var explosion=e.getExplosion();var source=explosion.getIndirectSourceEntity();
            UUID attacker=source instanceof net.minecraft.server.level.ServerPlayer p?p.getUUID():null;
            if(RaidExplosion.lrGrenade(explosion.getDirectSourceEntity())){
                RaidPropNetwork.burst(l,explosion.center(),explosion.radius());
                if(RaidExplosion.lrFrag(explosion.getDirectSourceEntity())){
                    fragBlast(l,explosion.center(),attacker);
                    return;
                }
            }
            blast(l,explosion.center(),explosion.radius(),false,attacker,RaidExplosion.structureMultiplier(explosion));
        }
    }
    private static void fragBlast(ServerLevel l,Vec3 center,UUID attacker){
        if(!Hearths.overworld(l))return;
        BlockPos first=new BlockPos(FortificationRules.fragMin(center.x),FortificationRules.fragMin(center.y),FortificationRules.fragMin(center.z));
        Set<BlockPos> claims=new HashSet<>(),bags=new HashSet<>();
        for(BlockPos b:BlockPos.betweenClosed(first,first.offset(1,1,1))){
            if(!l.hasChunkAt(b))continue;
            if(tier(l.getBlockState(b))>=0){
                BlockPos claim=HearthData.get(l).claimAt(b);
                if(claim!=null&&claims.add(claim))RaidCharges.registerRaid(l,claim,attacker);
                damage(l,b,FortificationRules.FRAG_GRENADE);
            }
            RaidBags.Bag bag=RaidBags.get(l).at(b);
            if(bag!=null&&bags.add(bag.head()))RaidBags.damage(l,bag.head(),FortificationRules.FRAG_GRENADE);
        }
    }
    private static final class Tacz{
        static void connect(){NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST,Tacz::hit);}
        private static void hit(com.tacz.guns.api.event.server.AmmoHitBlockEvent e){
            if(e.isCanceled()||!(e.getLevel() instanceof ServerLevel l)||tier(e.getState())<0)return;
            var index=com.tacz.guns.api.TimelessAPI.getCommonGunIndex(e.getAmmo().getGunId());
            if(index.isPresent()&&"mg".equals(index.get().getType())){
                if(e.getAmmo().getOwner() instanceof net.minecraft.server.level.ServerPlayer p)RaidCharges.registerRaid(l,HearthData.get(l).claimAt(e.getHitResult().getBlockPos()),p.getUUID());
                damage(l,e.getHitResult().getBlockPos(),FortificationRules.MACHINE_GUN);
            }
        }
    }
}

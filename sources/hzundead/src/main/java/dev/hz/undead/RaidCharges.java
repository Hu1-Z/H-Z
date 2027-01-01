package dev.hz.undead;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

/** Server-owned fictional raid game objects. Setup is transient; installed countdowns persist. */
final class RaidCharges extends SavedData {
    private static final Factory<RaidCharges> FACTORY=new Factory<>(RaidCharges::new,RaidCharges::load,null);
    private final Map<BlockPos,Planted> planted=new HashMap<>();
    private static final Map<UUID,Setup> SETUP=new HashMap<>();
    record Planted(RaidEquipmentRules.Charge type,BlockPos pos,Direction face,Vec3 offset,long due,UUID actor,int revision){}
    private record Setup(ServerPlayer p,ItemStack stack,RaidEquipmentRules.Charge type,BlockPos pos,
                         BlockState state,BlockPos claim,UUID claimId,UUID owner,Direction face,Vec3 offset,int revision,long start){}
    static RaidCharges get(ServerLevel l){return l.getDataStorage().computeIfAbsent(FACTORY,"hzundead_raid_charges");}
    static boolean busy(UUID player){return SETUP.containsKey(player);}
    static boolean busy(SecurityEntity lock){
        return lock.getLevel() instanceof ServerLevel l&&(get(l).planted.containsKey(lock.getBlockPos())||
            SETUP.values().stream().anyMatch(s->s.pos.equals(lock.getBlockPos())));
    }
    static void clear(){SETUP.clear();}
    static boolean start(ServerPlayer p,ItemStack stack,RaidEquipmentRules.Charge type,BlockHitResult hit){
        ServerLevel l=p.serverLevel();
        if(!Hearths.overworld(l)||!p.isAlive()||p.isRemoved()||p.isSpectator()||p.getMainHandItem()!=stack||Raids.busy(p.getUUID())||Hearths.isCapturing(p.getUUID()))return false;
        BlockPos target=hit.getBlockPos();
        SecurityEntity lock=SecurityBlock.lockAt(l,target);
        if(type==RaidEquipmentRules.Charge.C4){
            if(lock!=null){
                if(Raids.busy(lock)||!lock.validNear(p))return false;
                target=lock.getBlockPos();
            }else if(l.getBlockState(target).isAir())return false;
        }else{
            // The broad raid object is placed on a free floor cell, not inside a block.
            if(hit.getDirection()!=Direction.UP)return false;
            target=target.above();lock=null;
            if(!l.getBlockState(target).isAir()||!l.getBlockState(target.below()).isFaceSturdy(l,target.below(),Direction.UP))return false;
        }
        if(!l.hasChunkAt(target)||l.isOutsideBuildHeight(target)||!l.getWorldBorder().isWithinBounds(target)
            ||p.getEyePosition().distanceToSqr(hit.getLocation())>25||get(l).planted.containsKey(target)
            ||SETUP.values().stream().anyMatch(s->s.pos.equals(type==RaidEquipmentRules.Charge.HEAVY?hit.getBlockPos().above():lockTarget(l,hit.getBlockPos()))))return false;
        if(!Raids.near(p,target,lock!=null&&lock.kind().tall,3.5))return false;
        var data=HearthData.get(l);
        BlockPos claim=lock!=null?lock.raidHearth():data.claimAt(target);
        UUID owner=data.owner(claim);
        Vec3 offset=type==RaidEquipmentRules.Charge.HEAVY?new Vec3(.5,0,.5):hit.getLocation().subtract(Vec3.atLowerCornerOf(target));
        Setup s=new Setup(p,stack,type,target.immutable(),l.getBlockState(target),claim,data.identity(claim),owner,
            type==RaidEquipmentRules.Charge.HEAVY?Direction.UP:hit.getDirection(),offset,lock==null?-1:lock.revision(),l.getGameTime());
        SETUP.put(p.getUUID(),s);
        visual(s,0);
        if(claim!=null)registerRaid(l,claim,p.getUUID());
        Hearths.tell(p,"Установка: "+type.setupTicks/20+" сек.");
        return true;
    }
    private static BlockPos lockTarget(ServerLevel l,BlockPos pos){
        SecurityEntity lock=SecurityBlock.lockAt(l,pos);return lock==null?pos:lock.getBlockPos();
    }
    static void registerRaid(ServerLevel l,BlockPos claim,UUID attacker){
        if(claim==null||attacker==null)return;
        UUID owner=HearthData.get(l).owner(claim);
        if(owner==null||owner.equals(attacker)||HZTeams.sameTeam(l.getServer(),owner,attacker))return;
        HearthEntity h=Raids.hearth(l,claim);
        if(h!=null&&h.defenders().contains(attacker))return;
        Set<UUID> defenders=h!=null?h.defenders():new HashSet<>(HZTeams.members(l.getServer(),owner));defenders.add(owner);
        Set<UUID> attackers=new HashSet<>(HZTeams.members(l.getServer(),attacker));attackers.add(attacker);
        var data=HearthData.get(l);boolean newRaid=!data.raidActive(claim,l.getGameTime());
        data.registerOffensiveRaid(claim,l.getGameTime(),defenders,attackers);
        if(newRaid&&h!=null)Raids.notifyDefenders(l,h,"Тревога: начался рейд на вашу базу!");

    }
    private static void visual(Setup s,int age){
        RaidVisualNetwork.send(s.p,s.pos,s.type==RaidEquipmentRules.Charge.C4?(byte)2:(byte)4,age,s.type.setupTicks,s.face,s.offset);
    }
    static void cancel(ServerPlayer p){
        Setup s=SETUP.remove(p.getUUID());
        if(s!=null){
            RaidVisualNetwork.send(p,s.pos,s.type==RaidEquipmentRules.Charge.HEAVY?(byte)5:RaidVisualNetwork.STOP,0,36,s.face,s.offset);
            Hearths.tell(p,"Установка прервана.");
        }
    }
    private static boolean valid(ServerLevel l,Setup s){
        ServerPlayer p=s.p;
        if(!p.isAlive()||p.isRemoved()||p.isSpectator()||p.level()!=l||p.getMainHandItem()!=s.stack||s.stack.isEmpty()||!l.hasChunkAt(s.pos))return false;
        if(!Raids.near(p,s.pos,s.revision>=0,3.5)||!Objects.equals(s.owner,HearthData.get(l).owner(s.claim))||
           !Objects.equals(s.claimId,HearthData.get(l).identity(s.claim)))return false;
        if(s.revision>=0){
            SecurityEntity lock=SecurityBlock.lockAt(l,s.pos);
            return lock!=null&&lock.revision()==s.revision&&lock.validNear(p);
        }
        return s.type==RaidEquipmentRules.Charge.HEAVY?l.getBlockState(s.pos).isAir()&&l.getBlockState(s.pos.below()).isFaceSturdy(l,s.pos.below(),Direction.UP):
            l.getBlockState(s.pos).getBlock()==s.state.getBlock();
    }
    static void pendingVisuals(ServerPlayer viewer,List<RaidPropNetwork.Prop> visible,long now){
        for(Setup s:SETUP.values()){
            if(visible.size()>=128)break;
            if(s.type==RaidEquipmentRules.Charge.HEAVY&&s.p!=viewer&&s.p.level()==viewer.level()&&now-s.start>=24&&
                viewer.distanceToSqr(Vec3.atCenterOf(s.pos))<=64*64)
                visible.add(new RaidPropNetwork.Prop(4,s.pos,s.face,s.offset,-1));
        }
    }
    static void tick(ServerLevel l,long now){
        RaidCharges data=get(l);
        for(Setup s:List.copyOf(SETUP.values())){
            if(!valid(l,s)){cancel(s.p);continue;}
            long age=now-s.start;
            if(age>=s.type.setupTicks){
                SETUP.remove(s.p.getUUID());
                if(data.planted.containsKey(s.pos)){RaidVisualNetwork.send(s.p,s.pos,RaidVisualNetwork.STOP,0,0,s.face,s.offset);continue;}
                data.planted.put(s.pos,new Planted(s.type,s.pos,s.face,s.offset,now+s.type.fuseTicks,s.p.getUUID(),s.revision));
                data.setDirty();if(!s.p.isCreative())s.stack.shrink(1);s.p.getInventory().setChanged();
                RaidVisualNetwork.send(s.p,s.pos,RaidVisualNetwork.STOP,0,0,s.face,s.offset);
                Hearths.tell(s.p,"Установлено. Таймер: "+s.type.fuseTicks/20+" сек.");
            }else {
                if(age%10==0)visual(s,(int)age);
                // Discrete keypad clicks during placement, emitted by the server for nearby players.
                if(age%5==0)l.playSound(null,s.pos,SoundEvents.STONE_BUTTON_CLICK_ON,SoundSource.BLOCKS,.8f,1.3f);
            }
        }
        for(Planted p:List.copyOf(data.planted.values())){
            if(!l.hasChunkAt(p.pos))continue;
            if(now<p.due){
                long remaining=p.due-now;
                if(remaining%20==0||remaining<=40&&remaining%5==0)
                    l.playSound(null,p.pos,SoundEvents.NOTE_BLOCK_PLING.value(),SoundSource.BLOCKS,2.4f,1.8f);
                continue;
            }
            // Do not skip the edge of a blast if one adjoining chunk is unloaded.
            int r=p.type.cubeSide/2;
            for(int cx=(p.pos.getX()-r)>>4;cx<=(p.pos.getX()+r)>>4;cx++)
                for(int cz=(p.pos.getZ()-r)>>4;cz<=(p.pos.getZ()+r)>>4;cz++)l.getChunk(cx,cz);
            data.planted.remove(p.pos);data.setDirty();
            detonate(l,p);
        }
        if(now%10==0)RaidPropNetwork.sync(l,data.planted.values(),now);
    }
    private static void detonate(ServerLevel l,Planted p){
        Vec3 center=Vec3.atLowerCornerOf(p.pos).add(p.offset);
        int radius=p.type.cubeSide/2;
        int damage=p.type==RaidEquipmentRules.Charge.C4?FortificationRules.CHARGE:450;
        Set<BlockPos> locks=new HashSet<>(),bags=new HashSet<>(),claims=new HashSet<>();
        for(BlockPos b:BlockPos.betweenClosed(p.pos.offset(-radius,-radius,-radius),p.pos.offset(radius,radius,radius))){
            if(ProtectionBlocks.tier(l.getBlockState(b))>=0||SecurityBlock.lockAt(l,b)!=null){
                BlockPos claim=HearthData.get(l).claimAt(b);if(claim!=null&&claims.add(claim))registerRaid(l,claim,p.actor);
            }
            if(ProtectionBlocks.tier(l.getBlockState(b))>=0)ProtectionBlocks.damage(l,b,damage);
            RaidBags.Bag bag=RaidBags.get(l).at(b);if(bag!=null&&bags.add(bag.head()))RaidBags.damage(l,bag.head(),damage);
            SecurityEntity lock=SecurityBlock.lockAt(l,b);
            if(lock!=null&&locks.add(lock.getBlockPos())&&(lock.kind()==SecurityBlock.Kind.DOOR||
                lock.getBlockPos().equals(p.pos)&&lock.revision()==p.revision))lock.raidBlast(l);
        }
        if(p.type==RaidEquipmentRules.Charge.HEAVY)RaidExplosion.heavy(l,center,p.actor);
        else RaidExplosion.detonate(l,null,center,3f);
    }
    static RaidCharges load(CompoundTag root,HolderLookup.Provider lookup){
        RaidCharges data=new RaidCharges();ListTag list=root.getList("charges",Tag.TAG_COMPOUND);
        for(int i=0;i<list.size();i++){
            CompoundTag n=list.getCompound(i);int kind=n.getInt("kind");
            if(kind<0||kind>=RaidEquipmentRules.Charge.values().length||!n.hasUUID("actor"))continue;
            BlockPos pos=BlockPos.of(n.getLong("pos"));
            Vec3 offset=new Vec3(n.getDouble("x"),n.getDouble("y"),n.getDouble("z"));
            if(!Double.isFinite(offset.x)||!Double.isFinite(offset.y)||!Double.isFinite(offset.z))continue;
            data.planted.put(pos,new Planted(RaidEquipmentRules.Charge.values()[kind],pos,Direction.from3DDataValue(n.getInt("face")),offset,n.getLong("due"),n.getUUID("actor"),n.getInt("revision")));
        }
        return data;
    }
    @Override public CompoundTag save(CompoundTag root,HolderLookup.Provider lookup){
        ListTag list=new ListTag();
        for(Planted p:planted.values()){
            CompoundTag n=new CompoundTag();n.putInt("kind",p.type.ordinal());n.putLong("pos",p.pos.asLong());n.putInt("face",p.face.get3DDataValue());
            n.putDouble("x",p.offset.x);n.putDouble("y",p.offset.y);n.putDouble("z",p.offset.z);n.putLong("due",p.due);n.putUUID("actor",p.actor);n.putInt("revision",p.revision);list.add(n);
        }
        root.put("charges",list);return root;
    }
}

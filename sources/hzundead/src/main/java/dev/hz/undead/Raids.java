package dev.hz.undead;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult;

/** Active interactions only; no scans of unloaded chunks, locks or inventories. */
final class Raids {
    private static final Map<UUID,Breach> ACTIVE=new HashMap<>();
    private record Breach(ServerPlayer player,SecurityEntity lock,ItemStack stack,RaidRules.Tool tool,
                          BlockPos hearth,UUID owner,UUID identity,UUID team,boolean reclaim,int revision,long start,Direction face,Vec3 offset){}
    static boolean busy(UUID id){return ACTIVE.containsKey(id)||RaidCharges.busy(id);}
    static boolean busy(SecurityEntity lock){return RaidCharges.busy(lock)||ACTIVE.values().stream().anyMatch(b->b.lock==lock);}
    private static final Map<UUID,net.minecraft.server.level.ServerBossEvent> HUD=new HashMap<>();
    static void clear(){ACTIVE.clear();HUD.values().forEach(net.minecraft.server.level.ServerBossEvent::removeAllPlayers);HUD.clear();}
    private static void hud(ServerLevel l,long now){
        if(now%20!=0)return;
        var data=HearthData.get(l);
        Set<UUID> active=new HashSet<>();
        for(ServerPlayer p:l.players()){
            long left=Math.max(data.raidRemaining(p.getUUID(),now),data.ownedRaidRemaining(p.getUUID(),now));
            BlockPos claim=data.claimAt(p.blockPosition());
            if(claim!=null)left=Math.max(left,data.raidRemainingAt(claim,now));
            if(left<=0)continue;
            active.add(p.getUUID());
            var bar=HUD.computeIfAbsent(p.getUUID(),id->new net.minecraft.server.level.ServerBossEvent(
                net.minecraft.network.chat.Component.literal("РЕЙД"),net.minecraft.world.BossEvent.BossBarColor.RED,net.minecraft.world.BossEvent.BossBarOverlay.PROGRESS));
            int sec=(int)((left+19)/20);
            bar.setName(net.minecraft.network.chat.Component.literal(String.format(java.util.Locale.ROOT,"РЕЙД %d:%02d",sec/60,sec%60)));
            bar.setProgress(Math.clamp((float)left/RaidRules.WINDOW,0,1));bar.addPlayer(p);
        }
        for(var it=HUD.entrySet().iterator();it.hasNext();){var e=it.next();if(!active.contains(e.getKey())){e.getValue().removeAllPlayers();it.remove();}}
    }
    private static void visual(Breach b,byte state,int age){
        RaidVisualNetwork.send(b.player,b.lock.getBlockPos(),state,age,b.tool.ticks(b.lock.slots()),b.face,b.offset);
    }
    static void cancel(ServerPlayer p,String reason){
        Breach b=ACTIVE.remove(p.getUUID());
        if(b!=null){visual(b,RaidVisualNetwork.STOP,0);Hearths.tell(p,reason);}
    }
    static boolean participant(ServerPlayer p){return p.isAlive()&&!p.isRemoved()&&!p.isCreative()&&!p.isSpectator();}
    static boolean inside(BlockPos hearth,BlockPos pos){
        return HearthMath.covers(pos.getX()-hearth.getX(),pos.getY()-hearth.getY(),pos.getZ()-hearth.getZ());
    }
    static HearthEntity hearth(ServerLevel l,BlockPos pos){
        return pos!=null&&l.hasChunkAt(pos)&&l.getBlockEntity(pos) instanceof HearthEntity h?h:null;
    }
    static UUID team(ServerPlayer p){return HZTeams.teamId(p.serverLevel().getServer(),p.getUUID());}
    static boolean eligible(ServerLevel l,HearthEntity h,ServerPlayer p,UUID team){
        return participant(p)&&p.level()==l&&h!=null&&h.owner()!=null&&inside(h.getBlockPos(),p.blockPosition())
            &&Objects.equals(team,team(p))&&!h.defenders().contains(p.getUUID());
    }
    static void activity(ServerLevel l,HearthEntity h,ServerPlayer attacker){
        if(h==null)return;
        Set<UUID> attackers=new HashSet<>(HZTeams.members(l.getServer(),attacker.getUUID()));attackers.add(attacker.getUUID());
        HearthData.get(l).registerOffensiveRaid(h.getBlockPos(),l.getGameTime(),h.defenders(),attackers);
    }
    static boolean near(ServerPlayer p,BlockPos pos,boolean tall,double limit){
        if(!p.isAlive()||p.isRemoved()||p.isSpectator())return false;
        ServerLevel l=p.serverLevel();
        for(int i=0;i<=(tall?1:0);i++){
            BlockPos part=pos.above(i);
            Vec3 center=Vec3.atCenterOf(part);
            if(p.getEyePosition().distanceToSqr(center)>limit*limit||!l.hasChunkAt(part))continue;
            var hit=l.clip(new ClipContext(p.getEyePosition(),center,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p));
            if(hit.getType()==HitResult.Type.MISS||hit.getBlockPos().equals(pos)||tall&&hit.getBlockPos().equals(pos.above()))return true;
        }
        return false;
    }
    static RaidRules.Tool tool(ItemStack s){
        if(s.is(UndeadItems.LOCKPICK.get()))return RaidRules.Tool.PICKS;
        if(s.is(UndeadItems.DECODER.get()))return RaidRules.Tool.DECODER;
        
        return null;
    }
    static void signal(ServerLevel l,BlockPos pos){
        l.playSound(null,pos,SoundEvents.BELL_BLOCK,SoundSource.BLOCKS,6.0F,0.65F);
    }
    static void notifyDefenders(ServerLevel l,HearthEntity h,String message){
        if(h==null)return;
        for(UUID defender:h.defenders()){
            ServerPlayer p=l.getServer().getPlayerList().getPlayer(defender);
            if(p!=null){p.sendSystemMessage(net.minecraft.network.chat.Component.literal(message).withStyle(net.minecraft.ChatFormatting.RED));Hearths.tell(p,message);p.playNotifySound(SoundEvents.BELL_BLOCK,SoundSource.BLOCKS,1.0F,0.65F);}
        }
    }
    static void start(ServerPlayer p,SecurityEntity lock,ItemStack stack,RaidRules.Tool tool,BlockHitResult hit){
        if(!participant(p)){Hearths.tell(p,"Взлом доступен только живому игроку в выживании.");return;}
        if(tool==null){Hearths.tell(p,"Нужен инструмент взлома.");return;}
        if(!lock.validNear(p)){Hearths.tell(p,"Замок недоступен или повреждена его структура.");return;}
        if(!near(p,lock.getBlockPos(),lock.kind().tall,2.5)){Hearths.tell(p,"Подойдите ближе к замку (до 2,5 блока, без препятствий).");return;}
        if(!lock.breachable(p)){Hearths.tell(p,"Замок уже взломан либо принадлежит вам.");return;}
        ServerLevel l=p.serverLevel();HearthData data=HearthData.get(l);
        BlockPos claim=lock.raidHearth();HearthEntity h=hearth(l,claim);UUID team=team(p);boolean reclaim=lock.reclaimable(p);
        if(claim!=null&&!reclaim&&!eligible(l,h,p,team)){
            Hearths.tell(p,"Взлом недоступен: чужая территория недоступна или замок принадлежит вашей стороне.");return;
        }
        if(busy(p.getUUID())||busy(lock)||Hearths.isCapturing(p.getUUID())){
            Hearths.tell(p,"Уже выполняется взлом или захват.");return;
        }
        Vec3 offset=hit.getLocation().subtract(Vec3.atLowerCornerOf(lock.getBlockPos()));
        offset=new Vec3(Math.clamp(offset.x,0,1),Math.clamp(offset.y,0,lock.kind().tall?2:1),Math.clamp(offset.z,0,1));
        Breach b=new Breach(p,lock,stack,tool,claim,claim==null?null:data.owner(claim),
            claim==null?null:data.identity(claim),team,reclaim,lock.revision(),l.getGameTime(),hit.getDirection(),offset);
        ACTIVE.put(p.getUUID(),b);
        visual(b,RaidVisualNetwork.code(tool),0);
        if(claim!=null&&!reclaim)activity(l,h,p);
        signal(l,lock.getBlockPos());
        if(!reclaim)notifyDefenders(l,h,"Тревога: "+p.getGameProfile().getName()+" начал взлом "+(lock.kind()==SecurityBlock.Kind.DOOR?"стальной двери":"сейфа")+" ("+tool.ticks(lock.slots())/20+" сек.)!");
        Hearths.tell(p,"Взлом начат: "+tool.ticks(lock.slots())/20+" сек. Не отходите и не меняйте предмет.");
    }
    private static boolean valid(ServerLevel l,Breach b){
        ServerPlayer p=b.player;SecurityEntity lock=b.lock;
        if(p.level()!=l||!participant(p)||!lock.validNear(p)||!near(p,lock.getBlockPos(),lock.kind().tall,2.5)||
            p.getMainHandItem()!=b.stack||b.stack.isEmpty()||tool(b.stack)!=b.tool||lock.revision()!=b.revision||!lock.breachable(p)||
            !Objects.equals(b.team,team(p))||!Objects.equals(b.hearth,lock.raidHearth()))return false;
        if(b.hearth==null)return true;
        HearthData data=HearthData.get(l);
        return Objects.equals(b.owner,data.owner(b.hearth))&&Objects.equals(b.identity,data.identity(b.hearth))&&
            (b.reclaim?lock.reclaimable(p):eligible(l,hearth(l,b.hearth),p,b.team));
    }
    static void tick(ServerLevel l,long now){
        HearthData.get(l).expireRaids(now);
        for(var it=ACTIVE.values().iterator();it.hasNext();){
            Breach b=it.next();
            if(!valid(l,b)){it.remove();visual(b,RaidVisualNetwork.STOP,0);Hearths.tell(b.player,"Взлом прерван.");continue;}
            long elapsed=now-b.start;int duration=b.tool.ticks(b.lock.slots());
            if(elapsed>=duration){
                it.remove();
                if(!b.lock.finishBreach(b.player,b.tool)){visual(b,RaidVisualNetwork.STOP,0);Hearths.tell(b.player,"Взлом не удался.");continue;}
                visual(b,b.tool==RaidRules.Tool.CHARGE?RaidVisualNetwork.COMPLETE:RaidVisualNetwork.STOP,duration);
                if(b.tool==RaidRules.Tool.CHARGE){
                    b.stack.shrink(1);
                    l.playSound(null,b.lock.getBlockPos(),SoundEvents.GENERIC_EXPLODE.value(),SoundSource.BLOCKS,4,0.8F);
                    ProtectionBlocks.chargeBlast(l,Vec3.atLowerCornerOf(b.lock.getBlockPos()).add(b.offset));
                    l.sendParticles(net.minecraft.core.particles.ParticleTypes.EXPLOSION_EMITTER,b.lock.getBlockPos().getX()+b.offset.x,b.lock.getBlockPos().getY()+b.offset.y,b.lock.getBlockPos().getZ()+b.offset.z,1,0,0,0,0);
                    l.sendParticles(net.minecraft.core.particles.ParticleTypes.LARGE_SMOKE,b.lock.getBlockPos().getX()+b.offset.x,b.lock.getBlockPos().getY()+b.offset.y,b.lock.getBlockPos().getZ()+b.offset.z,28,.5,.5,.5,.04);
                    if(!b.reclaim)notifyDefenders(l,hearth(l,b.hearth),"Тревога: взрыв замка на вашей базе!");
                }else b.stack.hurtAndBreak(1,b.player,EquipmentSlot.MAINHAND);
                Hearths.tell(b.player,"Замок взломан.");
                if(!b.reclaim)notifyDefenders(l,hearth(l,b.hearth),"Тревога: "+(b.lock.kind()==SecurityBlock.Kind.DOOR?"дверь взломана!":"сейф взломан!"));
            }else {
                if(elapsed%10==0)visual(b,RaidVisualNetwork.code(b.tool),(int)elapsed);
                if(elapsed%20!=0)continue;
                if(b.hearth!=null&&!b.reclaim)HearthData.get(l).touchRaid(b.hearth,now);
                Hearths.tell(b.player,"Взлом: "+(duration-elapsed+19)/20+" сек.");
                if(elapsed%60==0)signal(l,b.lock.getBlockPos());
            }
        }
        hud(l,now);
    }
}

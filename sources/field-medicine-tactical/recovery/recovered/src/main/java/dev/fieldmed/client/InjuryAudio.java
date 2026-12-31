package dev.fieldmed.client;

import dev.fieldmed.BodyPart;
import dev.fieldmed.FieldMedicine;
import dev.fieldmed.StaminaSync;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import java.lang.ref.WeakReference;
import java.util.Arrays;

/** Local-only status audio. One prioritized symptom voice plus independent heartbeat, bounded recurrence, no work on render. */
@EventBusSubscriber(modid="fieldmed",value=Dist.CLIENT)
public final class InjuryAudio {
    private InjuryAudio(){}
    private static final int HEAD=5,CHEST=4,LIMB=3,ENERGY=1;
    private static final BodyPart[] PARTS={BodyPart.HEAD,BodyPart.CHEST,BodyPart.LEFT_ARM,BodyPart.RIGHT_ARM,BodyPart.LEFT_LEG,BodyPart.RIGHT_LEG};
    private static final int[] previous=new int[6];
    private static WeakReference<LocalPlayer> owner=new WeakReference<>(null);
    private static Object world;
    private static long clock,nextHead,nextChest,nextLimb,nextBlood,nextEnergy,painUntil;
    private static boolean haveHealth,haveEnergy,lowEnergy,emptyEnergy,lowBlood;
    private static SimpleSoundInstance playing,heartbeat;
    private static int priority;
    private static long end;
    private static void stop(Minecraft mc){
        if(playing!=null)mc.getSoundManager().stop(playing);
        playing=null;priority=0;end=0;
    }
    private static void stopHeartbeat(Minecraft mc){
        if(heartbeat!=null)mc.getSoundManager().stop(heartbeat);
        heartbeat=null;
    }
    private static void heartbeat(Minecraft mc){
        if(!lowBlood){stopHeartbeat(mc);return;}
        if(clock>=nextBlood){
            stopHeartbeat(mc);
            heartbeat=SimpleSoundInstance.forUI(SoundEvent.createVariableRangeEvent(FieldMedicine.id("survival.heartbeat")),1f,.96f);
            mc.getSoundManager().play(heartbeat);
            nextBlood=clock+105;
        }
    }
    private static void reset(Minecraft mc,LocalPlayer p){
        stop(mc);stopHeartbeat(mc);owner=new WeakReference<>(p);world=mc.level;
        clock=0;nextHead=nextChest=nextLimb=nextBlood=nextEnergy=0;painUntil=0;
        haveHealth=haveEnergy=lowEnergy=emptyEnergy=lowBlood=false;
        Arrays.fill(previous,0);
    }
    private static boolean play(Minecraft mc,String name,int rank,float volume,float pitch,int ticks){
        if(playing!=null&&clock<end&&rank<=priority)return false;
        stop(mc);
        playing=SimpleSoundInstance.forUI(SoundEvent.createVariableRangeEvent(FieldMedicine.id("survival."+name)),pitch,volume);
        mc.getSoundManager().play(playing);
        priority=rank;end=clock+ticks;return true;
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        Minecraft mc=Minecraft.getInstance();
        LocalPlayer p=mc.player;
        if(owner.get()!=p||world!=mc.level)reset(mc,p);
        if(p==null||mc.level==null||!p.isAlive()||p.isCreative()||p.isSpectator()){
            if(haveHealth||haveEnergy||playing!=null||heartbeat!=null)reset(mc,p);
            return;
        }
        if(mc.isPaused())return;
        ++clock;
        if(playing!=null&&clock>=end)stop(mc);
        CompoundTag status=FieldMedicineClient.condition();
        boolean valid=status.contains("blood",99)&&status.contains("HEAD_grade",99);
        int head=0,chest=0;boolean greyLeg=false;
        if(valid){
            for(int i=0;i<PARTS.length;i++){
                int grade=Math.clamp(status.getByte(PARTS[i].name()+"_grade"),0,3);
                if(haveHealth&&grade>previous[i]){
                    if(i==0&&grade>=2)nextHead=clock;
                    if(i==1&&grade>=2)nextChest=clock;
                    if(i>=2&&grade==3)painUntil=clock+70;
                }
                previous[i]=grade;
            }
            head=previous[0];chest=previous[1];greyLeg=previous[4]==3||previous[5]==3;
            boolean severeBlood=status.getInt("blood")<=1000;
            if(severeBlood&&!lowBlood)nextBlood=clock;
            lowBlood=severeBlood;haveHealth=true;
        }else{haveHealth=false;lowBlood=false;}
        heartbeat(mc);
        if(StaminaSync.consumeGreyHit(p))painUntil=clock+70;
        boolean energyReady=StaminaSync.ready(p);
        if(energyReady){
            float stamina=StaminaSync.fraction(p);
            boolean low=stamina<=.20f,empty=stamina<=0f;
            if((low&&!lowEnergy)||(empty&&!emptyEnergy))nextEnergy=clock;
            lowEnergy=low;emptyEnergy=empty;haveEnergy=true;
        }else{haveEnergy=false;lowEnergy=emptyEnergy=false;}
        if((priority==HEAD&&head<2)||(priority==CHEST&&chest<2)||(priority==ENERGY&&!lowEnergy))stop(mc);
        boolean relief=status.getBoolean("concussionImmune");
        if(relief){painUntil=0;if(priority==HEAD||priority==LIMB)stop(mc);}
        if(!relief&&head>=2&&clock>=nextHead&&play(mc,"head_ring",HEAD,head==3?.94f:.76f,1f,100)){
            nextHead=clock+(head==3?220:300);return;
        }
        if(chest>=2&&clock>=nextChest&&play(mc,chest==3?"chest_critical":"chest_strain",CHEST,.97f,1f,chest==3?24:76)){
            nextChest=clock+(chest==3?150:200);return;
        }
        boolean moving=p.getDeltaMovement().horizontalDistanceSqr()>.002||mc.options.keySprint.isDown();
        if(!relief&&(clock<=painUntil||greyLeg&&moving)&&clock>=nextLimb&&play(mc,"limb_pain",LIMB,.97f,1f,19)){
            painUntil=0;nextLimb=clock+100;return;
        }
        if(haveEnergy&&lowEnergy&&clock>=nextEnergy&&play(mc,emptyEnergy?"exhaustion":"stamina_breath",ENERGY,.98f,1f,100))
            nextEnergy=clock+(emptyEnergy?150:220);
    }
}



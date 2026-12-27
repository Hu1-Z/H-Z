package dev.hz.undead;

import java.util.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.Level;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import static dev.hz.undead.CrowdRules.*;

/** Server authority. A hold is an alternative to one melee hit, never an extra attack.
 * Pressure is sampled per player, not per infected; no new paths, saved state or forced poses. */
public final class CrowdCombat {
    private static final ResourceLocation PRESSURE=id("crowd_pressure"), HANDS=id("crowd_grip_hands"), LEGS_LOCK=id("crowd_grip_legs");
    private static ResourceLocation id(String path){return ResourceLocation.fromNamespaceAndPath("hzundead",path);}
    private static final Map<ServerPlayer,State> players=new IdentityHashMap<>();
    private static final Map<Mob,Hold> holders=new IdentityHashMap<>();
    private static final Map<Mob,Long> retry=new WeakHashMap<>();
    private static final class State {
        final ServerPlayer p;
        final List<Hold> grips=new ArrayList<>(MAX_HOLDS);
        int contacts,sectors;
        double pressure,effort,slow=-1,handPenalty=-1,jumpPenalty=-1;
        long groupStart,grace,lastPress=Long.MIN_VALUE/2;
        boolean shift;
        byte pose=RELEASE_VICTIM;
        State(ServerPlayer p){this.p=p;shift=p.isShiftKeyDown();}
        boolean legs(){return grips.stream().anyMatch(h->h.pose==LEGS);}
    }
    private static final class Hold {
        final Mob mob;
        final State state;
        final long start;
        final byte pose;
        float damage;
        Hold(Mob mob,State state,long now,byte pose){this.mob=mob;this.state=state;this.start=now;this.pose=pose;}
    }
    private CrowdCombat(){}
    static boolean holding(Mob m){return holders.containsKey(m);}
    private static boolean vanilla(Mob m){
        return m instanceof Zombie && BuiltInRegistries.ENTITY_TYPE.getKey(m.getType()).getNamespace().equals("minecraft");
    }
    private static boolean canGrip(Mob m){
        if(vanilla(m))return true;
        var role=EliteCombat.role(m);
        // The split model has jaws rather than arm joints, and the elite specials are kept separate.
        return role==EliteRules.Mutant.CRAWLER||role==EliteRules.Mutant.BLISTER||role==EliteRules.Mutant.ROTTEN;
    }
    private static double weight(Mob mob){
        if(mob instanceof NightStalker)return 1;
        var role=EliteCombat.role(mob);
        if(role==null)return 1;
        return switch(role){
            case BLISTER -> 1.2; case ROTTEN -> 1.3; case SPLIT -> 1.5;
            case BRUTE -> 3;case MUTANT_BRUTE -> 4;default -> 1;
        };
    }
    private static boolean eligible(ServerPlayer p){
        return NightVision.eligible(p)&&p.level().dimension().equals(Level.OVERWORLD)&&p.level().getDifficulty()!=Difficulty.PEACEFUL
                &&!p.isRemoved()&&!p.isPassenger()&&!p.isSleeping()&&!p.isFallFlying()&&!p.isInWaterOrBubble();
    }
    private static boolean nearby(Mob m,ServerPlayer p){
        return NightVision.applicable(m)&&m.getTarget()==p&&m.level()==p.level()&&m.canAttack(p)
                &&!m.isPassenger()&&!m.isInWaterOrBubble()
                &&Math.abs(m.getY()-p.getY())<=.95
                &&m.distanceToSqr(p)<=Math.pow(1.70+m.getBbWidth()*.5,2)
                &&m.getBoundingBox().maxY>p.getBoundingBox().minY+.15
                &&p.getBoundingBox().maxY>m.getBoundingBox().minY+.15;
    }
    private static boolean contact(Mob m,ServerPlayer p){
        if(!nearby(m,p)||Sanctuary.inside(m)||!NightVision.loaded(m.level(),m.position(),p.position())
                ||!Sanctuary.clear(m.level(),m.position(),p.position()))return false;
        // Collision trace (not visual cover) prevents hands reaching through glass, closed doors or solid walls.
        Vec3 from=m.position().add(0,m.getBbHeight()*.6,0),to=p.position().add(0,p.getBbHeight()*.55,0);
        return m.level().clip(new ClipContext(from,to,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,m)).getType()==HitResult.Type.MISS;
    }
    private static boolean reach(Mob m,ServerPlayer p){
        return contact(m,p)&&m.onGround()&&p.onGround()&&p.getForcedPose()==null
                &&m.isWithinMeleeAttackRange(p)&&m.distanceToSqr(p)<=Math.pow(1.15+Math.max(0,m.getBbWidth()-.6)*.5,2)
                &&m.getSensing().hasLineOfSight(p);
    }
    static void install(Mob mob){
        if(!canGrip(mob))return;
        if(mob.goalSelector.getAvailableGoals().stream().noneMatch(g->g.getGoal() instanceof HoldGoal))
            mob.goalSelector.addGoal(0,new HoldGoal(mob));
    }
    private static final class HoldGoal extends Goal{
        final Mob mob;
        HoldGoal(Mob mob){this.mob=mob;setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK,Flag.JUMP));}
        @Override public boolean canUse(){return holding(mob);}
        @Override public boolean canContinueToUse(){return holding(mob);}
        @Override public boolean requiresUpdateEveryTick(){return true;}
        @Override public void tick(){
            Hold h=holders.get(mob);if(h==null)return;
            mob.getNavigation().stop();
            mob.getLookControl().setLookAt(h.state.p,45,35);
        }
    }
    /** Called only by the actual vanilla Mob melee entry; elite attacks call tryGrab before their clip. */
    public static boolean interceptVanilla(Mob mob,Entity target){
        if(!vanilla(mob)||mob.level().isClientSide)return false;
        return holding(mob)||target instanceof ServerPlayer p&&tryGrab(mob,p);
    }
    static boolean tryGrab(Mob mob,ServerPlayer p){
        if(!(mob.level() instanceof ServerLevel level)||!canGrip(mob)||Clinch.busy(mob)||!eligible(p)
                ||Clinch.protectedFromGrab(p))return false;
        State s=players.get(p);
        long now=level.getGameTime();
        if(s==null||s.contacts==0||s.grips.size()>=MAX_HOLDS||now<s.grace
                ||!s.grips.isEmpty()&&now-s.groupStart>=GROUP_TICKS-20
                ||now<retry.getOrDefault(mob,0L)||!reach(mob,p))return false;
        retry.put(mob,now+ATTEMPT_TICKS);
        boolean crawler=EliteCombat.role(mob)==EliteRules.Mutant.CRAWLER;
        Vec3 to=mob.position().subtract(p.position()).multiply(1,0,1).normalize();
        Vec3 forward=Vec3.directionFromRotation(0,p.getYRot());
        boolean rear=forward.dot(to)<-.28;
        boolean moving=p.isSprinting()||Math.hypot(p.getX()-p.xo,p.getZ()-p.zo)>.10;
        if(mob.getRandom().nextDouble()>=chance(s.contacts,surrounded(s.sectors),moving,rear,s.grips.size(),crawler))return false;
        byte pose=crawler?LEGS:rear?BACK:FRONT;
        if(s.grips.isEmpty()){
            s.groupStart=now;s.effort=0;s.shift=p.isShiftKeyDown();s.lastPress=now-PRESS_INTERVAL;
        }
        Hold h=new Hold(mob,s,now,pose);
        holders.put(mob,h);s.grips.add(h);
        mob.getNavigation().stop();
        mob.getLookControl().setLookAt(p,75,45);
        level.broadcastEntityEvent(mob,pose);
        sync(s,now,true);
        apply(s);
        return true;
    }
    private static void sample(State s){
        ServerPlayer p=s.p;
        // Sort only local candidates and trace at most 16 physical contacts.
        List<Mob> list=p.level().getEntitiesOfClass(Mob.class,p.getBoundingBox().inflate(3.8,1,3.8),m->nearby(m,p));
        list.sort(Comparator.comparingDouble(p::distanceToSqr));
        int count=0,mask=0,checked=0;double mass=0;
        for(Mob m:list){
            if(checked++>=MAX_CONTACTS)break;
            if(!contact(m,p))continue;
            count++;mass+=weight(m);mask|=1<<sector(m.getX()-p.getX(),m.getZ()-p.getZ());
        }
        s.contacts=count;s.sectors=mask;s.pressure=pressure(count,mass,mask);
    }
    private static void modifier(ServerPlayer p,net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> key,ResourceLocation id,double amount){
        var a=p.getAttribute(key);if(a==null)return;
        a.removeModifier(id);
        if(amount>0)a.addTransientModifier(new AttributeModifier(id,-amount,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    }
    private static void apply(State s){
        double slow=slow(s.pressure,s.grips.size(),s.legs());
        double hands=s.grips.isEmpty()||s.grips.stream().allMatch(h->h.pose==LEGS)?0:.28;
        if(slow!=s.slow){modifier(s.p,Attributes.MOVEMENT_SPEED,PRESSURE,slow);s.slow=slow;}
        if(hands!=s.handPenalty){modifier(s.p,Attributes.ATTACK_SPEED,HANDS,hands);s.handPenalty=hands;}
        double jump=s.legs()?.75:0;
        if(jump!=s.jumpPenalty){modifier(s.p,Attributes.JUMP_STRENGTH,LEGS_LOCK,jump);s.jumpPenalty=jump;}
        if(!s.grips.isEmpty()||slow>=.35)s.p.setSprinting(false);
    }
    private static void sync(State s,long now,boolean changed){
        byte pose=s.grips.isEmpty()?RELEASE_VICTIM:s.grips.size()>1?VICTIM_GROUP:
                switch(s.grips.getFirst().pose){case LEGS -> VICTIM_LEGS;case BACK -> VICTIM_BACK;default -> VICTIM_FRONT;};
        if(pose!=s.pose||changed||pose!=RELEASE_VICTIM&&now%POSE_REFRESH==0){
            if(!s.p.isRemoved())s.p.level().broadcastEntityEvent(s.p,pose);
            s.pose=pose;
        }
    }
    static void tick(ServerLevel level,long now){
        for(ServerPlayer p:level.players()){
            if(!eligible(p)){cancel(p);continue;}
            State s=players.computeIfAbsent(p,State::new);
            // Stagger players, and never stack crowd effects onto the brute throw or hunter's pounce.
            if(Clinch.hasVictim(p)){
                if(!s.grips.isEmpty())releaseAll(s,false);
                s.contacts=0;s.pressure=0;apply(s);continue;
            }
            if(Math.floorMod(now+p.getId(),SAMPLE_TICKS)==0)sample(s);
            for(Hold h:List.copyOf(s.grips)){
                Mob m=h.mob;
                if(expired(now,h.start,s.groupStart)||!contact(m,p)
                        ||!m.onGround()||p.getForcedPose()!=null||m.distanceToSqr(p)>Math.pow(1.75+Math.max(0,m.getBbWidth()-.6)*.5,2)||m.isRemoved()){
                    release(h,true);continue;
                }
                m.getNavigation().stop();
                m.getLookControl().setLookAt(p,60,45);
                if(now%POSE_REFRESH==0)level.broadcastEntityEvent(m,h.pose);
            }
            if(!s.grips.isEmpty()&&!s.shift&&p.isShiftKeyDown())struggle(p);
            s.shift=p.isShiftKeyDown();
            sync(s,now,false);
            apply(s);
        }
    }
    static void struggle(ServerPlayer p){
        State s=players.get(p);
        if(s==null||s.grips.isEmpty()||!eligible(p))return;
        long now=p.level().getGameTime();
        if(!canPress(now,s.lastPress))return;
        s.lastPress=now;
        s.effort+=CrowdMedicine.effort(p,s.legs());
        p.level().broadcastEntityEvent(p,STRUGGLE);
        if(s.effort>=escapeRequired(s.grips.size()))releaseAll(s,true);
    }
    private static void release(Hold h,boolean grace){
        if(!holders.remove(h.mob,h))return;
        State s=h.state;
        s.grips.remove(h);
        long now=s.p.level().getGameTime();
        retry.put(h.mob,now+REUSE_TICKS);
        if(!h.mob.isRemoved())h.mob.level().broadcastEntityEvent(h.mob,RELEASE_HOLDER);
        if(s.grips.isEmpty()){
            if(grace)s.grace=now+ESCAPE_GRACE;
            s.effort=0;
        }
        sync(s,now,true);
        apply(s);
    }
    private static void releaseAll(State s,boolean grace){
        for(Hold h:List.copyOf(s.grips))release(h,grace);
    }
    static void special(ServerPlayer p){
        State s=players.get(p);if(s==null)return;
        releaseAll(s,false);s.contacts=0;s.pressure=0;apply(s);
    }
    static void damage(LivingDamageEvent.Post e){
        if(e.getEntity().level().isClientSide||!(e.getEntity() instanceof Mob m))return;
        Hold h=holders.get(m);
        if(h!=null&&e.getNewDamage()>0&&(h.damage+=e.getNewDamage())>=4)release(h,true);
    }
    static void cancel(Entity entity){
        if(entity instanceof Mob mob){
            Hold h=holders.get(mob);if(h!=null)release(h,true);retry.remove(mob);
        }
        if(entity instanceof ServerPlayer p){
            State s=players.remove(p);
            if(s!=null){releaseAll(s,false);modifier(p,Attributes.MOVEMENT_SPEED,PRESSURE,0);modifier(p,Attributes.ATTACK_SPEED,HANDS,0);modifier(p,Attributes.JUMP_STRENGTH,LEGS_LOCK,0);}
        }
    }
    static void clear(){
        for(ServerPlayer p:List.copyOf(players.keySet()))cancel(p);
        holders.clear();retry.clear();
    }
}

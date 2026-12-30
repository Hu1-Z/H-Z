package dev.hz.undead;

import java.util.*;
import dev.fieldmed.Stamina;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.world.damagesource.DamageTypes;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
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
import net.minecraft.util.Mth;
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
        int contacts,sectors,misses,attempts,started;
        String last="no melee attempt",lastRelease="none";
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
        return nearby(m,p,0);
    }
    private static boolean nearby(Mob m,ServerPlayer p,double tolerance){
        return NightVision.applicable(m)&&m.getTarget()==p&&m.level()==p.level()&&m.canAttack(p)
                &&!m.isPassenger()&&!m.isInWaterOrBubble()
                &&Math.abs(m.getY()-p.getY())<=.95
                &&m.distanceToSqr(p)<=Math.pow(1.70+m.getBbWidth()*.5+tolerance,2)
                &&m.getBoundingBox().maxY>p.getBoundingBox().minY+.15
                &&p.getBoundingBox().maxY>m.getBoundingBox().minY+.15;
    }
    private static boolean contact(Mob m,ServerPlayer p){
        return contact(m,p,0);
    }
    private static boolean contact(Mob m,ServerPlayer p,double tolerance){
        if(!nearby(m,p,tolerance)||Sanctuary.inside(m)||!NightVision.loaded(m.level(),m.position(),p.position())
                ||!Sanctuary.clear(m.level(),m.position(),p.position()))return false;
        // Collision trace (not visual cover) prevents hands reaching through glass, closed doors or solid walls.
        Vec3 from=m.position().add(0,m.getBbHeight()*.6,0),to=p.position().add(0,p.getBbHeight()*.55,0);
        return m.level().clip(new ClipContext(from,to,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,m)).getType()==HitResult.Type.MISS;
    }
    private static boolean reach(Mob m,ServerPlayer p){
        return contact(m,p)&&m.onGround()&&p.onGround()&&p.getForcedPose()==null
                &&m.isWithinMeleeAttackRange(p)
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
    // Some attack replacements invoke LivingEntity.hurt directly. Catch only direct vanilla
    // mob melee; the normal hook has already set the attempt cooldown, so no second roll.
    static void incoming(LivingIncomingDamageEvent event){
        var source=event.getSource();
        if(event.getEntity() instanceof ServerPlayer p && source.getEntity() instanceof Mob mob
                && source.getDirectEntity()==mob && source.is(DamageTypes.MOB_ATTACK)
                && interceptVanilla(mob,p))event.setCanceled(true);
    }
    static boolean tryGrab(Mob mob,ServerPlayer p){return tryGrab(mob,p,false);}
    private static boolean reject(State s,String why){s.last=why;return false;}
    private static boolean tryGrab(Mob mob,ServerPlayer p,boolean force){
        if(!(mob.level() instanceof ServerLevel level)||!eligible(p)||mob.level()!=p.level())return false;
        State s=players.computeIfAbsent(p,State::new);
        long now=level.getGameTime();
        if(!canGrip(mob))return reject(s,"unsupported infected");
        if(Clinch.busy(mob)||Clinch.protectedFromGrab(p))return reject(s,"special grip or holder busy");
        if(s.grips.size()>=MAX_HOLDS)return reject(s,"holder cap");
        if(!force&&now<s.grace)return reject(s,"victim recovery");
        if(!s.grips.isEmpty()&&now-s.groupStart>=GROUP_TICKS-20)return reject(s,"group near timeout");
        if(!force&&now<retry.getOrDefault(mob,0L))return false;
        if(!contact(mob,p))return reject(s,"no direct physical contact / wrong target / SAFE");
        if(!reach(mob,p))return reject(s,"outside melee reach / airborne / blocked pose");
        retry.put(mob,now+ATTEMPT_TICKS);
        s.attempts++;
        // A valid attacking mob is itself one contact even before the next staggered sample.
        int contacts=Math.max(1,s.contacts);
        boolean crawler=EliteCombat.role(mob)==EliteRules.Mutant.CRAWLER;
        Vec3 to=mob.position().subtract(p.position()).multiply(1,0,1).normalize();
        Vec3 forward=Vec3.directionFromRotation(0,p.getYRot());
        boolean rear=forward.dot(to)<-.28;
        boolean moving=p.isSprinting()||Math.hypot(p.getX()-p.xo,p.getZ()-p.zo)>.10;
        if(!force&&!rollSucceeds(mob.getRandom().nextDouble(),contacts,surrounded(s.sectors),moving,rear,s.grips.size(),crawler,s.misses)){
            s.misses=contacts>=3?Math.min(2,s.misses+1):0;return reject(s,"chance miss");
        }
        s.misses=0;s.started++;s.last=force?"forced start":"started";
        byte pose=crawler?LEGS:rear?BACK:FRONT;
        if(s.grips.isEmpty()){
            s.groupStart=now;s.effort=0;s.shift=p.isShiftKeyDown();s.lastPress=now-PRESS_INTERVAL;
            p.displayClientMessage(Component.translatable("message.hzundead.grabbed"),true);
        }
        Hold h=new Hold(mob,s,now,pose);
        holders.put(mob,h);s.grips.add(h);
        mob.getNavigation().stop();
        mob.getLookControl().setLookAt(p,75,45);
        level.broadcastEntityEvent(mob,pose);
        CrowdNetwork.link(mob,p,pose,0);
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
        // Tired players lose footing more easily under crowd pressure. No passive slow.
        double pressure=s.pressure;
        if(pressure>0)pressure*=1+.25*(1-Stamina.balance(s.p));
        double slow=slow(pressure,s.grips.size(),s.legs());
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
            if(!s.p.isRemoved())victimEvent(s.p,pose);
            s.pose=pose;
        }
    }
    private static void victimEvent(ServerPlayer p,byte event){
        p.level().broadcastEntityEvent(p,event);
        // Explicit self delivery: tracking-only render updates must not gate a victim's own feedback.
        p.connection.send(new ClientboundEntityEventPacket(p,event));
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
                if(expired(now,h.start,s.groupStart)){s.lastRelease="timeout";release(h,true);continue;}
                // Use contact geometry with a small hysteresis, not a smaller radius than the start.
                if(!contact(m,p,HOLD_TOLERANCE)||p.getForcedPose()!=null||m.isRemoved()){
                    s.lastRelease="lost contact / invalid pose";release(h,true);continue;
                }
                m.getNavigation().stop();
                m.getLookControl().setLookAt(p,60,45);
                alignHands(m,p);
                if(now%POSE_REFRESH==0){
                    level.broadcastEntityEvent(m,h.pose);
                    CrowdNetwork.link(m,p,h.pose,now-h.start);
                }
            }
            if(!s.grips.isEmpty()&&!s.shift&&p.isShiftKeyDown())struggle(p);
            s.shift=p.isShiftKeyDown();
            sync(s,now,false);
            apply(s);
        }
    }
    // Close the visual gap by moving ONLY the holder with bounded ordinary velocity.
    // No player relocation, velocity lock, collision bypass, new path search or damage.
    private static void alignHands(Mob m,ServerPlayer p){
        Vec3 line=p.position().subtract(m.position()).multiply(1,0,1);
        double distance=line.length();
        if(distance<.01)return;
        float yaw=(float)(Math.atan2(-line.x,line.z)*180/Math.PI);
        float body=Mth.rotLerp(.45f,m.yBodyRot,yaw);
        m.setYBodyRot(body);m.setYRot(body);m.setYHeadRot(body);
        if(!m.onGround()||!p.onGround())return;
        double spacing=CrowdPoseMath.spacing(m.getBbWidth(),p.getBbWidth());
        Vec3 velocity=m.getDeltaMovement();
        // Keep external knockback; a holding infected must not become an immovable object.
        if(Math.hypot(velocity.x,velocity.z)>.15)return;
        Vec3 step=line.scale(CrowdPoseMath.approach(distance,spacing)/distance);
        if(step.lengthSqr()>1e-6&&m.level().noCollision(m,m.getBoundingBox().move(step)))
            m.setDeltaMovement(velocity.add(step));
    }
    static void struggle(ServerPlayer p){
        State s=players.get(p);
        if(s==null||s.grips.isEmpty()||!eligible(p))return;
        long now=p.level().getGameTime();
        if(!canPress(now,s.lastPress))return;
        s.lastPress=now;
        s.effort+=Math.max(.45,CrowdMedicine.effort(p,s.legs())*Stamina.resist(p));
        victimEvent(p,STRUGGLE);
        if(s.effort>=escapeRequired(s.grips.size())){s.lastRelease="resisted";releaseAll(s,true);}
    }
    private static void release(Hold h,boolean grace){
        if(!holders.remove(h.mob,h))return;
        State s=h.state;
        s.grips.remove(h);
        long now=s.p.level().getGameTime();
        retry.put(h.mob,now+REUSE_TICKS);
        if(!h.mob.isRemoved())h.mob.level().broadcastEntityEvent(h.mob,RELEASE_HOLDER);
        CrowdNetwork.link(h.mob,s.p,RELEASE_HOLDER,now-h.start);
        if(s.grips.isEmpty()){
            if(grace)s.grace=now+ESCAPE_GRACE;
            s.effort=0;s.misses=0;
            if(grace&&!s.p.isRemoved())s.p.displayClientMessage(Component.translatable("message.hzundead.released"),true);
        }
        sync(s,now,true);
        apply(s);
    }
    private static void releaseAll(State s,boolean grace){
        for(Hold h:List.copyOf(s.grips))release(h,grace);
    }
    static void special(ServerPlayer p){
        State s=players.get(p);if(s==null)return;
        s.lastRelease="elite special";releaseAll(s,false);s.contacts=0;s.pressure=0;apply(s);
    }
    static void damage(LivingDamageEvent.Post e){
        if(e.getEntity().level().isClientSide||!(e.getEntity() instanceof Mob m))return;
        Hold h=holders.get(m);
        if(h!=null&&e.getNewDamage()>0&&(h.damage+=e.getNewDamage())>=4){h.state.lastRelease="holder injured";release(h,true);}
    }
    static void cancel(Entity entity){
        if(entity instanceof Mob mob){
            Hold h=holders.get(mob);if(h!=null){h.state.lastRelease="holder removed";release(h,true);}retry.remove(mob);
        }
        if(entity instanceof ServerPlayer p){
            State s=players.remove(p);
            if(s!=null){releaseAll(s,false);modifier(p,Attributes.MOVEMENT_SPEED,PRESSURE,0);modifier(p,Attributes.ATTACK_SPEED,HANDS,0);modifier(p,Attributes.JUMP_STRENGTH,LEGS_LOCK,0);}
        }
    }
    static void commands(RegisterCommandsEvent event){
        event.getDispatcher().register(Commands.literal("hzundead").requires(s->s.hasPermission(2))
                .then(Commands.literal("crowd")
                    .then(Commands.literal("status").executes(c->{
                        var src=c.getSource();var p=src.getPlayerOrException();State s=players.get(p);
                        String info=s==null?"Crowd inactive (mode, dimension or SAFE).":
                                "Contacts="+s.contacts+" sectors="+Integer.toBinaryString(s.sectors)
                                +" pressure="+Math.round(s.pressure*100)+"% holders="+s.grips.size()
                                +" attempts="+s.attempts+" starts="+s.started+" misses="+s.misses
                                +" last="+s.last+" lastRelease="+s.lastRelease;
                        src.sendSuccess(()->Component.literal(info),false);return 1;
                    }))
                    .then(Commands.literal("force").executes(c->{
                        var src=c.getSource();var p=src.getPlayerOrException();
                        if(!eligible(p)){src.sendFailure(Component.literal("Requires survival outside SAFE in Overworld."));return 0;}
                        var list=p.level().getEntitiesOfClass(Mob.class,p.getBoundingBox().inflate(3,1,3),m->canGrip(m)&&!holding(m)&&reach(m,p));
                        list.sort(Comparator.comparingDouble(p::distanceToSqr));
                        for(Mob m:list)if(tryGrab(m,p,true)){
                            src.sendSuccess(()->Component.literal("Test hold started: "+m.getName().getString()),false);return 1;
                        }
                        src.sendFailure(Component.literal("No valid attacking infected in direct melee contact, or holder/special limit."));
                        return 0;
                    }))));
    }
    static void clear(){
        for(ServerPlayer p:List.copyOf(players.keySet()))cancel(p);
        holders.clear();retry.clear();
    }
}

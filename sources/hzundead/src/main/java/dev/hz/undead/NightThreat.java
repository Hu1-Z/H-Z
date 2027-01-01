package dev.hz.undead;

import java.util.*;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;

/** Server-thread state, independent of the persistent population ledger. */
final class NightThreat {
    private static final ResourceLocation SPEED=ResourceLocation.fromNamespaceAndPath("hzundead","night_speed");
    private static final ResourceLocation DAMAGE=ResourceLocation.fromNamespaceAndPath("hzundead","night_damage");
    private static final int MAX_UPDATES=32,MAX_ALERTED=96,MAX_QUEUE=32,GRACE=80;
    enum Kind { SIGHT, GROUP, SHOT, EXPLOSION, STEP, SCENT }
    private record Noise(Vec3 center,Vec3 memory,int radius,Kind kind){}
    private record NoiseKey(int x,int z,Kind kind,int radius){}
    private final Map<ServerLevel,Context> levels=new IdentityHashMap<>();
    private Context context(ServerLevel level){return levels.computeIfAbsent(level,l->new Context());}
    static final class Context {
        final HunterTrail trail=new HunterTrail();
        final Siege siege=new Siege();
        int hunters;
        final Map<UUID,Brain> brains=new HashMap<>();
        final LinkedHashSet<Brain> schedule=new LinkedHashSet<>();
        final ArrayDeque<Noise> noises=new ArrayDeque<>();
        final Map<NoiseKey,Long> cooldown=new HashMap<>();
        long pathTick=Long.MIN_VALUE,updates,shots,explosions,groups,alerts,paths,denied,dropped,pathBudgetDenied,accessChecks,accessBudgetDenied;
        int pathCount,accessCount;
        long accessTick=Long.MIN_VALUE;
        boolean reserveAccess(long now){
            if(accessTick!=now){accessTick=now;accessCount=0;}
            if(accessCount>=1){accessBudgetDenied++;return false;}
            accessCount++;accessChecks++;return true;
        }
        long ledgeTick=Long.MIN_VALUE;
        int ledgeCount;
        boolean reserveLedge(long now){
            if(ledgeTick!=now){ledgeTick=now;ledgeCount=0;}
            if(ledgeCount>=2)return false;
            ledgeCount++;return true;
        }
        long quiet,roars;
        String lastShot="-";
        boolean reservePath(long now){
            if(pathTick!=now){pathTick=now;pathCount=0;}
            if(pathCount>=8){pathBudgetDenied++;return false;}
            pathCount++;paths++;return true;
        }
    }
    static final class Brain {
        final Mob mob;
        final Context context;
        final NightSearchGoal goal;
        final SiegeGoal siegeGoal;
        CrawlerFence fence;
        InfectedClimb climb;
        LedgePursuit ledge;
        Bile.Spray bile;
        long burstUntil,burstReady;
        MutantDuck duck;
        Vec3 outside;
        long siegeRetry;
        final EliteRules.Mutant role;
        long lastWound,lastTurn=Long.MIN_VALUE,nextFlinch,nextRegen,nextCall;
        long rememberedAt,nextSniff,lastClue=Long.MIN_VALUE;
        boolean hunter(){ return role!=null || mob instanceof NightStalker || ZombieVariant.is(mob); }
        boolean clue(){ return kind==Kind.STEP || kind==Kind.SCENT; }
        int interval(){ return mob instanceof NightStalker?5:role!=null||ZombieVariant.is(mob)?10:20; }
        float face,body,pitch,yaw;
        boolean settled;
        Vanguard guard;
        Vec3 memory,waypoint,lastPathStart,lastVisual;
        Kind kind;
        long expires,lastSight=Long.MIN_VALUE/2,nextUpdate,nextAlert,nextPath,revengeUntil;
        UUID seenPlayer,revengePlayer,cachedPlayer;
        long cacheTick=Long.MIN_VALUE/2;
        boolean cacheVisible,settingTarget,searching;
        int attempts,failures,lastEntityTick=-1;
        double speedBonus=Double.NaN,damageBonus=Double.NaN,night;
        Brain(Mob mob,Context context){
            role=EliteCombat.role(mob);lastWound=mob.level().getGameTime();
            this.mob=mob;this.context=context;goal=new NightSearchGoal(this);siegeGoal=new SiegeGoal(this);
        }
        void remember(Vec3 pos,Kind kind,long now){
            if(Sanctuary.inside(mob.level(),net.minecraft.core.BlockPos.containing(pos)))return;
            memory=pos;this.kind=kind;rememberedAt=now;
            expires=now+(clue()?(mob instanceof NightStalker?180:100):1200);
            waypoint=null;lastPathStart=null;searching=false;attempts=0;failures=0;nextPath=now;
        }
        void sight(ServerPlayer player,long now){
            // Only confirmed visual contact. Shared alarms, smells and steps never play a call.
            if(role!=null && CombatMath.alert(now,lastSight,nextCall) && !mob.isDeadOrDying()){
                nextCall=now+160;
                StalkerTypes.alert(mob,role);
            }
            if(mob instanceof NightStalker s)s.seen(player.position());
            if(kind!=Kind.SIGHT||memory==null||!player.getUUID().equals(seenPlayer)
                ||memory.distanceToSqr(player.position())>4||searching)remember(player.position(),Kind.SIGHT,now);
            else{memory=player.position();expires=now+1200;}
            lastVisual=player.position();lastSight=now;seenPlayer=player.getUUID();
        }
        void clear(){memory=null;lastVisual=null;waypoint=null;lastPathStart=null;kind=null;searching=false;attempts=0;failures=0;}
        boolean active(long now){return memory!=null&&now<expires;}
    }
    void join(ServerLevel level,Mob mob){
        Context c=context(level);
        Brain old=c.brains.get(mob.getUUID());
        if(old!=null&&old.mob==mob)return;
        if(old!=null)remove(c,old);
        if(mob instanceof NightStalker stalker)stalker.budget=c;
        Brain b=new Brain(mob,c);
        if(!Sanctuary.inside(mob))b.outside=mob.position();
        if(b.hunter())c.hunters++;
        b.nextUpdate=level.getGameTime()+Math.floorMod(mob.getUUID().hashCode(),b.interval());
        if(b.role==EliteRules.Mutant.MUTANT_BRUTE) {
            b.guard=new Vanguard(mob,c);
            mob.goalSelector.addGoal(1,b.guard);
        }
        c.brains.put(mob.getUUID(),b);c.schedule.add(b);
        if(mob instanceof net.minecraft.world.entity.monster.Zombie z)z.setCanBreakDoors(false);
        // Open doorway traversal takes priority over fence climbing and siege.
        if(b.role!=null){b.duck=new MutantDuck(b);mob.goalSelector.addGoal(0,b.duck);}
        if(b.role==EliteRules.Mutant.CRAWLER||ZombieVariant.is(mob)){b.ledge=new LedgePursuit(b);mob.goalSelector.addGoal(0,b.ledge);}
        if(ZombieVariant.is(mob)){b.climb=new InfectedClimb(b);mob.goalSelector.addGoal(0,b.climb);}
        if(b.role==EliteRules.Mutant.CRAWLER||ZombieVariant.is(mob)){b.fence=new CrawlerFence(b);mob.goalSelector.addGoal(0,b.fence);}
        if(b.role==EliteRules.Mutant.SPITTER&&mob instanceof PathfinderMob pathfinder){
            b.bile=new Bile.Spray(pathfinder,b);mob.goalSelector.addGoal(0,b.bile);
        }
        mob.goalSelector.addGoal(mob instanceof NightStalker||b.bile!=null?1:0,b.siegeGoal);
        mob.goalSelector.addGoal(2,b.goal);
    }
    void leave(ServerLevel level,Mob mob){
        Context c=levels.get(level);if(c==null)return;
        Brain b=c.brains.get(mob.getUUID());
        if(b!=null&&b.mob==mob)remove(c,b);
    }
    private static void remove(Context c,Brain b){
        if(b.hunter() && --c.hunters==0)c.trail.clear();
        c.brains.remove(b.mob.getUUID(),b);c.schedule.remove(b);
        b.mob.goalSelector.removeGoal(b.goal);
        b.mob.goalSelector.removeGoal(b.siegeGoal);
        if(b.fence!=null)b.mob.goalSelector.removeGoal(b.fence);
        if(b.climb!=null)b.mob.goalSelector.removeGoal(b.climb);
        if(b.ledge!=null)b.mob.goalSelector.removeGoal(b.ledge);
        if(b.bile!=null)b.mob.goalSelector.removeGoal(b.bile);
        if(ZombieVariant.is(b.mob))ZombieVariant.burst(b.mob,false);
        if(b.duck!=null)b.mob.goalSelector.removeGoal(b.duck);
        if(b.guard!=null){b.mob.goalSelector.removeGoal(b.guard);b.guard.detach();}
        if(b.mob instanceof NightStalker stalker)stalker.budget=null;
        modifier(b.mob.getAttribute(Attributes.MOVEMENT_SPEED),SPEED,0);
        modifier(b.mob.getAttribute(Attributes.ATTACK_DAMAGE),DAMAGE,0);
    }
    void clear(){levels.clear();}
    private static boolean overworld(ServerLevel l){return l.dimension().equals(Level.OVERWORLD);}
    private static void modifier(AttributeInstance instance,ResourceLocation id,double amount){
        if(instance==null)return;
        instance.removeModifier(id);
        if(amount>0)instance.addTransientModifier(new AttributeModifier(id,amount,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    }
    void tick(ServerLevel level,long now){
        Context c=levels.get(level);if(c==null)return;
        if(now%5==0)c.siege.tick(level,now);
        if(c.hunters>0)c.trail.sample(level,now);
        // Fair rotation; cap work at high entity counts instead of a catch-up spike.
        int count=Math.min(c.schedule.size(),MAX_UPDATES);
        for(int i=0;i<count;i++){
            var it=c.schedule.iterator();Brain b=it.next();it.remove();
            if(b.mob.isRemoved()){remove(c,b);continue;}
            c.schedule.add(b);
            if(now<b.nextUpdate||b.lastEntityTick==b.mob.tickCount)continue;
            b.nextUpdate=now+b.interval();b.lastEntityTick=b.mob.tickCount;
            if(NightVision.applicable(b.mob)&&!Sanctuary.inside(b.mob)){update(level,b,now);c.updates++;}
        }
        Noise noise=c.noises.pollFirst();if(noise!=null)dispatch(level,c,noise,now);
        if(now%100==0)c.cooldown.values().removeIf(t->t<=now);
    }
    private void update(ServerLevel level,Brain b,long now){
        Mob mob=b.mob;
        if(b.role==EliteRules.Mutant.ROTTEN && now>=b.nextRegen &&
                CombatMath.regen(now-b.lastWound,mob.getHealth(),mob.getMaxHealth())){
            mob.heal(4f);
            b.nextRegen=now+20;
        }
        if(ZombieVariant.is(mob)){
            if(now>=b.burstReady&&mob.getTarget() instanceof ServerPlayer player&&mob.distanceToSqr(player)>=9
                    &&mob.distanceToSqr(player)<=81&&mob.onGround()&&!Clinch.busy(mob)&&mob.getSensing().hasLineOfSight(player)){
                b.burstUntil=now+12;b.burstReady=now+90;
            }
            ZombieVariant.burst(mob,now<b.burstUntil&&!Clinch.busy(mob));
        }
        if(Clinch.busy(mob))return;
        b.night=NightThreatMath.nightFactor(level.getDayTime());
        double speed=NightThreatMath.speedBonus(b.night),damage=NightThreatMath.damageBonus(b.night);
        if(b.guard!=null){
            int phase=Vanguard.phase(mob);
            speed+=CombatMath.beastSpeed(phase);
            if(phase==2)damage+=.20;
        }
        if(speed!=b.speedBonus){modifier(mob.getAttribute(Attributes.MOVEMENT_SPEED),SPEED,speed);b.speedBonus=speed;}
        if(damage!=b.damageBonus){modifier(mob.getAttribute(Attributes.ATTACK_DAMAGE),DAMAGE,damage);b.damageBonus=damage;}
        if(mob instanceof NightStalker stalker && !stalker.hunting()){
            if(mob.getTarget()!=null)setTarget(b,null);
            b.clear();
            return;
        }
        if(mob.getTarget() instanceof ServerPlayer p){
            if(NightVision.eligible(p)&&p.level()==level){
                if(NightVision.canSee(mob,p,b.night,false)){
                    if(b.role==EliteRules.Mutant.BLISTER && Afflictions.infected(p)){
                        var next=NightVision.find(level,mob,b.night,b.role);
                        if(next!=null&&!Afflictions.infected(next)){
                            setTarget(b,next);
                            if(mob.getTarget()==next){b.sight(next,now);group(level,b,next,now);return;}
                        }
                    }
                    b.sight(p,now);group(level,b,p,now);return;
                }
                // Never refresh visual memory from a hidden player's live coordinates.
                if(!b.hunter()){
                    if(b.memory!=null&&now-b.lastSight<=GRACE&&p.getUUID().equals(b.seenPlayer))return;
                    if(now<b.revengeUntil&&p.getUUID().equals(b.revengePlayer))return;
                }
            }
            setTarget(b,null);
        }else if(mob.getTarget()!=null){
            return; // NPC/animal/other non-player target belongs to its own AI.
        }
        ServerPlayer visible=NightVision.find(level,mob,b.night,b.role);
        if(visible!=null){
            setTarget(b,visible);
            if(mob.getTarget()==visible){b.sight(visible,now);group(level,b,visible,now);return;}
        }
        if(!b.active(now)&&b.memory!=null)b.clear();
        if(b.hunter() && mob.getTarget()==null)b.context.trail.investigate(level,b,now);
    }
    static void focus(NightStalker mob,ServerPlayer player,long now){
        var b=mob.budget==null?null:mob.budget.brains.get(mob.getUUID());
        if(b==null || !mob.accepts(player))return;
        setTarget(b,player);
        if(mob.getTarget()==player){
            mob.lookAt(player,180,60);
            b.sight(player,now);
            b.nextUpdate=now;
        }
    }
    private static void setTarget(Brain b,ServerPlayer p){
        b.settingTarget=true;
        try{b.mob.setTarget(p);}finally{b.settingTarget=false;}
    }
    /** Gate new player targets from vanilla and external AI, not light/scent navigation. */
    void target(LivingChangeTargetEvent event){
        if(!(event.getEntity() instanceof Mob mob)||!(mob.level() instanceof ServerLevel l)||!overworld(l))return;
        if(mob.getType().is(Undead.INFECTED) && event.getNewAboutToBeSetTarget()!=null && (Sanctuary.inside(mob)||Sanctuary.inside(event.getNewAboutToBeSetTarget())||!Sanctuary.clear(l,mob.position(),event.getNewAboutToBeSetTarget().position()))){event.setCanceled(true);return;}
        if (mob instanceof NightStalker s && event.getNewAboutToBeSetTarget()!=null && !s.accepts(event.getNewAboutToBeSetTarget())) {
            event.setCanceled(true);
            return;
        }
        if(!(event.getNewAboutToBeSetTarget() instanceof ServerPlayer p)||!NightVision.applicable(mob))return;
        Context c=levels.get(l);Brain b=c==null?null:c.brains.get(mob.getUUID());
        if(b==null)return;
        if(!NightVision.eligible(p)||p.level()!=l||(mob instanceof NightStalker stalker && !stalker.hunting())){event.setCanceled(true);c.denied++;return;}
        if(b.settingTarget||mob.getTarget()==p)return;
        long now=l.getGameTime();
        if((now<b.revengeUntil&&p.getUUID().equals(b.revengePlayer))||
           (mob.getLastHurtByMob()==p&&mob.tickCount-mob.getLastHurtByMobTimestamp()<=GRACE)){
            if(!b.hunter() || NightVision.canSee(mob,p,NightThreatMath.nightFactor(l.getDayTime()),false))return;
            event.setCanceled(true);c.denied++;return;
        }
        if(b.hunter() || !p.getUUID().equals(b.cachedPlayer)||now-b.cacheTick>=5){
            b.cachedPlayer=p.getUUID();b.cacheTick=now;
            b.cacheVisible=NightVision.canSee(mob,p,NightThreatMath.nightFactor(l.getDayTime()),true);
        }
        if(!b.cacheVisible){event.setCanceled(true);c.denied++;}
        else{b.night=NightThreatMath.nightFactor(l.getDayTime());b.sight(p,now);}
    }
    void incoming(net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent event){
        if(!(event.getEntity() instanceof Mob mob)||!(mob.level() instanceof ServerLevel level))return;
        var ctx=levels.get(level);
        var b=ctx==null?null:ctx.brains.get(mob.getUUID());
        if(b!=null&&b.guard!=null&&b.mob==mob)b.guard.shield(event);
    }

    /** Clamp the shortest turn once per server tick. Combat never inherits the idle turn limit. */
    void turn(net.neoforged.neoforge.event.tick.EntityTickEvent.Post event){
        if(!(event.getEntity() instanceof Mob mob)||!(mob.level() instanceof ServerLevel level))return;
        var ctx=levels.get(level);
        var b=ctx==null?null:ctx.brains.get(mob.getUUID());
        if(b==null||b.mob!=mob)return;
        if(!Sanctuary.enforce(level,b))return;
        if(b.duck!=null)b.duck.recover();
        long now=level.getGameTime();
        if(b.guard!=null&&b.lastTurn!=now)b.guard.follow(level,now);
        boolean calm=!b.siegeGoal.active()&&mob.getTarget()==null&&NightVision.applicable(mob)&&!mob.isPassenger()
                && !(mob instanceof NightStalker s && s.escaping());
        if(b.settled&&calm){
            float step=now==b.lastTurn?0:1;
            boolean moving=mob.getDeltaMovement().horizontalDistanceSqr()>.002;
            mob.setYHeadRot(CombatMath.turn(b.face,mob.getYHeadRot(),step*(moving?9:5)));
            mob.setYBodyRot(CombatMath.turn(b.body,mob.yBodyRot,step*(moving?7:3)));
            mob.setXRot(CombatMath.turn(b.pitch,mob.getXRot(),step*4));
            if(!moving)mob.setYRot(CombatMath.turn(b.yaw,mob.getYRot(),step*5));
        }
        b.lastTurn=now;
        b.face=mob.getYHeadRot();b.body=mob.yBodyRot;b.pitch=mob.getXRot();b.yaw=mob.getYRot();
        b.settled=calm;
    }

    void damage(LivingDamageEvent.Post event){
        if(event.getNewDamage()<=0||!(event.getEntity() instanceof Mob mob)||!(mob.level() instanceof ServerLevel l))return;
        Context c=levels.get(l);Brain b=c==null?null:c.brains.get(mob.getUUID());if(b==null)return;
        long now=l.getGameTime();
        b.lastWound=now;
        if(mob instanceof NightStalker s)s.wounded(now,event.getSource().getEntity() instanceof net.minecraft.world.entity.LivingEntity enemy ? enemy : null);
        if (b.role!=null && mob.isAlive() && now>=b.nextFlinch && Vanguard.ranged(event.getSource())) {
            l.broadcastEntityEvent(mob,CombatMath.HIT); b.nextFlinch=now+4;
        }
        if(!(event.getSource().getEntity() instanceof ServerPlayer p)||!NightVision.eligible(p)||p.level()!=l)return;
        b.revengePlayer=p.getUUID();b.revengeUntil=now+GRACE;
        if(NightVision.canSee(mob,p,NightThreatMath.nightFactor(l.getDayTime()),false)){
            b.sight(p,now);
            if(b.guard!=null&&Vanguard.ranged(event.getSource())){
                setTarget(b,p);
                if(mob.getTarget()==p)b.guard.intercept(l,p,now);
            }
        }
    }
    private void group(ServerLevel level,Brain b,ServerPlayer p,long now){
        if(now<b.nextAlert)return;
        b.nextAlert=now+100;
        if(queue(level,new Noise(b.mob.position(),p.position(),NightThreatMath.alertRadius(b.night),Kind.GROUP),now,40)
                && b.mob instanceof NightStalker stalker && stalker.call(now))b.context.roars++;
    }
    void projectile(ServerLevel level,Entity entity){
        WeaponNoise shot=WeaponNoise.inspect(entity);
        if(shot==null)return;
        Context c=context(level);
        if(queue(level,new Noise(entity.position(),entity.position(),shot.radius(),Kind.SHOT),level.getGameTime(),8)){
            c.lastShot=shot.category()+" "+shot.radius()+" blocks"+(shot.suppressed()?" suppressed":"");
            if(shot.suppressed())c.quiet++;
        }
    }
    void explosion(ExplosionEvent.Detonate event){
        if(!(event.getLevel() instanceof ServerLevel level)||!overworld(level))return;
        int range=NightThreatMath.explosionRange(event.getExplosion().radius());
        if(range==0)return;
        Vec3 pos=event.getExplosion().center();
        queue(level,new Noise(pos,pos,range,Kind.EXPLOSION),level.getGameTime(),4);
    }
    private boolean queue(ServerLevel level,Noise noise,long now,int delay){
        Context c=context(level);
        int x=Math.floorDiv((int)Math.floor(noise.center.x),16),z=Math.floorDiv((int)Math.floor(noise.center.z),16);
        NoiseKey key=new NoiseKey(x,z,noise.kind,noise.kind==Kind.SHOT?noise.radius:0);
        if(c.cooldown.getOrDefault(key,0L)>now)return false;
        c.cooldown.put(key,now+delay);
        if(c.noises.size()>=MAX_QUEUE){
            if(noise.kind!=Kind.EXPLOSION){c.dropped++;return false;}
            c.noises.removeLast();c.dropped++;
        }
        if(noise.kind==Kind.EXPLOSION){c.explosions++;c.noises.addFirst(noise);}
        else{if(noise.kind==Kind.SHOT)c.shots++;else c.groups++;c.noises.addLast(noise);}
        return true;
    }
    private static void dispatch(ServerLevel l,Context c,Noise n,long now){
        Vec3 p=n.center;int r=n.radius;double vertical=Math.min(48,r);
        AABB area=new AABB(p.x-r,p.y-vertical,p.z-r,p.x+r,p.y+vertical,p.z+r);
        List<Mob> mobs=l.getEntitiesOfClass(Mob.class,area,m->NightVision.applicable(m)&&m.distanceToSqr(p)<=r*(double)r);
        int count=0;
        for(Mob mob:mobs){
            if(count++>=MAX_ALERTED)break;
            Brain b=c.brains.get(mob.getUUID());
            if(b==null||mob.getTarget()!=null||now-b.lastSight<=GRACE)continue;
            if(mob instanceof NightStalker stalker && !stalker.hunting())continue;
            if(b.active(now)&&b.memory.distanceToSqr(n.memory)<64&&n.kind!=Kind.EXPLOSION)continue;
            b.remember(n.memory,n.kind,now);c.alerts++;
        }
    }
    void commands(RegisterCommandsEvent event){
        var ai=Commands.literal("ai");
        ai.then(Commands.literal("info").then(Commands.argument("entity",EntityArgument.entity()).executes(c->{
            var s=c.getSource();Entity e=EntityArgument.getEntity(c,"entity");
            Context ctx=levels.get(s.getLevel());Brain b=ctx==null?null:ctx.brains.get(e.getUUID());
            if(b==null){s.sendFailure(Component.literal("Night Threat: заражённый не зарегистрирован."));return 0;}
            long now=s.getLevel().getGameTime();
            if(e instanceof NightStalker stalker)s.sendSuccess(()->Component.literal(stalker.diagnostic(now)),false);
            String phase=b.duck!=null&&b.duck.doorway()?"DOORWAY":b.duck!=null&&b.duck.active()?"DUCK":b.siegeGoal.active()?"SIEGE":b.mob.getTarget()!=null?"CHASE":!b.active(now)?"IDLE":b.searching?"SEARCH":"INVESTIGATE";
            s.sendSuccess(()->Component.literal("Night Threat | "+phase+" | источник: "+b.kind+
                " | цель: "+(b.mob.getTarget()==null?"нет":b.mob.getTarget().getName().getString())),false);
            s.sendSuccess(()->Component.literal(String.format(Locale.ROOT,"Память: %s | маршрут: %s | попыток: %d | путь: %s",
                coords(b.memory),coords(b.waypoint),b.attempts,b.mob.getNavigation().isDone()?"нет":"есть")),false);
            s.sendSuccess(()->Component.literal("Siege: "+b.siegeGoal.diagnostic()+" | grief allowed="+net.neoforged.neoforge.event.EventHooks.canEntityGrief(s.getLevel(),b.mob)),false);
            s.sendSuccess(()->Component.literal(String.format(Locale.ROOT,"Ночь %.0f%% | скорость +%.0f%% | урон +%.0f%% | остаток стадии %d сек.",
                b.night*100,b.speedBonus*100,b.damageBonus*100,Math.max(0,(b.expires-now)/20))),false);
            return 1;
        })));
        ai.then(Commands.literal("stats").executes(c->{
            var s=c.getSource();Context ctx=levels.get(s.getLevel());
            String msg=ctx==null?"Night Threat: нет активного контекста":String.format(Locale.ROOT,
                "Night Threat | mobs=%d updates=%d shots=%d explosions=%d groups=%d alerts=%d paths=%d denied=%d dropped=%d queued=%d suppressed=%d last=%s roars=%d siegeHits=%d siegeBreaks=%d cracks=%d griefDenied=%d hookDenied=%d pathBudgetDenied=%d accessChecks=%d accessBudgetDenied=%d traverseChecks=%d traverseBudgetDenied=%d",
                ctx.brains.size(),ctx.updates,ctx.shots,ctx.explosions,ctx.groups,ctx.alerts,ctx.paths,ctx.denied,ctx.dropped,ctx.noises.size(),ctx.quiet,ctx.lastShot,ctx.roars,ctx.siege.totalHits,ctx.siege.totalBreaks,ctx.siege.active(),ctx.siege.deniedGrief,ctx.siege.deniedHook,ctx.pathBudgetDenied,ctx.accessChecks,ctx.accessBudgetDenied,ctx.siege.totalTraversals,ctx.siege.deniedTraversals);
            s.sendSuccess(()->Component.literal(msg),false);return 1;
        }));
        event.getDispatcher().register(Commands.literal("hzundead").requires(s->s.hasPermission(2)).then(ai));
    }
    private static String coords(Vec3 v){return v==null?"нет":String.format(Locale.ROOT,"%.1f %.1f %.1f",v.x,v.y,v.z);}
}

package dev.fieldmed;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import java.util.Locale;
import net.neoforged.neoforge.network.PacketDistributor;

/** Server thread only. No strong player refs in cached state. */
@EventBusSubscriber(modid="fieldmed")
public final class Stamina {
    private Stamina(){}
    private static final net.minecraft.resources.ResourceLocation OVERLOAD=FieldMedicine.id("overload_speed");
    private static final Map<ServerPlayer,State> states=new WeakHashMap<>();
    private static final class State {
        final StaminaRules energy=new StaminaRules();
        double x,y,z;
        final StaminaCadence cadence=new StaminaCadence();
        int changes=-1;
        boolean wasActive;
        long attackTick=Long.MIN_VALUE;
        long lastGreyHit=Long.MIN_VALUE;
        double attackEnergy=100;
        boolean locked(){return energy.exhausted||StaminaRules.overloadBlocks(energy.load);}
        String action="rest";
        boolean dirty=true;
        StaminaSync.Update sent;
        State(ServerPlayer p){
            position(p);
            var n=p.getPersistentData();
            if(n.contains("hzEnergy")){
                energy.value=StaminaRules.validEnergy(n.getDouble("hzEnergy"));
                energy.exhausted=energy.value<20&&n.getBoolean("hzEnergyLock");
                energy.delay=Math.clamp(n.getInt("hzRestDelay"),0,30);
            }
        }
        void position(ServerPlayer p){x=p.getX();y=p.getY();z=p.getZ();}
        void refresh(ServerPlayer p){
            int revision=p.getInventory().getTimesChanged();
            // Coalesce repeated slot updates during shift-clicks and burst fire.
            if(cadence.refreshLoad(dirty||changes!=revision)){
                energy.load=CarriedLoad.calculate(p);
                changes=revision;cadence.loaded();dirty=false;
            }
        }
        void sync(ServerPlayer p){
            if(p.connection==null||!p.connection.isAcceptingMessages())return;
            int amount=(int)Math.round(energy.value*100),load=(int)Math.round(energy.load*100);
            var update=new StaminaSync.Update(amount,load,locked());
            if(!cadence.shouldSend(!update.equals(sent),sent==null||sent.locked()!=update.locked()))return;
            PacketDistributor.sendToPlayer(p,update);
            sent=update;
            cadence.sent();
        }
        void save(ServerPlayer p){
            var n=p.getPersistentData();
            if(!n.contains("hzEnergy")||n.getDouble("hzEnergy")!=energy.value||
                    n.getInt("hzRestDelay")!=energy.delay||n.getBoolean("hzEnergyLock")!=energy.exhausted){
                n.putDouble("hzEnergy",energy.value);n.putBoolean("hzEnergyLock",energy.exhausted);n.putInt("hzRestDelay",energy.delay);
            }
        }
        void resync(ServerPlayer p){
            position(p);sent=null;dirty=true;attackTick=Long.MIN_VALUE;cadence.resync();
        }
    }
    private static boolean active(Player p){return p.isAlive()&&!p.isSpectator()&&!p.isCreative();}
    private static State state(ServerPlayer p){return states.computeIfAbsent(p,State::new);}
    public static double current(ServerPlayer p){return active(p)?state(p).energy.value:100;}
    public static double balance(ServerPlayer p){return active(p)?state(p).energy.balance():1;}
    public static boolean blocked(Player p){
        if(!active(p))return false;
        return p instanceof ServerPlayer server?state(server).locked():StaminaSync.blocked(p);
    }
    private static int temperature(HealthState h){
        return h.temperature.enabled?StaminaRules.temperature(h.temperature.units/60):0;
    }
    private static double cost(StaminaRules e,HealthState h,boolean movement){
        boolean hurt=movement&&h.limbMedicine<=0&&(h.grade(BodyPart.LEFT_LEG)!=BodyPart.Grade.GREEN
                ||h.grade(BodyPart.RIGHT_LEG)!=BodyPart.Grade.GREEN);
        return StaminaRules.cost(e.load,h.blood,temperature(h),hurt);
    }
    /** Returns the actual payment. Callers decide whether an exhausted action remains possible. */
    public static double spend(ServerPlayer p,double amount,boolean movement){
        if(!active(p)||!Double.isFinite(amount)||amount<=0)return 0;
        State s=state(p);
        s.refresh(p);
        double before=s.energy.value;
        s.energy.drain(amount*cost(s.energy,FieldMedicine.state(p),movement));
        s.save(p);
        if(s.locked())p.setSprinting(false);
        return before-s.energy.value;
    }
    public static double resist(ServerPlayer p){
        if(!active(p))return 1;
        double effort=state(p).energy.resistance();
        spend(p,3,false);
        return effort;
    }
    public static void greyHit(ServerPlayer p){
        if(!active(p)||p.connection==null||!p.connection.isAcceptingMessages())return;
        State s=state(p);
        long now=p.level().getGameTime();
        if(s.lastGreyHit!=Long.MIN_VALUE&&now>=s.lastGreyHit&&now-s.lastGreyHit<12)return;
        s.lastGreyHit=now;
        PacketDistributor.sendToPlayer(p,new StaminaSync.RepeatHit(1));
    }
    public static void invalidate(ServerPlayer p){state(p).dirty=true;}
    @SubscribeEvent public static void equipment(LivingEquipmentChangeEvent e){
        if(e.getEntity() instanceof ServerPlayer p)invalidate(p);
    }
    @SubscribeEvent public static void jump(LivingEvent.LivingJumpEvent e){
        if(e.getEntity() instanceof ServerPlayer p&&!p.isPassenger()&&!p.isInWater())spend(p,5,true);
    }
    @SubscribeEvent(priority=net.neoforged.bus.api.EventPriority.LOWEST)
    public static void attack(AttackEntityEvent e){
        if(e.getEntity() instanceof ServerPlayer p&&active(p)&&!Pockets.gun(p.getMainHandItem())){
            State s=state(p);
            s.attackTick=p.level().getGameTime();
            s.attackEnergy=s.energy.value;
            spend(p,5,false);
        }
    }
    @SubscribeEvent public static void meleeDamage(LivingIncomingDamageEvent event){
        var source=event.getSource();
        if(!(source.getEntity() instanceof ServerPlayer p)||source.getDirectEntity()!=p
                ||!source.is(DamageTypes.PLAYER_ATTACK)||!active(p)||Pockets.gun(p.getMainHandItem()))return;
        State s=state(p);
        // A strike that consumes the last stamina is still a normal strike.
        double before=s.attackTick==p.level().getGameTime()?s.attackEnergy:s.energy.value;
        event.setAmount(event.getAmount()*StaminaRules.meleeMultiplier(before));
    }
    private static void speed(ServerPlayer p,int band){
        var attribute=p.getAttribute(Attributes.MOVEMENT_SPEED);
        if(attribute==null)return;
        var old=attribute.getModifier(OVERLOAD);
        double amount=-.15*band;
        if(old!=null&&(band==0||old.amount()!=amount))attribute.removeModifier(OVERLOAD);
        if(band!=0&&(old==null||old.amount()!=amount))
            attribute.addTransientModifier(new AttributeModifier(OVERLOAD,amount,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    }
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e){
        if(e.getEntity() instanceof ServerPlayer p){State s=states.remove(p);if(s!=null)s.save(p);speed(p,0);}
    }
    @SubscribeEvent public static void dimension(PlayerEvent.PlayerChangedDimensionEvent e){
        if(e.getEntity() instanceof ServerPlayer p)state(p).resync(p);
    }
    @SubscribeEvent public static void login(PlayerEvent.PlayerLoggedInEvent e){
        if(e.getEntity() instanceof ServerPlayer p)state(p).resync(p);
    }
    @SubscribeEvent public static void respawn(PlayerEvent.PlayerRespawnEvent e){
        if(e.getEntity() instanceof ServerPlayer p)state(p).resync(p);
    }
    @SubscribeEvent public static void commands(RegisterCommandsEvent e){
        e.getDispatcher().register(Commands.literal("hzstamina").executes(c->{
            ServerPlayer p=c.getSource().getPlayerOrException();
            State s=state(p);StaminaRules r=s.energy;
            String report=String.format(Locale.ROOT,"HZSurvival: %.2f/100 | load +%.2f%% | active=%s | blocked=%s | sprint=%s | action=%s | rest=%d ticks",
                r.value,r.load,active(p),s.locked(),p.isSprinting(),s.action,r.delay);
            c.getSource().sendSuccess(()->Component.literal(report),false);
            return 1;
        }));
    }
    @SubscribeEvent public static void tick(PlayerTickEvent.Post event){
        if(!(event.getEntity() instanceof ServerPlayer p)||!p.isAlive())return;
        State s=state(p);
        StaminaRules e=s.energy;
        s.cadence.tick();
        if(!Double.isFinite(e.value)){e.value=100;e.exhausted=false;e.delay=0;s.resync(p);}
        boolean isActive=active(p);
        if(s.wasActive!=isActive){s.wasActive=isActive;s.resync(p);}
        double x=p.getX()-s.x,y=p.getY()-s.y,z=p.getZ()-s.z;
        s.position(p);
        if(!isActive){
            e.value=100;e.exhausted=false;e.delay=0;e.load=0;s.dirty=true;s.action="inactive";
        }else{
            s.refresh(p);
            boolean travel=!p.isPassenger()&&!p.isFallFlying()&&!(p.getAbilities().mayfly&&p.getAbilities().flying);
            boolean moving=travel&&x*x+z*z>1e-5;
            boolean swim=travel&&p.isSwimming()&&p.isInWater()&&(moving||Math.abs(y)>.003);
            if(s.locked()&&p.isSprinting())p.setSprinting(false);
            if(!e.exhausted&&(swim||moving&&p.isSprinting())){
                s.action=swim?"swimming":"sprint";
                spend(p,(swim?5.0:4.0)/20,true);
            }else {
                s.action=moving?"walk":"rest";
                if(e.value<100){
                    HealthState h=FieldMedicine.state(p);
                    e.rest(moving,StaminaRules.recovery(e.load,h.blood,temperature(h)));
                }
            }
        }
        speed(p,isActive?StaminaRules.overload(e.load):0);
        s.save(p);
        s.sync(p);
    }
}


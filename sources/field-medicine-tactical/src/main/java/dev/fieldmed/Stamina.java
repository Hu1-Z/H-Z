package dev.fieldmed;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** Server thread only. No strong player refs in cached state. */
@EventBusSubscriber(modid="fieldmed")
public final class Stamina {
    private Stamina(){}
    private static final Map<ServerPlayer,State> states=new WeakHashMap<>();
    private static final class State {
        final StaminaRules energy=new StaminaRules();
        double x,y,z;
        int checked=-20,changes=-1,lastSync=-100;
        boolean dirty=true;
        StaminaSync.Update sent;
        State(ServerPlayer p){
            position(p);
            var n=p.getPersistentData();
            if(n.contains("hzEnergy")){
                energy.value=Math.clamp(n.getDouble("hzEnergy"),0,100);
                energy.exhausted=energy.value<20&&n.getBoolean("hzEnergyLock");
                energy.delay=Math.clamp(n.getInt("hzRestDelay"),0,30);
            }
        }
        void position(ServerPlayer p){x=p.getX();y=p.getY();z=p.getZ();}
        void refresh(ServerPlayer p){
            int revision=p.getInventory().getTimesChanged();
            // Coalesce repeated slot updates during shift-clicks and burst fire.
            int age=p.tickCount-checked;
            if(age>=20||age>=2&&(dirty||changes!=revision)){
                energy.load=CarriedLoad.calculate(p);
                changes=revision;checked=p.tickCount;dirty=false;
            }
        }
        void sync(ServerPlayer p){
            if(sent!=null&&sent.locked()==energy.exhausted&&p.tickCount-lastSync<4)return;
            lastSync=p.tickCount;
            int amount=(int)Math.round(energy.value*100),load=(int)Math.round(energy.load*100);
            if(sent!=null&&sent.amount()==amount&&sent.load()==load&&sent.locked()==energy.exhausted)return;
            sent=new StaminaSync.Update(amount,load,energy.exhausted);
            PacketDistributor.sendToPlayer(p,sent);
        }
    }
    private static boolean active(Player p){return p.isAlive()&&!p.isSpectator()&&!p.isCreative();}
    private static State state(ServerPlayer p){return states.computeIfAbsent(p,State::new);}
    public static double current(ServerPlayer p){return active(p)?state(p).energy.value:100;}
    public static double balance(ServerPlayer p){return active(p)?state(p).energy.balance():1;}
    public static boolean blocked(Player p){
        if(!active(p))return false;
        return p instanceof ServerPlayer server?state(server).energy.exhausted:p.getPersistentData().getBoolean("hzExhausted");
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
        if(s.energy.exhausted)p.setSprinting(false);
        return before-s.energy.value;
    }
    public static double resist(ServerPlayer p){
        if(!active(p))return 1;
        double effort=state(p).energy.resistance();
        spend(p,3,false);
        return effort;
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
        if(e.getEntity() instanceof ServerPlayer p&&!Pockets.gun(p.getMainHandItem()))spend(p,5,false);
    }
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e){
        if(e.getEntity() instanceof ServerPlayer p)states.remove(p);
    }
    @SubscribeEvent public static void dimension(PlayerEvent.PlayerChangedDimensionEvent e){
        if(e.getEntity() instanceof ServerPlayer p){State s=state(p);s.position(p);s.sent=null;s.dirty=true;}
    }
    @SubscribeEvent public static void tick(PlayerTickEvent.Post event){
        if(!(event.getEntity() instanceof ServerPlayer p)||!p.isAlive())return;
        State s=state(p);
        StaminaRules e=s.energy;
        double x=p.getX()-s.x,y=p.getY()-s.y,z=p.getZ()-s.z;
        s.position(p);
        if(!active(p)){
            e.value=100;e.exhausted=false;e.delay=0;e.load=0;s.dirty=true;
        }else{
            s.refresh(p);
            boolean travel=!p.isPassenger()&&!p.isFallFlying()&&!p.getAbilities().flying;
            boolean moving=travel&&x*x+z*z>1e-5;
            boolean swim=travel&&p.isSwimming()&&p.isInWater()&&(moving||Math.abs(y)>.003);
            if(e.exhausted&&p.isSprinting())p.setSprinting(false);
            if(!e.exhausted&&(swim||moving&&p.isSprinting())){
                spend(p,(swim?5.0:4.0)/20,true);
            }else if(e.value<100){
                HealthState h=FieldMedicine.state(p);
                e.rest(moving,StaminaRules.recovery(e.load,h.blood,temperature(h)));
            }
        }
        var n=p.getPersistentData();
        if(!n.contains("hzEnergy")||n.getDouble("hzEnergy")!=e.value||n.getInt("hzRestDelay")!=e.delay||n.getBoolean("hzEnergyLock")!=e.exhausted){
            n.putDouble("hzEnergy",e.value);n.putBoolean("hzEnergyLock",e.exhausted);n.putInt("hzRestDelay",e.delay);
        }
        s.sync(p);
    }
}

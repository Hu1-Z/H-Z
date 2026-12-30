package dev.hz.undead;

import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Fictional in-game throwable; the flight is a normal tracked entity, not a viewmodel animation. */
final class RaidGrenade extends ThrowableItemProjectile{
    private static final DeferredRegister<EntityType<?>> TYPES=DeferredRegister.create(Registries.ENTITY_TYPE,"hzundead");
    static final Supplier<EntityType<RaidGrenade>> TYPE=TYPES.register("can_grenade",()->EntityType.Builder.<RaidGrenade>of(RaidGrenade::new,MobCategory.MISC)
        .sized(.30f,.38f).clientTrackingRange(8).updateInterval(1).noSummon().build("hzundead:can_grenade"));
    static final int WINDUP=56;
    private int age;
    private boolean landed;
    RaidGrenade(EntityType<? extends RaidGrenade> type,Level world){super(type,world);}
    static void register(IEventBus bus){TYPES.register(bus);}
    @Override protected Item getDefaultItem(){return UndeadItems.CAN_GRENADE.get();}
    @Override protected void onHit(HitResult result){
        if(level() instanceof ServerLevel){landed=true;setDeltaMovement(Vec3.ZERO);setNoGravity(true);}
    }
    @Override public void tick(){
        super.tick();
        if(!(level() instanceof ServerLevel l))return;
        if(landed)setDeltaMovement(Vec3.ZERO);
        if(++age>=60){
            BlockPos center=blockPosition();
            java.util.Set<BlockPos> bags=new java.util.HashSet<>(),claims=new java.util.HashSet<>();
            for(BlockPos b:BlockPos.betweenClosed(center.offset(-1,-1,-1),center.offset(1,1,1))){
                if(!l.hasChunkAt(b))continue;
                if(ProtectionBlocks.tier(l.getBlockState(b))>=0&&getOwner() instanceof ServerPlayer owner){
                    BlockPos claim=HearthData.get(l).claimAt(b);if(claim!=null&&claims.add(claim))RaidCharges.registerRaid(l,claim,owner.getUUID());
                }
                ProtectionBlocks.damage(l,b,25); // provisional low-tier gameplay balance
                RaidBags.Bag bag=RaidBags.get(l).at(b);
                if(bag!=null&&bags.add(bag.head()))RaidBags.damage(l,bag.head(),25);
            }
            l.playSound(null,center,SoundEvents.GENERIC_EXPLODE.value(),SoundSource.BLOCKS,1.5f,1.1f);
            RaidPropNetwork.burst(l,position(),1.5f);
            discard();
        }
    }
    @Override protected void addAdditionalSaveData(CompoundTag n){super.addAdditionalSaveData(n);n.putInt("hzAge",age);n.putBoolean("hzLanded",landed);}
    @Override protected void readAdditionalSaveData(CompoundTag n){super.readAdditionalSaveData(n);age=Math.max(0,n.getInt("hzAge"));landed=n.getBoolean("hzLanded");if(landed)setNoGravity(true);}
    static final class GrenadeItem extends Item{
        GrenadeItem(){super(new Item.Properties().stacksTo(4));}
        @Override public InteractionResultHolder<ItemStack> use(Level l,Player p,InteractionHand hand){
            ItemStack stack=p.getItemInHand(hand);
            if(hand!=InteractionHand.MAIN_HAND||p.isSpectator()||!p.isAlive())return InteractionResultHolder.fail(stack);
            if(p instanceof ServerPlayer server&&(!Hearths.overworld(server.serverLevel())||Raids.busy(server.getUUID())||Hearths.isCapturing(server.getUUID())))return InteractionResultHolder.fail(stack);
            p.startUsingItem(hand);return InteractionResultHolder.consume(stack);
        }
        @Override public int getUseDuration(ItemStack s,LivingEntity entity){return WINDUP;}
        @Override public void onUseTick(Level l,LivingEntity entity,ItemStack s,int remaining){
            if(entity instanceof ServerPlayer p&&(WINDUP-remaining)%10==0)
                RaidVisualNetwork.send(p,p.blockPosition(),(byte)3,WINDUP-remaining,WINDUP,Direction.UP,Vec3.ZERO);
        }
        @Override public ItemStack finishUsingItem(ItemStack s,Level l,LivingEntity entity){
            if(entity instanceof ServerPlayer p&&l instanceof ServerLevel server){
                RaidGrenade g=new RaidGrenade(TYPE.get(),server);g.setOwner(p);g.setPos(p.getX(),p.getEyeY()-.15,p.getZ());
                g.shootFromRotation(p,p.getXRot(),p.getYRot(),0,1.0f,0);
                if(server.addFreshEntity(g)&&!p.isCreative())s.shrink(1);
                RaidVisualNetwork.send(p,p.blockPosition(),RaidVisualNetwork.STOP,0,0,Direction.UP,Vec3.ZERO);
                p.getCooldowns().addCooldown(this,12);
            }
            return s;
        }
        @Override public void releaseUsing(ItemStack s,Level l,LivingEntity entity,int remaining){
            if(entity instanceof ServerPlayer p)RaidVisualNetwork.send(p,p.blockPosition(),RaidVisualNetwork.STOP,0,0,Direction.UP,Vec3.ZERO);
        }
    }
}

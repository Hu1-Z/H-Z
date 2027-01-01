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
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import java.util.UUID;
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
    static final int WINDUP=14, ORIGINAL_MOTION_TICKS=56;
    private int age;
    private boolean landed;
    private BlockPos attachedBlock;
    private UUID attachedEntity;
    private Vec3 anchor;
    private static Vec3 surfacePoint(BlockHitResult hit){
        // Keep the entire can outside the collision surface, not on its inner edge.
        var face=hit.getDirection();
        return hit.getLocation().add(face.getStepX()*.19,face.getStepY()*.19,face.getStepZ()*.19);
    }
    RaidGrenade(EntityType<? extends RaidGrenade> type,Level world){super(type,world);}
    static void register(IEventBus bus){TYPES.register(bus);}
    @Override protected Item getDefaultItem(){return UndeadItems.CAN_GRENADE.get();}
    @Override protected void onHit(HitResult result){
        if(!(level() instanceof ServerLevel)||landed||result.getType()==HitResult.Type.MISS)return;
        if(result instanceof BlockHitResult hit){
            attachedBlock=hit.getBlockPos().immutable();anchor=surfacePoint(hit);
            setPos(anchor.x,anchor.y,anchor.z);
        }else if(result instanceof EntityHitResult hit){
            var target=hit.getEntity();
            if(target==getOwner()||target.isRemoved())return;
            attachedEntity=target.getUUID();
            anchor=hit.getLocation().subtract(target.position());
            Vec3 point=target.position().add(anchor);
            setPos(point.x,point.y,point.z);
        }else return;
        landed=true;setDeltaMovement(Vec3.ZERO);setNoGravity(true);
    }
    private void follow(ServerLevel l){
        if(!landed)return;
        Vec3 point=anchor;
        if(attachedEntity!=null){
            var target=l.getEntity(attachedEntity);
            if(target==null||target.isRemoved()||!target.isAlive()){detach();return;}
            point=target.position().add(anchor);
        }else if(attachedBlock!=null&&l.hasChunkAt(attachedBlock)&&l.getBlockState(attachedBlock).isAir()){
            detach();return;
        }
        if(point!=null)setPos(point.x,point.y,point.z);
        setDeltaMovement(Vec3.ZERO);setNoGravity(true);
    }
    private void detach(){
        landed=false;anchor=null;attachedEntity=null;attachedBlock=null;setNoGravity(false);
    }
    @Override public void tick(){
        if(level() instanceof ServerLevel l&&landed)follow(l);
        super.tick();
        if(!(level() instanceof ServerLevel l))return;
        // Projectile.tick may still integrate its previous velocity on the collision tick.
        // Reapply the authoritative attachment before calculating the detonation location.
        follow(l);
        if(++age>=60){
            BlockPos center=blockPosition();
            java.util.Set<BlockPos> bags=new java.util.HashSet<>(),claims=new java.util.HashSet<>();
            for(BlockPos b:BlockPos.betweenClosed(center.offset(-1,-1,-1),center.offset(1,1,1))){
                if(!l.hasChunkAt(b))continue;
                if(ProtectionBlocks.tier(l.getBlockState(b))>=0&&getOwner() instanceof ServerPlayer owner){
                    BlockPos claim=HearthData.get(l).claimAt(b);if(claim!=null&&claims.add(claim))RaidCharges.registerRaid(l,claim,owner.getUUID());
                }
                ProtectionBlocks.damage(l,b,FortificationRules.CAN_GRENADE);
                RaidBags.Bag bag=RaidBags.get(l).at(b);
                if(bag!=null&&bags.add(bag.head()))RaidBags.damage(l,bag.head(),FortificationRules.CAN_GRENADE);
            }
            RaidExplosion.detonate(l,this,position(),2.5f);
            discard();
        }
    }
    @Override public void addAdditionalSaveData(CompoundTag n){
        super.addAdditionalSaveData(n);n.putInt("hzAge",age);n.putBoolean("hzLanded",landed);
        if(landed&&anchor!=null){
            n.putDouble("hzAnchorX",anchor.x);n.putDouble("hzAnchorY",anchor.y);n.putDouble("hzAnchorZ",anchor.z);
            if(attachedBlock!=null)n.putLong("hzBlock",attachedBlock.asLong());
            if(attachedEntity!=null)n.putUUID("hzEntity",attachedEntity);
        }
    }
    @Override public void readAdditionalSaveData(CompoundTag n){
        super.readAdditionalSaveData(n);age=Math.max(0,n.getInt("hzAge"));landed=n.getBoolean("hzLanded");
        if(landed){
            anchor=n.contains("hzAnchorX")?new Vec3(n.getDouble("hzAnchorX"),n.getDouble("hzAnchorY"),n.getDouble("hzAnchorZ")):position();
            if(n.contains("hzBlock"))attachedBlock=BlockPos.of(n.getLong("hzBlock"));
            if(n.hasUUID("hzEntity"))attachedEntity=n.getUUID("hzEntity");
            if(!Double.isFinite(anchor.x)||!Double.isFinite(anchor.y)||!Double.isFinite(anchor.z)){detach();return;}
            setNoGravity(true);setDeltaMovement(Vec3.ZERO);
        }
    }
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
            if(entity instanceof ServerPlayer p&&(WINDUP-remaining)%4==0)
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

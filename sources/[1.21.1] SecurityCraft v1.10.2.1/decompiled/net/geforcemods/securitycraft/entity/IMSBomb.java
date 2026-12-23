package net.geforcemods.securitycraft.entity;

import net.geforcemods.securitycraft.ConfigHandler;
import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.api.Owner;
import net.geforcemods.securitycraft.blockentities.IMSBlockEntity;
import net.geforcemods.securitycraft.misc.ModuleType;
import net.geforcemods.securitycraft.util.BlockUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Entity.MovementEmission;
import net.minecraft.world.entity.projectile.Fireball;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;

public class IMSBomb extends Fireball {
   private static final EntityDataAccessor<Owner> OWNER = SynchedEntityData.defineId(IMSBomb.class, Owner.getSerializer());
   private static final EntityDataAccessor<Integer> LAUNCH_TIME = SynchedEntityData.defineId(IMSBomb.class, EntityDataSerializers.INT);
   private int ticksFlying = 0;
   private boolean launching = true;
   private boolean isFast;
   private Vec3 upwardsSpeed;

   public IMSBomb(EntityType<IMSBomb> type, Level level) {
      super((EntityType)SCContent.IMS_BOMB_ENTITY.get(), level);
   }

   public IMSBomb(Level level, double x, double y, double z, Vec3 acceleration, int height, IMSBlockEntity be) {
      super((EntityType)SCContent.IMS_BOMB_ENTITY.get(), x, y, z, acceleration, level);
      Owner owner = be.getOwner();
      this.entityData.set(OWNER, new Owner(owner.getName(), owner.getUUID()));
      this.entityData.set(LAUNCH_TIME, height * 3);
      this.isFast = be.isModuleEnabled(ModuleType.SPEED);
   }

   public void tick() {
      if (!this.launching) {
         super.tick();
      } else if (this.ticksFlying < this.getLaunchTime()) {
         if (this.upwardsSpeed == null) {
            this.upwardsSpeed = new Vec3(0.0, this.isFast ? 0.66F : 0.33F, 0.0);
         }

         this.ticksFlying = this.ticksFlying + (this.isFast ? 2 : 1);
         this.move(MoverType.SELF, this.upwardsSpeed);
      } else {
         this.launching = false;
      }
   }

   protected void onHit(HitResult result) {
      if (!this.level().isClientSide
         && result.getType() == Type.BLOCK
         && this.level().getBlockState(((BlockHitResult)result).getBlockPos()).getBlock() != SCContent.IMS.get()) {
         BlockPos impactPos = ((BlockHitResult)result).getBlockPos();
         this.level()
            .explode(
               this,
               impactPos.getX(),
               impactPos.getY() + 1.0,
               impactPos.getZ(),
               ConfigHandler.SERVER.smallerMineExplosion.get() ? 3.5F : 7.0F,
               (Boolean)ConfigHandler.SERVER.shouldSpawnFire.get(),
               BlockUtils.getExplosionInteraction()
            );
         this.discard();
      }
   }

   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putInt("ticksFlying", this.ticksFlying);
      tag.putBoolean("launching", this.launching);
      tag.putBoolean("isFast", this.isFast);
   }

   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      this.ticksFlying = tag.getInt("ticksFlying");
      this.launching = tag.getBoolean("launching");
      this.isFast = tag.getBoolean("isFast");
   }

   public Owner getSCOwner() {
      return (Owner)this.entityData.get(OWNER);
   }

   public int getLaunchTime() {
      return (Integer)this.entityData.get(LAUNCH_TIME);
   }

   protected void defineSynchedData(Builder builder) {
      super.defineSynchedData(builder);
      builder.define(OWNER, new Owner());
      builder.define(LAUNCH_TIME, 0);
   }

   protected float getInertia() {
      return this.isFast ? 1.5F : 1.0F;
   }

   public boolean ignoreExplosion(Explosion explosion) {
      return true;
   }

   protected MovementEmission getMovementEmission() {
      return MovementEmission.NONE;
   }

   public boolean isPickable() {
      return false;
   }

   public float getPickRadius() {
      return 0.3F;
   }

   public Packet<ClientGamePacketListener> getAddEntityPacket(ServerEntity serverEntity) {
      return new ClientboundAddEntityPacket(this, serverEntity);
   }
}

package noppes.npcs.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class EntityChairMount extends Entity {
   public EntityChairMount(EntityType type, Level world) {
      super(type, world);
   }

   public Vec3 getPassengerAttachmentPoint(Entity entity, EntityDimensions dimensions, float partialTick) {
      return new Vec3(0.0, 0.5, 0.0);
   }

   protected void defineSynchedData(Builder builder) {
   }

   public void baseTick() {
      super.baseTick();
      if (this.level() != null && !this.level().isClientSide && this.getPassengers().isEmpty()) {
         this.discard();
      }
   }

   public boolean isInvulnerableTo(DamageSource source) {
      return true;
   }

   public Packet<ClientGamePacketListener> getAddEntityPacket(ServerEntity entity) {
      return new ClientboundAddEntityPacket(this, entity, 0);
   }

   public boolean isInvisible() {
      return true;
   }

   public void move(MoverType type, Vec3 vec) {
   }

   public void load(CompoundTag tagCompound) {
   }

   protected void readAdditionalSaveData(CompoundTag compound) {
   }

   protected void addAdditionalSaveData(CompoundTag compound) {
   }

   public CompoundTag saveWithoutId(CompoundTag tagCompound) {
      return tagCompound;
   }

   public boolean canBeCollidedWith() {
      return false;
   }

   public boolean isPushable() {
      return false;
   }

   public boolean causeFallDamage(float distance, float damageMultiplier, DamageSource source) {
      return false;
   }

   @OnlyIn(Dist.CLIENT)
   public void lerpTo(double p_70056_1_, double p_70056_3_, double p_70056_5_, float p_70056_7_, float p_70056_8_, int p_70056_9_) {
      this.setPos(p_70056_1_, p_70056_3_, p_70056_5_);
      this.setRot(p_70056_7_, p_70056_8_);
   }
}

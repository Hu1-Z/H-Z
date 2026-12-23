package net.geforcemods.securitycraft.entity;

import net.geforcemods.securitycraft.ConfigHandler;
import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.util.BlockUtils;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Entity.MovementEmission;
import net.minecraft.world.level.Level;

public class BouncingBetty extends Entity {
   private int fuse;

   public BouncingBetty(EntityType<BouncingBetty> type, Level level) {
      super(type, level);
      this.setFuse(15);
   }

   public BouncingBetty(Level level, double x, double y, double z) {
      this((EntityType<BouncingBetty>)SCContent.BOUNCING_BETTY_ENTITY.get(), level);
      this.moveTo(x, y, z);
      double f = Math.random() * Math.PI * 2.0;
      this.setDeltaMovement(Math.sin(f) * 0.02, 0.2F, Math.cos(f) * 0.02);
   }

   protected void defineSynchedData(Builder builder) {
   }

   protected MovementEmission getMovementEmission() {
      return MovementEmission.NONE;
   }

   public boolean isPickable() {
      return !this.isRemoved();
   }

   public void tick() {
      this.xo = this.getX();
      this.yo = this.getY();
      this.zo = this.getZ();
      this.setDeltaMovement(this.getDeltaMovement().add(0.0, -0.04F, 0.0));
      this.move(MoverType.SELF, this.getDeltaMovement());
      this.setDeltaMovement(this.getDeltaMovement().multiply(0.98F, 0.98F, 0.98F));
      if (this.onGround()) {
         this.setDeltaMovement(this.getDeltaMovement().multiply(0.7F, 0.7F, -0.5));
      }

      if (this.fuse-- <= 0 && !this.level().isClientSide) {
         this.discard();
         this.explode();
      } else if (this.level().isClientSide) {
         this.level().addParticle(ParticleTypes.SMOKE, false, this.getX(), this.getY() + 0.5, this.getZ(), 0.0, 0.0, 0.0);
      }
   }

   private void explode() {
      this.level()
         .explode(
            this,
            this.getX(),
            this.getY(),
            this.getZ(),
            ConfigHandler.SERVER.smallerMineExplosion.get() ? 3.0F : 6.0F,
            (Boolean)ConfigHandler.SERVER.shouldSpawnFire.get(),
            BlockUtils.getExplosionInteraction()
         );
   }

   protected void addAdditionalSaveData(CompoundTag tag) {
      tag.putByte("Fuse", (byte)this.getFuse());
   }

   protected void readAdditionalSaveData(CompoundTag tag) {
      this.setFuse(tag.getByte("Fuse"));
   }

   public Packet<ClientGamePacketListener> getAddEntityPacket(ServerEntity serverEntity) {
      return new ClientboundAddEntityPacket(this, serverEntity);
   }

   public void setFuse(int fuse) {
      this.fuse = fuse;
   }

   public int getFuse() {
      return this.fuse;
   }
}

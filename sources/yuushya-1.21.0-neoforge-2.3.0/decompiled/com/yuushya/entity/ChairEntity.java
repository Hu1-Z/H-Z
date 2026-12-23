package com.yuushya.entity;

import com.yuushya.registries.YuushyaRegistries;
import dev.architectury.networking.NetworkManager;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public class ChairEntity extends Entity {
   public static final float HEIGHT = 0.02F;
   public static final float WIDTH = 0.4F;
   private int checkTick = 0;

   public ChairEntity(EntityType<?> entityType, Level level) {
      super(entityType, level);
      this.setInvulnerable(true);
   }

   public ChairEntity(Level level, double x, double y, double z) {
      this((EntityType<?>)YuushyaRegistries.CHAIR_ENTITY.get(), level);
      this.setPos(x, y, z);
      this.xo = x;
      this.yo = y;
      this.zo = z;
   }

   public void tick() {
      if (!this.level().isClientSide) {
         if (this.getPassengers().isEmpty()) {
            this.remove(RemovalReason.KILLED);
         } else if (this.checkTick == 0 && !ChairEntityUtils.isValidityLocation(this.level(), this.position(), ((Entity)this.getPassengers().get(0)).getPose())
            )
          {
            this.remove(RemovalReason.KILLED);
         }

         this.checkTick++;
         this.checkTick &= 15;
      }

      super.tick();
   }

   @NotNull
   protected Vec3 getPassengerAttachmentPoint(Entity entity, EntityDimensions dimensions, float scale) {
      float legacy = this.getEyeHeight() - 0.25F;
      boolean bl = entity instanceof Villager || entity instanceof WanderingTrader;
      return new Vec3(0.0, bl ? legacy : legacy + 0.1875F, 0.0);
   }

   protected void defineSynchedData(Builder builder) {
   }

   protected void readAdditionalSaveData(CompoundTag compound) {
   }

   protected void addAdditionalSaveData(CompoundTag compound) {
   }

   public Packet<ClientGamePacketListener> getAddEntityPacket(ServerEntity entity) {
      return NetworkManager.createAddEntityPacket(this, entity);
   }
}

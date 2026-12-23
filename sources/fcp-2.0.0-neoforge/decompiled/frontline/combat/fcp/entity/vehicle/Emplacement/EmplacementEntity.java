package frontline.combat.fcp.entity.vehicle.Emplacement;

import com.atsuishio.superbwarfare.data.gun.AmmoConsumer;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModSounds;
import frontline.combat.fcp.entity.vehicle.CamoEmplacementEntity;
import java.util.List;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public abstract class EmplacementEntity extends CamoEmplacementEntity {
   public static final EntityDataAccessor<Boolean> LOADED = SynchedEntityData.defineId(EmplacementEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Integer> RELOAD_COOLDOWN = SynchedEntityData.defineId(EmplacementEntity.class, EntityDataSerializers.INT);
   private Vec3 lockPos;

   public EmplacementEntity(EntityType<? extends VehicleEntity> type, Level world) {
      super(type, world);
   }

   @Override
   protected void defineSynchedData(Builder builder) {
      super.defineSynchedData(builder);
      builder.define(LOADED, false);
      builder.define(RELOAD_COOLDOWN, 0);
   }

   public boolean isLoaded() {
      return (Boolean)this.entityData.get(LOADED);
   }

   public void setLoaded(boolean v) {
      this.entityData.set(LOADED, v);
   }

   public int getReloadCooldown() {
      return (Integer)this.entityData.get(RELOAD_COOLDOWN);
   }

   public void setReloadCooldown(int v) {
      this.entityData.set(RELOAD_COOLDOWN, v);
   }

   @Override
   public void addAdditionalSaveData(CompoundTag c) {
      super.addAdditionalSaveData(c);
      c.putBoolean("Loaded", this.isLoaded());
      c.putInt("ReloadCoolDown", this.getReloadCooldown());
   }

   @Override
   public void readAdditionalSaveData(CompoundTag c) {
      super.readAdditionalSaveData(c);
      if (c.contains("Loaded")) {
         this.setLoaded(c.getBoolean("Loaded"));
      }

      if (c.contains("ReloadCoolDown")) {
         this.setReloadCooldown(c.getInt("ReloadCoolDown"));
      }
   }

   private int reloadCoolDownTicks() {
      int rpm = this.vehicleWeaponRpm(0);
      return rpm <= 0 ? 20 : (int)Math.ceil(20.0F / (rpm / 60.0F));
   }

   public boolean isPushable() {
      return false;
   }

   public void push(double x, double y, double z) {
   }

   public void push(Entity entity) {
   }

   @Override
   public void tick() {
      super.tick();
      this.tickEmplacementReload(0);
      if (this.lockPos == null) {
         this.lockPos = new Vec3(this.getX(), this.getY(), this.getZ());
      } else if (this.getX() != this.lockPos.x || this.getZ() != this.lockPos.z) {
         this.setPos(this.lockPos.x, this.getY(), this.lockPos.z);
         this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
      }
   }

   protected boolean needsManualReload() {
      return true;
   }

   protected boolean loadsFromHeldItemOnly() {
      return false;
   }

   @Override
   public InteractionResult interact(Player player, InteractionHand hand) {
      if (!this.needsManualReload()) {
         return super.interact(player, hand);
      }

      GunData gunData = this.getGunData(0);
      if (gunData != null && !gunData.useBackpackAmmo() && (Integer)gunData.get(GunProp.MAGAZINE) > 1) {
         return super.interact(player, hand);
      }

      if (gunData != null) {
         ItemStack stack = player.getMainHandItem();
         if (gunData.hasEnoughAmmoToShoot(player)) {
            this.setLoaded(true);
            return super.interact(player, hand);
         }

         if (!this.isLoaded()) {
            List<AmmoConsumer> consumers = (List<AmmoConsumer>)gunData.get(GunProp.AMMO_CONSUMER);
            int matchIndex = -1;

            for (int i = 0; i < consumers.size(); i++) {
               if (consumers.get(i).isAmmoItem(stack)) {
                  matchIndex = i;
                  break;
               }
            }

            if (matchIndex < 0) {
               return super.interact(player, hand);
            }

            int coolDown = this.reloadCoolDownTicks();
            if (this.level() instanceof ServerLevel serverLevel && this.getReloadCooldown() == 0) {
               int idx = matchIndex;
               if (this.loadsFromHeldItemOnly()) {
                  this.modifyGunData(0, data -> {
                     data.changeAmmoConsumer(idx, player);
                     data.ammo.set((Integer)data.get(GunProp.MAGAZINE));
                  });
                  if (!player.isCreative()) {
                     stack.shrink(1);
                  }
               } else {
                  this.modifyGunData(0, data -> {
                     data.changeAmmoConsumer(idx, player);
                     data.reloadAmmo(player, false);
                  });
               }

               this.setLoaded(true);
               serverLevel.playSound(
                  null, this.blockPosition(), (SoundEvent)ModSounds.TYPE_63_RELOAD.get(), SoundSource.PLAYERS, 1.0F, this.random.nextFloat() * 0.1F + 0.9F
               );
            } else {
               player.displayClientMessage(
                  Component.literal(String.format("%.1f / %.1f", (coolDown - this.getReloadCooldown()) / 20.0F, coolDown / 20.0F)), true
               );
            }
         } else {
            this.setLoaded(false);
         }

         return InteractionResult.SUCCESS;
      } else {
         return super.interact(player, hand);
      }
   }

   public void baseTick() {
      super.baseTick();
      int cd = this.getReloadCooldown();
      if (cd > 0 && !this.level().isClientSide()) {
         this.setReloadCooldown(cd - 1);
      }
   }

   public void vehicleShoot(LivingEntity living, UUID uuid, Vec3 targetPos) {
      super.vehicleShoot(living, uuid, targetPos);
      this.setReloadCooldown(this.reloadCoolDownTicks());
   }
}

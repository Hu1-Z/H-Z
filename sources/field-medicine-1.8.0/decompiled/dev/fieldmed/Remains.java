package dev.fieldmed;

import java.util.Optional;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class Remains extends Entity {
   public static final int CAPACITY = 108;
   private static final EntityDataAccessor<Optional<UUID>> SKIN = SynchedEntityData.defineId(Remains.class, EntityDataSerializers.OPTIONAL_UUID);
   public final SimpleContainer inventory = new SimpleContainer(108);
   long born;

   public Remains(EntityType<? extends Remains> var1, Level var2) {
      super(var1, var2);
   }

   public boolean body() {
      return this.getType() == Kit.BODY.get();
   }

   public UUID skin() {
      return ((Optional)this.entityData.get(SKIN)).orElse(this.getUUID());
   }

   void fall(Player var1) {
      this.born = this.level().getGameTime();
      this.moveTo(var1.getX(), var1.getY(), var1.getZ(), var1.getYRot(), 0.0F);
      this.setDeltaMovement(var1.getDeltaMovement().scale(0.7).add(var1.getLookAngle().scale(-0.15)).add(0.0, 0.12, 0.0));
      this.entityData.set(SKIN, Optional.of(var1.getUUID()));
   }

   protected void defineSynchedData(Builder var1) {
      var1.define(SKIN, Optional.empty());
   }

   public boolean isPickable() {
      return !this.body();
   }

   public boolean isAttackable() {
      return false;
   }

   public boolean isPushable() {
      return false;
   }

   public InteractionResult interact(Player var1, InteractionHand var2) {
      if (!this.body() && !var1.isSpectator() && !var1.isCreative() && !(var1.distanceToSqr(this) > 25.0)) {
         if (var1 instanceof ServerPlayer var3 && Kit.target(var3, false) == this) {
            Kit.open(var3, this);
         }

         return InteractionResult.sidedSuccess(this.level().isClientSide);
      } else {
         return InteractionResult.PASS;
      }
   }

   public void tick() {
      super.tick();
      Level var2;
      if ((var2 = this.level()) instanceof ServerLevel) {
         ServerLevel var1 = (ServerLevel)var2;
         long var3 = this.body() ? 600L : Kit.get(var1).minutes * 1200L;
         if (var1.getGameTime() - this.born < var3 && (this.body() || !this.inventory.isEmpty())) {
            Vec3 var5 = this.getDeltaMovement().add(0.0, -0.04, 0.0);
            this.move(MoverType.SELF, var5);
            double var6 = this.onGround() ? 0.6 : 0.98;
            this.setDeltaMovement(var5.multiply(var6, this.onGround() ? 0.0 : 0.98, var6));
         } else {
            this.discard();
         }
      }
   }

   protected void addAdditionalSaveData(CompoundTag var1) {
      var1.putLong("born", this.born);
      if (this.body()) {
         var1.putUUID("skin", this.skin());
      }

      ListTag var2 = new ListTag();

      for (int var3 = 0; var3 < 108; var3++) {
         ItemStack var4 = this.inventory.getItem(var3);
         if (!var4.isEmpty()) {
            CompoundTag var5 = new CompoundTag();
            var5.putInt("slot", var3);
            var5.put("stack", var4.save(this.registryAccess()));
            var2.add(var5);
         }
      }

      var1.put("items", var2);
   }

   protected void readAdditionalSaveData(CompoundTag var1) {
      this.born = var1.getLong("born");
      if (var1.hasUUID("skin")) {
         this.entityData.set(SKIN, Optional.of(var1.getUUID("skin")));
      }

      for (Tag var2 : var1.getList("items", 10)) {
         CompoundTag var4 = (CompoundTag)var2;
         int var5 = var4.getInt("slot");
         if (var5 >= 0 && var5 < 108) {
            this.inventory.setItem(var5, ItemStack.parseOptional(this.registryAccess(), var4.getCompound("stack")));
         }
      }
   }
}

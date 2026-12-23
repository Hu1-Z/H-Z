package me.xjqsh.lrtactical.entity;

import java.util.Optional;
import java.util.function.Predicate;
import me.xjqsh.lrtactical.api.item.IThrowable;
import me.xjqsh.lrtactical.compat.sable.SableIntegration;
import me.xjqsh.lrtactical.init.ModItems;
import me.xjqsh.lrtactical.init.ModSounds;
import me.xjqsh.lrtactical.item.throwable.EntityData;
import me.xjqsh.lrtactical.network.NetworkHandler;
import me.xjqsh.lrtactical.network.message.SCustomSound;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.neoforged.neoforge.entity.IEntityWithComplexSpawn;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public abstract class ThrowableItemEntity extends Projectile implements IEntityWithComplexSpawn {
   private static final EntityDataAccessor<ItemStack> DATA_ITEM_STACK = SynchedEntityData.defineId(ThrowableItemEntity.class, EntityDataSerializers.ITEM_STACK);
   private int life = 100;
   private float gravity = 0.07F;
   private double bounceFactor = 0.75;
   private boolean shouldBounce = true;
   private boolean brokeOnGround = false;
   private float hitDamage = 1.0F;
   private ParticleOptions tailParticle = null;

   public ThrowableItemEntity(EntityType<? extends Projectile> type, LivingEntity shooter, Level level, int lifeTime) {
      super(type, level);
      this.setPos(SableIntegration.worldPosition(level, shooter.getEyePosition()).add(0.0, -0.1, 0.0));
      this.setOwner(shooter);
      this.life = lifeTime;
   }

   public ThrowableItemEntity(EntityType<? extends Projectile> type, Level level) {
      super(type, level);
   }

   @NotNull
   protected void defineSynchedData(Builder builder) {
      builder.define(DATA_ITEM_STACK, ItemStack.EMPTY);
   }

   public void addAdditionalSaveData(@NotNull CompoundTag pCompound) {
      super.addAdditionalSaveData(pCompound);
      ItemStack itemstack = this.getItemRaw();
      if (!itemstack.isEmpty()) {
         pCompound.put("Item", itemstack.save(this.registryAccess()));
      }
   }

   public void readAdditionalSaveData(@NotNull CompoundTag pCompound) {
      super.readAdditionalSaveData(pCompound);
      ItemStack itemstack = ItemStack.parseOptional(this.registryAccess(), pCompound.getCompound("Item"));
      this.setItem(itemstack);
   }

   protected ItemStack getItemRaw() {
      return (ItemStack)this.getEntityData().get(DATA_ITEM_STACK);
   }

   public ItemStack getItem() {
      ItemStack itemstack = this.getItemRaw();
      return itemstack.isEmpty() ? new ItemStack(this.getDefaultItem()) : itemstack;
   }

   public void setItem(ItemStack pStack) {
      if (!pStack.is(this.getDefaultItem()) || !pStack.getComponentsPatch().isEmpty()) {
         this.getEntityData().set(DATA_ITEM_STACK, pStack.copyWithCount(1));
      }
   }

   protected Item getDefaultItem() {
      return (Item)ModItems.THROWABLE.get();
   }

   protected void onHit(HitResult result) {
      if (result.getType() != Type.MISS) {
         boolean flag = this.brokeOnGround && result instanceof BlockHitResult blockHitResult && this.isGroundHit(blockHitResult);
         if (!this.shouldBounce || flag) {
            this.onDeath(result);
            return;
         }
      }

      switch (result.getType()) {
         case BLOCK:
            BlockHitResult blockResult = (BlockHitResult)result;
            BlockPos resultPos = blockResult.getBlockPos();
            BlockState state = this.level().getBlockState(resultPos);
            SoundEvent event = state.getBlock().getSoundType(state, this.level(), resultPos, this).getStepSound();
            double speed = this.getDeltaMovement().length();
            if (speed > 0.1) {
               this.level().playSound(null, result.getLocation().x, result.getLocation().y, result.getLocation().z, event, SoundSource.AMBIENT, 2.0F, 1.0F);
               this.level()
                  .playSound(
                     null,
                     result.getLocation().x,
                     result.getLocation().y,
                     result.getLocation().z,
                     (SoundEvent)ModSounds.GRENADE_BOUNCE.get(),
                     SoundSource.AMBIENT,
                     2.0F,
                     1.0F
                  );
            }

            state.onProjectileHit(this.level(), state, SableIntegration.plotHit(this.level(), blockResult), this);
            break;
         case ENTITY:
            EntityHitResult entityResult = (EntityHitResult)result;
            Entity entity = entityResult.getEntity();
            if (entity == this.getOwner() || entity == this.getVehicle()) {
               return;
            }

            double speed = this.getDeltaMovement().length();
            if (speed > 0.1) {
               entity.hurt(entity.damageSources().thrown(this, this.getOwner()), this.getHitDamage());
            }
      }
   }

   public ThrowableItemEntity.BounceResult doMultiBounce(Vec3 deltaMovement) {
      Vec3 start = this.position();
      Vec3 end = start.add(deltaMovement);
      Vec3 endVecOffset = new Vec3(deltaMovement.x, deltaMovement.y, deltaMovement.z);

      for (int i = 0; i < 3; i++) {
         HitResult hitResult = this.getHitResult(start, end, endVecOffset, x$0 -> this.canHitEntity(x$0), this.level());
         if (hitResult.getType() == Type.BLOCK) {
            BlockHitResult blockResult = (BlockHitResult)hitResult;
            Vec3 hit = blockResult.getLocation();
            Vec3 normal = SableIntegration.surfaceNormal(this.level(), blockResult);
            if (normal == null && blockResult.getDirection() == Direction.UP && start.y() - hit.y() < 0.01) {
               hit = new Vec3(hit.x(), start.y(), hit.z());
            }

            if (i < 2) {
               start = start.lerp(hit, 0.8);
               Vec3 rest = end.subtract(start);
               endVecOffset = normal == null ? this.bounce(blockResult.getDirection(), rest) : this.bounce(normal, rest);
               end = start.add(endVecOffset);
               deltaMovement = normal == null ? this.bounce(blockResult.getDirection(), deltaMovement) : this.bounce(normal, deltaMovement);
            } else {
               end = start.lerp(hit, 0.8);
               deltaMovement = Vec3.ZERO;
            }
         } else if (hitResult.getType() == Type.ENTITY) {
            EntityHitResult entityResult = (EntityHitResult)hitResult;
            Entity entity = entityResult.getEntity();
            if (entity == this.getOwner() || entity == this.getVehicle()) {
               break;
            }

            Direction direction = Direction.getNearest(endVecOffset.x(), endVecOffset.y(), endVecOffset.z()).getOpposite();
            Vec3 hit = hitResult.getLocation();
            start = start.lerp(hit, 0.8);
            Vec3 rest = end.subtract(start);
            endVecOffset = this.bounce(direction, rest);
            end = start.add(endVecOffset);
            deltaMovement = this.bounce(direction, deltaMovement);
         } else if (hitResult.getType() == Type.MISS) {
            break;
         }

         this.onHit(hitResult);
         if (this.isRemoved()) {
            break;
         }
      }

      return new ThrowableItemEntity.BounceResult(end, deltaMovement);
   }

   public Vec3 bounce(Direction direction, Vec3 deltaMovement) {
      double factor = this.getBounceFactor();

      return switch (direction.getAxis()) {
         case X -> deltaMovement.multiply(-factor / 1.5, factor, factor);
         case Y -> {
            Vec3 newVec = deltaMovement.multiply(factor, -factor / 2.5, factor);
            if (newVec.y() < this.getGravity()) {
               newVec = newVec.multiply(1.0, 0.0, 1.0);
            }

            yield newVec;
         }
         case Z -> deltaMovement.multiply(factor, factor, -factor / 1.5);
         default -> throw new MatchException(null, null);
      };
   }

   private boolean isGroundHit(BlockHitResult hit) {
      Vec3 normal = SableIntegration.surfaceNormal(this.level(), hit);
      return normal == null ? hit.getDirection() == Direction.UP : normal.y > 0.7;
   }

   private Vec3 bounce(Vec3 normal, Vec3 movement) {
      double factor = this.getBounceFactor();
      double perpendicularSpeed = movement.dot(normal);
      Vec3 parallel = movement.subtract(normal.scale(perpendicularSpeed)).scale(factor);
      double reboundSpeed = -perpendicularSpeed * factor / (Math.abs(normal.y) > 0.7 ? 2.5 : 1.5);
      return normal.y > 0.7 && reboundSpeed < this.getGravity() ? parallel : parallel.add(normal.scale(reboundSpeed));
   }

   public HitResult getHitResult(Vec3 start, Vec3 end, Vec3 endVecOffset, Predicate<Entity> pFilter, Level pLevel) {
      BlockHitResult hitresult = SableIntegration.worldHit(pLevel, pLevel.clip(new ClipContext(start, end, Block.COLLIDER, Fluid.NONE, this)));
      if (hitresult.getType() != Type.MISS) {
         end = hitresult.getLocation();
      }

      AABB search = this.getBoundingBox().move(start.subtract(this.position())).expandTowards(endVecOffset).inflate(1.0);
      HitResult entityHit = getEntityHitResult(pLevel, this, start, end, search, pFilter);
      return (HitResult)(entityHit == null ? hitresult : entityHit);
   }

   @Nullable
   public static EntityHitResult getEntityHitResult(
      Level pLevel, Entity pProjectile, Vec3 pStartVec, Vec3 pEndVec, AABB pBoundingBox, Predicate<Entity> pFilter
   ) {
      double d0 = Double.MAX_VALUE;
      Entity entity = null;
      Vec3 hitPos = null;

      for (Entity entity1 : pLevel.getEntities(pProjectile, pBoundingBox, pFilter)) {
         AABB aabb = entity1.getBoundingBox().inflate(0.3);
         Optional<Vec3> optional = aabb.clip(pStartVec, pEndVec);
         if (optional.isPresent()) {
            double d1 = pStartVec.distanceToSqr(optional.get());
            if (d1 < d0) {
               entity = entity1;
               d0 = d1;
               hitPos = optional.get();
            }
         }
      }

      return entity == null ? null : new EntityHitResult(entity, hitPos);
   }

   public void playBounceSound() {
   }

   public void tick() {
      super.tick();
      ThrowableItemEntity.BounceResult result = this.doMultiBounce(this.getDeltaMovement());
      if (!this.isRemoved()) {
         this.checkInsideBlocks();
         Vec3 vec3 = result.deltaMovement();
         double x = result.location().x();
         double y = result.location().y();
         double z = result.location().z();
         this.setDeltaMovement(vec3);
         this.updateRotation();
         float f;
         if (this.isInWater()) {
            for (int i = 0; i < 4; i++) {
               this.level().addParticle(ParticleTypes.BUBBLE, x - vec3.x * 0.25, y - vec3.y * 0.25, z - vec3.z * 0.25, vec3.x, vec3.y, vec3.z);
            }

            f = 0.8F;
         } else {
            f = 0.99F;
         }

         this.setDeltaMovement(vec3.scale(f));
         if (!this.isNoGravity()) {
            Vec3 vec31 = this.getDeltaMovement();
            this.setDeltaMovement(vec31.x, vec31.y - this.getGravity(), vec31.z);
         }

         this.setPos(x, y, z);
         if (this.tickCount >= this.life && this.life >= 0 && !this.level().isClientSide()) {
            this.onDeath(null);
         }

         if (this.level().isClientSide()) {
            this.renderTailParticle();
         }
      }
   }

   public void renderTailParticle() {
      if (this.getTailParticle() != null) {
         this.level().addParticle(this.getTailParticle(), true, this.getX(), this.getY() + 0.35, this.getZ(), 0.0, 0.01, 0.0);
      }
   }

   public void onDeath(@Nullable HitResult hitResult) {
      this.discard();
      if (!this.level().isClientSide()) {
         this.playThrowableSound("death", 16.0F, 1.0F);
      }
   }

   @Deprecated
   public void onDeath() {
      this.onDeath(null);
   }

   public void playThrowableSound(String key, float volume, float pitch) {
      ItemStack stack = this.getItem();
      if (stack.getItem() instanceof IThrowable iThrowable) {
         ResourceLocation id = iThrowable.getId(stack);
         SCustomSound packet = new SCustomSound(SCustomSound.SoundType.THROWABLE, id, key, this.position(), volume, pitch);
         NetworkHandler.sendToNearbyPlayers(packet, this.level(), this.position(), 64.0);
      }
   }

   public boolean shouldRenderAtSqrDistance(double pDistance) {
      double d0 = this.getBoundingBox().getSize() * 4.0;
      if (Double.isNaN(d0)) {
         d0 = 4.0;
      }

      d0 *= 64.0;
      return pDistance < d0 * d0;
   }

   public void setBaseData(EntityData data) {
      this.setGravity(data.getGravity());
      this.setBounceFactor(data.getBounceFactor());
      this.setShouldBounce(data.isShouldBounce());
      this.setHitDamage(data.getHitDamage());
      this.setBrokeOnGround(data.isBrokeOnGround());
      this.setTailParticle(data.getTailParticles());
   }

   public double getDefaultGravity() {
      return this.gravity;
   }

   public void setGravity(float gravity) {
      this.gravity = gravity;
   }

   public double getBounceFactor() {
      return this.bounceFactor;
   }

   public void setBounceFactor(double bounceFactor) {
      this.bounceFactor = bounceFactor;
   }

   public boolean shouldBounce() {
      return this.shouldBounce;
   }

   public void setShouldBounce(boolean shouldBounce) {
      this.shouldBounce = shouldBounce;
   }

   public int getLife() {
      return this.life;
   }

   public void setLife(int life) {
      this.life = life;
   }

   public float getHitDamage() {
      return this.hitDamage;
   }

   public void setHitDamage(float hitDamage) {
      this.hitDamage = hitDamage;
   }

   public boolean isBrokeOnGround() {
      return this.brokeOnGround;
   }

   public void setBrokeOnGround(boolean brokeOnGround) {
      this.brokeOnGround = brokeOnGround;
   }

   public ParticleOptions getTailParticle() {
      return this.tailParticle;
   }

   public void setTailParticle(ParticleOptions tailParticle) {
      this.tailParticle = tailParticle;
   }

   public void writeSpawnData(RegistryFriendlyByteBuf buffer) {
      buffer.writeInt(this.life);
      buffer.writeFloat(this.gravity);
      buffer.writeDouble(this.bounceFactor);
      buffer.writeBoolean(this.shouldBounce);
      buffer.writeBoolean(this.brokeOnGround);
      if (this.tailParticle != null) {
         buffer.writeBoolean(true);
         ParticleTypes.STREAM_CODEC.encode(buffer, this.tailParticle);
      } else {
         buffer.writeBoolean(false);
      }
   }

   public void readSpawnData(RegistryFriendlyByteBuf additionalData) {
      this.life = additionalData.readInt();
      this.gravity = additionalData.readFloat();
      this.bounceFactor = additionalData.readDouble();
      this.shouldBounce = additionalData.readBoolean();
      this.brokeOnGround = additionalData.readBoolean();
      if (additionalData.readBoolean()) {
         this.tailParticle = (ParticleOptions)ParticleTypes.STREAM_CODEC.decode(additionalData);
      } else {
         this.tailParticle = null;
      }
   }

   public record BounceResult(Vec3 location, Vec3 deltaMovement) {
   }
}

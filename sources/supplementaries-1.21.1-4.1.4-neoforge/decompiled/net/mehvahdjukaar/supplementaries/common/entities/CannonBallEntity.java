package net.mehvahdjukaar.supplementaries.common.entities;

import java.util.ArrayList;
import java.util.List;
import net.mehvahdjukaar.moonlight.api.entity.ImprovedProjectileEntity;
import net.mehvahdjukaar.moonlight.api.platform.ForgeHelper;
import net.mehvahdjukaar.moonlight.api.platform.PlatHelper;
import net.mehvahdjukaar.moonlight.api.platform.network.Message;
import net.mehvahdjukaar.moonlight.api.platform.network.NetworkHelper;
import net.mehvahdjukaar.supplementaries.SuppPlatformStuff;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.common.items.components.CannonballWhitelist;
import net.mehvahdjukaar.supplementaries.common.misc.explosion.CannonBallExplosion;
import net.mehvahdjukaar.supplementaries.common.network.ClientBoundCannonballExplosionPacket;
import net.mehvahdjukaar.supplementaries.configs.ClientConfigs;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.mehvahdjukaar.supplementaries.integration.SableCompat;
import net.mehvahdjukaar.supplementaries.mixins.LivingEntityAccessor;
import net.mehvahdjukaar.supplementaries.reg.ModComponents;
import net.mehvahdjukaar.supplementaries.reg.ModDamageSources;
import net.mehvahdjukaar.supplementaries.reg.ModEntities;
import net.mehvahdjukaar.supplementaries.reg.ModParticles;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.mehvahdjukaar.supplementaries.reg.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SlimeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEvent.Context;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

public class CannonBallEntity extends ImprovedProjectileEntity {
   private static final byte BREAK_EVENT = 3;
   private final List<CannonBallEntity> justCollidedWith = new ArrayList<>();
   private int bounces = 0;

   public CannonBallEntity(LivingEntity thrower) {
      super(ModEntities.CANNONBALL.get(), thrower, thrower.level());
      this.maxAge = 6000;
      this.blocksBuilding = true;
   }

   public CannonBallEntity(EntityType<CannonBallEntity> type, Level level) {
      super(type, level);
      this.maxAge = 6000;
      this.blocksBuilding = true;
   }

   public void addAdditionalSaveData(@NotNull CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putInt("bounces", this.bounces);
   }

   public void load(CompoundTag compound) {
      super.load(compound);
      this.bounces = compound.getInt("bounces");
   }

   protected Item getDefaultItem() {
      return ModRegistry.CANNONBALL.get().asItem();
   }

   public void tick() {
      super.tick();
      this.justCollidedWith.clear();
   }

   protected double getDefaultGravity() {
      return 0.035F;
   }

   public float getDefaultShootVelocity() {
      return 0.9F;
   }

   public void spawnTrailParticles() {
      Vec3 speed = this.getDeltaMovement();
      Vec3 normalSpeed = speed.normalize();
      double pitch = Math.asin(normalSpeed.y);
      double yaw = Math.atan2(normalSpeed.x, normalSpeed.z);
      double dx = this.getX() - this.xo;
      double dy = this.getY() - this.yo;
      double dz = this.getZ() - this.zo;

      for (int k = 0; k < 2; k++) {
         if (this.random.nextFloat() < speed.length() * 0.35) {
            Vector3f offset = new Vector3f(0.0F, this.random.nextFloat() * this.getBbWidth() * 0.7F, 0.0F);
            offset.rotateZ(this.level().random.nextFloat() * (float) (Math.PI * 2));
            offset.rotateX((float)pitch);
            offset.rotateY((float)yaw);
            float j = this.random.nextFloat() * -0.5F;
            this.level()
               .addParticle(
                  (ParticleOptions)ModParticles.WIND_STREAM.get(),
                  offset.x + j * dx,
                  offset.y + j * dy + this.getBbWidth() / 3.0F,
                  offset.z + j * dz,
                  this.getId(),
                  0.0,
                  0.0
               );
         }
      }
   }

   public void handleEntityEvent(byte id) {
      super.handleEntityEvent(id);
      ParticleOptions particleData = (ParticleOptions)(ClientConfigs.Items.CANNONBALL_3D.get()
         ? new BlockParticleOption(ParticleTypes.BLOCK, ModRegistry.CANNONBALL.get().defaultBlockState())
         : new ItemParticleOption(ParticleTypes.ITEM, this.getItem()));
      if (id == 3) {
         float speed = 0.05F;

         for (int i = 0; i < 8; i++) {
            double k = this.random.nextGaussian() * speed;
            double l = this.random.nextGaussian() * speed;
            double m = this.random.nextGaussian() * speed;
            this.level().addParticle(particleData, this.getRandomX(0.5), this.getRandomY(), this.getRandomZ(0.5), k, l, m);
         }
      }
   }

   protected void onHitBlock(BlockHitResult result) {
      super.onHitBlock(result);
      if (!this.maybeBounce(result)) {
         if (!this.level().isClientSide) {
            double radius = CommonConfigs.Functional.CANNONBALL_RADIUS.get();
            Vec3 movement = this.getDeltaMovement();
            double vel = Math.abs(movement.length());
            float scaling = 5.0F;
            float maxAmount = (float)(vel * vel * scaling);
            BlockPos pos = result.getBlockPos();
            Vec3 loc = SableCompat.subLevelsBetween(this.level(), pos, this).entityPointToBlockSpace(this.position());
            CannonballWhitelist wl = (CannonballWhitelist)this.getItem().get(ModComponents.CANNONBALL_WHITELIST.get());
            Entity owner = this.getOwner();
            if (owner != null && !(owner instanceof Player) && !PlatHelper.isMobGriefingOn(this.level(), owner)) {
               wl = CannonballWhitelist.EMPTY;
            }

            Float exploded = this.explodeWithCannonball(this.level(), loc, pos, maxAmount, (float)radius, wl, movement);
            if (exploded == null) {
               return;
            }

            this.hasImpulse = true;
            if (!(this.getDeltaMovement().lengthSqr() < 0.04000000000000001) && exploded != 0.0F) {
               Vec3 targetPos = new Vec3(this.xo, this.yo, this.zo).add(this.movementOld);
               Vec3 missingMovement = targetPos.subtract(this.position());
               if (missingMovement.lengthSqr() > 1.0E-4) {
                  this.move(MoverType.SELF, missingMovement);
               }
            } else {
               this.playSound(ModSounds.CANNONBALL_BREAK.get(), 1.0F, 1.5F);
               this.level().broadcastEntityEvent(this, (byte)3);
               this.discard();
            }
         }
      }
   }

   @Nullable
   private Float explodeWithCannonball(Level level, Vec3 loc, BlockPos pos, float maxAmount, float radius, CannonballWhitelist whitelist, Vec3 movement) {
      CannonBallExplosion exp = new CannonBallExplosion(this.level(), this, loc.x(), loc.y(), loc.z(), pos, maxAmount, radius, whitelist);
      if (ForgeHelper.fireOnExplosionStart(level, exp)) {
         return null;
      }

      exp.explode();
      exp.finalizeExplosion(true);
      float exploded = exp.getExploded();
      if (exploded != 0.0F) {
         double speedUsed = exploded / maxAmount;
         double factor = 1.0 - speedUsed;
         if (factor <= 0.0 || factor > 1.0) {
            Supplementaries.error();
         }

         this.setDeltaMovement(movement.scale(factor));
         Message message = ClientBoundCannonballExplosionPacket.cannonball(exp, this);
         NetworkHelper.sendToAllClientPlayersInDefaultRange((ServerLevel)this.level(), pos, message);
      }

      return exploded;
   }

   private boolean maybeBounce(BlockHitResult hit) {
      if (this.bounces >= 3) {
         return false;
      }

      this.bounces++;
      Direction hitDirection = hit.getDirection();
      BlockPos pos = hit.getBlockPos();
      Vec3 velocity = this.getDeltaMovement();
      Vector3f surfaceNormal = hitDirection.step();
      Level level = this.level();
      BlockState hitBlock = level.getBlockState(pos);
      boolean shouldBounce;
      if (hitBlock.getBlock() instanceof SlimeBlock) {
         shouldBounce = true;
      } else {
         double dot = surfaceNormal.dot(velocity.toVector3f());
         double cosAngle = Math.abs(dot / velocity.length());
         float bounceCosAngle = Mth.cos((float) (Math.PI * 5.0 / 12.0));
         shouldBounce = cosAngle < bounceCosAngle;
      }

      if (shouldBounce) {
         Vec3 newVel = new Vec3(velocity.toVector3f().reflect(surfaceNormal));
         this.setDeltaMovement(newVel);
         this.hasImpulse = true;
         double missingDistance = velocity.subtract(this.position().subtract(new Vec3(this.xo, this.yo, this.zo))).length();
         this.setPos(this.position().add(newVel.normalize().scale(missingDistance)));
         level.gameEvent(GameEvent.HIT_GROUND, this.position(), Context.of(this, hitBlock));
         this.addLandingEffects(hit);
         return true;
      } else {
         return false;
      }
   }

   private void addLandingEffects(BlockHitResult hit) {
      this.playSound(ModSounds.CANNONBALL_BOUNCE.get(), 2.2F, 1.0F);
      BlockPos pos = hit.getBlockPos();
      BlockState state = this.level().getBlockState(pos);
      double speed = this.getDeltaMovement().lengthSqr();
      double minSpeed = 0.2F;
      if (this.level() instanceof ServerLevel sl && !state.isAir() && speed > minSpeed) {
         double x = hit.getLocation().x;
         double y = hit.getLocation().y;
         double z = hit.getLocation().z;
         int count = Math.min(10, (int)(speed * 4.0) + 1);
         BlockParticleOption blockParticleOption = new BlockParticleOption(ParticleTypes.BLOCK, state);
         SuppPlatformStuff.setParticlePos(blockParticleOption, pos);
         sl.sendParticles(blockParticleOption, x, y, z, count, 0.0, 0.0, 0.0, 0.15);
      }
   }

   protected void onHitEntity(EntityHitResult result) {
      Entity target = result.getEntity();
      float lossFactor = target instanceof LivingEntity le ? 0.1F : 0.8F;
      float cannonballDensity = 8.0F;
      float m2 = (float)target.getBoundingBox().getSize() * (target instanceof CannonBallEntity ? cannonballDensity : 0.0F);
      float m1 = (float)this.getBoundingBox().getSize() * cannonballDensity;
      Vector3f v2i = target.getDeltaMovement().toVector3f();
      Vector3f v1i = this.getDeltaMovement().toVector3f();
      double initialKineticEnergy = 0.5F * m1 * v1i.lengthSquared() + 0.5F * m2 * v2i.lengthSquared();
      float elasticity = 1.0F;
      if (target instanceof LivingEntity le) {
         double lostEnergy = initialKineticEnergy * (1.0F - lossFactor);
         double dmgMult = CommonConfigs.Functional.CANNONBALL_POWER_SCALING.get();
         float amount = (float)(lostEnergy * dmgMult);
         float oldHealth = le.getHealth();
         if (le.hurt(ModDamageSources.cannonBallExplosion(this.level(), this, this.getOwner()), amount)) {
            elasticity = Mth.sqrt(1.0F - lossFactor);
         }

         if (!this.level().isClientSide && le instanceof Creeper && oldHealth >= le.getMaxHealth()) {
            this.maybeDropDisc(le);
         }
      }

      Vector3f v1f = new Vector3f();
      Vector3f v2f = new Vector3f();

      for (int i = 0; i < 3; i++) {
         float c1 = (v1i.get(i) * (m1 - m2) + elasticity * 2.0F * m2 * v2i.get(i)) / (m1 + m2);
         float c2 = (v2i.get(i) * (m2 - m1) + elasticity * 2.0F * m1 * v1i.get(i)) / (m1 + m2);
         v1f.setComponent(i, c1);
         v2f.setComponent(i, c2);
      }

      this.setDeltaMovement(new Vec3(v1f));
      target.setDeltaMovement(new Vec3(v2f));
      this.hasImpulse = true;
      Vector3f finalMomentum = v1f.mul(m1, new Vector3f()).add(v2f.mul(m2, new Vector3f()));
      double finalKineticEnergy = 0.5F * m1 * v1f.lengthSquared() + 0.5F * m2 * v2f.lengthSquared();
      if (target instanceof CannonBallEntity c) {
         c.justCollidedWith.add(this);
         this.playSound(ModSounds.CANNONBALL_BOUNCE.get(), 2.2F, 1.0F);
      }
   }

   private void maybeDropDisc(LivingEntity le) {
      if (!le.isAlive()
         && CommonConfigs.Functional.PIRATE_DISC_ENABLED.get()
         && this.getOwner() instanceof Player
         && ((LivingEntityAccessor)le).invokeShouldDropLoot()
         && this.level().getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)) {
         le.spawnAtLocation((ItemLike)ModRegistry.PIRATE_DISC.get());
      }
   }

   protected boolean canHitEntity(Entity target) {
      return target instanceof CannonBallEntity c ? !c.justCollidedWith.contains(this) : super.canHitEntity(target);
   }

   public boolean canBeHitByProjectile() {
      return true;
   }

   public boolean canBeCollidedWith() {
      return false;
   }

   public boolean isPushable() {
      return false;
   }

   public boolean hurt(DamageSource source, float amount) {
      return super.hurt(source, amount);
   }
}

package net.mehvahdjukaar.supplementaries.common.entities;

import net.mehvahdjukaar.moonlight.api.entity.IExtraClientSpawnData;
import net.mehvahdjukaar.moonlight.api.entity.ImprovedProjectileEntity;
import net.mehvahdjukaar.moonlight.api.entity.ParticleTrailEmitter;
import net.mehvahdjukaar.moonlight.api.platform.PlatHelper;
import net.mehvahdjukaar.supplementaries.common.misc.explosion.BombExplosion;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.mehvahdjukaar.supplementaries.integration.CompatHandler;
import net.mehvahdjukaar.supplementaries.integration.FlanCompat;
import net.mehvahdjukaar.supplementaries.reg.ModEntities;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.mehvahdjukaar.supplementaries.reg.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.Level.ExplosionInteraction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

public class BombEntity extends ImprovedProjectileEntity implements IExtraClientSpawnData {
   public static final int PROJECTILE_MODEL_DATA = 1;
   public static final int BABY_MODEL_DATA = 2;
   private static final byte BREAK_EVENT = 3;
   private static final byte EXPLODE_EVENT = 10;
   private static final byte TURN_OFF_EVENT = 67;
   private static final float BABY_BOMB_CLUSTER_SPEED = 0.25F;
   private static final float BABY_CLUSTER_INACCURACY = 1.5F;
   private static final int BABY_ARMING_TICKS = 10;
   private static final int WEAKNESS_DURATION = 600;
   private static final double BLAST_EFFECT_RANGE = 2.5;
   private final boolean hasFuse = CommonConfigs.Tools.BOMB_FUSE.get() != 0;
   private final ParticleTrailEmitter trailEmitter = ParticleTrailEmitter.builder().spacing(0.25).maxParticlesPerTick(20).minParticlesPerTick(1).build();
   private BombEntity.BombType type = BombEntity.BombType.NORMAL;
   private boolean active = true;
   private int armingTimer = 0;
   private boolean hasHit = false;
   private boolean superCharged = false;
   private Direction hitFace = Direction.UP;

   public BombEntity(EntityType<? extends BombEntity> type, Level world) {
      super(type, world);
      this.maxAge = this.hasFuse ? CommonConfigs.Tools.BOMB_FUSE.get() : 200;
   }

   public BombEntity(Level worldIn, LivingEntity throwerIn, BombEntity.BombType type) {
      super(ModEntities.BOMB.get(), throwerIn, worldIn);
      this.setType(type);
      this.maxAge = this.hasFuse ? CommonConfigs.Tools.BOMB_FUSE.get() : 300;
   }

   public BombEntity(Level worldIn, double x, double y, double z, BombEntity.BombType type) {
      super(ModEntities.BOMB.get(), x, y, z, worldIn);
      this.setType(type);
      this.maxAge = this.hasFuse ? CommonConfigs.Tools.BOMB_FUSE.get() : 300;
   }

   public BombEntity.BombType getBombType() {
      return this.type;
   }

   private void setType(BombEntity.BombType type) {
      this.type = type;
      this.setItem(type.createDisplayStack());
      this.armingTimer = type.armingTicks();
   }

   public void addAdditionalSaveData(CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      compound.putBoolean("Active", this.active);
      compound.putInt("Type", this.type.ordinal());
      compound.putInt("ArmingTimer", this.armingTimer);
      compound.putBoolean("Hit", this.hasHit);
   }

   public void readAdditionalSaveData(CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      this.active = compound.getBoolean("Active");
      this.type = BombEntity.BombType.values()[compound.getInt("Type")];
      this.armingTimer = compound.getInt("ArmingTimer");
      this.hasHit = compound.getBoolean("Hit");
   }

   public void readSpawnData(RegistryFriendlyByteBuf buffer) {
      this.type = (BombEntity.BombType)buffer.readEnum(BombEntity.BombType.class);
   }

   public void writeSpawnData(RegistryFriendlyByteBuf buffer) {
      buffer.writeEnum(this.type);
   }

   public Packet<ClientGamePacketListener> getAddEntityPacket(ServerEntity serverEntity) {
      return PlatHelper.getEntitySpawnPacket(this, serverEntity);
   }

   protected Item getDefaultItem() {
      return this.type == null ? ModRegistry.BOMB_ITEM.get() : this.type.getItem();
   }

   private void spawnBreakParticles() {
      for (int i = 0; i < 8; i++) {
         this.level().addParticle(new ItemParticleOption(ParticleTypes.ITEM, this.getItem()), this.getX(), this.getY(), this.getZ(), 0.0, 0.0, 0.0);
      }
   }

   public void handleEntityEvent(byte id) {
      switch (id) {
         case 3:
            this.spawnBreakParticles();
            this.discard();
            break;
         case 10:
            this.spawnBreakParticles();
            this.discard();
            break;
         case 67:
            RandomSource random = this.level().getRandom();

            for (int i = 0; i < 10; i++) {
               this.level()
                  .addParticle(
                     ParticleTypes.SMOKE,
                     this.getX() + 0.25 - random.nextFloat() * 0.5F,
                     this.getY() + 0.45F - random.nextFloat() * 0.5F,
                     this.getZ() + 0.25 - random.nextFloat() * 0.5F,
                     0.0,
                     0.005,
                     0.0
                  );
            }

            this.active = false;
            break;
         default:
            super.handleEntityEvent(id);
      }
   }

   public boolean hasReachedEndOfLife() {
      return super.hasReachedEndOfLife() || this.hasHit && this.armingTimer == 0;
   }

   public boolean ignoreExplosion(Explosion explosion) {
      return explosion.getDirectSourceEntity() instanceof BombEntity || super.ignoreExplosion(explosion);
   }

   public void tick() {
      if (this.active && this.isInWater() && !this.type.isWaterProof()) {
         this.turnOff();
      }

      if (this.armingTimer > 0) {
         this.armingTimer--;
      }

      super.tick();
   }

   public void spawnTrailParticles() {
      this.trailEmitter.tick(this, (p, v) -> this.level().addParticle(ParticleTypes.SMOKE, p.x, 0.25 + p.y, p.z, 0.0, 0.02, 0.0));
   }

   public void turnOff() {
      Level level = this.level();
      if (!level.isClientSide()) {
         level.broadcastEntityEvent(this, (byte)67);
         this.playEntityOnFireExtinguishedSound();
      }

      this.active = false;
   }

   public void playerTouch(Player entityIn) {
      if (!this.level().isClientSide && !this.active && entityIn.getInventory().add(new ItemStack(this.type.getItem()))) {
         entityIn.take(this, 1);
         this.remove(RemovalReason.DISCARDED);
      }
   }

   protected void onHitEntity(EntityHitResult hit) {
      super.onHitEntity(hit);
      hit.getEntity().hurt(this.level().damageSources().thrown(this, this.getOwner()), 1.0F);
      if (hit.getEntity() instanceof LargeFireball) {
         this.superCharged = true;
         hit.getEntity().remove(RemovalReason.DISCARDED);
      }

      this.activateBomb();
   }

   protected void onHitBlock(BlockHitResult hit) {
      super.onHitBlock(hit);
      BlockState state = this.level().getBlockState(hit.getBlockPos());
      if (!state.is(ModTags.BOUNCY_BLOCKS) || hit.getDirection() != Direction.UP) {
         this.hitFace = hit.getDirection();
         this.setDeltaMovement(Vec3.ZERO);
         this.setOnGround(true);
         this.activateBomb();
      }
   }

   private void activateBomb() {
      Level level = this.level();
      if (!level.isClientSide && !this.hasFuse) {
         this.hasHit = true;
         if (this.armingTimer <= 0) {
            if (!this.isRemoved()) {
               this.reachedEndOfLife();
            }
         }
      }
   }

   protected void updateRotation() {
   }

   public float getDefaultShootVelocity() {
      return 1.25F;
   }

   public double getDefaultGravity() {
      return 0.04F;
   }

   public void reachedEndOfLife() {
      Level level = this.level();
      level.playSound(
         null, this.getX(), this.getY(), this.getZ(), SoundEvents.NETHERITE_BLOCK_BREAK, SoundSource.NEUTRAL, this.type.clankVolume(), this.type.clankPitch()
      );
      if (!level.isClientSide) {
         if (this.active) {
            this.createExplosion();
            level.broadcastEntityEvent(this, (byte)10);
         } else {
            level.broadcastEntityEvent(this, (byte)3);
         }

         this.discard();
      }
   }

   private void createExplosion() {
      boolean breaks = this.getOwner() instanceof Player || PlatHelper.isMobGriefingOn(this.level(), this.getOwner());
      if (CompatHandler.FLAN && this.getOwner() instanceof Player p && !FlanCompat.canBreak(p, BlockPos.containing(this.position()))) {
         breaks = false;
      }

      int cluster = this.type.splitCount();
      if (this.superCharged) {
         if (cluster > 0) {
            cluster *= 2;
         } else {
            ExplosionInteraction interaction;
            if (!breaks) {
               interaction = ExplosionInteraction.NONE;
            } else {
               interaction = this.getOwner() instanceof Player ? ExplosionInteraction.TNT : ExplosionInteraction.MOB;
            }

            this.level().explode(this, this.getX(), this.getY(), this.getZ(), 6.0F, breaks, interaction);
         }
      }

      if (this.level() instanceof ServerLevel sl) {
         Vec3 center = new Vec3(this.getX(), this.getY() + 0.25, this.getZ());
         BombExplosion.createExplosion(this, sl, center.x, center.y, center.z, this.type, breaks);
         this.applyBlastEffects(sl, center);
         if (cluster > 0) {
            this.spawnCluster(sl, center, cluster);
         }
      }
   }

   private void applyBlastEffects(ServerLevel level, Vec3 center) {
      double radius = this.type.getRadius() * 2.5;

      for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, AABB.ofSize(center, radius * 2.0, radius * 2.0, radius * 2.0))) {
         if (e.distanceToSqr(center) <= radius * radius) {
            this.type.applyStatusEffects(e);
         }
      }
   }

   private void spawnCluster(ServerLevel level, Vec3 center, int count) {
      Vec3 normal = Vec3.atLowerCornerOf(this.hitFace.getNormal());
      Vec3 helper = Math.abs(normal.y) > 0.5 ? new Vec3(1.0, 0.0, 0.0) : new Vec3(0.0, 1.0, 0.0);
      Vec3 right = normal.cross(helper).normalize();
      Vec3 up = normal.cross(right);
      RandomSource random = level.getRandom();
      double ringOffset = random.nextDouble();

      for (int i = 0; i < count; i++) {
         double yaw = (ringOffset + (i + Mth.lerp(random.nextDouble(), -0.3, 0.3)) / count) * Math.PI * 2.0;
         double lift = Mth.lerp(random.nextDouble(), 0.55, 0.9);
         double spread = Math.sqrt(1.0 - lift * lift);
         Vec3 dir = right.scale(Math.cos(yaw) * spread).add(up.scale(Math.sin(yaw) * spread)).add(normal.scale(lift));
         Vec3 spawnPos = center.add(dir.scale(0.4));
         BombEntity baby = new BombEntity(level, spawnPos.x, spawnPos.y, spawnPos.z, BombEntity.BombType.BLUE_BABY);
         baby.setOwner(this.getOwner());
         baby.shoot(dir.x, dir.y, dir.z, 0.25F, 1.5F);
         level.addFreshEntity(baby);
      }
   }

   public enum BombType {
      NORMAL,
      BLUE,
      BLUE_BABY;

      public double getRadius() {
         return switch (this) {
            case BLUE -> CommonConfigs.Tools.BOMB_BLUE_RADIUS.get();
            case BLUE_BABY -> CommonConfigs.Tools.BOMB_BLUE_BABY_RADIUS.get();
            default -> CommonConfigs.Tools.BOMB_RADIUS.get();
         };
      }

      public BombEntity.BreakingMode breakMode() {
         return this.isBlue() ? CommonConfigs.Tools.BOMB_BLUE_BREAKS.get() : CommonConfigs.Tools.BOMB_BREAKS.get();
      }

      public boolean isBlue() {
         return this == BLUE || this == BLUE_BABY;
      }

      public boolean isWaterProof() {
         return this.isBlue();
      }

      public Item getItem() {
         return this.isBlue() ? ModRegistry.BOMB_BLUE_ITEM.get() : ModRegistry.BOMB_ITEM.get();
      }

      public ItemStack createDisplayStack() {
         ItemStack stack = new ItemStack(this.getItem());
         stack.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(this == BLUE_BABY ? 2 : 1));
         return stack;
      }

      public int splitCount() {
         return this == BLUE ? CommonConfigs.Tools.BOMB_BLUE_SPLIT_COUNT.get() : 0;
      }

      public int armingTicks() {
         return this == BLUE_BABY ? 10 : 0;
      }

      public void applyStatusEffects(LivingEntity entity) {
         switch (this) {
            case BLUE:
               entity.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 600));
               break;
            case BLUE_BABY:
               int fireSeconds = CommonConfigs.Tools.BOMB_BLUE_BABY_FIRE.get();
               if (fireSeconds > 0) {
                  entity.igniteForSeconds(fireSeconds);
               }
         }
      }

      public float explosionVolume() {
         return this == BLUE_BABY ? 1.4F : 4.0F;
      }

      public float explosionPitch(RandomSource random) {
         float base = (1.0F + (random.nextFloat() - random.nextFloat()) * 0.2F) * 0.7F;
         return this == BLUE_BABY ? base * 1.8F : base;
      }

      public float clankVolume() {
         return this == BLUE_BABY ? 0.5F : 1.5F;
      }

      public float clankPitch() {
         return this == BLUE_BABY ? 1.9F : 1.5F;
      }
   }

   public enum BreakingMode {
      ALL,
      WEAK,
      NONE;
   }
}

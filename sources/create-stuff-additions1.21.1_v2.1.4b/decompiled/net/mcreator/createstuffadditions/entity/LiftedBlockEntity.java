package net.mcreator.createstuffadditions.entity;

import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.fluids.FluidType;

public class LiftedBlockEntity extends Mob {
   public static final EntityDataAccessor<BlockPos> SPAWN_POS = SynchedEntityData.defineId(LiftedBlockEntity.class, EntityDataSerializers.BLOCK_POS);
   public static final EntityDataAccessor<Integer> GROUND_TIME = SynchedEntityData.defineId(LiftedBlockEntity.class, EntityDataSerializers.INT);
   public static final EntityDataAccessor<Boolean> GRABBED = SynchedEntityData.defineId(LiftedBlockEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Optional<BlockState>> DATA_BLOCK = SynchedEntityData.defineId(
      LiftedBlockEntity.class, EntityDataSerializers.OPTIONAL_BLOCK_STATE
   );
   public static final EntityDataAccessor<CompoundTag> DATA_BLOCK_ENTITY = SynchedEntityData.defineId(
      LiftedBlockEntity.class, EntityDataSerializers.COMPOUND_TAG
   );

   public LiftedBlockEntity(EntityType<LiftedBlockEntity> type, Level world) {
      super(type, world);
      this.xpReward = 0;
      this.setPersistenceRequired();
      this.setPathfindingMalus(PathType.WATER, 0.0F);
   }

   protected void defineSynchedData(Builder builder) {
      super.defineSynchedData(builder);
      builder.define(SPAWN_POS, BlockPos.ZERO);
      builder.define(GROUND_TIME, 0);
      builder.define(GRABBED, false);
      builder.define(DATA_BLOCK, Optional.empty());
      builder.define(DATA_BLOCK_ENTITY, new CompoundTag());
   }

   public BlockPos getStartPos() {
      return (BlockPos)this.entityData.get(SPAWN_POS);
   }

   public boolean hurt(DamageSource source, float amount) {
      return !source.is(DamageTypes.FELL_OUT_OF_WORLD) && !source.is(DamageTypes.GENERIC_KILL) ? false : super.hurt(source, amount);
   }

   public boolean isPushable() {
      return false;
   }

   protected void doPush(Entity entity) {
   }

   protected void pushEntities() {
   }

   public boolean fireImmune() {
      return true;
   }

   public boolean canDrownInFluidType(FluidType type) {
      return false;
   }

   public boolean canCollideWith(Entity entity) {
      return false;
   }

   public boolean canBeCollidedWith() {
      return false;
   }

   public boolean removeWhenFarAway(double distanceToClosestPlayer) {
      return false;
   }

   public boolean checkSpawnObstruction(LevelReader world) {
      return world.isUnobstructed(this);
   }

   public void addAdditionalSaveData(CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      BlockPos pos = this.getStartPos();
      compound.putInt("SpawnX", pos.getX());
      compound.putInt("SpawnY", pos.getY());
      compound.putInt("SpawnZ", pos.getZ());
      compound.putInt("GroundTime", (Integer)this.entityData.get(GROUND_TIME));
      compound.putBoolean("Grabbed", (Boolean)this.entityData.get(GRABBED));
      compound.put("StoredBlock", NbtUtils.writeBlockState(((Optional)this.entityData.get(DATA_BLOCK)).orElse(Blocks.AIR.defaultBlockState())));
      compound.put("StoredBlockEntity", (Tag)this.entityData.get(DATA_BLOCK_ENTITY));
   }

   public void readAdditionalSaveData(CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      BlockPos pos = new BlockPos(compound.getInt("SpawnX"), compound.getInt("SpawnY"), compound.getInt("SpawnZ"));
      this.entityData.set(SPAWN_POS, pos);
      if (compound.contains("GroundTime")) {
         this.entityData.set(GROUND_TIME, compound.getInt("GroundTime"));
      }

      if (compound.contains("Grabbed")) {
         this.entityData.set(GRABBED, compound.getBoolean("Grabbed"));
      }

      if (compound.contains("StoredBlock")) {
         this.entityData
            .set(DATA_BLOCK, Optional.of(NbtUtils.readBlockState(this.level().holderLookup(Registries.BLOCK), compound.getCompound("StoredBlock"))));
      }

      if (compound.contains("StoredBlockEntity")) {
         this.entityData.set(DATA_BLOCK_ENTITY, compound.getCompound("StoredBlockEntity"));
      }
   }

   public void baseTick() {
      super.baseTick();
      if (this.onGround() && !(Boolean)this.entityData.get(GRABBED)) {
         this.entityData.set(GROUND_TIME, (Integer)this.entityData.get(GROUND_TIME) + 1);
         if ((Integer)this.entityData.get(GROUND_TIME) > 10 && !this.level().isClientSide()) {
            BlockPos pos = BlockPos.containing(this.getX(), this.getY(), this.getZ());
            if (this.getY() >= this.level().getMinBuildHeight() && FallingBlock.isFree(this.level().getBlockState(pos))) {
               BlockState state = ((Optional)this.entityData.get(DATA_BLOCK)).orElse(Blocks.AIR.defaultBlockState());
               this.level().setBlock(pos, state, 3);
               CompoundTag tag = (CompoundTag)this.entityData.get(DATA_BLOCK_ENTITY);
               if (!tag.isEmpty()) {
                  BlockEntity be = this.level().getBlockEntity(pos);
                  if (be != null) {
                     be.loadWithComponents(tag, this.level().registryAccess());
                  }
               }
            } else {
               Block.dropResources(((Optional)this.entityData.get(DATA_BLOCK)).orElse(Blocks.AIR.defaultBlockState()), this.level(), pos, null);
            }

            this.discard();
         }
      } else {
         this.entityData.set(GROUND_TIME, 0);
      }
   }

   public void setStoredBlock(BlockPos pos) {
      BlockState state = this.level().getBlockState(pos);
      this.entityData.set(DATA_BLOCK, Optional.of(state));
      if (state.hasBlockEntity()) {
         BlockEntity be = this.level().getBlockEntity(pos);
         if (be != null) {
            CompoundTag tag = be.saveWithFullMetadata(this.level().registryAccess());
            this.entityData.set(DATA_BLOCK_ENTITY, tag);
         }
      } else {
         this.entityData.set(DATA_BLOCK_ENTITY, new CompoundTag());
      }

      this.level().removeBlock(pos, false);
   }

   public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason, @Nullable SpawnGroupData spawnData) {
      SpawnGroupData data = super.finalizeSpawn(level, difficulty, reason, spawnData);
      this.setYRot(0.0F);
      this.setXRot(0.0F);
      this.setYHeadRot(0.0F);
      this.setYBodyRot(0.0F);
      this.entityData.set(SPAWN_POS, this.blockPosition());
      return data;
   }

   public static void init(RegisterSpawnPlacementsEvent event) {
   }

   public static net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder createAttributes() {
      net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder builder = Monster.createMobAttributes();
      builder = builder.add(Attributes.MOVEMENT_SPEED, 0.0);
      builder = builder.add(Attributes.MAX_HEALTH, 10.0);
      builder = builder.add(Attributes.ARMOR, 0.0);
      builder = builder.add(Attributes.ATTACK_DAMAGE, 0.0);
      builder = builder.add(Attributes.FOLLOW_RANGE, 0.0);
      builder = builder.add(Attributes.STEP_HEIGHT, 0.6);
      return builder.add(NeoForgeMod.SWIM_SPEED, 0.0);
   }
}

package net.mehvahdjukaar.supplementaries.common.block.tiles;

import java.util.EnumSet;
import java.util.List;
import net.mehvahdjukaar.moonlight.api.client.util.ParticleUtil;
import net.mehvahdjukaar.moonlight.api.util.math.MthUtils;
import net.mehvahdjukaar.supplementaries.common.block.blocks.BellowsBlock;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.mehvahdjukaar.supplementaries.integration.SableCompat;
import net.mehvahdjukaar.supplementaries.reg.ModParticles;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.mehvahdjukaar.supplementaries.reg.ModSounds;
import net.mehvahdjukaar.supplementaries.reg.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChangeOverTimeBlock;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.WetSpongeBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class BellowsBlockTile extends BlockEntity {
   private static final float MAX_COMPRESSION = 0.125F;
   private float height = 0.0F;
   private float prevHeight = 0.0F;
   private int manualPress = 0;
   private long startTime = 0L;
   private boolean isPressed = false;
   private boolean lastBlowing = false;

   public BellowsBlockTile(BlockPos pos, BlockState state) {
      super(ModRegistry.BELLOWS_TILE.get(), pos, state);
   }

   public static void tick(Level level, BlockPos pos, BlockState state, BellowsBlockTile tile) {
      int power = (Integer)state.getValue(BellowsBlock.POWER);
      tile.prevHeight = tile.height;
      if (power != 0 && (tile.startTime != 0L || tile.height == 0.0F)) {
         long time = level.getGameTime();
         if (tile.startTime == 0L) {
            tile.startTime = time;
         }

         float period = tile.getPeriodForPower(power);
         float arg = (float) (Math.PI * 2) * ((float)(time - tile.startTime) / period % 1.0F);
         float sin = Mth.sin(arg);
         float cos = Mth.cos(arg);
         float half = 0.0625F;
         tile.height = half * cos - half;
         tile.pushAir(level, pos, state, power, time, period, sin);
         boolean blowing = Mth.sin(arg - 0.8F) > 0.0F;
         if (tile.lastBlowing != blowing) {
            level.playSound(
               null,
               pos,
               blowing ? ModSounds.BELLOWS_BLOW.get() : ModSounds.BELLOWS_RETRACT.get(),
               SoundSource.BLOCKS,
               0.1F,
               MthUtils.nextWeighted(level.random, 0.1F) + 0.85F + 0.6F * power / 15.0F
            );
         }

         tile.lastBlowing = blowing;
      } else if (tile.isPressed) {
         float minH = -0.125F;
         tile.height = Math.max(tile.height - 0.01F, minH);
         if (tile.height > minH) {
            long time = level.getGameTime();
            int p = 7;
            float period = tile.getPeriodForPower(p);
            tile.pushAir(level, pos, state, p, time, period, 0.8F);
         }
      } else {
         tile.startTime = 0L;
         if (tile.height < 0.0F) {
            tile.height = Math.min(tile.height + 0.01F, 0.0F);
         }
      }

      if (tile.prevHeight != 0.0F && tile.height != 0.0F) {
         tile.moveCollidedEntities(level);
      }

      if (tile.manualPress > 0) {
         tile.manualPress--;
         tile.isPressed = true;
      } else {
         tile.isPressed = false;
      }
   }

   public float getHeight(float partialTicks) {
      return Mth.lerp(partialTicks, this.prevHeight, this.height);
   }

   public void setManualPress() {
      this.manualPress = 10;
      this.setChanged();
      this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
   }

   private AABB getProgressDeltaAabb(Direction dir) {
      AABB bb = new AABB(BlockPos.ZERO);
      float max = Math.max(this.height, this.prevHeight);
      float min = Math.min(this.height, this.prevHeight);

      return (switch (dir) {
         case UP -> bb.setMaxY(1.0F + max).setMinY(1.0F + min);
         case DOWN -> bb.setMaxY(max).setMinY(min);
         case NORTH -> bb.setMaxZ(max).setMinZ(min);
         case SOUTH -> bb.setMaxZ(1.0F + max).setMinZ(1.0F + min);
         case EAST -> bb.setMaxX(1.0F + max).setMinX(1.0F + min);
         case WEST -> bb.setMaxX(max).setMinX(min);
         default -> throw new MatchException(null, null);
      }).move(this.worldPosition);
   }

   private void moveCollidedEntities(Level level) {
      Direction dir = this.getDirection().getAxis() == Axis.Y ? Direction.SOUTH : Direction.UP;

      for (int j = 0; j < 2; j++) {
         AABB progressDelta = this.getProgressDeltaAabb(dir);
         List<Entity> list = level.getEntities(null, progressDelta);
         if (!list.isEmpty()) {
            for (Entity entity : list) {
               if (entity.getPistonPushReaction() != PushReaction.IGNORE) {
                  double f = 0.0;
                  entity.move(
                     MoverType.SHULKER_BOX,
                     new Vec3(
                        (progressDelta.getXsize() + f) * dir.getStepX(),
                        (progressDelta.getYsize() + f) * dir.getStepY(),
                        (progressDelta.getZsize() + f) * dir.getStepZ()
                     )
                  );
                  entity.setOnGround(true);
               }
            }
         }

         dir = dir.getOpposite();
      }
   }

   private void pushEntities(Direction facing, float period, float range, Level level) {
      double baseVelocity = CommonConfigs.Redstone.BELLOWS_BASE_VEL_SCALING.get() / period;
      double maxVelocity = CommonConfigs.Redstone.BELLOWS_MAX_VEL.get();
      if (facing == Direction.UP) {
         maxVelocity *= 0.5;
      }

      AABB facingBox = AABB.encapsulatingFullBlocks(this.worldPosition, this.worldPosition.relative(facing, (int)range));

      for (Entity entity : level.getEntitiesOfClass(Entity.class, facingBox)) {
         SableCompat.SubLevelTransform transform = SableCompat.subLevelsBetween(this, entity);
         double gap = this.gapInFront(transform.entityBoxToBlockSpace(entity.getBoundingBox()), facing);
         if (!(gap < 0.0) && this.inLineOfSight(gap, facing, level)) {
            double velocity = baseVelocity * Math.max(0.0, (range - gap) / range);
            Vec3 blowDir = transform.directionToEntitySpace(Vec3.atLowerCornerOf(facing.getNormal()));
            if (Math.abs(entity.getDeltaMovement().dot(blowDir)) < maxVelocity) {
               entity.push(blowDir.x * velocity, blowDir.y * velocity, blowDir.z * velocity);
               entity.hurtMarked = true;
            }
         }
      }
   }

   private double gapInFront(AABB box, Direction facing) {
      return switch (facing) {
         case UP -> box.minY - (this.worldPosition.getY() + 1.0);
         case DOWN -> this.worldPosition.getY() - box.maxY;
         case NORTH -> this.worldPosition.getZ() - box.maxZ;
         case SOUTH -> box.minZ - (this.worldPosition.getZ() + 1.0);
         case EAST -> box.minX - (this.worldPosition.getX() + 1.0);
         case WEST -> this.worldPosition.getX() - box.maxX;
         default -> throw new MatchException(null, null);
      };
   }

   private void blowParticles(float air, Direction facing, Level level, boolean waterInFront) {
      if (level.random.nextFloat() < air) {
         BellowsBlockTile.AirType type = BellowsBlockTile.AirType.BUBBLE;
         BlockPos facingPos = this.worldPosition.relative(facing);
         BlockPos frontPos = facingPos;
         boolean hasSponge = false;
         if (!waterInFront) {
            BlockState frontState = level.getBlockState(facingPos);
            if (frontState.getBlock() instanceof WetSpongeBlock) {
               hasSponge = true;
               frontPos = frontPos.relative(facing);
            }

            type = BellowsBlockTile.AirType.AIR;
         }

         if (!Block.canSupportCenter(level, frontPos, facing.getOpposite())) {
            BlockPos p = this.worldPosition;
            if (hasSponge) {
               EnumSet<Direction> directions = EnumSet.allOf(Direction.class);
               directions.remove(facing.getOpposite());
               directions.remove(facing);

               for (Direction d : directions) {
                  if (level.getBlockState(facingPos.relative(d)).is(ModRegistry.SOAP_BLOCK.get())) {
                     type = BellowsBlockTile.AirType.SOAP;
                     p = facingPos;
                     break;
                  }
               }

               if (type != BellowsBlockTile.AirType.SOAP) {
                  return;
               }
            }

            this.spawnParticle(level, p, facing, type);
         }
      }
   }

   private <T extends BlockEntity> void tickFurnaces(BlockPos frontPos, BlockState frontState, Level level, T tile) {
      if (tile != null) {
         BlockEntityTicker<T> ticker = frontState.getTicker(level, tile.getType());
         if (ticker != null) {
            ticker.tick(level, frontPos, frontState, tile);
         }
      }
   }

   private void tickFurnaces(BlockPos pos, Level level) {
      BlockState state = level.getBlockState(pos);
      if (state.is(ModTags.BELLOWS_TICKABLE_TAG)) {
         BlockEntity te = level.getBlockEntity(pos);
         this.tickFurnaces(pos, state, level, te);
      } else if (state.getBlock() instanceof ChangeOverTimeBlock && level instanceof ServerLevel serverLevel) {
         state.randomTick(serverLevel, pos, level.random);
      }
   }

   private void refreshFire(int n, Direction facing, BlockPos frontPos, Level level) {
      for (int i = 0; i < n; i++) {
         BlockState fb = level.getBlockState(frontPos);
         if (fb.getBlock() instanceof FireBlock) {
            int age = (Integer)fb.getValue(FireBlock.AGE);
            if (age != 0) {
               level.setBlock(frontPos, (BlockState)fb.setValue(FireBlock.AGE, Mth.clamp(age - 7, 0, 15)), 4);
            }
         }

         frontPos = frontPos.relative(facing);
      }
   }

   private float getPeriodForPower(int power) {
      return CommonConfigs.Redstone.BELLOWS_PERIOD.get().intValue() - (float)(power - 1) * CommonConfigs.Redstone.BELLOWS_POWER_SCALING.get().intValue();
   }

   private void pushAir(Level level, BlockPos pos, BlockState state, int power, long time, float period, float airIntensity) {
      Direction facing = (Direction)state.getValue(BellowsBlock.FACING);
      BlockPos frontPos = pos.relative(facing);
      FluidState fluid = level.getFluidState(frontPos);
      if (level.isClientSide) {
         this.blowParticles(airIntensity, facing, level, fluid.getType().is(FluidTags.WATER));
      } else if (fluid.isEmpty()) {
         float range = CommonConfigs.Redstone.BELLOWS_RANGE.get().intValue();
         if (airIntensity > 0.0F) {
            this.pushEntities(facing, period, range, level);
         }

         if (time % (10 - power / 2) == 0L) {
            this.tickFurnaces(frontPos, level);
         }

         int n = 0;

         for (int a = 0; a <= range; a++) {
            if (time % (15L * (a + 1)) != 0L) {
               n = a;
               break;
            }
         }

         this.refreshFire(n, facing, frontPos, level);
      }
   }

   public boolean inLineOfSight(double gap, Direction facing, Level level) {
      for (int i = 1; i <= Mth.floor(gap); i++) {
         if (Block.canSupportCenter(level, this.worldPosition.relative(facing, i), facing.getOpposite())) {
            return false;
         }
      }

      return true;
   }

   protected void spawnParticle(Level world, BlockPos pos, Direction dir, BellowsBlockTile.AirType airType) {
      if (airType == BellowsBlockTile.AirType.SOAP) {
         for (int m = 0; m < 1 + world.random.nextInt(3); m++) {
            ParticleUtil.spawnParticleOnFace(world, pos, dir, (ParticleOptions)ModParticles.SUDS_PARTICLE.get(), 0.3F, 0.5F, true);
         }
      } else {
         double xo = dir.getStepX();
         double yo = dir.getStepY();
         double zo = dir.getStepZ();
         double x = xo * 0.5 + pos.getX() + 0.5 + (world.random.nextFloat() - 0.5) / 3.0;
         double y = yo * 0.5 + pos.getY() + 0.5 + (world.random.nextFloat() - 0.5) / 3.0;
         double z = zo * 0.5 + pos.getZ() + 0.5 + (world.random.nextFloat() - 0.5) / 3.0;
         double vel = 0.125F + world.random.nextFloat() * 0.2F;
         double velX = xo * vel;
         double velY = yo * vel;
         double velZ = zo * vel;
         if (airType == BellowsBlockTile.AirType.BUBBLE) {
            world.addParticle(ParticleTypes.BUBBLE, x, y, z, velX * 0.8, velY * 0.8, velZ * 0.8);
         } else {
            world.addParticle(ParticleTypes.SMOKE, x, y, z, velX, velY, velZ);
         }
      }
   }

   public Direction getDirection() {
      return (Direction)this.getBlockState().getValue(BellowsBlock.FACING);
   }

   protected void loadAdditional(CompoundTag tag, Provider registries) {
      super.loadAdditional(tag, registries);
      this.startTime = tag.getLong("Offset");
   }

   protected void saveAdditional(CompoundTag tag, Provider registries) {
      super.saveAdditional(tag, registries);
      tag.putLong("Offset", this.startTime);
   }

   public ClientboundBlockEntityDataPacket getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }

   public CompoundTag getUpdateTag(Provider registries) {
      return this.saveWithoutMetadata(registries);
   }

   public void onSteppedOn(Entity entityIn) {
      if (!this.isPressed) {
         double b = entityIn.getBoundingBox().getSize();
         if (b > 0.8 && ((Direction)this.getBlockState().getValue(BellowsBlock.FACING)).getAxis() != Axis.Y) {
            this.isPressed = true;
         }
      }
   }

   protected enum AirType {
      AIR,
      BUBBLE,
      SOAP;
   }
}

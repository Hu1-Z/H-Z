package net.mehvahdjukaar.supplementaries.common.block.tiles;

import java.util.List;
import net.mehvahdjukaar.supplementaries.common.block.ModBlockProperties;
import net.mehvahdjukaar.supplementaries.common.block.blocks.SpringLauncherArmBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.SpringLauncherBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.SpringLauncherHeadBlock;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class SpringLauncherArmBlockTile extends BlockEntity {
   private int age;
   private double increment;
   private double offset;
   private double prevOffset;
   private int dx;
   private int dy;
   private int dz;

   public SpringLauncherArmBlockTile(BlockPos pos, BlockState state) {
      super(ModRegistry.SPRING_LAUNCHER_ARM_TILE.get(), pos, state);
      boolean extending = (Boolean)state.getValue(ModBlockProperties.EXTENDING);
      Direction dir = (Direction)state.getValue(BlockStateProperties.FACING);
      this.age = 0;
      if (extending) {
         this.increment = 0.5;
         this.offset = -1.0;
         this.prevOffset = -1.0;
      } else {
         this.increment = -0.5;
         this.offset = 0.0;
         this.prevOffset = 0.0;
      }

      Vec3i v = dir.getNormal();
      this.dx = v.getX();
      this.dy = v.getY();
      this.dz = v.getZ();
   }

   public static void tick(Level level, BlockPos pos, BlockState state, SpringLauncherArmBlockTile tile) {
      boolean extending = (Boolean)state.getValue(SpringLauncherArmBlock.EXTENDING);
      if (level.isClientSide && extending) {
         double x = pos.getX() + 0.5 + tile.dx * tile.offset;
         double y = pos.getY() + tile.dy * tile.offset;
         double z = pos.getZ() + 0.5 + tile.dz * tile.offset;
         RandomSource random = level.random;

         for (int l = 0; l < 2; l++) {
            double d0 = x + random.nextFloat() - 0.5;
            double d1 = y + random.nextFloat() + 0.5;
            double d2 = z + random.nextFloat() - 0.5;
            double d3 = (random.nextFloat() - 0.5) * 0.05;
            double d4 = (random.nextFloat() - 0.5) * 0.05;
            double d5 = (random.nextFloat() - 0.5) * 0.05;
            level.addParticle(ParticleTypes.CLOUD, d0, d1, d2, d3, d4, d5);
         }
      }

      if (tile.age > 1) {
         tile.prevOffset = tile.offset;
         if (!level.isClientSide) {
            Direction dir = (Direction)state.getValue(SpringLauncherArmBlock.FACING);
            if (extending) {
               BlockState state1 = ModRegistry.SPRING_LAUNCHER_HEAD.get().defaultBlockState();
               level.setBlock(pos, (BlockState)state1.setValue(SpringLauncherHeadBlock.FACING, dir), 3);
            } else {
               BlockState _bs = ModRegistry.SPRING_LAUNCHER.get().defaultBlockState();
               BlockPos behindPos = pos.relative(tile.getDirection().getOpposite());
               BlockState oldState = level.getBlockState(behindPos);
               if (((BlockState)_bs.setValue(SpringLauncherBlock.FACING, dir)).setValue(SpringLauncherBlock.EXTENDED, true) == oldState) {
                  level.setBlock(behindPos, (BlockState)oldState.setValue(SpringLauncherBlock.EXTENDED, false), 3);
               }

               level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
            }
         }
      } else {
         tile.age++;
         tile.prevOffset = tile.offset;
         tile.offset = tile.offset + tile.increment;
         if (extending) {
            AABB p_bb = tile.getAdjustedBoundingBox();
            List<Entity> list1 = level.getEntities(null, p_bb);
            if (!list1.isEmpty()) {
               for (Entity entity : list1) {
                  if (entity.getPistonPushReaction() != PushReaction.IGNORE) {
                     Vec3 vec3d = entity.getDeltaMovement();
                     double d1 = vec3d.x;
                     double d2 = vec3d.y;
                     double d3 = vec3d.z;
                     double speed = CommonConfigs.Redstone.LAUNCHER_VEL.get();
                     if (tile.dx != 0) {
                        d1 = tile.dx * speed;
                     }

                     if (tile.dy != 0) {
                        d2 = tile.dy * speed;
                     }

                     if (tile.dz != 0) {
                        d3 = tile.dz * speed;
                     }

                     entity.setDeltaMovement(d1, d2, d3);
                     entity.hurtMarked = true;
                     tile.moveCollidedEntity(entity, p_bb);
                  }
               }
            }
         }
      }
   }

   public int getAge() {
      return this.age;
   }

   public double getRenderOffset(float partialTicks) {
      return Mth.lerp(partialTicks, this.prevOffset, this.offset);
   }

   public AABB getAdjustedBoundingBox() {
      return new AABB(this.worldPosition).move(this.dx * this.offset, this.dy * this.offset, this.dz * this.offset);
   }

   private void moveCollidedEntity(Entity entity, AABB aabb) {
      AABB boundingBox = entity.getBoundingBox();
      double dx = 0.0;
      double dy = 0.0;
      double dz = 0.0;
      switch (this.getDirection()) {
         case UP:
            dy = aabb.maxY - boundingBox.minY;
            break;
         case DOWN:
            dy = aabb.minY - boundingBox.maxY;
            break;
         case NORTH:
            dz = aabb.minZ - boundingBox.maxZ;
            break;
         case SOUTH:
            dz = aabb.maxZ - boundingBox.minZ;
            break;
         case WEST:
            dx = aabb.minX - boundingBox.maxX;
            break;
         case EAST:
            dx = aabb.maxX - boundingBox.minX;
            break;
         default:
            dy = 0.0;
      }

      entity.move(MoverType.PISTON, new Vec3(dx, dy, dz));
   }

   public Direction getDirection() {
      return (Direction)this.getBlockState().getValue(SpringLauncherArmBlock.FACING);
   }

   public boolean getExtending() {
      return (Boolean)this.getBlockState().getValue(SpringLauncherArmBlock.EXTENDING);
   }

   protected void loadAdditional(CompoundTag tag, Provider registries) {
      super.loadAdditional(tag, registries);
      this.age = tag.getInt("Age");
      this.offset = tag.getDouble("Offset");
      this.prevOffset = tag.getDouble("PrevOffset");
      this.increment = tag.getDouble("Increment");
      this.dx = tag.getInt("Dx");
      this.dy = tag.getInt("Dy");
      this.dz = tag.getInt("Dz");
   }

   protected void saveAdditional(CompoundTag tag, Provider registries) {
      super.saveAdditional(tag, registries);
      tag.putInt("Age", this.age);
      tag.putDouble("Offset", this.offset);
      tag.putDouble("PrevOffset", this.prevOffset);
      tag.putDouble("Increment", this.increment);
      tag.putInt("Dx", this.dx);
      tag.putInt("Dy", this.dy);
      tag.putInt("Dz", this.dz);
   }

   public CompoundTag getUpdateTag(Provider registries) {
      return super.getUpdateTag(registries);
   }

   public void retractOnFallOn() {
      this.age = 1;
      this.offset = -0.5;
      this.level.setBlockAndUpdate(this.worldPosition, this.getBlockState());
      this.setChanged();
   }
}

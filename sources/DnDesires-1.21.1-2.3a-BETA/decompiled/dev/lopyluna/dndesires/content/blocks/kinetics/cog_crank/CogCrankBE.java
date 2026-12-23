package dev.lopyluna.dndesires.content.blocks.kinetics.cog_crank;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.content.kinetics.base.GeneratingKineticBlockEntity;
import com.simibubi.create.content.kinetics.base.IRotate;
import com.simibubi.create.content.kinetics.simpleRelays.ICogWheel;
import com.tterrag.registrate.util.entry.BlockEntry;
import dev.lopyluna.dndesires.register.DesiresBlocks;
import dev.lopyluna.dndesires.register.client.DesiresPartialModels;
import java.util.List;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class CogCrankBE extends GeneratingKineticBlockEntity {
   public int inUse;
   public boolean backwards;
   public float independentAngle;
   public float chasingVelocity;

   public CogCrankBE(BlockEntityType<?> type, BlockPos pos, BlockState state) {
      super(type, pos, state);
   }

   public boolean isLarge() {
      return this.getBlockState().getBlock() instanceof CogCrankBlock block && block.isLarge;
   }

   public BlockEntry<CogCrankBlock> getBlockEntry() {
      return this.isLarge() ? DesiresBlocks.LARGE_COG_CRANK : DesiresBlocks.COG_CRANK;
   }

   public Direction facing(Axis axis) {
      return Direction.fromAxisAndDirection(axis, AxisDirection.POSITIVE);
   }

   public void turn(boolean back) {
      assert this.level != null;
      boolean update = this.getGeneratedSpeed() == 0.0F || back != this.backwards;
      this.inUse = 10;
      this.backwards = back;
      if (update && !this.level.isClientSide) {
         this.updateGeneratedRotation();
      }
   }

   public float getIndependentAngle(float partialTicks) {
      return (this.independentAngle + partialTicks * this.chasingVelocity) / 360.0F;
   }

   public float getGeneratedSpeed() {
      BlockState state = this.getBlockState();
      return state.getBlock() instanceof CogCrankBlock crank
         ? convertToDirection(
            (this.inUse == 0 ? 0 : (this.clockwise() ? -1 : 1)) * crank.getRotationSpeed(), this.facing((Axis)state.getValue(CogCrankBlock.AXIS))
         )
         : 0.0F;
   }

   protected boolean clockwise() {
      return this.backwards;
   }

   public void write(CompoundTag compound, Provider registries, boolean clientPacket) {
      compound.putInt("InUse", this.inUse);
      compound.putBoolean("Backwards", this.backwards);
      super.write(compound, registries, clientPacket);
   }

   protected void read(CompoundTag compound, Provider registries, boolean clientPacket) {
      this.inUse = compound.getInt("InUse");
      this.backwards = compound.getBoolean("Backwards");
      super.read(compound, registries, clientPacket);
   }

   public void tick() {
      super.tick();
      assert this.level != null;
      float actualSpeed = this.getSpeed();
      this.chasingVelocity = this.chasingVelocity + (actualSpeed * 10.0F / 3.0F - this.chasingVelocity) * 0.25F;
      this.independentAngle = this.independentAngle + this.chasingVelocity;
      if (this.inUse > 0 && --this.inUse == 0 && !this.level.isClientSide) {
         this.sequenceContext = null;
         this.updateGeneratedRotation();
      }
   }

   @OnlyIn(Dist.CLIENT)
   public SuperByteBuffer getRenderedHandle() {
      BlockState blockState = this.getBlockState();
      Axis axis = blockState.getOptionalValue(CogCrankBlock.AXIS).orElse(Axis.Y);
      return CachedBuffers.partialFacing(DesiresPartialModels.COG_CRANK_HANDLE, blockState, this.facing(axis));
   }

   @OnlyIn(Dist.CLIENT)
   public boolean shouldRenderCog() {
      return true;
   }

   protected Block getStressConfigKey() {
      BlockEntry<CogCrankBlock> entry = this.getBlockEntry();
      return entry.has(this.getBlockState()) ? (Block)entry.get() : (Block)AllBlocks.COPPER_VALVE_HANDLE.get();
   }

   @OnlyIn(Dist.CLIENT)
   public void tickAudio() {
      super.tickAudio();
      if (this.inUse > 0 && AnimationTickHolder.getTicks() % 10 == 0) {
         BlockEntry<CogCrankBlock> entry = this.getBlockEntry();
         if (!entry.has(this.getBlockState())) {
            return;
         }

         AllSoundEvents.CRANKING.playAt(this.level, this.worldPosition, this.inUse / 2.5F, 0.65F + (10 - this.inUse) / 10.0F, true);
      }
   }

   protected boolean canPropagateDiagonally(IRotate block, BlockState state) {
      return state.getBlock() instanceof ICogWheel || block instanceof ICogWheel;
   }

   public List<BlockPos> addPropagationLocations(IRotate block, BlockState state, List<BlockPos> neighbours) {
      if (!ICogWheel.isLargeCog(state)) {
         return super.addPropagationLocations(block, state, neighbours);
      }

      for (BlockPos offset : BlockPos.betweenClosed(-1, -1, -1, 1, 1, 1)) {
         if (offset.distSqr(BlockPos.ZERO) == 2.0) {
            neighbours.add(this.worldPosition.offset(offset));
         }
      }

      return neighbours;
   }
}

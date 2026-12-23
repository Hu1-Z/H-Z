package net.luckystudio.cozyhome.block.custom.clocks.grandfather_clock;

import net.luckystudio.cozyhome.block.custom.clocks.ClockFunctionalityHandler;
import net.luckystudio.cozyhome.block.util.ModBlockEntityTypes;
import net.luckystudio.cozyhome.block.util.interfaces.ClockBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.component.DataComponentMap.Builder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity.DataComponentInput;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class GrandfatherClockBlockEntity extends BlockEntity implements ClockBlock {
   public float lastHourHandAngle = 0.0F;
   public float currentHourHandAngle = 0.0F;
   public float lastMinuteHandAngle = 0.0F;
   public float currentMinuteHandAngle = 0.0F;
   public float lastPendulumAngle = 0.0F;
   public float currentPendulumAngle = 0.0F;
   public float hourHandSpeed = 0.0F;
   int ticks = 0;

   public GrandfatherClockBlockEntity(BlockPos pos, BlockState state) {
      super(ModBlockEntityTypes.GRANDFATHER_CLOCK_BLOCK_ENTITY, pos, state);
   }

   public static void tick(Level world, BlockPos pos, BlockState state, GrandfatherClockBlockEntity blockEntity) {
      blockEntity.incrementTicks();
      ClockFunctionalityHandler.handleHandRotations(world, pos, state, blockEntity);
      ClockFunctionalityHandler.handleGrandfatherClock(world, pos, state, blockEntity, 7.5F);
   }

   protected void saveAdditional(CompoundTag nbt, Provider registryLookup) {
      super.saveAdditional(nbt, registryLookup);
   }

   protected void loadAdditional(CompoundTag nbt, Provider registryLookup) {
      super.loadAdditional(nbt, registryLookup);
   }

   protected void applyImplicitComponents(DataComponentInput components) {
      super.applyImplicitComponents(components);
   }

   protected void collectImplicitComponents(Builder componentMapBuilder) {
      super.collectImplicitComponents(componentMapBuilder);
   }

   @Nullable
   public Packet<ClientGamePacketListener> getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }

   public CompoundTag getUpdateTag(Provider registryLookup) {
      return this.saveWithoutMetadata(registryLookup);
   }

   public void removeComponentsFromTag(CompoundTag nbt) {
   }

   @Override
   public int getTicks() {
      return this.ticks;
   }

   @Override
   public void incrementTicks() {
      this.ticks++;
   }

   @Override
   public float getCurrentHourHandAngle() {
      return this.currentHourHandAngle;
   }

   @Override
   public void setCurrentHourHandAngle(float angle) {
      this.currentHourHandAngle = angle;
   }

   @Override
   public float getLastHourHandAngle() {
      return this.lastHourHandAngle;
   }

   @Override
   public void setLastHourHandAngle(float angle) {
      this.lastHourHandAngle = angle;
   }

   @Override
   public float getCurrentMinuteHandAngle() {
      return this.currentMinuteHandAngle;
   }

   @Override
   public void setCurrentMinuteHandAngle(float angle) {
      this.currentMinuteHandAngle = angle;
   }

   @Override
   public float getLastMinuteHandAngle() {
      return this.lastMinuteHandAngle;
   }

   @Override
   public void setLastMinuteHandAngle(float angle) {
      this.lastMinuteHandAngle = angle;
   }

   @Override
   public float getCurrentPendulumAngle() {
      return this.currentPendulumAngle;
   }

   @Override
   public void setCurrentPendulumAngle(float angle) {
      this.currentPendulumAngle = angle;
   }

   @Override
   public float getLastPendulumAngle() {
      return this.lastPendulumAngle;
   }

   @Override
   public void setLastPendulumAngle(float angle) {
      this.lastPendulumAngle = angle;
   }

   @Override
   public Level getLevel() {
      return super.getLevel();
   }
}

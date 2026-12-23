package dev.lopyluna.dndesires.content.blocks.kinetics.stirling_engine;

import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.contraptions.bearing.WindmillBearingBlockEntity.RotationDirection;
import com.simibubi.create.content.kinetics.base.GeneratingKineticBlockEntity;
import com.simibubi.create.content.kinetics.base.IRotate;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.foundation.advancement.AllAdvancements;
import com.simibubi.create.foundation.advancement.CreateAdvancement;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollOptionBehaviour;
import com.simibubi.create.foundation.utility.CreateLang;
import dev.lopyluna.dndesires.content.blocks.kinetics.stirling_engine.flywheel.PoweredFlywheelBE;
import dev.lopyluna.dndesires.mixins.FurnaceBEAccessor;
import dev.lopyluna.dndesires.register.DesiresBlocks;
import dev.lopyluna.dndesires.register.DesiresTags;
import java.lang.ref.WeakReference;
import java.util.List;
import javax.annotation.Nullable;
import net.createmod.catnip.math.AngleHelper;
import net.createmod.catnip.platform.CatnipServices;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class StirlingEngineBE extends SmartBlockEntity implements IHaveGoggleInformation {
   protected ScrollOptionBehaviour<RotationDirection> movementDirection;
   public WeakReference<PoweredFlywheelBE> target;
   public WeakReference<AbstractFurnaceBlockEntity> source;
   public float prevAngle = 0.0F;
   public int delayedTimer = 0;

   public StirlingEngineBE(BlockEntityType<?> type, BlockPos pos, BlockState state) {
      super(type, pos, state);
      this.source = new WeakReference<>(null);
      this.target = new WeakReference<>(null);
   }

   public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
      this.movementDirection = new ScrollOptionBehaviour(
         RotationDirection.class, CreateLang.translateDirect("contraptions.windmill.rotation_direction", new Object[0]), this, new StirlingEngineValueBox()
      );
      this.movementDirection.onlyActiveWhen(() -> {
         PoweredFlywheelBE flywheel = this.getFlywheel();
         return flywheel == null || !flywheel.hasSource();
      });
      this.movementDirection.withCallback($ -> this.onDirectionChanged());
      behaviours.add(this.movementDirection);
      this.registerAwardables(behaviours, new CreateAdvancement[]{AllAdvancements.STEAM_ENGINE});
   }

   private void onDirectionChanged() {
   }

   public void tick() {
      super.tick();
      if (this.level != null) {
         AbstractFurnaceBlockEntity furnace = this.getFurnace();
         PoweredFlywheelBE flywheel = this.getFlywheel();
         if (furnace != null && flywheel != null && this.isValid()) {
            BlockState shaftState = flywheel.getBlockState();
            Axis targetAxis = Axis.X;
            if (shaftState.getBlock() instanceof IRotate ir) {
               targetAxis = ir.getRotationAxis(shaftState);
            }

            boolean verticalTarget = targetAxis == Axis.Y;
            BlockState blockState = this.getBlockState();
            if (DesiresBlocks.STIRLING_ENGINE.has(blockState)) {
               Direction facing = StirlingEngineBlock.getFacing(blockState);
               if (facing.getAxis() == Axis.Y) {
                  facing = (Direction)blockState.getValue(StirlingEngineBlock.FACING);
               }

               BlockState furnaceState = furnace.getBlockState();
               float multiplier = furnaceState.is(DesiresTags.BlockTags.SUPER_STRONG_FURNACE.tag)
                  ? 1.0F
                  : (
                     furnaceState.is(DesiresTags.BlockTags.STRONG_FURNACE.tag)
                        ? 0.75F
                        : (furnaceState.is(DesiresTags.BlockTags.WEAK_FURNACE.tag) ? 0.25F : 0.5F)
                  );
               FurnaceBEAccessor access = (FurnaceBEAccessor)furnace;
               float smelting = access.getCookingProgress$D2D() > 0 && access.getCookingTotalTime$D2D() > 0 ? 1.0F : 0.0F;
               if (smelting > 0.0F) {
                  this.award(AllAdvancements.STEAM_ENGINE);
               }

               if (smelting > 0.0F && this.delayedTimer < 6) {
                  this.delayedTimer++;
               } else if (this.delayedTimer > 0) {
                  this.delayedTimer--;
               }

               float efficiency = this.delayedTimer > 1 ? multiplier : 0.0F;
               int conveyedSpeedLevel = efficiency == 0.0F ? 1 : (verticalTarget ? 1 : (int)GeneratingKineticBlockEntity.convertToDirection(1.0F, facing));
               if (targetAxis == Axis.Z) {
                  conveyedSpeedLevel *= -1;
               }

               if (this.movementDirection.get() == RotationDirection.COUNTER_CLOCKWISE) {
                  conveyedSpeedLevel *= -1;
               }

               float shaftSpeed = flywheel.getTheoreticalSpeed();
               if (flywheel.hasSource() && shaftSpeed != 0.0F && conveyedSpeedLevel != 0 && shaftSpeed > 0.0F != conveyedSpeedLevel > 0) {
                  this.movementDirection.setValue(1 - ((RotationDirection)this.movementDirection.get()).ordinal());
                  conveyedSpeedLevel *= -1;
               }

               flywheel.update(facing.getOpposite(), this.worldPosition, conveyedSpeedLevel, efficiency);
               if (this.level.isClientSide) {
                  CatnipServices.PLATFORM.executeOnClientOnly(() -> this::spawnEffects);
               }
            }
         } else if (!this.level.isClientSide()) {
            if (flywheel != null) {
               if (flywheel.getBlockPos().subtract(this.worldPosition).equals(flywheel.enginePos)) {
                  if (flywheel.engineEfficiency != 0.0F) {
                     Direction facing = StirlingEngineBlock.getFacing(this.getBlockState());
                     if (this.level.isLoaded(this.worldPosition.relative(facing.getOpposite()))) {
                        flywheel.update(facing.getOpposite(), this.worldPosition, 0, 0.0F);
                     }
                  }
               }
            }
         }
      }
   }

   protected void write(CompoundTag tag, Provider registries, boolean clientPacket) {
      tag.putInt("DelayedTimer", this.delayedTimer);
      super.write(tag, registries, clientPacket);
   }

   protected void read(CompoundTag tag, Provider registries, boolean clientPacket) {
      super.read(tag, registries, clientPacket);
      this.delayedTimer = tag.getInt("DelayedTimer");
   }

   public void remove() {
      PoweredFlywheelBE flywheel = this.getFlywheel();
      if (flywheel != null) {
         flywheel.remove(this.worldPosition);
      }

      super.remove();
   }

   @OnlyIn(Dist.CLIENT)
   protected AABB createRenderBoundingBox() {
      return super.createRenderBoundingBox().inflate(2.0);
   }

   public PoweredFlywheelBE getFlywheel() {
      PoweredFlywheelBE flywheel = this.target.get();
      if (flywheel == null || flywheel.isRemoved() || !flywheel.canBePoweredBy(this.worldPosition)) {
         if (flywheel != null) {
            this.target = new WeakReference<>(null);
         }

         Direction facing = StirlingEngineBlock.getFacing(this.getBlockState());
         if (this.level != null
            && this.level.getBlockEntity(this.worldPosition.relative(facing, 2)) instanceof PoweredFlywheelBE ps
            && ps.canBePoweredBy(this.worldPosition)) {
            flywheel = ps;
            this.target = new WeakReference<>(ps);
         }
      }

      return flywheel;
   }

   public AbstractFurnaceBlockEntity getFurnace() {
      AbstractFurnaceBlockEntity furnace = this.source.get();
      if (furnace == null || furnace.isRemoved()) {
         if (furnace != null) {
            this.source = new WeakReference<>(null);
         }

         Direction facing = StirlingEngineBlock.getFacing(this.getBlockState());
         if (this.level != null && this.level.getBlockEntity(this.worldPosition.relative(facing.getOpposite())) instanceof AbstractFurnaceBlockEntity be) {
            furnace = be;
            this.source = new WeakReference<>(be);
         }
      }

      return furnace;
   }

   public boolean isValid() {
      Level level = this.getLevel();
      return level == null
         ? false
         : level.getBlockEntity(this.getBlockPos().relative(StirlingEngineBlock.getConnectedDirection(this.getBlockState()).getOpposite())) instanceof AbstractFurnaceBlockEntity;
   }

   @OnlyIn(Dist.CLIENT)
   private void spawnEffects() {
      assert this.level != null;
      Float targetAngle = this.getTargetAngle();
      PoweredFlywheelBE ste = this.target.get();
      if (ste != null) {
         if (ste.isPoweredBy(this.worldPosition)) {
            if (targetAngle != null) {
               float angle = AngleHelper.deg(targetAngle.floatValue());
               angle += angle < 0.0F ? -105.0F : 285.0F;
               angle %= 360.0F;
               PoweredFlywheelBE flywheel = this.getFlywheel();
               if (flywheel != null && flywheel.getSpeed() != 0.0F) {
                  if (!(angle >= 0.0F) || this.prevAngle > 180.0F && angle < 180.0F) {
                     if (!(angle < 0.0F) || this.prevAngle < -180.0F && angle > -180.0F) {
                        AbstractFurnaceBlockEntity sourceBE = this.source.get();
                        if (sourceBE != null) {
                           float volume = 1.5F;
                           float pitch = 0.28F + this.level.random.nextFloat() * 0.1F;
                           this.level
                              .playLocalSound(
                                 this.worldPosition.getX(),
                                 this.worldPosition.getY(),
                                 this.worldPosition.getZ(),
                                 SoundEvents.CANDLE_EXTINGUISH,
                                 SoundSource.BLOCKS,
                                 volume,
                                 pitch,
                                 false
                              );
                           AllSoundEvents.STEAM.playAt(this.level, this.worldPosition, volume / 16.0F, 0.25F, false);
                        }

                        this.prevAngle = angle;
                     } else {
                        this.prevAngle = angle;
                     }
                  } else {
                     this.prevAngle = angle;
                  }
               }
            }
         }
      }
   }

   @Nullable
   @OnlyIn(Dist.CLIENT)
   public Float getTargetAngle() {
      float angle = 0.0F;
      BlockState blockState = this.getBlockState();
      if (!DesiresBlocks.STIRLING_ENGINE.has(blockState)) {
         return null;
      }

      Direction facing = StirlingEngineBlock.getFacing(blockState);
      PoweredFlywheelBE flywheel = this.getFlywheel();
      Axis facingAxis = facing.getAxis();
      Axis axis = Axis.Y;
      if (flywheel == null) {
         return null;
      }

      axis = KineticBlockEntityRenderer.getRotationAxisOf(flywheel);
      angle = KineticBlockEntityRenderer.getAngleForBe(flywheel, flywheel.getBlockPos(), axis);
      if (axis == facingAxis) {
         return null;
      }

      if (axis.isHorizontal() && facingAxis == Axis.X ^ facing.getAxisDirection() == AxisDirection.POSITIVE) {
         angle *= -1.0F;
      }

      if (axis == Axis.X && facing == Direction.DOWN) {
         angle *= -1.0F;
      }

      return angle;
   }

   public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
      PoweredFlywheelBE flywheel = this.getFlywheel();
      return flywheel != null && flywheel.addToEngineTooltip(tooltip, isPlayerSneaking);
   }
}

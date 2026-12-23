package com.mrh0.createaddition.blocks.digital_adapter;

import com.simibubi.create.content.contraptions.bearing.MechanicalBearingBlockEntity;
import com.simibubi.create.content.contraptions.elevator.ElevatorPulleyBlockEntity;
import com.simibubi.create.content.contraptions.piston.MechanicalPistonBlockEntity;
import com.simibubi.create.content.contraptions.pulley.PulleyBlockEntity;
import com.simibubi.create.content.fluids.hosePulley.HosePulleyBlockEntity;
import com.simibubi.create.content.kinetics.gauge.SpeedGaugeBlockEntity;
import com.simibubi.create.content.kinetics.gauge.StressGaugeBlockEntity;
import com.simibubi.create.content.kinetics.speedController.SpeedControllerBlockEntity;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class DigitalAdapterBlockEntity extends BlockEntity {
   public final List<MutableComponent> textLines;
   public static final int MAX_LINES = 16;
   public static final MutableComponent EMPTY_LINE = Component.literal("");
   private int line = 1;

   public DigitalAdapterBlockEntity(BlockEntityType<?> tileEntityTypeIn, BlockPos pos, BlockState state) {
      super(tileEntityTypeIn, pos, state);
      this.textLines = new ArrayList<>();

      for (int i = 0; i < 16; i++) {
         this.textLines.add(EMPTY_LINE);
      }
   }

   public void incrementLine() {
      this.line = Math.min(this.line + 1, 16);
   }

   public void setTextLine(int ln, MutableComponent text) {
      if (ln >= 1 && ln <= 16) {
         this.textLines.set(ln - 1, text);
      }
   }

   public MutableComponent getTextLine(int ln) {
      return ln >= 1 && ln <= 16 ? this.textLines.get(ln - 1) : EMPTY_LINE;
   }

   public void clearLine(int ln) {
      this.setTextLine(ln, EMPTY_LINE);
   }

   public void clearAll() {
      for (int i = 1; i < 17; i++) {
         this.clearLine(i);
      }
   }

   public void append(int ln, MutableComponent text) {
      this.setTextLine(ln, this.getTextLine(ln).append(text));
   }

   public int getLine() {
      return this.line;
   }

   public int setLine(int ln) {
      return this.line = ln >= 1 && ln <= 16 ? ln : this.line;
   }

   public SpeedControllerBlockEntity getSpeedController(Direction dir) {
      BlockEntity be = this.level.getBlockEntity(this.getBlockPos().relative(dir));
      if (be == null) {
         return null;
      } else {
         return be instanceof SpeedControllerBlockEntity scte ? scte : null;
      }
   }

   public PulleyBlockEntity getRopePulley(Direction dir) {
      BlockEntity be = this.level.getBlockEntity(this.getBlockPos().relative(dir));
      if (be == null) {
         return null;
      } else {
         return be instanceof PulleyBlockEntity pte ? pte : null;
      }
   }

   public HosePulleyBlockEntity getHosePulley(Direction dir) {
      BlockEntity be = this.level.getBlockEntity(this.getBlockPos().relative(dir));
      if (be == null) {
         return null;
      } else {
         return be instanceof HosePulleyBlockEntity pte ? pte : null;
      }
   }

   public ElevatorPulleyBlockEntity getElevatorPulley(Direction dir) {
      BlockEntity be = this.level.getBlockEntity(this.getBlockPos().relative(dir));
      if (be == null) {
         return null;
      } else {
         return be instanceof ElevatorPulleyBlockEntity epbe ? epbe : null;
      }
   }

   public MechanicalPistonBlockEntity getMechanicalPiston(Direction dir) {
      BlockEntity be = this.level.getBlockEntity(this.getBlockPos().relative(dir));
      if (be == null) {
         return null;
      } else {
         return be instanceof MechanicalPistonBlockEntity mpte ? mpte : null;
      }
   }

   public MechanicalBearingBlockEntity getMechanicalBearing(Direction dir) {
      BlockEntity be = this.level.getBlockEntity(this.getBlockPos().relative(dir));
      if (be == null) {
         return null;
      } else {
         return be instanceof MechanicalBearingBlockEntity mpte ? mpte : null;
      }
   }

   public StressGaugeBlockEntity getStressGauge(Direction dir) {
      BlockEntity be = this.level.getBlockEntity(this.getBlockPos().relative(dir));
      if (be == null) {
         return null;
      } else {
         return be instanceof StressGaugeBlockEntity sgte ? sgte : null;
      }
   }

   public SpeedGaugeBlockEntity getSpeedGauge(Direction dir) {
      BlockEntity be = this.level.getBlockEntity(this.getBlockPos().relative(dir));
      if (be == null) {
         return null;
      } else {
         return be instanceof SpeedGaugeBlockEntity sgte ? sgte : null;
      }
   }

   public void setTargetSpeed(Direction dir, int speed) {
      SpeedControllerBlockEntity scte = this.getSpeedController(dir);
      if (scte != null) {
         scte.targetSpeed.setValue(speed);
      }
   }

   public int getTargetSpeed(Direction dir) {
      SpeedControllerBlockEntity scte = this.getSpeedController(dir);
      return scte == null ? 0 : scte.targetSpeed.getValue();
   }
}

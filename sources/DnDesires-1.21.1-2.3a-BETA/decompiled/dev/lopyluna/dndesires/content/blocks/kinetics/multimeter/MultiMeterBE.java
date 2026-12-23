package dev.lopyluna.dndesires.content.blocks.kinetics.multimeter;

import com.simibubi.create.content.kinetics.base.IRotate.SpeedLevel;
import com.simibubi.create.content.kinetics.base.IRotate.StressImpact;
import com.simibubi.create.content.kinetics.gauge.GaugeBlockEntity;
import com.simibubi.create.foundation.advancement.AllAdvancements;
import com.simibubi.create.foundation.advancement.CreateAdvancement;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.item.TooltipHelper;
import com.simibubi.create.foundation.utility.CreateLang;
import com.simibubi.create.infrastructure.config.AllConfigs;
import java.util.List;
import net.createmod.catnip.lang.LangBuilder;
import net.createmod.catnip.platform.CatnipServices;
import net.createmod.catnip.theme.Color;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class MultiMeterBE extends GaugeBlockEntity {
   static BlockPos lastSent;
   float stressTarget;

   public MultiMeterBE(BlockEntityType<?> typeIn, BlockPos pos, BlockState state) {
      super(typeIn, pos, state);
   }

   public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
      super.addBehaviours(behaviours);
      this.registerAwardables(behaviours, new CreateAdvancement[]{AllAdvancements.STRESSOMETER, AllAdvancements.STRESSOMETER_MAXED});
   }

   public void updateFromNetwork(float maxStress, float currentStress, int networkSize) {
      super.updateFromNetwork(maxStress, currentStress, networkSize);
      if (!StressImpact.isEnabled()) {
         this.dialTarget = this.mergeTarget(0.0F);
      } else if (this.isOverStressed()) {
         this.dialTarget = this.mergeTarget(1.125F);
      } else if (maxStress == 0.0F) {
         this.dialTarget = this.mergeTarget(0.0F);
      } else {
         this.dialTarget = this.mergeTarget(currentStress / maxStress);
      }

      if (this.dialTarget > 0.0F) {
         if (this.dialTarget < 0.5F) {
            this.color = this.mergeColor(Color.mixColors(65280, 16776960, this.dialTarget * 2.0F));
         } else if (this.dialTarget < 1.0F) {
            this.color = this.mergeColor(Color.mixColors(16776960, 16711680, this.dialTarget * 2.0F - 1.0F));
         } else {
            this.color = this.mergeColor(16711680);
         }
      }

      this.sendData();
      this.setChanged();
   }

   public static float getDialTarget(float speed) {
      speed = Math.abs(speed);
      float medium = ((Double)AllConfigs.server().kinetics.mediumSpeed.get()).floatValue();
      float fast = ((Double)AllConfigs.server().kinetics.fastSpeed.get()).floatValue();
      float max = ((Integer)AllConfigs.server().kinetics.maxRotationSpeed.get()).floatValue();
      float target;
      if (speed == 0.0F) {
         target = 0.0F;
      } else if (speed < medium) {
         target = Mth.lerp(speed / medium, 0.0F, 0.45F);
      } else if (speed < fast) {
         target = Mth.lerp((speed - medium) / (fast - medium), 0.45F, 0.75F);
      } else {
         target = Mth.lerp((speed - fast) / (max - fast), 0.75F, 1.125F);
      }

      return target;
   }

   public float mergeTarget(float stress) {
      this.stressTarget = stress;
      float currSpeed = this.getSpeed();
      float target = getDialTarget(Math.abs(currSpeed));
      if (currSpeed == 0.0F) {
         target = 0.0F;
      }

      return stress > 0.0F ? Mth.clamp(this.mergeFloat(stress, target), 0.0F, this.isOverStressed() ? 1.125F : 1.0F) : target;
   }

   public int mergeColor(int color) {
      return Color.mixColors(Color.mixColors(SpeedLevel.of(Math.abs(this.getSpeed())).getColor(), 16777215, 0.25F), color, 0.5F);
   }

   public float mergeFloat(float a, float b) {
      return a + (b - a) * 0.5F;
   }

   public void onSpeedChanged(float prevSpeed) {
      super.onSpeedChanged(prevSpeed);
      if (this.getSpeed() != 0.0F) {
         this.updateFromNetwork(this.capacity, this.stress, this.getOrCreateNetwork().getSize());
      } else {
         this.setChanged();
      }
   }

   public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
      if (!StressImpact.isEnabled()) {
         return false;
      }

      CreateLang.translate("gui.gauge.info_header", new Object[0]).forGoggles(tooltip);
      CreateLang.translate("gui.speedometer.title", new Object[0]).style(ChatFormatting.GRAY).forGoggles(tooltip);
      SpeedLevel.getFormattedSpeedText(this.speed, this.isOverStressed()).forGoggles(tooltip);
      float capacity = this.getNetworkCapacity();
      float stressFraction = this.getNetworkStress() / (capacity == 0.0F ? 1.0F : capacity);
      CreateLang.translate("gui.stressometer.title", new Object[0]).style(ChatFormatting.GRAY).forGoggles(tooltip);
      if (this.getTheoreticalSpeed() == 0.0F) {
         CreateLang.text(TooltipHelper.makeProgressBar(3, 0))
            .translate("gui.stressometer.no_rotation", new Object[0])
            .style(ChatFormatting.DARK_GRAY)
            .forGoggles(tooltip);
      } else {
         StressImpact.getFormattedStressText(stressFraction).forGoggles(tooltip);
         CreateLang.translate("gui.stressometer.capacity", new Object[0]).style(ChatFormatting.GRAY).forGoggles(tooltip);
         float remainingCapacity = capacity - this.getNetworkStress();
         LangBuilder su = CreateLang.translate("generic.unit.stress", new Object[0]);
         LangBuilder stressTip = CreateLang.number(remainingCapacity).add(su).style(StressImpact.of(stressFraction).getRelativeColor());
         if (remainingCapacity != capacity) {
            stressTip.text(ChatFormatting.GRAY, " / ").add(CreateLang.number(capacity).add(su).style(ChatFormatting.DARK_GRAY));
         }

         stressTip.forGoggles(tooltip, 1);
      }

      if (!this.worldPosition.equals(lastSent)) {
         CatnipServices.NETWORK.sendToServer(new GaugeObservedPacket(lastSent = this.worldPosition));
      }

      return true;
   }

   protected void read(CompoundTag compound, Provider registries, boolean clientPacket) {
      super.read(compound, registries, clientPacket);
      if (clientPacket && this.worldPosition.equals(lastSent)) {
         lastSent = null;
      }
   }

   public float getNetworkStress() {
      return this.stress;
   }

   public float getNetworkCapacity() {
      return this.capacity;
   }

   public void onObserved() {
      this.award(AllAdvancements.STRESSOMETER);
      if (Mth.equal(this.stressTarget, 1.0F)) {
         this.award(AllAdvancements.STRESSOMETER_MAXED);
      }
   }
}

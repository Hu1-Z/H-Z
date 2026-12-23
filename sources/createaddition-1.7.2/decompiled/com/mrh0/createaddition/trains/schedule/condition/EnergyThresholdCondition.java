package com.mrh0.createaddition.trains.schedule.condition;

import com.google.common.collect.ImmutableList;
import com.mrh0.createaddition.CreateAddition;
import com.mrh0.createaddition.blocks.portable_energy_interface.PortableEnergyManager;
import com.mrh0.createaddition.index.CAItems;
import com.simibubi.create.content.trains.entity.Carriage;
import com.simibubi.create.content.trains.entity.Train;
import com.simibubi.create.content.trains.schedule.condition.CargoThresholdCondition;
import com.simibubi.create.content.trains.schedule.condition.CargoThresholdCondition.Ops;
import com.simibubi.create.foundation.gui.ModularGuiLineBuilder;
import com.simibubi.create.foundation.utility.CreateLang;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.energy.IEnergyStorage;

public class EnergyThresholdCondition extends CargoThresholdCondition {
   protected Component getUnit() {
      return Component.literal("Kfe");
   }

   protected ItemStack getIcon() {
      return CAItems.CAPACITOR.asStack();
   }

   public ItemStack getSecondLineIcon() {
      return CAItems.CAPACITOR.asStack();
   }

   public int slotsTargeted() {
      return 0;
   }

   public boolean lazyTickCompletion(Level level, Train train, CompoundTag context) {
      return this.test(level, train, context);
   }

   protected boolean test(Level level, Train train, CompoundTag context) {
      Ops operator = this.getOperator();
      int target = this.getThreshold();
      int foundEnergy = 0;

      for (Carriage carriage : train.carriages) {
         if (carriage.anyAvailableEntity() != null) {
            IEnergyStorage ies = PortableEnergyManager.get(carriage.anyAvailableEntity().getContraption());
            if (ies != null) {
               foundEnergy += ies.getEnergyStored();
            }
         }
      }

      this.requestStatusToUpdate(foundEnergy / 1000, context);
      return operator.test(foundEnergy, target * 1000);
   }

   public List<Component> getTitleAs(String type) {
      return ImmutableList.of(
         CreateLang.translateDirect(
            "schedule.condition.threshold.train_holds",
            new Object[]{CreateLang.translateDirect("schedule.condition.threshold." + CreateLang.asId(this.getOperator().name()), new Object[0])}
         ),
         CreateLang.translateDirect(
               "schedule.condition.threshold.x_units_of_item",
               new Object[]{
                  this.getThreshold(),
                  Component.translatable("createaddition.schedule.condition.threshold.unit"),
                  Component.translatable("createaddition.schedule.condition.threshold.energy")
               }
            )
            .withStyle(ChatFormatting.DARK_AQUA)
      );
   }

   public ResourceLocation getId() {
      return CreateAddition.asResource("energy_threshold");
   }

   @OnlyIn(Dist.CLIENT)
   public void initConfigurationWidgets(ModularGuiLineBuilder builder) {
      super.initConfigurationWidgets(builder);
      builder.addSelectionScrollInput(
         71, 50, (i, l) -> i.forOptions(ImmutableList.of(Component.translatable("createaddition.schedule.condition.threshold.unit"))).titled(null), "Measure"
      );
   }

   public MutableComponent getWaitingStatus(Level level, Train train, CompoundTag tag) {
      int lastDisplaySnapshot = this.getLastDisplaySnapshot(tag);
      if (lastDisplaySnapshot == -1) {
         return Component.empty();
      }

      int offset = this.getOperator() == Ops.LESS ? -1 : (this.getOperator() == Ops.GREATER ? 1 : 0);
      return CreateLang.translateDirect(
         "schedule.condition.threshold.status",
         new Object[]{
            lastDisplaySnapshot, Math.max(0, this.getThreshold() + offset), Component.translatable("createaddition.schedule.condition.threshold.unit")
         }
      );
   }
}

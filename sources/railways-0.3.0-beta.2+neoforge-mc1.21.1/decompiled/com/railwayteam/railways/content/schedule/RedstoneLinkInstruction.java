package com.railwayteam.railways.content.schedule;

import com.google.common.collect.ImmutableList;
import com.railwayteam.railways.Railways;
import com.railwayteam.railways.mixin.AccessorScheduleRuntime;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.Create;
import com.simibubi.create.content.redstone.link.IRedstoneLinkable;
import com.simibubi.create.content.redstone.link.RedstoneLinkNetworkHandler.Frequency;
import com.simibubi.create.content.trains.entity.Carriage;
import com.simibubi.create.content.trains.entity.Train;
import com.simibubi.create.content.trains.graph.DiscoveredPath;
import com.simibubi.create.content.trains.schedule.ScheduleRuntime;
import com.simibubi.create.content.trains.schedule.ScheduleRuntime.State;
import com.simibubi.create.content.trains.schedule.destination.ScheduleInstruction;
import com.simibubi.create.foundation.gui.ModularGuiLineBuilder;
import com.simibubi.create.foundation.utility.CreateLang;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.createmod.catnip.data.Couple;
import net.createmod.catnip.data.Pair;
import net.createmod.catnip.data.WorldAttached;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jetbrains.annotations.Nullable;

public class RedstoneLinkInstruction extends ScheduleInstruction {
   public static WorldAttached<List<RedstoneLinkInstruction.CustomRedstoneActor>> customActors = new WorldAttached($ -> new ArrayList());
   public Couple<Frequency> freq = Couple.create(Frequency.EMPTY, Frequency.EMPTY);

   public static void tick(Level world) {
      List<RedstoneLinkInstruction.CustomRedstoneActor> actors = (List<RedstoneLinkInstruction.CustomRedstoneActor>)customActors.get(world);
      Iterator<RedstoneLinkInstruction.CustomRedstoneActor> actorIterator = actors.iterator();

      while (actorIterator.hasNext()) {
         RedstoneLinkInstruction.CustomRedstoneActor actor = actorIterator.next();
         actor.decrement();
         if (!actor.isAlive()) {
            Create.REDSTONE_LINK_NETWORK_HANDLER.removeFromNetwork(world, actor);
            actorIterator.remove();
         }
      }
   }

   public RedstoneLinkInstruction() {
      this.data.putInt("Power", 15);
   }

   public int slotsTargeted() {
      return 2;
   }

   public boolean supportsConditions() {
      return false;
   }

   public Pair<ItemStack, Component> getSummary() {
      return Pair.of(this.icon(), this.formatted());
   }

   private MutableComponent formatted() {
      return Component.translatable("railways.schedule.instruction.redstone_link.power", new Object[]{this.intData("Power")});
   }

   public List<Component> getSecondLineTooltip(int slot) {
      return ImmutableList.of(
         CreateLang.translateDirect(slot == 0 ? "logistics.firstFrequency" : "logistics.secondFrequency", new Object[0]).withStyle(ChatFormatting.RED)
      );
   }

   private ItemStack icon() {
      return new ItemStack((ItemLike)AllBlocks.REDSTONE_LINK.get());
   }

   public ResourceLocation getId() {
      return Railways.asResource("redstone_link");
   }

   public ItemStack getSecondLineIcon() {
      return this.icon();
   }

   public List<Component> getTitleAs(String type) {
      return ImmutableList.of(
         CreateLang.translateDirect("schedule.condition.redstone_link.frequency_powered", new Object[0]),
         Component.literal(" #1 ")
            .withStyle(ChatFormatting.GRAY)
            .append(((Frequency)this.freq.getFirst()).getStack().getHoverName().copy().withStyle(ChatFormatting.DARK_AQUA)),
         Component.literal(" #2 ")
            .withStyle(ChatFormatting.GRAY)
            .append(((Frequency)this.freq.getSecond()).getStack().getHoverName().copy().withStyle(ChatFormatting.DARK_AQUA))
      );
   }

   public void setItem(int slot, ItemStack stack) {
      this.freq.set(slot == 0, Frequency.of(stack));
      super.setItem(slot, stack);
   }

   public ItemStack getItem(int slot) {
      return ((Frequency)this.freq.get(slot == 0)).getStack();
   }

   protected void writeAdditional(Provider registries, CompoundTag tag) {
      super.writeAdditional(registries, tag);
      ListTag frequencyList = new ListTag();
      frequencyList.add(this.serializeFrequency(registries, (Frequency)this.freq.getFirst()));
      frequencyList.add(this.serializeFrequency(registries, (Frequency)this.freq.getSecond()));
      tag.put("Frequency", frequencyList);
   }

   private CompoundTag serializeFrequency(Provider registries, Frequency frequency) {
      return frequency != null && !frequency.getStack().isEmpty() && frequency.getStack().save(registries) instanceof CompoundTag ct ? ct : new CompoundTag();
   }

   protected void readAdditional(Provider registries, CompoundTag tag) {
      super.readAdditional(registries, tag);
      if (tag.contains("Frequency", 9)) {
         ListTag list = tag.getList("Frequency", 10);
         if (list.size() >= 2) {
            ItemStack first = ItemStack.parseOptional(registries, list.getCompound(0));
            ItemStack second = ItemStack.parseOptional(registries, list.getCompound(1));
            this.freq = Couple.create(Frequency.of(first), Frequency.of(second));
            return;
         }
      }

      this.freq = Couple.create(Frequency.EMPTY, Frequency.EMPTY);
   }

   @OnlyIn(Dist.CLIENT)
   public void initConfigurationWidgets(ModularGuiLineBuilder builder) {
      builder.addScrollInput(
         20,
         101,
         (si, l) -> si.withRange(1, 16)
            .withStepFunction(c -> c.shift ? 5 : 1)
            .titled(Component.translatable("railways.schedule.instruction.redstone_link.power_edit_box")),
         "Power"
      );
   }

   @Nullable
   public DiscoveredPath start(ScheduleRuntime runtime, Level level) {
      Train train = ((AccessorScheduleRuntime)runtime).getTrain();
      Carriage carriage = (Carriage)train.carriages.get(0);
      RedstoneLinkInstruction.CustomRedstoneActor actor = new RedstoneLinkInstruction.CustomRedstoneActor(carriage);
      Create.REDSTONE_LINK_NETWORK_HANDLER.addToNetwork(level, actor);
      ((List)customActors.get(level)).add(actor);
      runtime.state = State.PRE_TRANSIT;
      runtime.currentEntry++;
      return null;
   }

   private final class CustomRedstoneActor implements IRedstoneLinkable {
      private final Carriage carriage;
      private long ticks = 8L;

      private CustomRedstoneActor(Carriage carriage) {
         this.carriage = carriage;
      }

      public void decrement() {
         this.ticks--;
      }

      public int getTransmittedStrength() {
         return this.isAlive() ? RedstoneLinkInstruction.this.intData("Power") : 0;
      }

      public void setReceivedStrength(int power) {
      }

      public boolean isListening() {
         return false;
      }

      public boolean isAlive() {
         return this.ticks > 0L;
      }

      public Couple<Frequency> getNetworkKey() {
         return RedstoneLinkInstruction.this.freq;
      }

      public BlockPos getLocation() {
         return BlockPos.containing(this.carriage.getLeadingPoint().getPosition(this.carriage.train.graph));
      }
   }
}

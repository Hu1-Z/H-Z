package net.mehvahdjukaar.supplementaries.common.items.components;

import com.mojang.serialization.Codec;
import java.util.Objects;
import java.util.function.Consumer;
import net.mehvahdjukaar.moonlight.api.fluids.SoftFluid;
import net.mehvahdjukaar.moonlight.api.fluids.SoftFluidStack;
import net.mehvahdjukaar.moonlight.api.fluids.SoftFluidTank;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.TooltipProvider;
import net.minecraft.world.level.Level;

public class SoftFluidTankView implements TooltipProvider {
   public static final Codec<SoftFluidTankView> CODEC = SoftFluidTank.CODEC.xmap(SoftFluidTankView::new, SoftFluidTankView::toMutable);
   public static final StreamCodec<RegistryFriendlyByteBuf, SoftFluidTankView> STREAM_CODEC = SoftFluidTank.STREAM_CODEC
      .map(SoftFluidTankView::new, SoftFluidTankView::toMutable);
   private final SoftFluidTank inner;

   private SoftFluidTankView(SoftFluidTank tank) {
      this.inner = tank.makeCopy();
   }

   public static SoftFluidTankView of(SoftFluidTank tank) {
      return new SoftFluidTankView(tank.makeCopy());
   }

   public SoftFluid getFluid() {
      return this.inner.getFluidValue();
   }

   public int getCapacity() {
      return this.inner.getCapacity();
   }

   public boolean isEmpty() {
      return this.inner.isEmpty();
   }

   public boolean isFull() {
      return this.inner.isFull();
   }

   public int getCount() {
      return this.inner.getFluidCount();
   }

   public int getFlowingColor(Level level) {
      return this.inner.getCachedFlowingColor(level, null);
   }

   public int getStillColor(Level level) {
      return this.inner.getCachedStillColor(level, null);
   }

   public void apply(SoftFluidTank fluidHolder) {
      fluidHolder.copyContent(this.inner);
   }

   public SoftFluidTank toMutable() {
      return this.inner.makeCopy();
   }

   public void addToTooltip(TooltipContext context, Consumer<Component> tooltipAdder, TooltipFlag tooltipFlag) {
      if (!this.inner.isEmpty()) {
         SoftFluidStack fluid = this.inner.getFluid();
         Component fluidName = fluid.getDisplayName();
         tooltipAdder.accept(
            Component.translatable("message.supplementaries.fluid_tooltip", new Object[]{fluidName, fluid.getCount()}).withStyle(ChatFormatting.GRAY)
         );
         PotionContents contents = (PotionContents)fluid.get(DataComponents.POTION_CONTENTS);
         if (contents != null) {
            contents.addPotionTooltip(tooltipAdder, 1.0F, context.tickRate());
         }
      }
   }

   @Override
   public boolean equals(Object o) {
      if (this == o) {
         return true;
      } else {
         return !(o instanceof SoftFluidTankView tankView)
            ? false
            : this.inner.getFluid().equals(tankView.inner.getFluid()) && this.inner.getCapacity() == tankView.inner.getCapacity();
      }
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.inner.getFluid().hashCode(), this.inner.getCapacity());
   }
}

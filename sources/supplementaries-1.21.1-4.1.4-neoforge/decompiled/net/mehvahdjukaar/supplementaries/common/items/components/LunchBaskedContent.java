package net.mehvahdjukaar.supplementaries.common.items.components;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import net.mehvahdjukaar.supplementaries.common.items.LunchBoxItem;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.TooltipContext;

public class LunchBaskedContent extends SelectableContainerContent<LunchBaskedContent.Mutable> {
   public static final Codec<LunchBaskedContent> CODEC = RecordCodecBuilder.create(
      instance -> instance.group(
            ItemStack.OPTIONAL_CODEC.listOf().fieldOf("items").forGetter(SelectableContainerContent::getContentCopy),
            Codec.INT.fieldOf("selected_slot").forGetter(SelectableContainerContent::getSelectedSlot),
            Codec.BOOL.fieldOf("open").forGetter(LunchBaskedContent::canEatFrom)
         )
         .apply(instance, LunchBaskedContent::new)
   );
   public static final StreamCodec<RegistryFriendlyByteBuf, LunchBaskedContent> STREAM_CODEC = StreamCodec.composite(
      ItemStack.OPTIONAL_LIST_STREAM_CODEC,
      SelectableContainerContent::getContentCopy,
      ByteBufCodecs.INT,
      SelectableContainerContent::getSelectedSlot,
      ByteBufCodecs.BOOL,
      LunchBaskedContent::canEatFrom,
      LunchBaskedContent::new
   );
   protected static final MutableComponent CLOSED_TOOLTIP = Component.translatable("message.supplementaries.lunch_box.tooltip.closed");
   protected static final MutableComponent OPEN_TOOLTIP = Component.translatable("message.supplementaries.lunch_box.tooltip.open");
   private final boolean isOpen;

   LunchBaskedContent(List<ItemStack> stacks, int selectedSlot, boolean isOpen) {
      super(stacks, selectedSlot);
      this.isOpen = isOpen;
   }

   public static LunchBaskedContent empty(int count) {
      return new LunchBaskedContent(NonNullList.withSize(count, ItemStack.EMPTY), 0, false);
   }

   public LunchBaskedContent.Mutable toMutable() {
      return new LunchBaskedContent.Mutable(this);
   }

   public boolean canEatFrom() {
      return this.isOpen;
   }

   @Override
   public void addToTooltip(TooltipContext context, Consumer<Component> tooltipAdder, TooltipFlag tooltipFlag) {
      super.addToTooltip(context, tooltipAdder, tooltipFlag);
      tooltipAdder.accept(this.isOpen ? OPEN_TOOLTIP : CLOSED_TOOLTIP);
   }

   @Override
   public boolean equals(Object o) {
      if (this == o) {
         return true;
      } else if (o != null && this.getClass() == o.getClass()) {
         LunchBaskedContent that = (LunchBaskedContent)o;
         return this.selectedSlot == that.selectedSlot
            && this.selectedItemCount == that.selectedItemCount
            && ItemStack.listMatches(this.stacks, that.stacks)
            && this.isOpen == that.isOpen;
      } else {
         return false;
      }
   }

   @Override
   public int hashCode() {
      return Objects.hash(ItemStack.hashStackList(this.stacks), this.selectedSlot, this.isOpen);
   }

   public static class Mutable extends SelectableContainerContent.Mut<LunchBaskedContent> {
      private boolean isOpen;

      public Mutable(LunchBaskedContent original) {
         super(original);
         this.isOpen = original.isOpen;
      }

      public LunchBaskedContent toImmutable() {
         this.updateSelectedIfNeeded();
         return new LunchBaskedContent(this.stacks, this.selectedSlot, this.isOpen);
      }

      @Override
      public boolean isItemValid(int slot, ItemStack stack) {
         return LunchBoxItem.canAcceptItem(stack);
      }

      public void switchMode() {
         this.isOpen = !this.isOpen;
      }
   }
}

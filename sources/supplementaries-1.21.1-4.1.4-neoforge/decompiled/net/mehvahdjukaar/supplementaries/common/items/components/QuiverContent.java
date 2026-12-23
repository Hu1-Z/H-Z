package net.mehvahdjukaar.supplementaries.common.items.components;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.function.Predicate;
import net.mehvahdjukaar.supplementaries.common.items.QuiverItem;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class QuiverContent extends SelectableContainerContent<QuiverContent.Mutable> {
   public static final Codec<QuiverContent> CODEC = RecordCodecBuilder.create(
      instance -> instance.group(
            ItemStack.OPTIONAL_CODEC.listOf().fieldOf("items").forGetter(SelectableContainerContent::getContentCopy),
            Codec.INT.fieldOf("selected_slot").forGetter(SelectableContainerContent::getSelectedSlot)
         )
         .apply(instance, QuiverContent::new)
   );
   public static final StreamCodec<RegistryFriendlyByteBuf, QuiverContent> STREAM_CODEC = StreamCodec.composite(
      ItemStack.OPTIONAL_LIST_STREAM_CODEC,
      SelectableContainerContent::getContentCopy,
      ByteBufCodecs.INT,
      SelectableContainerContent::getSelectedSlot,
      QuiverContent::new
   );

   QuiverContent(List<ItemStack> stacks, int selected) {
      super(stacks, selected);
   }

   public static QuiverContent empty(int count) {
      return new QuiverContent(NonNullList.withSize(count, ItemStack.EMPTY), 0);
   }

   @Override
   public ItemStack getSelected() {
      return this.getSelected(null);
   }

   public ItemStack getSelected(@Nullable Predicate<ItemStack> supporterArrows) {
      if (supporterArrows == null) {
         return super.getSelected();
      }

      List<ItemStack> content = this.getContentUnsafe();
      int size = content.size();

      for (int i = 0; i < size; i++) {
         ItemStack s = content.get((i + this.selectedSlot) % size);
         if (supporterArrows.test(s)) {
            return s.copy();
         }
      }

      return ItemStack.EMPTY;
   }

   public QuiverContent.Mutable toMutable() {
      return new QuiverContent.Mutable(this);
   }

   public static class Mutable extends SelectableContainerContent.Mut<QuiverContent> {
      protected Mutable(SelectableContainerContent<?> original) {
         super(original);
      }

      public QuiverContent toImmutable() {
         this.updateSelectedIfNeeded();
         return new QuiverContent(this.stacks, this.selectedSlot);
      }

      @Override
      public boolean isItemValid(int slot, ItemStack stack) {
         return QuiverItem.canAcceptItem(stack);
      }
   }
}

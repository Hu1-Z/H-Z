package com.tacz.guns.item;

import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.item.IAttachment;
import com.tacz.guns.api.item.attachment.AttachmentType;
import com.tacz.guns.api.item.builder.AttachmentItemBuilder;
import com.tacz.guns.api.item.nbt.AttachmentItemDataAccessor;
import com.tacz.guns.client.renderer.item.AttachmentItemRenderer;
import com.tacz.guns.client.resource.index.ClientAttachmentIndex;
import com.tacz.guns.inventory.tooltip.AttachmentItemTooltip;
import com.tacz.guns.resource.index.CommonAttachmentIndex;
import com.tacz.guns.util.ContentPackOrder;
import com.tacz.guns.util.datafixer.AttachmentIdFix;
import java.util.Comparator;
import java.util.Optional;
import java.util.Map.Entry;
import java.util.function.Consumer;
import javax.annotation.Nonnull;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.NotNull;

public class AttachmentItem extends Item implements AttachmentItemDataAccessor {
   public AttachmentItem() {
      super(new Properties().stacksTo(1));
   }

   @Nonnull
   @OnlyIn(Dist.CLIENT)
   public Component getName(@Nonnull ItemStack stack) {
      ResourceLocation attachmentId = this.getAttachmentId(stack);
      Optional<ClientAttachmentIndex> attachmentIndex = TimelessAPI.getClientAttachmentIndex(attachmentId);
      return (Component)(attachmentIndex.isPresent() ? Component.translatable(attachmentIndex.get().getName()) : super.getName(stack));
   }

   private static Comparator<Entry<ResourceLocation, CommonAttachmentIndex>> idNameSort() {
      return ContentPackOrder.<CommonAttachmentIndex>byNamespace().thenComparingInt(m -> m.getValue().getSort());
   }

   public static NonNullList<ItemStack> fillItemCategory(AttachmentType type) {
      NonNullList<ItemStack> stacks = NonNullList.create();
      TimelessAPI.getAllCommonAttachmentIndex().stream().sorted(idNameSort()).forEach(entry -> {
         if (!((CommonAttachmentIndex)entry.getValue()).getPojo().isHidden()) {
            if (type.equals(entry.getValue().getType())) {
               ItemStack itemStack = AttachmentItemBuilder.create().setId(entry.getKey()).build();
               stacks.add(itemStack);
            }
         }
      });
      return stacks;
   }

   public void initializeClient(Consumer<IClientItemExtensions> consumer) {
      consumer.accept(new IClientItemExtensions() {
         public BlockEntityWithoutLevelRenderer getCustomRenderer() {
            return AttachmentItemRenderer.INSTANCE;
         }
      });
   }

   @Nonnull
   @Override
   public AttachmentType getType(ItemStack attachmentStack) {
      IAttachment iAttachment = IAttachment.getIAttachmentOrNull(attachmentStack);
      if (iAttachment != null) {
         ResourceLocation id = iAttachment.getAttachmentId(attachmentStack);
         return TimelessAPI.getCommonAttachmentIndex(id).map(CommonAttachmentIndex::getType).orElse(AttachmentType.NONE);
      } else {
         return AttachmentType.NONE;
      }
   }

   public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
      return Optional.of(new AttachmentItemTooltip(this.getAttachmentId(stack), this.getType(stack), stack));
   }

   public void verifyComponentsAfterLoad(ItemStack stack) {
      super.verifyComponentsAfterLoad(stack);
      stack.update(DataComponents.CUSTOM_DATA, CustomData.EMPTY, data -> data.update(this::verifyTagAfterLoad));
   }

   public void verifyTagAfterLoad(@NotNull CompoundTag tag) {
      AttachmentIdFix.updateAttachmentIdInTag(tag);
   }
}

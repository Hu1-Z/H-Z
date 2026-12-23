package com.mrcrayfish.furniture.refurbished.blockentity;

import com.mrcrayfish.furniture.refurbished.Config;
import com.mrcrayfish.furniture.refurbished.block.MailboxBlock;
import com.mrcrayfish.furniture.refurbished.core.ModBlockEntities;
import com.mrcrayfish.furniture.refurbished.mail.DeliveryService;
import com.mrcrayfish.furniture.refurbished.mail.Mailbox;
import com.mrcrayfish.furniture.refurbished.util.Utils;
import java.lang.ref.WeakReference;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class MailboxBlockEntity extends RowedStorageBlockEntity implements INameable {
   protected UUID uuid = UUID.randomUUID();
   protected WeakReference<Mailbox> mailboxRef;

   public MailboxBlockEntity(BlockPos pos, BlockState state) {
      super((BlockEntityType<?>)ModBlockEntities.MAIL_BOX.get(), pos, state, (Integer)Config.SERVER.mailing.mailboxInventoryRows.get());
   }

   public UUID getId() {
      return this.uuid;
   }

   public void regenerateId() {
      this.uuid = UUID.randomUUID();
      this.setChanged();
   }

   @Override
   public void setName(@Nullable ServerPlayer player, String name) {
      if (player != null) {
         DeliveryService.get(player.server).ifPresent(service -> {
            if (!service.renameMailbox(player, player.level(), this.worldPosition, name)) {
               player.sendSystemMessage(Utils.translation("gui", "rename_mailbox_failed"));
            }
         });
      }
   }

   public boolean deliverItem(ItemStack mail) {
      for (int i = 0; i < this.getContainerSize(); i++) {
         ItemStack stack = this.getItem(i);
         if (stack.isEmpty()) {
            this.setItem(i, mail);
            this.setUnchecked();
            return true;
         }

         if (stack.getCount() != stack.getMaxStackSize()
            && ItemStack.isSameItemSameComponents(stack, mail)
            && stack.getCount() + mail.getCount() <= stack.getMaxStackSize()) {
            stack.grow(mail.getCount());
            this.setChanged();
            this.setUnchecked();
            return true;
         }
      }

      return false;
   }

   public void setUnchecked() {
      this.level.setBlock(this.worldPosition, (BlockState)this.getBlockState().setValue(MailboxBlock.ENABLED, true), 3);
   }

   public Mailbox getMailbox() {
      if (this.mailboxRef != null) {
         Mailbox mailbox = this.mailboxRef.get();
         if (mailbox != null && !mailbox.removed().booleanValue()) {
            return mailbox;
         }

         this.mailboxRef = null;
      }

      if (this.level instanceof ServerLevel serverLevel) {
         Optional<DeliveryService> optional = DeliveryService.get(serverLevel.getServer());
         if (optional.isPresent()) {
            DeliveryService service = optional.get();
            Mailbox mailbox = service.getOrCreateMailBox(this);
            this.mailboxRef = new WeakReference<>(mailbox);
            return mailbox;
         }
      }

      return null;
   }

   protected Component getDefaultName() {
      return Utils.translation("container", "mailbox");
   }

   public Component getDisplayName() {
      Mailbox mailbox = this.getMailbox();
      if (mailbox != null) {
         String customName = (String)mailbox.customName().getValue();
         if (customName != null && !customName.isBlank()) {
            return Component.literal(customName);
         }
      }

      return super.getDisplayName();
   }

   @Override
   public void loadAdditional(CompoundTag tag, Provider provider) {
      super.loadAdditional(tag, provider);
      if (tag.contains("UUID", 11)) {
         this.uuid = tag.getUUID("UUID");
      }
   }

   @Override
   protected void saveAdditional(CompoundTag tag, Provider provider) {
      super.saveAdditional(tag, provider);
      tag.putUUID("UUID", this.uuid);
   }
}

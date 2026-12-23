package com.tacz.guns.network.message;

import com.tacz.guns.advancement.GunRefitTrigger;
import com.tacz.guns.api.item.IAttachment;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.api.item.attachment.AttachmentType;
import com.tacz.guns.api.item.builder.AttachmentItemBuilder;
import com.tacz.guns.network.NetworkHandler;
import com.tacz.guns.resource.modifier.AttachmentPropertyManager;
import com.tacz.guns.util.VirtualOemAttachment;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class ClientMessageInstallVirtualAttachment implements CustomPacketPayload {
   public static final Type<ClientMessageInstallVirtualAttachment> TYPE = new Type(
      ResourceLocation.fromNamespaceAndPath("tacz", "client_message_install_virtual_attachment")
   );
   public static final StreamCodec<RegistryFriendlyByteBuf, ClientMessageInstallVirtualAttachment> STREAM_CODEC = StreamCodec.of(
      (buf, message) -> encode(message, buf), ClientMessageInstallVirtualAttachment::decode
   );
   private final int gunSlotIndex;
   private final AttachmentType attachmentType;
   private final ResourceLocation attachmentId;

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public ClientMessageInstallVirtualAttachment(int gunSlotIndex, AttachmentType attachmentType, ResourceLocation attachmentId) {
      this.gunSlotIndex = gunSlotIndex;
      this.attachmentType = attachmentType;
      this.attachmentId = attachmentId;
   }

   public static void encode(ClientMessageInstallVirtualAttachment message, RegistryFriendlyByteBuf buf) {
      buf.writeInt(message.gunSlotIndex);
      buf.writeEnum(message.attachmentType);
      buf.writeResourceLocation(message.attachmentId);
   }

   public static ClientMessageInstallVirtualAttachment decode(RegistryFriendlyByteBuf buf) {
      return new ClientMessageInstallVirtualAttachment(buf.readInt(), (AttachmentType)buf.readEnum(AttachmentType.class), buf.readResourceLocation());
   }

   public static void handle(ClientMessageInstallVirtualAttachment message, IPayloadContext context) {
      if (context.flow().isServerbound()) {
         context.enqueueWork(
            () -> {
               ServerPlayer player = (ServerPlayer)context.player();
               if (player != null) {
                  Inventory inventory = player.getInventory();
                  ItemStack gunItem = inventory.getItem(message.gunSlotIndex);
                  IGun iGun = IGun.getIGunOrNull(gunItem);
                  if (iGun != null && !iGun.hasAttachmentLock(gunItem)) {
                     if (VirtualOemAttachment.isAllowedVirtualOem(iGun.getGunId(gunItem), message.attachmentId, message.attachmentType)) {
                        ItemStack virtualAttachment = AttachmentItemBuilder.create().setId(message.attachmentId).build();
                        IAttachment iAttachment = IAttachment.getIAttachmentOrNull(virtualAttachment);
                        if (iAttachment != null
                           && iAttachment.getType(virtualAttachment) == message.attachmentType
                           && iGun.allowAttachment(gunItem, virtualAttachment)) {
                           ItemStack oldAttachmentItem = iGun.getAttachment(player.registryAccess(), gunItem, message.attachmentType);
                           if (oldAttachmentItem.isEmpty() || VirtualOemAttachment.isMarked(oldAttachmentItem) || inventory.getFreeSlot() != -1) {
                              VirtualOemAttachment.mark(virtualAttachment);
                              ItemStack beforeRefit = gunItem.copy();
                              iGun.installAttachment(player.registryAccess(), gunItem, virtualAttachment);
                              GunRefitTrigger.INSTANCE.trigger(player, beforeRefit, gunItem);
                              if (!oldAttachmentItem.isEmpty() && !VirtualOemAttachment.isMarked(oldAttachmentItem)) {
                                 inventory.add(oldAttachmentItem);
                              }

                              AttachmentPropertyManager.postChangeEvent(player, gunItem);
                              player.inventoryMenu.broadcastChanges();
                              NetworkHandler.sendToClientPlayer(ServerMessageRefreshRefitScreen.INSTANCE, player);
                           }
                        }
                     }
                  }
               }
            }
         );
      }
   }
}

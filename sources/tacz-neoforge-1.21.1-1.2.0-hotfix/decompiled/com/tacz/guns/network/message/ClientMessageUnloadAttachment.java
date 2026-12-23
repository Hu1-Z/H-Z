package com.tacz.guns.network.message;

import com.tacz.guns.advancement.GunRefitTrigger;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.api.item.attachment.AttachmentType;
import com.tacz.guns.network.NetworkHandler;
import com.tacz.guns.resource.modifier.AttachmentPropertyManager;
import com.tacz.guns.util.VirtualOemAttachment;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public class ClientMessageUnloadAttachment implements CustomPacketPayload {
   public static final Type<ClientMessageUnloadAttachment> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("tacz", "client_unload_attachment"));
   public static final StreamCodec<RegistryFriendlyByteBuf, ClientMessageUnloadAttachment> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.INT,
      message -> message.gunSlotIndex,
      ByteBufCodecs.fromCodec(AttachmentType.CODEC),
      message -> message.attachmentType,
      ClientMessageUnloadAttachment::new
   );
   private final int gunSlotIndex;
   private final AttachmentType attachmentType;

   @NotNull
   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public ClientMessageUnloadAttachment(int gunSlotIndex, AttachmentType attachmentType) {
      this.gunSlotIndex = gunSlotIndex;
      this.attachmentType = attachmentType;
   }

   public static void handle(ClientMessageUnloadAttachment message, IPayloadContext context) {
      if (context.flow().isServerbound()) {
         context.enqueueWork(() -> {
            ServerPlayer player = (ServerPlayer)context.player();
            if (player != null) {
               Inventory inventory = player.getInventory();
               ItemStack gunItem = inventory.getItem(message.gunSlotIndex);
               IGun iGun = IGun.getIGunOrNull(gunItem);
               if (iGun != null) {
                  if (iGun.hasAttachmentLock(gunItem)) {
                     return;
                  }

                  ItemStack attachmentItem = iGun.getAttachment(player.registryAccess(), gunItem, message.attachmentType);
                  if (!attachmentItem.isEmpty() && (VirtualOemAttachment.isMarked(attachmentItem) || inventory.add(attachmentItem))) {
                     ItemStack beforeRefit = gunItem.copy();
                     iGun.unloadAttachment(player.registryAccess(), gunItem, message.attachmentType);
                     GunRefitTrigger.INSTANCE.trigger(player, beforeRefit, gunItem);
                     AttachmentPropertyManager.postChangeEvent(player, gunItem);
                     if (message.attachmentType == AttachmentType.EXTENDED_MAG) {
                        iGun.dropAllAmmo(player, gunItem);
                     }

                     player.inventoryMenu.broadcastChanges();
                     NetworkHandler.sendToClientPlayer(ServerMessageRefreshRefitScreen.INSTANCE, player);
                  }
               }
            }
         });
      }
   }
}

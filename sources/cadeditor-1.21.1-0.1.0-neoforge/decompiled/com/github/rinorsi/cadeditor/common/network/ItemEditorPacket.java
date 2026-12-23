package com.github.rinorsi.cadeditor.common.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.item.ItemStack;

public abstract class ItemEditorPacket {
   protected abstract static class Response<REQ> extends AbstractEditorResponse<REQ, ItemEditorPacket.ResponseData> {
      protected Response() {
      }

      protected Response(AbstractEditorRequest<REQ> request, boolean permission, ItemEditorPacket.ResponseData responseData) {
         super(request, permission, responseData);
      }

      public ItemStack getItemStack() {
         return this.getResponseData().itemStack();
      }
   }

   protected record ResponseData(ItemStack itemStack) {
      public static final PacketSerializer<ItemEditorPacket.ResponseData> SERIALIZER = new PacketSerializer<ItemEditorPacket.ResponseData>() {
         public void write(ItemEditorPacket.ResponseData obj, FriendlyByteBuf buf) {
            if (buf instanceof RegistryFriendlyByteBuf registryBuf) {
               ItemStack.STREAM_CODEC.encode(registryBuf, obj.itemStack());
            } else {
               throw new IllegalStateException("Expected registry-friendly buffer for item stack serialization");
            }
         }

         public ItemEditorPacket.ResponseData read(FriendlyByteBuf buf) {
            if (buf instanceof RegistryFriendlyByteBuf registryBuf) {
               return new ItemEditorPacket.ResponseData((ItemStack)ItemStack.STREAM_CODEC.decode(registryBuf));
            } else {
               throw new IllegalStateException("Expected registry-friendly buffer for item stack deserialization");
            }
         }
      };
   }

   protected abstract static class Update<REQ> extends AbstractEditorUpdate<REQ, ItemEditorPacket.ResponseData> {
      protected Update() {
      }

      protected Update(REQ requestData, ItemEditorPacket.ResponseData responseData) {
         super(requestData, responseData);
      }

      public ItemStack getItemStack() {
         return this.getResponseData().itemStack();
      }
   }
}

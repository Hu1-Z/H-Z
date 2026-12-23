package com.github.rinorsi.cadeditor.common.network;

import com.github.rinorsi.cadeditor.common.EditorType;
import net.minecraft.network.FriendlyByteBuf;

public abstract class InventoryItemEditorPacket extends ItemEditorPacket {
   protected abstract static class Request<REQ extends InventoryItemEditorPacket.RequestData> extends AbstractEditorRequest<REQ> {
      protected Request() {
      }

      protected Request(EditorType editorType, REQ requestData) {
         super(editorType, requestData);
      }

      public int getSlot() {
         return this.getRequestData().getSlot();
      }
   }

   protected abstract static class RequestData {
      private int slot;

      protected RequestData() {
      }

      protected RequestData(int slot) {
         this.slot = slot;
      }

      protected void setSlot(int slot) {
         this.slot = slot;
      }

      public int getSlot() {
         return this.slot;
      }

      protected abstract static class Serializer<T extends InventoryItemEditorPacket.RequestData> implements ImprovedPacketSerializer<T> {
         public void write(T obj, FriendlyByteBuf buf) {
            buf.writeVarInt(obj.getSlot());
         }

         public void read(T obj, FriendlyByteBuf buf) {
            obj.setSlot(buf.readVarInt());
         }
      }
   }

   protected abstract static class Response<REQ extends InventoryItemEditorPacket.RequestData> extends ItemEditorPacket.Response<REQ> {
      protected Response() {
      }

      protected Response(AbstractEditorRequest<REQ> request, boolean permission, ItemEditorPacket.ResponseData responseData) {
         super(request, permission, responseData);
      }

      public int getSlot() {
         return this.getRequestData().getSlot();
      }
   }

   protected abstract static class Update<REQ extends InventoryItemEditorPacket.RequestData> extends ItemEditorPacket.Update<REQ> {
      protected Update() {
      }

      protected Update(REQ requestData, ItemEditorPacket.ResponseData responseData) {
         super(requestData, responseData);
      }

      public int getSlot() {
         return this.getRequestData().getSlot();
      }
   }
}

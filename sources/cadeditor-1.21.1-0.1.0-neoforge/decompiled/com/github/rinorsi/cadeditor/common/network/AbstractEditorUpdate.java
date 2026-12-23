package com.github.rinorsi.cadeditor.common.network;

import net.minecraft.network.FriendlyByteBuf;

public abstract class AbstractEditorUpdate<REQ, RES> {
   private REQ requestData;
   private RES responseData;

   protected AbstractEditorUpdate() {
   }

   protected AbstractEditorUpdate(REQ requestData, RES responseData) {
      this.requestData = requestData;
      this.responseData = responseData;
   }

   protected REQ getRequestData() {
      return this.requestData;
   }

   protected void setRequestData(REQ requestData) {
      this.requestData = requestData;
   }

   protected RES getResponseData() {
      return this.responseData;
   }

   protected void setResponseData(RES responseData) {
      this.responseData = responseData;
   }

   protected abstract static class Serializer<T extends AbstractEditorUpdate<REQ, RES>, REQ, RES> implements ImprovedPacketSerializer<T> {
      public void write(T obj, FriendlyByteBuf buf) {
         this.getRequestDataSerializer().write(obj.getRequestData(), buf);
         this.getResponseDataSerializer().write(obj.getResponseData(), buf);
      }

      public void read(T obj, FriendlyByteBuf buf) {
         obj.setRequestData(this.getRequestDataSerializer().read(buf));
         obj.setResponseData(this.getResponseDataSerializer().read(buf));
      }

      protected abstract PacketSerializer<REQ> getRequestDataSerializer();

      protected abstract PacketSerializer<RES> getResponseDataSerializer();
   }
}

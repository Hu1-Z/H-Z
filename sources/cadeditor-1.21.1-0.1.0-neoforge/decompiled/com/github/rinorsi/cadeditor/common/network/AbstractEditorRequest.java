package com.github.rinorsi.cadeditor.common.network;

import com.github.rinorsi.cadeditor.common.EditorType;
import net.minecraft.network.FriendlyByteBuf;

public abstract class AbstractEditorRequest<REQ> {
   private EditorType editorType;
   private REQ requestData;

   protected AbstractEditorRequest() {
   }

   protected AbstractEditorRequest(EditorType editorType, REQ requestData) {
      this.editorType = editorType;
      this.requestData = requestData;
   }

   public EditorType getEditorType() {
      return this.editorType;
   }

   protected void setEditorType(EditorType editorType) {
      this.editorType = editorType;
   }

   protected REQ getRequestData() {
      return this.requestData;
   }

   protected void setRequestData(REQ requestData) {
      this.requestData = requestData;
   }

   protected abstract static class Serializer<T extends AbstractEditorRequest<REQ>, REQ> implements ImprovedPacketSerializer<T> {
      public void write(T obj, FriendlyByteBuf buf) {
         buf.writeEnum(obj.getEditorType());
         this.getRequestDataSerializer().write(obj.getRequestData(), buf);
      }

      public void read(T obj, FriendlyByteBuf buf) {
         obj.setEditorType((EditorType)buf.readEnum(EditorType.class));
         obj.setRequestData(this.getRequestDataSerializer().read(buf));
      }

      protected abstract PacketSerializer<REQ> getRequestDataSerializer();
   }
}

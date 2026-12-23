package com.github.rinorsi.cadeditor.common.network;

import com.github.rinorsi.cadeditor.common.EditorType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.ItemStack;

public final class EntityInventoryItemEditorPacket extends InventoryItemEditorPacket {
   public static class Request extends InventoryItemEditorPacket.Request<EntityInventoryItemEditorPacket.RequestData> {
      public static final PacketSerializer<EntityInventoryItemEditorPacket.Request> SERIALIZER = new AbstractEditorRequest.Serializer<EntityInventoryItemEditorPacket.Request, EntityInventoryItemEditorPacket.RequestData>() {
         public EntityInventoryItemEditorPacket.Request createInstance() {
            return new EntityInventoryItemEditorPacket.Request();
         }

         @Override
         protected PacketSerializer<EntityInventoryItemEditorPacket.RequestData> getRequestDataSerializer() {
            return EntityInventoryItemEditorPacket.RequestData.SERIALIZER;
         }
      };

      private Request() {
      }

      public Request(EditorType editorType, int slot, int entityId) {
         super(editorType, new EntityInventoryItemEditorPacket.RequestData(slot, entityId));
      }

      public int getEntityId() {
         return this.getRequestData().getEntityId();
      }
   }

   public static class RequestData extends InventoryItemEditorPacket.RequestData {
      public static final PacketSerializer<EntityInventoryItemEditorPacket.RequestData> SERIALIZER = new InventoryItemEditorPacket.RequestData.Serializer<EntityInventoryItemEditorPacket.RequestData>() {
         public void write(EntityInventoryItemEditorPacket.RequestData obj, FriendlyByteBuf buf) {
            super.write(obj, buf);
            buf.writeVarInt(obj.getEntityId());
         }

         public void read(EntityInventoryItemEditorPacket.RequestData obj, FriendlyByteBuf buf) {
            super.read(obj, buf);
            obj.setEntityId(buf.readVarInt());
         }

         public EntityInventoryItemEditorPacket.RequestData createInstance() {
            return new EntityInventoryItemEditorPacket.RequestData();
         }
      };
      private int entityId;

      private RequestData() {
      }

      public RequestData(int slot, int entityId) {
         super(slot);
         this.entityId = entityId;
      }

      public int getEntityId() {
         return this.entityId;
      }

      public void setEntityId(int entityId) {
         this.entityId = entityId;
      }
   }

   public static class Response extends InventoryItemEditorPacket.Response<EntityInventoryItemEditorPacket.RequestData> {
      public static final PacketSerializer<EntityInventoryItemEditorPacket.Response> SERIALIZER = new AbstractEditorResponse.Serializer<EntityInventoryItemEditorPacket.Response, EntityInventoryItemEditorPacket.RequestData, ItemEditorPacket.ResponseData>() {
         public EntityInventoryItemEditorPacket.Response createInstance() {
            return new EntityInventoryItemEditorPacket.Response();
         }

         @Override
         protected PacketSerializer<ItemEditorPacket.ResponseData> getResponseDataSerializer() {
            return ItemEditorPacket.ResponseData.SERIALIZER;
         }

         @Override
         protected PacketSerializer<EntityInventoryItemEditorPacket.RequestData> getRequestDataSerializer() {
            return EntityInventoryItemEditorPacket.RequestData.SERIALIZER;
         }
      };

      private Response() {
      }

      public Response(EntityInventoryItemEditorPacket.Request request, boolean hasPermission, ItemStack item) {
         super(request, hasPermission, new ItemEditorPacket.ResponseData(item));
      }
   }

   public static class Update extends InventoryItemEditorPacket.Update<EntityInventoryItemEditorPacket.RequestData> {
      public static final PacketSerializer<EntityInventoryItemEditorPacket.Update> SERIALIZER = new AbstractEditorUpdate.Serializer<EntityInventoryItemEditorPacket.Update, EntityInventoryItemEditorPacket.RequestData, ItemEditorPacket.ResponseData>() {
         public EntityInventoryItemEditorPacket.Update createInstance() {
            return new EntityInventoryItemEditorPacket.Update();
         }

         @Override
         protected PacketSerializer<EntityInventoryItemEditorPacket.RequestData> getRequestDataSerializer() {
            return EntityInventoryItemEditorPacket.RequestData.SERIALIZER;
         }

         @Override
         protected PacketSerializer<ItemEditorPacket.ResponseData> getResponseDataSerializer() {
            return ItemEditorPacket.ResponseData.SERIALIZER;
         }
      };

      private Update() {
      }

      public Update(EntityInventoryItemEditorPacket.Response response, ItemStack itemStack) {
         super(response.getRequestData(), new ItemEditorPacket.ResponseData(itemStack));
      }

      public int getEntityId() {
         return this.getRequestData().getEntityId();
      }
   }
}

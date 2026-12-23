package com.github.rinorsi.cadeditor.common.network;

import com.github.rinorsi.cadeditor.common.EditorType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;

public final class EntityEditorPacket {
   public static class Request extends AbstractEditorRequest<EntityEditorPacket.RequestData> {
      public static final PacketSerializer<EntityEditorPacket.Request> SERIALIZER = new AbstractEditorRequest.Serializer<EntityEditorPacket.Request, EntityEditorPacket.RequestData>() {
         public EntityEditorPacket.Request createInstance() {
            return new EntityEditorPacket.Request();
         }

         @Override
         protected PacketSerializer<EntityEditorPacket.RequestData> getRequestDataSerializer() {
            return EntityEditorPacket.RequestData.SERIALIZER;
         }
      };

      private Request() {
      }

      public Request(EditorType editorType, int entityId) {
         super(editorType, new EntityEditorPacket.RequestData(entityId));
      }

      public int getEntityId() {
         return this.getRequestData().entityId();
      }
   }

   public record RequestData(int entityId) {
      public static final PacketSerializer<EntityEditorPacket.RequestData> SERIALIZER = new PacketSerializer<EntityEditorPacket.RequestData>() {
         public void write(EntityEditorPacket.RequestData obj, FriendlyByteBuf buf) {
            buf.writeVarInt(obj.entityId());
         }

         public EntityEditorPacket.RequestData read(FriendlyByteBuf buf) {
            return new EntityEditorPacket.RequestData(buf.readVarInt());
         }
      };
   }

   public static class Response extends AbstractEditorResponse<EntityEditorPacket.RequestData, EntityEditorPacket.ResponseData> {
      public static final PacketSerializer<EntityEditorPacket.Response> SERIALIZER = new AbstractEditorResponse.Serializer<EntityEditorPacket.Response, EntityEditorPacket.RequestData, EntityEditorPacket.ResponseData>() {
         public EntityEditorPacket.Response createInstance() {
            return new EntityEditorPacket.Response();
         }

         @Override
         protected PacketSerializer<EntityEditorPacket.ResponseData> getResponseDataSerializer() {
            return EntityEditorPacket.ResponseData.SERIALIZER;
         }

         @Override
         protected PacketSerializer<EntityEditorPacket.RequestData> getRequestDataSerializer() {
            return EntityEditorPacket.RequestData.SERIALIZER;
         }
      };

      private Response() {
      }

      public Response(EntityEditorPacket.Request request, boolean hasPermission, CompoundTag tag) {
         super(request, hasPermission, new EntityEditorPacket.ResponseData(tag));
      }

      public CompoundTag getTag() {
         return this.getResponseData().tag();
      }
   }

   public record ResponseData(CompoundTag tag) {
      public static final PacketSerializer<EntityEditorPacket.ResponseData> SERIALIZER = new PacketSerializer<EntityEditorPacket.ResponseData>() {
         public void write(EntityEditorPacket.ResponseData obj, FriendlyByteBuf buf) {
            buf.writeNbt(obj.tag());
         }

         public EntityEditorPacket.ResponseData read(FriendlyByteBuf buf) {
            return new EntityEditorPacket.ResponseData(buf.readNbt());
         }
      };
   }

   public static class Update extends AbstractEditorUpdate<EntityEditorPacket.RequestData, EntityEditorPacket.ResponseData> {
      public static final PacketSerializer<EntityEditorPacket.Update> SERIALIZER = new AbstractEditorUpdate.Serializer<EntityEditorPacket.Update, EntityEditorPacket.RequestData, EntityEditorPacket.ResponseData>() {
         public EntityEditorPacket.Update createInstance() {
            return new EntityEditorPacket.Update();
         }

         @Override
         protected PacketSerializer<EntityEditorPacket.RequestData> getRequestDataSerializer() {
            return EntityEditorPacket.RequestData.SERIALIZER;
         }

         @Override
         protected PacketSerializer<EntityEditorPacket.ResponseData> getResponseDataSerializer() {
            return EntityEditorPacket.ResponseData.SERIALIZER;
         }
      };

      private Update() {
      }

      public Update(EntityEditorPacket.Response response, CompoundTag tag) {
         super(response.getRequestData(), new EntityEditorPacket.ResponseData(tag));
      }

      public int getEntityId() {
         return this.getRequestData().entityId();
      }

      public CompoundTag getTag() {
         return this.getResponseData().tag();
      }
   }
}

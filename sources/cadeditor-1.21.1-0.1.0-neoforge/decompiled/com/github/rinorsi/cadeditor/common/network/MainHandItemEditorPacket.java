package com.github.rinorsi.cadeditor.common.network;

import com.github.rinorsi.cadeditor.common.EditorType;
import net.minecraft.world.item.ItemStack;

public final class MainHandItemEditorPacket extends ItemEditorPacket {
   public static class Request extends AbstractEditorRequest<MainHandItemEditorPacket.RequestData> {
      public static final PacketSerializer<MainHandItemEditorPacket.Request> SERIALIZER = new AbstractEditorRequest.Serializer<MainHandItemEditorPacket.Request, MainHandItemEditorPacket.RequestData>() {
         public MainHandItemEditorPacket.Request createInstance() {
            return new MainHandItemEditorPacket.Request();
         }

         @Override
         protected PacketSerializer<MainHandItemEditorPacket.RequestData> getRequestDataSerializer() {
            return MainHandItemEditorPacket.RequestData.SERIALIZER;
         }
      };

      private Request() {
      }

      public Request(EditorType editorType) {
         super(editorType, MainHandItemEditorPacket.RequestData.INSTANCE);
      }
   }

   public record RequestData() {
      public static final MainHandItemEditorPacket.RequestData INSTANCE = new MainHandItemEditorPacket.RequestData();
      public static final PacketSerializer<MainHandItemEditorPacket.RequestData> SERIALIZER = PacketSerializer.empty(INSTANCE);
   }

   public static class Response extends ItemEditorPacket.Response<MainHandItemEditorPacket.RequestData> {
      public static final PacketSerializer<MainHandItemEditorPacket.Response> SERIALIZER = new AbstractEditorResponse.Serializer<MainHandItemEditorPacket.Response, MainHandItemEditorPacket.RequestData, ItemEditorPacket.ResponseData>() {
         public MainHandItemEditorPacket.Response createInstance() {
            return new MainHandItemEditorPacket.Response();
         }

         @Override
         protected PacketSerializer<ItemEditorPacket.ResponseData> getResponseDataSerializer() {
            return ItemEditorPacket.ResponseData.SERIALIZER;
         }

         @Override
         protected PacketSerializer<MainHandItemEditorPacket.RequestData> getRequestDataSerializer() {
            return MainHandItemEditorPacket.RequestData.SERIALIZER;
         }
      };

      private Response() {
      }

      public Response(MainHandItemEditorPacket.Request request, boolean permission, ItemStack itemStack) {
         super(request, permission, new ItemEditorPacket.ResponseData(itemStack));
      }
   }

   public static class Update extends ItemEditorPacket.Update<MainHandItemEditorPacket.RequestData> {
      public static final PacketSerializer<MainHandItemEditorPacket.Update> SERIALIZER = new AbstractEditorUpdate.Serializer<MainHandItemEditorPacket.Update, MainHandItemEditorPacket.RequestData, ItemEditorPacket.ResponseData>() {
         public MainHandItemEditorPacket.Update createInstance() {
            return new MainHandItemEditorPacket.Update();
         }

         @Override
         protected PacketSerializer<MainHandItemEditorPacket.RequestData> getRequestDataSerializer() {
            return MainHandItemEditorPacket.RequestData.SERIALIZER;
         }

         @Override
         protected PacketSerializer<ItemEditorPacket.ResponseData> getResponseDataSerializer() {
            return ItemEditorPacket.ResponseData.SERIALIZER;
         }
      };

      private Update() {
      }

      public Update(MainHandItemEditorPacket.Response response, ItemStack itemStack) {
         super(response.getRequestData(), new ItemEditorPacket.ResponseData(itemStack));
      }
   }
}

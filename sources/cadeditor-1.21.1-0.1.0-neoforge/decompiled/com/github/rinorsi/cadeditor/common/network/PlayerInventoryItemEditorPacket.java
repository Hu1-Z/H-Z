package com.github.rinorsi.cadeditor.common.network;

import com.github.rinorsi.cadeditor.common.EditorType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.ItemStack;

public final class PlayerInventoryItemEditorPacket extends InventoryItemEditorPacket {
   public static class Request extends InventoryItemEditorPacket.Request<PlayerInventoryItemEditorPacket.RequestData> {
      public static final PacketSerializer<PlayerInventoryItemEditorPacket.Request> SERIALIZER = new AbstractEditorRequest.Serializer<PlayerInventoryItemEditorPacket.Request, PlayerInventoryItemEditorPacket.RequestData>() {
         public PlayerInventoryItemEditorPacket.Request createInstance() {
            return new PlayerInventoryItemEditorPacket.Request();
         }

         @Override
         protected PacketSerializer<PlayerInventoryItemEditorPacket.RequestData> getRequestDataSerializer() {
            return PlayerInventoryItemEditorPacket.RequestData.SERIALIZER;
         }
      };

      private Request() {
      }

      public Request(EditorType editorType, int slot, boolean creativeInventoryScreen) {
         super(editorType, new PlayerInventoryItemEditorPacket.RequestData(slot, creativeInventoryScreen));
      }

      public boolean isCreativeInventoryScreen() {
         return this.getRequestData().isCreativeInventoryScreen();
      }
   }

   public static class RequestData extends InventoryItemEditorPacket.RequestData {
      public static final PacketSerializer<PlayerInventoryItemEditorPacket.RequestData> SERIALIZER = new InventoryItemEditorPacket.RequestData.Serializer<PlayerInventoryItemEditorPacket.RequestData>() {
         public void write(PlayerInventoryItemEditorPacket.RequestData obj, FriendlyByteBuf buf) {
            super.write(obj, buf);
            buf.writeBoolean(obj.isCreativeInventoryScreen());
         }

         public void read(PlayerInventoryItemEditorPacket.RequestData obj, FriendlyByteBuf buf) {
            super.read(obj, buf);
            obj.setCreativeInventoryScreen(buf.readBoolean());
         }

         public PlayerInventoryItemEditorPacket.RequestData createInstance() {
            return new PlayerInventoryItemEditorPacket.RequestData();
         }
      };
      private boolean creativeInventoryScreen;

      private RequestData() {
      }

      public RequestData(int slot, boolean creativeInventoryScreen) {
         super(slot);
         this.creativeInventoryScreen = creativeInventoryScreen;
      }

      public boolean isCreativeInventoryScreen() {
         return this.creativeInventoryScreen;
      }

      protected void setCreativeInventoryScreen(boolean creativeInventoryScreen) {
         this.creativeInventoryScreen = creativeInventoryScreen;
      }
   }

   public static class Response extends InventoryItemEditorPacket.Response<PlayerInventoryItemEditorPacket.RequestData> {
      public static final PacketSerializer<PlayerInventoryItemEditorPacket.Response> SERIALIZER = new AbstractEditorResponse.Serializer<PlayerInventoryItemEditorPacket.Response, PlayerInventoryItemEditorPacket.RequestData, ItemEditorPacket.ResponseData>() {
         public PlayerInventoryItemEditorPacket.Response createInstance() {
            return new PlayerInventoryItemEditorPacket.Response();
         }

         @Override
         protected PacketSerializer<ItemEditorPacket.ResponseData> getResponseDataSerializer() {
            return ItemEditorPacket.ResponseData.SERIALIZER;
         }

         @Override
         protected PacketSerializer<PlayerInventoryItemEditorPacket.RequestData> getRequestDataSerializer() {
            return PlayerInventoryItemEditorPacket.RequestData.SERIALIZER;
         }
      };

      private Response() {
      }

      public Response(PlayerInventoryItemEditorPacket.Request request, boolean hasPermission, ItemStack item) {
         super(request, hasPermission, new ItemEditorPacket.ResponseData(item));
      }
   }

   public static class Update extends InventoryItemEditorPacket.Update<PlayerInventoryItemEditorPacket.RequestData> {
      public static final PacketSerializer<PlayerInventoryItemEditorPacket.Update> SERIALIZER = new AbstractEditorUpdate.Serializer<PlayerInventoryItemEditorPacket.Update, PlayerInventoryItemEditorPacket.RequestData, ItemEditorPacket.ResponseData>() {
         public PlayerInventoryItemEditorPacket.Update createInstance() {
            return new PlayerInventoryItemEditorPacket.Update();
         }

         @Override
         protected PacketSerializer<PlayerInventoryItemEditorPacket.RequestData> getRequestDataSerializer() {
            return PlayerInventoryItemEditorPacket.RequestData.SERIALIZER;
         }

         @Override
         protected PacketSerializer<ItemEditorPacket.ResponseData> getResponseDataSerializer() {
            return ItemEditorPacket.ResponseData.SERIALIZER;
         }
      };

      private Update() {
      }

      public Update(PlayerInventoryItemEditorPacket.Response response, ItemStack itemStack) {
         super(response.getRequestData(), new ItemEditorPacket.ResponseData(itemStack));
      }
   }
}

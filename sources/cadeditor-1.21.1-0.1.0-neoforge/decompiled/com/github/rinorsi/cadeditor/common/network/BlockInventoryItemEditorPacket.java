package com.github.rinorsi.cadeditor.common.network;

import com.github.rinorsi.cadeditor.common.EditorType;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.ItemStack;

public final class BlockInventoryItemEditorPacket extends InventoryItemEditorPacket {
   public static class Request extends InventoryItemEditorPacket.Request<BlockInventoryItemEditorPacket.RequestData> {
      public static final PacketSerializer<BlockInventoryItemEditorPacket.Request> SERIALIZER = new AbstractEditorRequest.Serializer<BlockInventoryItemEditorPacket.Request, BlockInventoryItemEditorPacket.RequestData>() {
         public BlockInventoryItemEditorPacket.Request createInstance() {
            return new BlockInventoryItemEditorPacket.Request();
         }

         @Override
         protected PacketSerializer<BlockInventoryItemEditorPacket.RequestData> getRequestDataSerializer() {
            return BlockInventoryItemEditorPacket.RequestData.SERIALIZER;
         }
      };

      private Request() {
      }

      public Request(EditorType editorType, int slot, BlockPos blockPos) {
         super(editorType, new BlockInventoryItemEditorPacket.RequestData(slot, blockPos));
      }

      public BlockPos getBlockPos() {
         return this.getRequestData().getBlockPos();
      }
   }

   public static class RequestData extends InventoryItemEditorPacket.RequestData {
      public static final PacketSerializer<BlockInventoryItemEditorPacket.RequestData> SERIALIZER = new InventoryItemEditorPacket.RequestData.Serializer<BlockInventoryItemEditorPacket.RequestData>() {
         public void write(BlockInventoryItemEditorPacket.RequestData obj, FriendlyByteBuf buf) {
            super.write(obj, buf);
            buf.writeBlockPos(obj.getBlockPos());
         }

         public void read(BlockInventoryItemEditorPacket.RequestData obj, FriendlyByteBuf buf) {
            super.read(obj, buf);
            obj.setBlockPos(buf.readBlockPos());
         }

         public BlockInventoryItemEditorPacket.RequestData createInstance() {
            return new BlockInventoryItemEditorPacket.RequestData();
         }
      };
      private BlockPos blockPos;

      private RequestData() {
      }

      public RequestData(int slot, BlockPos blockPos) {
         super(slot);
         this.blockPos = blockPos;
      }

      public BlockPos getBlockPos() {
         return this.blockPos;
      }

      public void setBlockPos(BlockPos blockPos) {
         this.blockPos = blockPos;
      }
   }

   public static class Response extends InventoryItemEditorPacket.Response<BlockInventoryItemEditorPacket.RequestData> {
      public static final PacketSerializer<BlockInventoryItemEditorPacket.Response> SERIALIZER = new AbstractEditorResponse.Serializer<BlockInventoryItemEditorPacket.Response, BlockInventoryItemEditorPacket.RequestData, ItemEditorPacket.ResponseData>() {
         public BlockInventoryItemEditorPacket.Response createInstance() {
            return new BlockInventoryItemEditorPacket.Response();
         }

         @Override
         protected PacketSerializer<ItemEditorPacket.ResponseData> getResponseDataSerializer() {
            return ItemEditorPacket.ResponseData.SERIALIZER;
         }

         @Override
         protected PacketSerializer<BlockInventoryItemEditorPacket.RequestData> getRequestDataSerializer() {
            return BlockInventoryItemEditorPacket.RequestData.SERIALIZER;
         }
      };

      private Response() {
      }

      public Response(BlockInventoryItemEditorPacket.Request request, boolean hasPermission, ItemStack item) {
         super(request, hasPermission, new ItemEditorPacket.ResponseData(item));
      }
   }

   public static class Update extends InventoryItemEditorPacket.Update<BlockInventoryItemEditorPacket.RequestData> {
      public static final PacketSerializer<BlockInventoryItemEditorPacket.Update> SERIALIZER = new AbstractEditorUpdate.Serializer<BlockInventoryItemEditorPacket.Update, BlockInventoryItemEditorPacket.RequestData, ItemEditorPacket.ResponseData>() {
         public BlockInventoryItemEditorPacket.Update createInstance() {
            return new BlockInventoryItemEditorPacket.Update();
         }

         @Override
         protected PacketSerializer<BlockInventoryItemEditorPacket.RequestData> getRequestDataSerializer() {
            return BlockInventoryItemEditorPacket.RequestData.SERIALIZER;
         }

         @Override
         protected PacketSerializer<ItemEditorPacket.ResponseData> getResponseDataSerializer() {
            return ItemEditorPacket.ResponseData.SERIALIZER;
         }
      };

      private Update() {
      }

      public Update(BlockInventoryItemEditorPacket.Response response, ItemStack itemStack) {
         super(response.getRequestData(), new ItemEditorPacket.ResponseData(itemStack));
      }

      public BlockPos getBlockPos() {
         return this.getRequestData().getBlockPos();
      }
   }
}

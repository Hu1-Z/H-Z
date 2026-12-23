package com.github.rinorsi.cadeditor.common.network;

import com.github.rinorsi.cadeditor.common.EditorType;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.block.state.BlockState;

public final class BlockEditorPacket {
   public static class Request extends AbstractEditorRequest<BlockEditorPacket.RequestData> {
      public static final PacketSerializer<BlockEditorPacket.Request> SERIALIZER = new AbstractEditorRequest.Serializer<BlockEditorPacket.Request, BlockEditorPacket.RequestData>() {
         public BlockEditorPacket.Request createInstance() {
            return new BlockEditorPacket.Request();
         }

         @Override
         protected PacketSerializer<BlockEditorPacket.RequestData> getRequestDataSerializer() {
            return BlockEditorPacket.RequestData.SERIALIZER;
         }
      };

      private Request() {
      }

      public Request(EditorType editorType, BlockPos blockPos) {
         super(editorType, new BlockEditorPacket.RequestData(blockPos));
      }

      public BlockPos getBlockPos() {
         return this.getRequestData().blockPos();
      }
   }

   protected record RequestData(BlockPos blockPos) {
      public static final PacketSerializer<BlockEditorPacket.RequestData> SERIALIZER = new PacketSerializer<BlockEditorPacket.RequestData>() {
         public void write(BlockEditorPacket.RequestData obj, FriendlyByteBuf buf) {
            buf.writeBlockPos(obj.blockPos());
         }

         public BlockEditorPacket.RequestData read(FriendlyByteBuf buf) {
            return new BlockEditorPacket.RequestData(buf.readBlockPos());
         }
      };
   }

   public static class Response extends AbstractEditorResponse<BlockEditorPacket.RequestData, BlockEditorPacket.ResponseData> {
      public static final PacketSerializer<BlockEditorPacket.Response> SERIALIZER = new AbstractEditorResponse.Serializer<BlockEditorPacket.Response, BlockEditorPacket.RequestData, BlockEditorPacket.ResponseData>() {
         public BlockEditorPacket.Response createInstance() {
            return new BlockEditorPacket.Response();
         }

         @Override
         protected PacketSerializer<BlockEditorPacket.ResponseData> getResponseDataSerializer() {
            return BlockEditorPacket.ResponseData.SERIALIZER;
         }

         @Override
         protected PacketSerializer<BlockEditorPacket.RequestData> getRequestDataSerializer() {
            return BlockEditorPacket.RequestData.SERIALIZER;
         }
      };

      private Response() {
      }

      public Response(BlockEditorPacket.Request request, boolean hasPermission, BlockState blockState, CompoundTag tag) {
         super(request, hasPermission, new BlockEditorPacket.ResponseData(blockState, tag));
      }

      public BlockPos getBlockPos() {
         return this.getRequestData().blockPos();
      }

      public BlockState getBlockState() {
         return this.getResponseData().blockState();
      }

      public CompoundTag getTag() {
         return this.getResponseData().tag();
      }
   }

   protected record ResponseData(BlockState blockState, CompoundTag tag) {
      private static final StreamCodec<RegistryFriendlyByteBuf, BlockState> BLOCK_STATE_STREAM_CODEC = ByteBufCodecs.fromCodecWithRegistriesTrusted(
         BlockState.CODEC
      );
      public static final PacketSerializer<BlockEditorPacket.ResponseData> SERIALIZER = new PacketSerializer<BlockEditorPacket.ResponseData>() {
         public void write(BlockEditorPacket.ResponseData obj, FriendlyByteBuf buf) {
            RegistryFriendlyByteBuf registryBuf = BlockEditorPacket.ResponseData.requireRegistryBuf(buf);
            BlockEditorPacket.ResponseData.BLOCK_STATE_STREAM_CODEC.encode(registryBuf, obj.blockState());
            buf.writeNbt(obj.tag());
         }

         public BlockEditorPacket.ResponseData read(FriendlyByteBuf buf) {
            RegistryFriendlyByteBuf registryBuf = BlockEditorPacket.ResponseData.requireRegistryBuf(buf);
            return new BlockEditorPacket.ResponseData((BlockState)BlockEditorPacket.ResponseData.BLOCK_STATE_STREAM_CODEC.decode(registryBuf), buf.readNbt());
         }
      };

      private static RegistryFriendlyByteBuf requireRegistryBuf(FriendlyByteBuf buf) {
         if (buf instanceof RegistryFriendlyByteBuf registryBuf) {
            return registryBuf;
         } else {
            throw new IllegalStateException("Block editor packets require registry-aware buffers");
         }
      }
   }

   public static class Update extends AbstractEditorUpdate<BlockEditorPacket.RequestData, BlockEditorPacket.ResponseData> {
      public static final PacketSerializer<BlockEditorPacket.Update> SERIALIZER = new AbstractEditorUpdate.Serializer<BlockEditorPacket.Update, BlockEditorPacket.RequestData, BlockEditorPacket.ResponseData>() {
         public BlockEditorPacket.Update createInstance() {
            return new BlockEditorPacket.Update();
         }

         @Override
         protected PacketSerializer<BlockEditorPacket.RequestData> getRequestDataSerializer() {
            return BlockEditorPacket.RequestData.SERIALIZER;
         }

         @Override
         protected PacketSerializer<BlockEditorPacket.ResponseData> getResponseDataSerializer() {
            return BlockEditorPacket.ResponseData.SERIALIZER;
         }
      };

      private Update() {
      }

      public Update(BlockEditorPacket.Response response, BlockState blockState, CompoundTag tag) {
         super(response.getRequestData(), new BlockEditorPacket.ResponseData(blockState, tag));
      }

      public BlockPos getBlockPos() {
         return this.getRequestData().blockPos();
      }

      public BlockState getBlockState() {
         return this.getResponseData().blockState();
      }

      public CompoundTag getTag() {
         return this.getResponseData().tag();
      }
   }
}

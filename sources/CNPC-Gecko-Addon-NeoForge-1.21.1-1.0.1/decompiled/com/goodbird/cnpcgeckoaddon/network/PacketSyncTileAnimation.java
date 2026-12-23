package com.goodbird.cnpcgeckoaddon.network;

import com.goodbird.cnpcgeckoaddon.tile.TileEntityCustomModel;
import java.util.Map.Entry;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import noppes.npcs.blocks.tiles.TileScripted;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.animation.Animation.LoopType;
import software.bernie.geckolib.animation.RawAnimation.Stage;

public class PacketSyncTileAnimation implements CustomPacketPayload {
   private BlockPos pos;
   private RawAnimation builder;

   public PacketSyncTileAnimation(BlockPos pos, RawAnimation builder) {
      this.pos = pos;
      this.builder = builder;
   }

   public PacketSyncTileAnimation() {
   }

   public void encode(FriendlyByteBuf buf) {
      buf.writeBlockPos(this.pos);
      CompoundTag compound = new CompoundTag();
      ListTag animList = new ListTag();

      for (Stage anim : this.builder.getAnimationStages()) {
         CompoundTag animTag = new CompoundTag();
         animTag.putString("name", anim.animationName());
         if (anim.loopType() != null) {
            animTag.putString("loop", this.getNameFromLoopType(anim.loopType()));
         } else {
            animTag.putInt("loop", 1);
         }

         animList.add(animTag);
      }

      compound.put("anims", animList);
      buf.writeNbt(compound);
   }

   private String getNameFromLoopType(LoopType type) {
      for (Entry<String, LoopType> entry : LoopType.LOOP_TYPES.entrySet()) {
         if (entry.getValue() == type) {
            return entry.getKey();
         }
      }

      return "play_once";
   }

   public static PacketSyncTileAnimation decode(FriendlyByteBuf buf) {
      BlockPos pos = buf.readBlockPos();
      RawAnimation builder = RawAnimation.begin();
      CompoundTag compound = buf.readNbt();

      for (Tag inbt : compound.getList("anims", 10)) {
         CompoundTag animTag = (CompoundTag)inbt;
         builder.then(animTag.getString("name"), LoopType.fromString(animTag.getString("loop")));
      }

      return new PacketSyncTileAnimation(pos, builder);
   }

   public static void handle(PacketSyncTileAnimation packet) {
      if (Minecraft.getInstance().player.getCommandSenderWorld().getBlockEntity(packet.pos) instanceof TileScripted tile) {
         if (tile.renderTile == null) {
            tile.renderTile = new TileEntityCustomModel(tile);
         }

         TileEntityCustomModel geckoTile = (TileEntityCustomModel)tile.renderTile;
         geckoTile.manualAnim = packet.builder;
      }
   }

   public Type<? extends CustomPacketPayload> type() {
      return CustomPacketPayload.createType("cnpcgeckoaddon" + this.getClass().getSimpleName().toLowerCase());
   }
}

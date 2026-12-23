package com.github.rinorsi.cadeditor.common.network;

import com.github.rinorsi.cadeditor.common.EditorType;
import net.minecraft.network.FriendlyByteBuf;

public record EditorCommandPacket(EditorCommandPacket.Target target, EditorType editorType) {
   public static final PacketSerializer<EditorCommandPacket> SERIALIZER = new PacketSerializer<EditorCommandPacket>() {
      public void write(EditorCommandPacket obj, FriendlyByteBuf buf) {
         buf.writeEnum(obj.target);
         buf.writeEnum(obj.editorType);
      }

      public EditorCommandPacket read(FriendlyByteBuf buf) {
         return new EditorCommandPacket((EditorCommandPacket.Target)buf.readEnum(EditorCommandPacket.Target.class), (EditorType)buf.readEnum(EditorType.class));
      }
   };

   public enum Target {
      WORLD,
      ITEM,
      BLOCK,
      ENTITY,
      SELF;
   }
}

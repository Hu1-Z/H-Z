package com.moulberry.axiom.packets;

import com.moulberry.axiom.hooks.ServerGamePacketListenerImplExt;
import com.moulberry.axiom.hooks.ServerLevelExt;
import com.moulberry.axiom.restrictions.AxiomPermission;
import com.moulberry.axiom.world_properties.server.ServerWorldPropertiesRegistry;
import com.moulberry.axiom.world_properties.server.ServerWorldProperty;
import net.minecraft.class_2540;
import net.minecraft.class_2960;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.server.MinecraftServer;

public class AxiomServerboundSetWorldProperty implements AxiomServerboundPacket {
   private static final class_2960 IDENTIFIER = class_2960.method_60654("axiom:set_world_property");
   private final class_2960 id;
   private final int type;
   private final byte[] bytes;
   private final int updateId;

   public AxiomServerboundSetWorldProperty(class_2960 id, int type, byte[] bytes, int updateId) {
      this.id = id;
      this.type = type;
      this.bytes = bytes;
      this.updateId = updateId;
   }

   public AxiomServerboundSetWorldProperty(class_2540 friendlyByteBuf) {
      this.id = friendlyByteBuf.method_10810();
      this.type = friendlyByteBuf.method_10816();
      this.bytes = friendlyByteBuf.method_10795();
      this.updateId = friendlyByteBuf.method_10816();
   }

   @Override
   public class_2960 id() {
      return IDENTIFIER;
   }

   @Override
   public void write(class_2540 friendlyByteBuf) {
      friendlyByteBuf.method_10812(this.id);
      friendlyByteBuf.method_10804(this.type);
      friendlyByteBuf.method_10813(this.bytes);
      friendlyByteBuf.method_10804(this.updateId);
   }

   @Override
   public void handle(MinecraftServer server, class_3222 player) {
      if (AxiomServerboundPacket.canUseAxiom(player, AxiomPermission.WORLD_PROPERTY)) {
         class_3218 serverLevel = player.method_51469();
         ServerWorldPropertiesRegistry properties = ((ServerLevelExt)serverLevel).axiom$getWorldProperties();
         ServerWorldProperty<?> property = properties.propertyMap.get(this.id);
         if (property != null && property.getType().getTypeId() == this.type) {
            property.update(serverLevel, this.bytes);
         }

         ((ServerGamePacketListenerImplExt)player.field_13987).ackWorldPropertiesUpTo(this.updateId);
      }
   }

   public static void register() {
      AxiomServerboundPacket.register(IDENTIFIER, AxiomServerboundSetWorldProperty::new);
   }
}

package com.sk89q.worldedit.neoforge.net.handler;

import com.sk89q.worldedit.LocalSession;
import com.sk89q.worldedit.neoforge.NeoForgeAdapter;
import com.sk89q.worldedit.neoforge.NeoForgePlayer;
import com.sk89q.worldedit.neoforge.NeoForgeWorldEdit;
import java.nio.charset.StandardCharsets;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public final class WECUIPacketHandler {
   private static final String PROTOCOL_VERSION = "1";
   public static final ResourceLocation CUI_IDENTIFIER = ResourceLocation.fromNamespaceAndPath("worldedit", "cui");

   private WECUIPacketHandler() {
   }

   @SubscribeEvent
   public static void register(RegisterPayloadHandlersEvent event) {
      event.registrar("1")
         .optional()
         .playBidirectional(
            WECUIPacketHandler.CuiPacket.TYPE,
            CustomPacketPayload.codec(
               (packet, buffer) -> buffer.writeCharSequence(packet.text(), StandardCharsets.UTF_8),
               buffer -> new WECUIPacketHandler.CuiPacket(buffer.readCharSequence(buffer.readableBytes(), StandardCharsets.UTF_8).toString())
            ),
            (payload, context) -> {
               if (context.player() instanceof ServerPlayer player) {
                  LocalSession var5 = NeoForgeWorldEdit.inst.getSession(player);
                  NeoForgePlayer actor = NeoForgeAdapter.adaptPlayer(player);
                  var5.handleCUIInitializationMessage(payload.text(), actor);
               }
            }
         );
   }

   public record CuiPacket(String text) implements CustomPacketPayload {
      public static final Type<WECUIPacketHandler.CuiPacket> TYPE = new Type(WECUIPacketHandler.CUI_IDENTIFIER);

      public Type<? extends CustomPacketPayload> type() {
         return TYPE;
      }
   }
}

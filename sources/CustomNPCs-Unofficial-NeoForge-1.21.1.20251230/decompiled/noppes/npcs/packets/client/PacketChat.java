package noppes.npcs.packets.client;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import noppes.npcs.shared.common.PacketBasic;

public class PacketChat extends PacketBasic {
   private final Component message;

   public PacketChat(Component message) {
      this.message = message;
   }

   public static void encode(PacketChat msg, FriendlyByteBuf buf) {
      buf.writeJsonWithCodec(ComponentSerialization.CODEC, msg.message);
   }

   public static PacketChat decode(FriendlyByteBuf buf) {
      return new PacketChat((Component)buf.readJsonWithCodec(ComponentSerialization.CODEC));
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   protected void handle() {
      this.player.sendSystemMessage(this.message);
   }
}

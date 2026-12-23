package noppes.npcs.packets.client;

import net.minecraft.network.FriendlyByteBuf;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import noppes.npcs.client.controllers.OverlayController;
import noppes.npcs.shared.common.PacketBasic;

public class PacketHideAllOverlays extends PacketBasic {
   private final boolean id;

   public PacketHideAllOverlays(boolean id) {
      this.id = id;
   }

   public static void encode(PacketHideAllOverlays msg, FriendlyByteBuf buf) {
      buf.writeBoolean(msg.id);
   }

   public static PacketHideAllOverlays decode(FriendlyByteBuf buf) {
      return new PacketHideAllOverlays(buf.readBoolean());
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   protected void handle() {
      OverlayController.getInstance().clear();
   }
}

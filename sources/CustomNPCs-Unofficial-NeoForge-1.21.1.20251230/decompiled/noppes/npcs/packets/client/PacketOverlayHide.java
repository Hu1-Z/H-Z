package noppes.npcs.packets.client;

import net.minecraft.network.FriendlyByteBuf;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import noppes.npcs.client.controllers.OverlayController;
import noppes.npcs.shared.common.PacketBasic;

public class PacketOverlayHide extends PacketBasic {
   private final int id;

   public PacketOverlayHide(int id) {
      this.id = id;
   }

   public static void encode(PacketOverlayHide msg, FriendlyByteBuf buf) {
      buf.writeInt(msg.id);
   }

   public static PacketOverlayHide decode(FriendlyByteBuf buf) {
      return new PacketOverlayHide(buf.readInt());
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   protected void handle() {
      OverlayController.getInstance().removeOverlay(this.id);
   }
}

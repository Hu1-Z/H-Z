package noppes.npcs.packets.client;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import noppes.npcs.api.wrapper.OverlayWrapper;
import noppes.npcs.client.controllers.OverlayController;
import noppes.npcs.shared.common.PacketBasic;

public class PacketOverlayShow extends PacketBasic {
   private final CompoundTag compound;

   public PacketOverlayShow(CompoundTag compound) {
      this.compound = compound;
   }

   public static void encode(PacketOverlayShow msg, FriendlyByteBuf buf) {
      buf.writeNbt(msg.compound);
   }

   public static PacketOverlayShow decode(FriendlyByteBuf buf) {
      return new PacketOverlayShow(buf.readNbt());
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   protected void handle() {
      OverlayWrapper wrapper = new OverlayWrapper(0);
      wrapper.fromNbt(this.compound);
      OverlayController.getInstance().addOverlay(wrapper);
   }
}

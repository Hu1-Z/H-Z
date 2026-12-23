package noppes.npcs.packets.client;

import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import noppes.npcs.client.gui.select.GuiSoundSelection;
import noppes.npcs.shared.common.PacketBasic;

public class PacketSoundGUIOpen extends PacketBasic {
   public static void encode(PacketSoundGUIOpen msg, FriendlyByteBuf buf) {
   }

   public static PacketSoundGUIOpen decode(FriendlyByteBuf buf) {
      return new PacketSoundGUIOpen();
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   protected void handle() {
      try {
         Minecraft minecraft = Minecraft.getInstance();
         minecraft.setScreen(new GuiSoundSelection(""));
      } catch (Exception var2) {
      }
   }
}

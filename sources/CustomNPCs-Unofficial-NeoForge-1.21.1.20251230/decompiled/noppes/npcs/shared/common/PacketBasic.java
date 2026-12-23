package noppes.npcs.shared.common;

import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public abstract class PacketBasic implements CustomPacketPayload {
   public Player player;

   public static void handle(PacketBasic msg) {
      msg.handleClient();
   }

   @OnlyIn(Dist.CLIENT)
   private void handleClient() {
      this.player = Minecraft.getInstance().player;
      Minecraft.getInstance().execute(this::handle);
   }

   public Type<? extends CustomPacketPayload> type() {
      return new Type(ResourceLocation.parse("customnpcs:" + this.getClass().getSimpleName().toLowerCase(Locale.ROOT)));
   }

   protected abstract void handle();
}

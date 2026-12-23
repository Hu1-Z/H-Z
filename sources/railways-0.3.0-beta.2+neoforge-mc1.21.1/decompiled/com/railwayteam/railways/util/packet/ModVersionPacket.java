package com.railwayteam.railways.util.packet;

import com.railwayteam.railways.Railways;
import com.railwayteam.railways.config.CRConfigs;
import com.railwayteam.railways.events.ClientEvents;
import com.railwayteam.railways.multiloader.S2CPacket;
import com.railwayteam.railways.registry.CRPackets;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public record ModVersionPacket(String version) implements S2CPacket {
   public ModVersionPacket(FriendlyByteBuf buf) {
      this(buf.readUtf());
   }

   @Override
   public void write(FriendlyByteBuf buffer) {
      buffer.writeUtf(this.version);
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   public void handle(Minecraft mc) {
      LocalPlayer player = mc.player;
      if (!"1.6.13-alpha".equals(this.version) && player != null) {
         String msg = "Steam 'n' Rails version mismatch: Server is using version "
            + this.version
            + ", you are using version 1.6.13-alpha. This may cause problems.";
         Railways.LOGGER.warn(msg);
         player.displayClientMessage(Component.literal(msg).withStyle(ChatFormatting.DARK_RED), false);
      }

      boolean useDevCape = (Boolean)CRConfigs.client().useDevCape.get();
      CRPackets.PACKETS.send(new ConfigureDevCapeC2SPacket(useDevCape));
      ClientEvents.previousDevCapeSetting = useDevCape;
   }
}

package com.railwayteam.railways.util.packet;

import com.railwayteam.railways.content.bogey_menu.handler.BogeyMenuHandlerServer;
import com.railwayteam.railways.multiloader.C2SPacket;
import com.simibubi.create.AllBogeyStyles;
import com.simibubi.create.content.trains.bogey.BogeySizes;
import com.simibubi.create.content.trains.bogey.BogeyStyle;
import com.simibubi.create.content.trains.bogey.BogeySizes.BogeySize;
import net.createmod.catnip.data.Pair;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class BogeyStyleSelectionPacket implements C2SPacket {
   final BogeyStyle style;
   @Nullable
   final BogeySize size;

   public BogeyStyleSelectionPacket(@NotNull BogeyStyle style) {
      this(style, null);
   }

   public BogeyStyleSelectionPacket(@NotNull BogeyStyle style, @Nullable BogeySize size) {
      this.style = style;
      this.size = size;
   }

   public BogeyStyleSelectionPacket(FriendlyByteBuf buf) {
      ResourceLocation loc = buf.readResourceLocation();
      this.style = AllBogeyStyles.BOGEY_STYLES.getOrDefault(loc, AllBogeyStyles.STANDARD);
      if (buf.readBoolean()) {
         ResourceLocation sizeLoc = buf.readResourceLocation();
         this.size = BogeySizes.allSortedIncreasing().stream().filter(s -> s.id().equals(sizeLoc)).findFirst().orElse(null);
      } else {
         this.size = null;
      }
   }

   @Override
   public void write(FriendlyByteBuf buffer) {
      buffer.writeResourceLocation(this.style.id);
      buffer.writeBoolean(this.size != null);
      if (this.size != null) {
         buffer.writeResourceLocation(this.size.id());
      }
   }

   @Override
   public void handle(ServerPlayer sender) {
      BogeyMenuHandlerServer.addStyle(sender.getUUID(), Pair.of(this.style, this.size));
   }
}

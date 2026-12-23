package com.railwayteam.railways.util.packet;

import com.railwayteam.railways.content.coupling.coupler.TrackCouplerBlockEntity;
import com.railwayteam.railways.multiloader.S2CPacket;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class TrackCouplerClientInfoPacket implements S2CPacket {
   final BlockPos blockPos;
   final CompoundTag infoTag;

   public TrackCouplerClientInfoPacket(TrackCouplerBlockEntity te) {
      this.blockPos = te.getBlockPos();
      TrackCouplerBlockEntity.ClientInfo info = te.getClientInfo();
      Provider lookupProvider = te.getLevel() != null ? te.getLevel().registryAccess() : null;
      this.infoTag = info.write(lookupProvider != null ? lookupProvider : Provider.create(Stream.empty()));
   }

   public TrackCouplerClientInfoPacket(FriendlyByteBuf buf) {
      this.blockPos = buf.readBlockPos();
      this.infoTag = buf.readNbt();
   }

   @Override
   public void write(FriendlyByteBuf buffer) {
      buffer.writeBlockPos(this.blockPos);
      buffer.writeNbt(this.infoTag);
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   public void handle(Minecraft mc) {
      Level level = mc.level;
      if (level != null && level.getBlockEntity(this.blockPos) instanceof TrackCouplerBlockEntity couplerTile) {
         Provider lookupProvider = level.registryAccess();
         TrackCouplerBlockEntity.ClientInfo info = new TrackCouplerBlockEntity.ClientInfo(this.infoTag, lookupProvider);
         couplerTile.setClientInfo(info);
      }
   }
}

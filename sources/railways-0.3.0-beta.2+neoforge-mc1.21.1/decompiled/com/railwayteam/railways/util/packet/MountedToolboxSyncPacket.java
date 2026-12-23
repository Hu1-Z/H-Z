package com.railwayteam.railways.util.packet;

import com.railwayteam.railways.content.conductor.ConductorEntity;
import com.railwayteam.railways.multiloader.S2CPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class MountedToolboxSyncPacket implements S2CPacket {
   final int id;
   final CompoundTag nbt;

   public MountedToolboxSyncPacket(Entity target, CompoundTag nbt) {
      this.id = target.getId();
      this.nbt = nbt;
   }

   public MountedToolboxSyncPacket(FriendlyByteBuf buf) {
      this.id = buf.readInt();
      this.nbt = buf.readNbt();
   }

   @Override
   public void write(FriendlyByteBuf buffer) {
      buffer.writeInt(this.id);
      buffer.writeNbt(this.nbt);
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   public void handle(Minecraft mc) {
      Level level = mc.level;
      if (level != null && level.getEntity(this.id) instanceof ConductorEntity conductor) {
         conductor.getOrCreateToolboxHolder().read(this.nbt, level.registryAccess(), true);
      }
   }
}

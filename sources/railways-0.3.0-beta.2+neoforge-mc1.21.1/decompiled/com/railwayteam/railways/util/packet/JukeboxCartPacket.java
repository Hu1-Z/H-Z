package com.railwayteam.railways.util.packet;

import com.railwayteam.railways.content.minecarts.MinecartJukebox;
import com.railwayteam.railways.multiloader.S2CPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class JukeboxCartPacket implements S2CPacket {
   final int id;
   final CompoundTag recordTag;

   public JukeboxCartPacket(Entity target, ItemStack disc) {
      this.id = target.getId();
      this.recordTag = (CompoundTag)disc.save(target.level().registryAccess());
   }

   public JukeboxCartPacket(FriendlyByteBuf buf) {
      this.id = buf.readInt();
      this.recordTag = buf.readNbt();
   }

   @Override
   public void write(FriendlyByteBuf buffer) {
      buffer.writeInt(this.id);
      buffer.writeNbt(this.recordTag);
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   public void handle(Minecraft mc) {
      Level level = mc.level;
      if (level != null && level.getEntity(this.id) instanceof MinecartJukebox juke) {
         Provider registryAccess = level.registryAccess();
         ItemStack stack = this.recordTag != null ? ItemStack.parseOptional(registryAccess, this.recordTag) : ItemStack.EMPTY;
         juke.insertRecord(stack);
      }
   }
}

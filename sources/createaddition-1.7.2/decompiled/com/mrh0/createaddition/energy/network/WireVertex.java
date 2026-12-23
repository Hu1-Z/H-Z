package com.mrh0.createaddition.energy.network;

import com.mrh0.createaddition.energy.IWireNode;
import com.mrh0.createaddition.energy.LocalNode;
import com.mrh0.createaddition.energy.WireType;
import it.unimi.dsi.fastutil.ints.Int2ObjectArrayMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

final class WireVertex {
   private static final int LEGACY_NODE_LIMIT = 8;
   final long pos;
   final WireNodeKind kind;
   final Int2ObjectMap<WireSlot> slots = new Int2ObjectArrayMap();
   boolean powered;
   boolean verified;
   int demand;
   int throughput;

   WireVertex(long pos, WireNodeKind kind) {
      this.pos = pos;
      this.kind = kind;
   }

   static WireVertex of(IWireNode node, @Nullable BlockState state) {
      WireVertex vertex = new WireVertex(node.getPos().asLong(), node.getWireNodeKind());

      for (int i = 0; i < node.getNodeCount(); i++) {
         LocalNode local = node.getLocalNode(i);
         if (local != null && local.getType() != null) {
            vertex.slots.put(i, new WireSlot(i, local.getPos().asLong(), local.getOtherIndex(), local.getType()));
         }
      }

      vertex.powered = vertex.kind.isPowered(state);
      return vertex;
   }

   static WireVertex fromBlockEntityTag(BlockPos pos, WireNodeKind kind, CompoundTag tag) {
      WireVertex vertex = new WireVertex(pos.asLong(), kind);

      for (Tag t : tag.getList("nodes", 10)) {
         CompoundTag node = (CompoundTag)t;
         WireType type = WireType.fromIndex(node.getInt("type"));
         if (type != null) {
            int index = node.getInt("id");
            BlockPos other = pos.offset(node.getInt("x"), node.getInt("y"), node.getInt("z"));
            vertex.slots.put(index, new WireSlot(index, other.asLong(), node.getInt("other"), type));
         }
      }

      for (int i = 0; i < 8; i++) {
         if (tag.contains("node" + i) && tag.getInt("node" + i) != -1) {
            WireType type = WireType.fromIndex(tag.getInt("type" + i));
            if (type != null) {
               BlockPos other = new BlockPos(tag.getInt("x" + i), tag.getInt("y" + i), tag.getInt("z" + i));
               vertex.slots.put(i, new WireSlot(i, other.asLong(), tag.getInt("node" + i), type));
            }
         }
      }

      return vertex;
   }

   boolean pointsTo(int index, long otherPos, int otherIndex) {
      WireSlot slot = (WireSlot)this.slots.get(index);
      return slot != null && slot.otherPos() == otherPos && slot.otherIndex() == otherIndex;
   }

   boolean sameWiring(WireVertex other) {
      return this.kind == other.kind && this.slots.equals(other.slots);
   }

   PortKey port(int port) {
      return new PortKey(this.pos, port);
   }

   CompoundTag write() {
      CompoundTag tag = new CompoundTag();
      tag.putLong("Pos", this.pos);
      tag.putString("Kind", this.kind.getSerializedName());
      if (this.kind.isBridge()) {
         tag.putBoolean("Powered", this.powered);
      }

      ListTag list = new ListTag();
      ObjectIterator var3 = this.slots.values().iterator();

      while (var3.hasNext()) {
         WireSlot slot = (WireSlot)var3.next();
         CompoundTag slotTag = new CompoundTag();
         slotTag.putInt("Index", slot.index());
         slotTag.putLong("Other", slot.otherPos());
         slotTag.putInt("OtherIndex", slot.otherIndex());
         slotTag.putInt("Type", slot.type().getIndex());
         list.add(slotTag);
      }

      tag.put("Slots", list);
      return tag;
   }

   @Nullable
   static WireVertex read(CompoundTag tag) {
      WireNodeKind kind = WireNodeKind.byName(tag.getString("Kind"));
      if (kind == null) {
         return null;
      }

      WireVertex vertex = new WireVertex(tag.getLong("Pos"), kind);
      vertex.powered = tag.getBoolean("Powered");

      for (Tag t : tag.getList("Slots", 10)) {
         CompoundTag slotTag = (CompoundTag)t;
         WireType type = WireType.fromIndex(slotTag.getInt("Type"));
         if (type != null) {
            int index = slotTag.getInt("Index");
            vertex.slots.put(index, new WireSlot(index, slotTag.getLong("Other"), slotTag.getInt("OtherIndex"), type));
         }
      }

      return vertex;
   }
}

package com.concorddeco.block.entity;

import com.concorddeco.block.WirePostBlock;
import com.concorddeco.init.ModBlockEntities;
import com.concorddeco.init.ModEffects;
import com.concorddeco.wire.Wire;
import com.concorddeco.wire.WireIndex;
import com.concorddeco.wire.WireLink;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class WirePostBlockEntity extends BlockEntity {
   private final List<WireLink> links = new ArrayList<>();

   public WirePostBlockEntity(BlockPos pos, BlockState state) {
      super(ModBlockEntities.WIRE_POST.get(), pos, state);
   }

   public List<WireLink> links() {
      return Collections.unmodifiableList(this.links);
   }

   public List<WireLink> ownedLinks() {
      return this.links.stream().filter(link -> link.ownedBy(this.worldPosition)).toList();
   }

   @Nullable
   public WireLink link(int id) {
      for (WireLink link : this.links) {
         if (link.id() == id) {
            return link;
         }
      }

      return null;
   }

   public void addLink(WireLink link) {
      this.links.add(link);
      this.changed();
   }

   public void removeLink(int id) {
      if (this.links.removeIf(link -> link.id() == id)) {
         this.changed();
      }
   }

   private void changed() {
      this.setChanged();
      if (this.level != null && !this.level.isClientSide) {
         this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 2);
      }
   }

   public static void tick(Level level, BlockPos pos, BlockState state, WirePostBlockEntity post) {
      WireIndex.add(post);

      for (WireLink link : post.ownedLinks()) {
         if (level.isLoaded(link.other())) {
            WirePostBlockEntity other = Wire.post(level, link.other());
            if (other == null) {
               if (!level.isClientSide && !(level.getBlockState(link.other()).getBlock() instanceof WirePostBlock)) {
                  post.removeLink(link.id());
               }
            } else {
               if (!level.isClientSide && other.link(link.id()) == null) {
                  other.addLink(link.mirrored(pos));
               }

               Vec3 a = Wire.anchor(level, pos, link.here());
               Vec3 b = Wire.anchor(level, link.other(), link.there());
               AABB around = new AABB(a, b).inflate(0.5);

               for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, around, Wire::catches)) {
                  if ((!level.isClientSide || entity.isControlledByLocalInstance()) && Wire.touches(entity.getBoundingBox(), a, b)) {
                     Wire.entangle(entity, state, Wire.SLOWDOWN, 2.0F);
                  } else if (!level.isClientSide
                     && entity.hasEffect(ModEffects.ENTANGLED.holder())
                     && Wire.touches(entity.getBoundingBox().inflate(0.45), a, b)) {
                     Wire.entangle(entity);
                  }
               }
            }
         }
      }
   }

   public void onLoad() {
      super.onLoad();
      WireIndex.add(this);
   }

   public void clearRemoved() {
      super.clearRemoved();
      if (this.level != null) {
         WireIndex.add(this);
      }
   }

   public void setRemoved() {
      WireIndex.remove(this);
      super.setRemoved();
   }

   public void onChunkUnloaded() {
      WireIndex.remove(this);
      super.onChunkUnloaded();
   }

   protected void loadAdditional(CompoundTag tag, Provider registries) {
      super.loadAdditional(tag, registries);
      this.links.clear();

      for (Tag entry : tag.getList("Links", 10)) {
         this.links.add(WireLink.load((CompoundTag)entry));
      }
   }

   protected void saveAdditional(CompoundTag tag, Provider registries) {
      super.saveAdditional(tag, registries);
      ListTag list = new ListTag();

      for (WireLink link : this.links) {
         list.add(link.save());
      }

      tag.put("Links", list);
   }

   public CompoundTag getUpdateTag(Provider registries) {
      return this.saveWithoutMetadata(registries);
   }

   public Packet<ClientGamePacketListener> getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }

   public AABB renderBounds() {
      AABB box = new AABB(this.worldPosition);

      for (WireLink link : this.links) {
         if (link.ownedBy(this.worldPosition)) {
            box = box.minmax(new AABB(link.other()));
         }
      }

      return box.inflate(0.5);
   }
}

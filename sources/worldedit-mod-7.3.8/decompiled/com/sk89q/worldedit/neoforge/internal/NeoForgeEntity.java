package com.sk89q.worldedit.neoforge.internal;

import com.google.common.base.Preconditions;
import com.sk89q.worldedit.entity.BaseEntity;
import com.sk89q.worldedit.entity.Entity;
import com.sk89q.worldedit.entity.metadata.EntityProperties;
import com.sk89q.worldedit.extent.Extent;
import com.sk89q.worldedit.math.Vector3;
import com.sk89q.worldedit.neoforge.NeoForgeAdapter;
import com.sk89q.worldedit.neoforge.NeoForgeEntityProperties;
import com.sk89q.worldedit.util.Location;
import com.sk89q.worldedit.util.concurrency.LazyReference;
import com.sk89q.worldedit.world.NullWorld;
import com.sk89q.worldedit.world.entity.EntityTypes;
import java.lang.ref.WeakReference;
import javax.annotation.Nullable;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity.RemovalReason;

public class NeoForgeEntity implements Entity {
   private final WeakReference<net.minecraft.world.entity.Entity> entityRef;

   public NeoForgeEntity(net.minecraft.world.entity.Entity entity) {
      Preconditions.checkNotNull(entity);
      this.entityRef = new WeakReference<>(entity);
   }

   @Override
   public BaseEntity getState() {
      net.minecraft.world.entity.Entity entity = this.entityRef.get();
      if (entity != null && !entity.isPassenger()) {
         ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
         CompoundTag tag = new CompoundTag();
         entity.saveWithoutId(tag);
         return new BaseEntity(EntityTypes.get(id.toString()), LazyReference.from(() -> NBTConverter.fromNative(tag)));
      } else {
         return null;
      }
   }

   @Override
   public Location getLocation() {
      net.minecraft.world.entity.Entity entity = this.entityRef.get();
      if (entity != null) {
         Vector3 position = Vector3.at(entity.getX(), entity.getY(), entity.getZ());
         float yaw = entity.getYRot();
         float pitch = entity.getXRot();
         return new Location(NeoForgeAdapter.adapt((ServerLevel)entity.level()), position, yaw, pitch);
      } else {
         return new Location(NullWorld.getInstance());
      }
   }

   @Override
   public boolean setLocation(Location location) {
      return false;
   }

   @Override
   public Extent getExtent() {
      net.minecraft.world.entity.Entity entity = this.entityRef.get();
      return entity != null ? NeoForgeAdapter.adapt((ServerLevel)entity.level()) : NullWorld.getInstance();
   }

   @Override
   public boolean remove() {
      net.minecraft.world.entity.Entity entity = this.entityRef.get();
      if (entity != null) {
         entity.remove(RemovalReason.KILLED);
      }

      return true;
   }

   @Nullable
   @Override
   public <T> T getFacet(Class<? extends T> cls) {
      net.minecraft.world.entity.Entity entity = this.entityRef.get();
      if (entity != null) {
         return (T)(EntityProperties.class.isAssignableFrom(cls) ? new NeoForgeEntityProperties(entity) : null);
      } else {
         return null;
      }
   }
}

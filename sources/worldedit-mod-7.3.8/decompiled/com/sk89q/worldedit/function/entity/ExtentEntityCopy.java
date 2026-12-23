package com.sk89q.worldedit.function.entity;

import com.google.common.base.Preconditions;
import com.sk89q.worldedit.WorldEditException;
import com.sk89q.worldedit.entity.BaseEntity;
import com.sk89q.worldedit.entity.Entity;
import com.sk89q.worldedit.extent.Extent;
import com.sk89q.worldedit.function.EntityFunction;
import com.sk89q.worldedit.internal.helper.MCDirections;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldedit.math.Vector3;
import com.sk89q.worldedit.math.transform.Transform;
import com.sk89q.worldedit.util.Direction;
import com.sk89q.worldedit.util.Location;
import com.sk89q.worldedit.util.concurrency.LazyReference;
import com.sk89q.worldedit.world.entity.EntityTypes;
import org.enginehub.linbus.tree.LinCompoundTag;
import org.enginehub.linbus.tree.LinNumberTag;
import org.enginehub.linbus.tree.LinTagType;

public class ExtentEntityCopy implements EntityFunction {
   private final Extent destination;
   private final Vector3 from;
   private final Vector3 to;
   private final Transform transform;
   private boolean removing;

   public ExtentEntityCopy(Vector3 from, Extent destination, Vector3 to, Transform transform) {
      Preconditions.checkNotNull(from);
      Preconditions.checkNotNull(destination);
      Preconditions.checkNotNull(to);
      Preconditions.checkNotNull(transform);
      this.destination = destination;
      this.from = from;
      this.to = to;
      this.transform = transform;
   }

   public boolean isRemoving() {
      return this.removing;
   }

   public void setRemoving(boolean removing) {
      this.removing = removing;
   }

   @Override
   public boolean apply(Entity entity) throws WorldEditException {
      BaseEntity state = entity.getState();
      if (state != null) {
         Location location = entity.getLocation();
         LinCompoundTag tag = state.getNbt();
         boolean hasTilePosition = false;
         if (tag != null
            && tag.value().get("TileX") instanceof LinNumberTag<?> tagX
            && tag.value().get("TileY") instanceof LinNumberTag<?> tagY
            && tag.value().get("TileZ") instanceof LinNumberTag<?> tagZ) {
            location = location.setPosition(Vector3.at(tagX.value().intValue(), tagY.value().intValue(), tagZ.value().intValue()).add(0.5, 0.5, 0.5));
            hasTilePosition = true;
         }

         Vector3 pivot = this.from.round().add(0.5, 0.5, 0.5);
         Vector3 newPosition = this.transform.apply(location.toVector().subtract(pivot));
         if (hasTilePosition) {
            newPosition = newPosition.subtract(0.5, 0.5, 0.5);
         }

         Vector3 newDirection = this.transform.isIdentity()
            ? entity.getLocation().getDirection()
            : this.transform.apply(location.getDirection()).subtract(this.transform.apply(Vector3.ZERO)).normalize();
         Location newLocation = new Location(this.destination, newPosition.add(this.to.round().add(0.5, 0.5, 0.5)), newDirection);
         state = this.transformNbtData(state);
         boolean success = this.destination.createEntity(newLocation, state) != null;
         if (this.isRemoving() && success) {
            entity.remove();
         }

         return success;
      } else {
         return false;
      }
   }

   private BaseEntity transformNbtData(BaseEntity state) {
      LinCompoundTag tag = state.getNbt();
      if (tag != null) {
         LinCompoundTag leashCompound = tag.findTag("Leash", LinTagType.compoundTag());
         if (leashCompound != null
            && tag.value().get("X") instanceof LinNumberTag<?> tagX
            && tag.value().get("Y") instanceof LinNumberTag<?> tagY
            && tag.value().get("Z") instanceof LinNumberTag<?> tagZ) {
            Vector3 tilePosition = Vector3.at(tagX.value().intValue(), tagY.value().intValue(), tagZ.value().intValue());
            BlockVector3 newLeash = this.transform.apply(tilePosition.subtract(this.from)).add(this.to).toBlockPoint();
            return new BaseEntity(
               state.getType(),
               LazyReference.computed(
                  tag.toBuilder()
                     .put("Leash", leashCompound.toBuilder().putInt("X", newLeash.x()).putInt("Y", newLeash.y()).putInt("Z", newLeash.z()).build())
                     .build()
               )
            );
         }

         if (tag.value().get("TileX") instanceof LinNumberTag<?> tagX
            && tag.value().get("TileY") instanceof LinNumberTag<?> tagY
            && tag.value().get("TileZ") instanceof LinNumberTag<?> tagZ) {
            Vector3 tilePosition = Vector3.at(tagX.value().intValue(), tagY.value().intValue(), tagZ.value().intValue());
            BlockVector3 newTilePosition = this.transform.apply(tilePosition.subtract(this.from)).add(this.to).toBlockPoint();
            LinCompoundTag.Builder builder = tag.toBuilder()
               .putInt("TileX", newTilePosition.x())
               .putInt("TileY", newTilePosition.y())
               .putInt("TileZ", newTilePosition.z());
            if (tryGetFacingData(tag) instanceof ExtentEntityCopy.FacingTagData(String facingKey, LinNumberTag<?> tagFacing)) {
               boolean isPainting = state.getType() == EntityTypes.PAINTING;
               Direction direction = isPainting
                  ? MCDirections.fromHorizontalHanging(tagFacing.value().intValue())
                  : MCDirections.fromHanging(tagFacing.value().intValue());
               if (direction != null) {
                  Vector3 vector = this.transform.apply(direction.toVector()).subtract(this.transform.apply(Vector3.ZERO)).normalize();
                  Direction newDirection = Direction.findClosest(vector, Direction.Flag.CARDINAL);
                  if (newDirection != null) {
                     byte facingValue = (byte)(isPainting ? MCDirections.toHorizontalHanging(newDirection) : MCDirections.toHanging(newDirection));
                     builder.putByte(facingKey, facingValue);
                  }
               }
            }

            return new BaseEntity(state.getType(), LazyReference.computed(builder.build()));
         }
      }

      return state;
   }

   private static ExtentEntityCopy.FacingTagData tryGetFacingData(LinCompoundTag tag) {
      if (tag.value().get("Facing") instanceof LinNumberTag<?> tagFacingCapital) {
         return new ExtentEntityCopy.FacingTagData("Facing", tagFacingCapital);
      } else {
         return tag.value().get("facing") instanceof LinNumberTag<?> tagFacingLower ? new ExtentEntityCopy.FacingTagData("facing", tagFacingLower) : null;
      }
   }

   private record FacingTagData(String facingKey, LinNumberTag<?> tagFacing) {
   }
}

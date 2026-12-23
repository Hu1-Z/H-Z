package com.railwayteam.railways.mixin;

import com.simibubi.create.content.trains.signal.TrackEdgePoint;
import com.simibubi.create.content.trains.track.BezierTrackPointLocation;
import com.simibubi.create.content.trains.track.TrackTargetingBehaviour;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = TrackTargetingBehaviour.class, remap = false)
public interface AccessorTrackTargetingBehavior {
   @Accessor
   UUID getId();

   @Accessor
   void setId(UUID var1);

   @Accessor
   BlockPos getTargetTrack();

   @Accessor
   void setTargetTrack(BlockPos var1);

   @Accessor
   boolean isOrthogonal();

   @Accessor
   void setOrthogonal(boolean var1);

   @Accessor
   AxisDirection getTargetDirection();

   @Accessor
   void setTargetDirection(AxisDirection var1);

   @Accessor
   Vec3 getRotatedDirection();

   @Accessor
   void setRotatedDirection(Vec3 var1);

   @Accessor
   Vec3 getPrevDirection();

   @Accessor
   void setPrevDirection(Vec3 var1);

   @Accessor
   CompoundTag getMigrationData();

   @Accessor
   void setMigrationData(CompoundTag var1);

   @Accessor
   BezierTrackPointLocation getTargetBezier();

   @Accessor
   void setTargetBezier(BezierTrackPointLocation var1);

   @Accessor
   void setEdgePoint(TrackEdgePoint var1);
}

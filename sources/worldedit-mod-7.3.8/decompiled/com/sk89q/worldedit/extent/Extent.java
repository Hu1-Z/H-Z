package com.sk89q.worldedit.extent;

import com.sk89q.worldedit.entity.BaseEntity;
import com.sk89q.worldedit.entity.Entity;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldedit.regions.Region;
import com.sk89q.worldedit.util.Location;
import java.util.List;
import javax.annotation.Nullable;

public interface Extent extends InputExtent, OutputExtent {
   BlockVector3 getMinimumPoint();

   BlockVector3 getMaximumPoint();

   List<? extends Entity> getEntities(Region region);

   List<? extends Entity> getEntities();

   @Nullable
   Entity createEntity(Location location, BaseEntity entity);
}

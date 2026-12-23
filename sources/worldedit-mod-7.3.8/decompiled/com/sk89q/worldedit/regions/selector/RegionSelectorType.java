package com.sk89q.worldedit.regions.selector;

import com.sk89q.worldedit.regions.RegionSelector;
import java.lang.reflect.InvocationTargetException;

public enum RegionSelectorType {
   CUBOID(CuboidRegionSelector.class),
   EXTENDING_CUBOID(ExtendingCuboidRegionSelector.class),
   CYLINDER(CylinderRegionSelector.class),
   SPHERE(SphereRegionSelector.class),
   ELLIPSOID(EllipsoidRegionSelector.class),
   POLYGON(Polygonal2DRegionSelector.class),
   CONVEX_POLYHEDRON(ConvexPolyhedralRegionSelector.class);

   private final Class<? extends RegionSelector> selectorClass;

   RegionSelectorType(Class<? extends RegionSelector> selectorClass) {
      this.selectorClass = selectorClass;
   }

   public Class<? extends RegionSelector> getSelectorClass() {
      return this.selectorClass;
   }

   public RegionSelector createSelector() {
      try {
         return this.getSelectorClass().getDeclaredConstructor().newInstance();
      } catch (InstantiationException | IllegalAccessException | NoSuchMethodException | InvocationTargetException e) {
         throw new RuntimeException("Could not create selector", e);
      }
   }
}

package fi.dy.masa.litematica.interfaces;

import fi.dy.masa.litematica.schematic.placement.SchematicPlacement;
import fi.dy.masa.litematica.schematic.placement.SchematicPlacementEventFlag;
import fi.dy.masa.litematica.schematic.placement.SubRegionPlacement;
import java.util.List;
import javax.annotation.Nonnull;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;

public interface ISchematicPlacementEventManager {
   void registerSchematicPlacementEventListener(@Nonnull ISchematicPlacementEventListener var1, @Nonnull List<SchematicPlacementEventFlag> var2);

   void invokePrePlacementChange(@Nonnull ISchematicPlacementEventListener var1, @Nonnull SchematicPlacement var2);

   void invokePostPlacementChange(@Nonnull ISchematicPlacementEventListener var1, @Nonnull SchematicPlacement var2);

   void invokePlacementModified(@Nonnull ISchematicPlacementEventListener var1, @Nonnull SchematicPlacement var2);

   void invokeSetSubRegionEnabled(@Nonnull ISchematicPlacementEventListener var1, @Nonnull SubRegionPlacement var2, boolean var3);

   void invokeSetSubRegionOrigin(@Nonnull ISchematicPlacementEventListener var1, @Nonnull SubRegionPlacement var2, BlockPos var3);

   void invokeSetSubRegionMirror(@Nonnull ISchematicPlacementEventListener var1, @Nonnull SubRegionPlacement var2, Mirror var3);

   void invokeSetSubRegionRotation(@Nonnull ISchematicPlacementEventListener var1, @Nonnull SubRegionPlacement var2, Rotation var3);

   void invokeSubRegionModified(@Nonnull ISchematicPlacementEventListener var1, @Nonnull SchematicPlacement var2, @Nonnull String var3);

   void invokeResetSubRegion(@Nonnull ISchematicPlacementEventListener var1, @Nonnull SubRegionPlacement var2);
}

package fi.dy.masa.litematica.world;

import fi.dy.masa.litematica.Litematica;
import fi.dy.masa.litematica.render.LitematicaRenderer;
import fi.dy.masa.litematica.render.schematic.WorldRendererSchematic;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel.ClientLevelData;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.RegistryAccess.Frozen;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.Level;

public class SchematicWorldHandler {
   public static final SchematicWorldHandler INSTANCE = new SchematicWorldHandler(LitematicaRenderer.getInstance()::getWorldRenderer);
   protected final Supplier<WorldRendererSchematic> rendererSupplier;
   @Nullable
   protected WorldSchematic world;
   @Nullable
   protected Frozen dynamicRegistryManager = RegistryAccess.EMPTY;

   public SchematicWorldHandler(Supplier<WorldRendererSchematic> rendererSupplier) {
      this.rendererSupplier = rendererSupplier;
   }

   @Nullable
   public static WorldSchematic getSchematicWorld() {
      return INSTANCE.getWorld();
   }

   @Nullable
   public WorldSchematic getWorld() {
      if (this.world == null) {
         this.world = createSchematicWorld(this.rendererSupplier.get());
      }

      return this.world;
   }

   public void setDynamicRegistryManager(@Nullable Frozen immutable) {
      if (immutable != null) {
         this.dynamicRegistryManager = immutable;
      }
   }

   public RegistryAccess getRegistryManager() {
      return this.dynamicRegistryManager;
   }

   public static WorldSchematic createSchematicWorld(@Nullable WorldRendererSchematic worldRenderer) {
      Level world = Minecraft.getInstance().level;
      if (world == null) {
         return null;
      }

      ClientLevelData levelInfo = new ClientLevelData(Difficulty.PEACEFUL, false, true);
      return new WorldSchematic(levelInfo, world.registryAccess(), world.dimensionTypeRegistration(), Minecraft.getInstance()::getProfiler, worldRenderer);
   }

   public void recreateSchematicWorld(boolean remove) {
      if (remove) {
         Litematica.debugLog("Removing the schematic world...");
         this.world = null;
         LitematicaRenderer.getInstance().onSchematicWorldChanged(null);
      } else {
         Litematica.debugLog("(Re-)creating the schematic world...");
         WorldRendererSchematic worldRenderer = this.world != null ? this.world.worldRenderer : LitematicaRenderer.getInstance().resetWorldRenderer();
         this.world = createSchematicWorld(worldRenderer);
         Litematica.debugLog("Schematic world (re-)created: {}", this.world);
      }

      LitematicaRenderer.getInstance().onSchematicWorldChanged(this.world);
   }
}

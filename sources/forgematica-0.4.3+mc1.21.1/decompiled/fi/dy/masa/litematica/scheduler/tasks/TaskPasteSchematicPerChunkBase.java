package fi.dy.masa.litematica.scheduler.tasks;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.UnmodifiableIterator;
import fi.dy.masa.litematica.config.Configs;
import fi.dy.masa.litematica.data.DataManager;
import fi.dy.masa.litematica.schematic.placement.SchematicPlacement;
import fi.dy.masa.litematica.util.PasteLayerBehavior;
import fi.dy.masa.litematica.util.PositionUtils;
import fi.dy.masa.litematica.util.ReplaceBehavior;
import fi.dy.masa.malilib.util.IntBoundingBox;
import fi.dy.masa.malilib.util.LayerRange;
import java.util.Collection;
import net.minecraft.world.level.ChunkPos;

public abstract class TaskPasteSchematicPerChunkBase extends TaskProcessChunkMultiPhase {
   protected final ImmutableList<SchematicPlacement> placements;
   protected final LayerRange layerRange;
   protected final ReplaceBehavior replace;
   protected final PasteLayerBehavior layerBehavior;
   protected final boolean changedBlockOnly;
   protected boolean ignoreBlocks;
   protected boolean ignoreEntities;

   public TaskPasteSchematicPerChunkBase(Collection<SchematicPlacement> placements, LayerRange range, boolean changedBlocksOnly) {
      super("litematica.gui.label.task_name.paste");
      this.placements = ImmutableList.copyOf(placements);
      this.layerRange = range;
      this.changedBlockOnly = changedBlocksOnly;
      this.ignoreEntities = Configs.Generic.PASTE_IGNORE_ENTITIES.getBooleanValue();
      this.replace = (ReplaceBehavior)Configs.Generic.PASTE_REPLACE_BEHAVIOR.getOptionListValue();
      this.layerBehavior = (PasteLayerBehavior)Configs.Generic.PASTE_LAYER_BEHAVIOR.getOptionListValue();
   }

   @Override
   public void init() {
      UnmodifiableIterator var1 = this.placements.iterator();

      while (var1.hasNext()) {
         SchematicPlacement placement = (SchematicPlacement)var1.next();
         this.addPlacement(placement, this.layerRange);
      }

      this.pendingChunks.clear();
      this.pendingChunks.addAll(this.boxesInChunks.keySet());
      this.sortChunkList();
   }

   @Override
   public boolean canExecute() {
      return super.canExecute() && this.schematicWorld != null;
   }

   protected void addPlacement(SchematicPlacement placement, LayerRange range) {
      for (ChunkPos pos : placement.getTouchedChunks()) {
         int count = 0;
         UnmodifiableIterator var7 = placement.getBoxesWithinChunk(pos.x, pos.z).values().iterator();

         while (var7.hasNext()) {
            IntBoundingBox box = (IntBoundingBox)var7.next();
            box = PositionUtils.getClampedBox(box, range);
            if (box != null) {
               box = PositionUtils.clampBoxToWorldHeightRange(box, this.clientWorld);
               if (box != null) {
                  this.boxesInChunks.put(pos, box);
                  count++;
               }
            }
         }

         if (count > 0) {
            this.onChunkAddedForHandling(pos, placement);
         }
      }
   }

   protected void onChunkAddedForHandling(ChunkPos pos, SchematicPlacement placement) {
   }

   @Override
   protected boolean canProcessChunk(ChunkPos pos) {
      return this.schematicWorld.getChunkProvider().hasChunk(pos.x, pos.z) && !DataManager.getSchematicPlacementManager().hasPendingRebuildFor(pos)
         ? this.areSurroundingChunksLoaded(pos, this.clientWorld, 1)
         : false;
   }
}

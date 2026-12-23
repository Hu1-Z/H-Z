package fi.dy.masa.litematica.scheduler.tasks;

import com.google.common.collect.ArrayListMultimap;
import fi.dy.masa.litematica.render.infohud.InfoHud;
import fi.dy.masa.litematica.schematic.placement.SchematicPlacement;
import fi.dy.masa.litematica.util.SchematicPlacingUtils;
import fi.dy.masa.malilib.gui.Message.MessageType;
import fi.dy.masa.malilib.util.InfoUtils;
import fi.dy.masa.malilib.util.LayerRange;
import java.util.ArrayList;
import java.util.Collection;
import net.minecraft.Util;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.ChunkPos;

public class TaskPasteSchematicPerChunkDirect extends TaskPasteSchematicPerChunkBase {
   private final ArrayListMultimap<ChunkPos, SchematicPlacement> placementsPerChunk = ArrayListMultimap.create();

   public TaskPasteSchematicPerChunkDirect(Collection<SchematicPlacement> placements, LayerRange range, boolean changedBlocksOnly) {
      super(placements, range, changedBlocksOnly);
   }

   @Override
   public boolean canExecute() {
      return super.canExecute() && this.mc.hasSingleplayerServer() && this.world != null && !this.world.isClientSide;
   }

   @Override
   protected void onChunkAddedForHandling(ChunkPos pos, SchematicPlacement placement) {
      super.onChunkAddedForHandling(pos, placement);
      this.placementsPerChunk.put(pos, placement);
   }

   @Override
   public boolean execute() {
      if (this.ignoreBlocks && this.ignoreEntities) {
         return true;
      }

      MinecraftServer server = this.mc.getSingleplayerServer();
      long vanillaTickTime = server.getTickTimesNanos()[server.getTickCount() % 100];
      long timeStart = Util.getNanos();
      this.sortChunkList();

      for (int chunkIndex = 0; chunkIndex < this.pendingChunks.size(); chunkIndex++) {
         long currentTime = Util.getNanos();
         long elapsedTickTime = vanillaTickTime + (currentTime - timeStart);
         if (elapsedTickTime >= 60000000L) {
            break;
         }

         ChunkPos pos = this.pendingChunks.get(chunkIndex);
         if (this.canProcessChunk(pos) && this.processChunk(pos)) {
            this.pendingChunks.remove(chunkIndex);
            chunkIndex--;
         }
      }

      if (this.pendingChunks.isEmpty()) {
         this.finished = true;
         return true;
      } else {
         this.updateInfoHudLines();
         return false;
      }
   }

   @Override
   protected boolean processChunk(ChunkPos pos) {
      for (SchematicPlacement placement : new ArrayList(this.placementsPerChunk.get(pos))) {
         if (SchematicPlacingUtils.placeToWorldWithinChunk(this.world, pos, placement, this.replace, this.layerBehavior, false)) {
            this.placementsPerChunk.remove(pos, placement);
         }
      }

      return !this.placementsPerChunk.containsKey(pos);
   }

   @Override
   protected void onStop() {
      if (this.finished) {
         InfoUtils.showGuiOrActionBarMessage(MessageType.SUCCESS, "litematica.message.schematic_pasted", new Object[0]);
      } else {
         InfoUtils.showGuiOrActionBarMessage(MessageType.ERROR, "litematica.message.error.schematic_paste_failed", new Object[0]);
      }

      InfoHud.getInstance().removeInfoHudRenderer(this, false);
      super.onStop();
   }
}

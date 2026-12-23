package fi.dy.masa.litematica.scheduler.tasks;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.UnmodifiableIterator;
import fi.dy.masa.litematica.config.Configs;
import fi.dy.masa.litematica.data.DataManager;
import fi.dy.masa.litematica.render.infohud.InfoHud;
import fi.dy.masa.litematica.schematic.placement.SchematicPlacement;
import fi.dy.masa.litematica.util.PlacementDeletionMode;
import fi.dy.masa.litematica.util.PositionUtils;
import fi.dy.masa.malilib.gui.Message.MessageType;
import fi.dy.masa.malilib.util.InfoUtils;
import fi.dy.masa.malilib.util.IntBoundingBox;
import fi.dy.masa.malilib.util.LayerRange;
import java.util.Collection;
import java.util.function.Consumer;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class TaskDeleteBlocksByPlacement extends TaskProcessChunkMultiPhase {
   protected static final BlockState AIR = Blocks.AIR.defaultBlockState();
   protected final ImmutableList<SchematicPlacement> placements;
   protected final LayerRange layerRange;
   protected final PlacementDeletionMode mode;
   protected final String setBlockCommand;
   protected final String blockString;
   protected long blockCount;
   protected String useStrict;

   public TaskDeleteBlocksByPlacement(Collection<SchematicPlacement> placements, PlacementDeletionMode mode, LayerRange layerRange) {
      super("Delete Blocks");
      this.placements = ImmutableList.copyOf(placements);
      this.mode = mode;
      this.layerRange = layerRange;
      this.setBlockCommand = Configs.Generic.COMMAND_NAME_SETBLOCK.getStringValue();
      this.useStrict = "";
      this.blockString = BlockStateParser.serialize(Blocks.AIR.defaultBlockState());
      this.processBoxBlocksTask = this::sendQueuedCommands;
   }

   @Override
   public boolean canExecute() {
      return super.canExecute() && this.schematicWorld != null;
   }

   protected void onChunkAddedForHandling(ChunkPos pos, SchematicPlacement placement) {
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

   @Override
   public void init() {
      if (this.useWorldEdit && this.isInWorld()) {
         this.sendCommand("/perf neighbors off");
      }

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
   public boolean execute() {
      return this.executeMultiPhase();
   }

   @Override
   protected void onNextChunkFetched(ChunkPos pos) {
      if (this.isClientWorld) {
         this.queueCommandsForBoxesInChunk(pos);
      } else {
         this.directRemoveBoxesInChunk(pos);
      }
   }

   protected void queueCommandsForBoxesInChunk(ChunkPos pos) {
      for (IntBoundingBox box : this.getBoxesInChunk(pos)) {
         this.removeEntitiesByCommand(box);
         this.removeBlocksInBox(box, this.mode, this::removeBlockByCommand);
      }

      this.phase = TaskProcessChunkMultiPhase.TaskPhase.PROCESS_BOX_BLOCKS;
   }

   protected void directRemoveBoxesInChunk(ChunkPos pos) {
      for (IntBoundingBox box : this.getBoxesInChunk(pos)) {
         TaskFillArea.directRemoveEntities(box, this.world);
         this.removeBlocksInBox(box, this.mode, this::removeBlockDirect);
      }

      this.finishProcessingChunk(pos);
   }

   protected void removeBlocksInBox(IntBoundingBox box, PlacementDeletionMode mode, Consumer<BlockPos> removeFunc) {
      TaskDeleteBlocksByPlacement.BlockCheck check = this.getCheckFor(mode);
      MutableBlockPos posMutable = new MutableBlockPos();

      for (int y = box.maxY; y >= box.minY; y--) {
         for (int x = box.minX; x <= box.maxX; x++) {
            for (int z = box.minZ; z <= box.maxZ; z++) {
               posMutable.set(x, y, z);
               if (this.world.getBlockState(posMutable) != AIR && check.shouldDelete(posMutable, this.schematicWorld, this.world)) {
                  removeFunc.accept(posMutable);
                  this.removeBlockDirect(posMutable);
                  this.blockCount++;
               }
            }
         }
      }
   }

   protected void removeBlockDirect(BlockPos pos) {
      BlockEntity te = this.world.getBlockEntity(pos);
      if (te instanceof Container) {
         ((Container)te).clearContent();
         this.world.setBlock(pos, Blocks.BARRIER.defaultBlockState(), 50);
      }

      this.world.setBlock(pos, Blocks.AIR.defaultBlockState(), 50);
   }

   protected void removeEntitiesByCommand(IntBoundingBox box) {
      String killCmd = String.format(
         "kill @e[type=!player,x=%d,y=%d,z=%d,dx=%d,dy=%d,dz=%d]",
         box.minX,
         box.minY,
         box.minZ,
         box.maxX - box.minX + 1,
         box.maxY - box.minY + 1,
         box.maxZ - box.minZ + 1
      );
      this.queuedCommands.offer(killCmd);
   }

   protected void removeBlockByCommand(BlockPos pos) {
      if (this.useWorldEdit) {
         this.queuedCommands.offer(String.format("/pos1 %d,%d,%d", pos.getX(), pos.getY(), pos.getZ()));
         this.queuedCommands.offer(String.format("/pos2 %d,%d,%d", pos.getX(), pos.getY(), pos.getZ()));
         this.queuedCommands.offer("/set " + this.blockString);
      } else {
         String cmdName = this.setBlockCommand;
         String fillCommand = String.format("%s %d %d %d %s%s", cmdName, pos.getX(), pos.getY(), pos.getZ(), this.blockString, this.useStrict);
         this.queuedCommands.offer(fillCommand);
      }
   }

   protected TaskDeleteBlocksByPlacement.BlockCheck getCheckFor(PlacementDeletionMode mode) {
      switch (mode) {
         case MATCHING_BLOCK:
            return (pos, sw, w) -> {
               BlockState stateSchematic = sw.getBlockState(pos);
               return stateSchematic != AIR && stateSchematic == w.getBlockState(pos);
            };
         case NON_MATCHING_BLOCK:
            return (pos, sw, w) -> {
               BlockState stateSchematic = sw.getBlockState(pos);
               return stateSchematic != AIR && stateSchematic != w.getBlockState(pos);
            };
         case ANY_SCHEMATIC_BLOCK:
            return (pos, sw, w) -> sw.getBlockState(pos) != Blocks.AIR.defaultBlockState();
         case NO_SCHEMATIC_BLOCK:
            return (pos, sw, w) -> sw.getBlockState(pos) == Blocks.AIR.defaultBlockState();
         default:
            return (pos, sw, w) -> true;
      }
   }

   @Override
   protected boolean canProcessChunk(ChunkPos pos) {
      return !this.schematicWorld.getChunkProvider().hasChunk(pos.x, pos.z) ? false : this.areSurroundingChunksLoaded(pos, this.clientWorld, 1);
   }

   @Override
   protected void onStop() {
      if (this.finished) {
         InfoUtils.showGuiOrActionBarMessage(MessageType.SUCCESS, String.format("Deleted %d blocks", this.blockCount), new Object[0]);
      } else {
         InfoUtils.showGuiOrActionBarMessage(MessageType.ERROR, "Deletion task failed", new Object[0]);
      }

      this.sendTaskEndCommands();
      DataManager.removeChatListener(this.gameRuleListener);
      InfoHud.getInstance().removeInfoHudRenderer(this, false);
      super.onStop();
   }

   protected interface BlockCheck {
      boolean shouldDelete(BlockPos var1, Level var2, Level var3);
   }
}

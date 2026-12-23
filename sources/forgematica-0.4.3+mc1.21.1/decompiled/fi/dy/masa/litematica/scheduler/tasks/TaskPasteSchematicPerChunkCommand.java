package fi.dy.masa.litematica.scheduler.tasks;

import com.google.common.collect.Queues;
import fi.dy.masa.litematica.Litematica;
import fi.dy.masa.litematica.config.Configs;
import fi.dy.masa.litematica.data.DataManager;
import fi.dy.masa.litematica.render.infohud.InfoHud;
import fi.dy.masa.litematica.schematic.placement.SchematicPlacement;
import fi.dy.masa.litematica.util.EntityUtils;
import fi.dy.masa.litematica.util.PasteNbtBehavior;
import fi.dy.masa.litematica.util.ReplaceBehavior;
import fi.dy.masa.litematica.world.ChunkSchematic;
import fi.dy.masa.malilib.gui.Message.MessageType;
import fi.dy.masa.malilib.util.InfoUtils;
import fi.dy.masa.malilib.util.IntBoundingBox;
import fi.dy.masa.malilib.util.LayerRange;
import fi.dy.masa.malilib.util.PositionUtils;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.Queue;
import java.util.Set;
import java.util.function.Consumer;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public class TaskPasteSchematicPerChunkCommand extends TaskPasteSchematicPerChunkBase {
   protected final Queue<String> queuedCommands = Queues.newArrayDeque();
   protected final Long2LongOpenHashMap placedPositionTimestamps = new Long2LongOpenHashMap();
   protected final LongArrayList fillVolumes = new LongArrayList();
   protected final MutableBlockPos mutablePos = new MutableBlockPos();
   protected final PasteNbtBehavior nbtBehavior;
   protected final String cloneCommand;
   protected final String fillCommand;
   protected final String setBlockCommand;
   protected final String delayCommand;
   protected final String summonCommand;
   protected final int maxBoxVolume;
   protected final boolean useFillCommand;
   protected final boolean useWorldEdit;
   protected int[][][] workArr;
   protected int maxCommandLength = 255;
   protected int sentFillCommands;
   protected int sentSetblockCommands;
   protected String useStrict;

   public TaskPasteSchematicPerChunkCommand(Collection<SchematicPlacement> placements, LayerRange range, boolean changedBlocksOnly) {
      super(placements, range, changedBlocksOnly);
      this.maxCommandsPerTick = Configs.Generic.COMMAND_LIMIT.getIntegerValue();
      this.maxBoxVolume = Configs.Generic.COMMAND_FILL_MAX_VOLUME.getIntegerValue();
      this.cloneCommand = Configs.Generic.COMMAND_NAME_CLONE.getStringValue();
      this.fillCommand = Configs.Generic.COMMAND_NAME_FILL.getStringValue();
      this.setBlockCommand = Configs.Generic.COMMAND_NAME_SETBLOCK.getStringValue();
      this.summonCommand = Configs.Generic.COMMAND_NAME_SUMMON.getStringValue();
      this.delayCommand = "<TICK_DELAY>";
      this.useFillCommand = Configs.Generic.PASTE_USE_FILL_COMMAND.getBooleanValue();
      this.useWorldEdit = Configs.Generic.COMMAND_USE_WORLDEDIT.getBooleanValue();
      this.useStrict = "";
      this.nbtBehavior = (PasteNbtBehavior)Configs.Generic.PASTE_NBT_BEHAVIOR.getOptionListValue();
      if (this.useFillCommand) {
         this.processBoxBlocksTask = this::processBlocksInCurrentBoxUsingFill;
      } else {
         this.processBoxBlocksTask = this::processBlocksInCurrentBoxUsingSetBlockOnly;
      }

      this.processBoxEntitiesTask = this::processEntitiesInCurrentBox;
   }

   @Override
   public boolean execute() {
      return this.ignoreBlocks && this.ignoreEntities ? true : this.executeMultiPhase();
   }

   @Override
   public void init() {
      super.init();
      if (this.useWorldEdit && this.isInWorld()) {
         this.sendCommand("/perf neighbors off");
      }
   }

   @Override
   protected void onNextChunkFetched(ChunkPos pos) {
      this.startNextBox(pos);
   }

   @Override
   protected void onStartNextBox(IntBoundingBox box) {
      if (!this.ignoreBlocks) {
         this.prepareSettingBlocks(box);
      } else {
         this.prepareSummoningEntities(box);
      }
   }

   protected void prepareSettingBlocks(IntBoundingBox box) {
      if (this.useFillCommand) {
         this.generateFillVolumes(box);
      } else {
         this.positionIterator = BlockPos.betweenClosed(box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ).iterator();
      }

      this.phase = TaskProcessChunkMultiPhase.TaskPhase.PROCESS_BOX_BLOCKS;
   }

   protected void prepareSummoningEntities(IntBoundingBox box) {
      AABB bb = new AABB(box.minX, box.minY, box.minZ, box.maxX + 1, box.maxY + 1, box.maxZ + 1);
      this.entityIterator = this.schematicWorld.getEntities((Entity)null, bb, e -> true).iterator();
      this.phase = TaskProcessChunkMultiPhase.TaskPhase.PROCESS_BOX_ENTITIES;
   }

   @Override
   protected void sendQueuedCommands() {
      while (this.sentCommandsThisTick < this.maxCommandsPerTick && !this.queuedCommands.isEmpty()) {
         String command = this.queuedCommands.poll();
         if (command.equals(this.delayCommand)) {
            this.sentCommandsThisTick = this.maxCommandsPerTick;
         } else {
            this.sendCommand(command);
         }
      }
   }

   protected void processBlocksInCurrentBoxUsingSetBlockOnly() {
      ChunkPos chunkPos = this.currentChunkPos;
      if (chunkPos != null && this.positionIterator != null && this.mc.level != null) {
         ChunkSchematic schematicChunk = this.schematicWorld.getChunkProvider().getChunk(chunkPos.x, chunkPos.z);
         if (schematicChunk != null && this.currentBox != null) {
            ChunkAccess clientChunk = this.mc.level.getChunk(chunkPos.x, chunkPos.z);
            boolean ignoreLimit = Configs.Generic.PASTE_IGNORE_CMD_LIMIT.getBooleanValue();

            while (
               this.positionIterator.hasNext()
                  && this.queuedCommands.size() < this.maxCommandsPerTick
                  && (!ignoreLimit || this.sentCommandsThisTick < this.maxCommandsPerTick)
            ) {
               BlockPos pos = this.positionIterator.next();
               this.pasteBlock(pos, schematicChunk, clientChunk, ignoreLimit);
            }

            this.sendQueuedCommands();
            if (!this.positionIterator.hasNext() && this.queuedCommands.isEmpty()) {
               if (this.ignoreEntities) {
                  this.onFinishedProcessingBox(this.currentChunkPos, this.currentBox);
               } else {
                  this.prepareSummoningEntities(this.currentBox);
               }
            }
         }
      }
   }

   protected void processBlocksInCurrentBoxUsingFill() {
      ChunkPos chunkPos = this.currentChunkPos;
      int baseX = chunkPos.x << 4;
      int baseZ = chunkPos.z << 4;
      ChunkSchematic schematicChunk = this.schematicWorld.getChunkProvider().getChunk(chunkPos.x, chunkPos.z);
      ChunkAccess clientChunk = this.mc.level.getChunk(chunkPos.x, chunkPos.z);

      while (!this.fillVolumes.isEmpty() && this.queuedCommands.size() < this.maxCommandsPerTick) {
         int index = this.fillVolumes.size() - 1;
         long encodedValue = this.fillVolumes.removeLong(index);
         this.fillVolume(encodedValue, baseX, baseZ, schematicChunk, clientChunk);
      }

      this.sendQueuedCommands();
      if (this.fillVolumes.isEmpty() && this.queuedCommands.isEmpty()) {
         if (this.ignoreEntities) {
            this.onFinishedProcessingBox(this.currentChunkPos, this.currentBox);
         } else {
            this.prepareSummoningEntities(this.currentBox);
         }
      }
   }

   protected void processEntitiesInCurrentBox() {
      while (this.entityIterator.hasNext() && this.queuedCommands.size() < this.maxCommandsPerTick) {
         this.summonEntity(this.entityIterator.next());
      }

      this.sendQueuedCommands();
      if (!this.entityIterator.hasNext() && this.queuedCommands.isEmpty()) {
         this.onFinishedProcessingBox(this.currentChunkPos, this.currentBox);
      }
   }

   protected void pasteBlock(BlockPos pos, LevelChunk schematicChunk, ChunkAccess clientChunk, boolean ignoreLimit) {
      BlockState stateSchematic = schematicChunk.getBlockState(pos);
      BlockState stateClient = clientChunk.getBlockState(pos);
      if (this.shouldSetBlock(stateSchematic, stateClient)) {
         if (this.useSpecialPasting(stateSchematic)) {
            this.specialPasteBlock(pos, stateSchematic, this.schematicWorld, this.queuedCommands::offer);
            return;
         }

         PasteNbtBehavior nbtBehavior = this.nbtBehavior;
         BlockEntity be = schematicChunk.getBlockEntity(pos);
         if (be != null && nbtBehavior != PasteNbtBehavior.NONE && !this.useWorldEdit) {
            Consumer<String> commandHandler = ignoreLimit ? this::sendCommand : this.queuedCommands::offer;
            Level schematicWorld = schematicChunk.getLevel();
            if (nbtBehavior == PasteNbtBehavior.PLACE_MODIFY) {
               this.setDataViaDataModify(pos, stateSchematic, be, schematicWorld, this.mc.level, commandHandler);
            } else if (nbtBehavior == PasteNbtBehavior.PLACE_CLONE) {
               this.placeBlockViaClone(pos, stateSchematic, be, schematicWorld, this.mc.level, commandHandler);
            }
         } else {
            this.queueSetBlockCommand(pos.getX(), pos.getY(), pos.getZ(), stateSchematic);
         }
      }
   }

   protected boolean useSpecialPasting(BlockState state) {
      return !this.useWorldEdit && state.is(BlockTags.ALL_SIGNS);
   }

   protected boolean shouldSetBlock(BlockState stateSchematic, BlockState stateClient) {
      boolean matched = stateClient == stateSchematic;
      if (stateSchematic.hasBlockEntity() && Configs.Generic.PASTE_IGNORE_BE_ENTIRELY.getBooleanValue()) {
         return false;
      } else {
         return (!stateSchematic.isAir() || !stateClient.isAir()) && (!this.changedBlockOnly || !matched)
            ? (this.replace != ReplaceBehavior.NONE || stateClient.isAir()) && (this.replace != ReplaceBehavior.WITH_NON_AIR || !stateSchematic.isAir())
            : false;
      }
   }

   protected void summonEntity(Entity entity) {
      if (this.currentBox != null) {
         int x = entity.getBlockX();
         int y = entity.getBlockY();
         int z = entity.getBlockZ();
         if (x < this.currentBox.minX
            || x > this.currentBox.maxX
            || y < this.currentBox.minY
            || y > this.currentBox.maxY
            || z < this.currentBox.minZ
            || z > this.currentBox.maxZ) {
            return;
         }
      }

      String id = EntityUtils.getEntityId(entity);
      if (id != null) {
         String command = String.format(Locale.ROOT, "%s %s %f %f %f", this.summonCommand, id, entity.getX(), entity.getY(), entity.getZ());
         if (entity instanceof ItemFrame itemFrame) {
            this.handleSummonItemFrame(itemFrame, command, entity.getX(), entity.getY(), entity.getZ());
         } else {
            this.queuedCommands.offer(command);
         }
      }
   }

   protected void handleSummonItemFrame(ItemFrame itemFrame, String baseSummonCmd, double x, double y, double z) {
      ItemStack stack = itemFrame.getItem();
      int facingId = itemFrame.getNearestViewDirection().get3DDataValue();
      String facingTag = String.format("{Facing:%db}", facingId);
      if (stack.isEmpty()) {
         this.queuedCommands.offer(baseSummonCmd + " " + facingTag);
      } else {
         CompoundTag itemNbt = (CompoundTag)ItemStack.CODEC
            .encodeStart(this.schematicWorld.registryAccess().createSerializationContext(NbtOps.INSTANCE), stack)
            .getPartialOrThrow();
         String fullNbtStr = String.format("{Facing:%db,Item:%s}", facingId, itemNbt.toString());
         String fullCmd = baseSummonCmd + " " + fullNbtStr;
         if (fullCmd.length() <= this.maxCommandLength) {
            this.queuedCommands.offer(fullCmd);
         } else {
            String itemId = itemNbt.getString("id");
            CompoundTag visualItemNbt = new CompoundTag();
            if (!itemId.isEmpty()) {
               visualItemNbt.putString("id", itemId);
            }

            String visualCmd = baseSummonCmd + " " + (itemId.isEmpty() ? facingTag : String.format("{Facing:%db,Item:%s}", facingId, visualItemNbt.toString()));
            if (!itemId.isEmpty() && itemNbt.contains("components")) {
               CompoundTag components = itemNbt.getCompound("components");
               CompoundTag visualComponents = new CompoundTag();
               boolean hasComponents = false;
               if (components.contains("minecraft:custom_name")) {
                  visualComponents.put("minecraft:custom_name", components.get("minecraft:custom_name"));
                  visualItemNbt.put("components", visualComponents);
                  String testCmd = baseSummonCmd + " " + String.format("{Facing:%db,Item:%s}", facingId, visualItemNbt.toString());
                  if (testCmd.length() <= this.maxCommandLength) {
                     visualCmd = testCmd;
                     hasComponents = true;
                  } else {
                     visualComponents.remove("minecraft:custom_name");
                  }
               }

               if (components.contains("minecraft:dyed_color")) {
                  visualComponents.put("minecraft:dyed_color", components.get("minecraft:dyed_color"));
                  visualItemNbt.put("components", visualComponents);
                  String testCmd = baseSummonCmd + " " + String.format("{Facing:%db,Item:%s}", facingId, visualItemNbt.toString());
                  if (testCmd.length() <= this.maxCommandLength) {
                     visualCmd = testCmd;
                     hasComponents = true;
                  } else {
                     visualComponents.remove("minecraft:dyed_color");
                  }
               }

               if (!hasComponents) {
                  visualItemNbt.remove("components");
               }
            }

            if (!itemId.isEmpty()) {
               String.format("{Facing:%db,Item:%s}", facingId, visualItemNbt.toString());
            }

            String dataModifyCmd = String.format(
               Locale.ROOT, "data modify entity @e[type=item_frame,x=%f,y=%f,z=%f,distance=..0.1,limit=1] Item set value %s", x, y, z, itemNbt
            );
            if (!itemId.isEmpty() && dataModifyCmd.length() <= this.maxCommandLength) {
               this.queuedCommands.offer(visualCmd);
               this.queuedCommands.offer(this.delayCommand);
               this.queuedCommands.offer(dataModifyCmd);
            } else {
               Litematica.LOGGER.error("handleSummonItemFrame: Split command failed. NBT too large for command; using a fallback (visual only) item!");
               this.queuedCommands.offer(visualCmd);
            }
         }
      }
   }

   protected void queueSetBlockCommand(int x, int y, int z, BlockState state) {
      this.queueSetBlockCommand(x, y, z, state, this.queuedCommands::offer);
   }

   protected void queueSetBlockCommand(int x, int y, int z, BlockState state, Consumer<String> commandHandler) {
      String blockString = BlockStateParser.serialize(state);
      if (this.useWorldEdit) {
         commandHandler.accept(String.format("/pos1 %d,%d,%d", x, y, z));
         commandHandler.accept(String.format("/pos2 %d,%d,%d", x, y, z));
         commandHandler.accept("/set " + blockString);
      } else {
         String cmdName = this.setBlockCommand;
         String cmd = String.format("%s %d %d %d %s%s", cmdName, x, y, z, blockString, this.useStrict);
         commandHandler.accept(cmd);
      }

      this.sentSetblockCommands++;
   }

   protected void pasteVolume(int x1, int y1, int z1, int x2, int y2, int z2, BlockState state) {
      int minX = Math.min(x1, x2);
      int minY = Math.min(y1, y2);
      int minZ = Math.min(z1, z2);
      int maxX = Math.max(x1, x2);
      int maxY = Math.max(y1, y2);
      int maxZ = Math.max(z1, z2);
      int singleLayerVolume = (maxX - minX + 1) * (maxZ - minZ + 1);
      int totalVolume = singleLayerVolume * (maxY - minY + 1);
      if (totalVolume > this.maxBoxVolume && !this.useWorldEdit) {
         int singleBoxHeight = this.maxBoxVolume / singleLayerVolume;
         if (singleBoxHeight < 1) {
            InfoUtils.showGuiOrInGameMessage(MessageType.ERROR, "Error: Calculated single box height was less than 1 block", new Object[0]);
            return;
         }

         for (int y = minY; y <= maxY; y += singleBoxHeight) {
            int boxMaxY = Math.min(y + singleBoxHeight - 1, maxY);
            this.queueFillCommandForBox(minX, y, minZ, maxX, boxMaxY, maxZ, state);
         }
      } else {
         this.queueFillCommandForBox(minX, minY, minZ, maxX, maxY, maxZ, state);
      }
   }

   protected void queueFillCommandForBox(int minX, int minY, int minZ, int maxX, int maxY, int maxZ, BlockState state) {
      String blockString = BlockStateParser.serialize(state);
      if (this.useWorldEdit) {
         this.queuedCommands.offer(String.format("/pos1 %d,%d,%d", minX, minY, minZ));
         this.queuedCommands.offer(String.format("/pos2 %d,%d,%d", maxX, maxY, maxZ));
         this.queuedCommands.offer("/set " + blockString);
      } else {
         String cmdName = this.fillCommand;
         String fillCommand = String.format("%s %d %d %d %d %d %d %s", cmdName, minX, minY, minZ, maxX, maxY, maxZ, blockString);
         if (this.replace == ReplaceBehavior.NONE || this.replace == ReplaceBehavior.WITH_NON_AIR && state.isAir()) {
            fillCommand = fillCommand + " replace air";
         }

         fillCommand = fillCommand + this.useStrict;
         this.queuedCommands.offer(fillCommand);
      }

      this.sentFillCommands++;
   }

   protected void setDataViaDataModify(
      BlockPos pos, BlockState state, BlockEntity be, Level schematicWorld, ClientLevel clientWorld, Consumer<String> commandHandler
   ) {
      BlockPos placementPos = this.placeNbtPickedBlock(pos, state, be, schematicWorld, clientWorld);
      if (placementPos != null) {
         this.queueSetBlockCommand(pos.getX(), pos.getY(), pos.getZ(), state, commandHandler);

         try {
            Set<String> keys = new HashSet<>(be.saveWithoutMetadata(clientWorld.registryAccess()).getAllKeys());
            keys.remove("id");
            keys.remove("x");
            keys.remove("y");
            keys.remove("z");

            for (String key : keys) {
               String command = String.format(
                  "data modify block %d %d %d %s set from block %d %d %d %s",
                  pos.getX(),
                  pos.getY(),
                  pos.getZ(),
                  key,
                  placementPos.getX(),
                  placementPos.getY(),
                  placementPos.getZ(),
                  key
               );
               commandHandler.accept(this.delayCommand);
               commandHandler.accept(command);
            }
         } catch (Exception var12) {
         }

         String cmdName = this.setBlockCommand;
         String command = String.format("%s %d %d %d air%s", cmdName, placementPos.getX(), placementPos.getY(), placementPos.getZ(), this.useStrict);
         commandHandler.accept(command);
      }
   }

   protected void specialPasteBlock(BlockPos pos, BlockState state, Level schematicWorld, Consumer<String> commandHandler) {
      if (state.is(BlockTags.ALL_SIGNS)) {
         this.specialPasteSignBlock(pos, state, schematicWorld, commandHandler);
      }
   }

   protected void specialPasteSignBlock(BlockPos pos, BlockState state, Level schematicWorld, Consumer<String> commandHandler) {
      BlockEntity be = schematicWorld.getBlockEntity(pos);
      String blockString = BlockStateParser.serialize(state);
      if (be instanceof SignBlockEntity signBe) {
         CompoundTag tag = be.saveWithoutMetadata(schematicWorld.registryAccess());
         if (tag != null) {
            if (!signBe.getFrontText().hasMessage(this.mc.player)) {
               tag.remove("front_text");
            } else {
               CompoundTag frontText = tag.getCompound("front_text");
               if (!signBe.getFrontText().hasGlowingText()) {
                  frontText.remove("has_glowing_text");
               }

               if (signBe.getFrontText().getColor() == DyeColor.BLACK) {
                  frontText.remove("color");
               }

               tag.put("front_text", frontText);
            }

            if (!signBe.getBackText().hasMessage(this.mc.player)) {
               tag.remove("back_text");
            } else {
               CompoundTag backText = tag.getCompound("back_text");
               if (!signBe.getBackText().hasGlowingText()) {
                  backText.remove("has_glowing_text");
               }

               if (signBe.getBackText().getColor() == DyeColor.BLACK) {
                  backText.remove("color");
               }

               tag.put("back_text", backText);
            }

            if (!signBe.isWaxed()) {
               tag.remove("is_waxed");
            }

            tag.remove("components");
            String cmd = String.format(
               "%s %d %d %d %s%s%s", this.setBlockCommand, pos.getX(), pos.getY(), pos.getZ(), blockString, tag.toString(), this.useStrict
            );
            if (cmd.length() <= this.maxCommandLength) {
               commandHandler.accept(cmd);
               this.sentSetblockCommands++;
               return;
            }

            CompoundTag baseTag = new CompoundTag();
            if (tag.contains("is_waxed")) {
               baseTag.put("is_waxed", tag.get("is_waxed"));
            }

            String baseCmd = String.format(
               "%s %d %d %d %s%s%s", this.setBlockCommand, pos.getX(), pos.getY(), pos.getZ(), blockString, baseTag.toString(), this.useStrict
            );
            String frontCmd = null;
            if (tag.contains("front_text")) {
               frontCmd = String.format(
                  "data modify block %d %d %d front_text set value %s", pos.getX(), pos.getY(), pos.getZ(), tag.get("front_text").toString()
               );
            }

            String backCmd = null;
            if (tag.contains("back_text")) {
               backCmd = String.format("data modify block %d %d %d back_text set value %s", pos.getX(), pos.getY(), pos.getZ(), tag.get("back_text").toString());
            }

            boolean safeLength = true;
            if (frontCmd != null && frontCmd.length() > this.maxCommandLength) {
               safeLength = false;
            }

            if (backCmd != null && backCmd.length() > this.maxCommandLength) {
               safeLength = false;
            }

            if (safeLength) {
               commandHandler.accept(baseCmd);
               if (frontCmd != null) {
                  commandHandler.accept(this.delayCommand);
                  commandHandler.accept(frontCmd);
               }

               if (backCmd != null) {
                  commandHandler.accept(this.delayCommand);
                  commandHandler.accept(backCmd);
               }

               this.sentSetblockCommands++;
               return;
            }

            this.setDataViaDataModify(pos, state, be, schematicWorld, this.mc.level, commandHandler);
            return;
         }
      }

      String cmd = String.format("%s %d %d %d %s%s", this.setBlockCommand, pos.getX(), pos.getY(), pos.getZ(), blockString, this.useStrict);
      commandHandler.accept(cmd);
      this.sentSetblockCommands++;
   }

   protected void placeBlockViaClone(
      BlockPos pos, BlockState state, BlockEntity be, Level schematicWorld, ClientLevel clientWorld, Consumer<String> commandHandler
   ) {
      BlockPos placementPos = this.placeNbtPickedBlock(pos, state, be, schematicWorld, clientWorld);
      if (placementPos != null) {
         String command = String.format(
            "%s %d %d %d %d %d %d %d %d %d%s",
            this.cloneCommand,
            placementPos.getX(),
            placementPos.getY(),
            placementPos.getZ(),
            placementPos.getX(),
            placementPos.getY(),
            placementPos.getZ(),
            pos.getX(),
            pos.getY(),
            pos.getZ(),
            this.useStrict
         );
         commandHandler.accept(command);
         String cmdName = this.setBlockCommand;
         command = String.format("%s %d %d %d air%s", cmdName, placementPos.getX(), placementPos.getY(), placementPos.getZ(), this.useStrict);
         commandHandler.accept(command);
      }
   }

   @Nullable
   protected BlockPos placeNbtPickedBlock(BlockPos pos, BlockState state, BlockEntity be, @Nonnull Level schematicWorld, @Nonnull ClientLevel clientWorld) {
      double reach = this.mc.player.blockInteractionRange();
      BlockPos placementPos = this.findEmptyNearbyPosition(clientWorld, this.mc.player.position(), 4, reach);
      if (placementPos != null && preparePickedStack(pos, state, be, schematicWorld, this.mc, clientWorld.registryAccess())) {
         Vec3 posVec = new Vec3(placementPos.getX() + 0.5, placementPos.getY() + 0.5, placementPos.getZ() + 0.5);
         BlockHitResult hitResult = new BlockHitResult(posVec, Direction.UP, placementPos, true);
         this.mc.gameMode.useItemOn(this.mc.player, InteractionHand.OFF_HAND, hitResult);
         this.placedPositionTimestamps.put(placementPos.asLong(), System.nanoTime());
         this.mc.player.getInventory().setItem(40, ItemStack.EMPTY);
         return placementPos;
      } else {
         return null;
      }
   }

   protected void fillVolume(long encodedValue, int baseX, int baseZ, ChunkSchematic schematicChunk, ChunkAccess clientChunk) {
      int startPos = (int)encodedValue;
      int packedOffset = getPackedSize(encodedValue);
      int startX = unpackX(startPos) + baseX;
      int startY = unpackY(startPos);
      int startZ = unpackZ(startPos) + baseZ;
      int endOffsetX = unpackX(packedOffset);
      int endOffsetY = unpackY(packedOffset);
      int endOffsetZ = unpackZ(packedOffset);
      this.mutablePos.set(startX, startY, startZ);
      if (endOffsetX <= 0 && endOffsetY <= 0 && endOffsetZ <= 0 && !Configs.Generic.PASTE_ALWAYS_USE_FILL.getBooleanValue()) {
         this.pasteBlock(this.mutablePos, schematicChunk, clientChunk, false);
      } else {
         int endX = startX + endOffsetX;
         int endY = startY + endOffsetY;
         int endZ = startZ + endOffsetZ;
         BlockState state = schematicChunk.getBlockState(this.mutablePos);
         this.pasteVolume(startX, startY, startZ, endX, endY, endZ, state);
      }
   }

   protected void generateFillVolumes(IntBoundingBox box) {
      ChunkSchematic chunk = this.schematicWorld.getChunkProvider().getChunk(box.minX >> 4, box.minZ >> 4);
      boolean ignoreBeFromFill = Configs.Generic.PASTE_IGNORE_BE_IN_FILL.getBooleanValue()
         && Configs.Generic.PASTE_NBT_BEHAVIOR.getOptionListValue() != PasteNbtBehavior.NONE;
      this.fillVolumes.clear();
      if (this.workArr == null) {
         int height = this.world.getHeight();
         this.workArr = new int[16][height][16];
      }

      this.generateStrips(this.workArr, Direction.EAST, box, chunk, ignoreBeFromFill);
      this.combineStripsToLayers(this.workArr, Direction.EAST, Direction.SOUTH, Direction.UP, box, chunk, this.fillVolumes, ignoreBeFromFill);
      Collections.reverse(this.fillVolumes);
   }

   protected int getBlockStripLength(MutableBlockPos pos, Direction direction, int maxLength, BlockState firstState, ChunkAccess chunk) {
      int length;
      for (length = 1; length < maxLength; length++) {
         pos.move(direction);
         BlockState state = chunk.getBlockState(pos);
         if (state != firstState) {
            break;
         }
      }

      return length;
   }

   protected void generateStrips(int[][][] workArr, Direction stripDirection, IntBoundingBox box, ChunkSchematic chunk, boolean ignoreBeFromFill) {
      boolean ignoreBeEntirely = Configs.Generic.PASTE_IGNORE_BE_ENTIRELY.getBooleanValue();
      MutableBlockPos mutablePos = this.mutablePos;
      ReplaceBehavior replace = this.replace;
      int startX = box.minX & 15;
      int startZ = box.minZ & 15;
      int endX = box.maxX & 15;
      int endZ = box.maxZ & 15;
      int worldMinY = chunk.getMinBuildHeight();

      for (int y = box.minY; y <= box.maxY; y++) {
         for (int z = startZ; z <= endZ; z++) {
            for (int x = startX; x <= endX; x++) {
               mutablePos.set(x, y, z);
               BlockState state = chunk.getBlockState(mutablePos);
               if (!state.isAir() || replace == ReplaceBehavior.ALL) {
                  if (state.hasBlockEntity()) {
                     if (ignoreBeFromFill) {
                        workArr[x][y - worldMinY][z] = 1;
                        continue;
                     }

                     if (ignoreBeEntirely) {
                        continue;
                     }
                  }

                  int length = this.getBlockStripLength(mutablePos, stripDirection, endX - x + 1, state, chunk);
                  workArr[x][y - worldMinY][z] = length;
                  x += length - 1;
               }
            }
         }
      }
   }

   protected void combineStripsToLayers(
      int[][][] workArr,
      Direction stripDirection,
      Direction stripCombineDirection,
      Direction layerCombineDirection,
      IntBoundingBox box,
      ChunkSchematic chunk,
      LongArrayList volumesOut,
      boolean ignoreBe
   ) {
      MutableBlockPos mutablePos = this.mutablePos;
      int sdOffX = stripDirection.getStepX();
      int sdOffY = stripDirection.getStepY();
      int sdOffZ = stripDirection.getStepZ();
      int scOffX = stripCombineDirection.getStepX();
      int scOffY = stripCombineDirection.getStepY();
      int scOffZ = stripCombineDirection.getStepZ();
      int lcOffX = layerCombineDirection.getStepX();
      int lcOffY = layerCombineDirection.getStepY();
      int lcOffZ = layerCombineDirection.getStepZ();
      int startX = box.minX & 15;
      int startZ = box.minZ & 15;
      int endX = box.maxX & 15;
      int endZ = box.maxZ & 15;
      int worldMinY = chunk.getMinBuildHeight();

      for (int y = box.minY; y <= box.maxY; y++) {
         for (int x = startX; x <= endX; x++) {
            for (int z = startZ; z <= endZ; z++) {
               int length = workArr[x][y - worldMinY][z];
               if (length > 0) {
                  int nextX = x + scOffX;
                  int nextY = y + scOffY;
                  int nextZ = z + scOffZ;
                  int stripCount = 1;
                  mutablePos.set(x, y, z);
                  BlockState state = chunk.getBlockState(mutablePos);
                  if (!ignoreBe || !state.hasBlockEntity()) {
                     while (
                        nextX <= 15
                           && nextY <= box.maxY
                           && nextZ <= 15
                           && workArr[nextX][nextY - worldMinY][nextZ] == length
                           && chunk.getBlockState(mutablePos.set(nextX, nextY, nextZ)) == state
                     ) {
                        stripCount++;
                        workArr[nextX][nextY - worldMinY][nextZ] = 0;
                        nextX += scOffX;
                        nextY += scOffY;
                        nextZ += scOffZ;
                     }
                  }

                  int packedX = sdOffX * length + scOffX * stripCount;
                  int packedY = sdOffY * length + scOffY * stripCount;
                  int packedZ = sdOffZ * length + scOffZ * stripCount;
                  int packedSize = packCoordinate5bit(packedX, packedY, packedZ);
                  workArr[x][y - worldMinY][z] = packedSize;
                  if (stripCount > 1) {
                     int extraStrips = stripCount - 1;
                     x += scOffX * extraStrips;
                     y += scOffY * extraStrips;
                     z += scOffZ * extraStrips;
                  }
               }
            }
         }
      }

      for (int x = startX; x <= endX; x++) {
         for (int z = startZ; z <= endZ; z++) {
            for (int y = box.minY; y <= box.maxY; y++) {
               int packedSize = workArr[x][y - worldMinY][z];
               if (packedSize != 0) {
                  int nextX = x + lcOffX;
                  int nextY = y + lcOffY;
                  int nextZ = z + lcOffZ;
                  int layerCount = 1;
                  mutablePos.set(x, y, z);
                  BlockState state = chunk.getBlockState(mutablePos);
                  if (!ignoreBe || !state.hasBlockEntity()) {
                     while (
                        nextX <= 15
                           && nextY <= box.maxY
                           && nextZ <= 15
                           && workArr[nextX][nextY - worldMinY][nextZ] == packedSize
                           && chunk.getBlockState(mutablePos.set(nextX, nextY, nextZ)) == state
                     ) {
                        layerCount++;
                        workArr[nextX][nextY - worldMinY][nextZ] = 0;
                        nextX += lcOffX;
                        nextY += lcOffY;
                        nextZ += lcOffZ;
                     }
                  }

                  int volumeEndOffsetX = lcOffX * layerCount + unpackX5bit(packedSize) - 1;
                  int volumeEndOffsetY = lcOffY * layerCount + unpackY5bit(packedSize) - 1;
                  int volumeEndOffsetZ = lcOffZ * layerCount + unpackZ5bit(packedSize) - 1;
                  int packedVolumeEndOffset = packCoordinate(volumeEndOffsetX, volumeEndOffsetY, volumeEndOffsetZ);
                  long encodedValue = (long)packedVolumeEndOffset << 32 | packCoordinate(x, y, z) & 4294967295L;
                  volumesOut.add(encodedValue);
                  workArr[x][y - worldMinY][z] = 0;
                  if (layerCount > 1) {
                     int extraLayers = layerCount - 1;
                     x += lcOffX * extraLayers;
                     y += lcOffY * extraLayers;
                     z += lcOffZ * extraLayers;
                  }
               }
            }
         }
      }
   }

   @Override
   protected void onStop() {
      if (this.finished) {
         if (this.printCompletionMessage) {
            if (this.useWorldEdit) {
               InfoUtils.showGuiOrActionBarMessage(
                  MessageType.INFO, "litematica.message.schematic_pasted_using_world_edit", new Object[]{this.sentSetblockCommands + this.sentFillCommands}
               );
            } else if (this.useFillCommand) {
               InfoUtils.showGuiOrActionBarMessage(
                  MessageType.INFO,
                  "litematica.message.schematic_pasted_using_fill_and_setblock",
                  new Object[]{this.sentFillCommands, this.sentSetblockCommands}
               );
            } else {
               InfoUtils.showGuiOrActionBarMessage(
                  MessageType.INFO, "litematica.message.schematic_pasted_using_setblock", new Object[]{this.sentSetblockCommands}
               );
            }
         }
      } else {
         InfoUtils.showGuiOrActionBarMessage(MessageType.ERROR, "litematica.message.error.schematic_paste_failed", new Object[0]);
      }

      this.sendTaskEndCommands();
      DataManager.removeChatListener(this.gameRuleListener);
      InfoHud.getInstance().removeInfoHudRenderer(this, false);
      super.onStop();
   }

   protected static int unpackX(int value) {
      return value & 15;
   }

   protected static int unpackY(int value) {
      return value >> 8;
   }

   protected static int unpackZ(int value) {
      return value >> 4 & 15;
   }

   protected static int packCoordinate(int x, int y, int z) {
      return y << 8 | (z & 15) << 4 | x & 15;
   }

   protected static int unpackX5bit(int value) {
      return value & 31;
   }

   protected static int unpackY5bit(int value) {
      return value >> 10;
   }

   protected static int unpackZ5bit(int value) {
      return value >> 5 & 31;
   }

   protected static int packCoordinate5bit(int x, int y, int z) {
      return y << 10 | (z & 31) << 5 | x & 31;
   }

   protected static int getPackedSize(long fullPackedValue) {
      return (int)(fullPackedValue >> 32);
   }

   @Nullable
   public BlockPos findEmptyNearbyPosition(Level world, Vec3 centerPos, int radius, double reachDistance) {
      MutableBlockPos pos = new MutableBlockPos();
      MutableBlockPos sidePos = new MutableBlockPos();
      long currentTime = System.nanoTime();
      long timeout = 2000000000L;
      double squaredReach = reachDistance * reachDistance;
      int radiusY = Math.min(radius, 2);

      for (double y = centerPos.y() - radiusY; y <= centerPos.y() + radiusY; y++) {
         for (double z = centerPos.z() - radius; z <= centerPos.z() + radius; z++) {
            for (double x = centerPos.x() - radius; x <= centerPos.x() + radius; x++) {
               if (!(centerPos.distanceToSqr(x, y, z) > squaredReach)
                  && (
                     Mth.floor(Mth.abs((float)(centerPos.x() - x))) >= 2
                        || Mth.floor(Mth.abs((float)(centerPos.z() - z))) >= 2
                        || !(y >= centerPos.y() - 2.0)
                        || !(y <= centerPos.y() + 2.0)
                  )) {
                  pos.set(x, y, z);
                  long posLong = pos.asLong();
                  if ((!this.placedPositionTimestamps.containsKey(posLong) || currentTime - this.placedPositionTimestamps.get(posLong) >= timeout)
                     && isPositionAndSidesEmpty(world, pos, sidePos)) {
                     return pos.immutable();
                  }
               }
            }
         }
      }

      return null;
   }

   public static boolean isPositionAndSidesEmpty(Level world, BlockPos centerPos, MutableBlockPos pos) {
      if (!world.isEmptyBlock(centerPos)) {
         return false;
      }

      for (Direction side : PositionUtils.ALL_DIRECTIONS) {
         if (!world.isEmptyBlock(pos.setWithOffset(centerPos, side))) {
            return false;
         }
      }

      return true;
   }

   protected static boolean preparePickedStack(
      BlockPos pos, BlockState state, BlockEntity be, Level world, Minecraft mc, @Nonnull RegistryAccess registryManager
   ) {
      if (mc.player != null && mc.gameMode != null) {
         ItemStack stack = state.getBlock().getCloneItemStack(world, pos, state);
         if (!stack.isEmpty()) {
            be.saveToItem(stack, registryManager);
            mc.player.getInventory().offhand.set(0, stack);
            mc.gameMode.handleCreativeModeItemAdd(stack, 45);
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }
}

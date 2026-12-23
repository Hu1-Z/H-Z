package com.moulberry.axiom.clipboard;

import com.moulberry.axiom.AxiomClient;
import com.moulberry.axiom.RayCaster;
import com.moulberry.axiom.ServerConfig;
import com.moulberry.axiom.UserAction;
import com.moulberry.axiom.collections.Position2ObjectMap;
import com.moulberry.axiom.collections.Position2dSet;
import com.moulberry.axiom.collections.PositionSet;
import com.moulberry.axiom.editor.EditorUI;
import com.moulberry.axiom.editor.EditorWindowType;
import com.moulberry.axiom.gizmo.Gizmo;
import com.moulberry.axiom.hooks.ScreenRenderHook;
import com.moulberry.axiom.mask.MaskContext;
import com.moulberry.axiom.mask.MaskElement;
import com.moulberry.axiom.mask.MaskManager;
import com.moulberry.axiom.packets.AxiomServerboundManipulateEntity;
import com.moulberry.axiom.packets.AxiomServerboundSpawnEntity;
import com.moulberry.axiom.render.AxiomWorldRenderContext;
import com.moulberry.axiom.render.ChunkRenderOverrider;
import com.moulberry.axiom.render.regions.ChunkedBlockRegion;
import com.moulberry.axiom.render.renderable.BoundingBoxStyle;
import com.moulberry.axiom.render.renderable.RenderableBoundingBox;
import com.moulberry.axiom.restrictions.AxiomPermission;
import com.moulberry.axiom.scaling.RotSprite;
import com.moulberry.axiom.scaling.Scale3x;
import com.moulberry.axiom.tools.Tool;
import com.moulberry.axiom.tools.ToolManager;
import com.moulberry.axiom.utils.BlockVoxelShapeUtils;
import com.moulberry.axiom.utils.BooleanWrapper;
import com.moulberry.axiom.utils.ChatUtils;
import com.moulberry.axiom.utils.EntityDataUtils;
import com.moulberry.axiom.utils.IntMatrix;
import com.moulberry.axiom.utils.PositionUtils;
import com.moulberry.axiom.world_modification.BlockBuffer;
import com.moulberry.axiom.world_modification.ClientBlockEntitySerializer;
import com.moulberry.axiom.world_modification.CompressedBlockEntity;
import com.moulberry.axiom.world_modification.Dispatcher;
import com.moulberry.axiom.world_modification.HistoryEntry;
import com.moulberry.axiom.world_modification.undo.AdditionalUndoOperation;
import com.moulberry.axiom.world_modification.undo.DeleteEntityAdditionalUndoOperation;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap.Entry;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.shorts.Short2ObjectMap;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.class_124;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_243;
import net.minecraft.class_2487;
import net.minecraft.class_2561;
import net.minecraft.class_2586;
import net.minecraft.class_265;
import net.minecraft.class_2680;
import net.minecraft.class_2682;
import net.minecraft.class_2806;
import net.minecraft.class_2818;
import net.minecraft.class_2826;
import net.minecraft.class_2841;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_638;
import net.minecraft.class_2338.class_2339;
import net.minecraft.class_2350.class_2351;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public enum Placement {
   INSTANCE;

   private static final int CUTOUT_LIMIT = 65536;
   private RenderableBoundingBox renderableBoundingBox = new RenderableBoundingBox();
   private ChunkedBlockRegion blockRegion;
   private ChunkedBlockRegion scaled3xBlockRegion;
   private Matrix4f partialRotationMatrix;
   private Long2ObjectMap<CompressedBlockEntity> blockEntities = null;
   public List<class_2487> entities = null;
   private IntMatrix entityRotationMatrix = null;
   public boolean containsAir = false;
   private class_2338 lastTargetPosition;
   private Gizmo gizmo;
   private PositionSet cutoutPositionSet = null;
   private String placementDescription = null;
   private final AtomicInteger placementId = new AtomicInteger();
   public boolean keepExisting = false;
   private boolean lastKeepExisting = false;
   public boolean prioritizeFullBlocks = false;
   private boolean lastPrioritizeFullBlocks = false;
   public boolean pasteAir = true;
   private boolean lastPasteAir = true;
   public boolean pasteEntities = true;
   public boolean unlockRotation = false;
   public boolean applyToolMask = false;
   public boolean reposition = true;
   private boolean hasAppliedCutout = false;
   public int pasteModifiers = HistoryEntry.MODIFIER_PASTE;
   private boolean acquiredChunkRenderOverrider = false;

   public void replacePlacement(ChunkedBlockRegion blockRegion) {
      this.replacePlacement(blockRegion, this.placementDescription);
   }

   public void replacePlacement(ChunkedBlockRegion blockRegion, String placementDescription) {
      if (this.isPlacing() && !blockRegion.isEmpty()) {
         if (ToolManager.isToolActive()) {
            ToolManager.getCurrentTool().reset();
            ToolManager.setToolSelected(false);
         }

         if (this.gizmo != null) {
            this.gizmo.enableRotation = true;
         }

         this.placementDescription = placementDescription;
         this.blockRegion = blockRegion;
         this.scaled3xBlockRegion = null;
         this.partialRotationMatrix = null;
         this.blockEntities = null;
         this.entities = null;
         this.entityRotationMatrix = null;
         this.containsAir = false;
         this.cutoutPositionSet = null;
         this.reposition = true;
         this.pasteModifiers = HistoryEntry.MODIFIER_PASTE;
         this.updateCutout();
      }
   }

   public int startPlacement(
      class_2338 target,
      ChunkedBlockRegion blockRegion,
      Long2ObjectMap<CompressedBlockEntity> blockEntities,
      List<class_2487> entities,
      boolean containsAir,
      String placementDescription
   ) {
      if (this.isPlacing()) {
         this.stopPlacement();
      }

      if (ToolManager.isToolActive()) {
         ToolManager.getCurrentTool().reset();
         ToolManager.setToolSelected(false);
      }

      if (!AxiomClient.hasPermission(AxiomPermission.BUILD_SECTION)) {
         ChatUtils.error("Server hasn't given you permission to place blocks with Axiom");
         return this.placementId.incrementAndGet();
      } else {
         this.lastTargetPosition = target;
         this.placementDescription = placementDescription;
         this.gizmo = new Gizmo(target);
         this.gizmo.enableRotation = true;
         this.blockRegion = blockRegion;
         this.scaled3xBlockRegion = null;
         this.partialRotationMatrix = null;
         this.blockEntities = blockEntities;
         this.entities = entities != null && !entities.isEmpty() ? entities : null;
         this.entityRotationMatrix = new IntMatrix();
         this.containsAir = containsAir;
         this.cutoutPositionSet = null;
         this.updateCutout();
         this.reposition = true;
         this.pasteModifiers = HistoryEntry.MODIFIER_PASTE;
         return this.placementId.incrementAndGet();
      }
   }

   public void startPlacement(class_2338 target, BlockBuffer blockBuffer, String placementDescription) {
      ChunkedBlockRegion blockRegion = new ChunkedBlockRegion();
      Long2ObjectMap<CompressedBlockEntity> blockEntities = new Long2ObjectOpenHashMap();
      boolean containsAir = false;
      ObjectIterator var7 = blockBuffer.entrySet().iterator();

      while (var7.hasNext()) {
         Entry<class_2841<class_2680>> entry = (Entry<class_2841<class_2680>>)var7.next();
         int cx = class_2338.method_10061(entry.getLongKey()) * 16 - target.method_10263();
         int cy = class_2338.method_10071(entry.getLongKey()) * 16 - target.method_10264();
         int cz = class_2338.method_10083(entry.getLongKey()) * 16 - target.method_10260();
         Short2ObjectMap<CompressedBlockEntity> chunkBlockEntities = blockBuffer.getBlockEntityChunkMap(entry.getLongKey());

         for (int x = 0; x < 16; x++) {
            for (int y = 0; y < 16; y++) {
               for (int z = 0; z < 16; z++) {
                  class_2680 block = (class_2680)((class_2841)entry.getValue()).method_12321(x, y, z);
                  if (block != BlockBuffer.EMPTY_STATE) {
                     blockRegion.addBlock(cx + x, cy + y, cz + z, block);
                     containsAir |= block.method_26215();
                     if (block.method_31709() && chunkBlockEntities != null) {
                        short key = (short)(x | y << 4 | z << 8);
                        CompressedBlockEntity blockEntity = (CompressedBlockEntity)chunkBlockEntities.get(key);
                        if (blockEntity != null) {
                           blockEntities.put(class_2338.method_10064(cx + x, cy + y, cz + z), blockEntity);
                        }
                     }
                  }
               }
            }
         }
      }

      if (!blockRegion.isEmpty()) {
         this.startPlacement(target, blockRegion, blockEntities, List.of(), containsAir, placementDescription);
      }
   }

   public ChunkedBlockRegion getBlockRegion() {
      return this.blockRegion;
   }

   private boolean pasteAir() {
      return this.containsAir && this.pasteAir;
   }

   private void tryReleaseChunkRenderOverrider() {
      if (this.acquiredChunkRenderOverrider) {
         ChunkRenderOverrider.release("placement");
         this.acquiredChunkRenderOverrider = false;
         this.hasAppliedCutout = false;
         this.cutoutPositionSet = null;
      }
   }

   public void updateCutout() {
      if (EditorUI.isActive() && this.isPlacing() && this.lastTargetPosition != null && !ToolManager.isToolActive()) {
         this.hasAppliedCutout = false;
         boolean pasteAir = this.pasteAir();
         boolean optionsChanged = pasteAir != this.lastPasteAir
            || this.keepExisting != this.lastKeepExisting
            || this.prioritizeFullBlocks != this.lastPrioritizeFullBlocks;
         this.lastPasteAir = pasteAir;
         this.lastKeepExisting = this.keepExisting;
         this.lastPrioritizeFullBlocks = this.prioritizeFullBlocks;
         if (this.blockRegion.count() <= 65536 && !this.blockRegion.isEmpty()) {
            if (!this.acquiredChunkRenderOverrider) {
               ChunkRenderOverrider.acquire("placement");
               this.acquiredChunkRenderOverrider = true;
            }

            if (this.cutoutPositionSet == null || optionsChanged || this.keepExisting || this.prioritizeFullBlocks) {
               this.cutoutPositionSet = new PositionSet();
               int xo = this.reposition ? -(this.blockRegion.max().method_10263() + this.blockRegion.min().method_10263()) / 2 : 0;
               int yo = this.reposition ? -(this.blockRegion.max().method_10264() + this.blockRegion.min().method_10264()) / 2 : 0;
               int zo = this.reposition ? -(this.blockRegion.max().method_10260() + this.blockRegion.min().method_10260()) / 2 : 0;
               if (this.keepExisting || this.prioritizeFullBlocks) {
                  class_638 level = class_310.method_1551().field_1687;
                  class_2339 mutableBlockPos = new class_2339();
                  int tx = this.lastTargetPosition.method_10263();
                  int ty = this.lastTargetPosition.method_10264();
                  int tz = this.lastTargetPosition.method_10260();
                  if (pasteAir) {
                     this.blockRegion
                        .forEachEntry(
                           (x, y, z, block) -> {
                              if (block.method_26215()
                                 || shouldReplaceExisting(
                                    this.keepExisting,
                                    this.prioritizeFullBlocks,
                                    level.method_8320(mutableBlockPos.method_10103(x + xo + tx, y + yo + ty, z + zo + tz)),
                                    block
                                 )) {
                                 this.cutoutPositionSet.add(x + xo, y + yo, z + zo);
                              }
                           }
                        );
                  } else {
                     this.blockRegion
                        .forEachEntry(
                           (x, y, z, block) -> {
                              if (!block.method_26215()
                                 && shouldReplaceExisting(
                                    this.keepExisting,
                                    this.prioritizeFullBlocks,
                                    level.method_8320(mutableBlockPos.method_10103(x + xo + tx, y + yo + ty, z + zo + tz)),
                                    block
                                 )) {
                                 this.cutoutPositionSet.add(x + xo, y + yo, z + zo);
                              }
                           }
                        );
                  }
               } else if (pasteAir) {
                  this.blockRegion.forEachEntry((x, y, z, block) -> this.cutoutPositionSet.add(x + xo, y + yo, z + zo));
               } else {
                  this.blockRegion.forEachEntry((x, y, z, block) -> {
                     if (!block.method_26215()) {
                        this.cutoutPositionSet.add(x + xo, y + yo, z + zo);
                     }
                  });
               }
            }

            if (this.cutoutPositionSet.isEmpty()) {
               ChunkRenderOverrider.clear();
            } else {
               ChunkRenderOverrider.cutoutBoolean(this.cutoutPositionSet, this.lastTargetPosition);
            }

            this.hasAppliedCutout = true;
         } else {
            this.tryReleaseChunkRenderOverrider();
         }
      } else {
         this.tryReleaseChunkRenderOverrider();
      }
   }

   public UserAction.ActionResult callAction(UserAction action, Object object) {
      if (!EditorUI.isActive()) {
         return UserAction.ActionResult.NOT_HANDLED;
      }

      if (!this.isPlacing()) {
         return UserAction.ActionResult.NOT_HANDLED;
      }

      if (ToolManager.isToolActive()) {
         return UserAction.ActionResult.NOT_HANDLED;
      }

      switch (action) {
         case ROTATE_PLACEMENT:
            this.rotate(class_2351.field_11052, (float) (-Math.PI / 2));
            this.cutoutPositionSet = null;
            this.updateCutout();
            break;
         case FLIP_PLACEMENT:
            class_243 lookDirection = Tool.getLookDirection();
            if (lookDirection == null) {
               lookDirection = class_310.method_1551().field_1719.method_5720();
            }

            class_2350 direction = PositionUtils.orderedByNearest(lookDirection)[0];
            this.flip(direction.method_10166());
            break;
         case LEFT_MOUSE:
            if (!this.leftClick()) {
               return UserAction.ActionResult.NOT_HANDLED;
            }
            break;
         case RIGHT_MOUSE:
            if (this.gizmo == null) {
               RayCaster.RaycastResult result = Tool.raycastBlock();
               if (result != null) {
                  this.gizmo = new Gizmo(result.blockPos());
                  this.gizmo.enableRotation = true;
               }
            }
            break;
         case SCROLL:
            UserAction.ScrollAmount scrollAmount = (UserAction.ScrollAmount)object;
            if (!this.handleScroll(scrollAmount.scrollX(), scrollAmount.scrollY())) {
               return UserAction.ActionResult.NOT_HANDLED;
            }
            break;
         case UNDO:
         case REDO:
            return Dispatcher.callAction(action, object);
         case SAVE:
         case ESCAPE:
            return UserAction.ActionResult.NOT_HANDLED;
         case DELETE:
            this.stopPlacement();
            break;
         case ENTER:
         case PASTE:
            this.pastePlacement();
      }

      return UserAction.ActionResult.USED_STOP;
   }

   public void flip(class_2351 axis) {
      this.scaled3xBlockRegion = null;
      this.partialRotationMatrix = null;
      this.blockRegion = this.blockRegion.flip(axis);
      if (this.entityRotationMatrix != null) {
         this.entityRotationMatrix.flip(axis);
      }

      this.cutoutPositionSet = null;
      this.updateCutout();
   }

   public void pastePlacement() {
      this.pastePlacement(false);
   }

   public void pastePlacement(boolean select) {
      this.pastePlacementWithoutStopping(select);
      this.stopPlacement();
   }

   public void pastePlacementWithoutStopping(boolean select) {
      class_2338 targetPos;
      if (this.gizmo != null) {
         targetPos = this.gizmo.getTargetPosition();
      } else {
         RayCaster.RaycastResult result = Tool.raycastBlock();
         if (result == null) {
            this.stopPlacement();
            return;
         }

         targetPos = result.blockPos();
      }

      int minX = this.blockRegion.min().method_10263();
      int minY = this.blockRegion.min().method_10264();
      int minZ = this.blockRegion.min().method_10260();
      int maxX = this.blockRegion.max().method_10263();
      int maxY = this.blockRegion.max().method_10264();
      int maxZ = this.blockRegion.max().method_10260();
      class_2338 originPos;
      if (this.reposition) {
         originPos = targetPos.method_10069(-(maxX + minX) / 2, -(maxY + minY) / 2, -(maxZ + minZ) / 2);
      } else {
         originPos = targetPos;
      }

      Dispatcher.resetShouldRemovePlacementOnStep();
      if (select) {
         PositionSet selection = new PositionSet();
         this.blockRegion.forEachEntry((x, y, z, blockState) -> {
            if (!blockState.method_26215()) {
               selection.add(originPos.method_10263() + x, originPos.method_10264() + y, originPos.method_10260() + z);
            }
         });
         Selection.clearSelection();
         Selection.addSet(selection);
      }

      LongSet needNbt = new LongOpenHashSet();
      LongSet needChunks = new LongOpenHashSet();
      ByteArrayOutputStream baos = new ByteArrayOutputStream();
      BlockBuffer forwards = new BlockBuffer();
      BlockBuffer backwards = new BlockBuffer();
      class_638 world = Objects.requireNonNull(class_310.method_1551().field_1687);
      class_2339 mutable = new class_2339();
      int worldMinX = minX + originPos.method_10263();
      int worldMinY = minY + originPos.method_10264();
      int worldMinZ = minZ + originPos.method_10260();
      int worldMaxX = maxX + originPos.method_10263();
      int worldMaxY = maxY + originPos.method_10264();
      int worldMaxZ = maxZ + originPos.method_10260();
      ServerConfig serverConfig = AxiomClient.serverConfig;
      Long2ObjectMap<class_2841<class_2680>> containers = new Long2ObjectOpenHashMap();
      int chunkOffsetX = originPos.method_10263() >> 4;
      int chunkOffsetY = originPos.method_10264() >> 4;
      int chunkOffsetZ = originPos.method_10260() >> 4;
      MaskElement maskElement = this.applyToolMask && EditorWindowType.TOOL_MASKS.isOpen() && MaskManager.hasConfiguredMask()
         ? MaskManager.getDestMask()
         : null;
      MaskContext maskContext = new MaskContext(Objects.requireNonNull(class_310.method_1551().field_1687));
      if (this.blockEntities != null && !this.blockEntities.isEmpty()) {
         if (this.entityRotationMatrix != null && !this.entityRotationMatrix.isIdentity()) {
            ObjectIterator var53 = this.blockEntities.long2ObjectEntrySet().iterator();

            while (var53.hasNext()) {
               Entry<CompressedBlockEntity> entry = (Entry<CompressedBlockEntity>)var53.next();
               long pos = entry.getLongKey();
               int x = class_2338.method_10061(pos);
               int y = class_2338.method_10071(pos);
               int z = class_2338.method_10083(pos);
               int nx = this.entityRotationMatrix.transformX(x, y, z) + originPos.method_10263();
               int ny = this.entityRotationMatrix.transformY(x, y, z) + originPos.method_10264();
               int nz = this.entityRotationMatrix.transformZ(x, y, z) + originPos.method_10260();
               maskContext.setPosition(nx, ny, nz);
               if (maskElement == null || maskElement.test(maskContext)) {
                  forwards.putBlockEntity(nx, ny, nz, (CompressedBlockEntity)entry.getValue());
               }
            }
         } else {
            ObjectIterator spawnEntries = this.blockEntities.long2ObjectEntrySet().iterator();

            while (spawnEntries.hasNext()) {
               Entry<CompressedBlockEntity> entry = (Entry<CompressedBlockEntity>)spawnEntries.next();
               long pos = entry.getLongKey();
               int x = class_2338.method_10061(pos) + originPos.method_10263();
               int y = class_2338.method_10071(pos) + originPos.method_10264();
               int z = class_2338.method_10083(pos) + originPos.method_10260();
               maskContext.setPosition(x, y, z);
               if (maskElement == null || maskElement.test(maskContext)) {
                  forwards.putBlockEntity(x, y, z, (CompressedBlockEntity)entry.getValue());
               }
            }
         }
      }

      List<AxiomServerboundSpawnEntity.SpawnEntry> spawnEntries = new ArrayList<>();
      List<AxiomServerboundManipulateEntity.ManipulateEntry> manipulateEntries = new ArrayList<>();
      AdditionalUndoOperation additionalUndoOperation = null;
      if (this.pasteEntities && this.entities != null && !this.entities.isEmpty()) {
         List<UUID> uuids = new ArrayList<>();

         for (class_2487 entity : this.entities) {
            EntityDataUtils.cloneEntity(
               UUID.randomUUID(), entity.method_10553(), class_243.method_24954(originPos), this.entityRotationMatrix, spawnEntries, manipulateEntries, uuids
            );
         }

         if (!uuids.isEmpty()) {
            additionalUndoOperation = new DeleteEntityAdditionalUndoOperation(uuids);
         }
      }

      AdditionalUndoOperation additionalUndoOperationF = additionalUndoOperation;
      LongIterator longIterator = this.blockRegion.chunkKeySet().longIterator();

      while (longIterator.hasNext()) {
         long regionPos = longIterator.nextLong();
         int cx = class_2338.method_10061(regionPos) + chunkOffsetX;
         int cy = class_2338.method_10071(regionPos) + chunkOffsetY;
         int cz = class_2338.method_10083(regionPos) + chunkOffsetZ;

         for (int cxo = 0; cxo <= 1; cxo++) {
            for (int cyo = 0; cyo <= 1; cyo++) {
               for (int czo = 0; czo <= 1; czo++) {
                  int ncx = cx + cxo;
                  int ncy = cy + cyo;
                  int ncz = cz + czo;
                  long chunkPos = class_2338.method_10064(ncx, ncy, ncz);
                  if (!containers.containsKey(chunkPos)
                     && !needChunks.contains(chunkPos)
                     && ncx * 16 + 15 >= worldMinX
                     && ncy * 16 + 15 >= worldMinY
                     && ncz * 16 + 15 >= worldMinZ
                     && ncx * 16 <= worldMaxX
                     && ncy * 16 <= worldMaxY
                     && ncz * 16 <= worldMaxZ) {
                     int sectionIndex = world.method_31603(ncy);
                     if (sectionIndex >= 0 && sectionIndex < world.method_32890()) {
                        class_2818 chunk = (class_2818)world.method_8402(ncx, ncz, class_2806.field_12803, false);
                        if (chunk == null) {
                           needChunks.add(chunkPos);
                        } else {
                           class_2826 section = chunk.method_38259(sectionIndex);
                           containers.put(chunkPos, section.method_12265());
                        }
                     }
                  }
               }
            }
         }
      }

      boolean pasteAir = this.pasteAir();
      containers.forEach(
         (cpos, container) -> {
            int cx = class_2338.method_10061(cpos);
            int cy = class_2338.method_10071(cpos);
            int cz = class_2338.method_10083(cpos);
            int xo = cx * 16 - originPos.method_10263();
            int yo = cy * 16 - originPos.method_10264();
            int zo = cz * 16 - originPos.method_10260();
            class_2841<class_2680> forwardsContainer = forwards.getOrCreateSection(cpos);
            class_2841<class_2680> backwardsContainer = backwards.getOrCreateSection(cpos);

            for (int z = 0; z < 16; z++) {
               for (int y = 0; y < 16; y++) {
                  for (int x = 0; x < 16; x++) {
                     class_2680 pasteState = this.blockRegion.getBlockStateOrNull(x + xo, y + yo, z + zo);
                     if (pasteState != null) {
                        class_2680 existingState = (class_2680)container.method_12321(x, y, z);
                        maskContext.setPosition(x + cx * 16, y + cy * 16, z + cz * 16);
                        if ((maskElement == null || maskElement.test(maskContext))
                           && (
                              pasteState.method_26215()
                                 ? pasteAir && !existingState.method_26215()
                                 : shouldReplaceExisting(this.keepExisting, this.prioritizeFullBlocks, existingState, pasteState)
                           )) {
                           int toX = x + cx * 16;
                           int toY = y + cy * 16;
                           int toZ = z + cz * 16;
                           forwardsContainer.method_16678(x, y, z, pasteState);
                           backwardsContainer.method_16678(x, y, z, existingState);
                           if (serverConfig.blocksWithCustomData().contains(existingState.method_26204())) {
                              needNbt.add(class_2338.method_10064(toX, toY, toZ));
                           } else if (existingState.method_31709()) {
                              class_2586 blockEntity = world.method_8321(mutable.method_10103(toX, toY, toZ));
                              if (blockEntity != null) {
                                 class_2487 nbt = ClientBlockEntitySerializer.serialize(blockEntity, world.method_30349());
                                 if (nbt != null) {
                                    if (!nbt.method_33133()) {
                                       CompressedBlockEntity compressedBlockEntity = CompressedBlockEntity.compress(nbt, baos);
                                       backwards.putBlockEntity(toX, toY, toZ, compressedBlockEntity);
                                    }
                                 } else {
                                    needNbt.add(mutable.method_10063());
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      );
      if (needNbt.isEmpty() && needChunks.isEmpty()) {
         Dispatcher.push(new HistoryEntry<>(forwards, backwards, targetPos, this.placementDescription, this.pasteModifiers, additionalUndoOperation));
         if (!spawnEntries.isEmpty()) {
            new AxiomServerboundSpawnEntity(spawnEntries).send();
         }

         if (!manipulateEntries.isEmpty()) {
            new AxiomServerboundManipulateEntity(manipulateEntries).send();
         }
      } else {
         String description = this.placementDescription;
         int modifiers = this.pasteModifiers;
         boolean keepExisting = this.keepExisting;
         boolean prioritizeFullBlocks = this.prioritizeFullBlocks;
         Position2ObjectMap<class_2680> copiedBlocks = this.blockRegion.copyBlockData();
         Dispatcher.requestChunkData(
            needNbt,
            needChunks,
            true,
            (compressedBlockEntities, chunkSections) -> {
               class_2680 air = class_2246.field_10124.method_9564();
               chunkSections.forEach(
                  (cpos, container) -> {
                     int cx = class_2338.method_10061(cpos);
                     int cy = class_2338.method_10071(cpos);
                     int cz = class_2338.method_10083(cpos);
                     int xo = cx * 16 - originPos.method_10263();
                     int yo = cy * 16 - originPos.method_10264();
                     int zo = cz * 16 - originPos.method_10260();
                     class_2841<class_2680> forwardsContainer = forwards.getOrCreateSection(cpos);
                     class_2841<class_2680> backwardsContainer = backwards.getOrCreateSection(cpos);

                     for (int z = 0; z < 16; z++) {
                        for (int y = 0; y < 16; y++) {
                           for (int x = 0; x < 16; x++) {
                              class_2680 pasteState = copiedBlocks.get(x + xo, y + yo, z + zo);
                              if (pasteState != null) {
                                 class_2680 existingState = container == null ? air : (class_2680)container.method_12321(x, y, z);
                                 maskContext.setPosition(x + cx * 16, y + cy * 16, z + cz * 16);
                                 if ((maskElement == null || maskElement.test(maskContext))
                                    && (
                                       pasteState.method_26215()
                                          ? pasteAir && !existingState.method_26215()
                                          : shouldReplaceExisting(keepExisting, prioritizeFullBlocks, existingState, pasteState)
                                    )) {
                                    forwardsContainer.method_16678(x, y, z, pasteState);
                                    backwardsContainer.method_16678(x, y, z, existingState);
                                 }
                              }
                           }
                        }
                     }
                  }
               );
               compressedBlockEntities.forEach((pos, compressedBlockEntity) -> {
                  int x = class_2338.method_10061(pos);
                  int y = class_2338.method_10071(pos);
                  int z = class_2338.method_10083(pos);
                  backwards.putBlockEntity(x, y, z, compressedBlockEntity);
               });
               Dispatcher.push(new HistoryEntry<>(forwards, backwards, targetPos, description, modifiers, additionalUndoOperationF));
               if (!spawnEntries.isEmpty()) {
                  new AxiomServerboundSpawnEntity(spawnEntries).send();
               }

               if (!manipulateEntries.isEmpty()) {
                  new AxiomServerboundManipulateEntity(manipulateEntries).send();
               }
            }
         );
      }
   }

   private static boolean shouldReplaceExisting(boolean keepExisting, boolean prioritizeFullBlocks, class_2680 existingState, class_2680 pasteState) {
      if (existingState.method_26215()) {
         return !pasteState.method_26215();
      }

      if (existingState.method_45474() && !pasteState.method_45474()) {
         return true;
      }

      if (keepExisting) {
         if (prioritizeFullBlocks) {
            class_265 existingShape = existingState.method_26218(class_2682.field_12294, class_2338.field_10980);
            class_265 pasteShape = pasteState.method_26218(class_2682.field_12294, class_2338.field_10980);
            return existingShape == pasteShape ? false : !BlockVoxelShapeUtils.firstCompletelyOverlapsSecond(existingShape, pasteShape);
         } else {
            return false;
         }
      } else if (prioritizeFullBlocks) {
         class_265 existingShape = existingState.method_26218(class_2682.field_12294, class_2338.field_10980);
         class_265 pasteShape = pasteState.method_26218(class_2682.field_12294, class_2338.field_10980);
         return existingShape == pasteShape ? true : BlockVoxelShapeUtils.firstCompletelyOverlapsSecond(pasteShape, existingShape);
      } else {
         return true;
      }
   }

   public void stopPlacement() {
      if (this.blockRegion != null) {
         this.tryReleaseChunkRenderOverrider();
         Dispatcher.resetShouldRemovePlacementOnStep();
         this.cutoutPositionSet = null;
         this.blockRegion = null;
         this.scaled3xBlockRegion = null;
         this.partialRotationMatrix = null;
         this.gizmo = null;
      }

      this.renderableBoundingBox.clear();
   }

   public boolean isPlacing() {
      return this.blockRegion != null;
   }

   private boolean leftClick() {
      return this.gizmo != null && (!EditorUI.isCtrlOrCmdDown() || this.gizmo.isGrabbed()) ? this.gizmo.leftClick() : false;
   }

   public boolean handleScroll(int xScroll, int yScroll) {
      if (this.gizmo != null && (!EditorUI.isCtrlOrCmdDown() || this.gizmo.isGrabbed())) {
         class_243 look = Tool.getLookDirection();
         if (look != null) {
            this.gizmo.handleScroll(xScroll, yScroll, EditorUI.isCtrlOrCmdDown(), look);
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public void render(AxiomWorldRenderContext rc) {
      if (this.isPlacing()) {
         boolean showGizmo = false;
         boolean doCutout = false;
         class_243 translation;
         if (EditorUI.isActive() && !ToolManager.isToolActive()) {
            if (this.gizmo == null) {
               RayCaster.RaycastResult result = Tool.raycastBlock();
               if (result == null) {
                  return;
               }

               translation = class_243.method_24953(result.blockPos());
               if (!result.blockPos().equals(this.lastTargetPosition)) {
                  this.lastTargetPosition = result.blockPos();
                  this.updateCutout();
               }
            } else {
               class_243 lookDirection = Tool.getLookDirection();
               boolean isLeftDown = Tool.isMouseDown(0);
               boolean isCtrlDown = EditorUI.isCtrlOrCmdDown();
               showGizmo = !EditorUI.isActive() || !isCtrlDown;
               this.gizmo.rotationSnapRadians = this.unlockRotation ? (float)Math.toRadians(1.0) : (float) (Math.PI / 2);
               if (lookDirection != null) {
                  this.gizmo.update(rc.nanos(), lookDirection, isLeftDown, isCtrlDown, showGizmo);
                  this.gizmo
                     .setAxisDirections(
                        rc.x() > this.gizmo.getTargetPosition().method_10263(),
                        rc.y() > this.gizmo.getTargetPosition().method_10264(),
                        rc.z() > this.gizmo.getTargetPosition().method_10260()
                     );
               }

               if (!this.gizmo.getTargetPosition().equals(this.lastTargetPosition)) {
                  this.lastTargetPosition = this.gizmo.getTargetPosition();
                  doCutout = true;
               }

               if (!this.gizmo.isGrabbed()) {
                  Gizmo.GizmoRotation rotation = this.gizmo.popRotation();
                  if (rotation != null) {
                     if (this.unlockRotation && this.partialRotationMatrix == null) {
                        this.partialRotationMatrix = new Matrix4f();
                     }

                     this.rotate(rotation.axis(), rotation.radians());
                     this.cutoutPositionSet = null;
                     doCutout = true;
                  }
               }

               translation = this.gizmo.getInterpPosition();
            }

            if (doCutout
               || this.lastPasteAir != this.pasteAir()
               || this.lastKeepExisting != this.keepExisting
               || this.lastPrioritizeFullBlocks != this.prioritizeFullBlocks) {
               this.updateCutout();
            }
         } else {
            this.tryReleaseChunkRenderOverrider();
            if (this.gizmo == null) {
               return;
            }

            translation = this.gizmo.getInterpPosition();
         }

         Vector3f vector3f = new Vector3f(-0.5F, -0.5F, -0.5F);
         if (this.reposition) {
            vector3f.set(
               -(this.blockRegion.max().method_10263() + this.blockRegion.min().method_10263()) / 2 - 0.5F,
               -(this.blockRegion.max().method_10264() + this.blockRegion.min().method_10264()) / 2 - 0.5F,
               -(this.blockRegion.max().method_10260() + this.blockRegion.min().method_10260()) / 2 - 0.5F
            );
         }

         Quaternionf peekRotation = this.gizmo == null ? null : this.gizmo.peekRotation();
         if (peekRotation != null) {
            vector3f.rotate(peekRotation);
         }

         translation = translation.method_1031(vector3f.x, vector3f.y, vector3f.z);
         int blockRegionCount = this.blockRegion.count();
         if (blockRegionCount < 16777216) {
            float opacity = (float)Math.sin(rc.nanos() / 1000000.0 / 50.0 / 8.0);
            float blockOpacity = 0.75F + opacity * 0.225F;
            this.blockRegion.render(rc, translation, peekRotation, blockOpacity, 0.1F - opacity * 0.1F, !this.hasAppliedCutout);
         }

         this.renderBoundingBox(rc, translation, peekRotation);
         if (this.gizmo != null && (this.gizmo.isGrabbed() || showGizmo)) {
            this.gizmo.render(rc, EditorUI.isCtrlOrCmdDown());
         }
      }
   }

   private void rotate(class_2351 axis, float radians) {
      if (this.partialRotationMatrix != null) {
         switch (axis) {
            case field_11048:
               this.partialRotationMatrix.rotateLocalX(radians);
               break;
            case field_11052:
               this.partialRotationMatrix.rotateLocalY(radians);
               break;
            case field_11051:
               this.partialRotationMatrix.rotateLocalZ(radians);
         }

         if (this.scaled3xBlockRegion == null) {
            this.scaled3xBlockRegion = Scale3x.scale3x(this.blockRegion, false);
         }

         ChunkedBlockRegion blockRegion = RotSprite.rotateCached(this.scaled3xBlockRegion, this.partialRotationMatrix);
         if (blockRegion.isEmpty()) {
            ScreenRenderHook.setOverlayText(class_2561.method_43470("Unlocked rotation failed, no blocks in output").method_27692(class_124.field_1061));
         } else {
            this.blockRegion = blockRegion;
            this.blockEntities = null;
            this.entities = null;
            this.entityRotationMatrix = null;
         }
      } else {
         int rotations = Math.round((float)Math.toDegrees(radians) / 90.0F);
         this.blockRegion = this.blockRegion.rotate(axis, rotations);
         if (this.entityRotationMatrix != null) {
            this.entityRotationMatrix.rotate(axis, rotations);
         }
      }
   }

   public void snapToGround() {
      class_2338 min = this.blockRegion.min();
      class_2338 max = this.blockRegion.max();
      if (this.blockRegion != null && this.gizmo != null && !this.blockRegion.isEmpty() && min != null && max != null) {
         class_638 level = class_310.method_1551().field_1687;
         if (level != null) {
            Position2dSet insideGroundPositions = new Position2dSet();
            Position2dSet aboveGroundPositions = new Position2dSet();
            int minX = min.method_10263();
            int minY = min.method_10264();
            int minZ = min.method_10260();
            int maxX = max.method_10263();
            int maxY = max.method_10264();
            int maxZ = max.method_10260();
            class_2338 originPos;
            if (this.reposition) {
               originPos = this.gizmo.getTargetPosition().method_10069(-(maxX + minX) / 2, -(maxY + minY) / 2, -(maxZ + minZ) / 2);
            } else {
               originPos = this.gizmo.getTargetPosition();
            }

            boolean hasOnGround = false;
            class_2339 mutableBlockPos = new class_2339();

            for (int x = minX; x <= maxX; x++) {
               for (int z = minZ; z <= maxZ; z++) {
                  class_2680 blockState = this.blockRegion.getBlockStateOrNull(x, minY, z);
                  if (blockState != null) {
                     class_2680 existing = level.method_8320(mutableBlockPos.method_25504(originPos, x, minY, z));
                     if (existing.method_26204() != class_2246.field_10243) {
                        if (!existing.method_45474()) {
                           insideGroundPositions.add(x, z);
                        } else {
                           class_2680 below = level.method_8320(mutableBlockPos.method_25504(originPos, x, minY - 1, z));
                           if (below.method_26204() != class_2246.field_10243) {
                              if (below.method_45474()) {
                                 aboveGroundPositions.add(x, z);
                              } else {
                                 hasOnGround = true;
                              }
                           }
                        }
                     }
                  }
               }
            }

            if (!aboveGroundPositions.isEmpty()) {
               for (int i = 0; i < 64; i++) {
                  int finalI = i;
                  aboveGroundPositions.removeIf((x, z) -> {
                     class_2680 belowx = level.method_8320(mutableBlockPos.method_25504(originPos, x, minY - finalI - 1, z));
                     return belowx.method_26204() == class_2246.field_10243 || !belowx.method_45474();
                  });
                  if (aboveGroundPositions.isEmpty()) {
                     this.gizmo.moveToInstantly(this.gizmo.getTargetPosition().method_10069(0, -i, 0));
                     return;
                  }
               }
            }

            if (!insideGroundPositions.isEmpty() && !hasOnGround) {
               BooleanWrapper found = new BooleanWrapper(false);

               for (int i = 1; i < 64; i++) {
                  int finalI = i;
                  insideGroundPositions.forEach((x, z) -> {
                     class_2680 existingx = level.method_8320(mutableBlockPos.method_25504(originPos, x, minY + finalI, z));
                     if (existingx.method_45474()) {
                        found.value = true;
                     }
                  });
                  if (found.value) {
                     this.gizmo.moveToInstantly(this.gizmo.getTargetPosition().method_10069(0, i, 0));
                     return;
                  }
               }
            }
         }
      }
   }

   private void renderBoundingBox(AxiomWorldRenderContext rc, class_243 translation, @Nullable Quaternionf peekRotation) {
      class_2338 min = this.blockRegion.min();
      class_2338 max = this.blockRegion.max();
      if (min != null && max != null) {
         class_4587 matrices = rc.poseStack();
         matrices.method_22903();
         matrices.method_22904(-rc.x() + translation.field_1352, -rc.y() + translation.field_1351, -rc.z() + translation.field_1350);
         if (peekRotation != null) {
            matrices.method_22907(peekRotation);
         }

         this.renderableBoundingBox
            .render(
               matrices,
               BoundingBoxStyle.DIRECTIONAL_OUTLINE,
               min.method_10263(),
               min.method_10264(),
               min.method_10260(),
               max.method_10263() + 1,
               max.method_10264() + 1,
               max.method_10260() + 1
            );
         matrices.method_22909();
      }
   }
}

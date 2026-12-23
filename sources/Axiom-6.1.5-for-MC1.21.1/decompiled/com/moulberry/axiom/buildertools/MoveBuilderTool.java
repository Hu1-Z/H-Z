package com.moulberry.axiom.buildertools;

import com.moulberry.axiom.ClientEvents;
import com.moulberry.axiom.clipboard.SelectionBuffer;
import com.moulberry.axiom.editor.keybinds.Keybinds;
import com.moulberry.axiom.hooks.ScreenRenderHook;
import com.moulberry.axiom.i18n.AxiomI18n;
import com.moulberry.axiom.packets.AxiomServerboundManipulateEntity;
import com.moulberry.axiom.packets.SupportedProtocol;
import com.moulberry.axiom.render.AxiomWorldRenderContext;
import com.moulberry.axiom.render.ChunkRenderOverrider;
import com.moulberry.axiom.render.regions.ChunkedBlockRegion;
import com.moulberry.axiom.restrictions.AxiomPermission;
import com.moulberry.axiom.utils.IntMatrix;
import com.moulberry.axiom.utils.RegionHelper;
import com.moulberry.axiom.world_modification.CompressedBlockEntity;
import com.moulberry.axiom.world_modification.HistoryEntry;
import com.moulberry.axiom.world_modification.undo.AdditionalUndoOperation;
import com.moulberry.axiom.world_modification.undo.MoveEntityAdditionalUndoOperation;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap.Entry;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.class_124;
import net.minecraft.class_1297;
import net.minecraft.class_1530;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_2680;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_3532;
import net.minecraft.class_3965;
import net.minecraft.class_638;
import net.minecraft.class_746;
import net.minecraft.class_2338.class_2339;
import net.minecraft.class_2350.class_2351;
import net.minecraft.class_239.class_240;

public class MoveBuilderTool implements BuilderTool {
   private final BuilderToolSelectionState selectionState = new BuilderToolSelectionState();
   private boolean overridingChunkRender = false;
   private final IntMatrix transformMatrix = new IntMatrix();
   private class_2339 regionOffset = null;
   private SelectionBuffer selectionBuffer = null;
   private ChunkedBlockRegion blockRegion = null;
   private Long2ObjectMap<CompressedBlockEntity> blockEntities = null;
   private final PendingAction pendingAction = new PendingAction();
   private int pendingCopyId = 0;

   @Override
   public void renderScreen(class_332 guiGraphics, int screenWidth, int screenHeight, float partialTick) {
      if (this.blockRegion != null) {
         BuilderTool.renderKeybindHelp(
            guiGraphics, screenWidth, screenHeight, AxiomI18n.get("axiom.buildertool.cancel"), class_310.method_1551().field_1690.field_1886, 0
         );
         BuilderTool.renderKeybindHelp(
            guiGraphics, screenWidth, screenHeight, AxiomI18n.get("axiom.buildertool.confirm"), class_310.method_1551().field_1690.field_1904, 1
         );
         BuilderTool.renderKeybindHelp(
            guiGraphics, screenWidth, screenHeight, AxiomI18n.get("axiom.buildertool.move_to"), class_310.method_1551().field_1690.field_1871, 2
         );
      } else {
         this.selectionState.renderScreen(guiGraphics, screenWidth, screenHeight);
      }
   }

   @Override
   public void handleInput(boolean nudgeForwards, boolean nudgeBackwards, boolean delete) {
      if (nudgeForwards) {
         this.nudge(1);
      }

      if (nudgeBackwards) {
         this.nudge(-1);
      }

      if (delete) {
         if (this.selectionBuffer != null) {
            this.selectionBuffer.callDelete(HistoryEntry.MODIFIER_CAN_BE_UNDONE_INGAME);
         } else {
            this.selectionState.createSelectionBuffer().callDelete(HistoryEntry.MODIFIER_CAN_BE_UNDONE_INGAME);
         }

         this.reset(false);
      }
   }

   @Override
   public void renderWorld(AxiomWorldRenderContext rc) {
      if (this.regionOffset != null) {
         boolean rotatePressed = Keybinds.ROTATE_PLACEMENT.isPressed(false);
         boolean flipPressed = Keybinds.FLIP_PLACEMENT.isPressed(false);
         this.blockRegion = BuilderTool.handleMoveableBlockBuffer(rc, this.blockRegion, this.regionOffset, this.transformMatrix, rotatePressed, flipPressed);
      } else {
         if (this.selectionState.hasSelection()) {
            boolean rotatePressed = Keybinds.ROTATE_PLACEMENT.isPressed(false);
            boolean flipPressed = Keybinds.FLIP_PLACEMENT.isPressed(false);
            if (rotatePressed || flipPressed) {
               this.initiateMovement();
            }

            if (this.blockRegion != null) {
               if (rotatePressed) {
                  this.blockRegion = this.blockRegion.rotate(class_2351.field_11052, -1);
                  this.transformMatrix.rotateY(-1);
               }

               if (flipPressed) {
                  class_2350 direction = BuilderTool.calculateDirection();
                  this.blockRegion = this.blockRegion.flip(direction.method_10166());
                  this.transformMatrix.flip(direction.method_10166());
               }
            } else {
               if (rotatePressed) {
                  this.pendingAction.rotateY(-1);
               }

               if (flipPressed) {
                  class_2350 direction = BuilderTool.calculateDirection();
                  switch (direction.method_10166()) {
                     case field_11048:
                        this.pendingAction.flipX();
                        break;
                     case field_11052:
                        this.pendingAction.flipY();
                        break;
                     case field_11051:
                        this.pendingAction.flipZ();
                  }
               }
            }
         }

         this.selectionState.renderWorld(rc);
      }
   }

   @Override
   public boolean setPos1(class_2338 position) {
      if (this.regionOffset == null) {
         this.selectionState.setPos1(position);
         this.showTextInActionBar();
      }

      return true;
   }

   @Override
   public boolean setPos2(class_2338 position) {
      if (this.regionOffset == null) {
         this.selectionState.setPos2(position);
         this.showTextInActionBar();
      }

      return true;
   }

   @Override
   public void leftClick(class_239 hitResult) {
      if (this.regionOffset != null) {
         this.reset(false);
      } else if (hitResult.method_17783() == class_240.field_1332 && hitResult instanceof class_3965 blockHitResult) {
         this.selectionState.leftClick(blockHitResult);
         this.showTextInActionBar();
      }
   }

   @Override
   public void rightClick(class_239 hitResult) {
      if (this.regionOffset != null) {
         this.reset(true);
      } else if (hitResult.method_17783() == class_240.field_1332 && hitResult instanceof class_3965 blockHitResult) {
         this.selectionState.rightClick(blockHitResult);
         this.showTextInActionBar();
      }
   }

   @Override
   public void middleClick(class_239 hitResult) {
      if (hitResult.method_17783() == class_240.field_1333 && this.regionOffset != null && class_310.method_1551().field_1724 != null) {
         this.regionOffset.method_10101(class_310.method_1551().field_1724.method_24515());
         this.showTextInActionBar();
      } else if (hitResult.method_17783() == class_240.field_1332 && hitResult instanceof class_3965 blockHitResult) {
         if (this.regionOffset != null) {
            BuilderTool.setOffsetFromBlock(blockHitResult, this.regionOffset, this.selectionBuffer.min(), this.selectionBuffer.max());
         } else {
            this.selectionState.middleClick(blockHitResult);
         }

         this.showTextInActionBar();
      }
   }

   private void apply() {
      if (this.regionOffset != null) {
         class_2338 offset = this.regionOffset.method_10062();
         ChunkedBlockRegion blockRegion = this.blockRegion;
         class_2338 min = blockRegion.min();
         class_2338 max = blockRegion.max();
         int minX = Math.min(min.method_10263(), max.method_10263());
         int minY = Math.min(min.method_10264(), max.method_10264());
         int minZ = Math.min(min.method_10260(), max.method_10260());
         int maxX = Math.max(min.method_10263(), max.method_10263());
         int maxY = Math.max(min.method_10264(), max.method_10264());
         int maxZ = Math.max(min.method_10260(), max.method_10260());
         float partialX = (maxX - minX) % 2 / 2.0F;
         float partialY = (maxY - minY) % 2 / 2.0F;
         float partialZ = (maxZ - minZ) % 2 / 2.0F;
         int shiftX = (int)(-Math.floor(this.transformMatrix.transformDoubleX(partialX, partialY, partialZ)));
         int shiftY = (int)(-Math.floor(this.transformMatrix.transformDoubleY(partialX, partialY, partialZ)));
         int shiftZ = (int)(-Math.floor(this.transformMatrix.transformDoubleZ(partialX, partialY, partialZ)));
         offset = offset.method_10069(shiftX, shiftY, shiftZ);
         String description = AxiomI18n.get("axiom.history_description.moved", NumberFormat.getInstance().format(blockRegion.count()));
         if (BuilderToolManager.keepExisting) {
            class_638 level = class_310.method_1551().field_1687;
            if (level != null) {
               blockRegion = new ChunkedBlockRegion();
               ChunkedBlockRegion blockRegionF = blockRegion;
               int offsetX = offset.method_10263();
               int offsetY = offset.method_10264();
               int offsetZ = offset.method_10260();
               class_2339 mutableBlockPos = new class_2339();
               this.blockRegion.forEachEntry((xx, yx, zx, blockState) -> {
                  if (this.selectionBuffer.contains(xx + offsetX, yx + offsetY, zx + offsetZ)) {
                     blockRegionF.addBlock(xx, yx, zx, blockState);
                  } else {
                     class_2680 existingState = level.method_8320(mutableBlockPos.method_10103(xx + offsetX, yx + offsetY, zx + offsetZ));
                     if (existingState.method_26215()) {
                        blockRegionF.addBlock(xx, yx, zx, blockState);
                     }
                  }
               });
            }
         }

         ChunkedBlockRegion blockRegionF = blockRegion;
         int offsetX = offset.method_10263();
         int offsetY = offset.method_10264();
         int offsetZ = offset.method_10260();
         this.selectionBuffer
            .forEach((xx, yx, zx) -> blockRegionF.addBlockIfNotPresent(xx - offsetX, yx - offsetY, zx - offsetZ, class_2246.field_10124.method_9564()));
         Long2ObjectMap<CompressedBlockEntity> blockEntities;
         if (!this.blockEntities.isEmpty() && !this.transformMatrix.isIdentity()) {
            blockEntities = new Long2ObjectOpenHashMap();
            ObjectIterator var66 = this.blockEntities.long2ObjectEntrySet().iterator();

            while (var66.hasNext()) {
               Entry<CompressedBlockEntity> entry = (Entry<CompressedBlockEntity>)var66.next();
               long pos = entry.getLongKey();
               int x = class_2338.method_10061(pos);
               int y = class_2338.method_10071(pos);
               int z = class_2338.method_10083(pos);
               int nx = this.transformMatrix.transformX(x, y, z);
               int ny = this.transformMatrix.transformY(x, y, z);
               int nz = this.transformMatrix.transformZ(x, y, z);
               if (!blockRegion.getBlockStateOrAir(nx, ny, nz).method_26215()) {
                  blockEntities.put(class_2338.method_10064(nx, ny, nz), (CompressedBlockEntity)entry.getValue());
               }
            }
         } else {
            blockEntities = this.blockEntities;
         }

         if (blockRegion.isEmpty()) {
            return;
         }

         AdditionalUndoOperation additionalUndoOperation = null;
         List<AxiomServerboundManipulateEntity.ManipulateEntry> manipulateEntries = new ArrayList<>();
         class_638 level = class_310.method_1551().field_1687;
         if (level != null && ClientEvents.serverSupportsProtocol(SupportedProtocol.MANIPULATE_ENTITY) && BuilderToolManager.copyEntities) {
            class_238 bounds = class_238.method_54784(this.selectionBuffer.min(), this.selectionBuffer.max());
            class_2338 selectionBufferCenter = this.selectionBuffer.center();
            int originalOffsetX = selectionBufferCenter.method_10263();
            int originalOffsetY = selectionBufferCenter.method_10264();
            int originalOffsetZ = selectionBufferCenter.method_10260();
            List<class_1297> entities = level.method_8333(class_310.method_1551().field_1724, bounds, BuilderTool::shouldEntityByCopied);
            if (!entities.isEmpty()) {
               List<MoveEntityAdditionalUndoOperation.UUIDAndPosition> positions = new ArrayList<>();

               for (class_1297 entity : entities) {
                  class_243 entityPos;
                  if (entity instanceof class_1530 hangingEntity) {
                     entityPos = class_243.method_24953(hangingEntity.method_59940());
                  } else {
                     entityPos = entity.method_19538();
                  }

                  double x = entityPos.field_1352 - originalOffsetX - 0.5;
                  double y = entityPos.field_1351 - originalOffsetY - 0.5;
                  double z = entityPos.field_1350 - originalOffsetZ - 0.5;
                  class_243 position;
                  float newYaw;
                  float newPitch;
                  if (this.transformMatrix.isIdentity()) {
                     position = new class_243(x + offset.method_10263() + 0.5, y + offset.method_10264() + 0.5, z + offset.method_10260() + 0.5);
                     newYaw = entity.method_36454();
                     newPitch = entity.method_36455();
                  } else {
                     double nx = this.transformMatrix.transformDoubleX(x, y, z);
                     double ny = this.transformMatrix.transformDoubleY(x, y, z);
                     double nz = this.transformMatrix.transformDoubleZ(x, y, z);
                     position = new class_243(nx + offset.method_10263() + 0.5, ny + offset.method_10264() + 0.5, nz + offset.method_10260() + 0.5);
                     class_243 viewVector = entity.method_5828(1.0F);
                     double viewX = this.transformMatrix.transformDoubleX(viewVector.field_1352, viewVector.field_1351, viewVector.field_1350);
                     double viewY = this.transformMatrix.transformDoubleY(viewVector.field_1352, viewVector.field_1351, viewVector.field_1350);
                     double viewZ = this.transformMatrix.transformDoubleZ(viewVector.field_1352, viewVector.field_1351, viewVector.field_1350);
                     double viewXZ = Math.sqrt(viewX * viewX + viewZ * viewZ);
                     newPitch = class_3532.method_15393((float)(-(class_3532.method_15349(viewY, viewXZ) * 180.0F / (float)Math.PI)));
                     newYaw = class_3532.method_15393((float)(class_3532.method_15349(viewZ, viewX) * 180.0F / (float)Math.PI) - 90.0F);
                     newPitch = Math.round(newPitch * 256.0F) / 256.0F;
                     newYaw = Math.round(newYaw * 256.0F) / 256.0F;
                  }

                  manipulateEntries.add(new AxiomServerboundManipulateEntity.ManipulateEntry(entity.method_5667(), Set.of(), position, newYaw, newPitch, null));
                  positions.add(
                     new MoveEntityAdditionalUndoOperation.UUIDAndPosition(entity.method_5667(), entityPos, entity.method_36454(), entity.method_36455())
                  );
               }

               additionalUndoOperation = new MoveEntityAdditionalUndoOperation(positions);
            }
         }

         RegionHelper.pushBlockRegionChangeOffset(
            blockRegion, blockEntities, offset, description, HistoryEntry.MODIFIER_CAN_BE_UNDONE_INGAME, additionalUndoOperation
         );
         if (!manipulateEntries.isEmpty()) {
            new AxiomServerboundManipulateEntity(manipulateEntries).send();
         }
      }
   }

   @Override
   public boolean scroll(int scroll) {
      if (!this.selectionState.hasSelection()) {
         return false;
      }

      class_746 player = class_310.method_1551().field_1724;
      if (player == null) {
         return false;
      }

      if (this.regionOffset == null) {
         if (ClientEvents.builderToolNudgeScrollKeyBind.method_1434()) {
            this.nudge(scroll);
            return true;
         }

         this.initiateMovement();
      }

      if (this.regionOffset != null) {
         this.regionOffset.method_10104(BuilderTool.calculateDirection(), scroll);
         this.showTextInActionBar();
      } else {
         this.pendingAction.move(BuilderTool.calculateDirection(), scroll);
      }

      return true;
   }

   private void nudge(int amount) {
      if (this.regionOffset == null) {
         this.selectionState.nudge(amount);
         this.showTextInActionBar();
      }
   }

   private void showTextInActionBar() {
      if (this.regionOffset != null) {
         class_2338 center = this.selectionBuffer.center();
         ScreenRenderHook.setOverlayText(
            class_2561.method_43470("Offset: ")
               .method_27692(class_124.field_1054)
               .method_10852(class_2561.method_43470(this.regionOffset.method_10263() - center.method_10263() + " ").method_27692(class_124.field_1061))
               .method_10852(class_2561.method_43470(this.regionOffset.method_10264() - center.method_10264() + " ").method_27692(class_124.field_1060))
               .method_10852(class_2561.method_43470(this.regionOffset.method_10260() - center.method_10260() + "").method_27692(class_124.field_1075))
         );
      } else {
         this.selectionState.showTextInActionBar();
      }
   }

   private void initiateMovement() {
      if (this.pendingCopyId == 0) {
         SelectionBuffer selection = this.selectionState.createSelectionBuffer();
         class_2338 selectionOffset = selection.center();
         if (!selection.isEmpty() && selectionOffset != null) {
            int offsetX = selectionOffset.method_10263();
            int offsetY = selectionOffset.method_10264();
            int offsetZ = selectionOffset.method_10260();
            int randomId = ThreadLocalRandom.current().nextInt();
            int copyId = randomId == 0 ? 1 : randomId;
            this.pendingCopyId = copyId;
            this.pendingAction.reset();
            selection.callCopy(false, BuilderToolManager.copyAir)
               .thenAccept(
                  copyResult -> {
                     if (this.pendingCopyId == copyId) {
                        this.pendingCopyId = 0;
                        if (copyResult.chunkedBlockRegion().isEmpty()) {
                           this.reset(false);
                        } else {
                           this.transformMatrix.identity();
                           this.blockRegion = copyResult.chunkedBlockRegion();
                           this.blockEntities = copyResult.blockEntities();
                           if (!this.overridingChunkRender) {
                              ChunkRenderOverrider.acquire("MoveBuilderTool");
                              this.overridingChunkRender = true;
                           }

                           this.blockRegion
                              .forEachEntry(
                                 (x, y, z, block) -> ChunkRenderOverrider.setBlock(x + offsetX, y + offsetY, z + offsetZ, class_2246.field_9996.method_9564())
                              );
                           if (this.selectionBuffer != null) {
                              this.selectionBuffer.close();
                           }

                           this.selectionBuffer = selection;
                           this.regionOffset = new class_2339(offsetX, offsetY, offsetZ);
                           this.regionOffset.method_10100(this.pendingAction.moveX, this.pendingAction.moveY, this.pendingAction.moveZ);
                           this.showTextInActionBar();
                           this.blockRegion = this.blockRegion.rotate(class_2351.field_11052, this.pendingAction.rotateY);
                           this.transformMatrix.rotateY(this.pendingAction.rotateY);
                           if (this.pendingAction.flipX) {
                              this.blockRegion = this.blockRegion.flip(class_2351.field_11048);
                              this.transformMatrix.flip(class_2351.field_11048);
                           }

                           if (this.pendingAction.flipY) {
                              this.blockRegion = this.blockRegion.flip(class_2351.field_11052);
                              this.transformMatrix.flip(class_2351.field_11052);
                           }

                           if (this.pendingAction.flipZ) {
                              this.blockRegion = this.blockRegion.flip(class_2351.field_11051);
                              this.transformMatrix.flip(class_2351.field_11051);
                           }

                           this.pendingAction.reset();
                        }
                     }
                  }
               );
         }
      }
   }

   @Override
   public boolean shouldRenderBlockOutline(class_2338 blockPos) {
      return this.regionOffset != null ? false : !this.selectionState.selectionContains(blockPos);
   }

   @Override
   public String getName() {
      return AxiomI18n.get("axiom.buildertool.move");
   }

   @Override
   public List<String> getKeyHints() {
      return this.regionOffset != null ? List.of("Ctrl+R - Rotate", "Ctrl+F - Flip") : List.of();
   }

   @Override
   public boolean canBeReset() {
      return this.selectionState.hasSelection() || this.regionOffset != null;
   }

   @Override
   public void reset(boolean apply) {
      if (apply && this.selectionState.hasSelection() && this.regionOffset != null) {
         this.apply();
      }

      this.selectionState.resetSelection();
      this.pendingCopyId = 0;
      this.pendingAction.reset();
      this.blockRegion = null;
      this.transformMatrix.identity();
      this.regionOffset = null;
      if (this.selectionBuffer != null) {
         this.selectionBuffer.close();
         this.selectionBuffer = null;
      }

      if (this.overridingChunkRender) {
         ChunkRenderOverrider.release("MoveBuilderTool");
         this.overridingChunkRender = false;
      }
   }

   @Override
   public BuilderToolSelectionState.Restore getSelectionRestore() {
      return this.selectionState.getSelectionRestore();
   }

   @Override
   public void applySelectionRestore(BuilderToolSelectionState.Restore restore) {
      this.selectionState.restoreFrom(restore);
   }

   @Override
   public EnumSet<AxiomPermission> requiredPermissions() {
      return EnumSet.of(AxiomPermission.BUILDERTOOL_MOVE, AxiomPermission.BUILD_SECTION);
   }
}

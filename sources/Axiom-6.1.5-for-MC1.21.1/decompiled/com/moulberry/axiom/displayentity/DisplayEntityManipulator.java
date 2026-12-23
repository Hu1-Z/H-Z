package com.moulberry.axiom.displayentity;

import com.mojang.brigadier.StringReader;
import com.moulberry.axiom.Axiom;
import com.moulberry.axiom.AxiomClient;
import com.moulberry.axiom.ClientEvents;
import com.moulberry.axiom.UserAction;
import com.moulberry.axiom.VersionUtils;
import com.moulberry.axiom.VersionUtilsClient;
import com.moulberry.axiom.custom_blocks.CustomBlockState;
import com.moulberry.axiom.custom_blocks.ServerCustomBlocks;
import com.moulberry.axiom.editor.EditorUI;
import com.moulberry.axiom.editor.keybinds.Keybinds;
import com.moulberry.axiom.exceptions.FaultyImplementationError;
import com.moulberry.axiom.gizmo.Gizmo;
import com.moulberry.axiom.hooks.ScreenRenderHook;
import com.moulberry.axiom.packets.AxiomServerboundDeleteEntity;
import com.moulberry.axiom.packets.AxiomServerboundManipulateEntity;
import com.moulberry.axiom.packets.AxiomServerboundSpawnEntity;
import com.moulberry.axiom.packets.SupportedProtocol;
import com.moulberry.axiom.render.AxiomWorldRenderContext;
import com.moulberry.axiom.screen.EditDisplayEntityScreen;
import com.moulberry.axiom.tools.Tool;
import com.moulberry.axiom.utils.ChatUtils;
import com.moulberry.axiom.utils.InputHelper;
import com.moulberry.axiom.utils.ItemStackDataHelper;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.function.Consumer;
import net.minecraft.class_124;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_1661;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2168;
import net.minecraft.class_2179;
import net.minecraft.class_2267;
import net.minecraft.class_2277;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_2487;
import net.minecraft.class_2509;
import net.minecraft.class_2520;
import net.minecraft.class_2561;
import net.minecraft.class_2583;
import net.minecraft.class_2680;
import net.minecraft.class_310;
import net.minecraft.class_3532;
import net.minecraft.class_3965;
import net.minecraft.class_4184;
import net.minecraft.class_4590;
import net.minecraft.class_5244;
import net.minecraft.class_634;
import net.minecraft.class_638;
import net.minecraft.class_7157;
import net.minecraft.class_746;
import net.minecraft.class_7733;
import net.minecraft.class_7924;
import net.minecraft.class_8113;
import net.minecraft.class_8150;
import net.minecraft.class_2350.class_2351;
import net.minecraft.class_239.class_240;
import net.minecraft.class_6880.class_6883;
import net.minecraft.class_8113.class_8114;
import net.minecraft.class_8113.class_8115;
import net.minecraft.class_8113.class_8118;
import net.minecraft.class_8113.class_8122;
import net.minecraft.class_8113.class_8123;
import net.minecraft.class_8113.class_8229;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public class DisplayEntityManipulator {
   private static Map<class_1297, Gizmo> gizmos = new HashMap<>();
   private static final Map<UUID, DisplayEntityManipulator.PendingUpdate> pendingUpdates = new HashMap<>();
   private static class_1297 activeEntity = null;
   private static boolean hoveredGizmoPart = false;
   private static Matrix4f overrideMatrix = null;
   private static int overrideMatrixTicks = 0;
   public static GizmoMode gizmoMode = GizmoMode.GLOBAL;
   private static final List<DisplayEntityManipulator.UndoState> undoStates = new ArrayList<>();
   private static final List<DisplayEntityManipulator.UndoState> redoStates = new ArrayList<>();
   private static boolean movementDirty = false;
   private static Matrix4f previewMultiplyTransformMatrix = null;

   public static void tick() {
      if (overrideMatrixTicks > 0) {
         overrideMatrixTicks--;
      }

      class_746 player = class_310.method_1551().field_1724;
      class_638 level = class_310.method_1551().field_1687;
      if (player != null
         && level != null
         && !EditorUI.isActive()
         && AxiomClient.isAxiomActive()
         && ClientEvents.serverSupportsProtocol(SupportedProtocol.MANIPULATE_ENTITY)
         && Axiom.configuration.entityManipulation.showDisplayEntities) {
         if (!pendingUpdates.isEmpty()) {
            List<AxiomServerboundManipulateEntity.ManipulateEntry> entries = new ArrayList<>();

            for (Entry<UUID, DisplayEntityManipulator.PendingUpdate> entry : pendingUpdates.entrySet()) {
               entries.add(new AxiomServerboundManipulateEntity.ManipulateEntry(entry.getKey(), entry.getValue().position, entry.getValue().mergeNbt));
            }

            new AxiomServerboundManipulateEntity(entries).send();
         }

         pendingUpdates.clear();
         class_238 aabb = player.method_5829().method_1014(Math.max(1, Axiom.configuration.entityManipulation.displayEntityRange));
         Map<class_1297, Gizmo> newGizmos = new HashMap<>();

         for (class_8113 display : level.method_18467(class_8113.class, aabb)) {
            if (!display.method_5765()) {
               if (AxiomClient.ignoredDisplayEntities.contains(display.method_5667())) {
                  if (display == activeEntity) {
                     activeEntity = null;
                  }

                  gizmos.remove(display);
               } else {
                  Gizmo oldGizmo = gizmos.get(display);
                  if (oldGizmo != null) {
                     if (!oldGizmo.isGrabbed() && overrideMatrixTicks == 0) {
                        oldGizmo.moveToVec(display.method_19538());
                     }

                     newGizmos.put(display, oldGizmo);
                  } else {
                     Gizmo gizmo = new Gizmo(display.method_19538());
                     gizmo.enableAxes = false;
                     gizmo.enableRotation = true;
                     gizmo.enableScale = true;
                     gizmo.rotationSnapRadians = (float)Math.toRadians(1.0);
                     gizmo.minVisualScale = 2.0F;
                     gizmo.translationSnapping = 16;
                     newGizmos.put(display, gizmo);
                  }
               }
            }
         }

         for (class_8150 interaction : level.method_18467(class_8150.class, aabb)) {
            if (!interaction.method_5765()) {
               if (AxiomClient.ignoredDisplayEntities.contains(interaction.method_5667())) {
                  if (interaction == activeEntity) {
                     activeEntity = null;
                  }

                  gizmos.remove(interaction);
               } else {
                  Gizmo oldGizmo = gizmos.get(interaction);
                  if (oldGizmo != null) {
                     if (!oldGizmo.isGrabbed() && overrideMatrixTicks == 0) {
                        oldGizmo.moveToVec(interaction.method_19538());
                     }

                     newGizmos.put(interaction, oldGizmo);
                  } else {
                     Gizmo gizmo = new Gizmo(interaction.method_19538());
                     gizmo.enableAxes = false;
                     gizmo.enableRotation = false;
                     gizmo.enableScale = true;
                     gizmo.minVisualScale = 2.0F;
                     gizmo.translationSnapping = 16;
                     gizmo.centerColour = 11005692;
                     newGizmos.put(interaction, gizmo);
                  }
               }
            }
         }

         if (activeEntity != null) {
            if (activeEntity.method_31481() || activeEntity.method_5765()) {
               newGizmos.remove(activeEntity);
               activeEntity = null;
               movementDirty = false;
               undoStates.clear();
               redoStates.clear();
            } else if (!newGizmos.containsKey(activeEntity)) {
               Gizmo gizmo = gizmos.get(activeEntity);
               if (gizmo != null) {
                  newGizmos.put(activeEntity, gizmo);
               } else {
                  activeEntity = null;
                  movementDirty = false;
                  undoStates.clear();
                  redoStates.clear();
               }
            }
         }

         gizmos = newGizmos;
      } else {
         if (activeEntity != null) {
            if (activeEntity.method_31481()) {
               gizmos.remove(activeEntity);
            } else {
               Gizmo gizmo = gizmos.get(activeEntity);
               if (gizmo != null) {
                  gizmo.enableAxes = false;
               }
            }

            activeEntity = null;
            movementDirty = false;
            undoStates.clear();
            redoStates.clear();
         }

         pendingUpdates.clear();
         gizmos.clear();
      }
   }

   public static void render(AxiomWorldRenderContext rc) {
      previewMultiplyTransformMatrix = null;
      hoveredGizmoPart = false;
      if (Axiom.configuration.entityManipulation.showDisplayEntities) {
         if (!EditorUI.isActive()) {
            class_243 lookDirection = Tool.getLookDirection();
            boolean isLeftDown = Axiom.configuration.entityManipulation.swapLeftRightClick ? Tool.isMouseDown(1) : Tool.isMouseDown(0);
            boolean isCtrlDown = InputHelper.isCtrlOrCmdDownRaw(class_310.method_1551().method_22683().method_4490());

            for (Entry<class_1297, Gizmo> entry : gizmos.entrySet()) {
               class_1297 entity = entry.getKey();
               Gizmo gizmo = entry.getValue();
               class_243 before = gizmo.getTargetVec();
               if (gizmo.enableAxes) {
                  if (entity instanceof class_8113 display && gizmoMode == GizmoMode.LOCAL) {
                     Matrix4f matrix4f = getTransformationMatrix(display);
                     Quaternionf orientation = calculateOrientation(display.method_49777(), display, new Quaternionf());
                     matrix4f.rotateLocal(orientation);
                     Quaternionf leftRot = new Quaternionf();
                     Quaternionf rightRot = new Quaternionf();
                     VersionUtils.legacySvdDecompose(matrix4f, new Vector3f(), leftRot, new Vector3f(), rightRot);
                     gizmo.localRotation = leftRot.mul(rightRot);
                     gizmo.setAxisDirections(true, true, true);
                  } else {
                     gizmo.localRotation = null;
                     gizmo.setAxisDirections(
                        rc.x() > gizmo.getTargetVec().field_1352, rc.y() > gizmo.getTargetVec().field_1351, rc.z() > gizmo.getTargetVec().field_1350
                     );
                  }
               }

               gizmo.update(rc.nanos(), lookDirection, isLeftDown, isCtrlDown, true);
               if (!class_310.method_1551().field_1705.field_2035.field_1690.field_1842) {
                  gizmo.render(rc, isCtrlDown);
               }

               if (gizmo.isHovered()) {
                  hoveredGizmoPart = true;
               }

               if (entity == activeEntity) {
                  if (gizmo.isGrabbed()) {
                     movementDirty = true;
                  }

                  Gizmo.GizmoRotation gizmoRotation = gizmo.peekGizmoRotation();
                  if (gizmoRotation != null && entity instanceof class_8113 display) {
                     Matrix4f matrix4f = getTransformationMatrix(display);
                     Quaternionf orientation = calculateOrientation(display.method_49777(), display, new Quaternionf());
                     matrix4f.rotateLocal(orientation);
                     applyGizmoRotation(matrix4f, gizmoRotation);
                     matrix4f.rotateLocal(orientation.invert());
                     Quaternionf leftRot = new Quaternionf();
                     Quaternionf rightRot = new Quaternionf();
                     VersionUtils.legacySvdDecompose(matrix4f, new Vector3f(), leftRot, new Vector3f(), rightRot);
                     Quaternionf quaternionf = leftRot.mul(rightRot);
                     Vector3f eulerAngles = new Vector3f();
                     float asinFactor = quaternionf.y * quaternionf.z - quaternionf.w * quaternionf.x;
                     if (asinFactor >= 0.49999997F) {
                        eulerAngles.x = -90.0F;
                     } else if (asinFactor <= -0.49999997F) {
                        eulerAngles.x = 90.0F;
                     } else {
                        eulerAngles.x = (float)Math.asin(-2.0F * asinFactor);
                        eulerAngles.x = (float)Math.toDegrees(eulerAngles.x);
                     }

                     eulerAngles.y = (float)Math.atan2(
                        quaternionf.x * quaternionf.z + quaternionf.y * quaternionf.w, 0.5F - quaternionf.y * quaternionf.y - quaternionf.x * quaternionf.x
                     );
                     eulerAngles.z = (float)Math.atan2(
                        quaternionf.y * quaternionf.x + quaternionf.w * quaternionf.z, 0.5F - quaternionf.x * quaternionf.x - quaternionf.z * quaternionf.z
                     );
                     eulerAngles.y = (float)Math.toDegrees(eulerAngles.y);
                     eulerAngles.z = (float)Math.toDegrees(eulerAngles.z);
                     if (eulerAngles.x <= 0.0F && eulerAngles.x > -0.01) {
                        eulerAngles.x = 0.0F;
                     }

                     if (eulerAngles.y <= 0.0F && eulerAngles.y > -0.01) {
                        eulerAngles.y = 0.0F;
                     }

                     if (eulerAngles.z <= 0.0F && eulerAngles.z > -0.01) {
                        eulerAngles.z = 0.0F;
                     }

                     String paddedRotationX = String.format("%.2f", eulerAngles.x);
                     String paddedRotationY = String.format("%.2f", eulerAngles.y);
                     String paddedRotationZ = String.format("%.2f", eulerAngles.z);
                     ScreenRenderHook.setOverlayText(
                        class_2561.method_43470("Rotation: ")
                           .method_27692(class_124.field_1054)
                           .method_10852(class_2561.method_43470(paddedRotationX + " ").method_27692(class_124.field_1061))
                           .method_10852(class_2561.method_43470(paddedRotationY + " ").method_27692(class_124.field_1060))
                           .method_10852(class_2561.method_43470(paddedRotationZ).method_27692(class_124.field_1075))
                     );
                  }

                  gizmoRotation = gizmo.popRotation();
                  if (gizmoRotation != null && entity instanceof class_8113 display) {
                     Map<UUID, Matrix4fc> transforms = new HashMap<>();
                     applyGizmoRotationToEntityRecursive(display, gizmoRotation, transforms);
                     movementDirty = false;
                     undoStates.add(new DisplayEntityManipulator.UndoState(gizmo.getTargetVec(), transforms, null, null));
                     if (undoStates.size() > 256) {
                        undoStates.remove(0);
                     }

                     redoStates.clear();
                  }

                  Gizmo.GizmoScale gizmoScale = gizmo.peekScale();
                  if (gizmoScale != null) {
                     if (entity instanceof class_8113 display) {
                        Matrix4f matrix4f = getTransformationMatrix(display);
                        Quaternionf orientation = calculateOrientation(display.method_49777(), display, new Quaternionf());
                        matrix4f.rotateLocal(orientation);
                        applyGizmoScale(matrix4f, gizmoScale);
                        matrix4f.rotateLocal(orientation.invert());
                        Vector3f scale = new Vector3f();
                        VersionUtils.legacySvdDecompose(matrix4f, new Vector3f(), new Quaternionf(), scale, new Quaternionf());
                        if (scale.x <= 0.0F && scale.x > -1.0E-4) {
                           scale.x = 0.0F;
                        }

                        if (scale.y <= 0.0F && scale.y > -1.0E-4) {
                           scale.y = 0.0F;
                        }

                        if (scale.z <= 0.0F && scale.z > -1.0E-4) {
                           scale.z = 0.0F;
                        }

                        String paddedScaleX = String.format("%.4f", scale.x);
                        String paddedScaleY = String.format("%.4f", scale.y);
                        String paddedScaleZ = String.format("%.4f", scale.z);
                        ScreenRenderHook.setOverlayText(
                           class_2561.method_43470("Scale: ")
                              .method_27692(class_124.field_1054)
                              .method_10852(class_2561.method_43470(paddedScaleX + " ").method_27692(class_124.field_1061))
                              .method_10852(class_2561.method_43470(paddedScaleY + " ").method_27692(class_124.field_1060))
                              .method_10852(class_2561.method_43470(paddedScaleZ).method_27692(class_124.field_1075))
                        );
                     } else if (entity instanceof class_8150 interaction) {
                        float width = interaction.method_49116() * gizmoScale.getScaleXZ();
                        float height = interaction.method_49117() * gizmoScale.getScaleY();
                        if (!InputHelper.isShiftDownRaw(class_310.method_1551().method_22683().method_4490())) {
                           if (gizmoScale.getScaleXZ() != 1.0F) {
                              width = Math.round(width * 16.0F) / 16.0F;
                           }

                           if (gizmoScale.getScaleY() != 1.0F) {
                              height = Math.round(height * 16.0F) / 16.0F;
                           }
                        }

                        if (width <= 0.0F && width > -1.0E-4) {
                           width = 0.0F;
                        }

                        if (height <= 0.0F && height > -1.0E-4) {
                           height = 0.0F;
                        }

                        String paddedWidth = String.format("%.4f", width);
                        String paddedHeight = String.format("%.4f", height);
                        ScreenRenderHook.setOverlayText(
                           class_2561.method_43470("Size: ")
                              .method_27692(class_124.field_1054)
                              .method_10852(class_2561.method_43470(paddedWidth + " ").method_27692(class_124.field_1061))
                              .method_10852(class_2561.method_43470(paddedHeight + " ").method_27692(class_124.field_1060))
                        );
                     }
                  }

                  gizmoScale = gizmo.popScale();
                  if (gizmoScale != null && !gizmoScale.isIdentity()) {
                     if (entity instanceof class_8113 display) {
                        Map<UUID, Matrix4fc> transforms = new HashMap<>();
                        applyGizmoScaleToEntityRecursive(display, gizmoScale, transforms);
                        movementDirty = false;
                        undoStates.add(new DisplayEntityManipulator.UndoState(gizmo.getTargetVec(), transforms, null, null));
                        if (undoStates.size() > 256) {
                           undoStates.remove(0);
                        }

                        redoStates.clear();
                     } else if (entity instanceof class_8150 interaction) {
                        class_2487 root = new class_2487();
                        float width = interaction.method_49116() * gizmoScale.getScaleXZ();
                        float height = interaction.method_49117() * gizmoScale.getScaleY();
                        if (!InputHelper.isShiftDownRaw(class_310.method_1551().method_22683().method_4490())) {
                           if (gizmoScale.getScaleXZ() != 1.0F) {
                              width = Math.round(width * 16.0F) / 16.0F;
                           }

                           if (gizmoScale.getScaleY() != 1.0F) {
                              height = Math.round(height * 16.0F) / 16.0F;
                           }
                        }

                        root.method_10548("width", width);
                        root.method_10548("height", height);
                        DisplayEntityManipulator.PendingUpdate pendingUpdate = pendingUpdates.computeIfAbsent(
                           interaction.method_5667(), k -> new DisplayEntityManipulator.PendingUpdate()
                        );
                        pendingUpdate.mergeNbt = pendingUpdate.mergeNbt.method_10543(root);
                        movementDirty = false;
                        undoStates.add(new DisplayEntityManipulator.UndoState(gizmo.getTargetVec(), new HashMap<>(), width, height));
                        if (undoStates.size() > 256) {
                           undoStates.remove(0);
                        }

                        redoStates.clear();
                     }
                  }

                  class_243 position = gizmo.getTargetVec();
                  if (!position.equals(before)) {
                     applyTeleport(entity, position);
                     String paddedPositionX = String.format("%.4f", position.field_1352);
                     String paddedPositionY = String.format("%.4f", position.field_1351);
                     String paddedPositionZ = String.format("%.4f", position.field_1350);
                     ScreenRenderHook.setOverlayText(
                        class_2561.method_43470("Position: ")
                           .method_27692(class_124.field_1054)
                           .method_10852(class_2561.method_43470(paddedPositionX + " ").method_27692(class_124.field_1061))
                           .method_10852(class_2561.method_43470(paddedPositionY + " ").method_27692(class_124.field_1060))
                           .method_10852(class_2561.method_43470(paddedPositionZ).method_27692(class_124.field_1075))
                     );
                  }

                  if (movementDirty && !gizmo.isGrabbed()) {
                     movementDirty = false;
                     addTranslationUndoState(position);
                  }
               }
            }
         }
      }
   }

   private static void addTranslationUndoState(class_243 position) {
      DisplayEntityManipulator.UndoState first = undoStates.get(undoStates.size() - 1);
      if (!first.position.equals(position)) {
         if (undoStates.size() >= 2) {
            DisplayEntityManipulator.UndoState second = undoStates.get(undoStates.size() - 2);
            boolean merge = false;
            if (first.position.field_1352 == position.field_1352
               && first.position.field_1351 == position.field_1351
               && second.position.field_1352 == position.field_1352
               && second.position.field_1351 == position.field_1351) {
               merge = Math.abs(first.position.field_1350 - position.field_1350) < 1.0 && Math.abs(second.position.field_1350 - position.field_1350) < 1.0;
            } else if (first.position.field_1352 == position.field_1352
               && first.position.field_1350 == position.field_1350
               && second.position.field_1352 == position.field_1352
               && second.position.field_1350 == position.field_1350) {
               merge = Math.abs(first.position.field_1351 - position.field_1351) < 1.0 && Math.abs(second.position.field_1351 - position.field_1351) < 1.0;
            } else if (first.position.field_1351 == position.field_1351
               && first.position.field_1350 == position.field_1350
               && second.position.field_1351 == position.field_1351
               && second.position.field_1350 == position.field_1350) {
               merge = Math.abs(first.position.field_1352 - position.field_1352) < 1.0 && Math.abs(second.position.field_1352 - position.field_1352) < 1.0;
            }

            if (merge) {
               undoStates.set(
                  undoStates.size() - 1,
                  new DisplayEntityManipulator.UndoState(position, first.transformations, first.interactionWidth, first.interactionHeight)
               );
               redoStates.clear();
               return;
            }
         }

         undoStates.add(new DisplayEntityManipulator.UndoState(position, first.transformations, first.interactionWidth, first.interactionHeight));
         if (undoStates.size() > 256) {
            undoStates.remove(0);
         }

         redoStates.clear();
      }
   }

   public static void disableActive() {
      if (activeEntity != null) {
         Gizmo gizmo = gizmos.get(activeEntity);
         if (gizmo != null) {
            gizmo.enableAxes = false;
         }

         activeEntity = null;
         movementDirty = false;
         undoStates.clear();
         redoStates.clear();
      }
   }

   public static void deleteActive() {
      if (activeEntity instanceof class_8113 display) {
         DisplayEntityHelper.killRecursive(display);
      } else if (activeEntity != null) {
         new AxiomServerboundDeleteEntity(List.of(activeEntity.method_5667())).send();
      }

      disableActive();
   }

   public static void onEntityRemoved(class_1297 entity) {
      if (activeEntity == entity) {
         disableActive();
      }
   }

   @Nullable
   public static class_8113 getActiveDisplayEntity() {
      return activeEntity instanceof class_8113 display ? display : null;
   }

   public static boolean hasActiveGizmo() {
      return activeEntity != null;
   }

   public static boolean hasGrabbedNotCenterGizmo() {
      if (activeEntity == null) {
         return false;
      }

      Gizmo gizmo = gizmos.get(activeEntity);
      return gizmo == null ? false : gizmo.isGrabbed() && !gizmo.isCenterGrabbed();
   }

   public static boolean hoveredGizmoPart() {
      return hoveredGizmoPart;
   }

   public static boolean canUndo() {
      return undoStates.size() >= 2;
   }

   public static boolean canRedo() {
      return redoStates.size() >= 1;
   }

   private static Matrix4f getPreviewMultiplyTransformMatrix() {
      if (previewMultiplyTransformMatrix != null) {
         return previewMultiplyTransformMatrix;
      }

      if (activeEntity instanceof class_8113 activeDisplay) {
         class_8229 var9 = activeDisplay.method_49777();
         Gizmo gizmo = gizmos.get(activeEntity);
         if (gizmo != null && gizmo.isGrabbed()) {
            Matrix4f oldMatrix = new Matrix4f(((class_4590)var9.comp_1328().method_48888(1.0F)).method_22936());
            Matrix4f matrix4f = new Matrix4f(oldMatrix);
            Quaternionf orientation = calculateOrientation(var9, activeDisplay, new Quaternionf());
            Quaternionf invertedOrientation = new Quaternionf(orientation).invert();
            Gizmo.GizmoRotation peekedRotation = gizmo.peekGizmoRotation();
            if (peekedRotation != null) {
               matrix4f.rotateLocal(orientation);
               applyGizmoRotation(matrix4f, peekedRotation);
               matrix4f.rotateLocal(invertedOrientation);
            }

            Gizmo.GizmoScale peekedScale = gizmo.peekScale();
            if (peekedScale != null) {
               matrix4f.rotateLocal(orientation);
               applyGizmoScale(matrix4f, peekedScale);
               matrix4f.rotateLocal(invertedOrientation);
            }

            overrideMatrixTicks = 10;
            overrideMatrix = new Matrix4f(matrix4f);
            previewMultiplyTransformMatrix = matrix4f.mul(oldMatrix.invert());
            return previewMultiplyTransformMatrix;
         } else if (overrideMatrixTicks > 0) {
            Matrix4f oldMatrix = new Matrix4f(((class_4590)var9.comp_1328().method_48888(1.0F)).method_22936());
            Matrix4f newMatrix = overrideMatrix == null
               ? new Matrix4f(((class_4590)var9.comp_1328().method_48888(1.0F)).method_22936())
               : new Matrix4f(overrideMatrix);
            previewMultiplyTransformMatrix = newMatrix.mul(oldMatrix.invert());
            return previewMultiplyTransformMatrix;
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   public static class_8229 getModifiedRenderState(class_8113 display) {
      if (activeEntity instanceof class_8113 activeDisplay) {
         if (activeDisplay.method_49777() == null) {
            return display.method_49777();
         }

         class_1297 root = display.method_5668();
         if (root != activeEntity) {
            return display.method_49777();
         }

         class_8229 oldRenderState = display.method_49777();
         if (oldRenderState == null) {
            return null;
         }

         Matrix4f transformBy = getPreviewMultiplyTransformMatrix();
         if (transformBy == null) {
            return oldRenderState;
         }

         Matrix4f matrix4f = new Matrix4f(((class_4590)oldRenderState.comp_1328().method_48888(1.0F)).method_22936());
         Quaternionf parentOrientation = calculateOrientation(activeDisplay.method_49777(), activeDisplay, new Quaternionf());
         Quaternionf parentInvertedOrientation = new Quaternionf(parentOrientation).invert();
         Quaternionf orientation = calculateOrientation(oldRenderState, display, new Quaternionf());
         Quaternionf invertedOrientation = new Quaternionf(orientation).invert();
         matrix4f.rotateLocal(orientation);
         matrix4f.rotateLocal(parentInvertedOrientation);
         matrix4f.mulLocal(transformBy);
         matrix4f.rotateLocal(parentOrientation);
         matrix4f.rotateLocal(invertedOrientation);
         Gizmo gizmo = gizmos.get(activeEntity);
         if (gizmo != null) {
            float partial = VersionUtilsClient.getPartialTick(class_310.method_1551());
            double x = class_3532.method_16436(partial, display.field_6038, display.method_23317());
            double y = class_3532.method_16436(partial, display.field_5971, display.method_23318());
            double z = class_3532.method_16436(partial, display.field_5989, display.method_23321());
            class_243 interpPosition = gizmo.getInterpPosition();
            matrix4f.rotateLocal(orientation);
            matrix4f.translateLocal((float)(interpPosition.field_1352 - x), (float)(interpPosition.field_1351 - y), (float)(interpPosition.field_1350 - z));
            matrix4f.rotateLocal(invertedOrientation);
         }

         class_8118<class_4590> transformation = class_8118.constant(VersionUtils.helperTransformationNew(matrix4f));
         return new class_8229(
            transformation,
            oldRenderState.comp_1329(),
            oldRenderState.comp_1330(),
            oldRenderState.comp_1331(),
            oldRenderState.comp_1332(),
            oldRenderState.comp_1333()
         );
      } else {
         return display.method_49777();
      }
   }

   private static Quaternionf calculateOrientation(class_8229 renderState, class_8113 display, Quaternionf quaternionf) {
      return renderState == null ? quaternionf : calculateOrientation(renderState.comp_1329(), display, quaternionf);
   }

   private static Quaternionf calculateOrientation(class_8114 billboardConstraints, class_8113 display, Quaternionf quaternionf) {
      if (billboardConstraints == null) {
         return quaternionf;
      }

      class_4184 camera = class_310.method_1551().method_1561().field_4686;

      return switch (billboardConstraints) {
         case field_42406 -> quaternionf.rotationYXZ(
            (float) (-Math.PI / 180.0) * display.method_36454(), (float) (Math.PI / 180.0) * display.method_36455(), 0.0F
         );
         case field_42408 -> quaternionf.rotationYXZ(
            (float) (-Math.PI / 180.0) * display.method_36454(), (float) (Math.PI / 180.0) * -camera.method_19329(), 0.0F
         );
         case field_42407 -> quaternionf.rotationYXZ(
            (float) (-Math.PI / 180.0) * (camera.method_19330() - 180.0F), (float) (Math.PI / 180.0) * display.method_36455(), 0.0F
         );
         case field_42409 -> quaternionf.rotationYXZ(
            (float) (-Math.PI / 180.0) * (camera.method_19330() - 180.0F), (float) (Math.PI / 180.0) * -camera.method_19329(), 0.0F
         );
         default -> throw new IncompatibleClassChangeError();
      };
   }

   private static void applyGizmoRotationToEntityRecursive(class_8113 display, Gizmo.GizmoRotation gizmoRotation, Map<UUID, Matrix4fc> transforms) {
      if (!display.method_31481()) {
         Matrix4f originalMatrix = getTransformationMatrix(display);
         Matrix4f newMatrix = new Matrix4f(originalMatrix);
         int billboardId = (Byte)display.method_5841().method_12789(class_8113.field_42368);
         class_8114 billboardConstraints = (class_8114)class_8114.field_42411.apply(billboardId);
         Quaternionf orientation = calculateOrientation(billboardConstraints, display, new Quaternionf());
         Quaternionf invertedOrientation = new Quaternionf(orientation).invert();
         newMatrix.rotateLocal(orientation);
         applyGizmoRotation(newMatrix, gizmoRotation);
         newMatrix.rotateLocal(invertedOrientation);
         transforms.put(display.method_5667(), new Matrix4f(newMatrix));
         class_4590 transformation = VersionUtils.helperTransformationNew(newMatrix);
         transformation.method_22937();
         class_4590.field_42532.encodeStart(class_2509.field_11560, transformation).result().ifPresent(createTagConsumer(display.method_5667()));
         Matrix4f childTransform = newMatrix.mul(originalMatrix.invert());

         for (class_1297 passenger : display.method_5685()) {
            if (passenger instanceof class_8113 display1) {
               transformSelfAndChildren(display1, childTransform, orientation, invertedOrientation, transforms);
            }
         }
      }
   }

   private static Consumer<class_2520> createTagConsumer(UUID uuid) {
      return tag -> {
         class_2487 root = new class_2487();
         root.method_10566("transformation", tag);
         DisplayEntityManipulator.PendingUpdate pendingUpdate = pendingUpdates.computeIfAbsent(uuid, k -> new DisplayEntityManipulator.PendingUpdate());
         pendingUpdate.mergeNbt = pendingUpdate.mergeNbt.method_10543(root);
      };
   }

   private static void applyGizmoScaleToEntityRecursive(class_8113 display, Gizmo.GizmoScale gizmoScale, Map<UUID, Matrix4fc> transforms) {
      if (!display.method_31481()) {
         Matrix4f originalMatrix = getTransformationMatrix(display);
         Matrix4f newMatrix = new Matrix4f(originalMatrix);
         int billboardId = (Byte)display.method_5841().method_12789(class_8113.field_42368);
         class_8114 billboardConstraints = (class_8114)class_8114.field_42411.apply(billboardId);
         Quaternionf orientation = calculateOrientation(billboardConstraints, display, new Quaternionf());
         Quaternionf invertedOrientation = new Quaternionf(orientation).invert();
         newMatrix.rotateLocal(orientation);
         applyGizmoScale(newMatrix, gizmoScale);
         newMatrix.rotateLocal(invertedOrientation);
         transforms.put(display.method_5667(), new Matrix4f(newMatrix));
         class_4590 transformation = VersionUtils.helperTransformationNew(newMatrix);
         transformation.method_22937();
         class_4590.field_42532.encodeStart(class_2509.field_11560, transformation).result().ifPresent(createTagConsumer(display.method_5667()));
         Matrix4f childTransform = newMatrix.mul(originalMatrix.invert());

         for (class_1297 passenger : display.method_5685()) {
            if (passenger instanceof class_8113 display1) {
               transformSelfAndChildren(display1, childTransform, orientation, invertedOrientation, transforms);
            }
         }
      }
   }

   private static void transformSelfAndChildren(
      class_8113 display, Matrix4f transform, Quaternionf parentOrientation, Quaternionf parentInvertedOrientation, Map<UUID, Matrix4fc> transforms
   ) {
      for (class_1297 passenger : display.method_5685()) {
         if (passenger instanceof class_8113 display1) {
            transformSelfAndChildren(display1, transform, parentOrientation, parentInvertedOrientation, transforms);
         }
      }

      if (!display.method_31481()) {
         Matrix4f matrix4f = getTransformationMatrix(display);
         int billboardId = (Byte)display.method_5841().method_12789(class_8113.field_42368);
         class_8114 billboardConstraints = (class_8114)class_8114.field_42411.apply(billboardId);
         Quaternionf orientation = calculateOrientation(billboardConstraints, display, new Quaternionf());
         Quaternionf invertedOrientation = new Quaternionf(orientation).invert();
         matrix4f.rotateLocal(orientation);
         matrix4f.rotateLocal(parentInvertedOrientation);
         matrix4f.mulLocal(transform);
         matrix4f.rotateLocal(parentOrientation);
         matrix4f.rotateLocal(invertedOrientation);
         transforms.put(display.method_5667(), new Matrix4f(matrix4f));
         class_4590 transformation = VersionUtils.helperTransformationNew(matrix4f);
         transformation.method_22937();
         class_4590.field_42532.encodeStart(class_2509.field_11560, transformation).result().ifPresent(createTagConsumer(display.method_5667()));
      }
   }

   private static void transformSelfAndChildren(class_8113 display, Map<UUID, Matrix4fc> transforms) {
      for (class_1297 passenger : display.method_5685()) {
         if (passenger instanceof class_8113 display1) {
            transformSelfAndChildren(display1, transforms);
         }
      }

      if (!display.method_31481()) {
         Matrix4fc matrix4f = transforms.get(display.method_5667());
         if (matrix4f == null) {
            return;
         }

         class_4590 transformation = VersionUtils.helperTransformationNew(matrix4f);
         transformation.method_22937();
         class_4590.field_42532.encodeStart(class_2509.field_11560, transformation).result().ifPresent(createTagConsumer(display.method_5667()));
      }
   }

   public static Matrix4f getTransformationMatrix(class_8113 display) {
      Vector3fc translation = (Vector3fc)display.method_5841().method_12789(class_8113.field_42401);
      Quaternionfc left = (Quaternionfc)display.method_5841().method_12789(class_8113.field_42403);
      Vector3fc scale = (Vector3fc)display.method_5841().method_12789(class_8113.field_42402);
      Quaternionfc right = (Quaternionfc)display.method_5841().method_12789(class_8113.field_42367);
      Matrix4f matrix = new Matrix4f();
      matrix.translate(translation);
      matrix.rotate(left);
      matrix.scale(scale);
      matrix.rotate(right);
      return matrix;
   }

   private static void applyGizmoRotation(Matrix4f matrix4f, Gizmo.GizmoRotation gizmoRotation) {
      Vector3f translation = new Vector3f();
      Quaternionf leftRotation = new Quaternionf();
      Vector3f scale = new Vector3f();
      Quaternionf rightRotation = new Quaternionf();
      VersionUtils.legacySvdDecompose(matrix4f, translation, leftRotation, scale, rightRotation);
      Quaternionf totalRotation = new Quaternionf();
      totalRotation.mul(leftRotation);
      totalRotation.mul(rightRotation);
      Quaternionf oldRotation = new Quaternionf(totalRotation);
      if (gizmoMode == GizmoMode.LOCAL) {
         switch (gizmoRotation.axis()) {
            case field_11048:
               totalRotation.rotateX(gizmoRotation.radians());
               break;
            case field_11052:
               totalRotation.rotateY(gizmoRotation.radians());
               break;
            case field_11051:
               totalRotation.rotateZ(gizmoRotation.radians());
         }
      } else {
         switch (gizmoRotation.axis()) {
            case field_11048:
               totalRotation.rotateLocalX(gizmoRotation.radians());
               break;
            case field_11052:
               totalRotation.rotateLocalY(gizmoRotation.radians());
               break;
            case field_11051:
               totalRotation.rotateLocalZ(gizmoRotation.radians());
         }
      }

      if (!InputHelper.isShiftDownRaw(class_310.method_1551().method_22683().method_4490())) {
         float sinX = -2.0F * (totalRotation.y * totalRotation.z - totalRotation.w * totalRotation.x);
         boolean useAlternative = sinX <= -0.999 || sinX >= 0.999;
         Vector3f eulerAngles = new Vector3f();
         if (useAlternative) {
            totalRotation.getEulerAnglesXYZ(eulerAngles);
         } else {
            totalRotation.getEulerAnglesYXZ(eulerAngles);
         }

         eulerAngles.x = (float)Math.toRadians((float)Math.round(Math.toDegrees(eulerAngles.x) * 10.0) / 10.0F);
         eulerAngles.y = (float)Math.toRadians((float)Math.round(Math.toDegrees(eulerAngles.y) * 10.0) / 10.0F);
         eulerAngles.z = (float)Math.toRadians((float)Math.round(Math.toDegrees(eulerAngles.z) * 10.0) / 10.0F);
         totalRotation.identity();
         if (useAlternative) {
            totalRotation.rotateXYZ(eulerAngles.x, eulerAngles.y, eulerAngles.z);
         } else {
            totalRotation.rotateYXZ(eulerAngles.y, eulerAngles.x, eulerAngles.z);
         }
      }

      oldRotation.transformInverse(translation);
      totalRotation.transform(translation);
      Quaternionf newLeftRotation = totalRotation.div(rightRotation);
      Matrix4f newMatrix = new Matrix4f();
      newMatrix.translate(translation);
      newMatrix.rotate(newLeftRotation);
      newMatrix.scale(scale);
      newMatrix.rotate(rightRotation);
      matrix4f.set(newMatrix);
   }

   private static void applyTeleport(class_1297 entity, class_243 position) {
      Gizmo gizmo = gizmos.get(entity);
      if (gizmo != null) {
         gizmo.moveToVec(position);
      }

      DisplayEntityManipulator.PendingUpdate pendingUpdate = pendingUpdates.computeIfAbsent(
         entity.method_5667(), k -> new DisplayEntityManipulator.PendingUpdate()
      );
      pendingUpdate.position = position;
   }

   private static void applyGizmoScale(Matrix4f matrix4f, Gizmo.GizmoScale gizmoScale) {
      boolean doHinting = !InputHelper.isShiftDownRaw(class_310.method_1551().method_22683().method_4490());
      if (gizmoScale.scaleAll()) {
         if (gizmoMode == GizmoMode.LOCAL) {
            float axis = switch (gizmoScale.axis()) {
               case field_11048 -> (float)Math.sqrt(matrix4f.m00() * matrix4f.m00() + matrix4f.m01() * matrix4f.m01() + matrix4f.m02() * matrix4f.m02());
               case field_11052 -> (float)Math.sqrt(matrix4f.m10() * matrix4f.m10() + matrix4f.m11() * matrix4f.m11() + matrix4f.m12() * matrix4f.m12());
               case field_11051 -> (float)Math.sqrt(matrix4f.m20() * matrix4f.m20() + matrix4f.m21() * matrix4f.m21() + matrix4f.m22() * matrix4f.m22());
               default -> throw new FaultyImplementationError();
            };
            if (axis == 0.0F) {
               axis = 1.0F;
            }

            float scale;
            if (axis < 1.0F && gizmoScale.scale() > 1.0F) {
               scale = (gizmoScale.scale() - 1.0F) / axis + 1.0F;
            } else {
               scale = gizmoScale.scale();
            }

            if (doHinting) {
               scale = Math.round(axis * scale * 16.0F) / 16.0F / axis;
            }

            if (scale < 1.0E-4 / axis) {
               scale = 1.0E-4F / axis;
            }

            matrix4f.scale(scale, scale, scale);
         } else {
            float var9 = switch (gizmoScale.axis()) {
               case field_11048 -> (float)Math.sqrt(matrix4f.m00() * matrix4f.m00() + matrix4f.m10() * matrix4f.m10() + matrix4f.m20() * matrix4f.m20());
               case field_11052 -> (float)Math.sqrt(matrix4f.m01() * matrix4f.m01() + matrix4f.m11() * matrix4f.m11() + matrix4f.m21() * matrix4f.m21());
               case field_11051 -> (float)Math.sqrt(matrix4f.m02() * matrix4f.m02() + matrix4f.m12() * matrix4f.m12() + matrix4f.m22() * matrix4f.m22());
               default -> throw new FaultyImplementationError();
            };
            if (var9 == 0.0F) {
               var9 = 1.0F;
            }

            float scale;
            if (var9 < 1.0F && gizmoScale.scale() > 1.0F) {
               scale = (gizmoScale.scale() - 1.0F) / var9 + 1.0F;
            } else {
               scale = gizmoScale.scale();
            }

            if (doHinting) {
               scale = Math.round(var9 * scale * 16.0F) / 16.0F / var9;
            }

            if (scale < 1.0E-4 / var9) {
               scale = 1.0E-4F / var9;
            }

            matrix4f.scaleLocal(scale, scale, scale);
         }
      } else {
         class_2351 axis = gizmoScale.axis();
         if (gizmoMode == GizmoMode.LOCAL) {
            float a = matrix4f.get(axis.ordinal(), 0);
            float b = matrix4f.get(axis.ordinal(), 1);
            float c = matrix4f.get(axis.ordinal(), 2);
            float oldScale = (float)Math.sqrt(a * a + b * b + c * c);
            if (oldScale == 0.0F) {
               oldScale = 1.0F;
            }

            float scale;
            if (oldScale < 1.0F && gizmoScale.scale() > 1.0F) {
               scale = (gizmoScale.scale() - 1.0F) / oldScale + 1.0F;
            } else {
               scale = gizmoScale.scale();
            }

            if (doHinting) {
               scale = Math.round(oldScale * scale * 16.0F) / 16.0F / oldScale;
            }

            if (scale < 1.0E-4 / oldScale) {
               scale = 1.0E-4F / oldScale;
            }

            matrix4f.scale((float)axis.method_10172(scale, 1.0, 1.0), (float)axis.method_10172(1.0, scale, 1.0), (float)axis.method_10172(1.0, 1.0, scale));
         } else {
            float a = matrix4f.get(0, axis.ordinal());
            float b = matrix4f.get(1, axis.ordinal());
            float c = matrix4f.get(2, axis.ordinal());
            float oldScale = (float)Math.sqrt(a * a + b * b + c * c);
            if (oldScale == 0.0F) {
               oldScale = 1.0F;
            }

            float scale;
            if (oldScale < 1.0F && gizmoScale.scale() > 1.0F) {
               scale = (gizmoScale.scale() - 1.0F) / oldScale + 1.0F;
            } else {
               scale = gizmoScale.scale();
            }

            if (doHinting) {
               scale = Math.round(oldScale * scale * 16.0F) / 16.0F / oldScale;
            }

            if (scale < 1.0E-4 / oldScale) {
               scale = 1.0E-4F / oldScale;
            }

            matrix4f.scaleLocal((float)axis.method_10172(scale, 1.0, 1.0), (float)axis.method_10172(1.0, scale, 1.0), (float)axis.method_10172(1.0, 1.0, scale));
         }
      }
   }

   public static List<String> getKeyHints() {
      List<String> keyHints = new ArrayList<>();
      keyHints.add("RMB - Edit/Move");
      keyHints.add("Scroll - Nudge");
      Gizmo gizmo = gizmos.get(activeEntity);
      if (gizmo != null && gizmo.isGrabbed()) {
         if (gizmo.isScaleGrabbed()) {
            keyHints.add("Hold Ctrl - Scale All");
         } else {
            keyHints.add("Hold Ctrl - Inc Snapping");
         }

         keyHints.add("Hold Shift - No Snapping");
      }

      keyHints.add(Keybinds.COPY_INGAME.shortKeyIdentifier() + " - Copy");
      keyHints.add("Delete - Remove");
      boolean canUndo = canUndo();
      boolean canRedo = canRedo();
      if (canUndo && canRedo) {
         keyHints.add("Ctrl+Z/Y - Undo/Redo");
      } else if (canUndo) {
         keyHints.add("Ctrl+Z - Undo");
      } else if (canRedo) {
         keyHints.add("Ctrl+Y - Redo");
      }

      return keyHints;
   }

   public static UserAction.ActionResult callAction(UserAction userAction, Object object) {
      if (EditorUI.isActive() || !AxiomClient.isAxiomActive()) {
         return UserAction.ActionResult.NOT_HANDLED;
      }

      if (userAction == UserAction.PASTE) {
         String clipboard = class_310.method_1551().field_1774.method_1460();
         if (clipboard != null && clipboard.startsWith("/summon")) {
            StringReader stringReader = new StringReader(clipboard.substring("/summon".length()).trim());
            class_634 connection = class_310.method_1551().method_1562();
            class_746 player = class_310.method_1551().field_1724;
            if (connection != null && player != null) {
               class_7157 buildContext = class_7157.method_46722(connection.method_29091(), connection.method_45735());

               try {
                  stringReader.skipWhitespace();
                  class_7733<class_1299<?>> resourceArgument = class_7733.method_45603(buildContext, class_7924.field_41266);
                  class_6883<class_1299<?>> entity = resourceArgument.method_45600(stringReader);
                  stringReader.skipWhitespace();
                  class_243 position;
                  if (stringReader.canRead()) {
                     class_2267 coordinates = class_2277.method_9737().method_9738(stringReader);
                     int permissionSet = 2;
                     class_2168 commandSourceStack = new class_2168(
                        null, player.method_19538(), player.method_5802(), null, permissionSet, null, class_5244.field_39003, null, player
                     );
                     position = coordinates.method_9708(commandSourceStack);
                  } else {
                     position = player.method_19538();
                  }

                  stringReader.skipWhitespace();
                  class_2487 compoundTag;
                  if (stringReader.canRead()) {
                     compoundTag = class_2179.method_9284().method_9286(stringReader);
                  } else {
                     compoundTag = new class_2487();
                  }

                  compoundTag.method_10582("id", entity.method_40237().method_29177().toString());
                  new AxiomServerboundSpawnEntity(
                        List.of(new AxiomServerboundSpawnEntity.SpawnEntry(UUID.randomUUID(), position, 0.0F, 0.0F, null, compoundTag))
                     )
                     .send();
                  ChatUtils.info("Pasted entity");
                  disableActive();
                  return UserAction.ActionResult.USED_STOP;
               } catch (Exception e) {
                  e.printStackTrace();
                  return UserAction.ActionResult.NOT_HANDLED;
               }
            } else {
               return UserAction.ActionResult.NOT_HANDLED;
            }
         } else {
            return UserAction.ActionResult.NOT_HANDLED;
         }
      } else {
         if (!Axiom.configuration.entityManipulation.showDisplayEntities) {
            return UserAction.ActionResult.NOT_HANDLED;
         }

         switch (userAction) {
            case COPY:
               if (tryCopyToClipboard()) {
                  return UserAction.ActionResult.USED_STOP;
               }

               return UserAction.ActionResult.NOT_HANDLED;
            case UNDO:
               if (activeEntity != null) {
                  Gizmo gizmo = gizmos.get(activeEntity);
                  if (gizmo != null && gizmo.isGrabbed()) {
                     return UserAction.ActionResult.USED_STOP;
                  }

                  if (undoStates.size() >= 2) {
                     DisplayEntityManipulator.UndoState current = undoStates.remove(undoStates.size() - 1);
                     redoStates.add(current);
                     DisplayEntityManipulator.UndoState head = undoStates.get(undoStates.size() - 1);
                     applyUndoStateToActiveEntity(head, current);
                     overrideMatrixTicks = 10;
                     overrideMatrix = null;
                  }

                  return UserAction.ActionResult.USED_STOP;
               }

               return UserAction.ActionResult.NOT_HANDLED;
            case REDO:
               if (activeEntity != null) {
                  Gizmo gizmo = gizmos.get(activeEntity);
                  if (gizmo != null && gizmo.isGrabbed()) {
                     return UserAction.ActionResult.USED_STOP;
                  }

                  if (redoStates.size() >= 1) {
                     DisplayEntityManipulator.UndoState current = undoStates.get(undoStates.size() - 1);
                     DisplayEntityManipulator.UndoState head = redoStates.remove(redoStates.size() - 1);
                     undoStates.add(head);
                     applyUndoStateToActiveEntity(head, current);
                     overrideMatrixTicks = 10;
                     overrideMatrix = null;
                  }

                  return UserAction.ActionResult.USED_STOP;
               }

               return UserAction.ActionResult.NOT_HANDLED;
            case SCROLL:
               if (activeEntity != null) {
                  UserAction.ScrollAmount amount = (UserAction.ScrollAmount)object;
                  Gizmo gizmo = gizmos.get(activeEntity);
                  class_243 look = Tool.getLookDirection();
                  if (gizmo != null && look != null) {
                     boolean isCtrlDown = InputHelper.isCtrlOrCmdDownRaw(class_310.method_1551().method_22683().method_4490());
                     gizmo.handleScroll(amount.scrollX(), amount.scrollY(), isCtrlDown, look);
                     applyTeleport(activeEntity, gizmo.getTargetVec());
                     movementDirty = true;
                     String paddedPositionX = String.format("%.4f", gizmo.getTargetVec().field_1352);
                     String paddedPositionY = String.format("%.4f", gizmo.getTargetVec().field_1351);
                     String paddedPositionZ = String.format("%.4f", gizmo.getTargetVec().field_1350);
                     ScreenRenderHook.setOverlayText(
                        class_2561.method_43470("Position: ")
                           .method_27692(class_124.field_1054)
                           .method_10852(class_2561.method_43470(paddedPositionX + " ").method_27692(class_124.field_1061))
                           .method_10852(class_2561.method_43470(paddedPositionY + " ").method_27692(class_124.field_1060))
                           .method_10852(class_2561.method_43470(paddedPositionZ).method_27692(class_124.field_1075))
                     );
                     overrideMatrixTicks = 10;
                     overrideMatrix = null;
                  }

                  return UserAction.ActionResult.USED_STOP;
               }

               return UserAction.ActionResult.NOT_HANDLED;
            case LEFT_MOUSE:
               if (Axiom.configuration.entityManipulation.swapLeftRightClick) {
                  return handleRightClick();
               }

               return handleLeftClick();
            case RIGHT_MOUSE:
               if (Axiom.configuration.entityManipulation.swapLeftRightClick) {
                  return handleLeftClick();
               }

               return handleRightClick();
            case MIDDLE_MOUSE:
               return handleMiddleClick();
            default:
               return UserAction.ActionResult.NOT_HANDLED;
         }
      }
   }

   private static void applyUndoStateToActiveEntity(DisplayEntityManipulator.UndoState head, DisplayEntityManipulator.UndoState current) {
      applyTeleport(activeEntity, head.position);
      if (activeEntity instanceof class_8113 activeDisplay) {
         if (!Objects.equals(current.transformations, head.transformations)) {
            transformSelfAndChildren(activeDisplay, head.transformations);
         }
      } else if (activeEntity instanceof class_8150 interaction) {
         class_2487 root = new class_2487();
         if (head.interactionWidth != null && !Objects.equals(current.interactionWidth, head.interactionWidth)) {
            root.method_10548("width", head.interactionWidth);
         }

         if (head.interactionHeight != null && !Objects.equals(current.interactionHeight, head.interactionHeight)) {
            root.method_10548("height", head.interactionHeight);
         }

         if (!root.method_33133()) {
            DisplayEntityManipulator.PendingUpdate pendingUpdate = pendingUpdates.computeIfAbsent(
               interaction.method_5667(), k -> new DisplayEntityManipulator.PendingUpdate()
            );
            pendingUpdate.mergeNbt = pendingUpdate.mergeNbt.method_10543(root);
         }
      }
   }

   public static boolean tryCopyToClipboard() {
      if (activeEntity != null) {
         String command = DisplayEntityHelper.getSummonCommandForEntity(activeEntity);
         class_310.method_1551().field_1774.method_1455(command);
         ChatUtils.info("Copied summon command to clipboard (" + command.length() + " characters)");
         ChatUtils.info("You can use Ctrl+V to paste the entity");
         return true;
      } else {
         return false;
      }
   }

   public static void tryCopyInterpolateToClipboard() {
      if (activeEntity instanceof class_8113 activeDisplay) {
         String command = DisplayEntityHelper.getInterpolateCommandForDisplay(activeDisplay);
         class_310.method_1551().field_1774.method_1455(command);
         ChatUtils.info("Copied interpolate command to clipboard (" + command.length() + " characters)");
      }
   }

   @NotNull
   private static UserAction.ActionResult handleRightClick() {
      if (hoveredGizmoPart) {
         if (activeEntity != null) {
            Gizmo gizmo = gizmos.get(activeEntity);
            if (gizmo != null && gizmo.isHovered() && activeEntity instanceof class_8113) {
               class_310.method_1551().field_1705.field_2035.method_1507(new EditDisplayEntityScreen(activeEntity.method_5667()));
               return UserAction.ActionResult.USED_STOP;
            }
         }

         for (Entry<class_1297, Gizmo> entry : gizmos.entrySet()) {
            if (entry.getValue().isHovered() && entry.getKey() instanceof class_8113) {
               if (activeEntity != null) {
                  Gizmo gizmo = gizmos.get(activeEntity);
                  if (gizmo != null) {
                     gizmo.enableAxes = false;
                  }

                  activeEntity = null;
                  movementDirty = false;
                  undoStates.clear();
                  redoStates.clear();
               }

               entry.getValue().enableAxes = true;
               activeEntity = entry.getKey();
               Map<UUID, Matrix4fc> transforms = new HashMap<>();
               putTransformRecursive((class_8113)activeEntity, transforms);
               movementDirty = false;
               undoStates.clear();
               redoStates.clear();
               undoStates.add(new DisplayEntityManipulator.UndoState(activeEntity.method_19538(), transforms, null, null));
               class_310.method_1551().field_1705.field_2035.method_1507(new EditDisplayEntityScreen(activeEntity.method_5667()));
               return UserAction.ActionResult.USED_STOP;
            }
         }
      }

      if (activeEntity != null) {
         class_239 hitResult = class_310.method_1551().field_1765;
         if (hitResult instanceof class_3965 blockHitResult && hitResult.method_17783() == class_240.field_1332) {
            class_2338 position = blockHitResult.method_17777().method_10093(blockHitResult.method_17780());
            class_243 center;
            if (activeEntity instanceof class_8113) {
               center = class_243.method_24953(position);
            } else {
               center = class_243.method_24955(position);
            }

            applyTeleport(activeEntity, center);
         }

         return UserAction.ActionResult.USED_STOP;
      } else {
         return UserAction.ActionResult.NOT_HANDLED;
      }
   }

   private static UserAction.ActionResult handleMiddleClick() {
      if (activeEntity != null) {
         Gizmo gizmo = gizmos.get(activeEntity);
         if (gizmo != null && gizmo.isCenterHovered()) {
            if (activeEntity instanceof class_8113 display) {
               handleMiddleClick(display);
            }

            disableActive();
            return UserAction.ActionResult.USED_STOP;
         }
      }

      for (Entry<class_1297, Gizmo> entry : gizmos.entrySet()) {
         if (entry.getValue().isCenterHovered()) {
            if (entry.getKey() instanceof class_8113 display) {
               handleMiddleClick(display);
            }

            return UserAction.ActionResult.USED_STOP;
         }
      }

      return UserAction.ActionResult.NOT_HANDLED;
   }

   private static void handleMiddleClick(class_8113 display) {
      class_746 player = class_310.method_1551().field_1724;
      if (player != null) {
         class_2487 displayNbt = DisplayEntityHelper.getDisplayEntityTagWithId(display);
         class_1799 placerItemStack;
         if (display instanceof class_8122 itemDisplay) {
            placerItemStack = ((class_1799)itemDisplay.method_5841().method_12789(class_8122.field_42423)).method_7972();
         } else if (display instanceof class_8115 blockDisplay) {
            class_2680 blockState = (class_2680)blockDisplay.method_5841().method_12789(class_8115.field_42416);
            CustomBlockState customBlockState = ServerCustomBlocks.getCustomStateFor(blockState);
            if (customBlockState != null) {
               placerItemStack = customBlockState.getCustomBlock().axiom$asItemStack();
            } else {
               placerItemStack = new class_1799(blockState.method_26204().method_8389());
            }
         } else if (display instanceof class_8123) {
            placerItemStack = new class_1799(class_1802.field_8788);
         } else {
            placerItemStack = new class_1799(class_1802.field_8694);
         }

         if (placerItemStack.method_7960()) {
            placerItemStack = new class_1799(class_1802.field_8694);
         }

         ItemStackDataHelper.setEntityPlacer(placerItemStack, displayNbt);
         ItemStackDataHelper.setName(placerItemStack, display.method_5477().method_27661().method_27692(class_124.field_1054));
         ItemStackDataHelper.setLore(
            placerItemStack,
            List.of(
               class_2561.method_43470("Right Click to place with rotation (90° snapping)")
                  .method_10862(class_2583.field_24360.method_10978(false).method_27706(class_124.field_1080)),
               class_2561.method_43470("Sneak+Right Click to place with rotation (1° snapping)")
                  .method_10862(class_2583.field_24360.method_10978(false).method_27706(class_124.field_1080))
            )
         );
         class_1661 inventory = player.method_31548();
         inventory.method_7374(placerItemStack);
         class_310.method_1551().field_1761.method_2909(player.method_5998(class_1268.field_5808), 36 + inventory.field_7545);
      }
   }

   @NotNull
   private static UserAction.ActionResult handleLeftClick() {
      boolean ret = false;
      if (activeEntity != null) {
         Gizmo gizmo = gizmos.get(activeEntity);
         if (gizmo != null) {
            if (gizmo.leftClick()) {
               return UserAction.ActionResult.USED_STOP;
            }

            gizmo.enableAxes = false;
            ret = true;
         }

         activeEntity = null;
         movementDirty = false;
         undoStates.clear();
         redoStates.clear();
      }

      for (Entry<class_1297, Gizmo> entry : gizmos.entrySet()) {
         if (entry.getValue().leftClick()) {
            activeEntity = entry.getKey();
            Map<UUID, Matrix4fc> transforms = new HashMap<>();
            if (activeEntity instanceof class_8113 activeDisplay) {
               putTransformRecursive(activeDisplay, transforms);
            }

            Float interactionWidth = null;
            Float interactionHeight = null;
            if (activeEntity instanceof class_8150 interaction) {
               interactionWidth = interaction.method_49116();
               interactionHeight = interaction.method_49117();
            }

            movementDirty = false;
            undoStates.clear();
            redoStates.clear();
            undoStates.add(new DisplayEntityManipulator.UndoState(activeEntity.method_19538(), transforms, interactionWidth, interactionHeight));
            return UserAction.ActionResult.USED_STOP;
         }
      }

      return ret ? UserAction.ActionResult.USED_STOP : UserAction.ActionResult.NOT_HANDLED;
   }

   public static void trySelectDisplayEntity(class_8113 display) {
      disableActive();
      Gizmo gizmo = gizmos.get(display);
      if (gizmo != null) {
         gizmo.enableAxes = true;
         activeEntity = display;
         Map<UUID, Matrix4fc> transforms = new HashMap<>();
         putTransformRecursive((class_8113)activeEntity, transforms);
         movementDirty = false;
         undoStates.clear();
         redoStates.clear();
         undoStates.add(new DisplayEntityManipulator.UndoState(activeEntity.method_19538(), transforms, null, null));
      }
   }

   private static void putTransformRecursive(class_8113 display, Map<UUID, Matrix4fc> transforms) {
      Vector3fc vector3f = (Vector3fc)display.method_5841().method_12789(class_8113.field_42401);
      Quaternionfc quaternionf = (Quaternionfc)display.method_5841().method_12789(class_8113.field_42403);
      Vector3fc vector3f2 = (Vector3fc)display.method_5841().method_12789(class_8113.field_42402);
      Quaternionfc quaternionf2 = (Quaternionfc)display.method_5841().method_12789(class_8113.field_42367);
      Matrix4fc transform = new class_4590(new Vector3f(vector3f), new Quaternionf(quaternionf), new Vector3f(vector3f2), new Quaternionf(quaternionf2))
         .method_22936();
      transforms.put(display.method_5667(), transform);

      for (class_1297 passenger : display.method_5685()) {
         if (passenger instanceof class_8113 displayPassenger) {
            putTransformRecursive(displayPassenger, transforms);
         }
      }
   }

   private static class PendingUpdate {
      private class_243 position;
      private class_2487 mergeNbt = new class_2487();
   }

   private record UndoState(class_243 position, Map<UUID, Matrix4fc> transformations, Float interactionWidth, Float interactionHeight) {
   }
}

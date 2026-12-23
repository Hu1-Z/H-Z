package com.moulberry.axiom.screen;

import com.moulberry.axiom.Dummy;
import com.moulberry.axiom.VersionUtils;
import com.moulberry.axiom.VersionUtilsClient;
import com.moulberry.axiom.brush_shapes.BrushShape;
import com.moulberry.axiom.displayentity.DisplayEntityHelper;
import com.moulberry.axiom.displayentity.DisplayEntityManipulator;
import com.moulberry.axiom.displayentity.DisplayEntityObject;
import com.moulberry.axiom.displayentity.GizmoMode;
import com.moulberry.axiom.packets.AxiomServerboundManipulateEntity;
import com.moulberry.axiom.packets.AxiomServerboundSpawnEntity;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.class_1297;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_2487;
import net.minecraft.class_2509;
import net.minecraft.class_2561;
import net.minecraft.class_2583;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_339;
import net.minecraft.class_342;
import net.minecraft.class_357;
import net.minecraft.class_4185;
import net.minecraft.class_437;
import net.minecraft.class_4590;
import net.minecraft.class_5244;
import net.minecraft.class_5676;
import net.minecraft.class_8113;
import net.minecraft.class_5676.class_5677;
import net.minecraft.class_8113.class_8114;
import net.minecraft.class_8113.class_8115;
import net.minecraft.class_8113.class_8229;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public class EditDisplayEntityScreen extends class_437 {
   private static final class_2960 BACKGROUND = class_2960.method_60654("axiom:background");
   private int leftPos;
   private int topPos;
   private int menuWidth;
   private int menuHeight;
   private UUID editingEntityUuid;
   private boolean showGroupWithNearby = false;
   private float groupNearbyRange = 1.0F;
   private boolean editTransformationScreen = false;
   private Vector3f translation;
   private Quaternionf left;
   private Vector3f scale;
   private Quaternionf right;

   public EditDisplayEntityScreen(UUID editingEntityUuid) {
      super(class_2561.method_43471("axiom.edit_display_entity.title"));
      this.editingEntityUuid = editingEntityUuid;
   }

   public boolean method_25421() {
      return false;
   }

   protected void method_25426() {
      super.method_25426();
      this.method_37067();
      if (this.editTransformationScreen) {
         this.initEditTransformation();
      } else {
         this.initMain();
      }
   }

   private void initMain() {
      this.menuWidth = 320;
      this.menuHeight = 195;
      this.leftPos = (this.field_22789 - this.menuWidth) / 2;
      this.topPos = (this.field_22790 - this.menuHeight) / 2;
      int y = this.topPos + 17;
      int x = this.leftPos + 8;
      int itemWidth = 150;
      this.method_37063(class_4185.method_46430(class_2561.method_43471("axiom.edit_display_entity.edit_properties"), button -> {
         DisplayEntityObject input = DisplayEntityHelper.getObjectFromEntity(DisplayEntityManipulator.getActiveDisplayEntity());
         Matrix4f originalDefaultTransform = input.defaultTransform();
         class_310.method_1551().field_1705.field_2035.method_1507(new CreateDisplayEntityScreen(input, object -> {
            if (!this.closeSanityCheck()) {
               class_8113 display = DisplayEntityManipulator.getActiveDisplayEntity();
               Matrix4f newDefaultTransform = object.defaultTransform();
               if (originalDefaultTransform.equals(newDefaultTransform)) {
                  DisplayEntityHelper.applyDataTo(display, object);
               } else {
                  Vector3fc translation = (Vector3fc)display.method_5841().method_12789(class_8113.field_42401);
                  Quaternionfc left = (Quaternionfc)display.method_5841().method_12789(class_8113.field_42403);
                  Vector3fc scale = (Vector3fc)display.method_5841().method_12789(class_8113.field_42402);
                  Quaternionfc right = (Quaternionfc)display.method_5841().method_12789(class_8113.field_42367);
                  Matrix4f matrix = new Matrix4f();
                  matrix.mul(new Matrix4f(originalDefaultTransform).invert());
                  matrix.translate(translation);
                  matrix.rotate(left);
                  matrix.scale(scale);
                  matrix.rotate(right);
                  matrix.mul(newDefaultTransform);
                  DisplayEntityHelper.applyDataToWithTransformation(display, object, matrix);
               }
            }
         }, true));
      }).method_46434(x, y, itemWidth, 20).method_46431());
      y += 24;
      this.method_37063(class_4185.method_46430(class_2561.method_43471("axiom.edit_display_entity.edit_transformation"), button -> {
         this.editTransformationScreen = true;
         this.method_25426();
      }).method_46434(x, y, itemWidth, 20).method_46431());
      y += 24;
      class_8113 currentDisplay = DisplayEntityManipulator.getActiveDisplayEntity();
      Vector3fc currentTranslation = (Vector3fc)currentDisplay.method_5841().method_12789(class_8113.field_42401);
      Quaternionfc currentLeft = (Quaternionfc)currentDisplay.method_5841().method_12789(class_8113.field_42403);
      Vector3fc currentScale = (Vector3fc)currentDisplay.method_5841().method_12789(class_8113.field_42402);
      Quaternionfc currentRight = (Quaternionfc)currentDisplay.method_5841().method_12789(class_8113.field_42367);
      class_339 resetTranslation = (class_339)this.method_37063(
         class_4185.method_46430(class_2561.method_43471("axiom.edit_display_entity.reset_translation"), button -> {
            if (!this.closeSanityCheck()) {
               class_8113 display = DisplayEntityManipulator.getActiveDisplayEntity();
               Quaternionfc left = (Quaternionfc)display.method_5841().method_12789(class_8113.field_42403);
               Vector3fc scale = (Vector3fc)display.method_5841().method_12789(class_8113.field_42402);
               Quaternionfc right = (Quaternionfc)display.method_5841().method_12789(class_8113.field_42367);
               Matrix4f matrix = new Matrix4f();
               matrix.rotate(left);
               matrix.scale(scale);
               matrix.rotate(right);
               DisplayEntityHelper.applyTransformation(display, matrix);
               this.method_25426();
            }
         }).method_46434(x, y, itemWidth, 20).method_46431()
      );
      if (currentTranslation.x() == 0.0F && currentTranslation.y() == 0.0F && currentTranslation.z() == 0.0F) {
         resetTranslation.field_22763 = false;
      }

      y += 24;
      class_339 resetRotation = (class_339)this.method_37063(
         class_4185.method_46430(class_2561.method_43471("axiom.edit_display_entity.reset_rotation"), button -> {
            if (!this.closeSanityCheck()) {
               class_8113 display = DisplayEntityManipulator.getActiveDisplayEntity();
               Vector3fc translation = (Vector3fc)display.method_5841().method_12789(class_8113.field_42401);
               Vector3fc scale = (Vector3fc)display.method_5841().method_12789(class_8113.field_42402);
               Matrix4f matrix = new Matrix4f();
               matrix.translate(translation);
               matrix.scale(scale);
               DisplayEntityHelper.applyTransformation(display, matrix);
               this.method_25426();
            }
         }).method_46434(x, y, itemWidth, 20).method_46431()
      );
      if (BrushShape.isQuaternionIdentity(currentLeft) && BrushShape.isQuaternionIdentity(currentRight)) {
         resetRotation.field_22763 = false;
      }

      y += 24;
      class_339 resetScale = (class_339)this.method_37063(class_4185.method_46430(class_2561.method_43471("axiom.edit_display_entity.reset_scale"), button -> {
         if (!this.closeSanityCheck()) {
            class_8113 display = DisplayEntityManipulator.getActiveDisplayEntity();
            Vector3fc translation = (Vector3fc)display.method_5841().method_12789(class_8113.field_42401);
            Quaternionfc left = (Quaternionfc)display.method_5841().method_12789(class_8113.field_42403);
            Quaternionfc right = (Quaternionfc)display.method_5841().method_12789(class_8113.field_42367);
            Matrix4f matrix = new Matrix4f();
            matrix.translate(translation);
            matrix.rotate(left);
            matrix.rotate(right);
            DisplayEntityHelper.applyTransformation(display, matrix);
            this.method_25426();
         }
      }).method_46434(x, y, itemWidth, 20).method_46431());
      if (Math.abs(currentScale.x() - 1.0F) < 1.0E-5 && Math.abs(currentScale.y() - 1.0F) < 1.0E-5 && Math.abs(currentScale.z() - 1.0F) < 1.0E-5) {
         resetScale.field_22763 = false;
      }

      y += 24;
      class_5677<GizmoMode> gizmoModeCycleButton = class_5676.method_32606(CreateDisplayEntityScreen::toComponent)
         .method_32619(DisplayEntityManipulator.gizmoMode);
      class_5676<?> gizmoModeButton = gizmoModeCycleButton.method_32624(GizmoMode.values())
         .method_32617(
            x, y, itemWidth, 20, class_2561.method_43471("axiom.edit_display_entity.gizmo_mode"), (button, value) -> DisplayEntityManipulator.gizmoMode = value
         );
      this.method_37063(gizmoModeButton);
      x = this.leftPos + 8 + 160 - 6;
      y = this.topPos + 17;
      this.method_37063(
         class_4185.method_46430(
               class_2561.method_43471("axiom.edit_display_entity.duplicate"),
               button -> {
                  if (!this.closeSanityCheck()) {
                     class_8113 display = DisplayEntityManipulator.getActiveDisplayEntity();
                     new AxiomServerboundSpawnEntity(
                           List.of(
                              new AxiomServerboundSpawnEntity.SpawnEntry(
                                 UUID.randomUUID(), display.method_19538(), display.method_36454(), display.method_36455(), display.method_5667(), null
                              )
                           )
                        )
                        .send();
                     class_310.method_1551().field_1705.field_2035.method_1507(null);
                  }
               }
            )
            .method_46434(x, y, itemWidth, 20)
            .method_46431()
      );
      y += 24;
      this.method_37063(class_4185.method_46430(class_2561.method_43471("axiom.edit_display_entity.grouping"), button -> {
         this.showGroupWithNearby = !this.showGroupWithNearby;
         this.method_25426();
      }).method_46434(x, y, itemWidth, 20).method_46431());
      if (this.showGroupWithNearby) {
         int var23 = y + 20;
         class_2561 initialTitle = class_2561.method_43469(
            "axiom.edit_display_entity.range", new Object[]{class_2561.method_43470(String.format("%.4f", this.groupNearbyRange))}
         );
         this.method_37063(
            new class_357(x, var23, itemWidth, 20, initialTitle, this.groupNearbyRange / 16.0F) {
               protected void method_25346() {
                  class_2561 title = class_2561.method_43469(
                     "axiom.edit_display_entity.range",
                     new Object[]{class_2561.method_43470(String.format("%.4f", EditDisplayEntityScreen.this.groupNearbyRange))}
                  );
                  this.method_25355(title);
               }

               protected void method_25344() {
                  EditDisplayEntityScreen.this.groupNearbyRange = (float)this.field_22753 * 16.0F;
               }
            }
         );
         int var24 = var23 + 20;
         this.method_37063(
            class_4185.method_46430(
                  class_2561.method_43471("axiom.edit_display_entity.group_with_nearby_in_range"),
                  button -> {
                     if (!this.closeSanityCheck()) {
                        class_8113 display = DisplayEntityManipulator.getActiveDisplayEntity();
                        if (!display.method_5765()) {
                           List<AxiomServerboundManipulateEntity.ManipulateEntry> entries = new ArrayList<>();
                           class_243 displayPos = display.method_19538();
                           float range = this.groupNearbyRange + 0.01F;
                           class_238 aabb = new class_238(
                              displayPos.field_1352 - range,
                              displayPos.field_1351 - range,
                              displayPos.field_1350 - range,
                              displayPos.field_1352 + range,
                              displayPos.field_1351 + range,
                              displayPos.field_1350 + range
                           );
                           List<UUID> passengers = new ArrayList<>();
                           removeYawPitchDisplay(display, entries);

                           for (class_8113 nearby : display.method_37908().method_18467(class_8113.class, aabb)) {
                              if (!nearby.method_5765() && nearby != display) {
                                 class_243 deltaToMain = nearby.method_19538().method_1020(displayPos);
                                 offsetDisplayRecursive(nearby, deltaToMain, display.method_19538(), entries);
                                 passengers.add(nearby.method_5667());
                              }
                           }

                           entries.add(
                              new AxiomServerboundManipulateEntity.ManipulateEntry(
                                 display.method_5667(), AxiomServerboundManipulateEntity.PassengerManipulation.ADD_LIST, passengers
                              )
                           );
                           new AxiomServerboundManipulateEntity(entries).send();
                           DisplayEntityManipulator.disableActive();
                           class_310.method_1551().field_1705.field_2035.method_1507(null);
                        }
                     }
                  }
               )
               .method_46434(x, var24, itemWidth, 20)
               .method_46431()
         );
         y = var24 + 20;
         class_4185 ungroupChildren = class_4185.method_46430(
               class_2561.method_43471("axiom.edit_display_entity.ungroup_children"),
               button -> {
                  if (!this.closeSanityCheck()) {
                     class_8113 display = DisplayEntityManipulator.getActiveDisplayEntity();
                     List<AxiomServerboundManipulateEntity.ManipulateEntry> entries = new ArrayList<>();
                     removeYawPitchDisplay(display, entries);
                     entries.add(
                        new AxiomServerboundManipulateEntity.ManipulateEntry(
                           display.method_5667(), AxiomServerboundManipulateEntity.PassengerManipulation.REMOVE_ALL, List.of()
                        )
                     );

                     for (class_1297 passenger : display.method_5685()) {
                        if (passenger instanceof class_8113 displayPassenger) {
                           Matrix4f matrix4f = DisplayEntityManipulator.getTransformationMatrix(displayPassenger);
                           if (passenger instanceof class_8115) {
                              matrix4f.translate(0.5F, 0.5F, 0.5F);
                           }

                           Quaternionf orientation = calculateStaticOrientation(displayPassenger.method_49777(), displayPassenger, new Quaternionf());
                           matrix4f.rotateLocal(orientation);
                           Vector3f translation = matrix4f.getTranslation(new Vector3f());
                           class_243 position = display.method_19538().method_1031(translation.x, translation.y, translation.z);
                           offsetDisplayRecursive(displayPassenger, new class_243(translation.negate()), position, entries);
                        }
                     }

                     new AxiomServerboundManipulateEntity(entries).send();
                     DisplayEntityManipulator.disableActive();
                     class_310.method_1551().field_1705.field_2035.method_1507(null);
                  }
               }
            )
            .method_46434(x, y, itemWidth, 20)
            .method_46431();
         if (DisplayEntityManipulator.getActiveDisplayEntity().method_5685().isEmpty()) {
            ungroupChildren.field_22763 = false;
         }

         this.method_37063(ungroupChildren);
      }

      y += 24;
      this.method_37063(class_4185.method_46430(class_2561.method_43471("axiom.edit_display_entity.remove"), button -> {
         if (!this.closeSanityCheck()) {
            DisplayEntityHelper.killRecursive(DisplayEntityManipulator.getActiveDisplayEntity());
            class_310.method_1551().field_1705.field_2035.method_1507(null);
         }
      }).method_46434(x, y, itemWidth, 20).method_46431());
      y += 24;
      if (!this.showGroupWithNearby) {
         this.method_37063(class_4185.method_46430(class_2561.method_43471("axiom.edit_display_entity.copy_summon_command"), button -> {
            if (!this.closeSanityCheck()) {
               DisplayEntityManipulator.tryCopyToClipboard();
               class_310.method_1551().field_1705.field_2035.method_1507(null);
            }
         }).method_46434(x, y, itemWidth, 20).method_46431());
         y += 24;
         this.method_37063(class_4185.method_46430(class_2561.method_43471("axiom.edit_display_entity.copy_coordinates"), button -> {
            if (!this.closeSanityCheck()) {
               class_8113 display = DisplayEntityManipulator.getActiveDisplayEntity();
               String coordinates = display.method_19538().field_1352 + " " + display.method_19538().field_1351 + " " + display.method_19538().field_1350;
               class_310.method_1551().field_1774.method_1455(coordinates);
               class_310.method_1551().field_1705.field_2035.method_1507(null);
            }
         }).method_46434(x, y, itemWidth, 20).method_46431());
         y += 24;
         this.method_37063(class_4185.method_46430(class_2561.method_43471("axiom.edit_display_entity.copy_transform_command"), button -> {
            if (!this.closeSanityCheck()) {
               DisplayEntityManipulator.tryCopyInterpolateToClipboard();
               class_310.method_1551().field_1705.field_2035.method_1507(null);
            }
         }).method_46434(x, y, itemWidth, 20).method_46431());
      }

      this.method_37063(
         class_4185.method_46430(class_5244.field_24334, button -> class_310.method_1551().field_1705.field_2035.method_1507(null))
            .method_46434(this.leftPos + 8, this.topPos + this.menuHeight - 20 - 8, this.menuWidth - 16, 20)
            .method_46431()
      );
   }

   public static Quaternionf calculateStaticOrientation(class_8229 renderState, class_8113 display, Quaternionf quaternionf) {
      return renderState == null ? quaternionf : calculateStaticOrientation(renderState.comp_1329(), display, quaternionf);
   }

   private static Quaternionf calculateStaticOrientation(class_8114 billboardConstraints, class_8113 display, Quaternionf quaternionf) {
      if (billboardConstraints == null) {
         return quaternionf;
      }

      return switch (billboardConstraints) {
         case field_42406 -> quaternionf.rotationYXZ(
            (float) (-Math.PI / 180.0) * display.method_36454(), (float) (Math.PI / 180.0) * display.method_36455(), 0.0F
         );
         case field_42408 -> quaternionf.rotationYXZ((float) (-Math.PI / 180.0) * display.method_36454(), 0.0F, 0.0F);
         case field_42407 -> quaternionf.rotationYXZ(0.0F, (float) (Math.PI / 180.0) * display.method_36455(), 0.0F);
         case field_42409 -> quaternionf.rotationYXZ(0.0F, 0.0F, 0.0F);
         default -> throw new IncompatibleClassChangeError();
      };
   }

   private static void removeYawPitchDisplay(class_8113 display, List<AxiomServerboundManipulateEntity.ManipulateEntry> entries) {
      Matrix4f matrix4f = DisplayEntityManipulator.getTransformationMatrix(display);
      Quaternionf orientation = calculateStaticOrientation(display.method_49777(), display, new Quaternionf());
      matrix4f.rotateLocal(orientation);
      class_4590 transformation = VersionUtils.helperTransformationNew(matrix4f);
      transformation.method_22937();
      class_4590.field_42532.encodeStart(class_2509.field_11560, transformation).result().ifPresent(tag -> {
         class_2487 root = new class_2487();
         root.method_10566("transformation", tag);
         entries.add(new AxiomServerboundManipulateEntity.ManipulateEntry(display.method_5667(), Set.of(), display.method_19538(), 0.0F, 0.0F, root));
      });

      for (class_1297 passenger : display.method_5685()) {
         if (passenger instanceof class_8113 displayPassenger) {
            removeYawPitchDisplay(displayPassenger, entries);
         }
      }
   }

   private static void offsetDisplayRecursive(
      class_8113 display, class_243 delta, @Nullable class_243 newPosition, List<AxiomServerboundManipulateEntity.ManipulateEntry> entries
   ) {
      Matrix4f matrix4f = DisplayEntityManipulator.getTransformationMatrix(display);
      Quaternionf orientation = calculateStaticOrientation(display.method_49777(), display, new Quaternionf());
      matrix4f.rotateLocal(orientation);
      matrix4f.translateLocal((float)delta.field_1352, (float)delta.field_1351, (float)delta.field_1350);
      class_4590 transformation = VersionUtils.helperTransformationNew(matrix4f);
      transformation.method_22937();
      class_4590.field_42532
         .encodeStart(class_2509.field_11560, transformation)
         .result()
         .ifPresent(
            tag -> {
               class_2487 root = new class_2487();
               root.method_10566("transformation", tag);
               entries.add(
                  new AxiomServerboundManipulateEntity.ManipulateEntry(
                     display.method_5667(), Set.of(), newPosition != null ? newPosition : display.method_19538(), 0.0F, 0.0F, root
                  )
               );
            }
         );

      for (class_1297 passenger : display.method_5685()) {
         if (passenger instanceof class_8113 displayPassenger) {
            offsetDisplayRecursive(displayPassenger, delta, null, entries);
         }
      }
   }

   private void initEditTransformation() {
      this.menuWidth = 195;
      this.menuHeight = 176;
      this.leftPos = (this.field_22789 - this.menuWidth) / 2;
      this.topPos = (this.field_22790 - this.menuHeight) / 2;
      int halfWidth = (this.menuWidth - 16) / 2 - 1;
      class_8113 originalDisplay = DisplayEntityManipulator.getActiveDisplayEntity();
      this.translation = new Vector3f((Vector3fc)originalDisplay.method_5841().method_12789(class_8113.field_42401));
      this.left = new Quaternionf((Quaternionfc)originalDisplay.method_5841().method_12789(class_8113.field_42403));
      this.scale = new Vector3f((Vector3fc)originalDisplay.method_5841().method_12789(class_8113.field_42402));
      this.right = new Quaternionf((Quaternionfc)originalDisplay.method_5841().method_12789(class_8113.field_42367));
      int x = this.leftPos + 8;
      int y = this.topPos + 6;
      this.method_37063(
         new CreateDisplayEntityScreen.BasicStringWidget(
            x + 1, y + 1, 0, 0, class_2561.method_43470("Translation (Offset)").method_27696(class_2583.field_24360.method_36139(4210752)), this.field_22793
         )
      );
      y += 10;
      this.createEditBox(this.translation.x, f -> this.translation.x = f, x, y, 0, 3);
      this.createEditBox(this.translation.y, f -> this.translation.y = f, x, y, 1, 3);
      this.createEditBox(this.translation.z, f -> this.translation.z = f, x, y, 2, 3);
      y += 24;
      this.method_37063(
         new CreateDisplayEntityScreen.BasicStringWidget(
            x + 1,
            y + 1,
            0,
            0,
            class_2561.method_43470("Left Rotation (Quaternion)").method_27696(class_2583.field_24360.method_36139(4210752)),
            this.field_22793
         )
      );
      y += 10;
      this.createEditBox(this.left.x, f -> this.left.x = f, x, y, 0, 4);
      this.createEditBox(this.left.y, f -> this.left.y = f, x, y, 1, 4);
      this.createEditBox(this.left.z, f -> this.left.z = f, x, y, 2, 4);
      this.createEditBox(this.left.w, f -> this.left.w = f, x, y, 3, 4);
      y += 24;
      this.method_37063(
         new CreateDisplayEntityScreen.BasicStringWidget(
            x + 1, y + 1, 0, 0, class_2561.method_43470("Scale").method_27696(class_2583.field_24360.method_36139(4210752)), this.field_22793
         )
      );
      y += 10;
      this.createEditBox(this.scale.x, f -> this.scale.x = f, x, y, 0, 3);
      this.createEditBox(this.scale.y, f -> this.scale.y = f, x, y, 1, 3);
      this.createEditBox(this.scale.z, f -> this.scale.z = f, x, y, 2, 3);
      y += 24;
      this.method_37063(
         new CreateDisplayEntityScreen.BasicStringWidget(
            x + 1,
            y + 1,
            0,
            0,
            class_2561.method_43470("Right Rotation (Quaternion)").method_27696(class_2583.field_24360.method_36139(4210752)),
            this.field_22793
         )
      );
      y += 10;
      this.createEditBox(this.right.x, f -> this.right.x = f, x, y, 0, 4);
      this.createEditBox(this.right.y, f -> this.right.y = f, x, y, 1, 4);
      this.createEditBox(this.right.z, f -> this.right.z = f, x, y, 2, 4);
      this.createEditBox(this.right.w, f -> this.right.w = f, x, y, 3, 4);
      this.method_37063(
         class_4185.method_46430(class_5244.field_24335, button -> class_310.method_1551().field_1705.field_2035.method_1507(null))
            .method_46434(this.leftPos + 8, this.topPos + this.menuHeight - 20 - 8, halfWidth, 20)
            .method_46431()
      );
      this.method_37063(
         class_4185.method_46430(class_5244.field_24334, button -> this.method_25419())
            .method_46434(this.leftPos + 8 + halfWidth + 1, this.topPos + this.menuHeight - 20 - 8, halfWidth, 20)
            .method_46431()
      );
   }

   public void method_25419() {
      super.method_25419();
      if (!this.closeSanityCheck()) {
         if (this.editTransformationScreen) {
            class_8113 display = DisplayEntityManipulator.getActiveDisplayEntity();
            Matrix4f matrix = new Matrix4f();
            matrix.translate(this.translation);
            matrix.rotate(this.left);
            matrix.scale(this.scale);
            matrix.rotate(this.right);
            DisplayEntityHelper.applyTransformation(display, matrix);
            DisplayEntityManipulator.disableActive();
         }
      }
   }

   private void createEditBox(float initialValue, Consumer<Float> setter, int x, int y, int index, int count) {
      int width = 179 / count;
      class_342 editBox = new class_342(this.field_22793, x + (width + 1) * index, y, width, 20, class_5244.field_39003);
      if (Math.round(initialValue) * 1000 == Math.round(initialValue * 1000.0F)) {
         editBox.method_1852(String.valueOf(Math.round(initialValue)));
      } else {
         editBox.method_1852(String.format(Locale.ROOT, "%.4f", initialValue));
      }

      editBox.method_1863(string -> {
         try {
            setter.accept(Float.parseFloat(string));
            editBox.method_1868(-1);
         } catch (Exception e) {
            editBox.method_1868(-65536);
         }
      });
      this.method_37063(editBox);
   }

   public void method_25420(class_332 guiGraphics, int mouseX, int mouseY, float partialTick) {
      super.method_25420(guiGraphics, mouseX, mouseY, partialTick);
      VersionUtilsClient.genericBlitSprite(guiGraphics, Dummy.GUI_TEXTURED, BACKGROUND, this.leftPos, this.topPos, this.menuWidth, this.menuHeight);
   }

   public void method_25394(class_332 guiGraphics, int mouseX, int mouseY, float partialTick) {
      super.method_25394(guiGraphics, mouseX, mouseY, partialTick);
      if (!this.closeSanityCheck()) {
         if (!this.editTransformationScreen) {
            int y = this.topPos + 6;
            guiGraphics.method_51439(this.field_22793, this.field_22785, this.leftPos + 8, y, -12566464, false);
         }
      }
   }

   private boolean closeSanityCheck() {
      class_8113 display = DisplayEntityManipulator.getActiveDisplayEntity();
      if (display != null && !display.method_31481() && display.method_5667() == this.editingEntityUuid) {
         return false;
      }

      class_310.method_1551().field_1705.field_2035.method_1507(null);
      return true;
   }
}

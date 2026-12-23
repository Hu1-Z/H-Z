package com.moulberry.axiom.screen;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.moulberry.axiom.Dummy;
import com.moulberry.axiom.VersionUtilsClient;
import com.moulberry.axiom.VersionUtilsNbt;
import com.moulberry.axiom.marker.MarkerData;
import com.moulberry.axiom.marker.MarkerEntityManipulator;
import com.moulberry.axiom.packets.AxiomServerboundManipulateEntity;
import com.moulberry.axiom.utils.BooleanWrapper;
import com.moulberry.axiom.utils.NbtHelper;
import java.util.List;
import java.util.UUID;
import net.minecraft.class_243;
import net.minecraft.class_2487;
import net.minecraft.class_2489;
import net.minecraft.class_2499;
import net.minecraft.class_2519;
import net.minecraft.class_2520;
import net.minecraft.class_2522;
import net.minecraft.class_2561;
import net.minecraft.class_2583;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_342;
import net.minecraft.class_3532;
import net.minecraft.class_4185;
import net.minecraft.class_437;
import net.minecraft.class_5244;
import net.minecraft.class_5481;
import net.minecraft.class_5625;
import net.minecraft.class_7529;

public class EditMarkerScreen extends class_437 {
   private static final class_2960 BACKGROUND = class_2960.method_60654("axiom:background");
   private int leftPos;
   private int topPos;
   private int menuWidth;
   private int menuHeight;
   private final UUID editingEntityUuid;
   private class_2487 data;
   private class_2487 hiddenData = new class_2487();
   private class_342 nameEditBox = null;
   private class_342[] regionEditBox = new class_342[6];
   private class_7529 dataEditBox = null;
   private CommandSyntaxException syntaxException = null;

   public EditMarkerScreen(UUID editingEntityUuid, class_2487 data) {
      super(class_2561.method_43470("Marker Entity (" + editingEntityUuid + ")"));
      this.editingEntityUuid = editingEntityUuid;
      this.data = data;
   }

   public boolean method_25421() {
      return false;
   }

   protected void method_25426() {
      super.method_25426();
      this.method_37067();
      this.initMain();
   }

   private void initMain() {
      this.menuWidth = 320;
      this.menuHeight = 240;
      this.leftPos = (this.field_22789 - this.menuWidth) / 2;
      this.topPos = (this.field_22790 - this.menuHeight) / 2;
      int x = this.leftPos + 8;
      int y = this.topPos + 17;
      int itemWidth = 143;
      BooleanWrapper updatingTextBoxes = new BooleanWrapper(false);
      this.method_37063(
         new CreateDisplayEntityScreen.BasicStringWidget(
            x + 1, y + 1, 0, 0, class_2561.method_43470("Name").method_27696(class_2583.field_24360.method_36139(4210752)), this.field_22793
         )
      );
      y += 10;
      this.nameEditBox = new class_342(this.field_22793, x, y, itemWidth, 20, class_2561.method_43470("Name"));
      this.nameEditBox.method_1852(VersionUtilsNbt.helperCompoundTagGetStringOr(this.data, "name", ""));
      this.nameEditBox.method_1863(string -> {
         if (!this.closeSanityCheck()) {
            if (!updatingTextBoxes.value) {
               updatingTextBoxes.value = true;
               if (string.isEmpty()) {
                  if (this.data.method_10545("name")) {
                     this.data.method_10551("name");
                  }
               } else {
                  this.data.method_10582("name", string);
               }

               this.updateNbtField();
               updatingTextBoxes.value = false;
            }
         }
      });
      this.method_37063(this.nameEditBox);
      y += 22;
      this.method_37063(class_4185.method_46430(class_2561.method_43470("Set Yaw"), button -> {
         if (!this.closeSanityCheck()) {
            if (!updatingTextBoxes.value) {
               updatingTextBoxes.value = true;

               try {
                  MarkerData markerData = MarkerEntityManipulator.getActiveMarkerData();
                  class_243 delta = class_310.method_1551().field_1719.method_33571().method_1020(markerData.position());
                  float yaw = class_3532.method_15393((float)(class_3532.method_15349(delta.field_1350, delta.field_1352) * 180.0F / (float)Math.PI) - 90.0F);
                  yaw = Math.round(yaw / 15.0F) * 15;
                  this.data.method_10548("yaw", yaw);
                  this.updateNbtField();
               } finally {
                  updatingTextBoxes.value = false;
               }

               this.method_48267();
            }
         }
      }).method_46434(x, y, (itemWidth - 1) / 2, 20).method_46431());
      this.method_37063(class_4185.method_46430(class_2561.method_43470("Set Pitch"), button -> {
         if (!this.closeSanityCheck()) {
            if (!updatingTextBoxes.value) {
               updatingTextBoxes.value = true;

               try {
                  MarkerData markerData = MarkerEntityManipulator.getActiveMarkerData();
                  class_243 delta = class_310.method_1551().field_1719.method_33571().method_1020(markerData.position());
                  double horz = Math.sqrt(delta.field_1352 * delta.field_1352 + delta.field_1350 * delta.field_1350);
                  float pitch = class_3532.method_15393((float)(-(class_3532.method_15349(delta.field_1351, horz) * 180.0F / (float)Math.PI)));
                  pitch = Math.round(pitch / 15.0F) * 15;
                  this.data.method_10548("pitch", pitch);
                  this.updateNbtField();
               } finally {
                  updatingTextBoxes.value = false;
               }

               this.method_48267();
            }
         }
      }).method_46434(x + itemWidth / 2 + 1, y, (itemWidth - 1) / 2, 20).method_46431());
      x = this.leftPos + 8 + itemWidth + 4;
      y = this.topPos + 17;
      int var20 = 150;
      this.method_37063(
         new CreateDisplayEntityScreen.BasicStringWidget(
            x + 1, y + 1, 0, 0, class_2561.method_43470("Box").method_27696(class_2583.field_24360.method_36139(4210752)), this.field_22793
         )
      );
      y += 10;
      class_2499 min = NbtHelper.getList(this.data, "min", 6);
      class_2499 max = NbtHelper.getList(this.data, "max", 6);
      class_2499 minString = NbtHelper.getList(this.data, "min", 8);
      class_2499 maxString = NbtHelper.getList(this.data, "max", 8);

      for (int i = 0; i < 6; i++) {
         int finalI = i;
         String minOrMax = i < 3 ? "min" : "max";
         int coordIndex = i % 3;
         if (i == 3) {
            y += 22;
         }

         this.regionEditBox[i] = new class_342(this.field_22793, x + 50 * (i % 3), y, 49, 20, class_2561.method_43470("Region"));
         if (i < 3) {
            if (min.size() == 3) {
               this.regionEditBox[i].method_1852(String.format("%.2f", VersionUtilsNbt.helperListTagGetDoubleOr(min, coordIndex, 0.0)));
            } else if (minString.size() == 3) {
               this.regionEditBox[i].method_1852(VersionUtilsNbt.helperListTagGetStringOr(minString, coordIndex, ""));
            }
         } else if (max.size() == 3) {
            this.regionEditBox[i].method_1852(String.format("%.2f", VersionUtilsNbt.helperListTagGetDoubleOr(max, coordIndex, 0.0)));
         } else if (maxString.size() == 3) {
            this.regionEditBox[i].method_1852(VersionUtilsNbt.helperListTagGetStringOr(maxString, coordIndex, ""));
         }

         this.regionEditBox[i].method_1863(string -> {
            try {
               if (!this.closeSanityCheck()) {
                  if (!updatingTextBoxes.value) {
                     updatingTextBoxes.value = true;
                     string = string.trim();
                     if (string.isEmpty()) {
                        boolean allEmpty = true;

                        for (int k = 0; k < 6; k++) {
                           if (k != finalI && !this.regionEditBox[k].method_1882().isEmpty()) {
                              allEmpty = false;
                              break;
                           }
                        }

                        if (allEmpty) {
                           this.data.method_10551("min");
                           this.data.method_10551("max");
                           this.updateNbtField();
                        } else if (this.data.method_10545(minOrMax)) {
                           class_2499 listTag = NbtHelper.getList(this.data, minOrMax, 6);
                           if (listTag.size() == 3) {
                              listTag.method_10606(coordIndex, class_2489.method_23241(0.0));
                           } else {
                              listTag = NbtHelper.getList(this.data, minOrMax, 8);
                              if (listTag.size() == 3) {
                                 listTag.method_10606(coordIndex, class_2519.method_23256("~0.0"));
                              }
                           }

                           this.updateNbtField();
                           return;
                        }
                     } else {
                        boolean relative = false;
                        if (string.startsWith("~")) {
                           relative = true;
                           string = string.substring(1);
                        }

                        double value;
                        try {
                           value = Double.parseDouble(string);
                           this.regionEditBox[finalI].method_1868(-1);
                        } catch (Exception e) {
                           this.regionEditBox[finalI].method_1868(-65536);
                           return;
                        }

                        if (relative) {
                           if (this.data.method_10545(minOrMax)) {
                              class_2499 listTag = NbtHelper.getList(this.data, minOrMax, 8);
                              if (listTag.size() == 3) {
                                 listTag.method_10606(coordIndex, class_2519.method_23256("~" + value));
                                 this.updateNbtField();
                                 return;
                              }

                              listTag = NbtHelper.getList(this.data, minOrMax, 6);
                              if (listTag.size() == 3) {
                                 class_2499 listStringTag = new class_2499();
                                 listStringTag.add(class_2519.method_23256(String.valueOf(listTag.method_10611(0))));
                                 listStringTag.add(class_2519.method_23256(String.valueOf(listTag.method_10611(1))));
                                 listStringTag.add(class_2519.method_23256(String.valueOf(listTag.method_10611(2))));
                                 listStringTag.method_10606(coordIndex, class_2519.method_23256("~" + value));
                                 this.data.method_10566(minOrMax, listStringTag);
                                 this.updateNbtField();
                                 return;
                              }
                           }

                           class_2499 listTag = new class_2499();
                           listTag.add(class_2519.method_23256("~0.0"));
                           listTag.add(class_2519.method_23256("~0.0"));
                           listTag.add(class_2519.method_23256("~0.0"));
                           listTag.method_10606(coordIndex, class_2519.method_23256("~" + value));
                           this.data.method_10566(minOrMax, listTag);
                           this.updateNbtField();
                        } else {
                           if (this.data.method_10545(minOrMax)) {
                              class_2499 listTag = NbtHelper.getList(this.data, minOrMax, 6);
                              if (listTag.size() == 3) {
                                 listTag.method_10606(coordIndex, class_2489.method_23241(value));
                                 this.updateNbtField();
                                 return;
                              }

                              listTag = NbtHelper.getList(this.data, minOrMax, 8);
                              if (listTag.size() == 3) {
                                 boolean hasOtherRelative = false;

                                 for (int j = 0; j < 3; j++) {
                                    if (j != coordIndex && VersionUtilsNbt.helperListTagGetStringOr(listTag, j, "").trim().startsWith("~")) {
                                       hasOtherRelative = true;
                                       break;
                                    }
                                 }

                                 if (hasOtherRelative) {
                                    listTag.method_10606(coordIndex, class_2519.method_23256(String.valueOf(value)));
                                 } else {
                                    class_2499 listDoubleTag = new class_2499();

                                    try {
                                       listDoubleTag.add(class_2489.method_23241(Double.parseDouble(VersionUtilsNbt.helperListTagGetStringOr(listTag, 0, ""))));
                                    } catch (NumberFormatException e) {
                                       listDoubleTag.add(class_2489.method_23241(0.0));
                                    }

                                    try {
                                       listDoubleTag.add(class_2489.method_23241(Double.parseDouble(VersionUtilsNbt.helperListTagGetStringOr(listTag, 1, ""))));
                                    } catch (NumberFormatException e) {
                                       listDoubleTag.add(class_2489.method_23241(0.0));
                                    }

                                    try {
                                       listDoubleTag.add(class_2489.method_23241(Double.parseDouble(VersionUtilsNbt.helperListTagGetStringOr(listTag, 2, ""))));
                                    } catch (NumberFormatException e) {
                                       listDoubleTag.add(class_2489.method_23241(0.0));
                                    }

                                    listDoubleTag.method_10606(coordIndex, class_2489.method_23241(value));
                                    this.data.method_10566(minOrMax, listDoubleTag);
                                 }

                                 this.updateNbtField();
                                 return;
                              }
                           }

                           class_2499 listTag = new class_2499();
                           listTag.add(class_2489.method_23241(0.0));
                           listTag.add(class_2489.method_23241(0.0));
                           listTag.add(class_2489.method_23241(0.0));
                           listTag.method_10606(coordIndex, class_2489.method_23241(value));
                           this.data.method_10566(minOrMax, listTag);
                           this.updateNbtField();
                        }
                     }
                  }
               }
            } finally {
               updatingTextBoxes.value = false;
            }
         });
         this.method_37063(this.regionEditBox[i]);
      }

      x = this.leftPos + 8;
      y += 22;
      class_2561 name = class_2561.method_43470("NBT Data");
      this.dataEditBox = new class_7529(this.field_22793, x, y, 296, 110, name, name);
      this.updateNbtField();
      this.dataEditBox.method_44401(string -> {
         if (!this.closeSanityCheck()) {
            this.syntaxException = null;

            try {
               if (!updatingTextBoxes.value) {
                  updatingTextBoxes.value = true;
                  this.data = this.hiddenData.method_10553().method_10543(class_2522.method_10718(string));
                  this.nameEditBox.method_1852(VersionUtilsNbt.helperCompoundTagGetStringOr(this.data, "name", ""));
                  return;
               }
            } catch (CommandSyntaxException syntaxException) {
               this.syntaxException = syntaxException;
               return;
            } catch (Exception e) {
               e.printStackTrace();
               return;
            } finally {
               updatingTextBoxes.value = false;
            }
         }
      });
      this.method_37063(this.dataEditBox);
      this.method_37063(
         class_4185.method_46430(class_5244.field_24335, button -> class_310.method_1551().field_1705.field_2035.method_1507(null))
            .method_46434(this.leftPos + 8, this.topPos + this.menuHeight - 20 - 8, 147, 20)
            .method_46431()
      );
      this.method_37063(
         class_4185.method_46430(class_5244.field_24334, button -> this.method_25419())
            .method_46434(this.leftPos + 8 + 148, this.topPos + this.menuHeight - 20 - 8, 147, 20)
            .method_46431()
      );
   }

   public void method_25419() {
      super.method_25419();
      if (!this.closeSanityCheck()) {
         class_2487 data = this.data.method_10553();
         data.method_10556("axiom:modify", true);
         class_2487 tag = new class_2487();
         tag.method_10566("data", data);
         new AxiomServerboundManipulateEntity(List.of(new AxiomServerboundManipulateEntity.ManipulateEntry(this.editingEntityUuid, null, tag))).send();
      }
   }

   private void updateNbtField() {
      class_2487 tag = this.data;
      if (!this.hiddenData.method_33133()) {
         this.hiddenData = new class_2487();
      }

      if (this.data.method_10545("axiom:hide")) {
         class_2499 hiddenTags = NbtHelper.getList(this.data, "axiom:hide", 8);
         if (!hiddenTags.isEmpty()) {
            tag = tag.method_10553();

            for (class_2520 hiddenKey : hiddenTags) {
               String hiddenKeyStr = VersionUtilsNbt.helperTagAsString(hiddenKey).orElse("");
               class_2520 hidden = tag.method_10580(hiddenKeyStr);
               if (hidden != null) {
                  tag.method_10551(hiddenKeyStr);
                  this.hiddenData.method_10566(hiddenKeyStr, hidden);
               }
            }

            tag.method_10551("axiom:hide");
            this.hiddenData.method_10566("axiom:hide", hiddenTags);
         }
      }

      this.dataEditBox.method_44400(new class_5625().method_32283(tag));
   }

   public void method_25420(class_332 guiGraphics, int mouseX, int mouseY, float partialTick) {
      super.method_25420(guiGraphics, mouseX, mouseY, partialTick);
      VersionUtilsClient.genericBlitSprite(guiGraphics, Dummy.GUI_TEXTURED, BACKGROUND, this.leftPos, this.topPos, this.menuWidth, this.menuHeight);
   }

   public void method_25394(class_332 guiGraphics, int mouseX, int mouseY, float partialTick) {
      super.method_25394(guiGraphics, mouseX, mouseY, partialTick);
      if (!this.closeSanityCheck()) {
         int y = this.topPos + 6;
         guiGraphics.method_51439(this.field_22793, this.field_22785, this.leftPos + 8, y, -12566464, false);
         if (this.syntaxException != null) {
            String message = this.syntaxException.getRawMessage().getString();
            message = message + " at position " + this.syntaxException.getCursor();
            List<class_5481> lines = this.field_22793.method_1728(class_2561.method_43470(message), this.menuWidth - 32);
            y += 175 + (31 - 9 * lines.size()) / 2;

            for (class_5481 line : lines) {
               guiGraphics.method_51430(this.field_22793, line, this.leftPos + 16, y, -3407872, false);
               y += 9;
            }
         }
      }
   }

   private boolean closeSanityCheck() {
      MarkerData markerData = MarkerEntityManipulator.getActiveMarkerData();
      if (markerData != null && markerData.uuid().equals(this.editingEntityUuid)) {
         return false;
      }

      class_310.method_1551().field_1705.field_2035.method_1507(null);
      return true;
   }
}

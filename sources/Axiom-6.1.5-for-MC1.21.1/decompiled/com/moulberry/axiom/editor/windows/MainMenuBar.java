package com.moulberry.axiom.editor.windows;

import com.moulberry.axiom.Axiom;
import com.moulberry.axiom.AxiomClient;
import com.moulberry.axiom.ServerConfig;
import com.moulberry.axiom.UserAction;
import com.moulberry.axiom.VersionUtilsClient;
import com.moulberry.axiom.VersionUtilsNbt;
import com.moulberry.axiom.clipboard.Clipboard;
import com.moulberry.axiom.clipboard.ClipboardObject;
import com.moulberry.axiom.clipboard.ModifySelection;
import com.moulberry.axiom.clipboard.Selection;
import com.moulberry.axiom.clipboard.SelectionBuffer;
import com.moulberry.axiom.clipboard.SelectionSerialization;
import com.moulberry.axiom.collections.PositionSet;
import com.moulberry.axiom.configuration.AxiomConfig;
import com.moulberry.axiom.downgrade.BlockVersionCompatibility;
import com.moulberry.axiom.downgrade.DowngradeVersion;
import com.moulberry.axiom.downgrade.DowngradeVersionList;
import com.moulberry.axiom.editor.EditorUI;
import com.moulberry.axiom.editor.EditorWindowType;
import com.moulberry.axiom.editor.ImGuiHelper;
import com.moulberry.axiom.editor.ImageReferenceWindows;
import com.moulberry.axiom.editor.keybinds.Keybinds;
import com.moulberry.axiom.editor.schematic.SchematicLoader;
import com.moulberry.axiom.editor.tutorial.Tutorial;
import com.moulberry.axiom.editor.tutorial.TutorialManager;
import com.moulberry.axiom.editor.views.ViewManager;
import com.moulberry.axiom.editor.windows.operations.FillBlocksWindow;
import com.moulberry.axiom.editor.windows.operations.PaletteReplaceWindow;
import com.moulberry.axiom.editor.windows.save_world.ExportSchematicWindow;
import com.moulberry.axiom.i18n.AxiomI18n;
import com.moulberry.axiom.mask.MaskManager;
import com.moulberry.axiom.operations.DrainOperation;
import com.moulberry.axiom.operations.FillNearestOperation;
import com.moulberry.axiom.operations.GenerateColourFieldOperation;
import com.moulberry.axiom.operations.HollowOperation;
import com.moulberry.axiom.operations.SimulateGravityOperation;
import com.moulberry.axiom.operations.UpdateBlocksOperation;
import com.moulberry.axiom.operations.WaterlogOperation;
import com.moulberry.axiom.operations.smooth.SmoothSnow;
import com.moulberry.axiom.packets.AxiomServerboundFixArea;
import com.moulberry.axiom.rasterization.HullRasterization;
import com.moulberry.axiom.restrictions.AxiomPermission;
import com.moulberry.axiom.tools.Tool;
import com.moulberry.axiom.utils.AsyncFileDialogs;
import com.moulberry.axiom.utils.BooleanWrapper;
import com.moulberry.axiom.utils.ChatUtils;
import com.moulberry.axiom.utils.ColourUtils;
import com.moulberry.axiom.vanilla_structure_file.VanillaStructureHelper;
import com.moulberry.axiom.world_modification.Dispatcher;
import imgui.moulberry92.ImGui;
import imgui.moulberry92.type.ImBoolean;
import it.unimi.dsi.fastutil.doubles.DoubleArrayList;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import javax.imageio.ImageIO;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_1011;
import net.minecraft.class_2259;
import net.minecraft.class_2487;
import net.minecraft.class_2505;
import net.minecraft.class_2507;
import net.minecraft.class_2680;
import net.minecraft.class_310;
import net.minecraft.class_638;
import net.minecraft.class_2338.class_2339;
import org.jetbrains.annotations.NotNull;

public class MainMenuBar {
   public static void render() {
      if (ImGui.beginMainMenuBar()) {
         ServerConfig config = AxiomClient.serverConfig;
         boolean selectionActive = !Selection.getSelectionBuffer().isEmpty();
         boolean clipboardEmpty = Clipboard.INSTANCE.getClipboard() == null;
         boolean clipboardNonEmpty = !clipboardEmpty;
         if (ImGui.beginMenu(AxiomI18n.get("axiom.editorui.mainmenu.file"))) {
            if (!AxiomClient.hasPermission(AxiomPermission.CAN_IMPORT_BLOCKS)) {
               ImGuiHelper.disabledMenuItem(AxiomI18n.get("axiom.editorui.mainmenu.file.import_schematic"), "Server has disallowed importing");
            } else if (ImGui.menuItem(AxiomI18n.get("axiom.editorui.mainmenu.file.import_schematic"))) {
               Path schematicDir = SchematicLoader.getDefaultSchematicDir();
               String schematicDirStr = schematicDir.toString();
               String separator = schematicDir.getFileSystem().getSeparator();
               if (!schematicDirStr.endsWith(separator)) {
                  schematicDirStr = schematicDirStr + separator;
               }

               CompletableFuture<String> future = AsyncFileDialogs.openFileDialog(schematicDirStr, "Schematic Files", "schem", "schematic", "litematic");
               future.thenAccept(path -> {
                  if (path == null) {
                     Axiom.LOGGER.info("Skipping schematic load since file dialog was cancelled");
                  } else {
                     Axiom.LOGGER.info("Loading schematic from file: {}", path);

                     try {
                        Path file = Path.of(path);
                        class_2487 tag = class_2507.method_30613(file, class_2505.method_53898());

                        while (tag.method_10541().size() == 1) {
                           String key = (String)tag.method_10541().iterator().next();
                           class_2487 inner = tag.method_10562(key);
                           if (!inner.method_33133()) {
                              tag = inner;
                           }
                        }

                        ClipboardObject clipboardObject;
                        if (tag.method_10545("Regions")) {
                           class_310.method_1551().method_20493(() -> ChatUtils.info("Loading Litematic schematic"));
                           clipboardObject = SchematicLoader.loadLitematic(tag);
                        } else if (tag.method_10545("Version")) {
                           int version = VersionUtilsNbt.helperCompoundTagGetInt(tag, "Version").get();
                           class_310.method_1551().method_20493(() -> ChatUtils.info("Loading SpongeV" + version + " schematic"));
                           clipboardObject = SchematicLoader.loadSponge(tag);
                        } else {
                           if (!tag.method_10545("Materials")) {
                              throw new SchematicLoader.SchematicLoadException("Unknown format");
                           }

                           class_310.method_1551().method_20493(() -> ChatUtils.info("Loading Legacy1.12 schematic"));
                           clipboardObject = SchematicLoader.loadLegacy(tag);
                        }

                        class_310.method_1551().method_20493(() -> {
                           if (!clipboardObject.blockRegion().isEmpty()) {
                              Clipboard.INSTANCE.setClipboard(clipboardObject);
                           } else {
                              ChatUtils.error("Schematic appears to be empty :(");
                           }
                        });
                     } catch (Throwable e) {
                        e.printStackTrace();
                        String message = e.getMessage();
                        class_310.method_1551().method_20493(() -> ChatUtils.error(message));
                     }
                  }
               });
            }

            if (!AxiomClient.hasPermission(AxiomPermission.CAN_EXPORT_BLOCKS)) {
               ImGuiHelper.disabledMenuItem(AxiomI18n.get("axiom.editorui.mainmenu.export_schematic"), "Server has disallowed exporting");
            } else if (clipboardEmpty) {
               ImGuiHelper.disabledMenuItem(
                  AxiomI18n.get("axiom.editorui.mainmenu.export_schematic"), AxiomI18n.get("axiom.tool.painter.clipboard_empty_warning")
               );
            } else if (ImGui.menuItem(AxiomI18n.get("axiom.editorui.mainmenu.export_schematic"))) {
               ClipboardObject clipboardObject = Clipboard.INSTANCE.getClipboard();
               if (clipboardObject instanceof ClipboardObject.Anonymous anonymous) {
                  ExportSchematicWindow.open(clipboardObject.blockRegion(), clipboardObject.blockEntities(), anonymous.additionalSchematicData());
               } else {
                  ExportSchematicWindow.open(clipboardObject.blockRegion(), clipboardObject.blockEntities(), null);
               }
            }

            if (!AxiomClient.hasPermission(AxiomPermission.CAN_EXPORT_BLOCKS)) {
               ImGuiHelper.disabledMenuItem("Export Minecraft Structure NBT", "Server has disallowed exporting");
            } else if (clipboardEmpty) {
               ImGuiHelper.disabledMenuItem("Export Minecraft Structure NBT", "Clipboard is empty");
            } else if (ImGui.menuItem("Export Minecraft Structure NBT")) {
               class_2487 structureNbt = VanillaStructureHelper.toStructureNbt(Clipboard.INSTANCE.getClipboard());
               CompletableFuture<String> future = AsyncFileDialogs.saveFileDialog(
                  FabricLoader.getInstance().getGameDir().toString(), "structure.nbt", "NBT", "nbt"
               );
               future.thenAccept(filePath -> {
                  if (filePath == null) {
                     Axiom.LOGGER.info("Skipping export structure nbt since file dialog was cancelled");
                     ChatUtils.warning("Cancelled file save, aborting");
                  } else {
                     Axiom.LOGGER.info("Saving structure nbt to file: {}", filePath);
                     class_310.method_1551().method_20493(() -> {
                        try {
                           Path file = Path.of(filePath);
                           class_2507.method_30614(structureNbt, file);
                        } catch (Throwable e) {
                           e.printStackTrace();
                           ChatUtils.error(e.getMessage());
                        }
                     });
                  }
               });
            }

            if (!AxiomClient.hasPermission(AxiomPermission.CAN_EXPORT_BLOCKS)) {
               ImGuiHelper.disabledMenuItem("Export as CSV", "Server has disallowed exporting");
            } else if (Selection.getSelectionBuffer().isEmpty()) {
               ImGuiHelper.disabledMenuItem("Export as CSV", "Selection is empty");
            } else if (ImGui.menuItem("Export as CSV")) {
               class_638 level = class_310.method_1551().field_1687;
               class_2339 mutableBlockPos = new class_2339();
               StringBuilder stringBuilder = new StringBuilder();
               Selection.getSelectionBuffer().forEach((x, y, z) -> {
                  class_2680 blockState = level.method_8320(mutableBlockPos.method_10103(x, y, z));
                  if (!blockState.method_26215()) {
                     stringBuilder.append(class_2259.method_9685(blockState).replace(",", ";"));
                     stringBuilder.append(',');
                     stringBuilder.append(x);
                     stringBuilder.append(',');
                     stringBuilder.append(y);
                     stringBuilder.append(',');
                     stringBuilder.append(z);
                     stringBuilder.append('\n');
                  }
               });
               CompletableFuture<String> future = AsyncFileDialogs.saveFileDialog(
                  FabricLoader.getInstance().getGameDir().toString(), "blocks.csv", "Comma Separated Values", "csv"
               );
               future.thenAccept(filePath -> {
                  if (filePath == null) {
                     Axiom.LOGGER.info("Skipping export as csv since file dialog was cancelled");
                     ChatUtils.warning("Cancelled file save, aborting");
                  } else {
                     Axiom.LOGGER.info("Saving blocks as csv to file: {}", filePath);
                     class_310.method_1551().method_20493(() -> {
                        try {
                           Path file = Path.of(filePath);
                           Files.writeString(file, stringBuilder);
                        } catch (Throwable e) {
                           e.printStackTrace();
                           ChatUtils.error(e.getMessage());
                        }
                     });
                  }
               });
            }

            if (ImGui.menuItem(AxiomI18n.get("axiom.editorui.mainmenu.open_reference_image"))) {
               Path path = FabricLoader.getInstance().getGameDir();
               String dirStr = path.toString();
               String separator = path.getFileSystem().getSeparator();
               if (!dirStr.endsWith(separator)) {
                  dirStr = dirStr + separator;
               }

               CompletableFuture<String> future = AsyncFileDialogs.openFileDialog(dirStr, "Image Files", "png", "jpeg", "jpg");
               future.thenAccept(imagePath -> {
                  if (imagePath == null) {
                     Axiom.LOGGER.info("Skipping open reference image since file dialog was cancelled");
                     ChatUtils.warning("Cancelled open file, aborting");
                  } else {
                     Axiom.LOGGER.info("Opening reference image from file: {}", imagePath);
                     class_310.method_1551().method_20493(() -> {
                        Path file = Path.of(imagePath);

                        try {
                           BufferedImage image = ImageIO.read(Files.newInputStream(file));
                           int width = image.getWidth();
                           int height = image.getHeight();
                           class_1011 nativeImage = new class_1011(width, height, true);

                           for (int x = 0; x < width; x++) {
                              for (int y = 0; y < height; y++) {
                                 int argb = image.getRGB(x, y);
                                 int alpha = argb >> 24 & 0xFF;
                                 int red = argb >> 16 & 0xFF;
                                 int green = argb >> 8 & 0xFF;
                                 int blue = argb & 0xFF;
                                 nativeImage.method_4305(x, y, ColourUtils.argbToAbgr(alpha << 24 | red << 16 | green << 8 | blue));
                              }
                           }

                           ImageReferenceWindows.add(nativeImage);
                        } catch (Throwable e) {
                           e.printStackTrace();
                           ChatUtils.error(e.getMessage());
                        }
                     });
                  }
               });
            }

            ImGui.endMenu();
         }

         if (ImGui.beginMenu(AxiomI18n.get("axiom.editorui.mainmenu.edit"))) {
            int historyPosition = Dispatcher.getHistoryPosition(false);
            if (historyPosition < 0) {
               ImGui.beginDisabled();
               ImGui.menuItem(AxiomI18n.get("axiom.editorui.mainmenu.edit.undo"), Keybinds.UNDO.longKeyIdentifier());
               ImGui.endDisabled();
            } else {
               Dispatcher.HistoryData data = Dispatcher.getHistoryData(historyPosition);
               String undoMessage = AxiomI18n.get("axiom.editorui.mainmenu.edit.undo_named", data.entry().description());
               if (ImGui.menuItem(undoMessage, Keybinds.UNDO.longKeyIdentifier())) {
                  Dispatcher.callAction(UserAction.UNDO, null);
               }
            }

            if (historyPosition + 1 >= Dispatcher.getHistoryDataCount()) {
               ImGui.beginDisabled();
               ImGui.menuItem(AxiomI18n.get("axiom.editorui.mainmenu.edit.redo"), Keybinds.REDO.longKeyIdentifier());
               ImGui.endDisabled();
            } else {
               Dispatcher.HistoryData data = Dispatcher.getHistoryData(historyPosition + 1);
               String redoMessage = AxiomI18n.get("axiom.editorui.mainmenu.edit.redo_named", data.entry().description());
               if (ImGui.menuItem(redoMessage, Keybinds.REDO.longKeyIdentifier())) {
                  Dispatcher.callAction(UserAction.REDO, null);
               }
            }

            ImGui.separator();
            if (ImGui.menuItem(AxiomI18n.get("axiom.editorui.mainmenu.edit.cut"), Keybinds.CUT.longKeyIdentifier(), false, selectionActive)) {
               UserAction.CUT.call(null);
            }

            if (ImGui.menuItem(AxiomI18n.get("axiom.editorui.mainmenu.edit.copy"), Keybinds.COPY.longKeyIdentifier(), false, selectionActive)) {
               UserAction.COPY.call(null);
            }

            ImGui.separator();
            if (!AxiomClient.hasPermission(AxiomPermission.CAN_EXPORT_BLOCKS)) {
               ImGuiHelper.disabledMenuItem(AxiomI18n.get("axiom.editorui.mainmenu.edit.save_blueprint"), "Server has disallowed saving blueprints");
            } else if (ImGui.menuItem(
               AxiomI18n.get("axiom.editorui.mainmenu.edit.save_blueprint"), Keybinds.SAVE_BLUEPRINT.longKeyIdentifier(), false, clipboardNonEmpty
            )) {
               UserAction.SAVE.call(null);
            }

            ImGui.endMenu();
         }

         if (ImGui.beginMenu(AxiomI18n.get("axiom.editorui.mainmenu.select"))) {
            if (ImGui.menuItem(AxiomI18n.get("axiom.editorui.mainmenu.select.clear"), AxiomI18n.get("key.keyboard.enter"), false, selectionActive)) {
               Selection.clearSelection();
            }

            if (!selectionActive) {
               ImGui.beginDisabled();
            }

            if (ImGui.menuItem("Move Selection")) {
               ModifySelection.start();
            }

            if (!selectionActive) {
               ImGui.endDisabled();
            }

            if (ImGui.menuItem(AxiomI18n.get("axiom.editorui.mainmenu.select.filter"))) {
               EditorWindowType.FILTER_SELECTION.setOpen(true);
            }

            if (ImGui.menuItem(AxiomI18n.get("axiom.editorui.mainmenu.select.expand"))) {
               EditorWindowType.EXPAND_SELECTION.setOpen(true);
            }

            if (ImGui.menuItem(AxiomI18n.get("axiom.editorui.mainmenu.select.shrink"))) {
               EditorWindowType.SHRINK_SELECTION.setOpen(true);
            }

            if (ImGui.menuItem(AxiomI18n.get("axiom.editorui.mainmenu.select.distort"))) {
               EditorWindowType.DISTORT_SELECTION.setOpen(true);
            }

            if (ImGui.menuItem(AxiomI18n.get("axiom.editorui.mainmenu.select.smooth"))) {
               EditorWindowType.SMOOTH_SELECTION.setOpen(true);
            }

            if (Selection.getSelectionBuffer() instanceof SelectionBuffer.Set set && set.selectionRegion.count() > 0) {
               if (ImGui.menuItem(AxiomI18n.get("axiom.editorui.mainmenu.select.bounding_box"))) {
                  Selection.addAABB(set.min(), set.max());
               }

               if (ImGui.menuItem("Convex Hull")) {
                  DoubleArrayList doubleArrayList = new DoubleArrayList(set.selectionRegion.count() * 3);
                  set.selectionRegion.forEach((x, y, z) -> {
                     doubleArrayList.add(x);
                     doubleArrayList.add(y);
                     doubleArrayList.add(z);
                  });
                  PositionSet newSet = new PositionSet();
                  double[] positions = doubleArrayList.elements();
                  if (positions.length != doubleArrayList.size()) {
                     positions = doubleArrayList.toDoubleArray();
                  }

                  HullRasterization.quickHullPositionSet(newSet, positions);
                  Selection.addSet(newSet);
               }
            } else {
               ImGui.beginDisabled();
               ImGui.menuItem(AxiomI18n.get("axiom.editorui.mainmenu.select.bounding_box"));
               ImGui.endDisabled();
               ImGui.beginDisabled();
               ImGui.menuItem("Convex Hull");
               ImGui.endDisabled();
            }

            if (Selection.getSelectionBuffer().isEmpty()) {
               ImGuiHelper.disabledMenuItem("Save...", "Selection is empty");
            } else {
               if (ImGui.menuItem("Save...")) {
                  CompletableFuture<String> future = AsyncFileDialogs.saveFileDialog(
                     FabricLoader.getInstance().getGameDir().toString(), "selection.csv", "Comma Separated Values", "csv"
                  );
                  future.thenAccept(
                     filePath -> {
                        if (filePath == null) {
                           Axiom.LOGGER.info("Skipping save selection since file dialog was cancelled");
                           ChatUtils.warning("Cancelled file save, aborting");
                        } else {
                           Axiom.LOGGER.info("Saving selection to file: {}", filePath);
                           class_310.method_1551()
                              .method_20493(
                                 () -> {
                                    try {
                                       Path file = Path.of(filePath);

                                       try (BufferedWriter writer = Files.newBufferedWriter(
                                             file, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE
                                          )) {
                                          SelectionSerialization.writeSelection(writer, Selection.getSelectionBuffer());
                                       }
                                    } catch (Throwable e) {
                                       e.printStackTrace();
                                       ChatUtils.error(e.getMessage());
                                    }
                                 }
                              );
                        }
                     }
                  );
               }

               ImGuiHelper.tooltip("Save selection region to a file. Can be used in external programs, or loaded through the Load... button below");
            }

            if (ImGui.menuItem("Load...")) {
               CompletableFuture<String> future = AsyncFileDialogs.openFileDialog(
                  FabricLoader.getInstance().getGameDir().toString(), "Comma Separated Values", "csv"
               );
               future.thenAccept(filePath -> {
                  if (filePath == null) {
                     Axiom.LOGGER.info("Skipping load selection since file dialog was cancelled");
                     ChatUtils.warning("Cancelled open file, aborting");
                  } else {
                     Axiom.LOGGER.info("Loading selection from file: {}", filePath);
                     class_310.method_1551().method_20493(() -> {
                        Path file = Path.of(filePath);

                        try (BufferedReader reader = Files.newBufferedReader(file)) {
                           BooleanWrapper malformed = new BooleanWrapper(false);
                           SelectionBuffer buffer = SelectionSerialization.loadSelection(reader, malformed);
                           if (malformed.value) {
                              ChatUtils.warning("Selection file contained unexpected data. Selection may be malformed");
                           }

                           Selection.setBufferWithHistory(buffer);
                        } catch (Throwable e) {
                           e.printStackTrace();
                           ChatUtils.error(e.getMessage());
                        }
                     });
                  }
               });
            }

            ImGuiHelper.tooltip("Load a selection region from a file");
            ImGui.endMenu();
         }

         if (ImGui.beginMenu(AxiomI18n.get("axiom.editorui.mainmenu.view"))) {
            boolean canAddView = ViewManager.getViews().size() < 16 && AxiomClient.hasPermission(AxiomPermission.EDITOR_VIEWS);
            if (!canAddView) {
               ImGui.beginDisabled();
            }

            if (ImGui.menuItem(AxiomI18n.get("axiom.editorui.view.create_new"))) {
               ViewManager.addNewView();
            }

            if (!canAddView) {
               ImGui.endDisabled();
            }

            ImGui.separator();
            if (ImGui.menuItem(
               AxiomI18n.get("axiom.editorui.mainmenu.view.show_selection"), Keybinds.SHOW_SELECTION.longKeyIdentifier(), Selection.shouldRenderSelection()
            )) {
               Selection.setShouldRenderSelection(!Selection.shouldRenderSelection());
            }

            if (ImGui.menuItem(
               AxiomI18n.get("axiom.editorui.mainmenu.view.show_biomes"), Keybinds.SHOW_BIOMES.longKeyIdentifier(), Axiom.configuration.visuals.showBiomes
            )) {
               Axiom.configuration.visuals.showBiomes = !Axiom.configuration.visuals.showBiomes;
            }

            if (ImGui.menuItem(
               AxiomI18n.get("axiom.editorui.mainmenu.view.show_annotations"),
               Keybinds.SHOW_ANNOTATIONS.longKeyIdentifier(),
               Axiom.configuration.visuals.showAnnotations
            )) {
               Axiom.configuration.visuals.showAnnotations = !Axiom.configuration.visuals.showAnnotations;
            }

            if (ImGui.menuItem(AxiomI18n.get("axiom.editorui.mainmenu.view.show_ruler"), "", Axiom.configuration.visuals.showRuler)) {
               Axiom.configuration.visuals.showRuler = !Axiom.configuration.visuals.showRuler;
            }

            if (ImGui.menuItem(AxiomI18n.get("axiom.editorui.mainmenu.view.show_key_presses"), "", Axiom.configuration.visuals.keypressOverlay)) {
               Axiom.configuration.visuals.keypressOverlay = !Axiom.configuration.visuals.keypressOverlay;
            }

            float[] uiScale = new float[]{Axiom.configuration.internal.globalScale};
            ImGui.setNextItemWidth(100.0F * EditorUI.getUiScale());
            if (ImGui.sliderFloat(AxiomI18n.get("axiom.editorui.mainmenu.view.ui_scale"), uiScale, 0.5F, 2.0F)) {
               Axiom.configuration.internal.globalScale = uiScale[0];
            }

            float[] minBrightness = new float[]{Axiom.configuration.visuals.minBrightness / 100.0F};
            ImGui.setNextItemWidth(100.0F * EditorUI.getUiScale());
            if (ImGui.sliderFloat(AxiomI18n.get("axiom.editorui.mainmenu.view.min_brightness"), minBrightness, 0.0F, 1.0F)) {
               Axiom.configuration.visuals.minBrightness = (int)(minBrightness[0] * 100.0F);
            }

            float[] liquidOpacity = new float[]{Axiom.configuration.visuals.liquidOpacity / 100.0F};
            ImGui.setNextItemWidth(100.0F * EditorUI.getUiScale());
            if (ImGui.sliderFloat(AxiomI18n.get("axiom.editorui.mainmenu.view.liquid_opacity"), liquidOpacity, 0.0F, 1.0F)) {
               Axiom.configuration.visuals.liquidOpacity = (int)(liquidOpacity[0] * 100.0F);
            }

            DowngradeVersion compatibilityLevel = BlockVersionCompatibility.getCompatibilityLevel();
            if (compatibilityLevel != null) {
               String[] versionStrings = DowngradeVersionList.getVersionStrings();
               if (versionStrings != null) {
                  int currentIndex = DowngradeVersionList.getVersions().indexOf(compatibilityLevel);
                  int[] indexArray = new int[]{currentIndex};
                  ImGui.setNextItemWidth(100.0F * EditorUI.getUiScale());
                  if (ImGuiHelper.combo("Block Version", indexArray, versionStrings) && indexArray[0] != currentIndex) {
                     BlockVersionCompatibility.setCompatibilityLevel(DowngradeVersionList.getVersions().get(indexArray[0]));
                  }

                  ImGuiHelper.tooltip("Set the compatibility version for Blocks. Incompatible newer blocks will be highlighted with a red background");
               }
            }

            ImGui.endMenu();
         }

         renderOperationsImgui(true);
         if (ImGui.beginMenu(AxiomI18n.get("axiom.editorui.mainmenu.toolmasks"))) {
            boolean canClear = MaskManager.hasConfiguredMask();
            if (ImGui.menuItem(AxiomI18n.get("axiom.editorui.mainmenu.toolmasks.clear"), null, false, canClear)) {
               MaskManager.setConfiguredMask(null, true, true);
            }

            if (ImGui.menuItem(AxiomI18n.get("axiom.editorui.mainmenu.toolmasks.edit"))) {
               EditorWindowType.TOOL_MASKS.setOpen(true);
            }

            ImGui.endMenu();
         }

         if (ImGui.beginMenu(AxiomI18n.get("axiom.editorui.mainmenu.window"))) {
            if (ImGui.menuItem("Store Current Layout as Default")) {
               Axiom.configuration.internal.defaultLayout = storeLayout();
            }

            if (ImGui.menuItem("Restore Default Layout")) {
               restoreLayout(Axiom.configuration.internal.defaultLayout);
            }

            ImGui.separator();
            if (ImGui.menuItem("Copy Current Layout to Clipboard")) {
               class_310.method_1551().field_1774.method_1455(storeLayout());
            }

            String clipboard = EditorUI.getClipboard();
            boolean allowLoadingLayout = clipboard.contains("[Docking][Data]");
            if (!allowLoadingLayout) {
               ImGui.beginDisabled();
            }

            if (ImGui.menuItem("Load Layout from Clipboard")) {
               restoreLayout(clipboard);
            }

            if (!allowLoadingLayout) {
               ImGui.endDisabled();
            }

            ImGui.separator();
            AxiomConfig.SubcategoryInternal internal = Axiom.configuration.internal;
            if (ImGui.checkbox(AxiomI18n.get("axiom.editorui.mainmenu.window.show_close_window_button"), internal.showCloseWindowButton)) {
               internal.showCloseWindowButton = !internal.showCloseWindowButton;
            }

            ImGui.separator();
            if (ImGui.beginMenu(AxiomI18n.get("axiom.editorui.mainmenu.window.windows"))) {
               for (EditorWindowType windowType : EditorWindowType.values()) {
                  if (windowType.isImportant()) {
                     ImBoolean open = new ImBoolean(windowType.isOpen());
                     ImGui.checkbox(windowType.getName(), open);
                     windowType.setOpen(open.get());
                  }
               }

               ImGui.endMenu();
            }

            ImGui.endMenu();
         }

         if (ImGui.menuItem(AxiomI18n.get("axiom.editorui.mainmenu.help.keybinds"))) {
            EditorWindowType.KEYBINDS.setOpen(true);
         }

         if (ImGui.beginMenu(AxiomI18n.get("axiom.editorui.mainmenu.help"))) {
            if (ImGui.menuItem(AxiomI18n.get("axiom.editorui.mainmenu.help.discord_server"))) {
               VersionUtilsClient.openLinkScreen("https://discord.gg/axiomtool/");
            }

            if (ImGui.menuItem(AxiomI18n.get("axiom.editorui.mainmenu.help.documentation"))) {
               VersionUtilsClient.openLinkScreen("https://axiomdocs.moulberry.com/");
            }

            if (ImGui.menuItem(AxiomI18n.get("axiom.editorui.mainmenu.help.style_editor"))) {
               EditorWindowType.STYLE_EDITOR.setOpen(true);
            }

            if (ImGui.menuItem("Skip Tutorial")) {
               TutorialManager.skip();
            }

            if (FabricLoader.getInstance().isDevelopmentEnvironment() && ImGui.beginMenu(AxiomI18n.get("axiom.editorui.mainmenu.help.reset_tutorial"))) {
               if (ImGui.menuItem("Introduction")) {
                  TutorialManager.reset(Tutorial.INTRODUCTION);
               }

               if (ImGui.menuItem("Selection")) {
                  TutorialManager.reset(Tutorial.SELECTION);
               }

               if (ImGui.beginMenu("Tools")) {
                  if (ImGui.menuItem("Magic Select")) {
                     TutorialManager.reset(Tutorial.MAGIC_SELECT_TOOL);
                  }

                  if (ImGui.menuItem("Box Select")) {
                     TutorialManager.reset(Tutorial.BOX_SELECT_TOOL);
                  }

                  if (ImGui.menuItem("Slope")) {
                     TutorialManager.reset(Tutorial.SLOPE_TOOL);
                  }

                  if (ImGui.menuItem("Sculpt Draw")) {
                     TutorialManager.reset(Tutorial.SCULPT_DRAW_TOOL);
                  }

                  ImGui.endMenu();
               }

               ImGui.endMenu();
            }

            if (ImGui.menuItem("Open Source Licenses")) {
               OpenSourceLicensesWindow.open = true;
            }

            ImGui.endMenu();
         }

         ImGui.endMainMenuBar();
      }
   }

   @NotNull
   private static String storeLayout() {
      String iniSettingsStr = ImGui.saveIniSettingsToMemory();
      boolean addNewline = !iniSettingsStr.endsWith("\n");
      StringBuilder iniSettings = new StringBuilder(iniSettingsStr);
      if (addNewline) {
         iniSettings.append("\n");
      }

      iniSettings.append("[AxiomWindows]\n");

      for (String openWindow : EditorWindowType.getOpenByName()) {
         iniSettings.append(openWindow).append("\n");
      }

      return iniSettings.toString();
   }

   private static void restoreLayout(String layout) {
      if (layout.contains("[Docking][Data]")) {
         String[] split = layout.split("\\[AxiomWindows\\]");
         String imgui = split[0].trim();
         ImGui.loadIniSettingsFromMemory(imgui);
         if (split.length >= 2) {
            String axiom = split[1].trim();
            String[] windows = axiom.split("\n");
            List<String> openByName = new ArrayList<>();

            for (String window : windows) {
               openByName.add(window.trim());
            }

            EditorWindowType.setOpenByName(openByName);
         } else {
            EditorWindowType.setOpenToDefault();
         }
      }
   }

   public static void renderOperationsImgui(boolean menu) {
      if (menu) {
         if (!ImGui.beginMenu(AxiomI18n.get("axiom.editorui.mainmenu.operations"))) {
            return;
         }
      } else {
         if (ImGui.button(AxiomI18n.get("axiom.editorui.mainmenu.operations") + "...")) {
            ImGui.openPopup("OperationsPopup");
         }

         if (!ImGuiHelper.beginPopup("OperationsPopup")) {
            return;
         }
      }

      if (ImGui.beginMenu(AxiomI18n.get("axiom.editorui.mainmenu.operations.fill_category"))) {
         if (ImGui.menuItem(AxiomI18n.get("axiom.editorui.mainmenu.operations.fill"), Keybinds.QUICK_FILL.longKeyIdentifier())) {
            FillBlocksWindow.setFillType(0);
            EditorWindowType.FILL.setOpen(true);
         }

         ImGuiHelper.tooltip(AxiomI18n.get("axiom.editorui.mainmenu.operations.fill_description"));
         if (ImGui.menuItem(AxiomI18n.get("axiom.editorui.mainmenu.operations.fill_outline"))) {
            FillBlocksWindow.setFillType(2);
            EditorWindowType.FILL.setOpen(true);
         }

         ImGuiHelper.tooltip(AxiomI18n.get("axiom.editorui.mainmenu.operations.fill_outline_description"));
         if (ImGui.menuItem(AxiomI18n.get("axiom.editorui.mainmenu.operations.fill_walls"))) {
            FillBlocksWindow.setFillType(3);
            EditorWindowType.FILL.setOpen(true);
         }

         ImGuiHelper.tooltip(AxiomI18n.get("axiom.editorui.mainmenu.operations.fill_walls_description"));
         if (ImGui.menuItem(AxiomI18n.get("axiom.editorui.mainmenu.operations.fill_top"))) {
            FillBlocksWindow.setFillType(4);
            EditorWindowType.FILL.setOpen(true);
         }

         ImGuiHelper.tooltip(AxiomI18n.get("axiom.editorui.mainmenu.operations.fill_top_description"));
         if (ImGui.menuItem(AxiomI18n.get("axiom.editorui.mainmenu.operations.fill_bottom"))) {
            FillBlocksWindow.setFillType(5);
            EditorWindowType.FILL.setOpen(true);
         }

         ImGuiHelper.tooltip(AxiomI18n.get("axiom.editorui.mainmenu.operations.fill_bottom_description"));
         ImGui.endMenu();
      }

      if (ImGui.menuItem(AxiomI18n.get("axiom.editorui.mainmenu.operations.noise_fill"))) {
         EditorWindowType.NOISE_FILL.setOpen(true);
      }

      ImGuiHelper.tooltip(AxiomI18n.get("axiom.editorui.mainmenu.operations.noise_fill_description"));
      if (ImGui.menuItem(AxiomI18n.get("axiom.editorui.mainmenu.operations.fill_nearest"))) {
         FillNearestOperation.fillNearest();
      }

      ImGuiHelper.tooltip(AxiomI18n.get("axiom.editorui.mainmenu.operations.fill_nearest_description"));
      if (ImGui.menuItem(AxiomI18n.get("axiom.editorui.mainmenu.operations.replace"), Keybinds.QUICK_REPLACE.longKeyIdentifier())) {
         EditorWindowType.REPLACE.setOpen(true);
      }

      if (ImGui.menuItem(AxiomI18n.get("axiom.editorui.mainmenu.operations.type_replace"))) {
         EditorWindowType.TYPE_REPLACE.setOpen(true);
      }

      if (ImGui.menuItem(AxiomI18n.get("axiom.editorui.mainmenu.operations.set_biome"))) {
         EditorWindowType.SET_BIOME.setOpen(true);
      }

      if (ImGui.menuItem(AxiomI18n.get("axiom.editorui.mainmenu.operations.autoshade"))) {
         EditorWindowType.AUTOSHADE.setOpen(true);
      }

      if (ImGui.menuItem(AxiomI18n.get("axiom.editorui.mainmenu.operations.drain"))) {
         DrainOperation.drain();
      }

      if (ImGui.menuItem(AxiomI18n.get("axiom.editorui.mainmenu.operations.waterlog"))) {
         WaterlogOperation.waterlog();
      }

      if (ImGui.menuItem(AxiomI18n.get("axiom.editorui.mainmenu.operations.smoothsnow"))) {
         SmoothSnow.smoothSnow();
      }

      ImGui.separator();
      if (ImGui.menuItem(AxiomI18n.get("axiom.editorui.mainmenu.operations.simulate_gravity"))) {
         SimulateGravityOperation.gravity();
      }

      if (ImGui.menuItem(AxiomI18n.get("axiom.editorui.mainmenu.operations.trigger_updates"))) {
         UpdateBlocksOperation.updateBlocks();
      }

      if (ImGui.menuItem(AxiomI18n.get("axiom.editorui.mainmenu.operations.trigger_updates_and_tick"))) {
         TickBlocksModal.open();
      }

      if (ImGui.menuItem("Fix Lighting/Data")) {
         class_638 level = class_310.method_1551().field_1687;
         SelectionBuffer buffer = Selection.getSelectionBuffer();
         if (buffer instanceof SelectionBuffer.AABB aabb) {
            new AxiomServerboundFixArea(level.method_27983(), aabb.min(), aabb.max()).send();
         } else if (buffer instanceof SelectionBuffer.Set set) {
            new AxiomServerboundFixArea(level.method_27983(), set.selectionRegion.unsafeGetPositionSet()).send();
         }

         Selection.clearSelection();
      }

      ImGui.separator();
      if (ImGui.menuItem(AxiomI18n.get("axiom.editorui.mainmenu.operations.hollow"))) {
         HollowOperation.hollow();
      }

      ImGuiHelper.tooltip("Hollow replaces all unreachable blocks inside your build with air");
      if (ImGui.menuItem(AxiomI18n.get("axiom.editorui.mainmenu.operations.fill_gaps"))) {
         HollowOperation.fillGaps(Tool.getActiveBlock());
      }

      ImGuiHelper.tooltip("Fill gaps replaces all unreachable air blocks inside your build with your active block");
      if (ImGui.menuItem(AxiomI18n.get("axiom.editorui.mainmenu.operations.fill_unreachable"))) {
         HollowOperation.fillUnreachable(Tool.getActiveBlock());
      }

      ImGuiHelper.tooltip("Fill unreachable replaces all unreachable non-air blocks inside your build with your active block");
      ImGui.separator();
      if (ImGui.menuItem(AxiomI18n.get("axiom.editorui.mainmenu.operations.generate_colour_field"))) {
         GenerateColourFieldOperation.generateColourField();
      }

      ImGui.separator();
      if (ImGui.menuItem(AxiomI18n.get("axiom.editorui.mainmenu.operations.palette_replace"))) {
         PaletteReplaceWindow.analyzeAndOpen();
      }

      if (ImGui.menuItem(AxiomI18n.get("axiom.editorui.mainmenu.operations.analyze"))) {
         EditorWindowType.ANALYZE.setOpen(true);
      }

      if (ImGui.menuItem("Animated Rebuild...")) {
         EditorWindowType.ANIMATED_REBUILD.setOpen(true);
      }

      ImGuiHelper.tooltip("Gradually rebuilds a selection block-by-block. This feature is intended for content creators making video showcases of a build");
      if (menu) {
         ImGui.endMenu();
      } else {
         ImGui.endPopup();
      }
   }
}

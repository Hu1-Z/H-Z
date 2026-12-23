package com.moulberry.axiom.editor.windows.operations;

import com.moulberry.axiom.Axiom;
import com.moulberry.axiom.block_maps.LegacyBlocks;
import com.moulberry.axiom.clipboard.Placement;
import com.moulberry.axiom.clipboard.Selection;
import com.moulberry.axiom.clipboard.SelectionBuffer;
import com.moulberry.axiom.custom_blocks.CustomBlock;
import com.moulberry.axiom.custom_blocks.CustomBlockState;
import com.moulberry.axiom.editor.BlockList;
import com.moulberry.axiom.editor.EditorUI;
import com.moulberry.axiom.editor.ImGuiHelper;
import com.moulberry.axiom.editor.keybinds.Keybinds;
import com.moulberry.axiom.editor.widgets.SelectBlockWidget;
import com.moulberry.axiom.i18n.AxiomI18n;
import com.moulberry.axiom.operations.ReplaceCopyPropertiesOperation;
import com.moulberry.axiom.operations.ReplaceOperation;
import com.moulberry.axiom.tools.ToolManager;
import com.moulberry.axiom.utils.BlockCondition;
import imgui.moulberry92.ImGui;
import imgui.moulberry92.ImVec2;
import imgui.moulberry92.type.ImString;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2680;
import net.minecraft.class_2806;
import net.minecraft.class_2818;
import net.minecraft.class_2826;
import net.minecraft.class_2841;
import net.minecraft.class_310;
import net.minecraft.class_638;
import net.minecraft.class_2338.class_2339;

public class QuickReplaceWindow {
   private static final List<CustomBlock> fromBlocks = new ArrayList<>();
   private static boolean fromBlocksHasProperties = false;
   private static BlockList.MinecraftOrCustomTagSet fromTag;
   private static final SelectBlockWidget toBlockWidget = new SelectBlockWidget(false);
   public static boolean openQuickReplaceWindow = false;
   private static Set<class_2248> selectedBlocks = null;
   private static boolean filterSelectedBlocks = true;
   private static boolean copyProperties = true;
   private static boolean fromJustOpened = false;
   private static boolean fromShowingTags = false;
   private static List<BlockList.Entry> fromSearchedBlocks = null;

   public static boolean fromHasProperties() {
      return fromBlocksHasProperties || fromTag != null;
   }

   public static void render(BlockList blockList) {
      if (!Placement.INSTANCE.isPlacing()) {
         boolean openFrom = EditorUI.canProcessKeybinds && Keybinds.QUICK_REPLACE.isPressed(false) && !Selection.getSelectionBuffer().isEmpty();
         if (!openFrom && !openQuickReplaceWindow) {
            if (Selection.getSelectionBuffer().isEmpty()) {
               return;
            }
         } else {
            if (ToolManager.isToolActive()) {
               ToolManager.getCurrentTool().reset();
            }

            if (Selection.getSelectionBuffer().isEmpty()) {
               return;
            }

            ImGui.openPopup("###SelectBlockModalFrom");
            selectedBlocks = null;
            fromBlocks.clear();
            fromBlocksHasProperties = false;
            fromTag = null;
            fromJustOpened = true;
            fromShowingTags = false;
            openQuickReplaceWindow = false;
         }

         if (renderFromSelector(AxiomI18n.get("axiom.keybinds.quick_replace.replace_from"), blockList)) {
            toBlockWidget.open();
         }

         if (!fromBlocks.isEmpty() || fromTag != null) {
            toBlockWidget.render(AxiomI18n.get("axiom.keybinds.quick_replace.replace_to"), blockList);
            CustomBlockState blockState = toBlockWidget.getResultState();
            if (blockState != null) {
               BlockCondition blockCondition = null;
               if (fromTag != null) {
                  blockCondition = BlockCondition.fromMinecraftOrCustomTag(fromTag);
               } else if (!fromBlocks.isEmpty()) {
                  blockCondition = BlockCondition.fromCustomBlocks(fromBlocks);
               }

               if (blockCondition != null) {
                  if (copyProperties && fromHasProperties()) {
                     ReplaceCopyPropertiesOperation.replace(blockCondition, blockState);
                  } else {
                     ReplaceOperation.replace(blockCondition, blockState.getVanillaState());
                  }
               }

               fromBlocks.clear();
               fromBlocksHasProperties = false;
               fromTag = null;
            }
         }
      }
   }

   public static boolean renderFromSelector(String label, BlockList blockList) {
      boolean justOpened = fromJustOpened;
      fromJustOpened = false;
      if (justOpened) {
         blockList.search("", getFromFilter(), true);
         fromSearchedBlocks = blockList.getBlocks();
      }

      ImVec2 center = ImGui.getMainViewport().getCenter();
      ImGui.setNextWindowPos(center.x, center.y, 8, 0.5F, 0.5F);
      if (ImGuiHelper.beginPopupModalCloseable(label + "###SelectBlockModalFrom", 320)) {
         ImString searchInput = new ImString(blockList.getLastSearchRaw(), 64);
         if (justOpened) {
            ImGui.setKeyboardFocusHere();
         }

         if (ImGui.inputText(AxiomI18n.get("axiom.widget.search_block"), searchInput)) {
            String search = ImGuiHelper.getString(searchInput);
            blockList.search(search, getFromFilter());
            fromSearchedBlocks = blockList.getBlocks();
            String[] split = search.split(":");
            if (split.length >= 1) {
               try {
                  int blockId = Integer.parseInt(split[0]);
                  int blockData = 0;
                  if (split.length >= 2) {
                     blockData = Integer.parseInt(split[1]);
                  }

                  if (blockId <= 255 && blockData <= 15) {
                     class_2680 blockState = LegacyBlocks.getLegacyBlocks()[blockId * 16 + blockData];
                     if (blockState != null) {
                        fromSearchedBlocks = new ArrayList<>(fromSearchedBlocks);
                        fromSearchedBlocks.add(0, BlockList.createEntry(blockState));
                     }
                  }
               } catch (NumberFormatException var14) {
               }
            }
         }

         ImGui.sameLine();
         boolean showTagsBecauseOfPrefix = blockList.getLastSearchRaw().startsWith("#");
         boolean effectiveShowingTags = fromShowingTags || showTagsBecauseOfPrefix;
         boolean down = effectiveShowingTags;
         if (down) {
            ImGuiHelper.pushStyleVar(0, ImGui.getStyle().getAlpha() * ImGui.getStyle().getDisabledAlpha());
         }

         if (ImGui.button(AxiomI18n.get("axiom.widget.block_tags"))) {
            fromShowingTags = !effectiveShowingTags;
            if (!fromShowingTags && showTagsBecauseOfPrefix) {
               blockList.search(blockList.getLastSearchRaw().substring(1), getFromFilter());
            }
         }

         if (down) {
            ImGuiHelper.popStyleVar();
         }

         if (effectiveShowingTags) {
            List<BlockList.TagEntry> tags = blockList.getTags();
            if (!justOpened && ImGui.isKeyPressed(525) && !tags.isEmpty()) {
               BlockList.MinecraftOrCustomTagSet clickedTag = tags.get(0).tag();
               ImGui.closeCurrentPopup();
               ImGui.endPopup();
               fromTag = clickedTag;
               return true;
            }

            BlockList.MinecraftOrCustomTagSet selectedTag = ImGuiHelper.tagScrollList(tags, 384, 256, justOpened);
            if (selectedTag != null) {
               ImGui.closeCurrentPopup();
               ImGui.endPopup();
               fromTag = selectedTag;
               return true;
            }
         } else {
            if (fromSearchedBlocks == null) {
               fromSearchedBlocks = blockList.getBlocks();
            }

            if (!justOpened && ImGui.isKeyPressed(525) && !fromSearchedBlocks.isEmpty()) {
               ImGui.closeCurrentPopup();
               ImGui.endPopup();
               CustomBlock customBlock = fromSearchedBlocks.get(0).state().getCustomBlock();
               if (!fromBlocks.contains(customBlock)) {
                  fromBlocks.add(customBlock);
                  fromBlocksHasProperties = fromBlocksHasProperties | !customBlock.axiom$getProperties().isEmpty();
               }

               return true;
            }

            CustomBlockState selectedBlock = ImGuiHelper.blockScrollList(
               fromSearchedBlocks, (int)(384.0F * EditorUI.getUiScale()), (int)(256.0F * EditorUI.getUiScale()), justOpened
            );
            if (selectedBlock != null) {
               CustomBlock customBlock = selectedBlock.getCustomBlock();
               if (!fromBlocks.contains(customBlock)) {
                  fromBlocks.add(customBlock);
                  fromBlocksHasProperties = fromBlocksHasProperties | !customBlock.axiom$getProperties().isEmpty();
               }

               if (!EditorUI.isCtrlOrCmdDown()) {
                  ImGui.closeCurrentPopup();
                  ImGui.endPopup();
                  return true;
               }
            }
         }

         if (!fromShowingTags) {
            if (ImGui.checkbox("Filter Selected Blocks", filterSelectedBlocks)) {
               filterSelectedBlocks = !filterSelectedBlocks;
               blockList.search(blockList.getLastSearchRaw(), getFromFilter(), true);
               fromSearchedBlocks = blockList.getBlocks();
            }

            if (Axiom.configuration.internal.showQuickReplaceCtrlClickTip) {
               ImGui.separator();
               ImGui.pushTextWrapPos(380.0F);
               ImGui.textUnformatted("Tip: You can use Ctrl+Click to select multiple blocks for replacement");
               ImGui.popTextWrapPos();
               if (ImGui.smallButton("Don't show this tip again")) {
                  Axiom.configuration.internal.showQuickReplaceCtrlClickTip = false;
               }

               if (fromBlocks.isEmpty()) {
                  ImGui.separator();
               }
            }

            if (!fromBlocks.isEmpty()) {
               ImGuiHelper.separatorWithText("Replace List");
               float available = ImGui.getContentRegionAvailX() + ImGui.getStyle().getItemSpacingX();
               float itemWidth = (int)(32.0F * EditorUI.getUiScale()) + ImGui.getStyle().getItemSpacingX();
               int count = (int)Math.max(1.0, Math.floor(available / itemWidth));
               int removeBlock = -1;

               for (int i = 0; i < fromBlocks.size(); i++) {
                  CustomBlock entry = fromBlocks.get(i);
                  if (i != 0 && i % count != 0) {
                     ImGui.sameLine();
                  }

                  if (ImGuiHelper.blockStateButton(entry.axiom$defaultCustomState(), i, (int)(32.0F * EditorUI.getUiScale()))) {
                     removeBlock = i;
                  }

                  if (ImGui.isItemHovered()) {
                     ImGui.beginTooltip();
                     ImGui.textUnformatted(AxiomI18n.get(entry.axiom$translationKey()));
                     ImGui.textDisabled(entry.axiom$getIdentifier().toString());
                     ImGui.endTooltip();
                  }
               }

               if (removeBlock >= 0) {
                  fromBlocks.remove(removeBlock);
                  fromBlocksHasProperties = false;

                  for (CustomBlock fromBlock : fromBlocks) {
                     fromBlocksHasProperties = fromBlocksHasProperties | !fromBlock.axiom$getProperties().isEmpty();
                  }
               }

               if (ImGui.button(AxiomI18n.get("axiom.keybinds.quick_replace.replace_all"), ImGui.getContentRegionAvailX(), 0.0F)) {
                  ImGui.closeCurrentPopup();
                  ImGui.endPopup();
                  return true;
               }
            }
         }

         if (ImGui.button(AxiomI18n.get("axiom.widget.cancel"), ImGui.getContentRegionAvailX(), 0.0F)) {
            ImGui.closeCurrentPopup();
         }

         ImGuiHelper.endPopupModalCloseable();
      }

      return false;
   }

   public static Predicate<CustomBlockState> getFromFilter() {
      if (!filterSelectedBlocks) {
         return null;
      }

      if (selectedBlocks == null) {
         selectedBlocks = new HashSet<>();
         SelectionBuffer buffer = Selection.getSelectionBuffer();
         class_638 level = class_310.method_1551().field_1687;
         if (buffer instanceof SelectionBuffer.AABB aabb) {
            class_2338 min = aabb.min();
            class_2338 max = aabb.max();
            int minX = min.method_10263();
            int minY = min.method_10264();
            int minZ = min.method_10260();
            int maxX = max.method_10263();
            int maxY = max.method_10264();
            int maxZ = max.method_10260();
            int minChunkX = minX >> 4;
            int minChunkY = minY >> 4;
            int minChunkZ = minZ >> 4;
            int maxChunkX = maxX >> 4;
            int maxChunkY = maxY >> 4;
            int maxChunkZ = maxZ >> 4;

            for (int cx = minChunkX; cx <= maxChunkX; cx++) {
               for (int cy = minChunkY; cy <= maxChunkY; cy++) {
                  for (int cz = minChunkZ; cz <= maxChunkZ; cz++) {
                     int sectionIndex = level.method_31603(cy);
                     if (sectionIndex >= 0 && sectionIndex < level.method_32890()) {
                        class_2818 levelChunk = (class_2818)level.method_8402(cx, cz, class_2806.field_12803, false);
                        if (levelChunk != null) {
                           class_2826 section = levelChunk.method_38259(sectionIndex);
                           if (section.method_38292()) {
                              selectedBlocks.add(class_2246.field_10124);
                           } else {
                              class_2841<class_2680> states = section.method_12265();
                              boolean maybeHasUnseenValue = states.method_19526(blockState -> !selectedBlocks.contains(blockState.method_26204()));
                              if (maybeHasUnseenValue) {
                                 int minRelativeX = Math.max(0, minX - (cx << 4));
                                 int minRelativeY = Math.max(0, minY - (cy << 4));
                                 int minRelativeZ = Math.max(0, minZ - (cz << 4));
                                 int maxRelativeX = Math.min(15, maxX - (cx << 4));
                                 int maxRelativeY = Math.min(15, maxY - (cy << 4));
                                 int maxRelativeZ = Math.min(15, maxZ - (cz << 4));
                                 if (minRelativeX == 0
                                    && minRelativeY == 0
                                    && minRelativeZ == 0
                                    && maxRelativeX == 15
                                    && maxRelativeY == 15
                                    && maxRelativeZ == 15) {
                                    states.method_39793(blockState -> selectedBlocks.add(blockState.method_26204()));
                                 } else {
                                    for (int y = minRelativeY; y <= maxRelativeY; y++) {
                                       for (int z = minRelativeZ; z <= maxRelativeZ; z++) {
                                          for (int x = minRelativeX; x <= maxRelativeX; x++) {
                                             selectedBlocks.add(((class_2680)states.method_12321(x, y, z)).method_26204());
                                          }
                                       }
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         } else if (buffer instanceof SelectionBuffer.Set set) {
            set.selectionRegion.forEachChunk((cxx, cyx, czx, chunk) -> {
               int sectionIndexx = level.method_31603(cyx);
               if (sectionIndexx >= 0 && sectionIndexx < level.method_32890()) {
                  class_2818 levelChunkx = (class_2818)level.method_8402(cxx, czx, class_2806.field_12803, false);
                  if (levelChunkx != null) {
                     class_2826 sectionx = levelChunkx.method_38259(sectionIndexx);
                     if (sectionx.method_38292()) {
                        selectedBlocks.add(class_2246.field_10124);
                     } else {
                        class_2841<class_2680> statesx = sectionx.method_12265();
                        boolean maybeHasUnseenValuex = statesx.method_19526(blockState -> !selectedBlocks.contains(blockState.method_26204()));
                        if (maybeHasUnseenValuex) {
                           int index = 0;

                           for (int zx = 0; zx < 16; zx++) {
                              for (int yx = 0; yx < 16; yx++) {
                                 short v = chunk[index++];
                                 if (v == -1) {
                                    selectedBlocks.add(((class_2680)statesx.method_12321(0, yx, zx)).method_26204());
                                    selectedBlocks.add(((class_2680)statesx.method_12321(1, yx, zx)).method_26204());
                                    selectedBlocks.add(((class_2680)statesx.method_12321(2, yx, zx)).method_26204());
                                    selectedBlocks.add(((class_2680)statesx.method_12321(3, yx, zx)).method_26204());
                                    selectedBlocks.add(((class_2680)statesx.method_12321(4, yx, zx)).method_26204());
                                    selectedBlocks.add(((class_2680)statesx.method_12321(5, yx, zx)).method_26204());
                                    selectedBlocks.add(((class_2680)statesx.method_12321(6, yx, zx)).method_26204());
                                    selectedBlocks.add(((class_2680)statesx.method_12321(7, yx, zx)).method_26204());
                                    selectedBlocks.add(((class_2680)statesx.method_12321(8, yx, zx)).method_26204());
                                    selectedBlocks.add(((class_2680)statesx.method_12321(9, yx, zx)).method_26204());
                                    selectedBlocks.add(((class_2680)statesx.method_12321(10, yx, zx)).method_26204());
                                    selectedBlocks.add(((class_2680)statesx.method_12321(11, yx, zx)).method_26204());
                                    selectedBlocks.add(((class_2680)statesx.method_12321(12, yx, zx)).method_26204());
                                    selectedBlocks.add(((class_2680)statesx.method_12321(13, yx, zx)).method_26204());
                                    selectedBlocks.add(((class_2680)statesx.method_12321(14, yx, zx)).method_26204());
                                    selectedBlocks.add(((class_2680)statesx.method_12321(15, yx, zx)).method_26204());
                                 } else {
                                    for (int xx = 0; xx < 16; xx++) {
                                       if ((v & 1 << xx) != 0) {
                                          selectedBlocks.add(((class_2680)statesx.method_12321(xx, yx, zx)).method_26204());
                                       }
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            });
         } else {
            class_2339 mutableBlockPos = new class_2339();
            buffer.forEach((xx, yx, zx) -> {
               class_2680 blockState = level.method_8320(mutableBlockPos.method_10103(xx, yx, zx));
               selectedBlocks.add(blockState.method_26204());
            });
         }
      }

      if (selectedBlocks.isEmpty()) {
         return null;
      }

      Set<class_2248> selectedBlocksCopy = selectedBlocks;
      return block -> selectedBlocksCopy.contains(block.getVanillaState().method_26204());
   }

   static {
      toBlockWidget.extraRender = () -> {
         if (fromHasProperties() && ImGui.checkbox(AxiomI18n.get("axiom.editorui.window.replace.copy_properties"), copyProperties)) {
            copyProperties = !copyProperties;
         }
      };
   }
}

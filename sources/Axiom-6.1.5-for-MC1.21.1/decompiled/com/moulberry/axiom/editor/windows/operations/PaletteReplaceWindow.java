package com.moulberry.axiom.editor.windows.operations;

import com.moulberry.axiom.VersionUtils;
import com.moulberry.axiom.block_maps.FamilyMap;
import com.moulberry.axiom.clipboard.Selection;
import com.moulberry.axiom.clipboard.SelectionBuffer;
import com.moulberry.axiom.custom_blocks.CustomBlock;
import com.moulberry.axiom.custom_blocks.CustomBlockState;
import com.moulberry.axiom.custom_blocks.ServerCustomBlocks;
import com.moulberry.axiom.editor.BlockList;
import com.moulberry.axiom.editor.EditorUI;
import com.moulberry.axiom.editor.EditorWindowType;
import com.moulberry.axiom.editor.ImGuiHelper;
import com.moulberry.axiom.editor.widgets.SelectBlockWidget;
import com.moulberry.axiom.i18n.AxiomI18n;
import com.moulberry.axiom.render.AxiomWorldRenderContext;
import com.moulberry.axiom.render.regions.ChunkedBlockRegion;
import com.moulberry.axiom.world_modification.BlockBuffer;
import com.moulberry.axiom.world_modification.CompressedBlockEntity;
import com.moulberry.axiom.world_modification.Dispatcher;
import com.moulberry.axiom.world_modification.HistoryEntry;
import imgui.moulberry92.ImGui;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_2769;
import net.minecraft.class_2338.class_2339;

public class PaletteReplaceWindow {
   private static CompletableFuture<PaletteReplaceWindow.PaletteReplaceState> stateFuture = null;
   private static boolean justOpenedBlockList = false;

   public static void renderWorld(AxiomWorldRenderContext rc) {
      if (EditorWindowType.PALETTE_REPLACE.isOpen() && stateFuture != null && stateFuture.isDone()) {
         PaletteReplaceWindow.PaletteReplaceState state = stateFuture.join();
         float opacity = (float)Math.sin(rc.nanos() / 1000000.0 / 50.0 / 8.0);
         state.changeRegion.render(rc, class_243.method_24954(state.offset), 0.75F + opacity * 0.25F, 0.3F - opacity * 0.2F);
      }
   }

   private static CustomBlock getBaseCustomBlock(class_2680 blockState) {
      CustomBlockState customOrVanilla = ServerCustomBlocks.getCustomOrVanillaStateFor(blockState);
      CustomBlock customBlock = customOrVanilla.getCustomBlock();
      if (customBlock instanceof class_2248 block) {
         FamilyMap.AxiomBlockFamily family = FamilyMap.getFamilyFor(block);
         if (family != null) {
            customBlock = (CustomBlock & class_2248)family.getBaseBlock();
         }
      }

      return customBlock;
   }

   public static void analyzeAndOpen() {
      SelectionBuffer selection = Selection.getSelectionBuffer();
      if (!selection.isEmpty()) {
         stateFuture = selection.callCopy(false, true).thenApply(PaletteReplaceWindow.PaletteReplaceState::new);
         justOpenedBlockList = true;
         EditorWindowType.PALETTE_REPLACE.setOpen(true);
      }
   }

   public static void render(BlockList blockList) {
      if (EditorWindowType.PALETTE_REPLACE.isOpen() && stateFuture != null) {
         if (EditorWindowType.PALETTE_REPLACE.begin("###PaletteReplaceBlocks", true)) {
            if (!stateFuture.isDone()) {
               ImGui.text(AxiomI18n.get("axiom.editorui.window.palette_replace.please_wait"));
               EditorWindowType.PALETTE_REPLACE.end();
               justOpenedBlockList = true;
               return;
            }

            PaletteReplaceWindow.PaletteReplaceState state = stateFuture.join();
            int newSelectedReplace = ImGuiHelper.blockScrollListIndex(
               state.replacedBlockList, (int)(384.0F * EditorUI.getUiScale()), (int)(128.0F * EditorUI.getUiScale()), justOpenedBlockList
            );
            if (newSelectedReplace >= 0) {
               state.selectedReplace = newSelectedReplace;
               state.selectBlockWidget.open();
            }

            if (state.selectedReplace >= 0) {
               state.selectBlockWidget.render("Replacement", blockList);
               CustomBlockState replaceWithState = state.selectBlockWidget.getResultState();
               if (replaceWithState != null) {
                  CustomBlock replaceWithBlock = replaceWithState.getCustomBlock();
                  CustomBlock replaceFromBlock = state.originalBlockList.get(state.selectedReplace).state().getCustomBlock();
                  boolean changed;
                  if (replaceFromBlock == replaceWithBlock) {
                     CustomBlock replaceOld = state.replacements.remove(replaceFromBlock);
                     state.replacedBlockList.set(state.selectedReplace, state.originalBlockList.get(state.selectedReplace));
                     changed = replaceOld != null;
                  } else {
                     CustomBlock replaceOld = state.replacements.put(replaceFromBlock, replaceWithBlock);
                     state.replacedBlockList.set(state.selectedReplace, state.blockToEntry.get(replaceWithBlock));
                     changed = replaceOld != replaceWithBlock;
                  }

                  if (changed) {
                     state.updateChangeRegion();
                  }

                  state.selectedReplace = -1;
               }
            }

            if (!state.replacements.isEmpty()) {
               if (ImGui.collapsingHeader(AxiomI18n.get("axiom.editorui.window.palette_replace.replacements"))) {
                  for (Entry<CustomBlock, CustomBlock> entry : state.replacements.entrySet()) {
                     ImGui.text(entry.getKey().axiom$getIdentifier() + " => " + entry.getValue().axiom$getIdentifier());
                  }
               }

               if (ImGui.button(AxiomI18n.get("axiom.editorui.window.palette_replace.reset_changes"))) {
                  state.replacedBlockList = new ArrayList<>(state.originalBlockList);
                  state.replacements.clear();
                  state.updateChangeRegion();
               }

               ImGui.sameLine();
               if (ImGui.button(AxiomI18n.get("axiom.editorui.window.palette_replace.apply_changes"))) {
                  state.apply();
               }
            }
         }

         EditorWindowType.PALETTE_REPLACE.end();
         justOpenedBlockList = false;
      }
   }

   private static class PaletteReplaceState {
      private final ChunkedBlockRegion originalRegion;
      private final Long2ObjectMap<CompressedBlockEntity> originalBlockEntities;
      private final ChunkedBlockRegion changeRegion = new ChunkedBlockRegion();
      private final class_2338 offset;
      private final SelectBlockWidget selectBlockWidget;
      private final List<BlockList.Entry> originalBlockList;
      private List<BlockList.Entry> replacedBlockList;
      private final Map<CustomBlock, BlockList.Entry> blockToEntry = new HashMap<>();
      private final Map<CustomBlock, CustomBlock> replacements = new LinkedHashMap<>();
      private int selectedReplace = -1;

      public PaletteReplaceState(SelectionBuffer.CopyResult copyResult) {
         this.originalRegion = copyResult.chunkedBlockRegion();
         this.originalBlockEntities = copyResult.blockEntities();
         this.offset = copyResult.realOffset().method_35830(-1);
         Object2IntOpenHashMap<CustomBlock> counts = new Object2IntOpenHashMap();
         counts.defaultReturnValue(0);
         this.originalRegion.forEachEntry((x, y, z, blockState) -> {
            CustomBlock customBlock = PaletteReplaceWindow.getBaseCustomBlock(blockState);
            counts.addTo(customBlock, 1);
         });
         this.selectBlockWidget = new SelectBlockWidget(false);
         this.originalBlockList = new ArrayList<>();

         for (BlockList.Entry entry : EditorUI.getBlockList().getAllBlocks()) {
            this.blockToEntry.put(entry.state().getCustomBlock(), entry);
            if (counts.containsKey(entry.state().getCustomBlock())) {
               this.originalBlockList.add(entry);
            }
         }

         this.originalBlockList.sort(Comparator.comparingInt(entryx -> -counts.getOrDefault(entryx.state().getCustomBlock(), 0)));
         this.replacedBlockList = new ArrayList<>(this.originalBlockList);
      }

      public void updateChangeRegion() {
         this.changeRegion.clear();
         if (!this.replacements.isEmpty()) {
            class_2339 mutableBlockPos = new class_2339();
            this.originalRegion
               .forEachEntry(
                  (x, y, z, originalBlockState) -> {
                     CustomBlockState originalCustomBlockState = ServerCustomBlocks.getCustomOrVanillaStateFor(originalBlockState);
                     if (originalCustomBlockState.getCustomBlock() instanceof class_2248 originalBlock) {
                        FamilyMap.AxiomBlockFamily family = FamilyMap.getFamilyFor(originalBlock);
                        if (family != null) {
                           CustomBlock changedBaseBlock = this.replacements.get((CustomBlock)family.getBaseBlock());
                           if (changedBaseBlock instanceof class_2248 changedVanillaBlock) {
                              FamilyMap.AxiomBlockFamily typeReplaceFamily = FamilyMap.getFamilyForBase(changedVanillaBlock);
                              if (typeReplaceFamily != null) {
                                 class_2680 to = FamilyMap.typeReplace(
                                    originalBlockState, typeReplaceFamily, mutableBlockPos.method_10103(x, y, z), this.originalRegion
                                 );
                                 if (to != null) {
                                    this.changeRegion.addBlock(x, y, z, to);
                                    return;
                                 }
                              }
                           }
                        }
                     }

                     CustomBlock changedCustomBlock = this.replacements.get(originalCustomBlockState.getCustomBlock());
                     if (changedCustomBlock != null) {
                        CustomBlockState newBlockState = changedCustomBlock.axiom$defaultCustomState();

                        for (class_2769<?> property : originalBlockState.method_28501()) {
                           if (newBlockState.axiomHasProperty(property)) {
                              newBlockState = newBlockState.setPropertyUnsafe(
                                 property, originalCustomBlockState.getProperty((class_2769<Comparable<?>>)property)
                              );
                           }
                        }

                        this.changeRegion.addBlock(x, y, z, newBlockState.getVanillaState());
                     }
                  }
               );
         }
      }

      public void apply() {
         BlockBuffer forwards = new BlockBuffer();
         BlockBuffer backwards = new BlockBuffer();
         int xo = this.offset.method_10263();
         int yo = this.offset.method_10264();
         int zo = this.offset.method_10260();
         this.changeRegion
            .forEachEntry(
               (x, y, z, newBlockState) -> {
                  class_2680 oldBlockState = this.originalRegion.getBlockStateOrAir(x, y, z);
                  if (newBlockState != oldBlockState) {
                     forwards.set(x + xo, y + yo, z + zo, newBlockState);
                     backwards.set(x + xo, y + yo, z + zo, oldBlockState);
                     if (!oldBlockState.method_27852(newBlockState.method_26204())
                        && !VersionUtils.helperShouldChangedStateKeepBlockEntity(newBlockState, oldBlockState)) {
                        CompressedBlockEntity oldBlockEntity = (CompressedBlockEntity)this.originalBlockEntities.get(class_2338.method_10064(x, y, z));
                        if (oldBlockEntity != null) {
                           backwards.putBlockEntity(x + xo, y + yo, z + zo, oldBlockEntity);
                        }
                     }
                  }
               }
            );
         class_2338 center = this.originalRegion.getCenter();
         String historyDescription = AxiomI18n.get("axiom.history_description.updated", this.changeRegion.count());
         Dispatcher.push(new HistoryEntry<>(forwards, backwards, center, historyDescription, 0, null));
      }
   }
}

package com.github.rinorsi.cadeditor.client;

import com.github.franckyi.guapi.api.Guapi;
import com.github.franckyi.guapi.api.GuapiHelper;
import com.github.franckyi.guapi.api.node.Node;
import com.github.franckyi.guapi.api.node.Scene;
import com.github.rinorsi.cadeditor.client.context.BlockEditorContext;
import com.github.rinorsi.cadeditor.client.context.EditorContext;
import com.github.rinorsi.cadeditor.client.context.EntityEditorContext;
import com.github.rinorsi.cadeditor.client.context.ItemEditorContext;
import com.github.rinorsi.cadeditor.client.screen.model.BlockEditorModel;
import com.github.rinorsi.cadeditor.client.screen.model.ConfigEditorScreenModel;
import com.github.rinorsi.cadeditor.client.screen.model.EntityEditorModel;
import com.github.rinorsi.cadeditor.client.screen.model.ItemEditorModel;
import com.github.rinorsi.cadeditor.client.screen.model.NBTEditorModel;
import com.github.rinorsi.cadeditor.client.screen.model.SNBTEditorModel;
import com.github.rinorsi.cadeditor.client.screen.model.UpdateLogScreenModel;
import com.github.rinorsi.cadeditor.client.screen.model.VaultScreenModel;
import com.github.rinorsi.cadeditor.client.screen.model.selection.ColorSelectionScreenModel;
import com.github.rinorsi.cadeditor.client.screen.model.selection.ListSelectionFilter;
import com.github.rinorsi.cadeditor.client.screen.model.selection.ListSelectionScreenModel;
import com.github.rinorsi.cadeditor.client.screen.model.selection.element.ListSelectionElementModel;
import com.github.rinorsi.cadeditor.client.screen.mvc.ColorSelectionScreenMVC;
import com.github.rinorsi.cadeditor.client.screen.mvc.ConfigEditorMVC;
import com.github.rinorsi.cadeditor.client.screen.mvc.ListSelectionScreenMVC;
import com.github.rinorsi.cadeditor.client.screen.mvc.NBTEditorMVC;
import com.github.rinorsi.cadeditor.client.screen.mvc.SNBTEditorMVC;
import com.github.rinorsi.cadeditor.client.screen.mvc.StandardEditorMVC;
import com.github.rinorsi.cadeditor.client.screen.mvc.UpdateLogScreenMVC;
import com.github.rinorsi.cadeditor.client.screen.mvc.VaultScreenMVC;
import com.github.rinorsi.cadeditor.client.util.ScreenScalingManager;
import com.github.rinorsi.cadeditor.common.EditorType;
import com.github.rinorsi.cadeditor.common.ModTexts;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class ModScreenHandler {
   private static final Logger LOGGER = LogManager.getLogger();

   public static void openSettingsScreen() {
      openScaledScreen(GuapiHelper.mvc(ConfigEditorMVC.INSTANCE, new ConfigEditorScreenModel()));
   }

   public static void openUpdateLogScreen() {
      openScaledScreen(GuapiHelper.mvc(UpdateLogScreenMVC.INSTANCE, new UpdateLogScreenModel()));
   }

   public static void openListSelectionScreen(
      MutableComponent title, String attributeName, List<? extends ListSelectionElementModel> items, Consumer<String> action
   ) {
      openListSelectionScreen(title, attributeName, items, action, false, null, Set.of(), Collections.emptyList(), null);
   }

   public static void openListSelectionScreen(
      MutableComponent title,
      String attributeName,
      List<? extends ListSelectionElementModel> items,
      Consumer<String> action,
      boolean multiSelect,
      Consumer<List<ResourceLocation>> multiAction,
      Set<ResourceLocation> initiallySelected
   ) {
      openListSelectionScreen(title, attributeName, items, action, multiSelect, multiAction, initiallySelected, Collections.emptyList(), null);
   }

   public static void openListSelectionScreen(
      MutableComponent title,
      String attributeName,
      List<? extends ListSelectionElementModel> items,
      Consumer<String> action,
      List<ListSelectionFilter> filters,
      String initialFilterId
   ) {
      openListSelectionScreen(title, attributeName, items, action, false, null, Set.of(), filters, initialFilterId);
   }

   public static void openListSelectionScreen(
      MutableComponent title,
      String attributeName,
      List<? extends ListSelectionElementModel> items,
      Consumer<String> action,
      boolean multiSelect,
      Consumer<List<ResourceLocation>> multiAction,
      Set<ResourceLocation> initiallySelected,
      List<ListSelectionFilter> filters,
      String initialFilterId
   ) {
      openScaledScreen(
         GuapiHelper.mvc(
            ListSelectionScreenMVC.INSTANCE,
            new ListSelectionScreenModel(
               title,
               attributeName,
               items,
               action,
               multiSelect,
               multiAction,
               initiallySelected,
               filters == null ? Collections.emptyList() : filters,
               initialFilterId
            )
         )
      );
   }

   public static void openColorSelectionScreen(ColorSelectionScreenModel.Target target, int color, Consumer<String> action) {
      openScaledScreen(GuapiHelper.mvc(ColorSelectionScreenMVC.INSTANCE, new ColorSelectionScreenModel(target, action, color)));
   }

   public static void openVault() {
      openScaledScreen(GuapiHelper.mvc(VaultScreenMVC.INSTANCE, new VaultScreenModel()));
   }

   private static void openScaledScreen(Node root) {
      openScaledScreen(root, false);
   }

   private static void openScaledScreen(Node root, boolean replace) {
      Consumer<Scene> action = replace ? Guapi.getScreenHandler()::replaceScene : Guapi.getScreenHandler()::showScene;

      try {
         action.accept(GuapiHelper.scene(root, true, true).show(scene -> {
            ScreenScalingManager.get().setBaseScale(ClientConfiguration.INSTANCE.getEditorScale());
            scene.widthProperty().addListener(ScreenScalingManager.get()::refresh);
            scene.heightProperty().addListener(ScreenScalingManager.get()::refresh);
         }).hide(scene -> {
            ClientConfiguration.INSTANCE.setEditorScale(ScreenScalingManager.get().getScaleAndReset());
            ClientConfiguration.save();
         }));
      } catch (Exception e) {
         LOGGER.error("打开界面时出错", e);
         ClientUtil.showMessage(ModTexts.Messages.ERROR_GENERIC);
      }
   }

   public static void openEditor(EditorType editorType, EditorContext<?> context) {
      openEditor(editorType, context, false);
   }

   public static void openEditor(EditorType editorType, EditorContext<?> context, boolean replace) {
      if (editorType != EditorType.STANDARD && context.getTag() == null) {
         ClientUtil.showMessage(ModTexts.Messages.NO_BLOCK_DATA);
      } else {
         openScaledScreen(switch (editorType) {
            case STANDARD -> {
               if (context instanceof ItemEditorContext ctx) {
                  yield GuapiHelper.mvc(StandardEditorMVC.INSTANCE, new ItemEditorModel(ctx));
               } else if (context instanceof BlockEditorContext ctx) {
                  yield GuapiHelper.mvc(StandardEditorMVC.INSTANCE, new BlockEditorModel(ctx));
               } else {
                  if (!(context instanceof EntityEditorContext ctx)) {
                     throw new IllegalStateException("context should be an instance of ItemEditorContext, BlockEditorContext or EntityEditorContext");
                  }

                  yield GuapiHelper.mvc(StandardEditorMVC.INSTANCE, new EntityEditorModel(ctx));
               }
            }
            case NBT -> GuapiHelper.mvc(NBTEditorMVC.INSTANCE, new NBTEditorModel(context));
            case SNBT -> GuapiHelper.mvc(SNBTEditorMVC.INSTANCE, new SNBTEditorModel(context));
         }, replace);
      }
   }
}

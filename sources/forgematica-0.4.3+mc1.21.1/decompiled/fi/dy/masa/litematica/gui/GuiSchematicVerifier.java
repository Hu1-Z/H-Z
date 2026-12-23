package fi.dy.masa.litematica.gui;

import fi.dy.masa.litematica.config.Configs;
import fi.dy.masa.litematica.config.Hotkeys;
import fi.dy.masa.litematica.gui.widgets.WidgetListSchematicVerificationResults;
import fi.dy.masa.litematica.gui.widgets.WidgetSchematicVerificationResult;
import fi.dy.masa.litematica.render.infohud.InfoHud;
import fi.dy.masa.litematica.render.infohud.RenderPhase;
import fi.dy.masa.litematica.schematic.placement.SchematicPlacement;
import fi.dy.masa.litematica.schematic.verifier.SchematicVerifier;
import fi.dy.masa.litematica.util.BlockInfoListType;
import fi.dy.masa.litematica.world.SchematicWorldHandler;
import fi.dy.masa.litematica.world.WorldSchematic;
import fi.dy.masa.malilib.gui.GuiListBase;
import fi.dy.masa.malilib.gui.Message.MessageType;
import fi.dy.masa.malilib.gui.button.ButtonBase;
import fi.dy.masa.malilib.gui.button.ButtonGeneric;
import fi.dy.masa.malilib.gui.button.IButtonActionListener;
import fi.dy.masa.malilib.gui.interfaces.ISelectionListener;
import fi.dy.masa.malilib.interfaces.ICompletionListener;
import fi.dy.masa.malilib.util.GuiUtils;
import fi.dy.masa.malilib.util.InfoUtils;
import fi.dy.masa.malilib.util.StringUtils;
import javax.annotation.Nullable;

public class GuiSchematicVerifier
   extends GuiListBase<GuiSchematicVerifier.BlockMismatchEntry, WidgetSchematicVerificationResult, WidgetListSchematicVerificationResults>
   implements ISelectionListener<GuiSchematicVerifier.BlockMismatchEntry>,
   ICompletionListener {
   private static SchematicVerifier verifierLast;
   private static SchematicVerifier.MismatchType resultMode = SchematicVerifier.MismatchType.ALL;
   private final SchematicPlacement placement;
   private final SchematicVerifier verifier;

   public GuiSchematicVerifier(SchematicPlacement placement) {
      super(10, 60);
      this.title = StringUtils.translate("litematica.gui.title.schematic_verifier", new Object[]{placement.getName()});
      this.placement = placement;
      this.verifier = placement.getSchematicVerifier();
      SchematicVerifier verifier = placement.getSchematicVerifier();
      if (verifier != verifierLast) {
         WidgetSchematicVerificationResult.setMaxNameLengths(verifier.getMismatchOverviewCombined());
         verifierLast = verifier;
      }
   }

   protected int getBrowserWidth() {
      return this.width - 20;
   }

   protected int getBrowserHeight() {
      return this.height - 94;
   }

   public void initGui() {
      super.initGui();
      int x = 12;
      int y = 20;
      x += this.createButton(x, y, -1, GuiSchematicVerifier.ButtonListener.Type.START) + 4;
      x += this.createButton(x, y, -1, GuiSchematicVerifier.ButtonListener.Type.STOP) + 4;
      x += this.createButton(x, y, -1, GuiSchematicVerifier.ButtonListener.Type.RESET_VERIFIER) + 4;
      x += this.createButton(x, y, -1, GuiSchematicVerifier.ButtonListener.Type.SET_LIST_TYPE) + 4;
      x += this.createButton(x, y, -1, GuiSchematicVerifier.ButtonListener.Type.RESET_IGNORED) + 4;
      this.createButton(x, y, -1, GuiSchematicVerifier.ButtonListener.Type.TOGGLE_INFO_HUD);
      y += 22;
      int var19 = 12;
      var19 += this.createButton(var19, y, -1, GuiSchematicVerifier.ButtonListener.Type.SET_RESULT_MODE_ALL) + 4;
      var19 += this.createButton(var19, y, -1, GuiSchematicVerifier.ButtonListener.Type.SET_RESULT_MODE_WRONG_BLOCKS) + 4;
      var19 += this.createButton(var19, y, -1, GuiSchematicVerifier.ButtonListener.Type.SET_RESULT_MODE_WRONG_STATES) + 4;
      var19 += this.createButton(var19, y, -1, GuiSchematicVerifier.ButtonListener.Type.SET_RESULT_MODE_EXTRA) + 4;
      var19 += this.createButton(var19, y, -1, GuiSchematicVerifier.ButtonListener.Type.SET_RESULT_MODE_MISSING) + 4;
      var19 += this.createButton(var19, y, -1, GuiSchematicVerifier.ButtonListener.Type.SET_RESULT_MODE_CORRECT) + 4;
      if (Configs.Generic.ENABLE_DIFFERENT_BLOCKS.getBooleanValue()) {
         var19 += this.createButton(var19, y, -1, GuiSchematicVerifier.ButtonListener.Type.SET_RESULT_MODE_DIFF_BLOCKS) + 4;
      }

      y = this.getScreenHeight() - 36;
      if (this.verifier.isActive()) {
         String str = StringUtils.translate(
            "litematica.gui.label.schematic_verifier.status.verifying", new Object[]{this.verifier.getUnseenChunks(), this.verifier.getTotalChunks()}
         );
         this.addLabel(12, y, 100, 12, -986896, new String[]{str});
      } else if (this.verifier.isFinished()) {
         Integer wb = this.verifier.getMismatchedBlocks();
         Integer ws = this.verifier.getMismatchedStates();
         Integer m = this.verifier.getMissingBlocks();
         Integer e = this.verifier.getExtraBlocks();
         Integer c = this.verifier.getCorrectStatesCount();
         Integer d = this.verifier.getDiffBlocks();
         Integer t = this.verifier.getSchematicTotalBlocks();
         String str = StringUtils.translate("litematica.gui.label.schematic_verifier.status.done_errors.no_diff", new Object[]{wb, ws, m, e});
         if (Configs.Generic.ENABLE_DIFFERENT_BLOCKS.getBooleanValue()) {
            str = StringUtils.translate("litematica.gui.label.schematic_verifier.status.done_errors", new Object[]{wb, ws, m, e, d});
         }

         this.addLabel(12, y, 100, 12, -986896, new String[]{str});
         str = StringUtils.translate("litematica.gui.label.schematic_verifier.status.done_correct_total", new Object[]{c, t});
         this.addLabel(12, y + 14, 100, 12, -986896, new String[]{str});
      }

      GuiMainMenu.ButtonListenerChangeMenu.ButtonType type = GuiMainMenu.ButtonListenerChangeMenu.ButtonType.MAIN_MENU;
      String label = StringUtils.translate(type.getLabelKey(), new Object[0]);
      int buttonWidth = this.getStringWidth(label) + 20;
      var19 = this.width - buttonWidth - 10;
      ButtonGeneric button = new ButtonGeneric(var19, y, buttonWidth, 20, label, new String[0]);
      this.addButton(button, new GuiMainMenu.ButtonListenerChangeMenu(type, this.getParent()));
   }

   private int createButton(int x, int y, int width, GuiSchematicVerifier.ButtonListener.Type type) {
      GuiSchematicVerifier.ButtonListener listener = new GuiSchematicVerifier.ButtonListener(type, this.placement, this);
      boolean enabled = true;
      String label = "";
      switch (type) {
         case SET_RESULT_MODE_ALL:
            if (Configs.Generic.ENABLE_DIFFERENT_BLOCKS.getBooleanValue()) {
               label = SchematicVerifier.MismatchType.ALL.getDisplayname();
            } else {
               label = StringUtils.translate("litematica.gui.label.schematic_verifier_display_type.all_not_ignored", new Object[0]);
            }

            enabled = resultMode != SchematicVerifier.MismatchType.ALL;
            break;
         case SET_RESULT_MODE_WRONG_BLOCKS:
            label = SchematicVerifier.MismatchType.WRONG_BLOCK.getDisplayname();
            enabled = resultMode != SchematicVerifier.MismatchType.WRONG_BLOCK;
            break;
         case SET_RESULT_MODE_DIFF_BLOCKS:
            label = SchematicVerifier.MismatchType.DIFF_BLOCK.getDisplayname();
            enabled = resultMode != SchematicVerifier.MismatchType.DIFF_BLOCK;
            break;
         case SET_RESULT_MODE_WRONG_STATES:
            label = SchematicVerifier.MismatchType.WRONG_STATE.getDisplayname();
            enabled = resultMode != SchematicVerifier.MismatchType.WRONG_STATE;
            break;
         case SET_RESULT_MODE_EXTRA:
            label = SchematicVerifier.MismatchType.EXTRA.getDisplayname();
            enabled = resultMode != SchematicVerifier.MismatchType.EXTRA;
            break;
         case SET_RESULT_MODE_MISSING:
            label = SchematicVerifier.MismatchType.MISSING.getDisplayname();
            enabled = resultMode != SchematicVerifier.MismatchType.MISSING;
            break;
         case SET_RESULT_MODE_CORRECT:
            label = SchematicVerifier.MismatchType.CORRECT_STATE.getDisplayname();
            enabled = resultMode != SchematicVerifier.MismatchType.CORRECT_STATE;
            break;
         case START:
            if (this.verifier.isPaused()) {
               label = StringUtils.translate("litematica.gui.button.schematic_verifier.resume", new Object[0]);
            } else {
               label = StringUtils.translate("litematica.gui.button.schematic_verifier.start", new Object[0]);
               enabled = !this.verifier.isActive();
            }
            break;
         case STOP:
            label = StringUtils.translate("litematica.gui.button.schematic_verifier.stop", new Object[0]);
            enabled = this.verifier.isActive();
            break;
         case RESET_VERIFIER:
            label = StringUtils.translate("litematica.gui.button.schematic_verifier.reset_verifier", new Object[0]);
            enabled = this.verifier.isActive() || this.verifier.isPaused() || this.verifier.isFinished();
            break;
         case SET_LIST_TYPE: {
            String str = this.placement.getSchematicVerifierType().getDisplayName();
            label = StringUtils.translate("litematica.gui.button.schematic_verifier.range_type", new Object[]{str});
            break;
         }
         case RESET_IGNORED:
            label = StringUtils.translate("litematica.gui.button.schematic_verifier.reset_ignored", new Object[0]);
            enabled = this.verifier.getIgnoredMismatches().size() > 0;
            break;
         case TOGGLE_INFO_HUD: {
            boolean val = InfoHud.getInstance().isEnabled() && this.verifier.getShouldRenderText(RenderPhase.POST);
            String str = (val ? TXT_GREEN : TXT_RED) + StringUtils.translate("litematica.message.value." + (val ? "on" : "off"), new Object[0]) + TXT_RST;
            label = StringUtils.translate("litematica.gui.button.schematic_verifier.toggle_info_hud", new Object[]{str});
         }
      }

      if (width == -1) {
         width = this.getStringWidth(label) + 10;
      }

      ButtonGeneric button = new ButtonGeneric(x, y, width, 20, label, new String[0]);
      button.setEnabled(enabled);
      this.addButton(button, listener);
      return width;
   }

   public SchematicPlacement getPlacement() {
      return this.placement;
   }

   public SchematicVerifier.MismatchType getResultMode() {
      return resultMode;
   }

   private void setResultMode(SchematicVerifier.MismatchType type) {
      resultMode = type;
   }

   public void onTaskCompleted() {
      if (GuiUtils.getCurrentScreen() == this) {
         SchematicVerifier verifier = this.verifier;
         WidgetSchematicVerificationResult.setMaxNameLengths(verifier.getMismatchOverviewCombined());
         this.initGui();
      }
   }

   public void onSelectionChange(@Nullable GuiSchematicVerifier.BlockMismatchEntry entry) {
      if (entry != null) {
         if (entry.type == GuiSchematicVerifier.BlockMismatchEntry.Type.HEADER) {
            this.verifier.updateRequiredChunksStringList();
         } else if (entry.type == GuiSchematicVerifier.BlockMismatchEntry.Type.CATEGORY_TITLE) {
            this.verifier.toggleMismatchCategorySelected(entry.mismatchType);
         } else if (entry.type == GuiSchematicVerifier.BlockMismatchEntry.Type.DATA) {
            this.verifier.toggleMismatchEntrySelected(entry.blockMismatch);
         }

         if (!Configs.InfoOverlays.VERIFIER_OVERLAY_ENABLED.getBooleanValue()) {
            String name = Configs.InfoOverlays.VERIFIER_OVERLAY_ENABLED.getName();
            String hotkeyName = Hotkeys.TOGGLE_VERIFIER_OVERLAY_RENDERING.getName();
            String hotkeyVal = Hotkeys.TOGGLE_VERIFIER_OVERLAY_RENDERING.getKeybind().getKeysDisplayString();
            InfoUtils.showGuiOrInGameMessage(
               MessageType.WARNING, "litematica.message.warn.schematic_verifier.overlay_disabled", new Object[]{name, hotkeyName, hotkeyVal}
            );
         }
      }
   }

   protected ISelectionListener<GuiSchematicVerifier.BlockMismatchEntry> getSelectionListener() {
      return this;
   }

   protected WidgetListSchematicVerificationResults createListWidget(int listX, int listY) {
      return new WidgetListSchematicVerificationResults(listX, listY, this.getBrowserWidth(), this.getBrowserHeight(), this);
   }

   public static class BlockMismatchEntry {
      public final GuiSchematicVerifier.BlockMismatchEntry.Type type;
      @Nullable
      public final SchematicVerifier.MismatchType mismatchType;
      @Nullable
      public final SchematicVerifier.BlockMismatch blockMismatch;
      @Nullable
      public final String header1;
      @Nullable
      public final String header2;

      public BlockMismatchEntry(SchematicVerifier.MismatchType mismatchType, String title) {
         this.type = GuiSchematicVerifier.BlockMismatchEntry.Type.CATEGORY_TITLE;
         this.mismatchType = mismatchType;
         this.blockMismatch = null;
         this.header1 = title;
         this.header2 = null;
      }

      public BlockMismatchEntry(String header1, String header2) {
         this.type = GuiSchematicVerifier.BlockMismatchEntry.Type.HEADER;
         this.mismatchType = null;
         this.blockMismatch = null;
         this.header1 = header1;
         this.header2 = header2;
      }

      public BlockMismatchEntry(SchematicVerifier.MismatchType mismatchType, SchematicVerifier.BlockMismatch blockMismatch) {
         this.type = GuiSchematicVerifier.BlockMismatchEntry.Type.DATA;
         this.mismatchType = mismatchType;
         this.blockMismatch = blockMismatch;
         this.header1 = null;
         this.header2 = null;
      }

      @Override
      public int hashCode() {
         int prime = 31;
         int result = 1;
         result = 31 * result + (this.blockMismatch == null ? 0 : this.blockMismatch.hashCode());
         result = 31 * result + (this.header1 == null ? 0 : this.header1.hashCode());
         result = 31 * result + (this.header2 == null ? 0 : this.header2.hashCode());
         result = 31 * result + (this.mismatchType == null ? 0 : this.mismatchType.hashCode());
         return 31 * result + (this.type == null ? 0 : this.type.hashCode());
      }

      @Override
      public boolean equals(Object obj) {
         if (this == obj) {
            return true;
         }

         if (obj == null) {
            return false;
         }

         if (this.getClass() != obj.getClass()) {
            return false;
         }

         GuiSchematicVerifier.BlockMismatchEntry other = (GuiSchematicVerifier.BlockMismatchEntry)obj;
         if (this.blockMismatch == null) {
            if (other.blockMismatch != null) {
               return false;
            }
         } else if (!this.blockMismatch.equals(other.blockMismatch)) {
            return false;
         }

         if (this.header1 == null) {
            if (other.header1 != null) {
               return false;
            }
         } else if (!this.header1.equals(other.header1)) {
            return false;
         }

         if (this.header2 == null) {
            if (other.header2 != null) {
               return false;
            }
         } else if (!this.header2.equals(other.header2)) {
            return false;
         }

         return this.mismatchType != other.mismatchType ? false : this.type == other.type;
      }

      public enum Type {
         HEADER,
         CATEGORY_TITLE,
         DATA;
      }
   }

   private static class ButtonListener implements IButtonActionListener {
      private final GuiSchematicVerifier parent;
      private final GuiSchematicVerifier.ButtonListener.Type type;

      public ButtonListener(GuiSchematicVerifier.ButtonListener.Type type, SchematicPlacement placement, GuiSchematicVerifier parent) {
         this.parent = parent;
         this.type = type;
      }

      public void actionPerformedWithButton(ButtonBase button, int mouseButton) {
         switch (this.type) {
            case SET_RESULT_MODE_ALL:
               this.parent.setResultMode(SchematicVerifier.MismatchType.ALL);
               break;
            case SET_RESULT_MODE_WRONG_BLOCKS:
               this.parent.setResultMode(SchematicVerifier.MismatchType.WRONG_BLOCK);
               break;
            case SET_RESULT_MODE_DIFF_BLOCKS:
               this.parent.setResultMode(SchematicVerifier.MismatchType.DIFF_BLOCK);
               break;
            case SET_RESULT_MODE_WRONG_STATES:
               this.parent.setResultMode(SchematicVerifier.MismatchType.WRONG_STATE);
               break;
            case SET_RESULT_MODE_EXTRA:
               this.parent.setResultMode(SchematicVerifier.MismatchType.EXTRA);
               break;
            case SET_RESULT_MODE_MISSING:
               this.parent.setResultMode(SchematicVerifier.MismatchType.MISSING);
               break;
            case SET_RESULT_MODE_CORRECT:
               this.parent.setResultMode(SchematicVerifier.MismatchType.CORRECT_STATE);
               break;
            case START:
               WorldSchematic world = SchematicWorldHandler.getSchematicWorld();
               if (world != null) {
                  SchematicVerifier verifierx = this.parent.verifier;
                  if (this.parent.verifier.isPaused()) {
                     verifierx.resume();
                  } else {
                     verifierx.startVerification(this.parent.mc.level, world, this.parent.placement, this.parent);
                  }
               } else {
                  this.parent.addMessage(MessageType.ERROR, "litematica.error.generic.schematic_world_not_loaded", new Object[0]);
               }

               GuiSchematicVerifier.verifierLast = null;
               break;
            case STOP:
               this.parent.verifier.stopVerification();
               break;
            case RESET_VERIFIER:
               this.parent.verifier.reset();
               break;
            case SET_LIST_TYPE:
               SchematicPlacement placement = this.parent.placement;
               this.parent.verifier.reset();
               BlockInfoListType type = placement.getSchematicVerifierType();
               placement.setSchematicVerifierType((BlockInfoListType)type.cycle(mouseButton == 0));
               break;
            case RESET_IGNORED:
               this.parent.verifier.resetIgnoredStateMismatches();
               break;
            case TOGGLE_INFO_HUD:
               SchematicVerifier verifier = this.parent.verifier;
               verifier.toggleShouldRenderInfoHUD();
               if (verifier.getShouldRenderText(RenderPhase.POST)) {
                  InfoHud.getInstance().addInfoHudRenderer(verifier, true);
               } else {
                  InfoHud.getInstance().removeInfoHudRenderer(verifier, false);
               }
         }

         this.parent.initGui();
      }

      public enum Type {
         SET_RESULT_MODE_ALL,
         SET_RESULT_MODE_WRONG_BLOCKS,
         SET_RESULT_MODE_DIFF_BLOCKS,
         SET_RESULT_MODE_WRONG_STATES,
         SET_RESULT_MODE_EXTRA,
         SET_RESULT_MODE_MISSING,
         SET_RESULT_MODE_CORRECT,
         START,
         STOP,
         RESET_VERIFIER,
         SET_LIST_TYPE,
         RESET_IGNORED,
         TOGGLE_INFO_HUD;
      }
   }
}

package bin.cnpcplus.script.client;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import noppes.npcs.controllers.ScriptContainer;
import noppes.npcs.shared.client.gui.components.GuiTextArea;
import noppes.npcs.shared.client.gui.components.TextContainer;
import noppes.npcs.shared.client.gui.components.TextContainer.MarkUp;
import top.cnpcplus.api.script.ApiText;
import top.cnpcplus.api.script.ScriptCheckApi;
import top.cnpcplus.api.script.ScriptCompletionApi;
import top.cnpcplus.api.script.ScriptDiagnosticApi;
import top.cnpcplus.api.script.ScriptEditorApi;
import top.cnpcplus.api.script.ScriptLanguageApi;
import top.cnpcplus.api.script.ScriptMetadataApi;
import top.cnpcplus.mixin.TextLineAccess;
import top.cnpcplus.transport.client.TextAreaSelectionAccess;

@OnlyIn(Dist.CLIENT)
public final class ScriptTextArea extends GuiTextArea {
   private static final int STATUS_HEIGHT = 48;
   private static final int POPUP_ROWS = 6;
   private static final int ROW_HEIGHT = 12;
   private final ScriptContainer owner;
   private final String context;
   private final String language;
   private final List<String> hooks;
   private String checkedText;
   private String dismissedText;
   private String staticText;
   private int checkedCursor = -1;
   private int dismissedCursor = -1;
   private int selected;
   private int firstVisible;
   private int popupX;
   private int popupY;
   private int popupWidth;
   private int popupRows;
   private ScriptCompletionApi.Result result;
   private List<String> hints = List.of();
   private String completionError = "";
   private long completionRevision = -1L;
   private TextContainer marked;
   private ScriptDiagnosticApi.RuntimeDiagnostic markedRuntime;
   private long editorRevision = -1L;
   private List<ScriptCheckApi.Finding> markedWarnings = List.of();
   private List<ScriptCheckApi.Finding> staticDiagnostics = List.of();
   private boolean jumped;
   private String status = "";
   private String checkStatus = "";
   private String referenceText = "";
   private int statusColor;
   private int referenceScroll;
   private int referenceRows;
   private boolean referenceHovered;

   public ScriptTextArea(int id, int x, int y, int width, int height, String text, ScriptContainer owner, String context, String language, List<String> hooks) {
      super(id, x, y, width, Math.max(24, height - 48), text);
      this.owner = owner;
      this.context = context;
      this.hooks = hooks == null ? List.of() : new ArrayList<>(hooks);
      this.language = language == null ? "" : language;
   }

   private TextAreaSelectionAccess access() {
      return (TextAreaSelectionAccess)this;
   }

   private Font font() {
      return Minecraft.getInstance().font;
   }

   public boolean hasPopup() {
      return this.active && this.result != null && !this.result.suggestions().isEmpty();
   }

   private boolean supportsCompletion() {
      return ScriptCompletionApi.supports(this.language);
   }

   private String completionHelp() {
      ApiText help = ScriptEditorApi.completionHelp(this.language);
      if (!help.value().isEmpty()) {
         return ApiTextClient.resolve(help);
      }

      ScriptCompletionApi.Language profile = ScriptCompletionApi.language(this.language);
      return profile != null && !profile.helpText().isEmpty()
         ? profile.helpText()
         : I18n.get(this.supportsCompletion() ? "cnpcplus.script.completion_help" : "cnpcplus.script.completion_js", new Object[0]);
   }

   private ScriptDiagnosticApi.RuntimeDiagnostic runtime() {
      return this.owner == null ? null : ScriptDiagnosticApi.getRuntimeError(this.owner).orElse(null);
   }

   private void refresh(boolean force) {
      int cursor = this.access().cnpcplus$cursor();
      long revision = ScriptCompletionApi.revision();
      if (force || revision != this.completionRevision || cursor != this.checkedCursor || !this.getText().equals(this.checkedText)) {
         this.completionRevision = revision;
         this.checkedCursor = cursor;
         this.checkedText = this.getText();
         this.selected = this.firstVisible = 0;
         this.result = ScriptCompletionApi.complete(
            new ScriptCompletionApi.Request(
               this.checkedText, cursor, ScriptLanguageApi.engineName(this.language), ScriptMetadataApi.legacyContext(this.context), this.hooks, force
            )
         );
         this.hints = this.result.signatures();
         this.completionError = this.result.error();
         if (!force && cursor == this.dismissedCursor && this.checkedText.equals(this.dismissedText)) {
            this.result = null;
         }
      }
   }

   public boolean keyPressed(int key, int scan, int modifiers) {
      if (!this.active || !this.isEnabled()) {
         return super.keyPressed(key, scan, modifiers);
      }

      if (key == 293) {
         this.jumpToError();
         return true;
      }

      if (this.supportsCompletion() && key == 32 && Screen.hasControlDown()) {
         this.refresh(true);
         return true;
      }

      this.refresh(false);
      if (this.hasPopup()) {
         if (key == 265 || key == 264) {
            this.moveSelection(key == 265 ? -1 : 1);
            return true;
         }

         if (key == 258 && !Screen.hasShiftDown()) {
            this.accept();
            return true;
         }

         if (key == 256) {
            this.dismiss();
            return true;
         }
      }

      boolean handled = super.keyPressed(key, scan, modifiers);
      this.refresh(false);
      return handled;
   }

   public boolean charTyped(char character, int modifiers) {
      if (this.active && this.supportsCompletion() && character == ' ' && (modifiers & 2) != 0) {
         return true;
      }

      boolean handled = super.charTyped(character, modifiers);
      this.refresh(false);
      return handled;
   }

   public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
      if (this.referenceHovered) {
         this.referenceScroll = Math.max(0, this.referenceScroll - (int)Math.signum(vertical));
         return true;
      } else {
         return super.mouseScrolled(x, y, horizontal, vertical);
      }
   }

   private void moveSelection(int direction) {
      int size = this.result.suggestions().size();
      this.selected = Math.floorMod(this.selected + direction, size);
      if (this.selected < this.firstVisible) {
         this.firstVisible = this.selected;
      }

      int rows = Math.max(1, this.popupRows);
      if (this.selected >= this.firstVisible + rows) {
         this.firstVisible = this.selected - rows + 1;
      }

      this.firstVisible = Math.max(0, Math.min(this.firstVisible, Math.max(0, size - rows)));
   }

   private void dismiss() {
      this.dismissedCursor = this.access().cnpcplus$cursor();
      this.dismissedText = this.getText();
      this.result = null;
   }

   private void accept() {
      if (this.hasPopup()) {
         if (this.getText().equals(this.checkedText)
            && this.access().cnpcplus$cursor() == this.checkedCursor
            && this.completionRevision == ScriptCompletionApi.revision()) {
            ScriptCompletionApi.Suggestion edit = this.result.suggestions().get(this.selected);
            this.access().cnpcplus$select(edit.start(), edit.end(), edit.end());
            this.addText(edit.insertText());
            int cursor = edit.start() + edit.caret();
            this.access().cnpcplus$select(cursor, cursor, cursor);
            this.clicked = false;
            this.checkedCursor = -1;
            this.refresh(false);
            this.dismiss();
         } else {
            this.refresh(true);
         }
      }
   }

   public boolean mouseClicked(double x, double y, int button) {
      if (button == 0
         && this.result != null
         && this.popupRows > 0
         && x >= this.popupX
         && x < this.popupX + this.popupWidth
         && y >= this.popupY
         && y < this.popupY + this.popupRows * 12) {
         this.selected = Math.min(this.firstVisible + (int)(y - this.popupY) / 12, this.result.suggestions().size() - 1);
         this.accept();
         return true;
      } else {
         boolean handled = super.mouseClicked(x, y, button);
         this.checkedCursor = -1;
         return handled;
      }
   }

   private ScriptDiagnosticApi.RuntimeDiagnostic diagnostic() {
      return this.owner != null && this.owner.script.equals(this.getText()) ? this.runtime() : null;
   }

   public void simpleCheck() {
      String requestedText = this.getText();
      HashSet<String> globals = new HashSet<>(ScriptContainer.Data.keySet());
      ScriptMetadataApi.globals(this.context).forEach(global -> globals.add(global.name()));
      ScriptCheckApi.AnalysisResult analysis = ScriptCheckApi.analyzeDetailed(
         new ScriptCheckApi.Source(requestedText, ScriptLanguageApi.engineName(this.language), globals),
         this.owner == null || this.owner.scripts.isEmpty(),
         Set.copyOf(this.hooks)
      );
      if (requestedText.equals(this.getText())) {
         this.staticText = requestedText;
         this.staticDiagnostics = analysis.findings();
         long errors = this.staticDiagnostics.stream().filter(item -> item.severity() == ScriptCheckApi.Severity.ERROR).count();
         long warnings = this.staticDiagnostics.stream().filter(item -> item.severity() == ScriptCheckApi.Severity.WARN).count();
         long infos = this.staticDiagnostics.stream().filter(item -> item.severity() == ScriptCheckApi.Severity.INFO).count();

         this.checkStatus = switch (analysis.state()) {
            case UNSUPPORTED -> I18n.get("cnpcplus.script.check_unsupported", new Object[0]);
            case INCOMPLETE -> I18n.get("cnpcplus.script.check_incomplete", new Object[]{ApiTextClient.resolve(analysis.statusMessage())});
            case COMPLETE -> this.staticDiagnostics.isEmpty()
               ? I18n.get("cnpcplus.script.check_supported_clear", new Object[0])
               : I18n.get("cnpcplus.script.check_summary", new Object[]{errors, warnings, infos});
         };
         this.statusColor = analysis.state() != ScriptCheckApi.AnalysisState.INCOMPLETE && errors <= 0L
            ? (warnings > 0L ? -11174 : (infos > 0L ? -9389825 : -14671840))
            : -39322;
         this.marked = null;
      }
   }

   private void markError() {
      if (this.staticText != null && !this.getText().equals(this.staticText)) {
         this.staticText = null;
         this.staticDiagnostics = List.of();
         this.checkStatus = "";
         this.marked = null;
      }

      ScriptDiagnosticApi.RuntimeDiagnostic runtime = this.diagnostic();
      TextContainer container = this.access().cnpcplus$container();
      long revision = ScriptEditorApi.revision();
      if (container != this.marked || runtime != this.markedRuntime || this.staticDiagnostics != this.markedWarnings || this.editorRevision != revision) {
         this.marked = container;
         this.markedRuntime = runtime;
         this.markedWarnings = this.staticDiagnostics;
         this.editorRevision = revision;
         container.makeup.clear();
         Optional<List<ScriptEditorApi.HighlightSpan>> spans = ScriptEditorApi.highlight(
            new ScriptEditorApi.EditorSource(this.getText(), this.language, this.context, ScriptMetadataApi.hooks(this.context, this.hooks))
         );
         if (spans.isEmpty()) {
            container.formatCodeText();
         } else {
            ArrayList<MarkUp> lexical = new ArrayList<>(container.makeup);

            for (ScriptEditorApi.HighlightSpan span : spans.get()) {
               if (span.length() > 0) {
                  char color = (char)(switch (span.kind()) {
                     case KEYWORD -> 50;
                     case STRING -> 52;
                     case COMMENT -> 56;
                     case NUMBER, LITERAL -> 54;
                     case TYPE, GLOBAL -> 51;
                     case FUNCTION -> 53;
                     case OPERATOR -> 48;
                  });
                  container.makeup.clear();
                  container.addMakeUp(span.offset(), span.offset() + span.length(), color, 0);
                  lexical.addAll(container.makeup);
               }
            }

            container.makeup.clear();
            container.makeup.addAll(lexical);
         }

         this.status = this.checkStatus;
         if (this.owner != null && !this.language.isEmpty() && ScriptLanguageApi.extension(this.language).isEmpty()) {
            this.status = I18n.get("cnpcplus.script.language_missing", new Object[]{this.language});
            this.statusColor = -39322;
         }

         for (ScriptCheckApi.Finding finding : this.staticDiagnostics) {
            char color = (char)(switch (finding.severity()) {
               case ERROR -> 99;
               case WARN -> 101;
               case INFO -> 98;
            });

            int priority = switch (finding.severity()) {
               case ERROR -> 100;
               case WARN -> 90;
               case INFO -> 80;
            };
            if (finding.length() > 0) {
               container.addMakeUp(finding.offset(), finding.offset() + finding.length(), color, priority);
            }
         }

         if (runtime != null) {
            this.statusColor = -39322;
            this.status = "[" + runtime.sourceId() + "] " + ApiTextClient.resolve(runtime.message());
            if (runtime.sourceId().equals("main") && runtime.offset() >= 0) {
               if (runtime.length() > 0) {
                  container.addMakeUp(runtime.offset(), runtime.offset() + runtime.length(), 'c', Integer.MAX_VALUE);
               }

               if (!this.jumped) {
                  this.jumpToError();
                  this.jumped = true;
               }
            }
         }
      }
   }

   private void jumpToError() {
      ScriptDiagnosticApi.RuntimeDiagnostic error = this.diagnostic();
      int offset = error != null && error.sourceId().equals("main") ? error.offset() : -1;
      if (offset >= 0 || !this.staticDiagnostics.isEmpty()) {
         int position = offset >= 0 ? offset : this.staticDiagnostics.getFirst().offset();
         this.access().cnpcplus$select(position, position, position);
         TextContainer container = this.access().cnpcplus$container();

         for (int row = 0; row < container.lines.size(); row++) {
            TextLineAccess line = (TextLineAccess)container.lines.get(row);
            if (position >= line.cnpcplus$start() && position < line.cnpcplus$end()) {
               this.access().cnpcplus$scroll(row - 2);
               break;
            }
         }
      }
   }

   private String warning(ScriptCheckApi.Finding diagnostic) {
      int line = 1;

      for (int i = 0; i < diagnostic.offset(); i++) {
         if (this.getText().charAt(i) == '\n') {
            line++;
         }
      }

      String severity = I18n.get("cnpcplus.script.severity." + diagnostic.severity().name().toLowerCase(Locale.ROOT), new Object[0]);
      return severity + ": " + I18n.get(diagnostic.translationKey(), new Object[]{line, diagnostic.subject()});
   }

   public void render(GuiGraphics graphics, int mouseX, int mouseY) {
      if (this.visible) {
         this.markError();
         super.render(graphics, mouseX, mouseY);
         this.refresh(false);
         String help = this.completionHelp();
         graphics.drawString(
            this.font(),
            this.font().plainSubstrByWidth(this.status.isEmpty() ? help : this.status, this.width),
            this.x,
            this.y + this.height + 3,
            this.status.isEmpty() ? -14671840 : this.statusColor,
            false
         );
         String detail = !this.completionError.isEmpty()
            ? this.completionError
            : (this.hints.isEmpty() ? (this.status.isEmpty() ? "" : help) : this.hints.getFirst());
         graphics.drawString(this.font(), this.font().plainSubstrByWidth(detail, this.width), this.x, this.y + this.height + 14, -14671840, false);
         this.popupRows = 0;
         this.referenceHovered = false;
         if (this.hasPopup()) {
            this.drawPopup(graphics, mouseX, mouseY);
         }

         this.drawStatusTooltip(graphics, mouseX, mouseY);
      }
   }

   private void drawStatusTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
      if (mouseX >= this.x && mouseX < this.x + this.width && mouseY >= this.y + this.height && mouseY < this.y + this.height + 24) {
         List<String> lines = new ArrayList<>();
         ScriptDiagnosticApi.RuntimeDiagnostic error = this.diagnostic();
         if ((error != null || !this.staticDiagnostics.isEmpty()) && mouseY < this.y + this.height + 12) {
            if (!this.status.isEmpty()) {
               lines.add(this.status);
            }

            if (error != null) {
               lines.add(ApiTextClient.resolve(error.message()));
            }

            for (ScriptCheckApi.Finding finding : this.staticDiagnostics) {
               lines.add(this.warning(finding));
            }
         } else {
            lines.add(this.completionHelp());
            if (!this.completionError.isEmpty()) {
               lines.add(this.completionError);
            }

            if (!this.checkStatus.isEmpty()) {
               lines.add(this.checkStatus);
            }

            lines.addAll(this.hints);
         }

         if (!lines.isEmpty()) {
            this.drawContainedTooltip(graphics, String.join("\n", lines), this.y + this.height - 4);
         }
      }
   }

   private void drawPopup(GuiGraphics graphics, int mouseX, int mouseY) {
      int maxRows = Math.max(1, Math.min(6, (this.height - 36) / 12));
      this.firstVisible = Math.max(0, Math.min(this.firstVisible, Math.max(0, this.result.suggestions().size() - maxRows)));
      this.popupRows = Math.min(maxRows, this.result.suggestions().size() - this.firstVisible);
      this.popupWidth = Math.min(this.width - 4, 330);
      this.popupX = this.x + this.width - this.popupWidth - 2;
      this.popupY = this.y + this.height - this.popupRows * 12 - 2;
      graphics.fill(this.popupX - 1, this.popupY - 1, this.popupX + this.popupWidth + 1, this.popupY + this.popupRows * 12 + 1, -11241847);
      graphics.fill(this.popupX, this.popupY, this.popupX + this.popupWidth, this.popupY + this.popupRows * 12, -99278292);

      for (int row = 0; row < this.popupRows; row++) {
         int index = this.firstVisible + row;
         if (index == this.selected) {
            graphics.fill(this.popupX, this.popupY + row * 12, this.popupX + this.popupWidth, this.popupY + (row + 1) * 12, -13612197);
         }

         ScriptCompletionApi.Suggestion entry = this.result.suggestions().get(index);
         graphics.drawString(
            this.font(),
            this.font().plainSubstrByWidth(entry.label(), this.popupWidth - 6),
            this.popupX + 3,
            this.popupY + row * 12 + 2,
            entry.label().contains("(") ? -7776 : -7807233,
            false
         );
      }

      if (mouseX >= this.popupX && mouseX < this.popupX + this.popupWidth && mouseY >= this.popupY && mouseY < this.popupY + this.popupRows * 12) {
         ScriptCompletionApi.Suggestion entry = this.result.suggestions().get(this.firstVisible + (mouseY - this.popupY) / 12);
         this.drawContainedTooltip(graphics, entry.detail(), this.popupY - 3);
      }
   }

   private void drawContainedTooltip(GuiGraphics graphics, String text, int bottom) {
      this.referenceHovered = true;
      if (!text.equals(this.referenceText)) {
         this.referenceText = text;
         this.referenceScroll = 0;
      }

      List<FormattedCharSequence> lines = this.font().split(Component.literal(text), this.width - 12);
      this.referenceRows = Math.max(1, Math.min(lines.size(), (bottom - Math.max(4, this.y) - 8) / 9));
      this.referenceScroll = Math.min(this.referenceScroll, Math.max(0, lines.size() - this.referenceRows));
      int boxWidth = 0;

      for (FormattedCharSequence line : lines) {
         boxWidth = Math.max(boxWidth, this.font().width(line));
      }

      int h = this.referenceRows * 9 + 8;
      int yy = bottom - h;
      int xx = Math.max(4, Math.min(this.x + this.width - boxWidth - 8, Minecraft.getInstance().getWindow().getGuiScaledWidth() - boxWidth - 12));
      graphics.pose().pushPose();
      graphics.pose().translate(0.0F, 0.0F, 400.0F);
      graphics.fill(xx, yy, xx + boxWidth + 8, yy + h, -15198184);

      for (int i = 0; i < this.referenceRows; i++) {
         graphics.drawString(this.font(), lines.get(this.referenceScroll + i), xx + 4, yy + 4 + i * 9, -986896, false);
      }

      if (lines.size() > this.referenceRows) {
         graphics.fill(xx + boxWidth + 6, yy + 4, xx + boxWidth + 8, yy + h - 4, -5592406);
      }

      graphics.pose().popPose();
   }
}

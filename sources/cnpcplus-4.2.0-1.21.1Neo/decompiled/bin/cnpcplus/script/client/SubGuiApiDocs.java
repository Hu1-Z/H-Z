package bin.cnpcplus.script.client;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import noppes.npcs.shared.client.gui.components.GuiBasic;
import noppes.npcs.shared.client.gui.components.GuiButtonNop;
import noppes.npcs.shared.client.gui.components.GuiCustomScrollNop;
import noppes.npcs.shared.client.gui.listeners.ICustomScrollListener;

public final class SubGuiApiDocs extends GuiBasic implements ICustomScrollListener {
   private final List<ScriptApiDocs.Line> all;
   private final Map<String, List<ScriptApiDocs.Line>> filtered = new TreeMap<>();
   private List<ScriptApiDocs.Line> matches = List.of();
   private List<ScriptApiDocs.Line> visible = List.of();
   private String search = "";
   private String category = "";
   private GuiCustomScrollNop groups;
   private GuiCustomScrollNop signatures;
   private int categoryWidth;
   private int count;
   private int detailY;
   private int detailHeight;
   private int detailScroll;
   private List<FormattedCharSequence> detail = List.of();

   public SubGuiApiDocs(String context, List<String> hooks) {
      this.all = new ArrayList<>(ScriptApiDocs.lines());
      this.all.addAll(ScriptApiDocs.hooks(context, hooks));
      this.drawDefaultBackground = false;
   }

   public void init() {
      this.imageWidth = Math.min(760, this.width - 16);
      this.imageHeight = Math.min(440, this.height - 16);
      this.categoryWidth = Math.max(86, this.imageWidth / 4);
      super.init();
      this.addTextField(new NativeSearchField(0, this, this.guiLeft + 10, this.guiTop + 25, this.imageWidth - 20, this.search));
      this.addWidget(this.getTextField(0));
      this.getTextField(0).setResponder(value -> {
         this.search = value;
         this.category = "";
         this.filter();
      });
      this.detailHeight = Math.min(110, Math.max(64, this.imageHeight / 3));
      int listHeight = this.imageHeight - this.detailHeight - 102;
      this.groups = this.scroll(0, this.guiLeft + 10, this.categoryWidth, listHeight);
      this.signatures = this.scroll(1, this.guiLeft + this.categoryWidth + 16, this.imageWidth - this.categoryWidth - 26, listHeight);
      this.detailY = this.guiTop + 66 + listHeight;
      this.addButton(new GuiButtonNop(this, 0, this.guiLeft + this.imageWidth - 110, this.guiTop + this.imageHeight - 26, 100, 20, "gui.done"));
      this.filter();
      this.setFocused(this.getTextField(0));
   }

   private GuiCustomScrollNop scroll(int id, int x, int w, int h) {
      GuiCustomScrollNop list = new GuiCustomScrollNop(this, id);
      list.disabledSearch();
      list.setSize(w, h);
      list.guiLeft = x;
      list.guiTop = this.guiTop + 60;
      this.addScroll(list);
      return list;
   }

   private void filter() {
      this.filtered.clear();
      List<ScriptApiDocs.Line> found = new ArrayList<>();
      String[] words = this.search.strip().toLowerCase(Locale.ROOT).split("\\s+");

      for (ScriptApiDocs.Line line : this.all) {
         String text = (line.group() + " " + line.owner() + " " + line.signature() + " " + line.source()).toLowerCase(Locale.ROOT);
         if (Arrays.stream(words).allMatch(text::contains)) {
            this.filtered.computeIfAbsent(line.group(), ignored -> new ArrayList<>()).add(line);
            found.add(line);
         }
      }

      this.matches = found;
      this.count = this.matches.size();
      List<String> labels = new ArrayList<>();
      labels.add(I18n.get("cnpcplus.api.all", new Object[0]));
      labels.addAll(this.filtered.keySet());
      this.groups.setUnsortedList(labels);
      if (!this.filtered.containsKey(this.category)) {
         this.category = "";
      }

      this.groups.setSelectedIndex(this.category.isEmpty() ? 0 : labels.indexOf(this.category));
      this.showCategory();
   }

   private void showCategory() {
      this.visible = this.category.isEmpty() ? this.matches : this.filtered.getOrDefault(this.category, List.of());
      this.signatures
         .setUnsortedList(
            this.visible.stream().map(line -> line.signature() + "  [" + line.owner().replace("noppes.npcs.api.", "").replace('$', '.') + "]").toList()
         );
      this.signatures.setSelectedIndex(this.visible.isEmpty() ? -1 : 0);
      this.showDetail();
   }

   private void showDetail() {
      this.detailScroll = 0;
      int index = this.signatures.getSelectedIndex();
      if (index >= 0 && index < this.visible.size()) {
         ScriptApiDocs.Line line = this.visible.get(index);
         String source = "?".equals(line.source()) ? I18n.get("cnpcplus.api.unknown", new Object[0]) : line.source();
         this.detail = this.font
            .split(
               Component.literal(
                  line.signature()
                     + "\n"
                     + line.owner().replace('$', '.')
                     + "\n"
                     + line.group()
                     + "\n"
                     + I18n.get("cnpcplus.api.source", new Object[0])
                     + ": "
                     + source
               ),
               this.imageWidth - 36
            );
      } else {
         this.detail = this.font.split(Component.translatable("cnpcplus.api.no_results"), this.imageWidth - 36);
      }
   }

   public void scrollClicked(double x, double y, int button, GuiCustomScrollNop list) {
      if (list == this.groups) {
         this.category = this.groups.getSelectedIndex() == 0 ? "" : this.groups.getSelected();
         this.showCategory();
      } else if (list == this.signatures) {
         this.showDetail();
      }
   }

   public void scrollDoubleClicked(String selected, GuiCustomScrollNop list) {
   }

   public void buttonEvent(GuiButtonNop button) {
      this.close();
   }

   public boolean charTyped(char character, int modifiers) {
      return this.getTextField(0).charTyped(character, modifiers);
   }

   public boolean keyPressed(int key, int scan, int modifiers) {
      return key != 256 && this.getTextField(0).isFocused() ? this.getTextField(0).keyPressed(key, scan, modifiers) : super.keyPressed(key, scan, modifiers);
   }

   public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
      if (x >= this.guiLeft + 10 && x < this.guiLeft + this.imageWidth - 10 && y >= this.detailY && y < this.detailY + this.detailHeight) {
         int rows = (this.detailHeight - 8) / 9;
         this.detailScroll = Math.max(0, Math.min(Math.max(0, this.detail.size() - rows), this.detailScroll - (int)Math.signum(vertical) * 3));
         return true;
      } else {
         return super.mouseScrolled(x, y, horizontal, vertical);
      }
   }

   public boolean mouseClicked(double x, double y, int button) {
      boolean handled = super.mouseClicked(x, y, button);
      if (this.getTextField(0).isFocused()) {
         this.setFocused(this.getTextField(0));
      }

      this.setDragging(button == 0 && this.getTextField(0).isFocused());
      return handled;
   }

   public void render(GuiGraphics g, int x, int y, float partial) {
      g.fill(0, 0, this.width, this.height, -1341124592);
      g.fill(this.guiLeft, this.guiTop, this.guiLeft + this.imageWidth, this.guiTop + this.imageHeight, -13619152);
      g.fill(this.guiLeft + 1, this.guiTop + 1, this.guiLeft + this.imageWidth - 1, this.guiTop + this.imageHeight - 1, -3750202);
      g.fill(this.guiLeft + 10, this.detailY, this.guiLeft + this.imageWidth - 10, this.detailY + this.detailHeight, -14671840);
      super.render(g, x, y, partial);
      g.drawString(this.font, I18n.get("cnpcplus.api.title", new Object[0]), this.guiLeft + 10, this.guiTop + 10, 2105376, false);
      g.drawString(this.font, I18n.get("cnpcplus.api.category", new Object[0]), this.guiLeft + 10, this.guiTop + 49, 2105376, false);
      g.drawString(this.font, I18n.get("cnpcplus.api.signature", new Object[0]), this.guiLeft + this.categoryWidth + 16, this.guiTop + 49, 2105376, false);
      g.drawString(
         this.font, this.visible.size() + " / " + this.count + " / " + this.all.size(), this.guiLeft + 10, this.guiTop + this.imageHeight - 20, 2105376, false
      );
      int rows = (this.detailHeight - 8) / 9;

      for (int row = 0; row < rows && this.detailScroll + row < this.detail.size(); row++) {
         g.drawString(this.font, this.detail.get(this.detailScroll + row), this.guiLeft + 14, this.detailY + 4 + row * 9, -986896, false);
      }

      if (this.detail.size() > rows) {
         int track = this.detailHeight - 8;
         int thumb = Math.max(8, track * rows / this.detail.size());
         int yy = this.detailY + 4 + (track - thumb) * this.detailScroll / (this.detail.size() - rows);
         g.fill(this.guiLeft + this.imageWidth - 15, this.detailY + 4, this.guiLeft + this.imageWidth - 12, this.detailY + this.detailHeight - 4, -11184811);
         g.fill(this.guiLeft + this.imageWidth - 15, yy, this.guiLeft + this.imageWidth - 12, yy + thumb, -3092272);
      }
   }
}

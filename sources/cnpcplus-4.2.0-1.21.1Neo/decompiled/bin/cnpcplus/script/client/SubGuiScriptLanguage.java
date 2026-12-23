package bin.cnpcplus.script.client;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.language.I18n;
import noppes.npcs.shared.client.gui.components.GuiBasic;
import noppes.npcs.shared.client.gui.components.GuiButtonNop;
import noppes.npcs.shared.client.gui.components.GuiCustomScrollNop;
import noppes.npcs.shared.client.gui.listeners.ICustomScrollListener;
import top.cnpcplus.api.script.ScriptLanguageApi;

public final class SubGuiScriptLanguage extends GuiBasic implements ICustomScrollListener {
   private final List<String> values = new ArrayList<>();
   private final List<String> labels = new ArrayList<>();
   private final Consumer<String> confirm;
   private int selected;

   public SubGuiScriptLanguage(Collection<String> nativeNames, String current, boolean page, Consumer<String> confirm) {
      this.confirm = confirm;
      this.drawDefaultBackground = false;
      LinkedHashSet<String> choices = new LinkedHashSet<>();
      if (page) {
         choices.add("");
      }

      nativeNames.stream().sorted().map(ScriptLanguageApi::resolve).forEach(choices::add);
      ScriptLanguageApi.languages().forEach(language -> choices.add(language.id()));
      choices.add(ScriptLanguageApi.resolve(current));

      for (String value : choices) {
         this.values.add(value);
         String label = value.isEmpty() && page
            ? I18n.get("cnpcplus.script.language_inherit", new Object[0])
            : ScriptLanguageApi.find(value).map(language -> ApiTextClient.resolve(language.displayName())).orElse(value);
         this.labels.add(label.isEmpty() ? I18n.get("cnpcplus.script.language_none", new Object[0]) : label);
      }

      this.selected = this.values.indexOf(ScriptLanguageApi.resolve(current));
      if (this.selected < 0) {
         this.selected = this.values.indexOf(current);
      }
   }

   public void init() {
      this.imageWidth = this.width * 9 / 10;
      this.imageHeight = this.height * 9 / 10;
      super.init();
      GuiCustomScrollNop list = new GuiCustomScrollNop(this, 0);
      list.disabledSearch();
      list.guiLeft = this.guiLeft + 10;
      list.guiTop = this.guiTop + 30;
      list.setSize(this.imageWidth - 20, this.imageHeight - 64);
      list.setUnsortedList(this.labels);
      list.setSelectedIndex(this.selected);
      list.scrollTo(this.labels.get(this.selected));
      this.addScroll(list);
      int buttonWidth = (this.imageWidth - 24) / 2;
      this.addButton(new GuiButtonNop(this, 1, this.guiLeft + 10, this.guiTop + this.imageHeight - 26, buttonWidth, 20, "gui.done", button -> {
         String value = this.values.get(this.selected);
         this.close();
         this.confirm.accept(value);
      }));
      this.addButton(
         new GuiButtonNop(this, 2, this.guiLeft + 14 + buttonWidth, this.guiTop + this.imageHeight - 26, buttonWidth, 20, "gui.cancel", button -> this.close())
      );
   }

   public void scrollClicked(double x, double y, int button, GuiCustomScrollNop scroll) {
      int index = scroll.getSelectedIndex();
      if (index >= 0) {
         this.selected = index;
      }
   }

   public void scrollDoubleClicked(String selection, GuiCustomScrollNop scroll) {
   }

   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partial) {
      graphics.fill(0, 0, this.width, this.height, Integer.MIN_VALUE);
      graphics.fill(this.guiLeft, this.guiTop, this.guiLeft + this.imageWidth, this.guiTop + this.imageHeight, -12566464);
      graphics.fill(this.guiLeft + 1, this.guiTop + 1, this.guiLeft + this.imageWidth - 1, this.guiTop + this.imageHeight - 1, -3750202);
      super.render(graphics, mouseX, mouseY, partial);
      graphics.drawString(this.font, I18n.get("cnpcplus.script.language_title", new Object[0]), this.guiLeft + 10, this.guiTop + 12, -14671840, false);
   }
}

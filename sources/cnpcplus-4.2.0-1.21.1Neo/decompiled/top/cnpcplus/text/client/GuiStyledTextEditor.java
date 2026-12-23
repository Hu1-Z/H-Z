package top.cnpcplus.text.client;

import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import noppes.npcs.shared.client.gui.GuiTextAreaScreen;
import noppes.npcs.shared.client.gui.components.GuiButtonNop;
import noppes.npcs.shared.client.gui.components.GuiTextArea;
import top.cnpcplus.mixin.GuiTextAreaScreenAccess;
import top.cnpcplus.text.StyledText;

public final class GuiStyledTextEditor extends GuiTextAreaScreen {
   private StyledText draft;
   private final Consumer<StyledText> commit;
   private final Function<StyledText, Screen> preview;
   private final StyledText original;
   private StyledTextArea area;
   private NativeTextToolbar toolbar;

   public GuiStyledTextEditor(StyledText text, Consumer<StyledText> commit, Function<StyledText, Screen> preview) {
      super(text.legacy().text());
      this.draft = text.legacy();
      this.original = this.draft;
      this.commit = commit;
      this.preview = preview;
   }

   public void init() {
      super.init();
      GuiTextArea nativeArea = (GuiTextArea)this.get(2);
      this.draft = this.draft.edit(nativeArea.getText());
      int y = nativeArea.y;
      this.area = new StyledTextArea(2, nativeArea.x, y + 48, nativeArea.width, Math.max(20, nativeArea.height - 48), this.draft, () -> this.draft);
      this.area.setListener(this);
      this.wrapper.components.set(this.wrapper.components.indexOf(nativeArea), this.area);
      ((GuiTextAreaScreenAccess)this).cnpcplus$area(this.area);
      this.toolbar = new NativeTextToolbar(this, this.area, y, () -> this.draft, value -> this.draft = value, this.preview != null);
   }

   public void textUpdate(String text) {
      if (this.draft != null) {
         this.draft = this.draft.edit(text);
      }

      super.textUpdate(text);
   }

   public void buttonEvent(GuiButtonNop button) {
      if (button.id == 205) {
         this.draft = this.draft.edit(this.area.getText());
         Screen screen = this.preview == null ? null : this.preview.apply(this.draft);
         if (screen != null) {
            this.setSubGui(screen);
         }
      } else if (button.id == 103) {
         this.area.setText(this.original.text());
         this.draft = this.original;
      } else if (this.toolbar == null || !this.toolbar.click(button.id)) {
         super.buttonEvent(button);
      }
   }

   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partial) {
      super.render(graphics, mouseX, mouseY, partial);
      if (!this.hasSubGui() && this.toolbar != null) {
         this.toolbar.draw(graphics);
      }
   }

   public void save() {
      if (this.area != null) {
         this.text = this.area.getText();
         this.draft = this.draft.edit(this.text);
      }

      this.commit.accept(this.draft);
   }
}

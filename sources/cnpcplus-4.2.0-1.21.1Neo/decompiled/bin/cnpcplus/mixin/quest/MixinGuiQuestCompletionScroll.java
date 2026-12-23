package bin.cnpcplus.mixin.quest;

import bin.cnpcplus.gui.TextScrollBar;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import noppes.npcs.api.handler.data.IQuest;
import noppes.npcs.client.CustomNpcResourceListener;
import noppes.npcs.client.gui.player.GuiQuestCompletion;
import noppes.npcs.client.gui.util.GuiNPCInterface;
import noppes.npcs.shared.client.gui.components.GuiButtonNop;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.cnpcplus.text.StyledText;
import top.cnpcplus.text.TextStyles;
import top.cnpcplus.text.client.StyledTextRender;

@Mixin(value = GuiQuestCompletion.class, remap = false)
public abstract class MixinGuiQuestCompletionScroll extends GuiNPCInterface {
   @Unique
   private static final int CNPCPLUS_TEXT_TOP = 16;
   @Unique
   private static final int CNPCPLUS_TEXT_BOTTOM_MARGIN = 30;
   @Unique
   private static final int CNPCPLUS_LINE_HEIGHT = 9;
   @Unique
   private int cnpcplus$questRowStart;
   @Unique
   private int cnpcplus$questTotalRows;
   @Unique
   private StyledText cnpcplus$lastText;
   @Unique
   private List<StyledText.Line> cnpcplus$questLines;
   @Shadow
   private IQuest quest;

   @Unique
   private int cnpcplus$visibleRows() {
      return Math.max(1, (this.imageHeight - 16 - 30) / 9);
   }

   @Unique
   private int cnpcplus$textTop() {
      return this.guiTop + 16;
   }

   @Unique
   private int cnpcplus$textBottom() {
      return this.guiTop + this.imageHeight - 30;
   }

   @Inject(method = "init", at = @At("TAIL"), require = 1)
   private void cnpcplus$pages(CallbackInfo ci) {
      this.addButton(new GuiButtonNop(this, 480, this.guiLeft + 4, this.guiTop + this.imageHeight - 24, 26, 20, "<"));
      this.addButton(new GuiButtonNop(this, 481, this.guiLeft + 146, this.guiTop + this.imageHeight - 24, 26, 20, ">"));
   }

   @Inject(method = "buttonEvent", at = @At("HEAD"), cancellable = true, require = 1)
   private void cnpcplus$page(GuiButtonNop button, CallbackInfo ci) {
      if (button.id == 480 || button.id == 481) {
         this.cnpcplus$questRowStart = TextScrollBar.clamp(
            this.cnpcplus$questRowStart + (button.id == 480 ? -1 : 1) * this.cnpcplus$visibleRows(), this.cnpcplus$questTotalRows, this.cnpcplus$visibleRows()
         );
         ci.cancel();
      }
   }

   @Inject(method = "drawQuestText", at = @At("HEAD"), cancellable = true, require = 1)
   private void cnpcplus$drawStyledQuest(GuiGraphics graphics, CallbackInfo ci) {
      StyledText text = StyledTextRender.format(TextStyles.get(this.quest, "CNPCPlusQuestCompleteSpans", this.quest.getCompleteText()), this.player);
      if (!text.equals(this.cnpcplus$lastText)) {
         this.cnpcplus$lastText = text;
         this.cnpcplus$questLines = StyledTextRender.lines(text, 162, true);
      }

      this.cnpcplus$questTotalRows = this.cnpcplus$questLines.size();
      int visible = this.cnpcplus$visibleRows();
      this.cnpcplus$questRowStart = TextScrollBar.clamp(this.cnpcplus$questRowStart, this.cnpcplus$questTotalRows, visible);
      graphics.enableScissor(this.guiLeft + 4, this.cnpcplus$textTop(), this.guiLeft + 166, this.cnpcplus$textBottom());

      try {
         for (int row = 0; row < visible && row + this.cnpcplus$questRowStart < this.cnpcplus$questTotalRows; row++) {
            StyledTextRender.draw(
               graphics,
               this.cnpcplus$questLines.get(row + this.cnpcplus$questRowStart).component(),
               this.guiLeft + 4,
               this.cnpcplus$textTop() + row * 9,
               CustomNpcResourceListener.DefaultTextColor,
               true
            );
         }
      } finally {
         graphics.disableScissor();
      }

      if (this.getButton(480) != null) {
         this.getButton(480).visible = this.cnpcplus$questRowStart > 0;
      }

      if (this.getButton(481) != null) {
         this.getButton(481).visible = this.cnpcplus$questRowStart + visible < this.cnpcplus$questTotalRows;
      }

      ci.cancel();
   }

   @Inject(
      method = "render",
      at = @At(
         value = "INVOKE",
         target = "Lnoppes/npcs/client/gui/player/GuiQuestCompletion;drawQuestText(Lnet/minecraft/client/gui/GuiGraphics;)V",
         shift = Shift.AFTER
      ),
      require = 1
   )
   private void cnpcplus$drawScrollbar(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
      this.cnpcplus$questRowStart = TextScrollBar.clamp(this.cnpcplus$questRowStart, this.cnpcplus$questTotalRows, this.cnpcplus$visibleRows());
      TextScrollBar.draw(
         graphics,
         this.guiLeft + 168,
         this.cnpcplus$textTop(),
         this.cnpcplus$textBottom(),
         this.cnpcplus$questTotalRows,
         this.cnpcplus$visibleRows(),
         this.cnpcplus$questRowStart
      );
   }

   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      int top = this.cnpcplus$textTop();
      int bottom = this.cnpcplus$textBottom();
      if (button == 0
         && this.cnpcplus$questTotalRows > this.cnpcplus$visibleRows()
         && mouseX >= this.guiLeft + 166
         && mouseX < this.guiLeft + 168 + 6 + 2
         && mouseY >= top
         && mouseY < bottom) {
         this.cnpcplus$questRowStart = TextScrollBar.rowForMouse((int)mouseY, top, bottom, this.cnpcplus$questTotalRows, this.cnpcplus$visibleRows());
         return true;
      } else {
         return super.mouseClicked(mouseX, mouseY, button);
      }
   }

   public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
      if (super.mouseScrolled(mouseX, mouseY, scrollX, scrollY)) {
         return true;
      }

      double delta = scrollY != 0.0 ? scrollY : scrollX;
      if (delta == 0.0) {
         return false;
      }

      int top = this.cnpcplus$textTop();
      int bottom = this.cnpcplus$textBottom();
      if (!(mouseX < this.guiLeft + 4) && !(mouseX > this.guiLeft + 170) && !(mouseY < top) && !(mouseY > bottom)) {
         int visible = this.cnpcplus$visibleRows();
         if (this.cnpcplus$questTotalRows <= visible) {
            return false;
         }

         this.cnpcplus$questRowStart = TextScrollBar.clamp(this.cnpcplus$questRowStart + (delta > 0.0 ? -3 : 3), this.cnpcplus$questTotalRows, visible);
         return true;
      } else {
         return false;
      }
   }
}

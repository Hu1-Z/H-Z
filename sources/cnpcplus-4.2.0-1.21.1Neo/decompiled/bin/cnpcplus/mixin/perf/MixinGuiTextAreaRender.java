package bin.cnpcplus.mixin.perf;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.Collection;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import noppes.npcs.shared.client.gui.components.GuiTextArea;
import noppes.npcs.shared.client.gui.components.TextContainer;
import noppes.npcs.shared.client.util.TrueTypeFont;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.cnpcplus.text.client.StyledTextArea;
import top.cnpcplus.transport.client.TextAreaSelectionAccess;

@OnlyIn(Dist.CLIENT)
@Mixin(value = GuiTextArea.class, remap = false)
public abstract class MixinGuiTextAreaRender implements TextAreaSelectionAccess {
   @Shadow(remap = false)
   public String text;
   @Shadow(remap = false)
   private int startSelection;
   @Shadow(remap = false)
   private int endSelection;
   @Shadow(remap = false)
   private int cursorPosition;
   @Shadow(remap = false)
   private TextContainer container;
   @Shadow(remap = false)
   private int scrolledLine;
   @Unique
   private TextContainer cnpcplus$markedContainer;

   @Shadow(remap = false)
   protected abstract int getSelectionPos(double var1, double var3);

   @Inject(method = "setText(Ljava/lang/String;)V", at = @At("TAIL"), require = 1, remap = false)
   private void cnpcplus$resetSelection(String text, CallbackInfo ci) {
      this.cnpcplus$select(this.startSelection, this.endSelection, this.cursorPosition);
   }

   @ModifyVariable(method = "addText(Ljava/lang/String;)V", at = @At("HEAD"), argsOnly = true, require = 1, remap = false)
   private String cnpcplus$normalizeInsertion(String value) {
      return value == null ? "" : value.replace("\r", "");
   }

   @Inject(method = "keyPressed(III)Z", at = {@At("HEAD"), @At("RETURN")}, require = 1, remap = false)
   private void cnpcplus$validateSelection(int key, int scanCode, int modifiers, CallbackInfoReturnable<Boolean> cir) {
      this.cnpcplus$select(this.startSelection, this.endSelection, this.cursorPosition);
   }

   @Override
   public void cnpcplus$clearSelection() {
      int len = this.text == null ? 0 : this.text.length();
      this.startSelection = this.endSelection = this.cursorPosition = len;
   }

   @Override
   public int cnpcplus$selectionStart() {
      return this.startSelection;
   }

   @Override
   public int cnpcplus$cursor() {
      return this.cursorPosition;
   }

   @Override
   public TextContainer cnpcplus$container() {
      return this.container;
   }

   @Override
   public int cnpcplus$scroll() {
      return this.scrolledLine;
   }

   @Override
   public void cnpcplus$scroll(int row) {
      this.scrolledLine = Math.max(0, Math.min(row, this.container.linesCount - this.container.visibleLines));
   }

   @Redirect(
      method = "render",
      at = @At(value = "INVOKE", target = "Lnoppes/npcs/shared/client/util/TrueTypeFont;draw(Lcom/mojang/blaze3d/vertex/PoseStack;Ljava/lang/String;FFI)V"),
      require = 1
   )
   private void cnpcplus$styledGlyphs(TrueTypeFont font, PoseStack pose, String text, float x, float y, int color, GuiGraphics graphics, int mouseX, int mouseY) {
      if (this instanceof StyledTextArea styled) {
         styled.drawLine(graphics, font, (int)x, (int)y, color);
      } else {
         font.draw(pose, text, x, y, color);
      }
   }

   @Override
   public void cnpcplus$highlightError(int start, int end) {
      if (this.container != null) {
         if (this.cnpcplus$markedContainer == this.container) {
            this.container.makeup.clear();
            this.container.formatCodeText();
         }

         this.cnpcplus$markedContainer = null;
         if (start >= 0 && end > start && end <= this.text.length()) {
            this.container.addMakeUp(start, end, 'c', Integer.MAX_VALUE);
            this.cnpcplus$markedContainer = this.container;
         }
      }
   }

   @Override
   public int cnpcplus$selectionPos(double mouseX, double mouseY) {
      return this.getSelectionPos(mouseX, mouseY);
   }

   @Override
   public void cnpcplus$select(int start, int end, int cursor) {
      int len = this.text == null ? 0 : this.text.length();
      this.startSelection = Math.max(0, Math.min(Math.min(start, end), len));
      this.endSelection = Math.max(0, Math.min(Math.max(start, end), len));
      this.cursorPosition = Math.max(0, Math.min(cursor, len));
   }

   @Redirect(method = "render", at = @At(value = "NEW", target = "(Ljava/util/Collection;)Ljava/util/ArrayList;"), require = 0, remap = false)
   private ArrayList<?> cnpcplus$noPerFrameCopy(Collection<?> source) {
      return source instanceof ArrayList<?> already ? already : new ArrayList<>(source);
   }
}

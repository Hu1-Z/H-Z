package bin.cnpcplus.mixin;

import bin.cnpcplus.config.CnpcPlusConfig;
import bin.cnpcplus.gui.TextScrollBar;
import bin.cnpcplus.util.FormatUtil;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import noppes.npcs.client.ClientProxy;
import noppes.npcs.client.TextBlockClient;
import noppes.npcs.client.gui.player.GuiDialogInteract;
import noppes.npcs.client.gui.util.GuiNPCInterface;
import noppes.npcs.controllers.data.DialogOption;
import noppes.npcs.shared.client.util.NoppesStringUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.cnpcplus.text.client.PlayerTextPreview;
import top.cnpcplus.text.client.StyledTextBlock;
import top.cnpcplus.text.client.StyledTextRender;

@Mixin(GuiDialogInteract.class)
public abstract class GuiDialogInteractMixin extends GuiNPCInterface {
   @Shadow(remap = false)
   private int rowStart;
   @Shadow(remap = false)
   private int rowTotal;
   @Shadow(remap = false)
   private int dialogHeight;
   @Shadow(remap = false)
   private List<TextBlockClient> lines;

   @Unique
   private int cnpcplus$lineHeight() {
      return Math.max(1, ClientProxy.Font.height(null));
   }

   @Unique
   private int cnpcplus$visibleRows() {
      return Math.max(1, this.dialogHeight / this.cnpcplus$lineHeight());
   }

   @Inject(method = "drawString", at = @At("HEAD"), cancellable = true, remap = false)
   private void cnpcplus$drawDialogText(GuiGraphics graphics, String text, int left, int color, int count, CallbackInfo ci) {
      GuiDialogInteract self = (GuiDialogInteract)this;
      String fmt = (String)CnpcPlusConfig.DIALOG_TEXT_FORMAT.get();
      int hex = FormatUtil.parseHexColor((String)CnpcPlusConfig.DIALOG_TEXT_COLOR.get(), 14737632);
      String drawn = FormatUtil.applyDefault(text, fmt);
      int drawColor = FormatUtil.resolveColor(hex, fmt, color);
      if (FormatUtil.hasFormatCodes(text)) {
         drawColor = 16777215;
      }

      int lineHeight = this.cnpcplus$lineHeight();
      int height = count - this.rowStart;
      if (height * lineHeight >= this.dialogHeight) {
         ci.cancel();
      } else {
         int x = self.guiLeft + left;
         int y = self.guiTop + height * lineHeight;
         int clipLeft = self.guiLeft - 60;
         int clipRight = self.guiLeft + self.imageWidth + 120;
         int clipTop = Math.max(0, self.guiTop - this.rowStart * lineHeight);
         graphics.enableScissor(clipLeft, clipTop, clipRight, self.guiTop + this.dialogHeight);

         try {
            Component styled = null;
            if (left == 0) {
               int index = 0;

               for (TextBlockClient block : this.lines) {
                  if (count >= index && count < index + block.lines.size()) {
                     if (block instanceof StyledTextBlock) {
                        styled = (Component)block.lines.get(count - index);
                     }
                     break;
                  }

                  index += block.lines.size() + 1;
               }
            }

            if (styled != null) {
               StyledTextRender.draw(graphics, styled, x, y, drawColor, false);
            } else {
               graphics.drawString(Minecraft.getInstance().font, drawn, x, y, drawColor, false);
            }
         } finally {
            graphics.disableScissor();
         }

         ci.cancel();
      }
   }

   @Unique
   private int cnpcplus$scrollbarX() {
      GuiDialogInteract self = (GuiDialogInteract)this;
      return Math.max(2, Math.min(self.width - 6 - 2, self.guiLeft + self.imageWidth + 112));
   }

   @Inject(method = "render", at = @At("TAIL"), remap = false)
   private void cnpcplus$drawDialogScrollbar(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
      GuiDialogInteract self = (GuiDialogInteract)this;
      TextScrollBar.draw(
         graphics,
         this.cnpcplus$scrollbarX(),
         Math.max(0, self.guiTop),
         Math.min(self.height, self.guiTop + this.dialogHeight),
         this.rowTotal,
         this.cnpcplus$visibleRows(),
         this.rowStart
      );
   }

   @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true, remap = false)
   private void cnpcplus$scrollbarClick(double mouseX, double mouseY, int button, CallbackInfoReturnable<Boolean> cir) {
      GuiDialogInteract self = (GuiDialogInteract)this;
      int top = Math.max(0, self.guiTop);
      int bottom = Math.min(self.height, self.guiTop + this.dialogHeight);
      int barX = this.cnpcplus$scrollbarX();
      if (button == 0 && this.rowTotal > this.cnpcplus$visibleRows() && mouseX >= barX - 2 && mouseX < barX + 6 + 2 && mouseY >= top && mouseY < bottom) {
         this.rowStart = TextScrollBar.rowForMouse((int)mouseY, top, bottom, this.rowTotal, this.cnpcplus$visibleRows());
         cir.setReturnValue(true);
      }

      if (this instanceof PlayerTextPreview.TraditionalDialog) {
         cir.setReturnValue(true);
      }
   }

   public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
      if (super.mouseScrolled(mouseX, mouseY, scrollX, scrollY)) {
         return true;
      }

      GuiDialogInteract self = (GuiDialogInteract)this;
      double delta = scrollY != 0.0 ? scrollY : scrollX;
      if (delta == 0.0) {
         return false;
      }

      int clipTop = Math.max(0, self.guiTop - this.rowStart * this.cnpcplus$lineHeight());
      if (!(mouseX < self.guiLeft - 60)
         && !(mouseX > self.guiLeft + self.imageWidth + 120)
         && !(mouseY < clipTop)
         && !(mouseY >= self.guiTop + this.dialogHeight)) {
         int visible = this.cnpcplus$visibleRows();
         if (this.rowTotal <= visible) {
            return false;
         }

         this.rowStart = TextScrollBar.clamp(this.rowStart + (delta > 0.0 ? -3 : 3), this.rowTotal, visible);
         return true;
      } else {
         return false;
      }
   }

   @Redirect(
      method = "drawLinedOptions",
      at = @At(
         value = "INVOKE",
         target = "Lnoppes/npcs/shared/client/util/NoppesStringUtils;formatText(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;"
      ),
      remap = false
   )
   private String cnpcplus$optionFormat(String text, Object[] obs) {
      String fmt = (String)CnpcPlusConfig.DIALOG_OPTION_FORMAT.get();
      String prepared = FormatUtil.applyDefault(text, fmt);
      return NoppesStringUtils.formatText(prepared.replace('§', '&'), obs);
   }

   @ModifyArg(
      method = "drawLinedOptions",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;drawString(Lnet/minecraft/client/gui/Font;Ljava/lang/String;III)I"),
      index = 4,
      remap = false
   )
   private int cnpcplus$optionColor(int color) {
      return color;
   }

   @Redirect(method = "drawWheel", at = @At(value = "FIELD", target = "Lnoppes/npcs/controllers/data/DialogOption;optionColor:I"), remap = false)
   private int cnpcplus$wheelOptionColor(DialogOption option) {
      return option.optionColor;
   }
}

package top.cnpcplus.mixin;

import net.minecraft.Util;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.network.chat.Component;
import noppes.npcs.client.gui.script.GuiScriptInterface;
import noppes.npcs.shared.client.gui.components.GuiButtonNop;
import noppes.npcs.shared.client.gui.components.GuiTextArea;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = GuiScriptInterface.class, remap = false)
public abstract class MixinGuiScriptInterfaceLinks {
   private static final String URL_PROMPT = "https://pan.baidu.com/s/16EhlHA6UXEK5qjEHDh7fxg?pwd=rhm8";
   private static final String URL_SKILLS = "https://github.com/SaltfishSheep/SKILL_CNPC_SCRIPTING";
   private static final String URL_BILI = "https://space.bilibili.com/353609880";

   @Inject(method = "init", at = @At("TAIL"), remap = false)
   private void cnpcplus$addLinkButtons(CallbackInfo ci) {
      GuiScriptInterface self = (GuiScriptInterface)this;
      GuiButtonNop website = self.getButton(109);
      if (website != null && self.getButton(120) == null) {
         GuiTextArea console = (GuiTextArea)self.get(3);
         int left = console.x + console.width + 6;
         int right = self.width - self.guiLeft - 6;
         int sideWidth = right - left;
         int halfWidth = (sideWidth - 2) / 2;

         for (int id : new int[]{100, 102, 103, 104, 106, 109, 112, 110, 111}) {
            GuiButtonNop b = self.getButton(id);
            if (b != null) {
               boolean second = id == 103 || id == 104 || id == 112 || id == 111;
               boolean full = id == 106;
               b.setX(left + (second ? halfWidth + 2 : 0));
               b.setWidth(full ? sideWidth : (second ? sideWidth - halfWidth - 2 : halfWidth));
            }
         }

         self.getLabel(1).setX(left);
         self.getLabel(2).setX(left);
         int y = website.getY();

         for (int id : new int[]{109, 112, 110, 111}) {
            GuiButtonNop b = self.getButton(id);
            if (b != null) {
               ((AbstractWidgetAccess)b).cnpcplus$setY(b.getY() + 22);
            }
         }

         int w = (sideWidth - 2) / 3;
         self.addButton(new GuiButtonNop(self, 120, left, y, w, 20, "cnpcplus.script.promptweb", button -> self.setScreen(new ConfirmLinkScreen(ok -> {
            if (ok) {
               Util.getPlatform().openUri("https://pan.baidu.com/s/16EhlHA6UXEK5qjEHDh7fxg?pwd=rhm8");
            }

            self.setScreen(self);
         }, "https://pan.baidu.com/s/16EhlHA6UXEK5qjEHDh7fxg?pwd=rhm8", true))));
         self.getButton(120).setTooltip(Tooltip.create(Component.translatable("cnpcplus.script.promptweb.tooltip")));
         self.addButton(new GuiButtonNop(self, 121, left + w + 1, y, w, 20, "cnpcplus.script.aiskills", button -> self.setScreen(new ConfirmLinkScreen(ok -> {
            if (ok) {
               Util.getPlatform().openUri("https://github.com/SaltfishSheep/SKILL_CNPC_SCRIPTING");
            }

            self.setScreen(self);
         }, "https://github.com/SaltfishSheep/SKILL_CNPC_SCRIPTING", true))));
         self.getButton(121).setTooltip(Tooltip.create(Component.translatable("cnpcplus.script.aiskills.tooltip")));
         self.addButton(
            new GuiButtonNop(
               self,
               122,
               left + (w + 1) * 2,
               y,
               sideWidth - (w + 1) * 2,
               20,
               "cnpcplus.script.followus",
               button -> self.setScreen(new ConfirmLinkScreen(ok -> {
                  if (ok) {
                     Util.getPlatform().openUri("https://space.bilibili.com/353609880");
                  }

                  self.setScreen(self);
               }, "https://space.bilibili.com/353609880", true))
            )
         );
         self.getButton(122).setTooltip(Tooltip.create(Component.translatable("cnpcplus.script.followus.tooltip")));
      }
   }
}

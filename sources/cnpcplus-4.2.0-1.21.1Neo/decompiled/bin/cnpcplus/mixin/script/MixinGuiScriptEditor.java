package bin.cnpcplus.mixin.script;

import bin.cnpcplus.script.client.ApiTextClient;
import bin.cnpcplus.script.client.ScriptTextArea;
import bin.cnpcplus.script.client.SubGuiApiDocs;
import bin.cnpcplus.script.client.SubGuiScriptLanguage;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import noppes.npcs.client.gui.script.GuiScriptInterface;
import noppes.npcs.client.gui.util.GuiNPCInterface;
import noppes.npcs.controllers.IScriptHandler;
import noppes.npcs.controllers.ScriptContainer;
import noppes.npcs.shared.client.gui.components.GuiButtonNop;
import noppes.npcs.shared.client.gui.components.GuiCustomScrollNop;
import noppes.npcs.shared.client.gui.components.GuiTextArea;
import noppes.npcs.shared.client.gui.listeners.ICustomScrollListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.cnpcplus.api.script.ScriptEditorApi;
import top.cnpcplus.api.script.ScriptLanguageApi;
import top.cnpcplus.api.script.ScriptMetadataApi;
import top.cnpcplus.api.script.ScriptPageApi;

@Mixin(value = GuiScriptInterface.class, remap = false)
public abstract class MixinGuiScriptEditor extends GuiNPCInterface {
   @Shadow
   private int activeTab;
   @Shadow
   public IScriptHandler handler;
   @Shadow
   public List<String> methods;
   @Shadow
   public Map<String, List<String>> languages;
   @Unique
   private int cnpcplus$panelWidth;
   @Unique
   private int cnpcplus$panelHeight;

   @Inject(method = "init()V", at = @At(value = "INVOKE", target = "Lnoppes/npcs/client/gui/util/GuiNPCInterface;init()V"), require = 1)
   private void cnpcplus$fitPanel(CallbackInfo ci) {
      this.imageWidth = Math.min(this.imageWidth, this.width - 16);
      this.imageHeight = Math.min(this.height - 34, Math.max(220, this.imageHeight));
      this.cnpcplus$panelWidth = this.imageWidth;
      this.cnpcplus$panelHeight = this.imageHeight;
   }

   @Inject(method = "init()V", at = @At("TAIL"), require = 1)
   private void cnpcplus$addControls(CallbackInfo ci) {
      this.imageWidth = this.cnpcplus$panelWidth;
      this.imageHeight = this.cnpcplus$panelHeight;
      if (this.get(3) instanceof ScriptTextArea editor) {
         int right = this.guiLeft + this.imageWidth - 6;
         int left = editor.x + editor.width + 4;
         int sideWidth = right - left;

         for (int id : new int[]{99, 102, 101, 100, 105, 107}) {
            GuiButtonNop side = this.getButton(id);
            if (side != null) {
               boolean second = id == 101 || id == 105;
               boolean half = id == 100 || id == 101 || id == 102 || id == 105;
               int halfWidth = (sideWidth - 2) / 2;
               side.setX(left + (second ? halfWidth + 2 : 0));
               side.setWidth(half ? (second ? sideWidth - halfWidth - 2 : halfWidth) : sideWidth);
            }
         }

         int bottom = this.guiTop + this.imageHeight - 8;

         for (int id = 0; id <= 2; id++) {
            GuiCustomScrollNop scroll = this.getScroll(id);
            if (scroll != null) {
               scroll.guiLeft = left;
               if (id == 0) {
                  scroll.setSize(sideWidth, bottom - scroll.guiTop);
               } else if (id == 1) {
                  scroll.setSize(sideWidth, (bottom - scroll.guiTop - 4) * 2 / 3);
               } else {
                  GuiCustomScrollNop functions = this.getScroll(1);
                  scroll.guiTop = functions.guiTop + functions.getHeight() + 4;
                  scroll.setSize(sideWidth, bottom - scroll.guiTop);
               }
            }
         }

         int buttonWidth = (editor.width - 8) / 3;
         int y = editor.y + editor.height + 26;
         this.addButton(
            new GuiButtonNop(
               this,
               422,
               editor.x,
               y,
               buttonWidth,
               20,
               "cnpcplus.api.button",
               pressed -> this.setSubGui(new SubGuiApiDocs(ScriptMetadataApi.legacyContext(this.cnpcplus$context()), this.methods))
            )
         );
         this.addButton(
            new GuiButtonNop(this, 421, editor.x + buttonWidth + 4, y, buttonWidth, 20, "cnpcplus.script.simple_check", pressed -> editor.simpleCheck())
         );
         ScriptContainer page = (ScriptContainer)this.handler.getScripts().get(this.activeTab - 1);
         final String effective = ScriptPageApi.getEffectiveLanguage(page);
         String label = ScriptLanguageApi.find(effective).map(value -> ApiTextClient.resolve(value.displayName())).orElse(effective);
         GuiButtonNop languageButton = new GuiButtonNop(
            this,
            423,
            editor.x + (buttonWidth + 4) * 2,
            y,
            editor.width - (buttonWidth + 4) * 2,
            20,
            "script.language",
            pressed -> this.cnpcplus$chooseLanguage(true)
         );
         languageButton.setTooltip(Tooltip.create(Component.literal(label)));
         this.addButton(languageButton);
         GuiCustomScrollNop scroll = this.getScroll(1);
         if (scroll != null) {
            final List<ScriptMetadataApi.HookDescriptor> hooks = ScriptMetadataApi.hooks(this.cnpcplus$context(), this.methods);
            scroll.listener = new ICustomScrollListener() {
               public void scrollClicked(double x, double yx, int button, GuiCustomScrollNop list) {
               }

               public void scrollDoubleClicked(String selection, GuiCustomScrollNop list) {
                  hooks.stream()
                     .filter(hook -> hook.name().equals(selection))
                     .findFirst()
                     .ifPresent(hook -> editor.addText(ScriptEditorApi.hookTemplate(effective, hook)));
               }
            };
         }
      } else if (this.activeTab == 0 && this.getButton(103) != null) {
         GuiButtonNop old = this.getButton(103);
         String effective = ScriptLanguageApi.resolve(this.handler.getLanguage());
         String label = ScriptLanguageApi.find(effective).map(value -> ApiTextClient.resolve(value.displayName())).orElse(effective);
         GuiButtonNop button = new GuiButtonNop(
            this, 103, old.getX(), old.getY(), old.getWidth(), old.getHeight(), "script.language", pressed -> this.cnpcplus$chooseLanguage(false)
         );
         button.setMessage(Component.literal(label));
         button.setTooltip(Tooltip.create(Component.literal(effective)));
         this.removeWidget(old);
         this.addButton(button);
      }
   }

   @Unique
   private void cnpcplus$chooseLanguage(boolean pageSelection) {
      ScriptContainer page = pageSelection ? (ScriptContainer)this.handler.getScripts().get(this.activeTab - 1) : null;
      if (page != null && this.get(3) instanceof GuiTextArea editor) {
         page.script = editor.getText();
      }

      String current = page == null ? this.handler.getLanguage() : ScriptPageApi.getLanguageOverride(page);
      this.setSubGui(new SubGuiScriptLanguage(this.languages.keySet(), current, pageSelection, value -> {
         if (page == null) {
            this.handler.setLanguage(value);
         } else {
            ScriptPageApi.setLanguageOverride(page, value);
         }

         this.init();
      }));
   }

   @Inject(method = "buttonEvent", at = @At("HEAD"), cancellable = true, require = 1)
   private void cnpcplus$languageButton(GuiButtonNop button, CallbackInfo ci) {
      if (button.id == 103) {
         this.cnpcplus$chooseLanguage(false);
         ci.cancel();
      }
   }

   @Redirect(method = "buttonEvent", at = @At(value = "INVOKE", target = "Ljava/util/Map;get(Ljava/lang/Object;)Ljava/lang/Object;"), require = 1)
   private Object cnpcplus$linkedFiles(Map<String, List<String>> choices, Object ignored) {
      ScriptContainer page = (ScriptContainer)this.handler.getScripts().get(this.activeTab - 1);
      String effective = ScriptPageApi.getEffectiveLanguage(page);
      String extension = ScriptLanguageApi.extension(effective);
      return extension.isEmpty()
         ? choices.getOrDefault(ScriptLanguageApi.engineName(effective), List.of())
         : choices.values()
            .stream()
            .flatMap(Collection::stream)
            .filter(file -> file.toLowerCase(Locale.ROOT).endsWith(extension.toLowerCase(Locale.ROOT)))
            .distinct()
            .sorted()
            .toList();
   }

   @Redirect(method = "init()V", at = @At(value = "NEW", target = "noppes/npcs/shared/client/gui/components/GuiTextArea"), require = 2)
   private GuiTextArea cnpcplus$scriptEditor(int id, int x, int y, int width, int height, String text) {
      return this.activeTab >= 1 && this.activeTab <= this.handler.getScripts().size()
         ? new ScriptTextArea(
            id,
            x,
            y,
            width - 18,
            this.guiTop + this.cnpcplus$panelHeight - 6 - y,
            text,
            (ScriptContainer)this.handler.getScripts().get(this.activeTab - 1),
            this.cnpcplus$context(),
            ScriptPageApi.getEffectiveLanguage((ScriptContainer)this.handler.getScripts().get(this.activeTab - 1)),
            this.methods
         )
         : new GuiTextArea(id, x, y, width, height, text);
   }

   @Unique
   private String cnpcplus$context() {
      return ScriptMetadataApi.contextId(this.handler);
   }

   public void render(GuiGraphics g, int mx, int my, float partial) {
      if (this.drawDefaultBackground && !this.hasSubGui()) {
         this.renderBackground(g, mx, my, partial);
      }

      g.fill(this.guiLeft, this.guiTop, this.guiLeft + this.imageWidth, this.guiTop + this.imageHeight, -11184811);
      g.fill(this.guiLeft, this.guiTop, this.guiLeft + this.imageWidth - 2, this.guiTop + this.imageHeight - 2, -1);
      g.fill(this.guiLeft + 2, this.guiTop + 2, this.guiLeft + this.imageWidth - 2, this.guiTop + this.imageHeight - 2, -3750202);
      ResourceLocation texture = this.background;
      boolean dim = this.drawDefaultBackground;
      this.background = null;
      this.drawDefaultBackground = false;
      super.render(g, mx, my, partial);
      this.background = texture;
      this.drawDefaultBackground = dim;
   }

   public boolean keyPressed(int key, int scan, int modifiers) {
      return key == 256 && !this.hasSubGui() && this.get(3) instanceof ScriptTextArea editor && editor.hasPopup()
         ? editor.keyPressed(key, scan, modifiers)
         : super.keyPressed(key, scan, modifiers);
   }
}

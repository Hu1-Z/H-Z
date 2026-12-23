package dev.rilith.swinginglanterns.client.screen;

import dev.rilith.swinginglanterns.SwingingLanterns;
import dev.rilith.swinginglanterns.client.ui.SettingsApp;
import dev.rilith.swinginglanterns.client.ui.core.UiPlatformHooks;
import dev.rilith.swinginglanterns.client.ui.platform.LinkOpener;
import dev.rilith.swinginglanterns.client.ui.platform.YarnLegacyCanvas;
import dev.rilith.swinginglanterns.client.ui.platform.YarnLegacyPlatform;
import dev.rilith.swinginglanterns.client.ui.schema.PageId;
import dev.rilith.swinginglanterns.client.ui.state.UiStateStore;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class LanternConfigScreen extends Screen {
   private final Screen parent;
   private final YarnLegacyCanvas canvas;
   private final SettingsApp app;
   private final Runnable renderApp;
   private int frameMouseX;
   private int frameMouseY;
   private char pendingHighSurrogate;

   public LanternConfigScreen(Screen parent) {
      this(parent, (PageId)null);
   }

   private LanternConfigScreen(Screen parent, PageId page) {
      super(Component.translatable("screen.swinginglanterns.config"));
      this.parent = parent;
      Minecraft client = Minecraft.getInstance();
      this.canvas = new YarnLegacyCanvas(client);
      YarnLegacyPlatform platform = new YarnLegacyPlatform(client, this::returnToParent, this::openLink);
      this.app = new SettingsApp(platform, page, UiStateStore.atDefaultPath(), SettingsApp.Environment.live().versionText(versionText()));
      this.app.context().attachCanvas(this.canvas);
      this.renderApp = () -> this.app.render(this.canvas, this.frameMouseX, this.frameMouseY);
   }

   public static LanternConfigScreen addonSettings(Screen parent) {
      return new LanternConfigScreen(parent, PageId.ADDONS);
   }

   public static LanternConfigScreen addonSettings(Screen parent, String modId) {
      LanternConfigScreen screen = new LanternConfigScreen(parent, PageId.ADDONS);
      if (modId != null && !modId.isEmpty()) {
         screen.app.focusAddon(modId);
      }

      return screen;
   }

   public static LanternConfigScreen forPage(Screen parent, String pageId) {
      return new LanternConfigScreen(parent, PageId.byId(pageId));
   }

   protected void init() {
      this.pendingHighSurrogate = 0;
      this.app.onInit();
      this.app.layout(this.width, this.height);
   }

   public void render(GuiGraphics context, int mouseX, int mouseY, float delta) {
      super.render(context, mouseX, mouseY, delta);
      this.frameMouseX = mouseX;
      this.frameMouseY = mouseY;
      this.canvas.begin(context);

      try {
         this.canvas.runFrame(this.renderApp);
      } finally {
         this.canvas.end();
      }
   }

   public void tick() {
      this.app.tick();
   }

   public void onClose() {
      if (this.app.onClose()) {
         this.returnToParent();
      }
   }

   public void removed() {
      this.app.onRemoved(this.app.isOpeningChild());
      super.removed();
   }

   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      return this.app.mouseDown(mouseX, mouseY, button) || super.mouseClicked(mouseX, mouseY, button);
   }

   public boolean mouseReleased(double mouseX, double mouseY, int button) {
      return this.app.mouseUp(mouseX, mouseY, button) || super.mouseReleased(mouseX, mouseY, button);
   }

   public boolean mouseDragged(double mouseX, double mouseY, int button, double dx, double dy) {
      return this.app.mouseDrag(mouseX, mouseY, button, dx, dy) || super.mouseDragged(mouseX, mouseY, button, dx, dy);
   }

   public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
      return this.app.scroll(mouseX, mouseY, 0.0, amount);
   }

   public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
      return this.app.scroll(mouseX, mouseY, horizontal, vertical);
   }

   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      return this.app.key(keyCode, modifiers) || super.keyPressed(keyCode, scanCode, modifiers);
   }

   public boolean charTyped(char chr, int modifiers) {
      if (Character.isHighSurrogate(chr)) {
         this.pendingHighSurrogate = chr;
         return true;
      }

      int codepoint = chr;
      if (Character.isLowSurrogate(chr)) {
         if (this.pendingHighSurrogate == 0) {
            return false;
         }

         codepoint = Character.toCodePoint(this.pendingHighSurrogate, chr);
      }

      this.pendingHighSurrogate = 0;
      return this.app.charTyped(codepoint) || super.charTyped(chr, modifiers);
   }

   public void resetToDefaults() {
      this.app.resetToDefaults();
   }

   public void undoChanges() {
      this.app.undoChanges();
   }

   public void cyclePage() {
      this.app.cyclePage();
   }

   private void returnToParent() {
      Minecraft.getInstance().setScreen(this.parent);
   }

   private void openLink(String url) {
      try {
         LinkOpener.open(url, this);
      } catch (RuntimeException failure) {
         SwingingLanterns.LOGGER.warn("Could not open the link {}", url, failure);
         this.app.onInit();
      }
   }

   private static String versionText() {
      String version = UiPlatformHooks.modVersion();
      return version != null ? version : "";
   }
}

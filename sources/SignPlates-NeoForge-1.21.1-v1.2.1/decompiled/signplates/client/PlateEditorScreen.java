package signplates.client;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.network.PacketDistributor;
import org.joml.Vector3f;
import signplates.PlateAppearance;
import signplates.PlateCatalog;
import signplates.PlateLayers;
import signplates.PlateStyle;
import signplates.PlateTint;
import signplates.VisualCost;
import signplates.menu.PlateEditPayload;
import signplates.menu.PlateEditorMenu;

public final class PlateEditorScreen extends AbstractContainerScreen<PlateEditorMenu> {
   private static final int CELL = 24;
   private static final int GRID_Y = 100;
   private static final int SIDE = 112;
   private static final int PREVIEW_HEIGHT = 128;
   private static final String[] CATEGORIES = new String[]{"all", "letters", "numbers", "arrows", "faces", "icons"};
   private final List<Integer> filtered = new ArrayList<>();
   private final List<Integer> backgrounds = new ArrayList<>();
   private final List<PlateEditorScreen.ChoiceButton> cells = new ArrayList<>();
   private final List<PlateEditorScreen.ChoiceButton> backgroundCells = new ArrayList<>();
   private final List<Button> categories = new ArrayList<>();
   private final List<Button> tabs = new ArrayList<>();
   private EditBox search;
   private Button glowButton;
   private Button applyButton;
   private Button leaveButton;
   private Button returnButton;
   private Button rotateButton;
   private Button copyButton;
   private Button pasteButton;
   private final List<Button> lightButtons = new ArrayList<>();
   private static PlateAppearance clipboard;
   private PlateAppearance sentAppearance;
   private int draftFrame;
   private int draftBackground;
   private int draftLight;
   private boolean angledPreview;
   private PlateTint draftTint;
   private boolean draftGlow;
   private boolean closePrompt;
   private int applyTicks;
   private int columns;
   private int rows;
   private int mainWidth;
   private int tab = 1;
   private int category;
   private int selected;
   private double scroll;
   private double backgroundScroll;
   private int dragPane;
   private boolean dragging;
   private String query = "";
   private String applyTooltip = "";

   public PlateEditorScreen(PlateEditorMenu menu, Inventory inventory, Component title) {
      super(menu, inventory, title);
      this.selected = menu.initialSymbol();
      this.draftTint = menu.tint();
      this.draftGlow = menu.glow();
      this.draftFrame = menu.material();
      this.draftBackground = menu.background();
      this.draftLight = menu.light();
   }

   private static Component text(String key) {
      return Component.translatable("screen.sign_plates." + key);
   }

   private ItemStack plate(int symbol, int frame) {
      return PlateStyle.stack(new PlateAppearance(symbol, frame, this.draftBackground, this.draftTint, this.draftGlow, this.draftLight));
   }

   private ItemStack layer(int choice, int pane) {
      return PlateStyle.stack(new PlateAppearance(0, pane == 1 ? choice : 0, pane == 0 ? choice : 0, PlateTint.NONE, false));
   }

   private int sideX() {
      return this.leftPos + this.mainWidth + 8;
   }

   private int contentX() {
      return this.leftPos + 12;
   }

   private int gridX() {
      return this.contentX() + (this.tab == 1 ? 3 : 0);
   }

   private int gridTop() {
      return this.topPos + 100 - (this.tab == 0 ? 24 : 0);
   }

   private int clipTop() {
      return this.gridTop() - 2;
   }

   private int trackX() {
      return this.gridX() + this.columns * 24;
   }

   private int headerWidth() {
      return this.trackX() + 7 - this.gridX();
   }

   private int gridHeight() {
      return Math.max(24, this.rows * 24 - this.footerHeight()) + (this.tab == 0 ? 24 : 0);
   }

   private int viewportHeight() {
      return this.gridHeight() - 1;
   }

   private boolean overGrid(double x, double y) {
      return x >= this.gridX() && x < this.trackX() && y >= this.clipTop() && y < this.gridTop() + this.viewportHeight();
   }

   private boolean creative() {
      return this.minecraft.player != null && this.minecraft.player.getAbilities().instabuild;
   }

   private PlateAppearance draft() {
      return new PlateAppearance(this.selected, this.draftFrame, this.draftBackground, this.draftTint, this.draftGlow, this.draftLight);
   }

   private void select(PlateAppearance a) {
      this.selected = a.symbol();
      this.draftFrame = a.frame();
      this.draftBackground = a.background();
      this.draftTint = a.tint();
      this.draftGlow = a.glow();
      this.draftLight = PlateAppearance.LIGHT_LEVELS.get(PlateAppearance.lightOption(a.light()));
      this.refresh();
   }

   private int costColumns() {
      return Math.max(1, (this.mainWidth - 108) / 34);
   }

   private int footerHeight() {
      return Math.max(32, (5 + this.costColumns() - 1) / this.costColumns() * 18 + 8);
   }

   private List<VisualCost.Material> costs() {
      return VisualCost.between(((PlateEditorMenu)this.menu).appearance(), this.draft());
   }

   protected void init() {
      int availableMain = Math.min(444, this.width - 16) - 112 - 8;
      this.columns = Math.max(3, (availableMain - 32) / 24);
      if (this.columns % 2 == 0) {
         this.columns--;
      }

      this.mainWidth = this.columns * 24 + 32;
      this.imageWidth = this.mainWidth + 112 + 8;
      this.rows = Math.max(1, Math.min(7, (this.height - 124) / 24));
      this.imageHeight = Math.max(232, 100 + this.rows * 24 + 12);
      super.init();
      this.cells.clear();
      this.backgroundCells.clear();
      this.categories.clear();
      this.tabs.clear();
      this.lightButtons.clear();
      this.search = new EditBox(this.font, this.contentX(), this.topPos + 29, this.headerWidth(), 18, text("search"));
      this.search.setMaxLength(64);
      this.search.setHint(text("search"));
      this.search.setValue(this.query);
      this.search.setResponder(value -> {
         this.query = value;
         this.scroll = this.backgroundScroll = 0.0;
         this.filter();
      });
      this.addRenderableWidget(this.search);
      int categoryWidth = this.headerWidth();

      for (int i = 0; i < CATEGORIES.length; i++) {
         int choice = i;
         int column = i % 3;
         int start = column * (categoryWidth + 2) / 3;
         int end = (column + 1) * (categoryWidth + 2) / 3 - 2;
         this.categories.add((Button)this.addRenderableWidget(Button.builder(text(CATEGORIES[i]), b -> {
            this.category = choice;
            this.scroll = this.backgroundScroll = 0.0;
            this.filter();
         }).bounds(this.contentX() + start, this.topPos + 51 + i / 3 * 22, end - start, 20).build()));
      }

      for (int i = 0; i < (this.rows + 1) * this.columns; i++) {
         this.cells.add((PlateEditorScreen.ChoiceButton)this.addRenderableWidget(new PlateEditorScreen.ChoiceButton(0)));
         this.backgroundCells.add((PlateEditorScreen.ChoiceButton)this.addRenderableWidget(new PlateEditorScreen.ChoiceButton(1)));
      }

      String[] names = new String[]{"background_tab", "symbols", "style"};

      for (int i = 0; i < names.length; i++) {
         int choice = i;
         this.tabs.add((Button)this.addRenderableWidget(Button.builder(text(names[i]), b -> {
            this.tab = choice;
            this.query = "";
            this.search.setValue("");
            this.scroll = this.backgroundScroll = 0.0;
            this.dragging = false;
            this.filter();
         }).bounds(this.sideX(), this.topPos + 128 + 8 + i * 24, 112, 20).build()));
      }

      this.copyButton = (Button)this.addRenderableWidget(Button.builder(text("copy"), b -> {
         clipboard = this.draft();
         this.refresh();
      }).bounds(this.sideX(), this.topPos + 128 + 80, 54, 20).build());
      this.copyButton.setTooltip(Tooltip.create(text("copy_tip")));
      this.pasteButton = (Button)this.addRenderableWidget(Button.builder(text("paste"), b -> {
         if (clipboard != null) {
            this.select(clipboard);
         }
      }).bounds(this.sideX() + 58, this.topPos + 128 + 80, 54, 20).build());
      int lightX = this.contentX() + this.mainWidth / 2;
      int lightWidth = this.mainWidth / 2 - 24;

      for (int i = 0; i < PlateAppearance.LIGHT_LEVELS.size(); i++) {
         int option = i;
         int level = PlateAppearance.LIGHT_LEVELS.get(i);
         int start = i * (lightWidth + 2) / 4;
         int end = (i + 1) * (lightWidth + 2) / 4 - 2;
         Button button = (Button)this.addRenderableWidget(Button.builder(Component.literal(Integer.toString(option)), b -> {
            this.draftLight = level;
            this.refresh();
         }).bounds(lightX + start, this.topPos + 44, end - start, 20).build());
         this.lightButtons.add(button);
      }

      this.rotateButton = (Button)this.addRenderableWidget(new PlateEditorScreen.PreviewRotateButton(this.sideX() + 112 - 24, this.topPos + 4));
      this.glowButton = (Button)this.addRenderableWidget(Button.builder(Component.empty(), b -> {
         this.draftGlow = !this.draftGlow;
         this.refresh();
      }).bounds(this.contentX(), this.topPos + 44, 64, 20).build());
      this.applyButton = (Button)this.addRenderableWidget(
         new PlateEditorScreen.VisualApplyButton(this.leftPos + this.mainWidth - 84, this.topPos + this.imageHeight - 30)
      );
      int modalWidth = Math.min(300, this.imageWidth - 16);
      int modalX = this.leftPos + (this.imageWidth - modalWidth) / 2;
      int modalY = this.topPos + (this.imageHeight - 102) / 2;
      this.leaveButton = Button.builder(text("leave"), b -> this.leaveDesigner()).bounds(modalX + 8, modalY + 72, (modalWidth - 24) / 2, 20).build();
      this.returnButton = Button.builder(text("return_style"), b -> this.returnToEditing())
         .bounds(modalX + 16 + (modalWidth - 24) / 2, modalY + 72, (modalWidth - 24) / 2, 20)
         .build();
      this.applyTooltip = "";
      this.filter();
   }

   private void filter() {
      this.filtered.clear();
      this.backgrounds.clear();
      String needle = this.query.strip().toLowerCase(Locale.ROOT);
      if (this.tab == 0) {
         for (int i = 0; i < PlateLayers.BACKGROUNDS.size(); i++) {
            if (PlateLayers.backgroundAvailable(i) && (needle.isEmpty() || backgroundName(i).getString().toLowerCase(Locale.ROOT).contains(needle))) {
               this.filtered.add(i);
            }
         }

         for (int i = 0; i < PlateLayers.FRAMES.size(); i++) {
            if (PlateLayers.frameAvailable(i) && (needle.isEmpty() || frameName(i).getString().toLowerCase(Locale.ROOT).contains(needle))) {
               this.backgrounds.add(i);
            }
         }
      } else if (this.tab == 1) {
         for (int i = 0; i < PlateCatalog.SYMBOLS.size(); i++) {
            if (this.category == 0 || PlateCatalog.category(i) == this.category) {
               String name = this.plate(i, 0).getHoverName().getString().toLowerCase(Locale.ROOT);
               if (needle.isEmpty() || name.contains(needle) || PlateCatalog.SYMBOLS.get(i).contains(needle)) {
                  this.filtered.add(i);
               }
            }
         }
      } else {
         for (PlateTint tint : PlateTint.values()) {
            if (tint == PlateTint.NONE || PlateStyle.dye(tint) != Items.AIR) {
               this.filtered.add(tint.ordinal());
            }
         }
      }

      this.refresh();
   }

   private static Component frameName(int frame) {
      return text("frame_" + PlateLayers.FRAMES.get(frame).id());
   }

   private static Component backgroundName(int choice) {
      return text("background_" + PlateLayers.BACKGROUNDS.get(choice).id());
   }

   private int paneX(int pane) {
      return this.gridX() + pane * ((this.columns + 1) / 2) * 24;
   }

   private int paneTrack(int pane) {
      return this.paneX(pane) + this.paneColumns(pane) * 24;
   }

   private int paneColumns(int pane) {
      return (this.columns - 1) / 2;
   }

   private int columnX(int left, int column) {
      return left + column * 24;
   }

   private boolean overPane(double x, double y, int pane) {
      return x >= this.paneX(pane) && x < this.paneTrack(pane) && y >= this.clipTop() && y < this.gridTop() + this.viewportHeight();
   }

   private double paneMax(int pane) {
      int count = pane == 0 ? this.filtered.size() : this.backgrounds.size();
      int cols = this.paneColumns(pane);
      return Math.max(0, (count + cols - 1) / cols * 24 - this.viewportHeight());
   }

   private double maxScroll() {
      return this.tab == 0 ? this.paneMax(0) : Math.max(0, (this.filtered.size() + this.columns - 1) / this.columns * 24 - this.viewportHeight());
   }

   private boolean dirtyVisuals() {
      return !this.draft().equals(((PlateEditorMenu)this.menu).appearance());
   }

   private boolean canPay() {
      return (this.draftTint == ((PlateEditorMenu)this.menu).tint() || this.draftTint == PlateTint.NONE || PlateStyle.dye(this.draftTint) != Items.AIR)
         && (this.creative() || this.costs().stream().allMatch(c -> ((PlateEditorMenu)this.menu).count(c.item()) >= c.amount()));
   }

   private void applyVisuals() {
      if (this.dirtyVisuals() && this.canPay() && this.applyTicks <= 0) {
         this.sentAppearance = this.draft();
         this.applyTicks = 40;
         PacketDistributor.sendToServer(new PlateEditPayload(((PlateEditorMenu)this.menu).containerId, this.sentAppearance), new CustomPacketPayload[0]);
         this.refresh();
      }
   }

   private void leaveDesigner() {
      this.closePrompt = false;
      super.onClose();
   }

   private void returnToEditing() {
      this.closePrompt = false;
      this.dragging = false;
      this.refresh();
   }

   public void onClose() {
      if (this.dirtyVisuals()) {
         this.closePrompt = true;
         this.dragging = false;
         this.search.setFocused(false);
         this.refresh();
      } else {
         super.onClose();
      }
   }

   private void refresh() {
      this.scroll = Math.max(0.0, Math.min(this.scroll, this.maxScroll()));
      this.backgroundScroll = Math.max(0.0, Math.min(this.backgroundScroll, this.paneMax(1)));
      this.search.visible = this.tab != 2;
      this.search.active = this.tab != 2 && !this.closePrompt;
      this.search.setHint(text(this.tab == 0 ? "search_frames" : "search"));
      if (this.tab == 2) {
         this.search.setFocused(false);
      }

      for (int i = 0; i < this.categories.size(); i++) {
         Button b = this.categories.get(i);
         b.visible = this.tab == 1;
         b.active = i != this.category && !this.closePrompt;
      }

      for (int i = 0; i < this.tabs.size(); i++) {
         this.tabs.get(i).active = i != this.tab && !this.closePrompt;
      }

      this.rotateButton.active = !this.closePrompt;
      this.copyButton.active = !this.closePrompt;
      this.pasteButton.active = clipboard != null && !this.closePrompt;
      this.pasteButton.setTooltip(Tooltip.create(text(clipboard == null ? "paste_empty" : "paste_tip")));

      for (int i = 0; i < this.lightButtons.size(); i++) {
         Button button = this.lightButtons.get(i);
         button.visible = this.tab == 2;
         button.active = !this.closePrompt && this.draftLight != PlateAppearance.LIGHT_LEVELS.get(i);
      }

      this.glowButton.visible = this.tab == 2;
      this.glowButton.active = !this.closePrompt;
      this.glowButton.setMessage(text(this.draftGlow ? "on" : "off"));
      this.applyButton.visible = true;
      this.applyButton.active = !this.closePrompt && this.dirtyVisuals() && this.canPay() && this.applyTicks == 0;
      String applyTip = !this.dirtyVisuals() ? "no_style_changes" : (!this.canPay() ? "missing_materials" : "apply_style");
      if (!applyTip.equals(this.applyTooltip)) {
         this.applyTooltip = applyTip;
         this.applyButton.setTooltip(Tooltip.create(text(applyTip)));
      }

      this.positionChoices(this.cells, this.filtered, 0, this.scroll);
      this.positionChoices(this.backgroundCells, this.backgrounds, 1, this.backgroundScroll);
   }

   private void positionChoices(List<PlateEditorScreen.ChoiceButton> buttons, List<Integer> choices, int pane, double position) {
      int cols = this.tab == 0 ? this.paneColumns(pane) : this.columns;
      int first = (int)(position / 24.0);
      int offset = (int)(position % 24.0);

      for (int i = 0; i < buttons.size(); i++) {
         PlateEditorScreen.ChoiceButton b = buttons.get(i);
         int index = first * cols + i;
         b.choice = index < choices.size() ? choices.get(index) : -1;
         b.setX(this.columnX(this.tab == 0 ? this.paneX(pane) : this.gridX(), i % cols));
         b.setY(this.gridTop() + i / cols * 24 - offset);
         b.visible = (pane == 0 || this.tab == 0) && b.choice >= 0 && b.getY() < this.gridTop() + this.viewportHeight() && b.getY() + 22 > this.clipTop();
         b.active = b.visible && !this.closePrompt;
         if (b.visible) {
            Component label = this.tab == 0
               ? (pane == 0 ? backgroundName(b.choice) : frameName(b.choice))
               : (this.tab == 1 ? this.plate(b.choice, this.draftFrame).getHoverName() : this.colourName(PlateTint.values()[b.choice]));
            b.setMessage(label);
            if (this.tab == 2 && b.choice > 0) {
               b.setTooltip(null);
               b.tooltipText = "";
            } else if (!label.getString().equals(b.tooltipText)) {
               b.tooltipText = label.getString();
               b.setTooltip(Tooltip.create(label));
            }
         }
      }
   }

   private Component colourName(PlateTint tint) {
      return tint == PlateTint.NONE ? text("no_colour") : new ItemStack(PlateStyle.dye(tint)).getHoverName();
   }

   protected void containerTick() {
      super.containerTick();
      if (this.applyTicks > 0) {
         if (((PlateEditorMenu)this.menu).appearance().equals(this.sentAppearance)) {
            this.applyTicks = 0;
         } else {
            this.applyTicks--;
         }
      }

      if (this.closePrompt && !this.dirtyVisuals()) {
         this.leaveDesigner();
      } else {
         this.refresh();
      }
   }

   private int thumbHeight() {
      return Math.max(18, (int)(this.viewportHeight() * this.viewportHeight() / (this.viewportHeight() + this.maxScroll())));
   }

   private int thumbY() {
      return this.gridTop() + (this.maxScroll() == 0.0 ? 0 : (int)(this.scroll / this.maxScroll() * (this.viewportHeight() - this.thumbHeight())));
   }

   private void dragScroll(double y) {
      double travel = this.viewportHeight() - this.thumbHeight();
      this.scroll = travel <= 0.0 ? 0.0 : (y - this.gridTop() - this.thumbHeight() / 2.0) / travel * this.maxScroll();
      this.refresh();
   }

   private void dragPane(double y) {
      double max = this.paneMax(this.dragPane);
      int h = Math.max(18, (int)(this.viewportHeight() * this.viewportHeight() / (this.viewportHeight() + max)));
      double travel = this.viewportHeight() - h;
      double value = travel <= 0.0 ? 0.0 : (y - this.gridTop() - h / 2.0) / travel * max;
      if (this.dragPane == 0) {
         this.scroll = value;
      } else {
         this.backgroundScroll = value;
      }

      this.refresh();
   }

   private void drawPaneTrack(GuiGraphics g, int pane) {
      double max = this.paneMax(pane);
      if (!(max <= 0.0)) {
         int h = Math.max(18, (int)(this.viewportHeight() * this.viewportHeight() / (this.viewportHeight() + max)));
         double position = pane == 0 ? this.scroll : this.backgroundScroll;
         int y = this.gridTop() + (int)(position / max * (this.viewportHeight() - h));
         g.fill(
            this.paneTrack(pane),
            this.gridTop(),
            this.paneTrack(pane) + 6,
            this.gridTop() + this.viewportHeight(),
            DesignerTheme.vanilla() ? -7631989 : -15723495
         );
         DesignerTheme.scrollbar(g, this.paneTrack(pane), y, h, this.dragging && this.dragPane == pane);
      }
   }

   public boolean mouseClicked(double x, double y, int button) {
      if (this.closePrompt) {
         this.leaveButton.mouseClicked(x, y, button);
         this.returnButton.mouseClicked(x, y, button);
         return true;
      }

      if (this.tab == 0 && button == 0) {
         for (int pane = 0; pane < 2; pane++) {
            if (x >= this.paneTrack(pane)
               && x < this.paneTrack(pane) + 7
               && y >= this.clipTop()
               && y < this.gridTop() + this.viewportHeight()
               && this.paneMax(pane) > 0.0) {
               this.dragging = true;
               this.dragPane = pane;
               this.dragPane(y);
               return true;
            }
         }
      }

      if (this.tab != 0
         && button == 0
         && x >= this.trackX()
         && x < this.trackX() + 7
         && y >= this.clipTop()
         && y < this.gridTop() + this.viewportHeight()
         && this.maxScroll() > 0.0) {
         this.dragging = true;
         this.dragScroll(y);
         return true;
      } else {
         return super.mouseClicked(x, y, button);
      }
   }

   public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
      if (this.closePrompt) {
         return true;
      }

      if (this.dragging && button == 0) {
         if (this.tab == 0) {
            this.dragPane(y);
         } else {
            this.dragScroll(y);
         }

         return true;
      } else {
         return super.mouseDragged(x, y, button, dx, dy);
      }
   }

   public boolean mouseReleased(double x, double y, int button) {
      if (this.closePrompt) {
         return true;
      } else if (this.dragging && button == 0) {
         this.dragging = false;
         return true;
      } else {
         return super.mouseReleased(x, y, button);
      }
   }

   public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
      if (this.closePrompt) {
         return true;
      }

      if (this.tab == 0) {
         for (int pane = 0; pane < 2; pane++) {
            if (x >= this.paneX(pane) && x < this.paneTrack(pane) + 7 && y >= this.clipTop() && y < this.gridTop() + this.viewportHeight()) {
               if (pane == 0) {
                  this.scroll -= vertical * 24.0;
               } else {
                  this.backgroundScroll -= vertical * 24.0;
               }

               this.refresh();
               return true;
            }
         }
      }

      if (this.tab != 0 && x >= this.gridX() && x < this.trackX() + 7 && y >= this.clipTop() && y < this.gridTop() + this.viewportHeight()) {
         this.scroll -= vertical * 24.0;
         this.refresh();
         return true;
      } else {
         return super.mouseScrolled(x, y, horizontal, vertical);
      }
   }

   public boolean keyPressed(int key, int scan, int modifiers) {
      if (this.closePrompt) {
         if (key == 256 || key == 257 || key == 335) {
            this.returnToEditing();
         }

         return true;
      } else if (key == 256) {
         this.onClose();
         return true;
      } else {
         return this.search.visible && this.search.isFocused()
            ? this.search.keyPressed(key, scan, modifiers) || this.search.canConsumeInput()
            : super.keyPressed(key, scan, modifiers);
      }
   }

   protected void renderBg(GuiGraphics g, float delta, int mouseX, int mouseY) {
      panel(g, this.leftPos, this.topPos, this.mainWidth, this.imageHeight);
      if (this.tab == 0) {
         for (int pane = 0; pane < 2; pane++) {
            DesignerTheme.inset(g, this.paneX(pane) - 3, this.gridTop() - 3, this.paneTrack(pane) + 10 - this.paneX(pane), this.gridHeight() + 3);
         }
      } else {
         DesignerTheme.inset(g, this.gridX() - 3, this.gridTop() - 3, this.trackX() + 10 - this.gridX(), this.gridHeight() + 3);
      }

      panel(g, this.sideX() + 1, this.topPos, 110, 128);
      g.drawString(this.font, text("preview"), this.sideX() + 8, this.topPos + 8, DesignerTheme.label(), false);
      this.renderPreview(g);
      if (this.tab == 0) {
         this.drawPaneTrack(g, 0);
         this.drawPaneTrack(g, 1);
      }

      if (this.tab != 0 && this.maxScroll() > 0.0) {
         g.fill(this.trackX(), this.gridTop(), this.trackX() + 6, this.gridTop() + this.viewportHeight(), DesignerTheme.vanilla() ? -7631989 : -15723495);
         DesignerTheme.scrollbar(g, this.trackX(), this.thumbY(), this.thumbHeight(), this.dragging);
      }

      this.renderRequirements(g);
   }

   private void renderRequirements(GuiGraphics g) {
      List<VisualCost.Material> costs = this.costs();
      int columns = this.costColumns();
      int rows = (costs.size() + columns - 1) / columns;

      for (int i = 0; i < costs.size(); i++) {
         VisualCost.Material c = costs.get(i);
         int x = this.contentX() + i % columns * 34;
         int y = this.topPos + this.imageHeight - 10 - Math.max(1, rows) * 18 + i / columns * 18;
         g.drawString(
            this.font, c.amount() + "×", x, y + 4, DesignerTheme.required(((PlateEditorMenu)this.menu).count(c.item()) < c.amount() && !this.creative()), false
         );
         g.renderItem(new ItemStack(c.item()), x + 14, y);
      }
   }

   private void requirementTooltips(GuiGraphics g, int mouseX, int mouseY) {
      List<VisualCost.Material> costs = this.costs();
      int columns = this.costColumns();
      int rows = (costs.size() + columns - 1) / columns;

      for (int i = 0; i < costs.size(); i++) {
         int x = this.contentX() + i % columns * 34;
         int y = this.topPos + this.imageHeight - 10 - Math.max(1, rows) * 18 + i / columns * 18;
         if (mouseX >= x && mouseX < x + 32 && mouseY >= y && mouseY < y + 16) {
            VisualCost.Material c = costs.get(i);
            g.renderTooltip(
               this.font,
               List.of(
                  new ItemStack(c.item()).getHoverName(),
                  Component.translatable("screen.sign_plates.material_count", new Object[]{c.amount(), ((PlateEditorMenu)this.menu).count(c.item())})
               ),
               Optional.empty(),
               mouseX,
               mouseY
            );
         }
      }
   }

   private static void panel(GuiGraphics g, int x, int y, int w, int h) {
      DesignerTheme.panel(g, x, y, w, h);
   }

   private void renderPreview(GuiGraphics g) {
      ItemStack stack = PlateStyle.stack(this.draft());
      PoseStack pose = g.pose();
      g.flush();
      g.enableScissor(this.sideX() + 1, this.topPos + 24, this.sideX() + 112 - 1, this.topPos + 128 - 1);
      pose.pushPose();
      pose.translate(this.sideX() + 56.0, this.topPos + 24 + 52.0, 110.0);
      pose.scale(90.0F, -90.0F, 90.0F);
      if (this.angledPreview) {
         pose.mulPose(Axis.XP.rotationDegrees(30.0F));
         pose.mulPose(Axis.YP.rotationDegrees(-45.0F));
      }

      RenderSystem.setShaderLights(new Vector3f(-0.2F, 0.3F, 1.0F).normalize(), new Vector3f(0.4F, -0.2F, 1.0F).normalize());

      try {
         this.minecraft
            .getItemRenderer()
            .renderStatic(
               stack, ItemDisplayContext.GUI, 15728880, OverlayTexture.NO_OVERLAY, pose, this.minecraft.renderBuffers().bufferSource(), this.minecraft.level, 0
            );
         g.flush();
      } finally {
         pose.popPose();
         g.disableScissor();
         Lighting.setupFor3DItems();
      }
   }

   protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
      g.drawString(this.font, this.title, 12, 11, DesignerTheme.title(), false);
      if (this.tab == 0) {
         g.drawString(this.font, text("background_heading"), 12, 60, DesignerTheme.label(), false);
         g.drawString(this.font, text("frame_heading"), this.paneX(1) - this.leftPos, 60, DesignerTheme.label(), false);
      }

      if (this.tab == 2) {
         g.drawString(this.font, text("colour"), 12, 76, DesignerTheme.label(), false);
         g.drawString(this.font, text("emission"), 12, 29, DesignerTheme.label(), false);
         g.drawString(this.font, text("glow"), 12 + this.mainWidth / 2, 29, DesignerTheme.label(), false);
      }

      if (this.tab == 0) {
         if (this.filtered.isEmpty()) {
            this.emptyMessage(g, "empty_backgrounds", 0);
         }

         if (this.backgrounds.isEmpty()) {
            this.emptyMessage(g, "empty_frames", 1);
         }
      } else if (this.filtered.isEmpty()) {
         this.emptyMessage(g, "empty", -1);
      }
   }

   private void emptyMessage(GuiGraphics g, String key, int pane) {
      int x = pane < 0 ? this.gridX() - this.leftPos : this.paneX(pane) - this.leftPos;
      int width = pane < 0 ? this.trackX() - this.gridX() : this.paneTrack(pane) - this.paneX(pane);
      List<FormattedCharSequence> lines = this.font.split(text(key), Math.max(24, width - 8));
      int y = this.gridTop() - this.topPos + Math.max(0, (this.viewportHeight() - lines.size() * 9) / 2);

      for (FormattedCharSequence line : lines) {
         g.drawCenteredString(this.font, line, x + width / 2, y, -5197648);
         y += 9;
      }
   }

   public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
      this.renderBackground(g, mouseX, mouseY, delta);
      super.render(g, this.closePrompt ? -10000 : mouseX, this.closePrompt ? -10000 : mouseY, delta);
      if (this.closePrompt) {
         this.renderClosePrompt(g, mouseX, mouseY, delta);
      } else {
         this.renderTooltip(g, mouseX, mouseY);
         this.dyeTooltip(g, mouseX, mouseY);
         this.requirementTooltips(g, mouseX, mouseY);
      }
   }

   private void dyeTooltip(GuiGraphics g, int mouseX, int mouseY) {
      if (this.tab == 2 && this.overGrid(mouseX, mouseY)) {
         for (PlateEditorScreen.ChoiceButton cell : this.cells) {
            if (cell.visible && cell.choice > 0 && cell.isMouseOver(mouseX, mouseY)) {
               g.renderTooltip(this.font, new ItemStack(PlateStyle.dye(PlateTint.values()[cell.choice])), mouseX, mouseY);
               return;
            }
         }
      }
   }

   private void renderClosePrompt(GuiGraphics g, int mouseX, int mouseY, float delta) {
      int w = Math.min(300, this.imageWidth - 16);
      int x = this.leftPos + (this.imageWidth - w) / 2;
      int y = this.topPos + (this.imageHeight - 102) / 2;
      g.pose().pushPose();
      g.pose().translate(0.0F, 0.0F, 450.0F);
      g.fill(0, 0, this.width, this.height, -1342177280);
      panel(g, x, y, w, 102);
      g.drawString(this.font, text("unapplied_title"), x + 10, y + 10, DesignerTheme.vanilla() ? -12566464 : -11930, false);
      g.drawWordWrap(this.font, text("unapplied_message"), x + 10, y + 28, w - 20, DesignerTheme.label());
      this.leaveButton.render(g, mouseX, mouseY, delta);
      this.returnButton.render(g, mouseX, mouseY, delta);
      g.pose().popPose();
   }

   public boolean isPauseScreen() {
      return false;
   }

   private final class ChoiceButton extends Button {
      private int choice = -1;
      private String tooltipText = "";
      private final int pane;

      ChoiceButton(int pane) {
         super(0, 0, 22, 22, Component.empty(), b -> {}, DEFAULT_NARRATION);
         this.pane = pane;
      }

      protected boolean clicked(double x, double y) {
         return (PlateEditorScreen.this.tab == 0 ? PlateEditorScreen.this.overPane(x, y, this.pane) : PlateEditorScreen.this.overGrid(x, y))
            && super.clicked(x, y);
      }

      public void onPress() {
         if (this.choice >= 0) {
            if (PlateEditorScreen.this.tab == 1) {
               PlateEditorScreen.this.selected = this.choice;
               PlateEditorScreen.this.refresh();
            } else if (PlateEditorScreen.this.tab == 0) {
               if (this.pane == 0) {
                  PlateEditorScreen.this.draftBackground = this.choice;
               } else {
                  PlateEditorScreen.this.draftFrame = this.choice;
               }

               PlateEditorScreen.this.refresh();
            } else {
               PlateEditorScreen.this.draftTint = PlateTint.values()[this.choice];
               PlateEditorScreen.this.refresh();
            }
         }
      }

      protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float delta) {
         if (this.choice >= 0) {
            if (PlateEditorScreen.this.tab == 0
               ? !PlateEditorScreen.this.overPane(mouseX, mouseY, this.pane)
               : !PlateEditorScreen.this.overGrid(mouseX, mouseY)) {
               this.isHovered = false;
            }

            boolean current = PlateEditorScreen.this.tab == 0
               ? this.choice == (this.pane == 0 ? PlateEditorScreen.this.draftBackground : PlateEditorScreen.this.draftFrame)
               : (PlateEditorScreen.this.tab == 1 ? this.choice == PlateEditorScreen.this.selected : this.choice == PlateEditorScreen.this.draftTint.ordinal());
            boolean original = PlateEditorScreen.this.tab == 1 && this.choice == ((PlateEditorMenu)PlateEditorScreen.this.menu).initialSymbol();
            g.enableScissor(
               PlateEditorScreen.this.tab == 0 ? PlateEditorScreen.this.paneX(this.pane) : PlateEditorScreen.this.gridX(),
               PlateEditorScreen.this.clipTop(),
               PlateEditorScreen.this.tab == 0 ? PlateEditorScreen.this.paneTrack(this.pane) : PlateEditorScreen.this.trackX(),
               PlateEditorScreen.this.gridTop() + PlateEditorScreen.this.viewportHeight()
            );
            DesignerTheme.slot(g, this.getX(), this.getY(), this.width, this.height, this.isHoveredOrFocused(), current, original);
            if (PlateEditorScreen.this.tab == 2) {
               PlateTint tint = PlateTint.values()[this.choice];
               if (tint == PlateTint.NONE) {
                  this.checkerboard(g);
               } else {
                  g.fill(this.getX() + 3, this.getY() + 3, this.getX() + 19, this.getY() + 19, 0xFF000000 | tint.getTintColor());
                  g.renderItem(new ItemStack(PlateStyle.dye(tint)), this.getX() + 3, this.getY() + 2);
                  g.pose().pushPose();
                  g.pose().translate(this.getX() + 21, this.getY() + 15, 210.0F);
                  g.pose().scale(0.65F, 0.65F, 1.0F);
                  String count = Integer.toString(((PlateEditorMenu)PlateEditorScreen.this.menu).dyeCount(tint));
                  g.drawString(
                     PlateEditorScreen.this.font,
                     count,
                     -PlateEditorScreen.this.font.width(count),
                     0,
                     ((PlateEditorMenu)PlateEditorScreen.this.menu).dyeCount(tint) == 0 ? -38808 : -1,
                     true
                  );
                  g.pose().popPose();
               }
            } else if (PlateEditorScreen.this.tab == 0 && this.choice == 0) {
               this.checkerboard(g);
            } else {
               g.renderItem(
                  PlateEditorScreen.this.tab == 0
                     ? PlateEditorScreen.this.layer(this.choice, this.pane)
                     : PlateEditorScreen.this.plate(this.choice, PlateEditorScreen.this.draftFrame),
                  this.getX() + 3,
                  this.getY() + 3
               );
            }

            g.disableScissor();
         }
      }

      private void checkerboard(GuiGraphics g) {
         for (int y = 0; y < 4; y++) {
            for (int x = 0; x < 4; x++) {
               g.fill(
                  this.getX() + 3 + x * 4,
                  this.getY() + 3 + y * 4,
                  this.getX() + 7 + x * 4,
                  this.getY() + 7 + y * 4,
                  (x + y) % 2 == 0 ? (DesignerTheme.vanilla() ? -4934476 : -6773842) : (DesignerTheme.vanilla() ? -7829368 : -11378578)
               );
            }
         }
      }
   }

   private final class PreviewRotateButton extends Button {
      private static final ResourceLocation ICON = ResourceLocation.fromNamespaceAndPath("sign_plates", "textures/block/symbols/recycle.png");

      PreviewRotateButton(int x, int y) {
         super(x, y, 18, 18, PlateEditorScreen.text("rotate_preview"), b -> {}, DEFAULT_NARRATION);
         this.updateTip();
      }

      private void updateTip() {
         this.setTooltip(Tooltip.create(PlateEditorScreen.text(PlateEditorScreen.this.angledPreview ? "preview_front" : "preview_angled")));
      }

      public void onPress() {
         PlateEditorScreen.this.angledPreview = !PlateEditorScreen.this.angledPreview;
         this.updateTip();
      }

      protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float delta) {
         g.flush();
         float tint = DesignerTheme.vanilla() ? (this.isHoveredOrFocused() ? 0.1F : 0.25F) : 1.0F;
         RenderSystem.setShaderColor(tint, tint, tint, 1.0F);
         g.blit(ICON, this.getX() + 3, this.getY() + 3, 0.0F, 0.0F, 12, 12, 12, 12);
         g.flush();
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
      }
   }

   private final class VisualApplyButton extends Button {
      VisualApplyButton(int x, int y) {
         super(x, y, 72, 20, PlateEditorScreen.text("apply"), b -> PlateEditorScreen.this.applyVisuals(), DEFAULT_NARRATION);
      }

      public void playDownSound(SoundManager sounds) {
      }
   }
}

package top.cnpcplus.drop.fx.client;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import noppes.npcs.client.gui.util.GuiTooltipUtils;
import noppes.npcs.shared.client.gui.components.GuiBasic;
import noppes.npcs.shared.client.gui.components.GuiTextFieldNop;
import noppes.npcs.shared.client.gui.listeners.ITextfieldListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import top.cnpcplus.drop.fx.DropFxCaps;
import top.cnpcplus.drop.fx.DropFxConfig;
import top.cnpcplus.drop.fx.ShapePreset;
import top.cnpcplus.drop.fx.ShapeType;
import top.cnpcplus.drop.fx.runtime.DropFxSampler;
import top.cnpcplus.drop.fx.runtime.FxComputePool;

public class SubGuiDropFx extends GuiBasic implements ITextfieldListener {
   private static final int FIELD_RADIUS = 100;
   private static final int FIELD_ROTSPD = 101;
   private static final int FIELD_ROT = 102;
   private static final int FIELD_INSET_AMT = 103;
   private static final int FIELD_DURATION = 104;
   private static final int FIELD_DENSITY = 105;
   private static final int FIELD_OX = 106;
   private static final int FIELD_OY = 107;
   private static final int FIELD_OZ = 108;
   private static final int FIELD_ROTSPDX = 109;
   private static final int FIELD_ROTX = 110;
   private static final int FIELD_ROTSPDZ = 111;
   private static final int FIELD_ROTZ = 112;
   private static final int BG_FILL = -3750202;
   private static final int BG_LIGHT = -1;
   private static final int BG_DARK = -11184811;
   private static final int LIST_DARK = Integer.MIN_VALUE;
   private static final int PARAM_ROW = 18;
   private static final int PARAM_ROWS = 14;
   private static final String[] TIP_ROW_KEYS = new String[]{
      "cnpcplus.dropfx.tip.radius",
      "cnpcplus.dropfx.tip.rotspeed",
      "cnpcplus.dropfx.tip.rotation",
      "cnpcplus.dropfx.tip.rotspeedx",
      "cnpcplus.dropfx.tip.rotationx",
      "cnpcplus.dropfx.tip.rotspeedz",
      "cnpcplus.dropfx.tip.rotationz",
      "cnpcplus.dropfx.tip.insetamt",
      "cnpcplus.dropfx.tip.duration",
      "cnpcplus.dropfx.tip.density",
      "cnpcplus.dropfx.tip.ox",
      "cnpcplus.dropfx.tip.oy",
      "cnpcplus.dropfx.tip.oz",
      "cnpcplus.dropfx.tip.shape"
   };
   private static final double[][][] SHAPE_PREVIEW;
   private static final Logger LOGGER;
   private final Consumer<List<DropFxConfig>> sink;
   private final Consumer<Boolean> followSink;
   private boolean followProjectile;
   private final List<DropFxConfig> editCopy = new ArrayList<>();
   private final List<String> particleIds = new ArrayList<>();
   private String selectedParticleId = null;
   private int selectedShapeIndex = -1;
   private boolean cancelled = false;
   private SubGuiDropFx.ParticleList particleList;
   private SubGuiDropFx.ShapeGallery shapeGallery;
   private SubGuiDropFx.ParamList paramList;
   private Button insetButton;
   private Button prevShapeBtn;
   private Button nextShapeBtn;

   public SubGuiDropFx(Consumer<List<DropFxConfig>> sink, List<DropFxConfig> currentFxs) {
      this(sink, currentFxs, false, null);
   }

   public SubGuiDropFx(Consumer<List<DropFxConfig>> sink, List<DropFxConfig> currentFxs, boolean followProjectile, Consumer<Boolean> followSink) {
      this.sink = sink;
      this.followSink = followSink;
      this.followProjectile = followProjectile;

      for (DropFxConfig c : currentFxs) {
         this.editCopy.add(c.copy());
      }

      DropFxCaps.sanitize(this.editCopy, "特效编辑器打开");
      this.imageWidth = 400;
      this.imageHeight = 256;
      this.drawDefaultBackground = false;
      this.closeOnEsc = true;
      List<String> ids = new ArrayList<>();

      for (ResourceLocation id : BuiltInRegistries.PARTICLE_TYPE.keySet()) {
         ids.add(id.toString());
      }

      ids.sort(Comparator.naturalOrder());
      this.particleIds.addAll(ids);
   }

   public void init() {
      super.init();
      this.guiTop += 8;
      int gl = this.guiLeft;
      int gt = this.guiTop;
      if (this.particleList == null) {
         this.particleList = new SubGuiDropFx.ParticleList();
      }

      this.particleList.place(gl + 6, gt + 18);
      this.addRenderableWidget(this.particleList);
      if (this.shapeGallery == null) {
         this.shapeGallery = new SubGuiDropFx.ShapeGallery();
      }

      this.shapeGallery.place(gl + 206, gt + 16);
      this.addRenderableWidget(this.shapeGallery);
      if (this.paramList == null) {
         this.paramList = new SubGuiDropFx.ParamList();
      }

      this.paramList.place(gl + 206, gt + 120);
      this.addRenderableWidget(this.paramList);
      this.addTextField(this.field(100, 0, 0, 70));
      this.addTextField(this.field(101, 0, 0, 70));
      this.addTextField(this.field(102, 0, 0, 70));
      this.addTextField(this.field(109, 0, 0, 70));
      this.addTextField(this.field(110, 0, 0, 70));
      this.addTextField(this.field(111, 0, 0, 70));
      this.addTextField(this.field(112, 0, 0, 70));
      this.addTextField(this.field(103, 0, 0, 70));
      this.addTextField(this.field(104, 0, 0, 70));
      this.addTextField(this.field(105, 0, 0, 70));
      this.addTextField(this.field(106, 0, 0, 70));
      this.addTextField(this.field(107, 0, 0, 70));
      this.addTextField(this.field(108, 0, 0, 70));
      this.insetButton = Button.builder(Component.translatable(this.currentInsetLabelKey()), b -> {
         ShapePreset s = this.currentShape();
         if (s != null) {
            s.inset = !s.inset;
            b.setMessage(Component.translatable(this.currentInsetLabelKey()));
            this.prefetchCurrent();
         }
      }).bounds(0, 0, 54, 18).build();
      this.addRenderableWidget(this.insetButton);
      this.prevShapeBtn = Button.builder(Component.literal("<"), b -> this.cycleShape(-1)).bounds(0, 0, 12, 18).build();
      this.nextShapeBtn = Button.builder(Component.literal(">"), b -> this.cycleShape(1)).bounds(0, 0, 12, 18).build();
      this.addRenderableWidget(this.prevShapeBtn);
      this.addRenderableWidget(this.nextShapeBtn);
      this.addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> this.close()).bounds(gl + 206, gt + 218, 40, 20).build());
      this.addRenderableWidget(Button.builder(Component.translatable("gui.cancel"), b -> {
         this.cancelled = true;
         this.close();
      }).bounds(gl + 250, gt + 218, 40, 20).build());
      this.addRenderableWidget(
         Button.builder(Component.translatable("cnpcplus.dropfx.delshape"), b -> this.deleteShape()).bounds(gl + 294, gt + 218, 48, 20).build()
      );
      this.addRenderableWidget(
         Button.builder(Component.translatable("cnpcplus.dropfx.delparticle"), b -> this.deleteParticle()).bounds(gl + 346, gt + 218, 52, 20).build()
      );
      if (this.followSink != null) {
         this.addRenderableWidget(Button.builder(this.followLabel(), b -> {
            this.followProjectile = !this.followProjectile;
            b.setMessage(this.followLabel());
         }).bounds(gl + 6, gt + 218, 192, 20).build());
      }

      this.refreshFieldsFromShape();
      this.updateFieldEnabled();
      this.rebuildLists();
      this.syncParamWidgets();
   }

   private Component followLabel() {
      return Component.translatable("cnpcplus.projectile.fxFollow", new Object[]{Component.translatable(this.followProjectile ? "gui.yes" : "gui.no")});
   }

   private GuiTextFieldNop field(int id, int x, int y, int width) {
      GuiTextFieldNop box = new GuiTextFieldNop(id, this, x, y, width, 16, "");
      box.floatsOnly = true;
      box.setMinMaxDefault(-100.0F, 100.0F, 0.0F);
      if (id == 104) {
         box.setMinMaxDefault(1.0F, 1200.0F, 20.0F);
      } else if (id == 105) {
         box.setMinMaxDefault(0.01F, 100.0F, 1.0F);
      } else if (id == 102 || id == 110 || id == 112) {
         box.setMinMaxDefault(-360.0F, 360.0F, 0.0F);
      }

      return box;
   }

   private void syncParamWidgets() {
      if (this.paramList != null) {
         double sc = this.paramList.getScrollAmount();
         int base = this.paramList.top() + 4;
         int top = this.paramList.top();
         int bot = this.paramList.bottom();
         int lx = this.paramList.left();
         this.placeXY(100, lx + 100, base + 0 + 1, sc, top, bot);
         this.placeXY(101, lx + 100, base + 18 + 1, sc, top, bot);
         this.placeXY(102, lx + 100, base + 36 + 1, sc, top, bot);
         this.placeXY(109, lx + 100, base + 54 + 1, sc, top, bot);
         this.placeXY(110, lx + 100, base + 72 + 1, sc, top, bot);
         this.placeXY(111, lx + 100, base + 90 + 1, sc, top, bot);
         this.placeXY(112, lx + 100, base + 108 + 1, sc, top, bot);
         this.placeXY(103, lx + 100, base + 126 + 1, sc, top, bot);
         this.placeXY(104, lx + 100, base + 144 + 1, sc, top, bot);
         this.placeXY(105, lx + 100, base + 162 + 1, sc, top, bot);
         this.placeXY(106, lx + 100, base + 180 + 1, sc, top, bot);
         this.placeXY(107, lx + 100, base + 198 + 1, sc, top, bot);
         this.placeXY(108, lx + 100, base + 216 + 1, sc, top, bot);
         int y9 = base + 234 + 1 - (int)sc;
         boolean vis9 = y9 >= top && y9 + 18 <= bot;
         if (this.prevShapeBtn != null) {
            this.prevShapeBtn.setX(lx + 118);
            this.prevShapeBtn.setY(y9);
            this.prevShapeBtn.visible = vis9;
         }

         if (this.nextShapeBtn != null) {
            this.nextShapeBtn.setX(lx + 132);
            this.nextShapeBtn.setY(y9);
            this.nextShapeBtn.visible = vis9;
         }

         if (this.insetButton != null) {
            this.insetButton.setX(lx + 150);
            this.insetButton.setY(y9);
            this.insetButton.visible = vis9;
         }
      }
   }

   private void placeXY(int fieldId, int x, int yUnscrolled, double sc, int top, int bot) {
      GuiTextFieldNop b = this.getTextField(fieldId);
      if (b != null) {
         int y = yUnscrolled - (int)sc;
         b.setX(x);
         b.setY(y);
         b.enabled = y >= top && y + 16 <= bot && this.currentShape() != null;
      }
   }

   private DropFxConfig currentConfig() {
      for (DropFxConfig c : this.editCopy) {
         if (c.particleId.equals(this.selectedParticleId)) {
            return c;
         }
      }

      return null;
   }

   private ShapePreset currentShape() {
      DropFxConfig c = this.currentConfig();
      return c != null && this.selectedShapeIndex >= 0 && this.selectedShapeIndex < c.shapes.size() ? c.shapes.get(this.selectedShapeIndex) : null;
   }

   private boolean particleConfigured(String id) {
      for (DropFxConfig c : this.editCopy) {
         if (c.particleId.equals(id) && !c.shapes.isEmpty()) {
            return true;
         }
      }

      return false;
   }

   private void selectParticle(String id) {
      this.selectedParticleId = id;
      this.selectedShapeIndex = -1;
      this.refreshFieldsFromShape();
      this.updateFieldEnabled();
      this.rebuildLists();
   }

   private void selectShape(int index) {
      this.selectedShapeIndex = index;
      this.refreshFieldsFromShape();
      this.updateFieldEnabled();
      this.rebuildLists();
      this.prefetchCurrent();
   }

   private void addShape() {
      this.addShape(ShapeType.CIRCLE);
   }

   private void addShape(ShapeType type) {
      DropFxConfig c = this.currentConfig();
      if (c == null) {
         if (this.selectedParticleId == null) {
            return;
         }

         c = new DropFxConfig(this.selectedParticleId);
         this.editCopy.add(c);
      }

      if (c.shapes.size() < 32) {
         ShapePreset p = new ShapePreset();
         p.type = type;
         c.shapes.add(p);
         this.selectShape(c.shapes.size() - 1);
      }
   }

   private void cycleShape(int dir) {
      DropFxConfig c = this.currentConfig();
      if (c != null && !c.shapes.isEmpty()) {
         int n = c.shapes.size();
         int idx = (this.selectedShapeIndex % n + dir + n) % n;
         this.selectShape(idx);
      }
   }

   private void deleteShape() {
      DropFxConfig c = this.currentConfig();
      if (c != null && this.selectedShapeIndex >= 0 && this.selectedShapeIndex < c.shapes.size()) {
         c.shapes.remove(this.selectedShapeIndex);
         if (c.shapes.isEmpty()) {
            this.editCopy.remove(c);
         }

         this.selectedShapeIndex = -1;
         this.refreshFieldsFromShape();
         this.updateFieldEnabled();
         this.rebuildLists();
      }
   }

   private void deleteParticle() {
      if (this.selectedParticleId != null) {
         this.editCopy.removeIf(c -> c.particleId.equals(this.selectedParticleId));
         this.selectedParticleId = null;
         this.selectedShapeIndex = -1;
         this.refreshFieldsFromShape();
         this.updateFieldEnabled();
         this.rebuildLists();
      }
   }

   private void applyField(int id, String text) {
      ShapePreset s = this.currentShape();
      if (s != null) {
         double v;
         try {
            v = Double.parseDouble(text.trim());
         } catch (NumberFormatException ex) {
            return;
         }

         switch (id) {
            case 100:
               s.radius = clamp(v, -100.0, 100.0);
               break;
            case 101:
               s.rotSpeed = clamp(v, -100.0, 100.0);
               break;
            case 102:
               s.rotation = clamp(v, -360.0, 360.0);
               break;
            case 103:
               s.insetAmount = clamp(v, -100.0, 100.0);
               break;
            case 104:
               s.durationTicks = (int)clamp(Math.round(v), 1.0, 1200.0);
               break;
            case 105:
               s.density = clamp(v, 0.01, 100.0);
               break;
            case 106:
               s.offsetX = clamp(v, -100.0, 100.0);
               break;
            case 107:
               s.offsetY = clamp(v, -100.0, 100.0);
               break;
            case 108:
               s.offsetZ = clamp(v, -100.0, 100.0);
               break;
            case 109:
               s.rotSpeedX = clamp(v, -100.0, 100.0);
               break;
            case 110:
               s.rotationX = clamp(v, -360.0, 360.0);
               break;
            case 111:
               s.rotSpeedZ = clamp(v, -100.0, 100.0);
               break;
            case 112:
               s.rotationZ = clamp(v, -360.0, 360.0);
         }

         this.prefetchCurrent();
      }
   }

   private void prefetchCurrent() {
      ShapePreset s = this.currentShape();
      if (s != null) {
         ShapePreset snapshot = s.copy();
         FxComputePool.submit(() -> DropFxSampler.prefetch(snapshot));
      }
   }

   private void refreshFieldsFromShape() {
      ShapePreset s = this.currentShape();
      this.set(100, s == null ? "" : fmt(s.radius));
      this.set(101, s == null ? "" : fmt(s.rotSpeed));
      this.set(102, s == null ? "" : fmt(s.rotation));
      this.set(109, s == null ? "" : fmt(s.rotSpeedX));
      this.set(110, s == null ? "" : fmt(s.rotationX));
      this.set(111, s == null ? "" : fmt(s.rotSpeedZ));
      this.set(112, s == null ? "" : fmt(s.rotationZ));
      this.set(103, s == null ? "" : fmt(s.insetAmount));
      this.set(104, s == null ? "" : String.valueOf(s.durationTicks));
      this.set(105, s == null ? "" : fmt(s.density));
      this.set(106, s == null ? "" : fmt(s.offsetX));
      this.set(107, s == null ? "" : fmt(s.offsetY));
      this.set(108, s == null ? "" : fmt(s.offsetZ));
   }

   private void set(int id, String v) {
      GuiTextFieldNop b = this.getTextField(id);
      if (b != null) {
         b.setValue(v);
      }
   }

   private void updateFieldEnabled() {
      boolean on = this.currentShape() != null;

      for (int id : new int[]{100, 101, 102, 109, 110, 111, 112, 103, 104, 105, 106, 107, 108}) {
         GuiTextFieldNop b = this.getTextField(id);
         if (b != null) {
            b.enabled = on;
         }
      }
   }

   public void unFocused(GuiTextFieldNop textfield) {
      if (textfield != null) {
         this.applyField(textfield.id, textfield.getValue());
      }
   }

   private String currentInsetLabelKey() {
      ShapePreset s = this.currentShape();
      return s != null && s.inset ? "cnpcplus.dropfx.inset" : "cnpcplus.dropfx.outset";
   }

   private static double clamp(double v, double min, double max) {
      return Math.max(min, Math.min(max, v));
   }

   private static String fmt(double v) {
      return v == Math.rint(v) && !Double.isInfinite(v) ? String.valueOf((long)v) : String.format(Locale.ROOT, "%.2f", v);
   }

   public void save() {
      if (!this.cancelled && this.sink != null) {
         List<DropFxConfig> result = new ArrayList<>();

         for (DropFxConfig c : this.editCopy) {
            if (!c.shapes.isEmpty()) {
               result.add(c.copy());
            }
         }

         this.sink.accept(result);
         if (this.followSink != null) {
            this.followSink.accept(this.followProjectile);
         }
      } else {
         if (this.cancelled) {
            LOGGER.debug("[drop-fx] 子界面关闭 cancelled=true——本次编辑丢弃（未写回父内存）");
         }
      }
   }

   public void render(GuiGraphics g, int mx, int my, float pt) {
      int gl = this.guiLeft;
      int gt = this.guiTop;
      this.panel(g, gl + 2, gt + 2, 196, 204);
      if (this.followSink != null) {
         this.panel(g, gl + 2, gt + 212, 196, 36);
      }

      this.panel(g, gl + 202, gt + 2, 196, 100);
      this.panel(g, gl + 202, gt + 106, 196, 142);
      this.darken(g, this.particleList.left(), this.particleList.top(), this.particleList.right(), this.particleList.bottom());
      this.darken(
         g,
         this.shapeGallery.getX(),
         this.shapeGallery.getY(),
         this.shapeGallery.getX() + this.shapeGallery.getWidth(),
         this.shapeGallery.getY() + this.shapeGallery.getHeight()
      );
      this.darken(g, this.paramList.left(), this.paramList.top(), this.paramList.right(), this.paramList.bottom());
      this.syncParamWidgets();
      super.render(g, mx, my, pt);
      Font f = Minecraft.getInstance().font;
      g.drawString(f, Component.translatable("cnpcplus.dropfx.title"), gl + 6, gt + 6, 4210752, false);
      g.drawString(f, Component.translatable("cnpcplus.dropfx.shapes"), gl + 206, gt + 6, 4210752, false);
      g.drawString(f, Component.translatable("cnpcplus.dropfx.params"), gl + 206, gt + 110, 4210752, false);
      DropFxConfig cfg = this.currentConfig();
      String who = cfg != null ? cfg.particleId : (this.selectedParticleId != null ? this.selectedParticleId : "-");
      g.drawString(f, who, gl + 6, gt + 194, 4210752, false);
      this.renderParamTooltip(g, mx, my);
   }

   private void renderParamTooltip(GuiGraphics g, int mx, int my) {
      if (this.paramList != null) {
         int left = this.paramList.left();
         int right = this.paramList.right();
         int top = this.paramList.top();
         int bot = this.paramList.bottom();
         if (mx >= left && mx < right && my >= top && my < bot) {
            int row = (int)((my - (top + 4) + this.paramList.getScrollAmount()) / 18.0);
            if (row >= 0 && row < 14) {
               GuiTooltipUtils.renderTooltip(g, Minecraft.getInstance().font, Component.translatable(TIP_ROW_KEYS[row]), mx, my);
            }
         }
      }
   }

   private void panel(GuiGraphics g, int x, int y, int w, int h) {
      g.fill(x - 4, y - 4, x + w + 4, y + h + 4, -16777216);
      g.fill(x, y, x + w, y + h, -3750202);
      g.fill(x - 3, y - 3, x + w + 3, y - 1, -1);
      g.fill(x - 3, y - 3, x - 1, y + h + 3, -1);
      g.fill(x - 1, y + h + 1, x + w + 3, y + h + 3, -11184811);
      g.fill(x + w + 1, y - 3, x + w + 3, y + h + 3, -11184811);
   }

   private void darken(GuiGraphics g, int x0, int y0, int x1, int y1) {
      g.fill(x0, y0, x1, y1, Integer.MIN_VALUE);
   }

   private static boolean isClosedShape(ShapeType t) {
      return switch (t) {
         case CIRCLE, SQUARE, TRIANGLE, PENTAGON, HEXAGON, PENTA_STAR, HEX_STAR, DIAMOND, RECT_FRAME, ELLIPSE, HEART, RING_DOTS, DIAMOND_STAR -> true;
         default -> false;
      };
   }

   private void rebuildLists() {
      this.particleList.rebuild();
      if (this.paramList != null) {
         this.paramList.rebuild();
      }
   }

   static {
      ShapeType[] all = ShapeType.values();
      SHAPE_PREVIEW = new double[all.length][][];

      for (int i = 0; i < all.length; i++) {
         List<double[]> out = new ArrayList<>();
         all[i].sample(24, RandomSource.create(0L), out);
         SHAPE_PREVIEW[i] = out.toArray(new double[0][]);
      }

      LOGGER = LoggerFactory.getLogger("cnpcplus");
   }

   private final class ParamList extends ObjectSelectionList<SubGuiDropFx.ParamList.Entry> {
      ParamList() {
         super(Minecraft.getInstance(), 192, 92, 0, 18);
      }

      void place(int x, int y) {
         this.setPosition(x, y);
      }

      protected void renderListBackground(GuiGraphics g) {
      }

      protected void renderListSeparators(GuiGraphics g) {
      }

      protected void renderSelection(GuiGraphics g, int top, int width, int height, int outer, int inner) {
      }

      protected int getScrollbarPosition() {
         return this.getRight() - 6;
      }

      int left() {
         return this.getX();
      }

      int top() {
         return this.getY();
      }

      int right() {
         return this.getRight();
      }

      int bottom() {
         return this.getBottom();
      }

      public int getRowWidth() {
         return this.width;
      }

      void rebuild() {
         this.clearEntries();

         for (int i = 0; i < 14; i++) {
            this.addEntry(new SubGuiDropFx.ParamList.Entry(i));
         }
      }

      final class Entry extends net.minecraft.client.gui.components.ObjectSelectionList.Entry<SubGuiDropFx.ParamList.Entry> {
         final int row;

         Entry(int row) {
            this.row = row;
         }

         public Component getNarration() {
            return Component.literal("");
         }

         public void render(GuiGraphics g, int index, int top, int left, int width, int height, int mx, int my, boolean hovering, float pt) {
            Font font = Minecraft.getInstance().font;
            int c = 14737632;
            int ly = top + (height - 8) / 2;
            switch (this.row) {
               case 0:
                  g.drawString(font, Component.translatable("cnpcplus.dropfx.radius"), left + 2, ly, c, false);
                  break;
               case 1:
                  g.drawString(font, Component.translatable("cnpcplus.dropfx.rotspeed"), left + 2, ly, c, false);
                  break;
               case 2:
                  g.drawString(font, Component.translatable("cnpcplus.dropfx.rotation"), left + 2, ly, c, false);
                  break;
               case 3:
                  g.drawString(font, Component.translatable("cnpcplus.dropfx.rotspeedx"), left + 2, ly, c, false);
                  break;
               case 4:
                  g.drawString(font, Component.translatable("cnpcplus.dropfx.rotationx"), left + 2, ly, c, false);
                  break;
               case 5:
                  g.drawString(font, Component.translatable("cnpcplus.dropfx.rotspeedz"), left + 2, ly, c, false);
                  break;
               case 6:
                  g.drawString(font, Component.translatable("cnpcplus.dropfx.rotationz"), left + 2, ly, c, false);
                  break;
               case 7:
                  g.drawString(font, Component.translatable("cnpcplus.dropfx.insetamt"), left + 2, ly, c, false);
                  break;
               case 8:
                  g.drawString(font, Component.translatable("cnpcplus.dropfx.duration"), left + 2, ly, c, false);
                  break;
               case 9:
                  g.drawString(font, Component.translatable("cnpcplus.dropfx.density"), left + 2, ly, c, false);
                  break;
               case 10:
                  g.drawString(font, Component.translatable("cnpcplus.dropfx.ox"), left + 2, ly, c, false);
                  break;
               case 11:
                  g.drawString(font, Component.translatable("cnpcplus.dropfx.oy"), left + 2, ly, c, false);
                  break;
               case 12:
                  g.drawString(font, Component.translatable("cnpcplus.dropfx.oz"), left + 2, ly, c, false);
                  break;
               default:
                  ShapePreset s = SubGuiDropFx.this.currentShape();
                  DropFxConfig cfg = SubGuiDropFx.this.currentConfig();
                  int n = cfg == null ? 0 : cfg.shapes.size();
                  String t = (s == null ? "-" : s.type.name()) + " " + (n == 0 ? 0 : SubGuiDropFx.this.selectedShapeIndex + 1) + "/" + n;
                  g.drawString(font, t, left + 2, ly, c, false);
            }
         }
      }
   }

   private final class ParticleList extends ObjectSelectionList<SubGuiDropFx.ParticleList.Entry> {
      ParticleList() {
         super(Minecraft.getInstance(), 192, 172, 0, 18);
      }

      void place(int x, int y) {
         this.setPosition(x, y);
      }

      protected void renderListBackground(GuiGraphics g) {
      }

      protected void renderListSeparators(GuiGraphics g) {
      }

      protected void renderSelection(GuiGraphics g, int top, int width, int height, int outer, int inner) {
      }

      protected int getScrollbarPosition() {
         return this.getRight() - 6;
      }

      int left() {
         return this.getX();
      }

      int top() {
         return this.getY();
      }

      int right() {
         return this.getRight();
      }

      int bottom() {
         return this.getBottom();
      }

      public int getRowWidth() {
         return this.width - 12;
      }

      void rebuild() {
         this.clearEntries();

         for (String id : SubGuiDropFx.this.particleIds) {
            this.addEntry(new SubGuiDropFx.ParticleList.Entry(id));
         }
      }

      final class Entry extends net.minecraft.client.gui.components.ObjectSelectionList.Entry<SubGuiDropFx.ParticleList.Entry> {
         final String id;
         final boolean usable;
         final boolean configured;
         final boolean selected;

         Entry(String id) {
            this.id = id;
            ParticleType<?> t = (ParticleType<?>)BuiltInRegistries.PARTICLE_TYPE.get(ResourceLocation.parse(id));
            this.usable = t instanceof ParticleOptions;
            this.configured = SubGuiDropFx.this.particleConfigured(id);
            this.selected = id.equals(SubGuiDropFx.this.selectedParticleId);
         }

         public Component getNarration() {
            return Component.literal(this.id);
         }

         public void render(GuiGraphics g, int index, int top, int left, int width, int height, int mx, int my, boolean hovering, float pt) {
            Font font = Minecraft.getInstance().font;
            int textColor = this.usable ? (this.selected ? 5636095 : 14737632) : 8421504;
            int ix = left + 2;
            int iy = top + (height - 8) / 2;
            ParticleIconLookup.Icon icon = ParticleIconLookup.of(this.id);
            if (icon != null) {
               g.blit(icon.texture(), ix, iy, 8, 8, 0.0F, 0.0F, icon.srcW(), icon.srcH(), icon.texW(), icon.texH());
            } else if (!DynamicParticleIcon.tryBlit(g, ix, iy, this.id)) {
               g.drawString(font, "?", left + 4, iy, 16777045, false);
            }

            String text = this.id;
            int maxChars = (width - 16) / 5;
            if (text.length() > maxChars) {
               text = text.substring(0, Math.max(1, maxChars)) + "…";
            }

            g.drawString(font, text, left + 14, iy, textColor, false);
            int border = this.configured ? -22016 : (this.selected ? -16733526 : 0);
            if (border != 0) {
               g.fill(left, top, left + width, top + 1, border);
               g.fill(left, top + height - 1, left + width, top + height, border);
               g.fill(left, top, left + 1, top + height, border);
               g.fill(left + width - 1, top, left + width, top + height, border);
            }
         }

         public boolean mouseClicked(double x, double y, int button) {
            if (this.usable) {
               SubGuiDropFx.this.selectParticle(this.id);
               return true;
            } else {
               return false;
            }
         }
      }
   }

   private final class ShapeGallery extends AbstractWidget {
      private static final int CELL = 32;
      private static final int GAP = 1;
      private static final int COL_W = 33;
      private static final int ROWS = 2;
      private static final int BAR_H = 6;
      private final int viewW = 192;
      private final int viewH = 65;
      private double scrollX;
      private int dragThumbX = -1;

      ShapeGallery() {
         super(0, 0, 192, 72, Component.empty());
      }

      public void updateWidgetNarration(NarrationElementOutput out) {
      }

      void place(int x, int y) {
         this.setX(x);
         this.setY(y);
      }

      private int cols() {
         return (SubGuiDropFx.SHAPE_PREVIEW.length + 2 - 1) / 2;
      }

      private int contentW() {
         return this.cols() * 33;
      }

      private int maxScroll() {
         return Math.max(0, this.contentW() - 192);
      }

      private void clampScroll() {
         this.scrollX = Math.max(0.0, Math.min(this.scrollX, this.maxScroll()));
      }

      private int thumbW() {
         return Math.max(20, 36864 / Math.max(1, this.contentW()));
      }

      private int thumbX() {
         int t = this.maxScroll();
         return t <= 0 ? 0 : (int)((192 - this.thumbW()) * this.scrollX / t);
      }

      public boolean mouseScrolled(double mx, double my, double scrollX, double delta) {
         if (this.active && this.visible) {
            this.scrollX -= delta * 33.0;
            this.clampScroll();
            return true;
         } else {
            return false;
         }
      }

      public boolean mouseClicked(double mx, double my, int button) {
         if (this.active && this.visible && button == 0) {
            int sx = this.getX();
            int sy = this.getY();
            int barY = sy + 65 + 1;
            if (my >= barY && my < barY + 6 && this.maxScroll() > 0) {
               this.dragThumbX = this.thumbX();
               if (mx >= sx + this.dragThumbX && mx < sx + this.dragThumbX + this.thumbW()) {
                  return true;
               }

               this.scrollX = this.scrollX + (mx < sx + this.dragThumbX ? -192 : 192);
               this.clampScroll();
               return true;
            } else if (!(mx < sx) && !(mx >= sx + 192) && !(my < sy) && !(my >= sy + 65)) {
               int col = (int)((mx - sx + this.scrollX) / 33.0);
               int row = (int)((my - sy) / 33.0);
               if (row >= 0 && row < 2 && col >= 0 && col < this.cols()) {
                  int idx = col * 2 + row;
                  if (idx >= 0 && idx < SubGuiDropFx.SHAPE_PREVIEW.length) {
                     ShapeType type = ShapeType.values()[idx];
                     DropFxConfig c = SubGuiDropFx.this.currentConfig();
                     if (c != null) {
                        for (int i = 0; i < c.shapes.size(); i++) {
                           if (c.shapes.get(i).type == type) {
                              SubGuiDropFx.this.selectShape(i);
                              return true;
                           }
                        }
                     }

                     SubGuiDropFx.this.addShape(type);
                     return true;
                  } else {
                     return false;
                  }
               } else {
                  return false;
               }
            } else {
               return false;
            }
         } else {
            return false;
         }
      }

      public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
         if (this.dragThumbX >= 0 && this.maxScroll() > 0) {
            int track = 192 - this.thumbW();
            double rel = (mx - this.getX() - this.dragThumbX) / Math.max(1, track);
            this.scrollX = rel * this.maxScroll();
            this.clampScroll();
            return true;
         } else {
            return false;
         }
      }

      public boolean mouseReleased(double mx, double my, int button) {
         this.dragThumbX = -1;
         return false;
      }

      protected void renderWidget(GuiGraphics g, int mx, int my, float pt) {
         Font font = Minecraft.getInstance().font;
         DropFxConfig cfg = SubGuiDropFx.this.currentConfig();
         ShapeType selType = SubGuiDropFx.this.currentShape() == null ? null : SubGuiDropFx.this.currentShape().type;
         int sx = this.getX();
         int sy = this.getY();
         g.enableScissor(sx, sy, sx + 192, sy + 65);

         for (int i = 0; i < SubGuiDropFx.SHAPE_PREVIEW.length; i++) {
            int col = i / 2;
            int row = i % 2;
            int cx = sx + col * 33 - (int)this.scrollX;
            if (cx + 32 >= sx && cx <= sx + 192) {
               int cy = sy + row * 33;
               ShapeType type = ShapeType.values()[i];
               g.fill(cx, cy, cx + 32, cy + 32, -14013910);
               boolean added = cfg != null && cfg.shapes.stream().anyMatch(s -> s.type == type);
               int border = type == selType ? -16733526 : (added ? -22016 : (mx >= cx && mx < cx + 32 && my >= cy && my < cy + 32 ? -1 : -11513776));
               g.fill(cx, cy, cx + 32, cy + 1, border);
               g.fill(cx, cy + 32 - 1, cx + 32, cy + 32, border);
               g.fill(cx, cy, cx + 1, cy + 32, border);
               g.fill(cx + 32 - 1, cy, cx + 32, cy + 32, border);
               this.drawShapePreview(g, cx + 16, cy + 11, i);
               String name = Component.translatable("cnpcplus.dropfx.shape." + type.name()).getString();
               int w = font.width(name);
               g.drawString(font, name, cx + Math.max(1, (32 - w) / 2), cy + 32 - 9, 14737632, false);
            }
         }

         g.disableScissor();
         if (this.maxScroll() > 0) {
            int barY = sy + 65 + 1;
            g.fill(sx, barY, sx + 192, barY + 6 - 1, Integer.MIN_VALUE);
            g.fill(sx + this.thumbX(), barY, sx + this.thumbX() + this.thumbW(), barY + 6 - 1, -5592406);
         }
      }

      private void drawShapePreview(GuiGraphics g, int cx, int cy, int shapeIndex) {
         double[][] pts = SubGuiDropFx.SHAPE_PREVIEW[shapeIndex];
         if (pts != null && pts.length != 0) {
            ShapeType type = ShapeType.values()[shapeIndex];
            int color = -1513240;
            boolean dotsOnly = type == ShapeType.DISC || type == ShapeType.RANDOM || type == ShapeType.SQUARE_FILL || type == ShapeType.GRID;
            boolean closed = SubGuiDropFx.isClosedShape(type);

            for (int i = 0; i < pts.length; i++) {
               int px = cx + (int)Math.round(pts[i][0] * 8.0);
               int py = cy + (int)Math.round(pts[i][1] * 8.0);
               g.fill(px - 1, py - 1, px + 1, py + 1, color);
            }

            if (!dotsOnly) {
               int segs = closed ? pts.length : pts.length - 1;

               for (int i = 0; i < segs; i++) {
                  double[] a = pts[i];
                  double[] b = pts[(i + 1) % pts.length];
                  int x0 = cx + (int)Math.round(a[0] * 8.0);
                  int y0 = cy + (int)Math.round(a[1] * 8.0);
                  int x1 = cx + (int)Math.round(b[0] * 8.0);
                  int y1 = cy + (int)Math.round(b[1] * 8.0);
                  int steps = Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0));

                  for (int s = 0; s <= steps; s++) {
                     double f = steps == 0 ? 0.0 : (double)s / steps;
                     int px = (int)Math.round(x0 + (x1 - x0) * f);
                     int py = (int)Math.round(y0 + (y1 - y0) * f);
                     g.fill(px, py, px + 1, py + 1, color);
                  }
               }
            }
         }
      }
   }
}

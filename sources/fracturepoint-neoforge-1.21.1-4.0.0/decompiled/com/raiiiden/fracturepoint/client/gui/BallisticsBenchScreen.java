package com.raiiiden.fracturepoint.client.gui;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.raiiiden.fracturepoint.FracturePoint;
import com.raiiiden.fracturepoint.client.render.PatchPlacement;
import com.raiiiden.fracturepoint.gear.GoggleMount;
import com.raiiiden.fracturepoint.gear.HelmetAccessories;
import com.raiiiden.fracturepoint.gear.Respirator;
import com.raiiiden.fracturepoint.mixin.client.SlotAccessor;
import com.raiiiden.fracturepoint.network.FPNetwork;
import com.raiiiden.fracturepoint.pack.ArmorDefinition;
import com.raiiiden.fracturepoint.workstation.GearEditSlots;
import com.raiiiden.fracturepoint.workstation.SizedIngredient;
import com.raiiiden.fracturepoint.workstation.WorkstationMenu;
import com.raiiiden.fracturepoint.workstation.WorkstationRecipe;
import com.raiiiden.packengine.client.armor.PackEngineArmorRenderer;
import com.raiiiden.packengine.common.armor.PackEngineArmorItem;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.BooleanSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlot.Type;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class BallisticsBenchScreen extends AbstractContainerScreen<WorkstationMenu> {
   private static final ResourceLocation UNIFORM = ResourceLocation.fromNamespaceAndPath("minecraft", "uniform");
   private static final ResourceLocation GRAIN = ResourceLocation.fromNamespaceAndPath("fracturepoint", "textures/gui/bench_grain.png");
   private static final int GRAIN_SIZE = 64;
   private static final int BODY_TOP = -14012890;
   private static final int BODY_BOTTOM = -15263467;
   private static final int RIM = -16316410;
   private static final int LIGHT = -12170177;
   private static final int SHADE = -15789811;
   private static final int SUNK_TOP = -16053238;
   private static final int SUNK_BOTTOM = -15329260;
   private static final int SUNK_LIP = -16447996;
   private static final int SUNK_GLINT = -12894155;
   private static final int RAISED_TOP = -13354704;
   private static final int RAISED_BOTTOM = -14539233;
   private static final int RAISED_HOVER_TOP = -12564934;
   private static final int RAISED_HOVER_BOTTOM = -14012634;
   private static final int EDGE = -13749717;
   private static final int INSET = -15658224;
   private static final int ROW = -14934246;
   private static final int ROW_ON = -14276061;
   private static final int WELL = -15987445;
   private static final int WELL_LIGHT = -12959947;
   private static final int TEXT = -2435384;
   private static final int MUTED = -7565438;
   private static final int FAINT = -11644344;
   private static final int ACCENT = -3560853;
   private static final int GOOD = -7356550;
   private static final int SHORT = -3573909;
   private static final int COLUMN_W = 162;
   private static final int ROW_H = 20;
   private static final int SLOT_STEP = 20;
   int colX;
   int invY;
   int gridX;
   int gridY;
   int outputX;
   int outputY;
   int gearX;
   int gearY;
   int partsY;
   int patchesY;
   int previewX;
   int previewY;
   int previewW;
   int previewH;
   int listX;
   int listY;
   int listW;
   int listH;
   int detailX;
   int detailW;
   final List<BallisticsBenchScreen.Button> buttons = new ArrayList<>();
   private EditBox search;
   private final List<WorkstationRecipe> recipes = new ArrayList<>();
   final List<BallisticsBenchScreen.Row> shown = new ArrayList<>();
   BenchGroups.Mode grouping = BenchGroups.Mode.SET;
   private final Map<WorkstationRecipe, String> sections = new HashMap<>();
   private final Map<BenchGroups.Mode, Set<String>> open = new HashMap<>();
   private final Map<Item, WorkstationRecipe> producers = new HashMap<>();
   @Nullable
   private WorkstationRecipe picked;
   private List<BallisticsBenchScreen.Raw> scratch = List.of();
   private int listScroll;
   private final List<int[]> ingredientRows = new ArrayList<>();
   private ArmorStand stand;
   float yaw = 200.0F;
   float pitch = -8.0F;
   float zoom = 1.0F;
   float panX;
   float panY;
   private BallisticsBenchScreen.Drag drag = BallisticsBenchScreen.Drag.NONE;
   private boolean dragMoved;
   private double partA;
   private double partB;
   private int grabFace = -1;
   private float grabX;
   private float grabY;
   private boolean previewDrawn;
   private static final int BLOCKED_TEXT = 14706523;
   @Nullable
   private String fitKey;
   float[] fitBounds = new float[]{0.0F, 1.6F, 0.0F, 0.5F};

   public BallisticsBenchScreen(WorkstationMenu menu, Inventory inventory, Component title) {
      super(menu, inventory, title);
   }

   private static MutableComponent soft(Component text) {
      return Component.literal(title(text.getString())).setStyle(text.getStyle()).withStyle(style -> style.withFont(UNIFORM));
   }

   static String title(String text) {
      StringBuilder out = new StringBuilder(text.length());
      boolean start = true;

      for (int i = 0; i < text.length(); i++) {
         char c = text.charAt(i);
         if (start && Character.isLetter(c)) {
            out.append(Character.toUpperCase(c));
            start = false;
         } else {
            out.append(c);
            start = Character.isWhitespace(c) || c == '-' || c == '/' || c == '(';
         }
      }

      return out.toString();
   }

   private static MutableComponent soft(String key, Object... args) {
      return soft(Component.translatable(key, args));
   }

   private boolean editing() {
      return ((WorkstationMenu)this.menu).tab() == 1;
   }

   private void press(int id) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player != null && minecraft.gameMode != null) {
         ((WorkstationMenu)this.menu).clickMenuButton(minecraft.player, id);
         minecraft.gameMode.handleInventoryButtonClick(((WorkstationMenu)this.menu).containerId, id);
      }
   }

   private static void click() {
      Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI((SoundEvent)SoundEvents.UI_BUTTON_CLICK.value(), 1.0F, 0.6F));
   }

   protected void init() {
      this.imageWidth = Math.max(330, this.width - 16);
      this.imageHeight = Math.max(230, this.height - 16);
      super.init();
      this.colX = this.imageWidth - 10 - 162;
      this.invY = this.imageHeight - 10 - 76;
      this.inventoryLabelX = this.colX;
      this.inventoryLabelY = this.invY - 11;
      this.gridX = this.colX + 1;
      this.gridY = 42;
      this.outputX = this.colX + 101;
      this.outputY = this.gridY + 18;
      this.gearX = this.colX + 1;
      this.gearY = 42;
      this.partsY = 80;
      this.patchesY = 118;
      this.previewX = 10;
      this.previewY = 28;
      this.previewW = this.colX - 12 - this.previewX;
      this.previewH = this.imageHeight - 10 - this.previewY;
      this.listX = 10;
      this.listY = 28;
      this.listW = Math.max(110, Math.min(190, (this.colX - 22) * 45 / 100));
      this.listH = this.imageHeight - 10 - this.listY;
      this.detailX = this.listX + this.listW + 10;
      this.detailW = this.colX - 12 - this.detailX;
      this.placeSlots();
      this.buttons.clear();
      int tabsRight = this.imageWidth - 10;
      this.buttons
         .add(
            new BallisticsBenchScreen.Button(
               tabsRight - 87,
               4,
               42,
               15,
               soft("gui.fracturepoint.bench.craft"),
               () -> this.press(0),
               () -> true,
               () -> !this.editing(),
               BallisticsBenchScreen.Button.Style.TAB,
               BallisticsBenchScreen.Button.Show.ALWAYS
            )
         );
      this.buttons
         .add(
            new BallisticsBenchScreen.Button(
               tabsRight - 42,
               4,
               42,
               15,
               soft("gui.fracturepoint.bench.edit"),
               () -> this.press(1),
               () -> true,
               this::editing,
               BallisticsBenchScreen.Button.Style.TAB,
               BallisticsBenchScreen.Button.Show.ALWAYS
            )
         );
      int by = this.imageHeight - 10 - 14;
      this.buttons
         .add(
            new BallisticsBenchScreen.Button(
               this.detailX,
               by,
               70,
               14,
               soft("gui.fracturepoint.bench.fill"),
               () -> FPNetwork.sendToServer(new FPNetwork.FillBench(BenchGroups.id(this.picked).toString())),
               () -> this.picked != null,
               () -> false,
               BallisticsBenchScreen.Button.Style.CHIP,
               BallisticsBenchScreen.Button.Show.CRAFT
            )
         );
      this.buttons
         .add(
            new BallisticsBenchScreen.Button(
               this.detailX + 74,
               by,
               62,
               14,
               soft("gui.fracturepoint.bench.clear"),
               () -> FPNetwork.sendToServer(new FPNetwork.FillBench("")),
               this::gridHasItems,
               () -> false,
               BallisticsBenchScreen.Button.Style.CHIP,
               BallisticsBenchScreen.Button.Show.CRAFT
            )
         );
      int y = this.previewY + this.previewH - 18;
      int x = this.previewX + 6;
      this.buttons
         .add(
            new BallisticsBenchScreen.Button(
               x,
               y,
               46,
               12,
               null,
               this::cycleSelection,
               this::hasMovableParts,
               () -> ((WorkstationMenu)this.menu).selectedPart() >= 0,
               BallisticsBenchScreen.Button.Style.CHIP,
               BallisticsBenchScreen.Button.Show.EDIT
            )
         );
      String[] arrows = new String[]{"←", "→", "↑", "↓"};
      int[][] directions = new int[][]{{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

      for (int i = 0; i < 4; i++) {
         int[] direction = directions[i];
         this.buttons.add(new BallisticsBenchScreen.Button(x + 50 + i * 13, y, 12, 12, Component.literal(arrows[i]), () -> {
            if (this.ensureSelection()) {
               this.moveOnScreen(direction[0], direction[1]);
            }
         }, this::hasMovableParts, () -> false, BallisticsBenchScreen.Button.Style.KEY, BallisticsBenchScreen.Button.Show.EDIT));
      }

      this.buttons.add(new BallisticsBenchScreen.Button(x + 104, y, 12, 12, Component.literal("↺"), () -> {
         if (this.ensureSelection()) {
            this.press(46);
         }
      }, this::hasMovableParts, () -> false, BallisticsBenchScreen.Button.Style.KEY, BallisticsBenchScreen.Button.Show.EDIT));
      this.buttons.add(new BallisticsBenchScreen.Button(x + 120, y, 22, 12, soft("gui.fracturepoint.bench.in"), () -> {
         this.select(0);
         this.press(44);
      }, () -> this.movable(0), () -> false, BallisticsBenchScreen.Button.Style.KEY, BallisticsBenchScreen.Button.Show.EDIT));
      this.buttons.add(new BallisticsBenchScreen.Button(x + 144, y, 24, 12, soft("gui.fracturepoint.bench.out"), () -> {
         this.select(0);
         this.press(45);
      }, () -> this.movable(0), () -> false, BallisticsBenchScreen.Button.Style.KEY, BallisticsBenchScreen.Button.Show.EDIT));
      this.buttons
         .add(
            new BallisticsBenchScreen.Button(
               this.listX + this.listW - 57,
               this.listY + 2,
               26,
               12,
               soft("gui.fracturepoint.bench.by_set"),
               () -> this.group(BenchGroups.Mode.SET),
               () -> true,
               () -> this.grouping == BenchGroups.Mode.SET,
               BallisticsBenchScreen.Button.Style.KEY,
               BallisticsBenchScreen.Button.Show.LIST
            )
         );
      this.buttons
         .add(
            new BallisticsBenchScreen.Button(
               this.listX + this.listW - 30,
               this.listY + 2,
               28,
               12,
               soft("gui.fracturepoint.bench.by_type"),
               () -> this.group(BenchGroups.Mode.TYPE),
               () -> true,
               () -> this.grouping == BenchGroups.Mode.TYPE,
               BallisticsBenchScreen.Button.Style.KEY,
               BallisticsBenchScreen.Button.Show.LIST
            )
         );
      Component reset = soft("gui.fracturepoint.bench.reset_view");
      int resetW = this.font.width(reset) + 10;
      this.buttons
         .add(
            new BallisticsBenchScreen.Button(
               this.previewX + this.previewW - 6 - resetW,
               y,
               resetW,
               12,
               reset,
               this::resetView,
               () -> true,
               () -> false,
               BallisticsBenchScreen.Button.Style.CHIP,
               BallisticsBenchScreen.Button.Show.EDIT
            )
         );
      String previous = this.search == null ? "" : this.search.getValue();
      this.search = new EditBox(
         this.font, this.leftPos + this.listX + 4, this.topPos + this.listY + 3, this.listW - 64, 10, soft("gui.fracturepoint.bench.search")
      );
      this.search.setBordered(false);
      this.search.setMaxLength(50);
      this.search.setTextColor(14341832);
      this.search.setHint(soft("gui.fracturepoint.bench.search").withStyle(s -> s.withColor(5132872)));
      this.search.setValue(previous);
      this.search.setResponder(text -> {
         this.listScroll = 0;
         this.filter();
      });
      this.addWidget(this.search);
      this.loadRecipes();
   }

   private void placeSlots() {
      int station = ((WorkstationMenu)this.menu).getKind().totalSlots();
      int grid = ((WorkstationMenu)this.menu).getKind().inputSlots();

      for (Slot slot : ((WorkstationMenu)this.menu).slots) {
         int i = slot.index;
         int x;
         int y;
         if (i < grid) {
            x = this.gridX + i % 3 * 18;
            y = this.gridY + i / 3 * 18;
         } else if (i == ((WorkstationMenu)this.menu).getKind().outputSlot()) {
            x = this.outputX;
            y = this.outputY;
         } else if (i < station + 36) {
            int inv = i - station;
            x = this.colX + 1 + (inv < 27 ? inv % 9 : inv - 27) * 18;
            y = inv < 27 ? this.invY + inv / 9 * 18 : this.invY + 58;
         } else if (slot instanceof GearEditSlots.PartSlot part) {
            int p = part.part();
            if (p >= 7) {
               x = this.gearX + (p - 7) * 20;
               y = this.patchesY;
            } else if (p >= 3) {
               x = this.gearX + (this.fittingsColumn() + p - 3) * 20;
               y = this.partsY;
            } else {
               x = this.gearX + p * 20;
               y = this.partsY;
            }
         } else {
            x = this.gearX;
            y = this.gearY;
         }

         ((SlotAccessor)slot).fracturepoint$setX(x);
         ((SlotAccessor)slot).fracturepoint$setY(y);
      }
   }

   private int fittingsColumn() {
      GearEditSlots edit = ((WorkstationMenu)this.menu).edit();
      int start = edit.shows(2) ? 6 : (edit.shows(0) ? 4 : 0);
      int count = HelmetAccessories.slots(edit.gear()).size();
      return Math.max(0, Math.min(start, 8 - count));
   }

   private void loadRecipes() {
      this.recipes.clear();
      this.producers.clear();
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.level != null) {
         this.recipes.addAll(BenchGroups.load(minecraft.level));
         this.recipes.removeIf(recipex -> result(recipex).isEmpty());
         this.recipes.sort(Comparator.comparing(recipex -> result(recipex).getHoverName().getString().toLowerCase(Locale.ROOT)));

         for (WorkstationRecipe recipe : this.recipes) {
            this.producers.putIfAbsent(result(recipe).getItem(), recipe);
         }

         if (this.picked != null && !this.recipes.contains(this.picked)) {
            this.picked = null;
         }

         this.regroup();
      }
   }

   void group(BenchGroups.Mode mode) {
      if (this.grouping != mode) {
         this.grouping = mode;
         this.listScroll = 0;
         this.regroup();
      }
   }

   private Set<String> opened() {
      return this.open.computeIfAbsent(this.grouping, mode -> new HashSet<>());
   }

   private void regroup() {
      this.sections.clear();

      for (WorkstationRecipe recipe : this.recipes) {
         this.sections.put(recipe, BenchGroups.key(this.grouping, recipe, result(recipe).getItem()));
      }

      if (this.picked != null) {
         this.opened().add(this.sections.get(this.picked));
      }

      this.filter();
   }

   private void filter() {
      this.shown.clear();
      String query = this.search == null ? "" : this.search.getValue().trim().toLowerCase(Locale.ROOT);
      Map<String, List<WorkstationRecipe>> bySection = new HashMap<>();

      for (WorkstationRecipe recipe : this.recipes) {
         if (query.isEmpty() || result(recipe).getHoverName().getString().toLowerCase(Locale.ROOT).contains(query)) {
            bySection.computeIfAbsent(this.sections.get(recipe), keyx -> new ArrayList<>()).add(recipe);
         }
      }

      List<String> keys = new ArrayList<>(bySection.keySet());
      keys.sort(
         Comparator.<String, Boolean>comparing(keyx -> keyx.startsWith("other"))
            .thenComparing(keyx -> BenchGroups.name(this.grouping, keyx).getString().toLowerCase(Locale.ROOT))
      );

      for (String key : keys) {
         List<WorkstationRecipe> members = bySection.get(key);
         boolean expanded = !query.isEmpty() || this.opened().contains(key);
         this.shown.add(new BallisticsBenchScreen.Row(key, members.size(), expanded, null));
         if (expanded) {
            for (WorkstationRecipe recipe : members) {
               this.shown.add(new BallisticsBenchScreen.Row(key, 0, true, recipe));
            }
         }
      }
   }

   void toggle(String key) {
      if (!this.opened().remove(key)) {
         this.opened().add(key);
      }

      this.filter();
   }

   private static ItemStack result(WorkstationRecipe recipe) {
      Minecraft minecraft = Minecraft.getInstance();
      return minecraft.level == null ? ItemStack.EMPTY : recipe.getResultItem(minecraft.level.registryAccess());
   }

   private void pick(WorkstationRecipe recipe) {
      this.picked = recipe;
      this.scratch = this.breakdown(recipe);
      String key = this.sections.get(recipe);
      if (key != null && this.opened().add(key)) {
         this.filter();
      }
   }

   private int have(Ingredient ingredient) {
      int count = 0;
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player != null) {
         for (ItemStack stack : minecraft.player.getInventory().items) {
            if (!stack.isEmpty() && ingredient.test(stack)) {
               count += stack.getCount();
            }
         }
      }

      for (int i = 0; i < ((WorkstationMenu)this.menu).getKind().inputSlots(); i++) {
         ItemStack stack = ((Slot)((WorkstationMenu)this.menu).slots.get(i)).getItem();
         if (!stack.isEmpty() && ingredient.test(stack)) {
            count += stack.getCount();
         }
      }

      return count;
   }

   private boolean ready(WorkstationRecipe recipe) {
      for (SizedIngredient ingredient : recipe.sizedIngredients()) {
         if (this.have(ingredient.ingredient()) < ingredient.count()) {
            return false;
         }
      }

      return true;
   }

   private boolean gridHasItems() {
      for (int i = 0; i < ((WorkstationMenu)this.menu).getKind().inputSlots(); i++) {
         if (((Slot)((WorkstationMenu)this.menu).slots.get(i)).hasItem()) {
            return true;
         }
      }

      return false;
   }

   @Nullable
   private WorkstationRecipe producer(Ingredient ingredient) {
      ItemStack[] items = ingredient.getItems();
      return items.length == 0 ? null : this.producers.get(items[0].getItem());
   }

   private List<BallisticsBenchScreen.Raw> breakdown(WorkstationRecipe recipe) {
      Map<Object, BallisticsBenchScreen.Raw> totals = new LinkedHashMap<>();
      this.expand(recipe, 1, new HashSet<>(Set.of(recipe)), totals, 0);
      boolean deeper = false;

      for (SizedIngredient ingredient : recipe.sizedIngredients()) {
         WorkstationRecipe sub = this.producer(ingredient.ingredient());
         if (sub != null && sub != recipe) {
            deeper = true;
         }
      }

      return deeper ? new ArrayList<>(totals.values()) : List.of();
   }

   private void expand(WorkstationRecipe recipe, int crafts, Set<WorkstationRecipe> path, Map<Object, BallisticsBenchScreen.Raw> totals, int depth) {
      for (SizedIngredient ingredient : recipe.sizedIngredients()) {
         int need = ingredient.count() * crafts;
         WorkstationRecipe sub = this.producer(ingredient.ingredient());
         if (sub != null && depth < 6 && !path.contains(sub)) {
            int makes = Math.max(1, result(sub).getCount());
            path.add(sub);
            this.expand(sub, (need + makes - 1) / makes, path, totals, depth + 1);
            path.remove(sub);
         } else {
            ItemStack[] items = ingredient.ingredient().getItems();
            Object key = items.length == 0 ? ingredient.ingredient() : items[0].getItem();
            BallisticsBenchScreen.Raw before = totals.get(key);
            totals.put(key, new BallisticsBenchScreen.Raw(ingredient.ingredient(), (before == null ? 0 : before.count()) + need));
         }
      }
   }

   private static ItemStack cycling(Ingredient ingredient) {
      ItemStack[] items = ingredient.getItems();
      return items.length == 0 ? ItemStack.EMPTY : items[(int)(System.currentTimeMillis() / 1000L % items.length)];
   }

   private int visibleRows() {
      return Math.max(1, (this.listH - 20) / 20);
   }

   private boolean gogglesSelected() {
      return ((WorkstationMenu)this.menu).selectedPart() == 0 && ((WorkstationMenu)this.menu).canMoveSelected();
   }

   private boolean movable(int part) {
      return (part == 0 || ((WorkstationMenu)this.menu).edit().patchSlot(part) != null || ((WorkstationMenu)this.menu).edit().isTiltable(part))
         && !((WorkstationMenu)this.menu).edit().parts().getItem(part).isEmpty();
   }

   private List<Integer> movableParts() {
      List<Integer> parts = new ArrayList<>();
      if (this.movable(0)) {
         parts.add(0);
      }

      for (int i = 0; i < 4; i++) {
         if (this.movable(3 + i)) {
            parts.add(3 + i);
         }
      }

      for (int i = 0; i < 8; i++) {
         if (this.movable(7 + i)) {
            parts.add(7 + i);
         }
      }

      return parts;
   }

   private boolean hasMovableParts() {
      return !this.movableParts().isEmpty();
   }

   private void cycleSelection() {
      List<Integer> parts = this.movableParts();
      if (!parts.isEmpty()) {
         int index = parts.indexOf(((WorkstationMenu)this.menu).selectedPart());
         if (index == parts.size() - 1) {
            this.press(10 + ((WorkstationMenu)this.menu).selectedPart());
         } else {
            this.select(parts.get(index + 1));
         }
      }
   }

   private boolean ensureSelection() {
      if (((WorkstationMenu)this.menu).canMoveSelected()) {
         return true;
      }

      List<Integer> parts = this.movableParts();
      if (parts.isEmpty()) {
         return false;
      }

      this.select(parts.get(0));
      return ((WorkstationMenu)this.menu).canMoveSelected();
   }

   private void select(int part) {
      if (((WorkstationMenu)this.menu).selectedPart() != part) {
         this.press(10 + part);
      }
   }

   private void resetView() {
      this.yaw = 200.0F;
      this.pitch = -8.0F;
      this.zoom = 1.0F;
      this.panX = 0.0F;
      this.panY = 0.0F;
   }

   @Nullable
   private Slot partSlot(int part) {
      for (Slot slot : ((WorkstationMenu)this.menu).slots) {
         if (slot instanceof GearEditSlots.PartSlot each && each.part() == part) {
            return slot;
         }
      }

      return null;
   }

   private int spotUnderMouse() {
      return this.previewDrawn ? BenchPreview.hovered() : -1;
   }

   private void moveOnScreen(int dx, int dy) {
      BenchPreview.Spot spot = BenchPreview.spot(((WorkstationMenu)this.menu).selectedPart());
      if (spot != null && spot.right != null && spot.up != null) {
         float[][] steps = new float[][]{spot.right, negate(spot.right), spot.up, negate(spot.up)};
         int[] moves = new int[]{1, 0, 2, 3};
         int best = 0;
         double bestDot = Double.NEGATIVE_INFINITY;

         for (int i = 0; i < steps.length; i++) {
            double length = Math.hypot(steps[i][0], steps[i][1]);
            if (!(length < 1.0E-5)) {
               double dot = (steps[i][0] * dx + steps[i][1] * dy) / length;
               if (dot > bestDot) {
                  bestDot = dot;
                  best = i;
               }
            }
         }

         this.move(moves[best]);
      } else {
         int fallback = dx < 0 ? 0 : (dx > 0 ? 1 : (dy < 0 ? 2 : 3));
         this.move(fallback);
      }
   }

   private void move(int direction) {
      if (((WorkstationMenu)this.menu).selectedPart() >= 7) {
         this.movePatch(direction);
      } else {
         this.press(40 + direction);
      }
   }

   PatchPlacement.@Nullable Spot patchSpot(int part) {
      ItemStack gear = ((WorkstationMenu)this.menu).edit().gear();
      ArmorDefinition.PatchSlot slot = ((WorkstationMenu)this.menu).edit().patchSlot(part);
      return slot != null && gear.getItem() instanceof PackEngineArmorItem item
         ? PatchPlacement.layout(item.definition(), ((WorkstationMenu)this.menu).edit().patchSlots(), gear, this.stand).get(slot.id())
         : null;
   }

   boolean roomFor(int part) {
      if (part < 7) {
         return true;
      }

      PatchPlacement.Spot spot = this.patchSpot(part);
      return spot != null && spot.fits();
   }

   protected void slotClicked(@Nullable Slot slot, int index, int button, @NotNull ClickType type) {
      if (slot instanceof GearEditSlots.PartSlot part && part.part() >= 7 && !slot.hasItem() && !this.roomFor(part.part())) {
         boolean putting = type != ClickType.SWAP
            ? !((WorkstationMenu)this.menu).getCarried().isEmpty()
            : Minecraft.getInstance().player != null
               && (button >= 0 && button < 9 || button == 40)
               && !Minecraft.getInstance().player.getInventory().getItem(button).isEmpty();
         if (putting) {
            return;
         }
      }

      super.slotClicked(slot, index, button, type);
   }

   void movePatch(int direction) {
      int part = ((WorkstationMenu)this.menu).selectedPart();
      PatchPlacement.Spot from = this.patchSpot(part);
      if (from != null && ((WorkstationMenu)this.menu).canMoveSelected()) {
         float dx = direction == 1 ? 1.0F : (direction == 0 ? -1.0F : 0.0F);
         float dy = direction == 2 ? 1.0F : (direction == 3 ? -1.0F : 0.0F);
         if (dx != 0.0F || dy != 0.0F) {
            ItemStack gear = ((WorkstationMenu)this.menu).edit().gear();
            ArmorDefinition.PatchSlot slot = ((WorkstationMenu)this.menu).edit().patchSlot(part);
            if (gear.getItem() instanceof PackEngineArmorItem item) {
               float var14 = 0.125F;

               for (int i = 1; i <= Math.round(8.0F / var14); i++) {
                  float x = from.x() + dx * var14 * i;
                  float y = from.y() + dy * var14 * i;
                  if (PatchPlacement.blocked(item.definition(), ((WorkstationMenu)this.menu).edit().patchSlots(), gear, slot, from.face(), x, y, this.stand)) {
                     return;
                  }

                  PatchPlacement.Spot to = PatchPlacement.tryAt(
                     item.definition(), ((WorkstationMenu)this.menu).edit().patchSlots(), gear, slot, from.face(), x, y, this.stand
                  );
                  if (to != null) {
                     this.placePatch(to.face(), to.x(), to.y());
                     return;
                  }
               }
            }
         }
      }
   }

   private void placePatch(int face, float x, float y) {
      if (((WorkstationMenu)this.menu).placeSelectedPatch(face, x, y)) {
         FPNetwork.sendToServer(new FPNetwork.MovePatch(face, x, y));
      }
   }

   private PatchPlacement.@Nullable Pick pickPatch(double mouseX, double mouseY) {
      int part = ((WorkstationMenu)this.menu).selectedPart();
      Matrix4f bone = BenchPreview.patchBone(part);
      ArmorDefinition.PatchSlot slot = ((WorkstationMenu)this.menu).edit().patchSlot(part);
      if (bone != null && slot != null && ((WorkstationMenu)this.menu).edit().gear().getItem() instanceof PackEngineArmorItem item) {
         Matrix4f fromGui = new Matrix4f(bone).invert();
         Vector3f origin = fromGui.transformPosition(new Vector3f((float)mouseX, (float)mouseY, 0.0F));
         Vector3f dir = fromGui.transformDirection(new Vector3f(0.0F, 0.0F, -1.0F));
         return Float.isFinite(origin.x) && !(dir.lengthSquared() < 1.0E-12F)
            ? PatchPlacement.pick(item.definition(), slot, this.stand, origin, dir.normalize())
            : null;
      } else {
         return null;
      }
   }

   private void grabPatch(double mouseX, double mouseY) {
      this.grabFace = -1;
      PatchPlacement.Spot spot = this.patchSpot(((WorkstationMenu)this.menu).selectedPart());
      PatchPlacement.Pick pick = spot == null ? null : this.pickPatch(mouseX, mouseY);
      if (pick != null && pick.face() == spot.face()) {
         this.grabFace = pick.face();
         this.grabX = spot.x() - pick.x();
         this.grabY = spot.y() - pick.y();
      }
   }

   void dragPatch(double mouseX, double mouseY) {
      int part = ((WorkstationMenu)this.menu).selectedPart();
      PatchPlacement.Pick pick = ((WorkstationMenu)this.menu).canMoveSelected() ? this.pickPatch(mouseX, mouseY) : null;
      PatchPlacement.Spot from = this.patchSpot(part);
      if (pick != null && from != null) {
         if (pick.face() != this.grabFace) {
            this.grabFace = -1;
         }

         float x = pick.x() + (this.grabFace >= 0 ? this.grabX : 0.0F);
         float y = pick.y() + (this.grabFace >= 0 ? this.grabY : 0.0F);
         ItemStack gear = ((WorkstationMenu)this.menu).edit().gear();
         if (gear.getItem() instanceof PackEngineArmorItem item) {
            ArmorDefinition.PatchSlot var15 = ((WorkstationMenu)this.menu).edit().patchSlot(part);
            List slots = ((WorkstationMenu)this.menu).edit().patchSlots();
            if (PatchPlacement.blocked(item.definition(), slots, gear, var15, pick.face(), x, y, this.stand)) {
               if (pick.face() == from.face()) {
                  PatchPlacement.Spot at = this.walk(item.definition(), slots, gear, var15, from, x, y);
                  at = this.walk(item.definition(), slots, gear, var15, at, x, at.y());
                  at = this.walk(item.definition(), slots, gear, var15, at, at.x(), y);
                  if (at.x() != from.x() || at.y() != from.y()) {
                     this.placePatch(at.face(), at.x(), at.y());
                  }
               }
            } else {
               PatchPlacement.Spot to = PatchPlacement.tryNear(item.definition(), slots, gear, var15, pick.face(), x, y, 1.0F, this.stand);
               if (to != null && (to.face() != from.face() || to.x() != from.x() || to.y() != from.y())) {
                  this.placePatch(to.face(), to.x(), to.y());
               }
            }
         }
      }
   }

   private PatchPlacement.Spot walk(
      com.raiiiden.packengine.pack.definition.ArmorDefinition piece,
      List<ArmorDefinition.PatchSlot> slots,
      ItemStack gear,
      ArmorDefinition.PatchSlot slot,
      PatchPlacement.Spot from,
      float x,
      float y
   ) {
      float dx = x - from.x();
      float dy = y - from.y();
      int steps = Math.min(256, Math.round(Math.max(Math.abs(dx), Math.abs(dy)) / 0.125F));
      PatchPlacement.Spot last = from;

      for (int i = 1; i <= steps; i++) {
         float px = PatchPlacement.snap(from.x() + dx * i / steps);
         float py = PatchPlacement.snap(from.y() + dy * i / steps);
         if (PatchPlacement.blocked(piece, slots, gear, slot, from.face(), px, py, this.stand)) {
            break;
         }

         PatchPlacement.Spot spot = PatchPlacement.tryAt(piece, slots, gear, slot, from.face(), px, py, this.stand);
         if (spot == null) {
            break;
         }

         last = spot;
      }

      return last;
   }

   private static String pixels(float value) {
      String out = String.format(Locale.ROOT, "%+.3f", value);

      while (out.endsWith("0")) {
         out = out.substring(0, out.length() - 1);
      }

      return out.endsWith(".") ? out + "0" : out;
   }

   private static float[] negate(float[] v) {
      return new float[]{-v[0], -v[1]};
   }

   private void dragTilt(double dy) {
      if (((WorkstationMenu)this.menu).canMoveSelected()) {
         this.partB -= dy / 6.0;

         for (int i = 0; i < 8 && Math.abs(this.partB) >= 1.0; i++) {
            this.move(this.partB > 0.0 ? 2 : 3);
            this.partB = this.partB - Math.signum(this.partB);
         }

         this.partB = Math.max(-2.0, Math.min(2.0, this.partB));
      }
   }

   private void dragPart(double dx, double dy) {
      BenchPreview.Spot spot = BenchPreview.spot(((WorkstationMenu)this.menu).selectedPart());
      if (spot != null && spot.right != null && spot.up != null && ((WorkstationMenu)this.menu).canMoveSelected()) {
         float[] r = spot.right;
         float[] u = spot.up;
         double det = r[0] * u[1] - u[0] * r[1];
         if (Math.abs(det) > 0.001) {
            this.partA = this.partA + (dx * u[1] - u[0] * dy) / det;
            this.partB = this.partB + (r[0] * dy - dx * r[1]) / det;
         } else {
            double lr = r[0] * r[0] + r[1] * r[1];
            double lu = u[0] * u[0] + u[1] * u[1];
            if (lr >= lu && lr > 1.0E-6) {
               this.partA = this.partA + (dx * r[0] + dy * r[1]) / lr;
            } else if (lu > 1.0E-6) {
               this.partB = this.partB + (dx * u[0] + dy * u[1]) / lu;
            }
         }

         for (int i = 0; i < 8 && Math.abs(this.partA) >= 1.0; i++) {
            this.move(this.partA > 0.0 ? 1 : 0);
            this.partA = this.partA - Math.signum(this.partA);
         }

         for (int i = 0; i < 8 && Math.abs(this.partB) >= 1.0; i++) {
            this.move(this.partB > 0.0 ? 2 : 3);
            this.partB = this.partB - Math.signum(this.partB);
         }

         this.partA = Math.max(-2.0, Math.min(2.0, this.partA));
         this.partB = Math.max(-2.0, Math.min(2.0, this.partB));
      }
   }

   private Component partName(int part) {
      if (part == 0) {
         return soft("gui.fracturepoint.bench.part.goggles");
      }

      if (part == 1) {
         return soft("gui.fracturepoint.bench.part.battery");
      }

      if (part == 2) {
         return soft("gui.fracturepoint.bench.part.filter");
      }

      ArmorDefinition.AccessorySlot fitting = ((WorkstationMenu)this.menu).edit().accessorySlot(part);
      if (fitting != null) {
         return soft(HelmetAccessories.slotName(fitting.id()));
      }

      ArmorDefinition.PatchSlot slot = ((WorkstationMenu)this.menu).edit().patchSlot(part);
      String id = slot == null ? "" : slot.id().replace('_', ' ');
      return soft("gui.fracturepoint.bench.part.patch", id);
   }

   protected void renderBg(@NotNull GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
      this.placeSlots();
      int x = this.leftPos;
      int y = this.topPos;
      panel(graphics, x, y, this.imageWidth, this.imageHeight);
      graphics.fill(x + 10, y + 22, x + this.imageWidth - 10, y + 23, -15789811);
      graphics.fill(x + 10, y + 23, x + this.imageWidth - 10, y + 24, 1615219775);
      this.previewDrawn = false;
      if (this.editing()) {
         this.drawEditTab(graphics, mouseX, mouseY);
      } else {
         this.drawCraftTab(graphics, mouseX, mouseY);
      }

      for (Slot slot : ((WorkstationMenu)this.menu).slots) {
         if (slot.isActive()) {
            well(graphics, x + slot.x - 1, y + slot.y - 1, 18, 18);
         }
      }

      if (this.editing()) {
         int selected = ((WorkstationMenu)this.menu).selectedPart();
         int hovered = this.spotUnderMouse();

         for (Slot slot : ((WorkstationMenu)this.menu).slots) {
            if (slot instanceof GearEditSlots.PartSlot part && part.isActive()) {
               if (part.part() == hovered) {
                  outline(graphics, x + slot.x - 2, y + slot.y - 2, 20, 20, -10755202);
               } else if (part.part() == selected) {
                  outline(graphics, x + slot.x - 2, y + slot.y - 2, 20, 20, -3560853);
               }
            }
         }
      } else {
         this.drawGhost(graphics);
      }
   }

   private void drawSection(GuiGraphics graphics, BallisticsBenchScreen.Row row, int lx, int ry, boolean hover) {
      int top = ry + 2;
      int bottom = ry + 20 - 1;
      graphics.fillGradient(lx + 2, top, lx + this.listW - 5, bottom, hover ? -12564934 : -13354704, hover ? -14012634 : -14539233);
      graphics.fill(lx + 2, top, lx + this.listW - 5, top + 1, hover ? 1090519039 : 620756991);
      graphics.fill(lx + 2, bottom - 1, lx + this.listW - 5, bottom, 1342177280);
      int cx = lx + 8;
      int cy = top + (bottom - top) / 2;
      int color = row.expanded() ? -3560853 : -7565438;
      if (row.expanded()) {
         for (int i = 0; i < 3; i++) {
            graphics.fill(cx - 2 + i, cy - 1 + i, cx + 3 - i, cy + i, color);
         }
      } else {
         for (int i = 0; i < 3; i++) {
            graphics.fill(cx - 1 + i, cy - 2 + i, cx + i, cy + 3 - i, color);
         }
      }

      Component count = Component.literal(Integer.toString(row.count()));
      int countX = lx + this.listW - 9 - this.font.width(count);
      String name = this.font.plainSubstrByWidth(BenchGroups.name(this.grouping, row.key()).getString(), countX - lx - 22);
      graphics.drawString(
         this.font, soft(Component.literal(name)), lx + 16, top + (bottom - top - 8) / 2 + 1, !row.expanded() && !hover ? -7565438 : -2435384, false
      );
      graphics.drawString(this.font, soft(count), countX, top + (bottom - top - 8) / 2 + 1, -11644344, false);
   }

   private void drawCraftTab(GuiGraphics graphics, int mouseX, int mouseY) {
      int x = this.leftPos;
      int y = this.topPos;
      int lx = x + this.listX;
      int ly = y + this.listY;
      sunk(graphics, lx, ly, this.listW, this.listH);
      graphics.fillGradient(lx + 1, ly + 1, lx + this.listW - 1, ly + 16, -13354704, -14539233);
      graphics.fill(lx + 1, ly + 1, lx + this.listW - 1, ly + 2, 822083583);
      graphics.fill(lx + 1, ly + 16, lx + this.listW - 1, ly + 17, -16447996);
      int rows = this.visibleRows();
      this.listScroll = Math.max(0, Math.min(this.listScroll, Math.max(0, this.shown.size() - rows)));
      if (this.shown.isEmpty()) {
         graphics.drawString(this.font, soft("gui.fracturepoint.bench.no_matches"), lx + 6, ly + 24, -11644344, false);
      }

      for (int i = 0; i < rows && this.listScroll + i < this.shown.size(); i++) {
         BallisticsBenchScreen.Row row = this.shown.get(this.listScroll + i);
         WorkstationRecipe recipe = row.recipe();
         int ry = ly + 19 + i * 20;
         boolean hover = mouseX >= lx && mouseX < lx + this.listW - 4 && mouseY >= ry && mouseY < ry + 20;
         if (row.header()) {
            this.drawSection(graphics, row, lx, ry, hover);
         } else {
            if (recipe == this.picked) {
               graphics.fillGradient(lx + 1, ry, lx + this.listW - 1, ry + 20, -13618133, -14473697);
               graphics.fill(lx + 1, ry, lx + this.listW - 1, ry + 1, 620756991);
               graphics.fill(lx + 1, ry + 20 - 1, lx + this.listW - 1, ry + 20, 1610612736);
               graphics.fillGradient(lx + 1, ry, lx + 3, ry + 20, -2047100, -5731760);
            } else if (hover) {
               graphics.fillGradient(lx + 1, ry, lx + this.listW - 1, ry + 20, -14539233, -15000039);
            }

            ItemStack stack = result(recipe);
            graphics.renderItem(stack, lx + 9, ry + 2);
            boolean ready = this.ready(recipe);
            String name = this.font.plainSubstrByWidth(stack.getHoverName().getString(), this.listW - 44);
            graphics.drawString(this.font, soft(Component.literal(name)), lx + 30, ry + 6, ready ? -2435384 : -7565438, false);
            if (ready) {
               graphics.fill(lx + this.listW - 9, ry + 8, lx + this.listW - 5, ry + 12, -7356550);
            }
         }
      }

      if (this.shown.size() > rows) {
         int track = this.listH - 20;
         int thumb = Math.max(10, track * rows / this.shown.size());
         int top = ly + 18 + (track - thumb) * this.listScroll / Math.max(1, this.shown.size() - rows);
         graphics.fill(lx + this.listW - 3, top, lx + this.listW - 1, top + thumb, -11644344);
      }

      int gx = x + this.gridX;
      int gy = y + this.gridY;
      sunk(graphics, gx - 5, gy - 5, 64, 64);
      int ox = x + this.outputX;
      int oy = y + this.outputY;
      sunk(graphics, ox - 5, oy - 5, 26, 26);
      int barX = gx + 63;
      int barW = ox - 9 - barX;
      int barY = oy + 7;
      graphics.fill(barX - 1, barY - 1, barX + barW + 1, barY + 4, -16447996);
      graphics.fill(barX, barY, barX + barW, barY + 3, -15987445);
      graphics.fill(barX - 1, barY + 4, barX + barW + 1, barY + 5, 1615219775);
      int done = ((WorkstationMenu)this.menu).getProgressScaled(barW);
      if (done > 0) {
         graphics.fillGradient(barX, barY, barX + done, barY + 3, -1651826, -6521016);
      }

      this.drawDetails(graphics, mouseX, mouseY);
   }

   private void drawDetails(GuiGraphics graphics, int mouseX, int mouseY) {
      int dx = this.leftPos + this.detailX;
      int dy = this.topPos + this.listY;
      this.ingredientRows.clear();
      if (this.picked == null) {
         List<FormattedCharSequence> lines = this.font.split(soft("gui.fracturepoint.bench.pick_recipe"), Math.max(60, this.detailW - 10));
         int ty = dy + 6;

         for (FormattedCharSequence line : lines) {
            graphics.drawString(this.font, line, dx, ty, -11644344, false);
            ty += 10;
         }
      } else {
         int bottom = this.topPos + this.imageHeight - 10 - 20;
         graphics.enableScissor(dx, dy, dx + this.detailW, bottom);
         ItemStack stack = result(this.picked);
         sunk(graphics, dx, dy, 36, 36);
         graphics.pose().pushPose();
         graphics.pose().translate(dx + 2, dy + 2, 0.0F);
         graphics.pose().scale(2.0F, 2.0F, 1.0F);
         graphics.renderItem(stack, 0, 0);
         graphics.pose().popPose();
         String name = this.font.plainSubstrByWidth(stack.getHoverName().getString(), Math.max(20, this.detailW - 44));
         graphics.drawString(this.font, soft(Component.literal(name)), dx + 44, dy + 6, -2435384, false);
         String seconds = String.format(Locale.ROOT, "%.1f", this.picked.processTime() / 20.0F);
         graphics.drawString(this.font, soft("gui.fracturepoint.bench.makes", stack.getCount(), seconds), dx + 44, dy + 18, -7565438, false);
         if (this.ready(this.picked)) {
            graphics.drawString(this.font, soft("gui.fracturepoint.bench.ready"), dx + 44, dy + 28, -7356550, false);
         }

         int ry = dy + 46;
         graphics.drawString(this.font, soft("gui.fracturepoint.bench.needs"), dx, ry, -7565438, false);
         ry += 12;

         for (SizedIngredient ingredient : this.picked.sizedIngredients()) {
            WorkstationRecipe sub = this.producer(ingredient.ingredient());
            boolean link = sub != null && sub != this.picked;
            boolean hover = link && mouseX >= dx && mouseX < dx + this.detailW && mouseY >= ry && mouseY < ry + 18;
            this.ingredientRow(graphics, dx, ry, ingredient.ingredient(), ingredient.count(), link, hover);
            if (link) {
               this.ingredientRows.add(new int[]{ry, this.recipes.indexOf(sub)});
            }

            ry += 18;
         }

         if (!this.scratch.isEmpty()) {
            ry += 6;
            graphics.drawString(this.font, soft("gui.fracturepoint.bench.from_scratch"), dx, ry, -7565438, false);
            ry += 12;

            for (BallisticsBenchScreen.Raw raw : this.scratch) {
               this.ingredientRow(graphics, dx, ry, raw.ingredient(), raw.count(), false, false);
               ry += 18;
            }
         }

         graphics.disableScissor();
      }
   }

   private void ingredientRow(GuiGraphics graphics, int x, int y, Ingredient ingredient, int need, boolean link, boolean hover) {
      if (hover) {
         graphics.fill(x - 2, y - 1, x + this.detailW, y + 17, -14934246);
      }

      ItemStack shown = cycling(ingredient);
      graphics.renderItem(shown, x, y);
      int have = this.have(ingredient);
      String count = have + " / " + need;
      int countW = this.font.width(count);
      String name = this.font.plainSubstrByWidth(shown.getHoverName().getString(), Math.max(10, this.detailW - 34 - countW));
      graphics.drawString(this.font, soft(Component.literal(name)), x + 22, y + 5, link ? (hover ? -3560853 : -2435384) : -2435384, false);
      graphics.drawString(this.font, soft(Component.literal(count)), x + this.detailW - 4 - countW, y + 5, have >= need ? -7356550 : -3573909, false);
      if (link) {
         graphics.fill(x + 22, y + 15, x + 22 + this.font.width(name), y + 16, hover ? -3560853 : -11644344);
      }
   }

   private void drawGhost(GuiGraphics graphics) {
      if (this.picked != null && !this.gridHasItems()) {
         int slot = 0;

         for (SizedIngredient ingredient : this.picked.sizedIngredients()) {
            ItemStack stack = cycling(ingredient.ingredient());
            if (!stack.isEmpty()) {
               for (int left = ingredient.count(); left > 0 && slot < 9; slot++) {
                  int here = Math.min(left, stack.getMaxStackSize());
                  int sx = this.leftPos + this.gridX + slot % 3 * 18;
                  int sy = this.topPos + this.gridY + slot / 3 * 18;
                  graphics.renderFakeItem(stack, sx, sy);
                  graphics.renderItemDecorations(this.font, stack.copyWithCount(here), sx, sy);
                  graphics.pose().pushPose();
                  graphics.pose().translate(0.0F, 0.0F, 300.0F);
                  graphics.fill(sx, sy, sx + 16, sy + 16, -1726934256);
                  graphics.pose().popPose();
                  left -= here;
               }
            }
         }
      }
   }

   private void drawEditTab(GuiGraphics graphics, int mouseX, int mouseY) {
      int px = this.leftPos + this.previewX;
      int py = this.topPos + this.previewY;
      sunk(graphics, px, py, this.previewW, this.previewH);
      graphics.fillGradient(px + 2, py + 3, px + this.previewW - 1, py + this.previewH / 2, 0, 383307696);
      graphics.fillGradient(px + 2, py + this.previewH / 2, px + this.previewW - 1, py + this.previewH - 1, 383307696, 0);
      ItemStack gear = ((WorkstationMenu)this.menu).edit().gear();
      BenchPreview.clear();
      if (gear.isEmpty()) {
         List<FormattedCharSequence> lines = this.font.split(soft("gui.fracturepoint.bench.empty"), Math.max(60, this.previewW - 40));
         int ty = py + this.previewH / 2 - lines.size() * 5;

         for (FormattedCharSequence line : lines) {
            graphics.drawString(this.font, line, px + (this.previewW - this.font.width(line)) / 2, ty, -11644344, false);
            ty += 10;
         }
      } else {
         this.drawPreview(graphics, gear, px, py, mouseX, mouseY);
      }
   }

   private int fitTop() {
      return this.previewY + 34;
   }

   private int fitBottom() {
      return this.previewY + this.previewH - 26;
   }

   private void drawPreview(GuiGraphics graphics, ItemStack gear, int px, int py, int mouseX, int mouseY) {
      graphics.enableScissor(px + 1, py + 1, px + this.previewW - 1, py + this.previewH - 1);
      EquipmentSlot slot = this.stand() != null ? this.stand().getEquipmentSlotForItem(gear) : EquipmentSlot.MAINHAND;
      int fitTop = this.topPos + this.fitTop();
      int fitBottom = this.topPos + this.fitBottom();
      int cx = px + this.previewW / 2 + Math.round(this.panX);
      int cy = (fitTop + fitBottom) / 2 + Math.round(this.panY);
      int base = Math.min(this.previewW - 16, fitBottom - fitTop);
      if (slot.getType() == Type.HUMANOID_ARMOR && this.stand() != null) {
         ArmorStand stand = this.stand();

         for (EquipmentSlot each : EquipmentSlot.values()) {
            stand.setItemSlot(each, ItemStack.EMPTY);
         }

         stand.setItemSlot(slot, gear);
         stand.yBodyRot = 180.0F;
         stand.yBodyRotO = 180.0F;
         stand.setYRot(180.0F);
         stand.yRotO = 180.0F;
         stand.yHeadRot = 180.0F;
         stand.yHeadRotO = 180.0F;
         stand.setXRot(0.0F);
         stand.xRotO = 0.0F;
         float[] fit = this.fit(stand, slot);
         float scale = base / 2.0F / fit[3] * this.zoom;
         int pointed = this.hoveredSlot instanceof GearEditSlots.PartSlot part && part.isActive() ? part.part() : -1;
         BenchPreview.begin(
            stand,
            ((WorkstationMenu)this.menu).edit(),
            mouseX,
            mouseY,
            this.inPreview(mouseX, mouseY) && this.drag != BallisticsBenchScreen.Drag.ROTATE && this.drag != BallisticsBenchScreen.Drag.PAN,
            ((WorkstationMenu)this.menu).getCarried(),
            ((WorkstationMenu)this.menu).selectedPart(),
            pointed
         );
         RenderSystem.clear(256, Minecraft.ON_OSX);

         try {
            this.renderStand(graphics, stand, cx, cy, scale, fit);
         } finally {
            BenchPreview.end();
         }

         RenderSystem.clear(256, Minecraft.ON_OSX);
         BenchPreview.render(graphics, px + 1, py + 1, px + this.previewW - 1, py + this.previewH - 1);
         this.previewDrawn = true;
      } else {
         float size = base / 40.0F * this.zoom;
         graphics.pose().pushPose();
         graphics.pose().translate(cx, cy, 100.0F);
         graphics.pose().scale(size, size, 1.0F);
         graphics.renderItem(gear, -8, -8);
         graphics.pose().popPose();
      }

      graphics.disableScissor();
   }

   ArmorStand standForTest() {
      return this.stand;
   }

   private ArmorStand stand() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.level == null) {
         return null;
      }

      if (this.stand == null || this.stand.level() != minecraft.level) {
         this.stand = new ArmorStand(EntityType.ARMOR_STAND, minecraft.level);
         this.stand.setInvisible(true);
         this.stand.setNoGravity(true);
      }

      return this.stand;
   }

   private void renderStand(GuiGraphics graphics, ArmorStand stand, int cx, int cy, float scale, float[] fit) {
      PoseStack pose = graphics.pose();
      pose.pushPose();
      pose.translate(cx, cy, 400.0F);
      pose.mulPose(new Matrix4f().scaling(scale, scale, -scale));
      Quaternionf turn = new Quaternionf().rotateX((float)Math.toRadians(this.pitch)).rotateY((float)Math.toRadians(this.yaw - 180.0F));
      pose.mulPose(new Quaternionf().rotateZ((float) Math.PI).mul(turn));
      pose.translate(-fit[0], -fit[1], -fit[2]);
      Lighting.setupForEntityInInventory();
      EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
      dispatcher.overrideCameraOrientation(new Quaternionf(turn).conjugate());
      dispatcher.setRenderShadow(false);
      RenderSystem.runAsFancy(() -> dispatcher.render(stand, 0.0, 0.0, 0.0, 0.0F, 1.0F, pose, graphics.bufferSource(), 15728880));
      graphics.flush();
      dispatcher.setRenderShadow(true);
      pose.popPose();
      Lighting.setupFor3DItems();
   }

   private float[] fit(ArmorStand stand, EquipmentSlot slot) {
      StringBuilder key = new StringBuilder(String.valueOf(BuiltInRegistries.ITEM.getKey(((WorkstationMenu)this.menu).edit().gear().getItem())));

      for (int part = 0; part < 15; part++) {
         ItemStack fitted = ((WorkstationMenu)this.menu).edit().parts().getItem(part);
         key.append('|').append(fitted.isEmpty() ? "" : BuiltInRegistries.ITEM.getKey(fitted.getItem()));
      }

      if (key.toString().equals(this.fitKey)) {
         return this.fitBounds;
      }

      this.fitKey = key.toString();
      List<float[]> points = new ArrayList<>();
      float[] box = new float[]{Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE};
      VertexConsumer measure = new BallisticsBenchScreen.Measure(points, box);

      try {
         ItemStack gear = stand.getItemBySlot(slot);
         if (gear.getItem() instanceof PackEngineArmorItem item) {
            PoseStack pose = new PoseStack();
            pose.scale(-1.0F, -1.0F, 1.0F);
            pose.translate(0.0F, -1.501F, 0.0F);
            PackEngineArmorRenderer.render(gear, stand, item.definition().renderAs(), null, pose, type -> measure, 15728880, false);
         } else {
            Minecraft.getInstance().getEntityRenderDispatcher().render(stand, 0.0, 0.0, 0.0, 0.0F, 1.0F, new PoseStack(), type -> measure, 15728880);
         }
      } catch (RuntimeException e) {
         FracturePoint.LOGGER.warn("Bench preview couldn't measure {}", this.fitKey, e);
         points.clear();
      }

      if (points.isEmpty()) {
         float y = switch (slot) {
            case HEAD -> 1.75F;
            case CHEST -> 1.1F;
            case LEGS -> 0.65F;
            default -> 0.2F;
         };
         this.fitBounds = new float[]{0.0F, y, 0.0F, 0.5F};
         return this.fitBounds;
      } else {
         float x = (box[0] + box[3]) / 2.0F;
         float y = (box[1] + box[4]) / 2.0F;
         float z = (box[2] + box[5]) / 2.0F;
         float radius = 0.1F;

         for (float[] p : points) {
            float dx = p[0] - x;
            float dy = p[1] - y;
            float dz = p[2] - z;
            radius = Math.max(radius, (float)Math.sqrt(dx * dx + dy * dy + dz * dz));
         }

         this.fitBounds = new float[]{x, y, z, radius * 1.04F};
         return this.fitBounds;
      }
   }

   protected void renderLabels(@NotNull GuiGraphics graphics, int mouseX, int mouseY) {
      graphics.drawString(this.font, soft(this.title), 10, 8, -2435384, false);
      graphics.drawString(this.font, soft(this.playerInventoryTitle), this.inventoryLabelX, this.inventoryLabelY, -7565438, false);
      if (!this.editing()) {
         graphics.drawString(this.font, soft("gui.fracturepoint.bench.assemble"), this.gridX - 1, this.gridY - 16, -7565438, false);
      } else {
         int labelX = this.gearX - 1;
         graphics.drawString(this.font, soft("gui.fracturepoint.bench.gear"), labelX, this.gearY - 13, -7565438, false);
         GearEditSlots edit = ((WorkstationMenu)this.menu).edit();
         ItemStack gear = edit.gear();
         int infoX = this.gearX + 22;
         int infoWidth = this.imageWidth - 10 - infoX;
         if (gear.isEmpty()) {
            graphics.drawString(this.font, soft("gui.fracturepoint.bench.gear_hint"), infoX, this.gearY + 4, -11644344, false);
         } else {
            String name = this.font.plainSubstrByWidth(gear.getHoverName().getString(), infoWidth);
            graphics.drawString(this.font, soft(Component.literal(name)), infoX, this.gearY, -2435384, false);
            int patches = edit.patchSlots().size();
            Component summary = patches > 0 ? soft("gui.fracturepoint.bench.patch_spots", patches) : soft("gui.fracturepoint.bench.no_patch_spots");
            graphics.drawString(this.font, summary, infoX, this.gearY + 10, -7565438, false);
            boolean optics = edit.shows(0);
            boolean filter = edit.shows(2);
            boolean fittings = !HelmetAccessories.slots(gear).isEmpty();
            if (optics || filter) {
               String key = optics && filter
                  ? "gui.fracturepoint.bench.optics_filter"
                  : (optics ? "gui.fracturepoint.bench.optics" : "gui.fracturepoint.bench.filter");
               if (fittings && optics) {
                  key = key + "_short";
               }

               graphics.drawString(this.font, soft(key), labelX, this.partsY - 12, -7565438, false);
            }

            if (fittings) {
               graphics.drawString(this.font, soft("gui.fracturepoint.bench.fittings"), labelX + this.fittingsColumn() * 20, this.partsY - 12, -7565438, false);
            }

            if (filter) {
               int left = Math.max(0, Respirator.filterLeft(gear));
               int percent = Math.round(100.0F * left / Math.max(1, Respirator.capacity(gear)));
               graphics.drawString(
                  this.font, soft("gui.fracturepoint.bench.filter_left", percent), this.gearX + 60 + 4, this.partsY + 4, left > 0 ? -7565438 : -11644344, false
               );
            }

            if (patches > 0) {
               graphics.drawString(this.font, soft("gui.fracturepoint.bench.patches"), labelX, this.patchesY - 12, -7565438, false);
               if (patches > 8) {
                  graphics.drawString(this.font, soft("gui.fracturepoint.bench.more_patches", patches - 8), labelX + 60, this.patchesY - 12, -11644344, false);
               }
            }
         }

         int tx = this.previewX + 6;
         int ty = this.previewY + 6;
         if (!gear.isEmpty() && ((WorkstationMenu)this.menu).canMoveSelected()) {
            PatchPlacement.Spot placed = ((WorkstationMenu)this.menu).selectedPart() == 0 ? null : this.patchSpot(((WorkstationMenu)this.menu).selectedPart());
            graphics.drawString(
               this.font, soft("gui.fracturepoint.bench.moving", this.partName(((WorkstationMenu)this.menu).selectedPart())), tx, ty, -3560853, false
            );
            MutableComponent where;
            if (((WorkstationMenu)this.menu).selectedPart() == 0) {
               float[] offset = GoggleMount.offset(gear);
               where = Component.literal(String.format(Locale.ROOT, "%+.2f, %+.2f, %+.2f", -offset[0], offset[1], offset[2]));
            } else if (((WorkstationMenu)this.menu).edit().accessorySlot(((WorkstationMenu)this.menu).selectedPart()) != null) {
               float tilt = HelmetAccessories.tilt(gear, ((WorkstationMenu)this.menu).edit().accessorySlot(((WorkstationMenu)this.menu).selectedPart()).id());
               where = Component.translatable("gui.fracturepoint.bench.fitting_tilt", new Object[]{String.format(Locale.ROOT, "%+.1f", tilt)});
            } else if (placed != null) {
               where = Component.translatable("gui.fracturepoint.bench.side." + placed.face()).append("  " + pixels(placed.x()) + ", " + pixels(placed.y()));
               if (placed.scale() < 0.999F) {
                  where.append("  ").append(Component.translatable("gui.fracturepoint.bench.shrunk", new Object[]{Math.round(placed.scale() * 100.0F)}));
               }
            } else {
               where = Component.empty();
            }

            graphics.drawString(this.font, soft(where), tx, ty + 10, -7565438, false);
            graphics.drawString(this.font, soft("gui.fracturepoint.bench.adjust_hint"), tx, ty + 20, -11644344, false);
         } else if (!gear.isEmpty()) {
            graphics.drawString(this.font, soft("gui.fracturepoint.bench.drag_hint"), tx, ty, -11644344, false);
         }
      }
   }

   public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      this.search.visible = !this.editing();
      super.render(graphics, mouseX, mouseY, partialTick);
      if (!this.editing()) {
         this.search.render(graphics, mouseX, mouseY, partialTick);
      }

      graphics.pose().pushPose();
      graphics.pose().translate(this.leftPos, this.topPos, 200.0F);

      for (BallisticsBenchScreen.Button button : this.buttons) {
         if (button.visible()) {
            button.draw(graphics, mouseX - this.leftPos, mouseY - this.topPos);
         }
      }

      graphics.pose().popPose();
      if (((WorkstationMenu)this.menu).getCarried().isEmpty()) {
         if (!this.editing()) {
            this.craftTooltips(graphics, mouseX, mouseY);
         } else {
            int spot = this.spotUnderMouse();
            if (spot >= 0) {
               this.spotTooltip(graphics, spot, mouseX, mouseY);
               return;
            }

            if (this.hoveredSlot instanceof GearEditSlots.PartSlot part && !part.hasItem()) {
               List<Component> lines = new ArrayList<>();
               lines.add(this.partName(part.part()));
               if (part.part() == 2) {
                  lines.add(soft("gui.fracturepoint.bench.filter_tip").withStyle(s -> s.withColor(9211778)));
               }

               this.fittingTakes(lines, part.part());
               graphics.renderComponentTooltip(this.font, lines, mouseX, mouseY);
            }
         }

         this.renderTooltip(graphics, mouseX, mouseY);
      }
   }

   private void craftTooltips(GuiGraphics graphics, int mouseX, int mouseY) {
      int barX = this.gridX + 63;
      if (this.isHovering(barX, this.outputY + 3, this.outputX - 9 - barX, 11, mouseX, mouseY)) {
         graphics.renderTooltip(this.font, soft("gui.fracturepoint.progress", ((WorkstationMenu)this.menu).getProgressScaled(100)), mouseX, mouseY);
      } else {
         int index = this.listIndexAt(mouseX, mouseY);
         if (index >= 0 && !this.shown.get(index).header() && mouseX < this.leftPos + this.listX + 27) {
            graphics.renderTooltip(this.font, result(this.shown.get(index).recipe()), mouseX, mouseY);
         } else if (this.picked != null && this.isHovering(this.detailX, this.listY, 36, 36, mouseX, mouseY)) {
            graphics.renderTooltip(this.font, result(this.picked), mouseX, mouseY);
         } else {
            for (int[] row : this.ingredientRows) {
               if (mouseX >= this.leftPos + this.detailX && mouseX < this.leftPos + this.detailX + this.detailW && mouseY >= row[0] && mouseY < row[0] + 18) {
                  graphics.renderTooltip(this.font, soft("gui.fracturepoint.bench.made_here"), mouseX, mouseY);
                  return;
               }
            }
         }
      }
   }

   private void fittingTakes(List<Component> lines, int part) {
      ArmorDefinition.AccessorySlot fitting = ((WorkstationMenu)this.menu).edit().accessorySlot(part);
      if (fitting != null) {
         if (!HelmetAccessories.available(((WorkstationMenu)this.menu).edit().gear(), fitting)) {
            lines.add(soft("gui.fracturepoint.bench.fitting_needs", HelmetAccessories.slotName(fitting.requires())).withStyle(s -> s.withColor(14706523)));
         }

         MutableComponent kinds = Component.empty();
         boolean first = true;

         for (String kind : fitting.accepts().keySet()) {
            if (!first) {
               kinds.append(", ");
            }

            kinds.append(HelmetAccessories.kindName(kind));
            first = false;
         }

         lines.add(soft("gui.fracturepoint.bench.fitting_takes", kinds).withStyle(s -> s.withColor(9211778)));
      }
   }

   private void spotTooltip(GuiGraphics graphics, int part, int mouseX, int mouseY) {
      List<Component> lines = new ArrayList<>();
      lines.add(this.partName(part));
      int muted = 9211778;
      ItemStack fitted = ((WorkstationMenu)this.menu).edit().parts().getItem(part);
      if (!fitted.isEmpty()) {
         lines.add(soft(fitted.getHoverName()).withStyle(s -> s.withColor(14341832)));
         ArmorDefinition.AccessorySlot fitting = ((WorkstationMenu)this.menu).edit().accessorySlot(part);
         ArmorDefinition.AccessorySlot over = fitting == null ? null : HelmetAccessories.heldBy(((WorkstationMenu)this.menu).edit().gear(), fitting);
         if (over != null) {
            lines.add(soft("gui.fracturepoint.bench.fitting_locked", HelmetAccessories.slotName(over.id())).withStyle(s -> s.withColor(muted)));
         } else {
            lines.add(soft(this.movable(part) ? "gui.fracturepoint.bench.spot_move" : "gui.fracturepoint.bench.spot_take").withStyle(s -> s.withColor(muted)));
         }
      } else {
         lines.add(soft(part == 2 ? "gui.fracturepoint.bench.filter_tip" : "gui.fracturepoint.bench.spot_empty").withStyle(s -> s.withColor(muted)));
         this.fittingTakes(lines, part);
      }

      graphics.renderComponentTooltip(this.font, lines, mouseX, mouseY);
   }

   private boolean inPreview(double mouseX, double mouseY) {
      double x = mouseX - this.leftPos - this.previewX;
      double y = mouseY - this.topPos - this.previewY;
      return this.editing() && x >= 0.0 && y >= 0.0 && x < this.previewW && y < this.previewH;
   }

   private int listIndexAt(double mouseX, double mouseY) {
      double x = mouseX - this.leftPos - this.listX;
      double y = mouseY - this.topPos - this.listY - 19.0;
      if (!this.editing() && !(x < 0.0) && !(x >= this.listW - 4) && !(y < 0.0)) {
         int row = (int)(y / 20.0);
         int index = this.listScroll + row;
         return row < this.visibleRows() && index < this.shown.size() ? index : -1;
      } else {
         return -1;
      }
   }

   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      for (BallisticsBenchScreen.Button each : this.buttons) {
         if (each.visible() && each.enabled.getAsBoolean() && each.contains(mouseX - this.leftPos, mouseY - this.topPos)) {
            each.action.run();
            click();
            return true;
         }
      }

      if (!this.editing()) {
         if (this.search.mouseClicked(mouseX, mouseY, button)) {
            this.setFocused(this.search);
            return true;
         }

         this.search.setFocused(false);
         int index = this.listIndexAt(mouseX, mouseY);
         if (index >= 0 && button == 0) {
            BallisticsBenchScreen.Row row = this.shown.get(index);
            if (row.header()) {
               this.toggle(row.key());
            } else {
               this.pick(row.recipe());
            }

            click();
            return true;
         } else {
            for (int[] row : this.ingredientRows) {
               if (button == 0
                  && row[1] >= 0
                  && mouseX >= this.leftPos + this.detailX
                  && mouseX < this.leftPos + this.detailX + this.detailW
                  && mouseY >= row[0]
                  && mouseY < row[0] + 18) {
                  this.pick(this.recipes.get(row[1]));
                  click();
                  return true;
               }
            }

            return super.mouseClicked(mouseX, mouseY, button);
         }
      } else {
         if (this.inPreview(mouseX, mouseY) && !((WorkstationMenu)this.menu).edit().gear().isEmpty()) {
            int spot = this.spotUnderMouse();
            ItemStack carried = ((WorkstationMenu)this.menu).getCarried();
            Slot slot = spot >= 0 ? this.partSlot(spot) : null;
            if (button == 0) {
               if (slot != null && !carried.isEmpty()) {
                  if (slot.mayPlace(carried)) {
                     this.slotClicked(slot, slot.index, 0, ClickType.PICKUP);
                  }

                  return true;
               }

               if (spot >= 0 && this.movable(spot)) {
                  this.select(spot);
                  this.drag = BallisticsBenchScreen.Drag.PART;
                  this.partA = 0.0;
                  this.partB = 0.0;
                  if (spot >= 7) {
                     this.grabPatch(mouseX, mouseY);
                  }

                  return true;
               }

               this.drag = BallisticsBenchScreen.Drag.ROTATE;
               this.dragMoved = false;
               return true;
            }

            if (button == 1) {
               if (slot != null && carried.isEmpty() && slot.hasItem()) {
                  this.slotClicked(slot, slot.index, 0, ClickType.PICKUP);
                  return true;
               }

               this.drag = BallisticsBenchScreen.Drag.PAN;
               this.dragMoved = false;
               return true;
            }
         }

         return super.mouseClicked(mouseX, mouseY, button);
      }
   }

   public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
      switch (this.drag) {
         case ROTATE:
            this.yaw += (float)dragX * 1.2F;
            this.pitch = Math.max(-60.0F, Math.min(60.0F, this.pitch - (float)dragY));
            if (Math.abs(dragX) + Math.abs(dragY) > 0.5) {
               this.dragMoved = true;
            }

            return true;
         case PAN:
            this.panX = Math.max(-this.previewW / 2.0F, Math.min(this.previewW / 2.0F, this.panX + (float)dragX));
            this.panY = Math.max(-this.previewH / 2.0F, Math.min(this.previewH / 2.0F, this.panY + (float)dragY));
            this.dragMoved = true;
            return true;
         case PART:
            if (((WorkstationMenu)this.menu).selectedPart() >= 7) {
               this.dragPatch(mouseX, mouseY);
            } else if (((WorkstationMenu)this.menu).edit().accessorySlot(((WorkstationMenu)this.menu).selectedPart()) != null) {
               this.dragTilt(dragY);
            } else {
               this.dragPart(dragX, dragY);
            }

            return true;
         default:
            return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
      }
   }

   public boolean mouseReleased(double mouseX, double mouseY, int button) {
      if (this.drag != BallisticsBenchScreen.Drag.NONE) {
         if (this.drag == BallisticsBenchScreen.Drag.ROTATE && !this.dragMoved && this.spotUnderMouse() < 0 && ((WorkstationMenu)this.menu).selectedPart() >= 0
            )
          {
            this.press(10 + ((WorkstationMenu)this.menu).selectedPart());
         }

         this.drag = BallisticsBenchScreen.Drag.NONE;
         this.setDragging(false);
         return true;
      } else if (button == 0 && this.inPreview(mouseX, mouseY) && !((WorkstationMenu)this.menu).getCarried().isEmpty()) {
         int spot = this.spotUnderMouse();
         Slot slot = spot >= 0 ? this.partSlot(spot) : null;
         if (slot != null && slot.mayPlace(((WorkstationMenu)this.menu).getCarried())) {
            this.slotClicked(slot, slot.index, 0, ClickType.PICKUP);
         }

         this.setDragging(false);
         return true;
      } else {
         return super.mouseReleased(mouseX, mouseY, button);
      }
   }

   public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double delta) {
      if (this.inPreview(mouseX, mouseY)) {
         this.zoom = Math.max(0.4F, Math.min(4.0F, this.zoom * (delta > 0.0 ? 1.15F : 0.86956525F)));
         return true;
      } else if (!this.editing() && this.isHovering(this.listX, this.listY, this.listW, this.listH, mouseX, mouseY)) {
         this.listScroll = Math.max(0, Math.min(Math.max(0, this.shown.size() - this.visibleRows()), this.listScroll - (int)Math.signum(delta) * 2));
         return true;
      } else {
         return super.mouseScrolled(mouseX, mouseY, scrollX, delta);
      }
   }

   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      if (!this.editing() && this.search.isFocused() && keyCode != 256) {
         this.search.keyPressed(keyCode, scanCode, modifiers);
         return true;
      } else {
         return super.keyPressed(keyCode, scanCode, modifiers);
      }
   }

   public boolean charTyped(char codePoint, int modifiers) {
      return !this.editing() && this.search.isFocused() ? this.search.charTyped(codePoint, modifiers) : super.charTyped(codePoint, modifiers);
   }

   protected void containerTick() {
      super.containerTick();
   }

   private static void outline(GuiGraphics graphics, int x, int y, int w, int h, int color) {
      graphics.fill(x, y, x + w, y + 1, color);
      graphics.fill(x, y + h - 1, x + w, y + h, color);
      graphics.fill(x, y, x + 1, y + h, color);
      graphics.fill(x + w - 1, y, x + w, y + h, color);
   }

   private static void well(GuiGraphics graphics, int x, int y, int w, int h) {
      graphics.fillGradient(x, y, x + w, y + h, -16250617, -15592432);
      graphics.fill(x, y, x + w, y + 1, -16447996);
      graphics.fill(x, y, x + 1, y + h, -16447996);
      graphics.fill(x + 1, y + h - 1, x + w, y + h, -12959947);
      graphics.fill(x + w - 1, y + 1, x + w, y + h, -12959947);
   }

   private static void panel(GuiGraphics graphics, int x, int y, int w, int h) {
      graphics.fillGradient(x, y, x + w, y + h, -14012890, -15263467);
      graphics.fillGradient(x + 2, y + 2, x + w - 2, y + 22, 352321535, 83886079);
      grain(graphics, x + 2, y + 2, w - 4, h - 4);
      outline(graphics, x, y, w, h, -16316410);
      graphics.fill(x + 1, y + 1, x + w - 1, y + 2, -12170177);
      graphics.fill(x + 1, y + 2, x + 2, y + h - 1, -13288912);
      graphics.fill(x + 1, y + h - 2, x + w - 1, y + h - 1, -15789811);
      graphics.fill(x + w - 2, y + 1, x + w - 1, y + h - 1, -15789811);
   }

   private static void sunk(GuiGraphics graphics, int x, int y, int w, int h) {
      graphics.fillGradient(x, y, x + w, y + h, -16053238, -15329260);
      grain(graphics, x + 1, y + 1, w - 2, h - 2);
      graphics.fill(x, y, x + w, y + 1, -16447996);
      graphics.fill(x, y, x + 1, y + h, -16447996);
      graphics.fill(x + 1, y + 1, x + w - 1, y + 3, 805306368);
      graphics.fill(x + 1, y + h - 1, x + w, y + h, -12894155);
      graphics.fill(x + w - 1, y + 1, x + w, y + h, -12894155);
   }

   private static void raised(GuiGraphics graphics, int x, int y, int w, int h, boolean hover, int rim) {
      graphics.fillGradient(x, y, x + w, y + h, hover ? -12564934 : -13354704, hover ? -14012634 : -14539233);
      outline(graphics, x, y, w, h, rim);
      graphics.fill(x + 1, y + 1, x + w - 1, y + 2, hover ? 1090519039 : 687865855);
      graphics.fill(x + 1, y + h - 2, x + w - 1, y + h - 1, 1342177280);
   }

   private static void tab(GuiGraphics graphics, int x, int y, int w, int h, boolean hover, boolean open) {
      graphics.fill(x + 1, y + h, x + w + 1, y + h + 1, -1879048192);
      graphics.fill(x + w, y + 1, x + w + 1, y + h, -1879048192);
      if (open) {
         graphics.fillGradient(x, y, x + w, y + h, -2507648, -5731760);
         outline(graphics, x, y, w, h, -14015980);
         graphics.fill(x + 1, y + 1, x + w - 1, y + 2, 1895825407);
         graphics.fill(x + 1, y + h - 2, x + w - 1, y + h - 1, 1073741824);
      } else {
         graphics.fillGradient(x, y, x + w, y + h, hover ? -10854062 : -12170177, hover ? -12959948 : -13881304);
         outline(graphics, x, y, w, h, hover ? -3560853 : -16119031);
         graphics.fill(x + 1, y + 1, x + w - 1, y + 2, hover ? 1627389951 : 1090519039);
         graphics.fill(x + 1, y + 2, x + 2, y + h - 2, 553648127);
         graphics.fill(x + 1, y + h - 2, x + w - 1, y + h - 1, 1610612736);
      }
   }

   private static void grain(GuiGraphics graphics, int x, int y, int w, int h) {
      if (w > 0 && h > 0) {
         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();

         for (int ty = 0; ty < h; ty += 64) {
            for (int tx = 0; tx < w; tx += 64) {
               graphics.blit(GRAIN, x + tx, y + ty, 0.0F, 0.0F, Math.min(64, w - tx), Math.min(64, h - ty), 64, 64);
            }
         }

         RenderSystem.disableBlend();
      }
   }

   final class Button {
      final int x;
      final int y;
      final int w;
      final int h;
      final Component label;
      final Runnable action;
      final BooleanSupplier enabled;
      final BooleanSupplier active;
      final BallisticsBenchScreen.Button.Style style;
      final BallisticsBenchScreen.Button.Show show;

      Button(
         int x,
         int y,
         int w,
         int h,
         Component label,
         Runnable action,
         BooleanSupplier enabled,
         BooleanSupplier active,
         BallisticsBenchScreen.Button.Style style,
         BallisticsBenchScreen.Button.Show show
      ) {
         this.x = x;
         this.y = y;
         this.w = w;
         this.h = h;
         this.label = label;
         this.action = action;
         this.enabled = enabled;
         this.active = active;
         this.style = style;
         this.show = show;
      }

      boolean visible() {
         return switch (this.show) {
            case ALWAYS -> true;
            case LIST -> !BallisticsBenchScreen.this.editing();
            case CRAFT -> !BallisticsBenchScreen.this.editing() && BallisticsBenchScreen.this.picked != null;
            case EDIT -> BallisticsBenchScreen.this.editing() && !((WorkstationMenu)BallisticsBenchScreen.this.menu).edit().gear().isEmpty();
         };
      }

      boolean contains(double mx, double my) {
         return mx >= this.x && my >= this.y && mx < this.x + this.w && my < this.y + this.h;
      }

      void draw(GuiGraphics graphics, int mx, int my) {
         boolean on = this.enabled.getAsBoolean();
         boolean hover = on && this.contains(mx, my);
         boolean lit = this.active.getAsBoolean();
         Component text = this.label;
         if (text == null) {
            text = ((WorkstationMenu)BallisticsBenchScreen.this.menu).selectedPart() >= 0
                  && ((WorkstationMenu)BallisticsBenchScreen.this.menu).canMoveSelected()
               ? BallisticsBenchScreen.soft("gui.fracturepoint.bench.next_part")
               : BallisticsBenchScreen.soft("gui.fracturepoint.bench.select_part");
         }

         int color = !on ? -11644344 : (lit ? -3560853 : (hover ? -2435384 : -7565438));
         switch (this.style) {
            case TAB:
               BallisticsBenchScreen.tab(graphics, this.x, this.y, this.w, this.h, hover, lit);
               color = lit ? -15067376 : (hover ? -1 : -2435384);
               break;
            case CHIP:
            case KEY:
               BallisticsBenchScreen.raised(graphics, this.x, this.y, this.w, this.h, hover, lit ? -3560853 : -16316410);
         }

         int tx = this.x + (this.w - BallisticsBenchScreen.this.font.width(text)) / 2;
         graphics.drawString(BallisticsBenchScreen.this.font, text, tx, this.y + (this.h - 8) / 2, color, false);
      }

      enum Show {
         ALWAYS,
         LIST,
         CRAFT,
         EDIT;
      }

      enum Style {
         TAB,
         CHIP,
         KEY;
      }
   }

   private enum Drag {
      NONE,
      ROTATE,
      PAN,
      PART;
   }

   private static final class Measure implements VertexConsumer {
      private final List<float[]> points;
      private final float[] box;

      Measure(List<float[]> points, float[] box) {
         this.points = points;
         this.box = box;
      }

      public VertexConsumer addVertex(float x, float y, float z) {
         float[] p = new float[]{x, y, z};
         if (Float.isFinite(p[0]) && Float.isFinite(p[1]) && Float.isFinite(p[2])) {
            this.points.add(p);

            for (int i = 0; i < 3; i++) {
               this.box[i] = Math.min(this.box[i], p[i]);
               this.box[i + 3] = Math.max(this.box[i + 3], p[i]);
            }

            return this;
         } else {
            return this;
         }
      }

      public VertexConsumer setColor(int r, int g, int b, int a) {
         return this;
      }

      public VertexConsumer setUv(float u, float v) {
         return this;
      }

      public VertexConsumer setUv1(int u, int v) {
         return this;
      }

      public VertexConsumer setUv2(int u, int v) {
         return this;
      }

      public VertexConsumer setNormal(float x, float y, float z) {
         return this;
      }
   }

   private record Raw(Ingredient ingredient, int count) {
   }

   record Row(String key, int count, boolean expanded, @Nullable WorkstationRecipe recipe) {
      boolean header() {
         return this.recipe == null;
      }
   }
}

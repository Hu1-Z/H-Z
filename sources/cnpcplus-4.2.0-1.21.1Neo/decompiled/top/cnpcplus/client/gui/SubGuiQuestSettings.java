package top.cnpcplus.client.gui;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.Map.Entry;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import noppes.npcs.controllers.data.Quest;
import noppes.npcs.entity.EntityNPCInterface;
import noppes.npcs.quests.QuestKill;
import noppes.npcs.quests.QuestLocation;
import noppes.npcs.quests.QuestManual;
import noppes.npcs.shared.client.gui.components.GuiButtonNop;
import noppes.npcs.shared.client.gui.components.GuiCustomScrollNop;
import noppes.npcs.shared.client.gui.components.GuiSliderNop;
import noppes.npcs.shared.client.gui.components.GuiTextFieldNop;
import noppes.npcs.shared.client.gui.listeners.ICustomScrollListener;
import noppes.npcs.shared.client.gui.listeners.IGuiInterface;
import noppes.npcs.shared.client.gui.listeners.ISliderListener;
import noppes.npcs.shared.client.gui.listeners.ITextfieldListener;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import top.cnpcplus.quest.CraftStation;
import top.cnpcplus.quest.QuestAreaKill;
import top.cnpcplus.quest.QuestCraft;
import top.cnpcplus.quest.QuestExplore;
import top.cnpcplus.text.client.PlayerTextPreview;

public final class SubGuiQuestSettings extends GuiQuestPanel implements ITextfieldListener, ISliderListener, ICustomScrollListener {
   private final Quest quest;
   private GuiCustomScrollNop candidatesScroll;
   private List<SubGuiQuestSettings.Candidate> candidates = List.of();
   private LivingEntity nearbyPreview;
   private GuiTextFieldNop selectedTargetField;
   private int selectedCraftSlot;
   private int selectedTargetRow;
   private String targetSearch = "";
   private final List<String> visibleTargetKeys = new ArrayList<>(3);
   private final List<SubGuiQuestSettings.Candidate> visibleCandidates = new ArrayList<>();
   private final List<GuiQuestItemSlotButton> craftSlotButtons = new ArrayList<>(9);
   private final List<SubGuiQuestSettings.StationIconButton> stationIconButtons = new ArrayList<>(CraftStation.values().length);
   private final List<SubGuiQuestSettings.RecipeRowButton> recipeRowButtons = new ArrayList<>(6);
   private final List<QuestCraftRecipe> visibleRecipes = new ArrayList<>();
   private CraftStation selectedStation = CraftStation.WORKBENCH;
   private QuestCraftRecipe selectedRecipe;
   private String recipeSearch = "";
   private int recipeScrollOffset;
   private boolean draggingRecipeScrollbar;
   private boolean requestedRecipeLists;

   public SubGuiQuestSettings(Quest quest) {
      this.quest = quest;
      if (quest.type == 6) {
         this.imageWidth = 600;
         this.imageHeight = 340;
      } else if (quest.type == 2) {
         this.imageWidth = 560;
         this.imageHeight = 300;
      } else if (quest.type == 4) {
         this.imageWidth = 560;
         this.imageHeight = 320;
      } else if (quest.type == 5) {
         this.imageWidth = 360;
         this.imageHeight = 230;
      } else if (quest.type == 7) {
         this.imageWidth = 380;
         this.imageHeight = 320;
      } else {
         this.imageWidth = 350;
         this.imageHeight = 220;
      }

      if (quest.type == 6) {
         QuestCraft craft = (QuestCraft)quest.questInterface;

         for (int i = 0; i < 9; i++) {
            if (craft.configured(i)) {
               this.selectedCraftSlot = i;
               break;
            }
         }

         if (craft.configured(this.selectedCraftSlot)) {
            this.selectedStation = CraftStation.byKey(craft.stations[this.selectedCraftSlot]);
            this.selectedRecipe = new QuestCraftRecipe(
               craft.stations[this.selectedCraftSlot],
               craft.recipeIds[this.selectedCraftSlot],
               craft.recipeName(this.selectedCraftSlot),
               craft.outputs[this.selectedCraftSlot],
               List.of()
            );
         }
      }
   }

   @Override
   public void init() {
      super.init();
      this.draggingRecipeScrollbar = false;
      if (this.quest.type == 6) {
         this.setupCraft((QuestCraft)this.quest.questInterface);
      } else if (this.quest.type == 7) {
         this.setupExplore((QuestExplore)this.quest.questInterface);
      } else if (this.quest.type == 3) {
         this.setupLocation((QuestLocation)this.quest.questInterface);
      } else if (this.quest.type == 5) {
         this.setupManual();
      } else {
         this.setupTargets();
      }
   }

   private void setupCraft(QuestCraft craft) {
      if (!this.requestedRecipeLists) {
         this.requestedRecipeLists = true;
         QuestCraftRecipeCatalog.requestMissingLists();
      }

      this.craftSlotButtons.clear();
      this.stationIconButtons.clear();
      this.recipeRowButtons.clear();

      for (int i = 0; i < 9; i++) {
         GuiQuestItemSlotButton slot = new GuiQuestItemSlotButton(
            this,
            30 + i,
            this.guiLeft + 20 + i % 3 * 32,
            this.guiTop + 55 + i / 3 * 32,
            QuestCraft.previewStack(craft.outputs[i], craft.required[i]),
            Component.translatable("cnpcplus.quest.craft.recipe.empty_slot", new Object[]{i + 1})
         );
         slot.setSelected(i == this.selectedCraftSlot);
         this.addButton(slot);
         this.craftSlotButtons.add(slot);
      }

      boolean hasRecipe = craft.configured(this.selectedCraftSlot);
      this.addTextField(new GuiTextFieldNop(0, this, this.guiLeft + 20, this.guiTop + 245, 112, 20, Integer.toString(craft.required[this.selectedCraftSlot])));
      this.getTextField(0).numbersOnly = true;
      this.getTextField(0).setMinMaxDefault(1, 1000000, 1);
      this.getTextField(0).enabled = hasRecipe;

      for (int i = 0; i < CraftStation.values().length; i++) {
         CraftStation station = CraftStation.values()[i];
         SubGuiQuestSettings.StationIconButton icon = new SubGuiQuestSettings.StationIconButton(
            this, 200 + i, this.guiLeft + 168 + i % 6 * 32, this.guiTop + 38 + i / 6 * 28, station
         );
         icon.setSelected(station == this.selectedStation);
         this.addButton(icon);
         this.stationIconButtons.add(icon);
      }

      NativeSearchField searchField = new NativeSearchField(90, this, this.guiLeft + 168, this.guiTop + 96, 246, this.recipeSearch);
      searchField.setMaxLength(128);
      searchField.setHint(Component.translatable("cnpcplus.quest.craft.recipe.search"));
      searchField.setResponder(value -> {
         this.recipeSearch = value;
         this.recipeScrollOffset = 0;
         this.refreshRecipeList();
      });
      this.addTextField(searchField);

      for (int i = 0; i < 6; i++) {
         SubGuiQuestSettings.RecipeRowButton row = new SubGuiQuestSettings.RecipeRowButton(
            this, 300 + i, this.guiLeft + 168, this.guiTop + 126 + i * 27, 246, 24
         );
         row.visible = false;
         this.addButton(row);
         this.recipeRowButtons.add(row);
      }

      this.addButton(new GuiButtonNop(this, 20, this.guiLeft + 20, this.guiTop + 274, 112, 20, "cnpcplus.quest.craft.recipe.clear"));
      this.addButton(new GuiButtonNop(this, 21, this.guiLeft + this.imageWidth - 86, this.guiTop + this.imageHeight - 28, 74, 20, "gui.done"));
      this.refreshRecipeList();
   }

   private void setupTargets() {
      if (this.quest.type == 4) {
         QuestAreaKill area = (QuestAreaKill)this.quest.questInterface;
         this.addCoordinateFields(new int[]{area.x1, area.y1, area.z1, area.x2, area.y2, area.z2}, 6, 10, 42, 34);
      }

      Map<String, Integer> targets = this.targetMap();
      this.visibleTargetKeys.clear();
      int rowTop = this.quest.type == 4 ? 148 : 82;
      int rowCount = 0;

      for (Entry<String, Integer> entry : targets.entrySet()) {
         if (rowCount == 3) {
            break;
         }

         this.addTargetRow(rowCount, entry.getKey(), entry.getValue(), rowTop);
         this.visibleTargetKeys.add(entry.getKey());
         rowCount++;
      }

      while (rowCount < 3) {
         this.addTargetRow(rowCount++, "", 1, rowTop);
      }

      this.candidates = this.getCandidates();
      NativeSearchField searchField = new NativeSearchField(90, this, this.guiLeft + this.imageWidth - 202, this.guiTop + 42, 188, this.targetSearch);
      searchField.setMaxLength(128);
      searchField.setHint(Component.translatable("cnpcplus.quest.targets.search"));
      searchField.setResponder(value -> {
         this.targetSearch = value;
         this.refreshCandidateList();
      });
      this.addTextField(searchField);
      this.candidatesScroll = new GuiCustomScrollNop(this, 0);
      this.candidatesScroll.disabledSearch();
      this.candidatesScroll.setSize(188, this.quest.type == 4 ? 116 : 100);
      this.candidatesScroll.guiLeft = this.guiLeft + this.imageWidth - 202;
      this.candidatesScroll.guiTop = this.guiTop + 66;
      this.addScroll(this.candidatesScroll);
      this.refreshCandidateList();
      this.addButton(new GuiButtonNop(this, 21, this.guiLeft + this.imageWidth - 86, this.guiTop + this.imageHeight - 28, 74, 20, "gui.done"));
   }

   private void setupManual() {
      Map<String, Integer> targets = this.targetMap();
      this.visibleTargetKeys.clear();
      int rowCount = 0;

      for (Entry<String, Integer> entry : targets.entrySet()) {
         if (rowCount == 3) {
            break;
         }

         this.addTargetRow(rowCount, entry.getKey(), entry.getValue(), 82);
         this.visibleTargetKeys.add(entry.getKey());
         rowCount++;
      }

      while (rowCount < 3) {
         this.addTargetRow(rowCount++, "", 1, 82);
      }

      this.addButton(new GuiButtonNop(this, 21, this.guiLeft + this.imageWidth - 86, this.guiTop + this.imageHeight - 28, 74, 20, "gui.done"));
   }

   private void addTargetRow(int row, String name, int amount, int rowTop) {
      int y = this.guiTop + rowTop + row * 25;
      int countX = this.quest.type != 2 && this.quest.type != 4 ? 236 : this.imageWidth - 274;
      int nameWidth = this.quest.type != 2 && this.quest.type != 4 ? 212 : countX - 42;
      this.addTextField(new GuiTextFieldNop(row, this, this.guiLeft + 18, y, nameWidth, 20, name));
      this.addTextField(new GuiTextFieldNop(row + 3, this, this.guiLeft + countX, y, 54, 20, Integer.toString(amount)));
      this.getTextField(row + 3).numbersOnly = true;
      this.getTextField(row + 3).setMinMaxDefault(1, Integer.MAX_VALUE, 1);
   }

   private Map<String, Integer> targetMap() {
      return this.quest.type == 5 ? ((QuestManual)this.quest.questInterface).manuals : ((QuestKill)this.quest.questInterface).targets;
   }

   private List<SubGuiQuestSettings.Candidate> getCandidates() {
      ArrayList<SubGuiQuestSettings.Candidate> result = new ArrayList<>();
      LocalPlayer player = Minecraft.getInstance().player;
      ClientLevel level = Minecraft.getInstance().level;
      if (player != null && level != null) {
         result.add(new SubGuiQuestSettings.Candidate(I18n.get("cnpcplus.quest.target.player", new Object[0]), "Player", player));
         AABB nearby = player.getBoundingBox().inflate(128.0);
         HashSet<String> entityTypes = new HashSet<>();
         HashSet<String> npcNames = new HashSet<>();

         for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, nearby)) {
            if (entity != player && entity.isAlive() && !(entity.distanceToSqr(player) > 16384.0)) {
               if (entity instanceof EntityNPCInterface npc) {
                  String name = npc.getName().getString();
                  if (!name.isBlank() && npcNames.add(name)) {
                     CompoundTag snapshot = npc.writeSpawnData().copy();
                     snapshot.putString("CNPCPlusPreviewType", BuiltInRegistries.ENTITY_TYPE.getKey(npc.getType()).toString());
                     result.add(
                        new SubGuiQuestSettings.Candidate(I18n.get("cnpcplus.quest.target.npc", new Object[]{name}), name, PlayerTextPreview.npc(snapshot))
                     );
                  }
               } else {
                  ResourceLocation key = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
                  if (key != null && entityTypes.add(key.toString())) {
                     result.add(new SubGuiQuestSettings.Candidate(key.toString(), key.toString(), entity));
                  }
               }
            }
         }

         return result;
      } else {
         return result;
      }
   }

   private void refreshCandidateList() {
      if (this.candidatesScroll != null) {
         String query = this.targetSearch.trim().toLowerCase(Locale.ROOT);
         this.visibleCandidates.clear();

         for (SubGuiQuestSettings.Candidate candidate : this.candidates) {
            if (query.isEmpty() || candidate.label().toLowerCase(Locale.ROOT).contains(query) || candidate.value().toLowerCase(Locale.ROOT).contains(query)) {
               this.visibleCandidates.add(candidate);
            }
         }

         this.candidatesScroll.setUnsortedList(this.visibleCandidates.stream().map(candidatex -> candidatex.label().replace("%", "%%")).toList());
      }
   }

   private void saveTargets() {
      TreeMap<String, Integer> updated = new TreeMap<>(this.targetMap());
      updated.keySet().removeAll(this.visibleTargetKeys);
      this.visibleTargetKeys.clear();

      for (int i = 0; i < 3; i++) {
         String name = this.getTextField(i).getValue().trim();
         int amount = Math.max(1, this.getTextField(i + 3).getInteger());
         if (!name.isEmpty()) {
            updated.put(name, amount);
            this.visibleTargetKeys.add(name);
         }
      }

      if (this.quest.type == 5) {
         ((QuestManual)this.quest.questInterface).manuals = updated;
      } else if (this.quest.type == 4) {
         QuestAreaKill area = (QuestAreaKill)this.quest.questInterface;
         area.targets = updated;
         area.refreshTargets();
      } else {
         ((QuestKill)this.quest.questInterface).targets = updated;
      }
   }

   private void setupExplore(QuestExplore explore) {
      int[] values = new int[]{explore.x1, explore.y1, explore.z1, explore.x2, explore.y2, explore.z2, explore.requiredPercent, explore.viewDistance};
      this.addCoordinateFields(values, 6, 0, 42, 34);
      GuiSliderNop percent = new GuiSliderNop(this, 6, this.guiLeft + 22, this.guiTop + 142, 190, 20, (explore.requiredPercent - 1) / 79.0F);
      percent.setString(explore.requiredPercent + "%");
      this.addSlider(percent);
      this.addTextField(new GuiTextFieldNop(7, this, this.guiLeft + 278, this.guiTop + 142, 68, 20, Integer.toString(explore.viewDistance)));
      this.getTextField(7).numbersOnly = true;
      this.getTextField(7).setMinMaxDefault(1, 128, 16);
      this.addTextField(new GuiTextFieldNop(8, this, this.guiLeft + 22, this.guiTop + 188, this.imageWidth - 44, 20, explore.getProgressText()));
      this.getTextField(8).setMaxLength(64);
      this.addButton(new GuiButtonNop(this, 22, this.guiLeft + 22, this.guiTop + 228, 250, 20, explore.coverageModeKey()));
      this.addButton(new GuiButtonNop(this, 23, this.guiLeft + 280, this.guiTop + 228, 78, 20, "cnpcplus.quest.explore.coverage.help"));
      this.addButton(new GuiButtonNop(this, 21, this.guiLeft + this.imageWidth - 86, this.guiTop + 292, 74, 20, "gui.done"));
   }

   private void setupLocation(QuestLocation location) {
      String[] values = new String[]{location.location, location.location2, location.location3};

      for (int i = 0; i < values.length; i++) {
         this.addTextField(new GuiTextFieldNop(i, this, this.guiLeft + 18, this.guiTop + 68 + i * 34, this.imageWidth - 36, 20, values[i]));
      }

      this.addButton(new GuiButtonNop(this, 21, this.guiLeft + this.imageWidth - 86, this.guiTop + 184, 74, 20, "gui.done"));
   }

   private void addCoordinateFields(int[] values, int count, int firstId, int top, int rowGap) {
      boolean compact = this.quest.type == 4;
      int step = compact ? 82 : 108;

      for (int i = 0; i < count; i++) {
         int col = i < 6 ? i % 3 : i - 6;
         int row = i < 6 ? i / 3 : 2;
         int x = this.guiLeft + (i < 6 ? 22 + col * step : 22 + col * 158);
         int y = this.guiTop + top + row * rowGap;
         int id = firstId + i;
         this.addTextField(new GuiTextFieldNop(id, this, x + (i < 6 ? 26 : 36), y, compact ? 50 : 72, 20, Integer.toString(values[i])));
         this.getTextField(id).setFilter(QuestExplore::coordinateInputAllowed);
      }
   }

   public void unFocused(GuiTextFieldNop field) {
      int id = field.id;
      if (this.quest.type == 6 && id == 0) {
         QuestCraft craft = (QuestCraft)this.quest.questInterface;
         if (field.isInteger()) {
            craft.required[this.selectedCraftSlot] = Math.max(1, Math.min(1000000, field.getInteger()));
         }
      } else if (this.quest.type == 3 && id >= 0 && id < 3) {
         QuestLocation location = (QuestLocation)this.quest.questInterface;
         if (id == 0) {
            location.location = field.getValue();
         } else if (id == 1) {
            location.location2 = field.getValue();
         } else {
            location.location3 = field.getValue();
         }
      } else if ((this.quest.type == 2 || this.quest.type == 4 || this.quest.type == 5) && id >= 0 && id < 6) {
         this.saveTargets();
      } else if ((this.quest.type == 2 || this.quest.type == 4) && id == 90) {
         this.targetSearch = field.getValue();
      } else if (this.quest.type == 7 && id == 7 && field.isInteger()) {
         ((QuestExplore)this.quest.questInterface).viewDistance = Math.max(1, Math.min(128, field.getInteger()));
      } else if (this.quest.type == 7 && id == 8) {
         ((QuestExplore)this.quest.questInterface).setProgressText(field.getValue());
      } else if (field.isInteger() && (this.quest.type == 4 && id >= 10 && id < 16 || this.quest.type == 7 && id >= 0 && id < 6)) {
         int value = field.getInteger();
         if (this.quest.type == 4) {
            setCoordinate((QuestAreaKill)this.quest.questInterface, id - 10, value);
         } else {
            setExplore((QuestExplore)this.quest.questInterface, id, value);
         }
      }
   }

   private static void setCoordinate(QuestAreaKill q, int id, int value) {
      switch (id) {
         case 0:
            q.x1 = value;
            break;
         case 1:
            q.y1 = value;
            break;
         case 2:
            q.z1 = value;
            break;
         case 3:
            q.x2 = value;
            break;
         case 4:
            q.y2 = value;
            break;
         case 5:
            q.z2 = value;
      }
   }

   private static void setExplore(QuestExplore q, int id, int value) {
      switch (id) {
         case 0:
            q.x1 = value;
            break;
         case 1:
            q.y1 = value;
            break;
         case 2:
            q.z1 = value;
            break;
         case 3:
            q.x2 = value;
            break;
         case 4:
            q.y2 = value;
            break;
         case 5:
            q.z2 = value;
            break;
         case 6:
            q.requiredPercent = value;
            break;
         case 7:
            q.viewDistance = value;
      }
   }

   private void refreshRecipeList() {
      if (this.quest.type == 6 && this.selectedStation != null) {
         QuestCraft craft = (QuestCraft)this.quest.questInterface;
         if (craft.configured(this.selectedCraftSlot)) {
            for (QuestCraftRecipe recipe : QuestCraftRecipeCatalog.recipes(craft.stations[this.selectedCraftSlot])) {
               if (recipe.id().equals(craft.recipeIds[this.selectedCraftSlot])) {
                  this.selectedRecipe = recipe;
                  break;
               }
            }
         }

         String query = this.recipeSearch.trim().toLowerCase(Locale.ROOT);
         this.visibleRecipes.clear();

         for (QuestCraftRecipe recipe : QuestCraftRecipeCatalog.recipes(this.selectedStation.key)) {
            if (query.isEmpty()
               || recipe.name().toLowerCase(Locale.ROOT).contains(query)
               || recipe.id().toLowerCase(Locale.ROOT).contains(query)
               || recipe.output().getHoverName().getString().toLowerCase(Locale.ROOT).contains(query)) {
               this.visibleRecipes.add(recipe);
            }
         }

         this.recipeScrollOffset = Math.max(0, Math.min(this.recipeScrollOffset, Math.max(0, this.visibleRecipes.size() - 6)));

         for (int i = 0; i < this.recipeRowButtons.size(); i++) {
            int index = this.recipeScrollOffset + i;
            SubGuiQuestSettings.RecipeRowButton row = this.recipeRowButtons.get(i);
            row.visible = index < this.visibleRecipes.size();
            QuestCraftRecipe recipe = row.visible ? this.visibleRecipes.get(index) : null;
            boolean selected = recipe != null
               && this.selectedRecipe != null
               && this.selectedRecipe.station().equals(recipe.station())
               && this.selectedRecipe.id().equals(recipe.id());
            row.setRecipe(recipe, selected);
         }

         this.updateStationIcons();
      }
   }

   private void updateCraftSlotButtons() {
      QuestCraft craft = (QuestCraft)this.quest.questInterface;

      for (int i = 0; i < this.craftSlotButtons.size(); i++) {
         this.craftSlotButtons.get(i).setItem(QuestCraft.previewStack(craft.outputs[i], craft.required[i]));
         this.craftSlotButtons.get(i).setSelected(i == this.selectedCraftSlot);
      }
   }

   private void updateStationIcons() {
      for (SubGuiQuestSettings.StationIconButton button : this.stationIconButtons) {
         button.setSelected(button.station == this.selectedStation);
      }
   }

   public static void refreshCraftRecipes() {
      if (Minecraft.getInstance().screen instanceof IGuiInterface parent
         && parent.getSubGui() instanceof SubGuiQuestSettings settings
         && settings.quest.type == 6) {
         settings.refreshRecipeList();
      }
   }

   public void buttonEvent(GuiButtonNop button) {
      GuiTextFieldNop.unfocus();
      if (this.quest.type == 6 && button.id >= 30 && button.id < 39) {
         this.selectedCraftSlot = button.id - 30;
         QuestCraft craft = (QuestCraft)this.quest.questInterface;
         if (craft.configured(this.selectedCraftSlot)) {
            this.selectedStation = CraftStation.byKey(craft.stations[this.selectedCraftSlot]);
            this.selectedRecipe = new QuestCraftRecipe(
               craft.stations[this.selectedCraftSlot],
               craft.recipeIds[this.selectedCraftSlot],
               craft.recipeName(this.selectedCraftSlot),
               craft.outputs[this.selectedCraftSlot],
               List.of()
            );
         } else {
            this.selectedRecipe = null;
         }

         this.recipeScrollOffset = 0;
         this.init();
      } else if (this.quest.type == 6 && button.id >= 200 && button.id < 200 + CraftStation.values().length) {
         this.selectedStation = CraftStation.values()[button.id - 200];
         this.recipeScrollOffset = 0;
         this.refreshRecipeList();
      } else if (this.quest.type == 6 && button.id >= 300 && button.id < 306) {
         int index = this.recipeScrollOffset + button.id - 300;
         if (index < this.visibleRecipes.size()) {
            this.selectedRecipe = this.visibleRecipes.get(index);
            ((QuestCraft)this.quest.questInterface)
               .setRecipe(
                  this.selectedCraftSlot, this.selectedRecipe.station(), this.selectedRecipe.id(), this.selectedRecipe.name(), this.selectedRecipe.output()
               );
            this.getTextField(0).enabled = true;
            this.updateCraftSlotButtons();
            this.refreshRecipeList();
         }
      } else if (this.quest.type == 6 && button.id == 20) {
         ((QuestCraft)this.quest.questInterface).clearRecipe(this.selectedCraftSlot);
         this.selectedRecipe = null;
         this.getTextField(0).enabled = false;
         this.updateCraftSlotButtons();
         this.refreshRecipeList();
      } else if (this.quest.type == 7 && button.id == 22) {
         GuiTextFieldNop.unfocus();
         QuestExplore explore = (QuestExplore)this.quest.questInterface;
         explore.horizontalCoverage = !explore.horizontalCoverage;
         button.setDisplayText(explore.coverageModeKey());
      } else if (this.quest.type == 7 && button.id == 23) {
         GuiTextFieldNop.unfocus();
         this.setSubGui(new SubGuiQuestExploreCoverageHelp());
      } else if (button.id == 21) {
         if (this.quest.type == 7) {
            GuiTextFieldNop.unfocus();
         }

         if (this.quest.type == 2 || this.quest.type == 4 || this.quest.type == 5) {
            this.saveTargets();
         }

         if (this.quest.type == 4) {
            ((QuestAreaKill)this.quest.questInterface).normalize();
         } else if (this.quest.type == 7) {
            ((QuestExplore)this.quest.questInterface).normalize();
         }

         this.close();
      }
   }

   public void mouseDragged(GuiSliderNop slider) {
      int percent = Math.max(1, Math.min(80, 1 + Math.round(slider.sliderValue * 79.0F)));
      ((QuestExplore)this.quest.questInterface).requiredPercent = percent;
      slider.setString(percent + "%");
   }

   public void mousePressed(GuiSliderNop slider) {
   }

   public void mouseReleased(GuiSliderNop slider) {
   }

   @Override
   public boolean mouseClicked(double x, double y, int button) {
      if (this.hasSubGui()) {
         return super.mouseClicked(x, y, button);
      }

      boolean handled = super.mouseClicked(x, y, button);
      x = this.panelX(x);
      y = this.panelY(y);
      if (this.quest.type == 6 && button == 0 && x >= this.guiLeft + 416 && x < this.guiLeft + 422 && y >= this.guiTop + 126 && y < this.guiTop + 288) {
         this.draggingRecipeScrollbar = true;
         this.updateRecipeScrollFromMouse(y);
         return true;
      }

      if ((this.quest.type == 2 || this.quest.type == 4 || this.quest.type == 5)
         && GuiTextFieldNop.isAnyActive()
         && GuiTextFieldNop.getActive().id >= 0
         && GuiTextFieldNop.getActive().id < 3) {
         this.selectedTargetField = GuiTextFieldNop.getActive();
         this.selectedTargetRow = this.selectedTargetField.id;
      }

      return handled;
   }

   @Override
   public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
      if (this.hasSubGui()) {
         return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
      } else if (this.quest.type == 6 && this.draggingRecipeScrollbar) {
         this.updateRecipeScrollFromMouse(this.panelY(mouseY));
         return true;
      } else {
         return this.getTextField(90) instanceof NativeSearchField search && search.isFocused()
            ? search.mouseDragged(this.panelX(mouseX), this.panelY(mouseY), button, dragX, dragY)
            : super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
      }
   }

   @Override
   public boolean mouseReleased(double mouseX, double mouseY, int button) {
      this.draggingRecipeScrollbar = false;
      return super.mouseReleased(mouseX, mouseY, button);
   }

   private void updateRecipeScrollFromMouse(double mouseY) {
      int maxOffset = Math.max(0, this.visibleRecipes.size() - 6);
      if (maxOffset != 0) {
         int thumbHeight = Math.max(24, 972 / this.visibleRecipes.size());
         double fraction = Math.max(0.0, Math.min(1.0, (mouseY - this.guiTop - 126.0 - thumbHeight / 2.0) / (162 - thumbHeight)));
         this.recipeScrollOffset = (int)Math.round(fraction * maxOffset);
         this.refreshRecipeList();
      }
   }

   @Override
   public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
      double delta = vertical != 0.0 ? vertical : horizontal;
      if (!this.hasSubGui()
         && this.quest.type == 6
         && this.panelX(mouseX) >= this.guiLeft + 168
         && this.panelX(mouseX) < this.guiLeft + 422
         && this.panelY(mouseY) >= this.guiTop + 126
         && this.panelY(mouseY) < this.guiTop + 288
         && !this.visibleRecipes.isEmpty()) {
         this.recipeScrollOffset = Math.max(0, Math.min(Math.max(0, this.visibleRecipes.size() - 6), this.recipeScrollOffset - (delta > 0.0 ? 1 : -1)));
         this.refreshRecipeList();
         return true;
      } else {
         return super.mouseScrolled(mouseX, mouseY, horizontal, vertical);
      }
   }

   public void scrollClicked(double x, double y, int button, GuiCustomScrollNop scroll) {
      int index = scroll.getSelectedIndex();
      if (scroll == this.candidatesScroll && index >= 0 && index < this.visibleCandidates.size()) {
         SubGuiQuestSettings.Candidate candidate = this.visibleCandidates.get(index);
         int row = this.selectedTargetField != null ? this.selectedTargetField.id : this.selectedTargetRow;
         if (this.getTextField(row).getValue().isBlank()) {
            for (int i = 0; i < 3; i++) {
               if (this.getTextField(i).getValue().isBlank()) {
                  row = i;
                  break;
               }
            }
         }

         this.selectedTargetRow = row;
         this.selectedTargetField = this.getTextField(row);
         this.selectedTargetField.setValue(candidate.value());
         this.saveTargets();
         this.nearbyPreview = candidate.preview();
      }
   }

   public void scrollDoubleClicked(String selected, GuiCustomScrollNop scroll) {
      this.scrollClicked(0.0, 0.0, 0, scroll);
   }

   private void drawRecipePreview(GuiGraphics graphics, QuestCraftRecipe recipe, int mouseX, int mouseY) {
      int cell = 22;
      boolean brewing = recipe.station().equals("brewing");
      boolean smelting = recipe.station().equals("furnace") || recipe.station().equals("blast_furnace") || recipe.station().equals("smoker");
      int columns = recipe.columns();
      int rows = recipe.rows();
      int gridWidth = columns * cell;
      int gridHeight = brewing ? cell * 2 + 14 : (smelting ? cell * 2 + 8 : rows * cell);
      int outputCount = brewing ? 3 : 1;
      int outputWidth = outputCount == 3 ? outputCount * cell : 36;
      int arrowWidth = 14;
      int gap = 6;
      int contentWidth = gridWidth + gap + arrowWidth + gap + outputWidth;
      int startX = this.guiLeft + 428 + Math.max(3, (166 - contentWidth) / 2);
      int previewHeight = Math.max(gridHeight, outputCount == 3 ? gridHeight : 36);
      int startY = this.guiTop + 126 + (132 - previewHeight) / 2;

      for (int i = 0; i < columns * rows; i++) {
         int x;
         int y;
         if (brewing) {
            if (i == 1) {
               x = startX + cell;
               y = startY;
            } else {
               if (i < 3) {
                  continue;
               }

               int bottle = i - 3;
               x = startX + bottle * cell;
               y = startY + cell + 7 + (bottle == 1 ? 7 : 0);
            }
         } else if (smelting) {
            x = startX;
            y = startY + i * (cell + 8);
         } else {
            x = startX + i % columns * cell;
            y = startY + i / columns * cell;
         }

         graphics.fill(x, y, x + cell, y + cell, -14341587);
         graphics.fill(x + 1, y + 1, x + cell - 1, y + cell - 1, -7631989);
         ItemStack input = recipe.inputAt(i);
         if (!input.isEmpty()) {
            graphics.pose().pushPose();
            graphics.pose().translate(x + cell / 2.0F, y + cell / 2.0F, 0.0F);
            graphics.pose().scale(1.25F, 1.25F, 1.0F);
            graphics.renderItem(input, -8, -8);
            graphics.renderItemDecorations(this.font, input, -8, -8);
            graphics.pose().popPose();
            if (mouseX >= x && mouseX < x + cell && mouseY >= y && mouseY < y + cell) {
               graphics.renderTooltip(this.font, input, mouseX, mouseY);
            }
         }
      }

      int arrowX = startX + gridWidth + gap;
      graphics.drawString(this.font, "→", arrowX + 2, startY + previewHeight / 2 - 4, -6246, false);
      int outputX = arrowX + arrowWidth + gap;

      for (int i = 0; i < outputCount; i++) {
         int size = outputCount == 3 ? cell : 36;
         int x = outputX + i * cell;
         int y = outputCount == 3 ? startY + cell + 7 + (i == 1 ? 7 : 0) : startY + (previewHeight - size) / 2;
         graphics.fill(x - 1, y - 1, x + size + 1, y + size + 1, -2636678);
         graphics.fill(x, y, x + size, y + size, -11184811);
         graphics.fill(x + 1, y + 1, x + size - 1, y + size - 1, -7631989);
         ItemStack output = QuestCraft.previewStack(recipe.previewOutputAt(i), ((QuestCraft)this.quest.questInterface).required[this.selectedCraftSlot]);
         if (!output.isEmpty()) {
            graphics.pose().pushPose();
            graphics.pose().translate(x + size / 2.0F, y + size / 2.0F, 0.0F);
            graphics.pose().scale(outputCount == 3 ? 1.25F : 1.4F, outputCount == 3 ? 1.25F : 1.4F, 1.0F);
            graphics.renderItem(output, -8, -8);
            graphics.renderItemDecorations(this.font, output, -8, -8);
            graphics.pose().popPose();
            if (mouseX >= x && mouseX < x + size && mouseY >= y && mouseY < y + size) {
               graphics.renderTooltip(this.font, output, mouseX, mouseY);
            }
         }
      }

      int detailsY = smelting ? 250 : 267;
      String name = this.font.plainSubstrByWidth(recipe.name(), 156);
      graphics.drawString(this.font, name, this.guiLeft + 433, this.guiTop + detailsY, -1118482, false);
      graphics.drawString(
         this.font,
         I18n.get("cnpcplus.quest.craft.recipe.identity", new Object[]{recipe.id()}),
         this.guiLeft + 433,
         this.guiTop + detailsY + 12,
         -3750202,
         false
      );
      if (smelting) {
         ItemStack fuel = recipe.inputAt(1);
         String fuelText = fuel.isEmpty()
            ? I18n.get(
               recipe.genericFuelAllowed() ? "cnpcplus.quest.craft.recipe.fuel.unspecified" : "cnpcplus.quest.craft.recipe.fuel.unavailable", new Object[0]
            )
            : I18n.get("cnpcplus.quest.craft.recipe.fuel.specified", new Object[]{fuel.getHoverName().getString()});
         graphics.drawString(this.font, this.font.plainSubstrByWidth(fuelText, 156), this.guiLeft + 433, this.guiTop + detailsY + 24, -1912160, false);
         String genericFuelText = I18n.get(
            recipe.genericFuelAllowed() ? "cnpcplus.quest.craft.recipe.fuel.generic_allowed" : "cnpcplus.quest.craft.recipe.fuel.generic_disabled",
            new Object[0]
         );
         graphics.drawString(this.font, this.font.plainSubstrByWidth(genericFuelText, 156), this.guiLeft + 433, this.guiTop + detailsY + 36, -3750202, false);
      }
   }

   @Override
   protected void renderPanel(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      super.renderPanel(graphics, mouseX, mouseY, partialTick);
      if (this.quest.type == 6) {
         QuestCraft craft = (QuestCraft)this.quest.questInterface;
         graphics.drawString(this.font, I18n.get("cnpcplus.quest.craft.title", new Object[0]), this.guiLeft + 12, this.guiTop + 10, 2105376, false);
         graphics.drawString(this.font, I18n.get("cnpcplus.quest.craft.recipe.output", new Object[0]), this.guiLeft + 20, this.guiTop + 36, 5592405, false);
         graphics.vLine(this.guiLeft + 152, this.guiTop + 31, this.guiTop + 298, -6250336);
         graphics.drawString(this.font, I18n.get("cnpcplus.quest.craft.recipe.station", new Object[0]), this.guiLeft + 168, this.guiTop + 22, 5592405, false);
         graphics.drawString(this.font, I18n.get("cnpcplus.quest.craft.recipe.list", new Object[0]), this.guiLeft + 168, this.guiTop + 115, 5592405, false);
         graphics.drawString(this.font, I18n.get("cnpcplus.quest.craft.recipe.preview", new Object[0]), this.guiLeft + 428, this.guiTop + 115, 5592405, false);
         graphics.drawString(
            this.font,
            I18n.get("cnpcplus.quest.craft.selected", new Object[]{this.selectedCraftSlot + 1}),
            this.guiLeft + 20,
            this.guiTop + 158,
            5592405,
            false
         );
         graphics.drawString(this.font, I18n.get("cnpcplus.quest.craft.recipe.required", new Object[0]), this.guiLeft + 20, this.guiTop + 222, 5592405, false);
         graphics.drawWordWrap(this.font, Component.translatable("cnpcplus.quest.craft.overview.help"), this.guiLeft + 20, this.guiTop + 182, 122, 6842472);
         int previewBottom = this.selectedRecipe == null
               || !this.selectedRecipe.station().equals("furnace")
                  && !this.selectedRecipe.station().equals("blast_furnace")
                  && !this.selectedRecipe.station().equals("smoker")
            ? 288
            : 300;
         graphics.fill(this.guiLeft + 428, this.guiTop + 126, this.guiLeft + 594, this.guiTop + previewBottom, -13354176);
         if (this.selectedRecipe == null) {
            graphics.drawString(this.font, I18n.get("cnpcplus.quest.craft.unset", new Object[0]), this.guiLeft + 438, this.guiTop + 145, -3750202, false);
         } else {
            this.drawRecipePreview(graphics, this.selectedRecipe, mouseX, mouseY);
         }

         if (this.visibleRecipes.isEmpty()) {
            graphics.drawWordWrap(this.font, Component.translatable("cnpcplus.quest.craft.recipe.empty"), this.guiLeft + 170, this.guiTop + 145, 236, -9934744);
         }

         int maxOffset = Math.max(0, this.visibleRecipes.size() - 6);
         graphics.fill(this.guiLeft + 416, this.guiTop + 126, this.guiLeft + 420, this.guiTop + 288, -8947849);
         int thumbHeight = maxOffset == 0 ? 162 : Math.max(24, 972 / this.visibleRecipes.size());
         int thumbY = this.guiTop + 126 + (maxOffset == 0 ? 0 : (162 - thumbHeight) * this.recipeScrollOffset / maxOffset);
         graphics.fill(this.guiLeft + 416, thumbY, this.guiLeft + 420, thumbY + thumbHeight, -13619152);
      } else if (this.quest.type == 2 || this.quest.type == 4) {
         graphics.drawString(
            this.font,
            I18n.get(this.quest.type == 2 ? "cnpcplus.quest.kill.title" : "cnpcplus.quest.area.title", new Object[0]),
            this.guiLeft + 12,
            this.guiTop + 12,
            2105376,
            false
         );
         if (this.quest.type == 4) {
            graphics.drawString(this.font, I18n.get("cnpcplus.quest.area.bounds", new Object[0]), this.guiLeft + 22, this.guiTop + 24, 5592405, false);
            this.drawCoordinateLabels(graphics, 42, 34);
            graphics.drawString(this.font, I18n.get("cnpcplus.quest.area.targets", new Object[0]), this.guiLeft + 18, this.guiTop + 112, 5592405, false);
            graphics.drawString(this.font, I18n.get("cnpcplus.quest.targets.name", new Object[0]), this.guiLeft + 18, this.guiTop + 128, 5592405, false);
            graphics.drawString(
               this.font, I18n.get("cnpcplus.quest.targets.amount", new Object[0]), this.guiLeft + this.imageWidth - 274, this.guiTop + 128, 5592405, false
            );
         } else {
            graphics.drawWordWrap(this.font, Component.translatable("cnpcplus.quest.kill.help"), this.guiLeft + 18, this.guiTop + 36, 330, 5592405);
            graphics.drawString(this.font, I18n.get("cnpcplus.quest.targets.name", new Object[0]), this.guiLeft + 18, this.guiTop + 66, 5592405, false);
            graphics.drawString(
               this.font, I18n.get("cnpcplus.quest.targets.amount", new Object[0]), this.guiLeft + this.imageWidth - 274, this.guiTop + 66, 5592405, false
            );
         }

         int px = this.guiLeft + this.imageWidth - 202;
         int py = this.guiTop + (this.quest.type == 4 ? 184 : 168);
         graphics.drawString(this.font, I18n.get("cnpcplus.quest.targets.candidates", new Object[0]), px, this.guiTop + 24, 5592405, false);
         graphics.fill(px - 1, py - 1, px + 190, py + 102, -5988983);
         graphics.fill(px, py, px + 188, py + 100, -13354176);
         if (this.nearbyPreview != null) {
            Matrix4f matrix = graphics.pose().last().pose();
            Vector3f min = matrix.transformPosition(new Vector3f(px, py, 0.0F));
            Vector3f max = matrix.transformPosition(new Vector3f(px + 188, py + 100, 0.0F));
            graphics.enableScissor((int)Math.floor(min.x), (int)Math.floor(min.y), (int)Math.ceil(max.x), (int)Math.ceil(max.y));
            SafeEntityPreview.nativeDisplay(graphics, this.nearbyPreview, 94, 94, 0.9F, 180, mouseX, mouseY, px, py, true, false);
            graphics.disableScissor();
         } else {
            graphics.drawWordWrap(this.font, Component.translatable("cnpcplus.quest.targets.preview.help"), px + 8, py + 24, 172, -3750202);
         }
      } else if (this.quest.type == 5) {
         graphics.drawString(this.font, I18n.get("cnpcplus.quest.manual.title", new Object[0]), this.guiLeft + 12, this.guiTop + 12, 2105376, false);
         graphics.drawWordWrap(
            this.font, Component.translatable("cnpcplus.quest.manual.help"), this.guiLeft + 18, this.guiTop + 36, this.imageWidth - 36, 5592405
         );
         graphics.drawString(this.font, I18n.get("cnpcplus.quest.manual.key", new Object[0]), this.guiLeft + 18, this.guiTop + 68, 5592405, false);
         graphics.drawString(this.font, I18n.get("cnpcplus.quest.targets.amount", new Object[0]), this.guiLeft + 236, this.guiTop + 68, 5592405, false);
      } else if (this.quest.type == 3) {
         graphics.drawString(this.font, I18n.get("cnpcplus.quest.location.title", new Object[0]), this.guiLeft + 12, this.guiTop + 14, 2105376, false);
         graphics.drawString(this.font, I18n.get("cnpcplus.quest.location.prompt", new Object[0]), this.guiLeft + 18, this.guiTop + 36, 3158064, false);

         for (int i = 0; i < 3; i++) {
            graphics.drawString(
               this.font,
               I18n.get("cnpcplus.quest.location.marker", new Object[0]) + " " + (i + 1),
               this.guiLeft + 18,
               this.guiTop + 56 + i * 34,
               3158064,
               false
            );
         }
      } else {
         graphics.drawString(this.font, I18n.get("cnpcplus.quest.explore.title", new Object[0]), this.guiLeft + 12, this.guiTop + 14, 2105376, false);
         graphics.drawString(this.font, I18n.get("cnpcplus.quest.explore.bounds", new Object[0]), this.guiLeft + 22, this.guiTop + 26, 5592405, false);
         this.drawCoordinateLabels(graphics, 42, 34);
         graphics.drawString(this.font, I18n.get("cnpcplus.quest.explore.percent", new Object[0]), this.guiLeft + 22, this.guiTop + 128, 5592405, false);
         graphics.drawString(this.font, I18n.get("cnpcplus.quest.explore.distance", new Object[0]), this.guiLeft + 230, this.guiTop + 148, 5592405, false);
         graphics.drawString(this.font, I18n.get("cnpcplus.quest.explore.progress_text", new Object[0]), this.guiLeft + 22, this.guiTop + 176, 5592405, false);
         graphics.drawString(this.font, I18n.get("cnpcplus.quest.explore.coverage.label", new Object[0]), this.guiLeft + 22, this.guiTop + 214, 5592405, false);
         graphics.drawString(this.font, I18n.get("cnpcplus.quest.explore.distance.help", new Object[0]), this.guiLeft + 22, this.guiTop + 254, 6842472, false);
         if (Minecraft.getInstance().level != null) {
            QuestExplore q = (QuestExplore)this.quest.questInterface;
            long cells = q.cellCount(Minecraft.getInstance().level.getMinBuildHeight(), Minecraft.getInstance().level.getMaxBuildHeight());
            if (cells <= 0L || cells > 1000000L) {
               graphics.drawString(this.font, I18n.get("cnpcplus.quest.explore.invalid", new Object[0]), this.guiLeft + 22, this.guiTop + 270, 16724016, false);
            } else if (cells == 1L) {
               graphics.drawString(this.font, I18n.get("cnpcplus.quest.explore.small", new Object[0]), this.guiLeft + 22, this.guiTop + 270, -6657512, false);
            } else {
               graphics.drawString(
                  this.font, I18n.get("cnpcplus.quest.explore.cells", new Object[]{cells}), this.guiLeft + 22, this.guiTop + 270, 6842472, false
               );
            }
         }
      }
   }

   private void drawCoordinateLabels(GuiGraphics graphics, int top, int rowGap) {
      String[] labels = new String[]{"X1", "Y1", "Z1", "X2", "Y2", "Z2"};
      int step = this.quest.type == 4 ? 82 : 108;

      for (int i = 0; i < 6; i++) {
         int x = this.guiLeft + 22 + i % 3 * step;
         int y = this.guiTop + top + i / 3 * rowGap;
         graphics.drawString(this.font, labels[i], x, y + 6, 3158064, false);
      }
   }

   private record Candidate(String label, String value, LivingEntity preview) {
   }

   private static final class RecipeRowButton extends GuiButtonNop {
      private QuestCraftRecipe recipe;
      private boolean selected;

      RecipeRowButton(SubGuiQuestSettings gui, int id, int x, int y, int width, int height) {
         super(gui, id, x, y, width, height, " ");
      }

      void setRecipe(QuestCraftRecipe recipe, boolean selected) {
         this.recipe = recipe;
         this.selected = selected;
      }

      public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
         if (this.visible && this.recipe != null) {
            int x = this.getX();
            int y = this.getY();
            graphics.fill(x, y, x + this.width, y + this.height, this.selected ? -11184811 : -8947849);
            graphics.fill(x + 1, y + 1, x + this.width - 1, y + this.height - 1, this.isHoveredOrFocused() ? -2565928 : -4144960);
            ItemStack output = this.recipe.output();
            graphics.renderItem(output, x + 4, y + 4);
            graphics.renderItemDecorations(Minecraft.getInstance().font, output, x + 4, y + 4);
            String name = Minecraft.getInstance().font.plainSubstrByWidth(this.recipe.name(), this.width - 54);
            graphics.drawString(Minecraft.getInstance().font, name, x + 26, y + 8, -14671840, false);
            graphics.drawString(Minecraft.getInstance().font, "×" + output.getCount(), x + this.width - 26, y + 8, -12566464, false);
            if (this.isHovered()) {
               graphics.renderTooltip(Minecraft.getInstance().font, Component.literal(this.recipe.name()).withStyle(ChatFormatting.YELLOW), mouseX, mouseY);
               graphics.renderOutline(x, y, this.width, this.height, -724772);
            }
         }
      }
   }

   private static final class StationIconButton extends GuiButtonNop {
      private final CraftStation station;
      private final ItemStack icon;
      private boolean selected;

      StationIconButton(SubGuiQuestSettings gui, int id, int x, int y, CraftStation station) {
         super(gui, id, x, y, 24, 24, " ");
         this.station = station;
         this.icon = new ItemStack(stationIcon(station));
      }

      void setSelected(boolean value) {
         this.selected = value;
      }

      public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
         if (this.visible) {
            int x = this.getX();
            int y = this.getY();
            Font font = Minecraft.getInstance().font;
            graphics.fill(x, y, x + 24, y + 24, this.selected ? -11184811 : -8947849);
            graphics.fill(x + 1, y + 1, x + 23, y + 23, this.selected ? -1118482 : (this.isHoveredOrFocused() ? -2565928 : -4144960));
            graphics.renderItem(this.icon, x + 4, y + 4);
            if (this.selected) {
               graphics.renderOutline(x - 1, y - 1, 26, 26, -724772);
            }

            if (this.isHovered()) {
               graphics.renderTooltip(font, Component.translatable(this.station.translationKey), mouseX, mouseY);
            }
         }
      }

      private static Item stationIcon(CraftStation station) {
         return switch (station) {
            case WORKBENCH -> Items.CRAFTING_TABLE;
            case CARPENTRY -> Items.OAK_PLANKS;
            case ANVIL -> Items.ANVIL;
            case SMITHING -> Items.SMITHING_TABLE;
            case FURNACE -> Items.FURNACE;
            case BLAST_FURNACE -> Items.BLAST_FURNACE;
            case SMOKER -> Items.SMOKER;
            case GRINDSTONE -> Items.GRINDSTONE;
            case BREWING -> Items.BREWING_STAND;
            case CAMPFIRE -> Items.CAMPFIRE;
            case DROP -> Items.DROPPER;
         };
      }
   }
}

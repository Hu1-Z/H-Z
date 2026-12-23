package net.conczin.immersive_furniture.client.gui.components;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.conczin.immersive_furniture.client.gui.ArtisansWorkstationEditorScreen;
import net.conczin.immersive_furniture.client.gui.ArtisansWorkstationLibraryScreen;
import net.conczin.immersive_furniture.client.gui.widgets.BoundedIntSliderButton;
import net.conczin.immersive_furniture.client.gui.widgets.StateImageButton;
import net.conczin.immersive_furniture.client.model.DynamicAtlas;
import net.conczin.immersive_furniture.client.model.FurnitureModelFactory;
import net.conczin.immersive_furniture.client.model.MaterialRegistry;
import net.conczin.immersive_furniture.client.model.MaterialSource;
import net.conczin.immersive_furniture.client.model.TransparencyManager;
import net.conczin.immersive_furniture.data.FurnitureData;
import net.conczin.immersive_furniture.data.FurnitureDataManager;
import net.conczin.immersive_furniture.utils.ScopedLock;
import net.conczin.immersive_furniture.utils.Utils;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.Button.OnPress;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class SettingsComponent extends ScreenComponent {
   static final Component SEARCH_TITLE = Component.translatable("gui.immersive_furniture.name");
   static final Component SEARCH_HINT = Component.translatable("gui.immersive_furniture.name.hint")
      .withStyle(ChatFormatting.ITALIC)
      .withStyle(ChatFormatting.GRAY);
   static final Component TAGS_TITLE = Component.translatable("gui.immersive_furniture.tags");
   static final Component TAGS_HINT = Component.translatable("gui.immersive_furniture.tags.hint")
      .withStyle(ChatFormatting.ITALIC)
      .withStyle(ChatFormatting.GRAY);
   public static final List<String> TAGS = List.of(
      "living_room", "bed_room", "kitchen", "bath_room", "office", "storage", "outdoor", "communal", "workshop", "miscellaneous"
   );
   private boolean localFileExists;
   private Button saveButton;

   public SettingsComponent(ArtisansWorkstationEditorScreen screen) {
      super(screen);
   }

   @Override
   public void init(int leftPos, int topPos, int width, int height) {
      super.init(leftPos, topPos, width, height);
      this.localFileExists = FurnitureDataManager.localFileExists(this.screen.data);
      EditBox nameBox = new EditBox(this.minecraft.font, leftPos + 6, topPos + 6, width - 12, 9 + 3, SEARCH_TITLE);
      nameBox.setMaxLength(50);
      nameBox.setVisible(true);
      nameBox.setValue(this.screen.data.name);
      nameBox.setHint(SEARCH_HINT);
      nameBox.setResponder(s -> {
         this.screen.data.name = s;
         this.localFileExists = FurnitureDataManager.localFileExists(this.screen.data);
         this.updateSaveButton();
      });
      this.screen.addRenderableWidget(nameBox);
      int i = 0;
      int x = leftPos + 6;
      int y = topPos + 22;

      for (String tag : TAGS) {
         this.addToggleButton(x, y, 16, i * 16, 224, "gui.immersive_furniture.tag." + tag.toLowerCase(Locale.ROOT), () -> {
            this.screen.data.tag = tag;
            this.screen.init();
         }).setEnabled(tag.equals(this.screen.data.tag));
         x += 18;
         i++;
         if (x > leftPos + width - 6) {
            x = leftPos + 6;
            y += 18;
         }
      }

      EditBox tagsBox = new EditBox(this.minecraft.font, leftPos + 6, topPos + 60, width - 12, 9 + 3, TAGS_TITLE);
      tagsBox.setMaxLength(200);
      tagsBox.setValue(String.join(", ", this.screen.data.tags));
      tagsBox.setHint(TAGS_HINT);
      tagsBox.setTooltip(Tooltip.create(Component.translatable("gui.immersive_furniture.tags.tooltip")));
      tagsBox.setResponder(s -> {
         this.screen.data.tags = parseTags(s);
         this.updateSaveButton();
      });
      this.screen.addRenderableWidget(tagsBox);
      BoundedIntSliderButton lightLevelSlider = new BoundedIntSliderButton(
         leftPos + 6, topPos + 76, width - 12, 20, "gui.immersive_furniture.light_level", this.screen.data.lightLevel, 0, 15
      );
      lightLevelSlider.setCallback(c -> this.screen.data.lightLevel = c);
      this.screen.addRenderableWidget(lightLevelSlider);
      BoundedIntSliderButton inventorySlider = new BoundedIntSliderButton(
         leftPos + 6, topPos + 98, width - 12, 20, "gui.immersive_furniture.inventory", this.screen.data.inventorySize, 0, 6
      );
      inventorySlider.setCallback(c -> this.screen.data.inventorySize = c);
      this.screen.addRenderableWidget(inventorySlider);
      int togglesY = topPos + 122;
      StateImageButton rightClickToggle = this.addToggleButton(leftPos + 6, togglesY, 16, 192, 160, "gui.immersive_furniture.toggle_with_right_click", () -> {
         this.screen.data.toggleWithRightClick = !this.screen.data.toggleWithRightClick;
         this.screen.init();
      });
      rightClickToggle.setEnabled(!this.screen.data.toggleWithRightClick);
      StateImageButton lightToggle = this.addToggleButton(leftPos + 24, togglesY, 16, 208, 160, "gui.immersive_furniture.toggle_light", () -> {
         this.screen.data.toggleLight = !this.screen.data.toggleLight;
         this.screen.init();
      });
      lightToggle.setEnabled(!this.screen.data.toggleLight);
      this.saveButton = this.addButton("gui.immersive_furniture.save", b -> {
         this.finish(this.screen.data);
         FurnitureDataManager.saveLocalFile(this.screen.data);
         FurnitureDataManager.deleteLocalFile(ResourceLocation.fromNamespaceAndPath("local", "autosave"));
         ArtisansWorkstationLibraryScreen libraryScreen = new ArtisansWorkstationLibraryScreen();
         libraryScreen.setSelected(FurnitureDataManager.getSafeLocalLocation(this.screen.data));
         libraryScreen.setTab(ArtisansWorkstationLibraryScreen.Tab.LOCAL);
         Minecraft.getInstance().setScreen(libraryScreen);
      }, leftPos + 6, topPos + height - 26, width - 12);
      this.updateSaveButton();
   }

   private static Set<String> parseTags(String text) {
      Set<String> tags = new LinkedHashSet<>();

      for (String tag : text.split(",")) {
         tag = tag.trim().toLowerCase(Locale.ROOT);
         if (!tag.isEmpty()) {
            tags.add(tag);
         }
      }

      return tags;
   }

   private String getMissingRequirement() {
      if (this.screen.data.name.isBlank()) {
         return "gui.immersive_furniture.name_required";
      } else {
         return !this.screen.data.hasCategory() && this.screen.data.tags.isEmpty() ? "gui.immersive_furniture.tag_required" : null;
      }
   }

   private void updateSaveButton() {
      this.saveButton.active = this.getMissingRequirement() == null;
   }

   public void render(GuiGraphics graphics) {
      String missingRequirement = this.getMissingRequirement();
      if (missingRequirement != null) {
         graphics.drawCenteredString(
            this.minecraft.font, Component.translatable(missingRequirement), this.screen.getRightPaneCenterX(), this.topPos + this.height - 16, 16733525
         );
      } else if (this.localFileExists) {
         graphics.drawCenteredString(
            this.minecraft.font,
            Component.translatable("gui.immersive_furniture.overwrite_file"),
            this.screen.getRightPaneCenterX(),
            this.topPos + this.height - 16,
            16777215
         );
      }
   }

   private Button addButton(String message, OnPress onPress, int x, int y, int w) {
      return this.screen.addRenderableWidget(Button.builder(Component.translatable(message), onPress).bounds(x, y, w, 20).build());
   }

   public void finish(FurnitureData data) {
      data.author = Minecraft.getInstance().getUser().getName();
      if (data.hasDisplayItems()) {
         data.inventorySize = Math.max(1, data.inventorySize);
      }

      data.sources.clear();

      for (FurnitureData.Element element : data.elements) {
         if (element.type == FurnitureData.ElementType.ELEMENT) {
            MaterialSource source = MaterialRegistry.INSTANCE.getMaterials().getOrDefault(element.material.source, MaterialSource.DEFAULT);

            for (Direction value : Direction.values()) {
               ResourceLocation location = source.getMaterial(value).sprite().contents().name();
               data.sources.add(location.getNamespace());
               ResourceLocation textureLocation = ResourceLocation.fromNamespaceAndPath(location.getNamespace(), "textures/" + location.getPath() + ".png");
               Minecraft.getInstance()
                  .getResourceManager()
                  .getResource(textureLocation)
                  .ifPresent(resource -> data.sources.add(Utils.beatifyPackID(resource.sourcePackId())));
            }
         }
      }

      data.sources.remove("vanilla");
      data.sources.remove("minecraft");
      data.sources.remove("mod_resources");
      data.sources.remove("mod resources");
      data.dependencies.clear();

      for (FurnitureData.Element element : data.elements) {
         if (element.type == FurnitureData.ElementType.PARTICLE_EMITTER) {
            data.dependencies.add(element.particleEmitter.particle.getNamespace());
         } else if (element.type == FurnitureData.ElementType.SOUND_EMITTER) {
            data.dependencies.add(element.soundEmitter.sound.getNamespace());
         } else if (element.type == FurnitureData.ElementType.SPRITE) {
            data.dependencies.add(element.sprite.sprite.getNamespace());
         }
      }

      data.dependencies.remove("minecraft");
      data.dependencies.remove("mod resources");
      data.invalidateHash();
      TransparencyManager.prepare(data);

      try (ScopedLock.Guard ignored = DynamicAtlas.SCRATCH.bakeLock.acquire()) {
         DynamicAtlas.SCRATCH.clear();
         FurnitureModelFactory.getModel(data, DynamicAtlas.SCRATCH);
      }
   }
}

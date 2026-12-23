package net.conczin.immersive_furniture.client.gui.components;

import java.util.LinkedList;
import java.util.List;
import net.conczin.immersive_furniture.Common;
import net.conczin.immersive_furniture.client.gui.ArtisansWorkstationEditorScreen;
import net.conczin.immersive_furniture.client.gui.ArtisansWorkstationScreen;
import net.conczin.immersive_furniture.client.gui.widgets.LegacyImageButton;
import net.conczin.immersive_furniture.utils.Utils;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;

public class SoundsComponent extends ListComponent {
   private static final int SOUND_BUTTON_HEIGHT = 18;
   private static final int SOUND_BUTTON_SPACING = 19;
   private static final int SOUND_START_Y = 23;
   private static final int SOUND_BOTTOM_MARGIN = 25;
   List<ResourceLocation> allLocations = new LinkedList<>();
   List<ResourceLocation> locations = new LinkedList<>();
   List<Button> buttons = new LinkedList<>();
   SoundInstance previewSound;

   public SoundsComponent(ArtisansWorkstationEditorScreen screen) {
      super(screen);
   }

   @Override
   public void init(int leftPos, int topPos, int width, int height) {
      if (!this.screen.selectedElements.isEmpty()) {
         this.buttons.clear();
         int y = topPos + 23;

         for (int i = 0; i < this.getSoundRows(height); i++) {
            int finalI = i;
            Button button = Button.builder(Component.literal(""), b -> {
               if (finalI < this.locations.size()) {
                  Common.clientHandler.stopAllFurnitureSounds();
                  this.screen.selectedElements.forEach(e -> e.soundEmitter.sound = this.locations.get(finalI));
               }
            }).bounds(leftPos + 5, y, width - 29, 18).build();
            this.screen.addRenderableWidget(button);
            this.buttons.add(button);
            this.screen
               .addRenderableWidget(new LegacyImageButton(leftPos + width - 23, y, 18, 18, 238, 0, 18, ArtisansWorkstationScreen.TEXTURE, 256, 256, b -> {
                  if (finalI < this.locations.size()) {
                     SoundEvent soundEvent = (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(this.locations.get(finalI));
                     if (soundEvent != null) {
                        if (this.previewSound != null) {
                           this.minecraft.getSoundManager().stop(this.previewSound);
                        }

                        this.previewSound = SimpleSoundInstance.forUI(soundEvent, 1.0F, 1.0F);
                        this.minecraft.getSoundManager().play(this.previewSound);
                     }
                  }
               }, Component.translatable("gui.immersive_furniture.play_sound")));
            y += 19;
         }

         super.init(leftPos, topPos, width, height);
      }
   }

   @Override
   int getPages() {
      return Math.max(1, (this.allLocations.size() - 1) / this.buttons.size() + 1);
   }

   private int getSoundRows(int height) {
      return Math.max(1, (height - 23 - 25) / 19);
   }

   @Override
   void updateSearch() {
      this.allLocations = BuiltInRegistries.SOUND_EVENT
         .keySet()
         .stream()
         .filter(p -> Utils.search(this.searchBox.getValue(), p.toString()))
         .sorted(ResourceLocation::compareTo)
         .toList();
      this.page = Math.min(this.page, this.getPages() - 1);
      this.locations = this.allLocations
         .subList(this.page * this.buttons.size(), Math.min(this.page * this.buttons.size() + this.buttons.size(), this.allLocations.size()));

      for (int i = 0; i < this.buttons.size(); i++) {
         if (i < this.locations.size()) {
            ResourceLocation location = this.locations.get(i);
            Component message = Component.translatableWithFallback("subtitles." + location.getPath(), Utils.capitalize(location));
            this.buttons.get(i).setMessage(message);
            Component namespaceTooltip = Component.literal(Utils.capitalize(location.getNamespace())).withStyle(ChatFormatting.GRAY);
            this.buttons.get(i).setTooltip(Tooltip.create(message.copy().append("\n").append(namespaceTooltip)));
            this.buttons.get(i).active = true;
         } else {
            this.buttons.get(i).setMessage(Component.literal(""));
            this.buttons.get(i).setTooltip(Tooltip.create(Component.literal("")));
            this.buttons.get(i).active = false;
         }
      }
   }
}

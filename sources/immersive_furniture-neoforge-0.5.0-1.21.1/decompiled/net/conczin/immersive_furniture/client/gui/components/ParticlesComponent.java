package net.conczin.immersive_furniture.client.gui.components;

import java.util.LinkedList;
import java.util.List;
import net.conczin.immersive_furniture.client.gui.ArtisansWorkstationEditorScreen;
import net.conczin.immersive_furniture.utils.Utils;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class ParticlesComponent extends ListComponent {
   private static final int PARTICLE_BUTTON_HEIGHT = 18;
   private static final int PARTICLE_BUTTON_SPACING = 19;
   private static final int PARTICLE_START_Y = 23;
   private static final int PARTICLE_BOTTOM_MARGIN = 25;
   List<ResourceLocation> allLocations = new LinkedList<>();
   List<ResourceLocation> locations = new LinkedList<>();
   List<Button> buttons = new LinkedList<>();

   public ParticlesComponent(ArtisansWorkstationEditorScreen screen) {
      super(screen);
   }

   @Override
   public void init(int leftPos, int topPos, int width, int height) {
      if (!this.screen.selectedElements.isEmpty()) {
         this.buttons.clear();
         int y = topPos + 23;

         for (int i = 0; i < this.getParticleRows(height); i++) {
            int finalI = i;
            Button button = Button.builder(Component.literal(""), b -> {
               if (finalI < this.locations.size()) {
                  this.screen.selectedElements.forEach(e -> e.particleEmitter.particle = this.locations.get(finalI));
               }
            }).bounds(leftPos + 5, y, width - 10, 18).build();
            this.screen.addRenderableWidget(button);
            this.buttons.add(button);
            y += 19;
         }

         super.init(leftPos, topPos, width, height);
      }
   }

   @Override
   int getPages() {
      return Math.max(1, (this.allLocations.size() - 1) / this.buttons.size() + 1);
   }

   private int getParticleRows(int height) {
      return Math.max(1, (height - 23 - 25) / 19);
   }

   @Override
   void updateSearch() {
      this.allLocations = BuiltInRegistries.PARTICLE_TYPE
         .keySet()
         .stream()
         .filter(p -> Utils.search(this.searchBox.getValue(), p.toString()))
         .sorted(ResourceLocation::compareTo)
         .toList();
      this.page = Math.min(this.page, this.getPages() - 1);
      this.locations = this.allLocations.stream().skip((long)this.page * this.buttons.size()).limit(this.buttons.size()).toList();

      for (int i = 0; i < this.buttons.size(); i++) {
         Button button = this.buttons.get(i);
         if (i < this.locations.size()) {
            ResourceLocation location = this.locations.get(i);
            Component message = Component.literal(Utils.capitalize(location));
            button.setMessage(message);
            Component namespaceTooltip = Component.literal(Utils.capitalize(location.getNamespace())).withStyle(ChatFormatting.GRAY);
            button.setTooltip(Tooltip.create(message.copy().append("\n").append(namespaceTooltip)));
            button.active = true;
         } else {
            button.setMessage(Component.literal(""));
            button.setTooltip(Tooltip.create(Component.literal("")));
            button.active = false;
         }
      }
   }
}

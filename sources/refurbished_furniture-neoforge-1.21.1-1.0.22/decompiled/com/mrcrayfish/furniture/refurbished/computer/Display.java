package com.mrcrayfish.furniture.refurbished.computer;

import com.mrcrayfish.furniture.refurbished.computer.client.DisplayableProgram;
import com.mrcrayfish.furniture.refurbished.computer.client.Icon;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public class Display {
   private static Display instance;
   private final Map<Class<? extends Program>, Function<Program, DisplayableProgram<? extends Program>>> programs = new HashMap<>();
   private Map<ResourceLocation, Icon> icons;

   public static Display get() {
      if (instance == null) {
         instance = new Display();
      }

      return instance;
   }

   public <T extends Program, D extends DisplayableProgram<T>> void bind(Class<T> programClass, Function<T, D> displayableProvider) {
      this.programs.putIfAbsent(programClass, displayableProvider);
   }

   public <T extends Program> DisplayableProgram<T> getDisplay(T program) {
      return (DisplayableProgram<T>)this.programs.get(program.getClass()).apply(program);
   }

   @Nullable
   public Icon getIcon(ResourceLocation programId) {
      if (this.icons == null) {
         this.icons = this.computeIconMap();
      }

      return this.icons.get(programId);
   }

   private Map<ResourceLocation, Icon> computeIconMap() {
      Map<ResourceLocation, Icon> icons = new HashMap<>();
      Map<String, ResourceLocation> textures = new HashMap<>();
      Map<String, Integer> indexTracker = new HashMap<>();
      Computer.get().getPrograms().forEach(id -> {
         String namespace = id.getNamespace();
         textures.putIfAbsent(namespace, ResourceLocation.fromNamespaceAndPath(namespace, "textures/gui/program_icons.png"));
         int nextIndex = indexTracker.getOrDefault(namespace, -1) + 1;
         indexTracker.put(namespace, nextIndex);
         icons.put(id, new Icon(textures.get(namespace), nextIndex % 8 * 16, nextIndex / 8 * 16));
      });
      return icons;
   }
}

package me.xjqsh.lrtactical.compat.cloth;

import javax.annotation.Nullable;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import me.xjqsh.lrtactical.compat.cloth.client.BasicClothConfig;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

public class MenuIntegration {
   public static ConfigBuilder getConfigBuilder() {
      ConfigBuilder root = ConfigBuilder.create().setTitle(Component.literal("LesRaisins Tactical Settings"));
      root.setGlobalized(true);
      root.setGlobalizedExpanded(false);
      ConfigEntryBuilder entryBuilder = root.entryBuilder();
      BasicClothConfig.init(root, entryBuilder);
      return root;
   }

   public static void registerModsPage() {
      ((ModContainer)ModList.get().getModContainerById("lrtactical").orElseThrow())
         .registerExtensionPoint(IConfigScreenFactory.class, (IConfigScreenFactory)(container, parent) -> getConfigScreen(parent));
   }

   public static Screen getConfigScreen(@Nullable Screen parent) {
      return getConfigBuilder().setParentScreen(parent).build();
   }
}

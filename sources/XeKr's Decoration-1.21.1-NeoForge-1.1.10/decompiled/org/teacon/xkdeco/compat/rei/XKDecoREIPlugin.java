package org.teacon.xkdeco.compat.rei;

import java.util.List;
import me.shedaniel.rei.api.client.plugins.REIClientPlugin;
import me.shedaniel.rei.api.client.registry.entry.CollapsibleEntryRegistry;
import me.shedaniel.rei.api.common.entry.EntryStack;
import me.shedaniel.rei.api.common.util.EntryStacks;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.teacon.xkdeco.XKDeco;
import org.teacon.xkdeco.init.MimicWallsLoader;

public class XKDecoREIPlugin implements REIClientPlugin {
   public void registerCollapsibleEntries(CollapsibleEntryRegistry registry) {
      List<EntryStack<ItemStack>> list = MimicWallsLoader.mimicWalls().stream().<EntryStack<ItemStack>>map(EntryStacks::of).toList();
      registry.group(XKDeco.id("mimic_wall"), Component.translatable("xkdeco.mimic_walls"), list);
   }
}

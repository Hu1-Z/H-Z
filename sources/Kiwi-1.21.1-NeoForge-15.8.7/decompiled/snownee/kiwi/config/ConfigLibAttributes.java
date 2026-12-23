package snownee.kiwi.config;

import java.util.function.Function;
import net.minecraft.client.gui.screens.Screen;
import org.jetbrains.annotations.Nullable;

public record ConfigLibAttributes(
   String name, Function<String, @Nullable Screen> screenFactory, boolean supportsList, boolean supportsMap, boolean supportsOnlyString
) {
}

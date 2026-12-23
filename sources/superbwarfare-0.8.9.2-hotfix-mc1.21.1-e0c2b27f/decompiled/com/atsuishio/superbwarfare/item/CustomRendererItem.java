package com.atsuishio.superbwarfare.item;

import java.util.function.Supplier;
import net.minecraft.world.item.Item;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public interface CustomRendererItem {
   Supplier<? extends GeoItemRenderer<? extends Item>> getRenderer();
}

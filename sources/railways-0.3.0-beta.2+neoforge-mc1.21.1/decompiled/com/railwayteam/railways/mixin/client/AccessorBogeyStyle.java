package com.railwayteam.railways.mixin.client;

import com.simibubi.create.content.trains.bogey.BogeyStyle;
import com.simibubi.create.content.trains.bogey.BogeySizes.BogeySize;
import com.simibubi.create.content.trains.bogey.BogeyStyle.SizeRenderer;
import java.util.Map;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(BogeyStyle.class)
public interface AccessorBogeyStyle {
   @Accessor
   Map<BogeySize, SizeRenderer> getSizeRenderers();
}

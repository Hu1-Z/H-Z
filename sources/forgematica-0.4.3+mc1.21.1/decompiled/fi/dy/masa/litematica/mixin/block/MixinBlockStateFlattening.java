package fi.dy.masa.litematica.mixin.block;

import fi.dy.masa.litematica.schematic.conversion.SchematicConversionMaps;
import net.minecraft.util.datafix.fixes.BlockStateData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockStateData.class)
public abstract class MixinBlockStateFlattening {
   @Inject(method = "register(ILjava/lang/String;[Ljava/lang/String;)V", at = @At("HEAD"))
   private static void litematica_onAddEntry(int id, String fixedNBT, String[] sourceNBTs, CallbackInfo ci) {
      SchematicConversionMaps.addEntry(id, fixedNBT, sourceNBTs);
   }
}

package com.railwayteam.railways.mixin;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.entity.vehicle.AbstractMinecart.Type;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Type.class, priority = 1674)
public class MixinAbstractMinecart_Type {
   @Final
   @Mutable
   @Shadow(aliases = {"field_7673", "f_vsosozul"})
   private static Type[] $VALUES;

   @Invoker("<init>")
   private static Type railways$createType(String name, int ordinal) {
      throw new AssertionError();
   }

   @Inject(method = "<clinit>", at = @At("TAIL"))
   private static void railways$addTypes(CallbackInfo ci) {
      ArrayList<Type> types = new ArrayList<>(List.of($VALUES));
      types.add(railways$createType("RAILWAY_JUKEBOX", $VALUES.length));
      types.add(railways$createType("RAILWAY_WORKBENCH", $VALUES.length + 1));
      $VALUES = types.toArray(Type[]::new);
   }
}

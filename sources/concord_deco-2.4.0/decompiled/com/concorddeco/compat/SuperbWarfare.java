package com.concorddeco.compat;

import javax.annotation.Nullable;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Explosion;
import net.neoforged.fml.ModList;

public final class SuperbWarfare {
   public static final String MODID = "superbwarfare";
   private static final String PACKAGE = "com.atsuishio.superbwarfare.";
   public static final boolean LOADED = ModList.get() != null && ModList.get().isLoaded("superbwarfare");
   private static final StackWalker STACK = StackWalker.getInstance();

   private SuperbWarfare() {
   }

   public static boolean isFrom(@Nullable Entity entity) {
      if (LOADED && entity != null) {
         ResourceLocation key = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
         return key != null && "superbwarfare".equals(key.getNamespace());
      } else {
         return false;
      }
   }

   public static boolean isFrom(@Nullable Explosion explosion) {
      return LOADED && explosion != null && explosion.getClass().getName().startsWith("com.atsuishio.superbwarfare.");
   }

   public static boolean isCalling() {
      return LOADED && STACK.walk(frames -> frames.anyMatch(frame -> frame.getClassName().startsWith("com.atsuishio.superbwarfare.")));
   }
}

package com.raiiiden.fracturepoint.client.render;

import com.raiiiden.fracturepoint.gear.Visor;
import com.raiiiden.fracturepoint.pack.GoggleDefinition;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public final class GoggleSwing {
   private static final Map<LivingEntity, GoggleSwing.State> STATES = new WeakHashMap<>();

   private GoggleSwing() {
   }

   public static float down(@Nullable LivingEntity entity, ItemStack helmet, GoggleDefinition.Lowered lowered) {
      float target = Visor.isOpen(helmet) ? 0.0F : 1.0F;
      if (entity == null) {
         return target;
      }

      long now = System.nanoTime();
      GoggleSwing.State state = STATES.get(entity);
      if (state == null) {
         state = new GoggleSwing.State();
         state.down = target;
         state.last = now;
         STATES.put(entity, state);
      }

      float step = Math.min(0.1F, (float)(now - state.last) / 1.0E9F) / lowered.seconds();
      state.last = now;
      state.down = state.down < target ? Math.min(target, state.down + step) : Math.max(target, state.down - step);
      float t = state.down;
      return t * t * (3.0F - 2.0F * t);
   }

   private static final class State {
      float down;
      long last;
   }
}

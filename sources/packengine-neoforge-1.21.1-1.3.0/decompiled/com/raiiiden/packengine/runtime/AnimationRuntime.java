package com.raiiiden.packengine.runtime;

import com.raiiiden.packengine.pack.definition.ItemDefinition;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.Map.Entry;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class AnimationRuntime {
   public static final AnimationRuntime INSTANCE = new AnimationRuntime();
   private final Map<UUID, ActiveAnimation> active = new HashMap<>();

   private AnimationRuntime() {
   }

   public void start(Player player, ItemStack stack, ItemDefinition definition) {
      this.active.put(player.getUUID(), new ActiveAnimation(player.getUUID(), stack, definition));
   }

   public void cancel(Player player) {
      this.active.remove(player.getUUID());
   }

   public Optional<ActiveAnimation> get(Player player) {
      return Optional.ofNullable(this.active.get(player.getUUID()));
   }

   public void tick() {
      Iterator<Entry<UUID, ActiveAnimation>> it = this.active.entrySet().iterator();

      while (it.hasNext()) {
         ActiveAnimation anim = it.next().getValue();
         int currentTick = anim.advance();
         if (anim.isFinished()) {
            it.remove();
         }
      }
   }
}

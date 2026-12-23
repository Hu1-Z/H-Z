package com.raiiiden.packengine.runtime;

import com.raiiiden.packengine.pack.definition.ItemDefinition;
import java.util.UUID;
import net.minecraft.world.item.ItemStack;

public final class ActiveAnimation {
   public final UUID player;
   public final ItemStack stack;
   public final ItemDefinition definition;
   private int tick = 0;

   public ActiveAnimation(UUID player, ItemStack stack, ItemDefinition definition) {
      this.player = player;
      this.stack = stack;
      this.definition = definition;
   }

   public int advance() {
      return ++this.tick;
   }

   public int getTick() {
      return this.tick;
   }

   public boolean isFinished() {
      return this.tick >= this.definition.duration();
   }
}

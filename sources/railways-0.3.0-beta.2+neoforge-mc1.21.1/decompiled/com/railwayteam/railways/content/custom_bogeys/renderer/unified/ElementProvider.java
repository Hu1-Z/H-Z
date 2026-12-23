package com.railwayteam.railways.content.custom_bogeys.renderer.unified;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.transform.Affine;
import net.createmod.catnip.data.Pair;
import net.createmod.catnip.render.SpriteShiftEntry;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

public interface ElementProvider<T extends Affine<T>> {
   @NotNull
   Affine<T> create(@NotNull PartialModel var1);

   @NotNull
   Affine<T>[] create(@NotNull PartialModel var1, int var2);

   @NonExtendable
   default void create(@NotNull PartialModel model, Affine<?>[]... out) {
      int[] starts = new int[out.length + 1];

      for (int i = 1; i <= out.length; i++) {
         starts[i] = starts[i - 1] + out[i - 1].length;
      }

      Affine<T>[] all = this.create(model, starts[out.length]);

      for (int i = 0; i < out.length; i++) {
         System.arraycopy(all, starts[i], out[i], 0, out[i].length);
      }
   }

   @NotNull
   Pair<Affine<T>, ScrollHandle> createScrolling(@NotNull PartialModel var1, @NotNull SpriteShiftEntry var2);

   void freeze();
}

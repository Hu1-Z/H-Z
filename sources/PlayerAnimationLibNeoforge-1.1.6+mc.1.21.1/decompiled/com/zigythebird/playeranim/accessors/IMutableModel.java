package com.zigythebird.playeranim.accessors;

import com.zigythebird.playeranim.animation.PlayerAnimManager;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus.Internal;

@Internal
public interface IMutableModel {
   void playerAnimLib$setAnimation(@Nullable PlayerAnimManager var1);

   @Nullable
   PlayerAnimManager playerAnimLib$getAnimation();
}

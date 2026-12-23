package org.cnpccombat.api;

import org.jetbrains.annotations.Nullable;

public interface NpcAnimGroupMirror {
   @Nullable
   String cnpc$getAnimGroupMirror();

   void cnpc$setAnimGroupMirror(@Nullable String var1);

   boolean cnpc$areAttackAnimationsEnabled();

   void cnpc$setAttackAnimationsEnabled(boolean var1);
}

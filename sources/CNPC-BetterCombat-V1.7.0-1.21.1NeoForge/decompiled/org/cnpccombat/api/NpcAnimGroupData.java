package org.cnpccombat.api;

import java.util.List;
import org.cnpccombat.logic.AnimationGroupRegistry;
import org.jetbrains.annotations.Nullable;

public interface NpcAnimGroupData {
   @Nullable
   String cnpc$getAttackAnimGroup();

   void cnpc$setAttackAnimGroup(@Nullable String var1);

   void cnpc$pushToClient();

   default void setAttackAnimGroup(@Nullable String groupId) {
      this.cnpc$setAttackAnimGroup(groupId);
      this.cnpc$pushToClient();
   }

   @Nullable
   default String getAttackAnimGroup() {
      return this.cnpc$getAttackAnimGroup();
   }

   default List<String> getAvailableAttackAnimGroups() {
      return AnimationGroupRegistry.available();
   }
}

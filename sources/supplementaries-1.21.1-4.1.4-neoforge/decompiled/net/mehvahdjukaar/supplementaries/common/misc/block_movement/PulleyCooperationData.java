package net.mehvahdjukaar.supplementaries.common.misc.block_movement;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Map;
import java.util.Set;
import net.mehvahdjukaar.moonlight.api.misc.WorldSavedData;
import net.mehvahdjukaar.moonlight.api.misc.WorldSavedDataType;
import net.mehvahdjukaar.supplementaries.common.utils.MiscUtils;
import net.mehvahdjukaar.supplementaries.reg.ModData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

public class PulleyCooperationData extends WorldSavedData {
   private static final int COOPERATION_RADIUS_PER_AXIS = 12;
   private static final CooperationTable<PulleyCooperationData.AttemptInfo> CLIENT_TABLE = new CooperationTable<>();
   public static final Codec<PulleyCooperationData> CODEC = RecordCodecBuilder.create(
      i -> i.group(
            Codec.unboundedMap(MiscUtils.LONG_STRING_CODEC, PulleyCooperationData.AttemptInfo.CODEC).fieldOf("pulleys").forGetter(d -> d.table.attempts())
         )
         .apply(i, PulleyCooperationData::new)
   );
   private final CooperationTable<PulleyCooperationData.AttemptInfo> table = new CooperationTable<>();

   private PulleyCooperationData(Map<Long, PulleyCooperationData.AttemptInfo> attempts) {
      this.table.attempts().putAll(attempts);
   }

   public PulleyCooperationData(ServerLevel level) {
   }

   public WorldSavedDataType<PulleyCooperationData> getType() {
      return ModData.COOPERATIVE_PULLEYS;
   }

   public void markAttempting(BlockPos pos, int animationTicks, Direction pushDir, long tick) {
      this.table.markAttempting(pos, new PulleyCooperationData.AttemptInfo(animationTicks, pushDir, tick));
      this.setDirty();
   }

   public static void markAttemptingClient(BlockPos pos, int animationTicks, Direction pushDir, long tick) {
      CLIENT_TABLE.markAttempting(pos, new PulleyCooperationData.AttemptInfo(animationTicks, pushDir, tick));
   }

   public static Set<BlockPos> getCooperators(Level level, BlockPos primary, int animationTicks, Direction pushDir, long currentTick) {
      CooperationTable<PulleyCooperationData.AttemptInfo> table = tableFor(level);
      Set<BlockPos> cooperators = table.getCooperators(
         primary,
         currentTick,
         (candidate, attempt) -> attempt.pushDir() == pushDir && attempt.animationTicks() == animationTicks && withinReach(candidate, primary)
      );
      cooperators.removeIf(pos -> table.wasMovedThisTick(pos, currentTick));
      return cooperators;
   }

   public static boolean wasMovedThisTick(Level level, BlockPos pos, long currentTick) {
      return tableFor(level).wasMovedThisTick(pos, currentTick);
   }

   public static void markMovedThisTick(Level level, BlockPos pos, long tick) {
      tableFor(level).markMoved(pos, tick);
   }

   private static CooperationTable<PulleyCooperationData.AttemptInfo> tableFor(Level level) {
      return level instanceof ServerLevel serverLevel ? ((PulleyCooperationData)ModData.COOPERATIVE_PULLEYS.getData(serverLevel)).table : CLIENT_TABLE;
   }

   private static boolean withinReach(BlockPos candidate, BlockPos primary) {
      return Math.abs(candidate.getX() - primary.getX()) <= 12
         && Math.abs(candidate.getY() - primary.getY()) <= 12
         && Math.abs(candidate.getZ() - primary.getZ()) <= 12;
   }

   private record AttemptInfo(int animationTicks, Direction pushDir, long tick) implements CooperationTable.Attempt {
      static final Codec<PulleyCooperationData.AttemptInfo> CODEC = RecordCodecBuilder.create(
         i -> i.group(
               Codec.INT.fieldOf("period").forGetter(PulleyCooperationData.AttemptInfo::animationTicks),
               Direction.CODEC.fieldOf("dir").forGetter(PulleyCooperationData.AttemptInfo::pushDir),
               Codec.LONG.fieldOf("tick").forGetter(PulleyCooperationData.AttemptInfo::tick)
            )
            .apply(i, PulleyCooperationData.AttemptInfo::new)
      );
   }
}

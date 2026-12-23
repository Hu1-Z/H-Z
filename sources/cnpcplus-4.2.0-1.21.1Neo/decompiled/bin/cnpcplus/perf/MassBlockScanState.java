package bin.cnpcplus.perf;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import noppes.npcs.controllers.MassBlockController.IMassBlock;
import noppes.npcs.controllers.data.BlockData;

public final class MassBlockScanState {
   private static final int SCAN_PER_CALL = 2048;
   private static IMassBlock current;
   private static Level level;
   private static BlockPos origin;
   private static int range;
   private static int cursor;
   private static List<BlockData> collected;
   private static boolean filtered;

   private MassBlockScanState() {
   }

   public static boolean idle() {
      return current == null;
   }

   public static IMassBlock current() {
      return current;
   }

   public static Level level() {
      return level;
   }

   public static BlockPos origin() {
      return origin;
   }

   public static int range() {
      return range;
   }

   public static int cursor() {
      return cursor;
   }

   public static void cursor(int value) {
      cursor = value;
   }

   public static boolean filtered() {
      return filtered;
   }

   public static int scanPerCall() {
      return 2048;
   }

   public static void collect(BlockData data) {
      collected.add(data);
   }

   public static void begin(IMassBlock imb, Level lvl, BlockPos pos, int r, boolean useFilter) {
      current = imb;
      level = lvl;
      origin = pos;
      range = r;
      cursor = 0;
      collected = new ArrayList<>(256);
      filtered = useFilter;
   }

   public static List<BlockData> finish() {
      List<BlockData> result = collected;
      reset();
      return result == null ? new ArrayList<>() : result;
   }

   public static void reset() {
      current = null;
      level = null;
      origin = null;
      range = 0;
      cursor = 0;
      collected = null;
      filtered = false;
   }

   public static void clear() {
      reset();
   }
}

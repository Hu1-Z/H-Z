package dev.rilith.swinginglanterns.client.compat.aurora;

import dev.rilith.swinginglanterns.SwingingLanterns;
import dev.rilith.swinginglanterns.client.util.LanternBodyProfile;
import dev.rilith.swinginglanterns.config.LanternConfig;
import dev.rilith.swinginglanterns.config.LanternOverrideConfig;
import dev.rilith.swinginglanterns.util.AuroraLanternsBlocks;
import dev.rilith.swinginglanterns.util.LanternStateFacts;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class AuroraWallLanterns {
   private static final String HELD_LANTERN_GETTER = "getLanternState";
   private static final String EXTENSION_PROPERTY = "extension";
   private static final String EXTENSION_OFFSET_GETTER = "getOffset";
   private static final double FALLBACK_LANTERN_MIN_Y = 0.0;
   private static final double FALLBACK_LANTERN_MAX_Y = 0.5625;
   private static final Map<Class<?>, Optional<Method>> GETTERS = new ConcurrentHashMap<>();
   private static final Map<BlockState, Optional<AuroraWallLanterns.Info>> INFO = new ConcurrentHashMap<>();
   private static final Map<Object, Integer> OFFSETS = new ConcurrentHashMap<>();
   private static final AtomicBoolean WARNED = new AtomicBoolean();

   private AuroraWallLanterns() {
   }

   public static boolean isDriven(BlockState state) {
      if (state == null) {
         return false;
      }

      LanternConfig cfg = SwingingLanterns.CONFIG;
      if (cfg != null && cfg.physicsEnabled && cfg.physicsAuroraWallLanterns) {
         if ((LanternStateFacts.of(state) & 1024) == 0) {
            return false;
         }

         if (!AuroraLanternsBlocks.isWallLantern(state.getBlock())) {
            return false;
         }

         LanternOverrideConfig overrides = SwingingLanterns.LANTERN_OVERRIDE_CONFIG;
         return overrides != null && overrides.getDecision(state) == LanternOverrideConfig.Decision.FORCE_DISABLE ? false : info(state) != null;
      } else {
         return false;
      }
   }

   public static boolean isDrivenIn(Level level, BlockState state) {
      if (level != null && isDriven(state)) {
         Minecraft client = Minecraft.getInstance();
         return client != null && level == client.level;
      } else {
         return false;
      }
   }

   public static AuroraWallLanterns.Info takeoverInfo(BlockEntity blockEntity) {
      if (blockEntity == null) {
         return null;
      }

      BlockState state = blockEntity.getBlockState();
      return isDrivenIn(blockEntity.getLevel(), state) ? info(state) : null;
   }

   public static AuroraWallLanterns.Info info(BlockState wall) {
      return INFO.computeIfAbsent(wall, AuroraWallLanterns::build).orElse(null);
   }

   private static Optional<AuroraWallLanterns.Info> build(BlockState wall) {
      try {
         if (!wall.hasProperty(HorizontalDirectionalBlock.FACING)) {
            return unsupported(wall, "it has no horizontal facing");
         }

         Direction facing = (Direction)wall.getValue(HorizontalDirectionalBlock.FACING);
         int extensionPixels = extensionPixels(wall);
         if (extensionPixels < 0) {
            return unsupported(wall, "its bracket extension is not one this mod knows");
         }

         BlockState held = heldLanternState(wall);
         if (held == null) {
            return unsupported(wall, "it did not say which lantern it holds");
         }

         if (held.hasProperty(LanternBlock.HANGING) && (Boolean)held.getValue(LanternBlock.HANGING)) {
            held = (BlockState)held.setValue(LanternBlock.HANGING, false);
         }

         VoxelShape outline = held.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
         double minY = outline.isEmpty() ? 0.0 : outline.min(Axis.Y);
         double maxY = outline.isEmpty() ? 0.5625 : outline.max(Axis.Y);
         int stepX = facing.getStepX();
         int stepZ = facing.getStepZ();
         return Optional.of(
            new AuroraWallLanterns.Info(
               held,
               LanternBodyProfile.wallMounted(stepX, stepZ, extensionPixels, minY, maxY),
               LanternBodyProfile.wallModelYawDegrees(stepX, stepZ),
               LanternBodyProfile.wallModelDrop(minY, maxY)
            )
         );
      } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
         return unsupported(wall, failure.toString());
      }
   }

   private static BlockState heldLanternState(BlockState wall) throws ReflectiveOperationException {
      Method getter = GETTERS.computeIfAbsent(wall.getBlock().getClass(), AuroraWallLanterns::findHeldLanternGetter).orElse(null);
      if (getter == null) {
         return null;
      } else {
         return getter.invoke(wall.getBlock(), wall) instanceof BlockState held ? held : null;
      }
   }

   private static Optional<Method> findHeldLanternGetter(Class<?> blockClass) {
      try {
         return Optional.of(blockClass.getMethod("getLanternState", BlockState.class));
      } catch (NoSuchMethodException | RuntimeException | LinkageError missing) {
         return Optional.empty();
      }
   }

   private static int extensionPixels(BlockState wall) {
      Property<?> extension = wall.getBlock().getStateDefinition().getProperty("extension");
      return extension == null ? -1 : OFFSETS.computeIfAbsent(wall.getValue(extension), AuroraWallLanterns::offsetPixels);
   }

   private static Integer offsetPixels(Object extension) {
      try {
         if (extension.getClass().getMethod("getOffset").invoke(extension) instanceof Integer pixels) {
            return pixels;
         }
      } catch (ReflectiveOperationException | RuntimeException | LinkageError var4) {
      }

      if (extension instanceof StringRepresentable named) {
         return switch (named.getSerializedName()) {
            case "none" -> 0;
            case "wall" -> 2;
            case "low_wall" -> 3;
            case "fence" -> 4;
            default -> -1;
         };
      } else {
         return -1;
      }
   }

   private static Optional<AuroraWallLanterns.Info> unsupported(BlockState wall, String reason) {
      if (WARNED.compareAndSet(false, true)) {
         SwingingLanterns.LOGGER
            .warn(
               "An Aurora's Lanterns wall lantern keeps Aurora's own renderer and sway: {} could not be read ({}); further failures are not logged",
               wall,
               reason
            );
      }

      return Optional.empty();
   }

   public record Info(BlockState lanternState, LanternBodyProfile body, float modelYawDegrees, float modelDrop) {
   }
}

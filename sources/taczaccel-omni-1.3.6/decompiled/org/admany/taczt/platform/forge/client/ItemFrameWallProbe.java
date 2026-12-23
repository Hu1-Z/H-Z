package org.admany.taczt.platform.forge.client;

import java.lang.management.ManagementFactory;
import java.lang.management.ThreadMXBean;
import java.util.Arrays;
import java.util.Locale;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.GameRules.BooleanValue;
import net.minecraft.world.level.GameRules.IntegerValue;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent.Phase;
import org.admany.taczt.platform.forge.TacztForge;
import org.admany.taczt.platform.forge.client.gpu.GpuGunRenderer;
import org.admany.taczt.platform.forge.client.gpu.GpuParityProbe;
import org.lwjgl.opengl.GL11;

final class ItemFrameWallProbe {
   private static final ThreadMXBean THREADS = ManagementFactory.getThreadMXBean();
   private static final boolean PACKED = Boolean.getBoolean("taczt.benchmark.packed");
   private static final boolean GPU = Boolean.getBoolean("taczt.benchmark.gpu");
   private static final int COLUMNS = Boolean.getBoolean("taczt.benchmark.large") ? 32 : 16;
   private static final int ROWS = Boolean.getBoolean("taczt.benchmark.large") ? 16 : 8;
   private static final double CAMERA_Y = 117.5 + ROWS;
   private static final double CAMERA_Z = ROWS == 16 ? 27.5 : 4.5;
   private static final int[] ORDER = GPU
      ? new int[]{0, 1, 2, 2, 1, 0, 1, 0, 2, 2, 0, 1}
      : (PACKED ? new int[]{0, 1, 1, 0, 0, 1, 1, 0, 0, 1, 1, 0} : new int[]{0, 1, 2, 3, 3, 2, 1, 0, 1, 0, 3, 2});
   private static final String[] NAMES = GPU
      ? new String[]{"packed", "gpu", "instanced"}
      : (PACKED ? new String[]{"original", "packed"} : new String[]{"original", "sparse", "culling", "combined"});
   private static final long CAPTURE = !PACKED && !GPU ? 15000000000L : 8000000000L;
   private static final long WARM = !PACKED && !GPU ? 8000000000L : 2000000000L;
   private static final long[] WALL = new long[60000];
   private static final long[] CPU = new long[60000];
   private static volatile boolean ready;
   private static boolean setup;
   private static boolean capturing;
   private static int run = -1;
   private static int count;
   private static long deadline;
   private static long wallStart;
   private static long cpuStart;
   private static long warmUntil;
   private static long packedStart;

   static void renderTick(Phase phase) {
      Minecraft mc = Minecraft.m_91087_();
      if (mc.f_91074_ != null && mc.f_91073_ != null && mc.m_91092_() != null) {
         if (!setup) {
            setup = true;
            if (GPU) {
               GpuParityProbe.verify();
            }

            if (PACKED) {
               PackedBufferProbe.verify();
            }

            if (Boolean.getBoolean("taczt.profile.cubes")) {
               throw new IllegalStateException("Cube timing must be disabled");
            }

            if (!THREADS.isCurrentThreadCpuTimeSupported()) {
               throw new IllegalStateException("Thread CPU time unavailable");
            }

            THREADS.setThreadCpuTimeEnabled(true);
            mc.f_91066_.f_92062_ = true;
            mc.f_91066_.m_231830_().m_231514_(false);
            mc.f_91066_.m_231837_().m_231514_(70);
            mc.f_91066_.m_231984_().m_231514_(6);
            mc.f_91066_.m_232001_().m_231514_(5);
            mc.f_91066_.m_232018_().m_231514_(1.0);
            mc.f_91066_.m_232035_().m_231514_(120);
            mc.f_91066_.m_231817_().m_231514_(false);
            mc.f_91066_.m_232050_().m_231514_(CloudStatus.OFF);
            IntegratedServer server = mc.m_91092_();
            server.execute(() -> {
               ServerLevel world = server.m_129783_();
               ((BooleanValue)world.m_46469_().m_46170_(GameRules.f_46140_)).m_46246_(false, server);
               ((BooleanValue)world.m_46469_().m_46170_(GameRules.f_46150_)).m_46246_(false, server);
               ((BooleanValue)world.m_46469_().m_46170_(GameRules.f_46134_)).m_46246_(false, server);
               ((IntegerValue)world.m_46469_().m_46170_(GameRules.f_46143_)).m_151489_(0, server);
               world.m_8615_(6000L);
               world.m_8606_(1000000, 0, false, false);
               server.m_129827_(Difficulty.PEACEFUL, true);

               for (Entity entity : world.m_45933_(null, new AABB(-80.0, 0.0, -80.0, 80.0, 300.0, 80.0))) {
                  if (!(entity instanceof Player)) {
                     entity.m_146870_();
                  }
               }

               for (int x = -COLUMNS - 4; x <= COLUMNS + 4; x++) {
                  for (int y = 116; y <= 120 + ROWS * 2; y++) {
                     for (int z = -10; z <= CAMERA_Z + 4.0; z++) {
                        world.m_7731_(new BlockPos(x, y, z), Blocks.f_50016_.m_49966_(), 2);
                     }
                  }
               }

               Item gunItem = (Item)BuiltInRegistries.f_257033_.m_7745_(new ResourceLocation("tacz", "modern_kinetic_gun"));

               for (int row = 0; row < ROWS; row++) {
                  for (int column = 0; column < COLUMNS; column++) {
                     BlockPos pos = new BlockPos(column * 2 - COLUMNS + 1, 118 + row * 2, -8);
                     world.m_7731_(pos.m_122012_(), Blocks.f_50069_.m_49966_(), 2);
                     ItemFrame frame = new ItemFrame(world, pos, Direction.SOUTH);
                     ItemStack gun = new ItemStack(gunItem);
                     gun.m_41784_().m_128359_("GunId", "tacz:m4a1");
                     frame.m_31805_(gun);
                     frame.m_6842_(true);
                     frame.m_20331_(true);
                     world.m_7967_(frame);
                  }
               }

               ServerPlayer player = server.m_6846_().m_11259_(mc.f_91074_.m_20148_());
               if (player == null) {
                  throw new IllegalStateException("Wall probe player missing");
               }

               player.m_143403_(GameType.SPECTATOR);
               player.f_8906_.m_9774_(0.5, CAMERA_Y, CAMERA_Z, 180.0F, 0.0F);
               ready = true;
            });
         } else if (ready && run < ORDER.length) {
            mc.f_91074_.m_6034_(0.5, CAMERA_Y, CAMERA_Z);
            mc.f_91074_.m_146922_(180.0F);
            mc.f_91074_.m_146926_(0.0F);
            mc.f_91074_.f_19859_ = 180.0F;
            mc.f_91074_.f_19860_ = 0.0F;
            mc.f_91074_.f_19854_ = 0.5;
            mc.f_91074_.f_19855_ = CAMERA_Y;
            mc.f_91074_.f_19856_ = CAMERA_Z;
            mc.f_91074_.m_20334_(0.0, 0.0, 0.0);
            mc.f_91073_.m_104746_(6000L);
            if (phase == Phase.START) {
               if (run < 0) {
                  run = 0;
                  select();
                  warmUntil = System.nanoTime() + 45000000000L;
                  TacztForge.logBenchmark(
                     "WALL_SETUP frames="
                        + ROWS * COLUMNS
                        + " camera=0.5,"
                        + CAMERA_Y
                        + ","
                        + CAMERA_Z
                        + " yaw=180 pitch=0 time=6000 resolution="
                        + mc.m_91268_().m_85441_()
                        + "x"
                        + mc.m_91268_().m_85442_()
                        + " cubesTiming=false clouds=off packed="
                        + PACKED
                        + " captureSeconds="
                        + CAPTURE / 1000000000L
                        + " warmSeconds="
                        + WARM / 1000000000L
                        + " initialWarmSeconds=45"
                  );
               }

               if (!capturing && System.nanoTime() >= warmUntil) {
                  capturing = true;
                  count = 0;
                  packedStart = BedrockCubeCompiler.packedCubes();
                  deadline = System.nanoTime() + CAPTURE;
               }

               if (capturing) {
                  cpuStart = THREADS.getCurrentThreadCpuTime();
                  wallStart = System.nanoTime();
               }
            } else {
               FixedModelCulling.reset();
               if (capturing && wallStart != 0L) {
                  if (count == WALL.length) {
                     throw new IllegalStateException("Wall capture capacity exceeded");
                  }

                  WALL[count] = System.nanoTime() - wallStart;
                  CPU[count++] = THREADS.getCurrentThreadCpuTime() - cpuStart;
                  wallStart = 0L;
                  if (System.nanoTime() >= deadline) {
                     finish(mc);
                  }
               }
            }
         }
      }
   }

   private static void select() {
      int config = ORDER[run];
      if (GPU) {
         BedrockCubeCompiler.use(BedrockCubeCompiler.Mode.SCALAR);
         BedrockCubeCompiler.useSparse(false);
         BedrockCubeCompiler.usePacked(true);
         FixedModelCulling.use(false);
         GpuGunRenderer.use(GpuGunRenderer.Mode.values()[config]);
      } else if (PACKED) {
         BedrockCubeCompiler.use(BedrockCubeCompiler.Mode.SCALAR);
         BedrockCubeCompiler.useSparse(false);
         BedrockCubeCompiler.usePacked(config == 1);
         FixedModelCulling.use(false);
      } else {
         BedrockCubeCompiler.usePacked(false);
         BedrockCubeCompiler.use(config == 0 ? BedrockCubeCompiler.Mode.VANILLA : BedrockCubeCompiler.Mode.SCALAR);
         BedrockCubeCompiler.useSparse(config == 1 || config == 3);
         FixedModelCulling.use(config == 2 || config == 3);
      }
   }

   private static void finish(Minecraft mc) {
      if (GPU) {
         int error = GL11.glGetError();
         if (error != 0) {
            throw new IllegalStateException("GPU capture GL error " + error);
         }
      }

      long[] wall = Arrays.copyOf(WALL, count);
      long[] cpu = Arrays.copyOf(CPU, count);
      double wallMean = Arrays.stream(wall).average().orElseThrow() / 1000000.0;
      double cpuMean = Arrays.stream(cpu).average().orElseThrow() / 1000000.0;
      Arrays.sort(wall);
      Arrays.sort(cpu);
      TacztForge.logBenchmark(
         String.format(
            Locale.ROOT,
            "WALL_CAPTURE run=%d config=%s samples=%d wallMeanMs=%.6f wallP50Ms=%.6f wallP95Ms=%.6f cpuMeanMs=%.6f cpuP50Ms=%.6f cpuP95Ms=%.6f",
            run,
            NAMES[ORDER[run]],
            count,
            wallMean,
            percentile(wall, 0.5),
            percentile(wall, 0.95),
            cpuMean,
            percentile(cpu, 0.5),
            percentile(cpu, 0.95)
         )
      );
      if (PACKED) {
         TacztForge.logBenchmark("PACKED_USAGE run=" + run + " cubes=" + (BedrockCubeCompiler.packedCubes() - packedStart));
      }

      if (GPU) {
         TacztForge.logBenchmark("GPU_USAGE run=" + run + " " + GpuGunRenderer.stats());
      }

      capturing = false;
      if (++run == ORDER.length) {
         TacztForge.logBenchmark("WALL_COMPLETE captures=12");
         mc.execute(mc::m_91395_);
      } else {
         select();
         warmUntil = System.nanoTime() + WARM;
      }
   }

   private static double percentile(long[] values, double p) {
      return values[Math.min(values.length - 1, (int)Math.ceil(values.length * p) - 1)] / 1000000.0;
   }
}

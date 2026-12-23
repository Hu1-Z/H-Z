package org.admany.taczt.platform.forge.client;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent.Stage;
import net.minecraftforge.event.TickEvent.ClientTickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent.RenderTickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.admany.taczt.platform.forge.TacztForge;
import org.admany.taczt.platform.forge.client.gpu.GpuGunRenderer;

@EventBusSubscriber(modid = "taczaccelerated", value = Dist.CLIENT)
public final class TacztClientBenchmarkEvents {
   private static final boolean AUTO_BENCHMARK = Boolean.getBoolean("taczt.benchmark.auto");
   private static final boolean BENCHMARK_SCENARIO = Boolean.getBoolean("taczt.benchmark.scenario");
   private static final int AUTO_WARM_FRAMES = Math.max(0, Integer.getInteger("taczt.benchmark.warmFrames", 120));
   private static final ResourceLocation BENCHMARK_GUN = new ResourceLocation("tacz", "modern_kinetic_gun");
   private static int autoWarmFrames;
   private static int scenarioSettledFrames;
   private static boolean autoStarted;
   private static boolean scenarioLoadoutIssued;

   private TacztClientBenchmarkEvents() {
   }

   @SubscribeEvent
   public static void onRenderTick(RenderTickEvent event) {
      if (event.phase == Phase.START) {
         GpuGunRenderer.beginFrame();
      } else {
         GpuGunRenderer.endFrame();
      }

      if (Boolean.getBoolean("taczt.benchmark.firstperson")) {
         FirstPersonProbe.render(event.phase);
      } else if (Boolean.getBoolean("taczt.benchmark.wall")) {
         ItemFrameWallProbe.renderTick(event.phase);
      } else {
         if (event.phase == Phase.START && AUTO_BENCHMARK && !autoStarted) {
            Minecraft minecraft = Minecraft.m_91087_();
            if (BENCHMARK_SCENARIO) {
               prepareScenario(minecraft);
            } else if (minecraft.f_91074_ != null && ++autoWarmFrames >= AUTO_WARM_FRAMES) {
               autoStarted = true;
               startBenchmark();
            }
         }

         if (event.phase == Phase.START) {
            TacztClientBenchmark.beginFrame();
         } else {
            FixedModelCulling.reset();
            TacztClientBenchmark.endFrame();
            TacztClientBenchmark.Summary completed = TacztClientBenchmark.consumeCompletedSummary();
            if (completed != null) {
               announceCompleted(completed);
            }
         }
      }
   }

   @SubscribeEvent
   public static void firstPersonReplay(ClientTickEvent event) {
      if (Boolean.getBoolean("taczt.benchmark.firstperson") && event.phase == Phase.END) {
         FirstPersonProbe.tick();
      }
   }

   @SubscribeEvent
   public static void gpuEntityFlush(RenderLevelStageEvent event) {
      if (event.getStage() == Stage.AFTER_ENTITIES) {
         GpuGunRenderer.flush();
      }
   }

   private static void prepareScenario(Minecraft minecraft) {
      if (minecraft.f_91074_ != null && minecraft.f_91074_.f_108617_ != null) {
         if (!scenarioLoadoutIssued) {
            if (++autoWarmFrames >= AUTO_WARM_FRAMES) {
               String gun = Boolean.getBoolean("taczt.benchmark.arcana") ? "tacztprobe:ak47" : "tacz:ak47";
               minecraft.f_91074_.f_108617_.m_246623_("give @s tacz:modern_kinetic_gun{GunId:\"" + gun + "\"}");
               scenarioLoadoutIssued = true;
            }
         } else {
            for (int slot = 0; slot < 9; slot++) {
               ItemStack stack = minecraft.f_91074_.m_150109_().m_8020_(slot);
               if (BENCHMARK_GUN.equals(BuiltInRegistries.f_257033_.m_7981_(stack.m_41720_()))
                  && (!Boolean.getBoolean("taczt.benchmark.arcana") || stack.m_41784_().m_128461_("GunId").equals("tacztprobe:ak47"))) {
                  minecraft.f_91074_.m_150109_().f_35977_ = slot;
                  ArcanaClientProbe.check(stack);
                  if (++scenarioSettledFrames >= AUTO_WARM_FRAMES) {
                     autoStarted = true;
                     startBenchmark();
                  }

                  return;
               }
            }
         }
      }
   }

   @SubscribeEvent
   public static void registerCommands(RegisterClientCommandsEvent event) {
      CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
      dispatcher.register(
         (LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.m_82127_(
                              "tacztbench"
                           )
                           .then(
                              ((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.m_82127_("gpu")
                                             .then(
                                                Commands.m_82127_("auto")
                                                   .executes(context -> gpuMode((CommandSourceStack)context.getSource(), GpuGunRenderer.Mode.AUTO))
                                             ))
                                          .then(
                                             Commands.m_82127_("direct")
                                                .executes(context -> gpuMode((CommandSourceStack)context.getSource(), GpuGunRenderer.Mode.DIRECT))
                                          ))
                                       .then(
                                          Commands.m_82127_("off")
                                             .executes(context -> gpuMode((CommandSourceStack)context.getSource(), GpuGunRenderer.Mode.OFF))
                                       ))
                                    .then(
                                       Commands.m_82127_("on").executes(context -> gpuMode((CommandSourceStack)context.getSource(), GpuGunRenderer.Mode.GPU))
                                    ))
                                 .then(
                                    Commands.m_82127_("instanced")
                                       .executes(context -> gpuMode((CommandSourceStack)context.getSource(), GpuGunRenderer.Mode.INSTANCED))
                                 )
                           ))
                        .then(Commands.m_82127_("start").executes(context -> start((CommandSourceStack)context.getSource()))))
                     .then(Commands.m_82127_("stop").executes(context -> stop((CommandSourceStack)context.getSource()))))
                  .then(Commands.m_82127_("report").executes(context -> report((CommandSourceStack)context.getSource()))))
               .then(Commands.m_82127_("hotspots").executes(context -> hotspots((CommandSourceStack)context.getSource()))))
            .then(
               ((LiteralArgumentBuilder)Commands.m_82127_("cube")
                     .then(
                        Commands.m_82127_("vanilla")
                           .executes(context -> setCubeMode((CommandSourceStack)context.getSource(), BedrockCubeCompiler.Mode.VANILLA))
                     ))
                  .then(Commands.m_82127_("scalar").executes(context -> setCubeMode((CommandSourceStack)context.getSource(), BedrockCubeCompiler.Mode.SCALAR)))
            )
      );
   }

   private static int gpuMode(CommandSourceStack source, GpuGunRenderer.Mode mode) {
      GpuGunRenderer.use(mode);
      source.m_288197_(() -> Component.m_237113_("[TaCZ:Accel] GPU mode: " + mode + ". " + GpuGunRenderer.diagnostics()), false);
      return 1;
   }

   private static int start(CommandSourceStack source) {
      if (TacztClientBenchmark.isRunning()) {
         source.m_81352_(Component.m_237113_("[TaCZ:Accel] A 30 second benchmark is already running."));
         return 0;
      } else {
         startBenchmark();
         source.m_288197_(
            () -> Component.m_237113_(
               "[TaCZ:Accel] The 30 second benchmark has started with the "
                  + BedrockCubeCompiler.mode().name().toLowerCase(Locale.ROOT)
                  + " cube compiler. It will finish automatically."
            ),
            false
         );
         return 1;
      }
   }

   private static void startBenchmark() {
      TacztClientBenchmark.start();
      BulletRenderProfiler.snapshotAndReset();
      GunRenderProfiler.snapshotFirstPersonAndReset();
      GunRenderProfiler.snapshotItemAndReset();
      GunRenderProfiler.snapshotAnimationAndReset();
      GunRenderProfiler.snapshotTransformAndReset();
      GunRenderProfiler.snapshotModelAndReset();
      GunRenderProfiler.snapshotModelGeometryAndReset();
      GunRenderProfiler.snapshotModelFlushAndReset();
      GunRenderProfiler.snapshotModelDelegatesAndReset();
      GunRenderProfiler.snapshotCubeVanillaAndReset();
      GunRenderProfiler.snapshotCubeScalarAndReset();
      GunRenderProfiler.snapshotAttachmentModelAndReset();
      GunRenderProfiler.snapshotAttachmentFallbackAndReset();
      GunRenderProfiler.snapshotAttachmentDeferredAndReset();
      GunRenderProfiler.snapshotFunctionalAttachmentAndReset();
      GunRenderProfiler.snapshotFunctionalHandAndReset();
      GunRenderProfiler.snapshotFunctionalTextAndReset();
      GunRenderProfiler.snapshotFunctionalEffectAndReset();
      GunRenderProfiler.snapshotFunctionalOtherAndReset();
      GunRenderProfiler.snapshotOtherClassesAndReset();
   }

   private static int setCubeMode(CommandSourceStack source, BedrockCubeCompiler.Mode mode) {
      if (TacztClientBenchmark.isRunning()) {
         source.m_81352_(Component.m_237113_("[TaCZ:Accel] Wait for the current benchmark to finish before changing the cube compiler."));
         return 0;
      } else {
         BedrockCubeCompiler.use(mode);
         source.m_288197_(
            () -> Component.m_237113_(
               "[TaCZ:Accel] Cube compiler set to " + mode.name().toLowerCase(Locale.ROOT) + ". Run the benchmark from the same position."
            ),
            false
         );
         return 1;
      }
   }

   private static int stop(CommandSourceStack source) {
      source.m_81352_(Component.m_237113_("[TaCZ:Accel] This 30 second benchmark cannot be stopped early."));
      return 0;
   }

   private static int report(CommandSourceStack source) {
      source.m_288197_(
         () -> Component.m_237113_(
            "[TaCZ:Accel] benchmark " + (TacztClientBenchmark.isRunning() ? "running: " : "idle: ") + TacztClientBenchmark.summary().format()
         ),
         false
      );
      return 1;
   }

   private static int hotspots(CommandSourceStack source) {
      BulletRenderProfiler.Snapshot bullets = BulletRenderProfiler.snapshotAndReset();
      GunRenderProfiler.Snapshot firstPerson = GunRenderProfiler.snapshotFirstPersonAndReset();
      GunRenderProfiler.Snapshot items = GunRenderProfiler.snapshotItemAndReset();
      source.m_288197_(() -> Component.m_237113_(formatLane("bullets", bullets)), false);
      source.m_288197_(() -> Component.m_237113_(formatLane("gun-first-person", firstPerson)), false);
      source.m_288197_(() -> Component.m_237113_(formatLane("gun-item", items)), false);
      return 1;
   }

   private static void announceCompleted(TacztClientBenchmark.Summary summary) {
      Minecraft minecraft = Minecraft.m_91087_();
      if (minecraft.f_91074_ != null) {
         minecraft.f_91074_.m_5661_(Component.m_237113_("[TaCZ:Accel] The 30 second benchmark is complete. " + summary.format()), false);
         TacztForge.logBenchmark(summary.format());
         TacztForge.logBenchmark(WholeFrameMetrics.report());
         TacztForge.logBenchmark(GpuGunRenderer.diagnostics());
         minecraft.f_91074_.m_5661_(Component.m_237113_(formatLane("Bullet rendering", BulletRenderProfiler.snapshotAndReset())), false);
         minecraft.f_91074_.m_5661_(Component.m_237113_(formatLane("First person gun rendering", GunRenderProfiler.snapshotFirstPersonAndReset())), false);
         minecraft.f_91074_.m_5661_(Component.m_237113_(formatLane("Item gun rendering", GunRenderProfiler.snapshotItemAndReset())), false);
         minecraft.f_91074_.m_5661_(Component.m_237113_(formatLane("Gun animation update", GunRenderProfiler.snapshotAnimationAndReset())), false);
         minecraft.f_91074_.m_5661_(Component.m_237113_(formatLane("Gun transform", GunRenderProfiler.snapshotTransformAndReset())), false);
         minecraft.f_91074_.m_5661_(Component.m_237113_(formatLane("Gun model draw", GunRenderProfiler.snapshotModelAndReset())), false);
         minecraft.f_91074_.m_5661_(Component.m_237113_(formatLane("Gun model geometry", GunRenderProfiler.snapshotModelGeometryAndReset())), false);
         minecraft.f_91074_.m_5661_(Component.m_237113_(formatLane("Gun model buffer flush", GunRenderProfiler.snapshotModelFlushAndReset())), false);
         minecraft.f_91074_.m_5661_(Component.m_237113_(formatLane("Gun attachment and text draw", GunRenderProfiler.snapshotModelDelegatesAndReset())), false);
         minecraft.f_91074_.m_5661_(Component.m_237113_(formatLane("Vanilla cube compiler", GunRenderProfiler.snapshotCubeVanillaAndReset())), false);
         minecraft.f_91074_.m_5661_(Component.m_237113_(formatLane("Scalar cube compiler", GunRenderProfiler.snapshotCubeScalarAndReset())), false);
         minecraft.f_91074_.m_5661_(Component.m_237113_(formatLane("Attachment model draw", GunRenderProfiler.snapshotAttachmentModelAndReset())), false);
         minecraft.f_91074_.m_5661_(Component.m_237113_(formatLane("Attachment fallback draw", GunRenderProfiler.snapshotAttachmentFallbackAndReset())), false);
         minecraft.f_91074_.m_5661_(Component.m_237113_(formatLane("Attachment deferred draw", GunRenderProfiler.snapshotAttachmentDeferredAndReset())), false);
         minecraft.f_91074_
            .m_5661_(Component.m_237113_(formatLane("Attachment functional draw", GunRenderProfiler.snapshotFunctionalAttachmentAndReset())), false);
         minecraft.f_91074_.m_5661_(Component.m_237113_(formatLane("Hand functional draw", GunRenderProfiler.snapshotFunctionalHandAndReset())), false);
         minecraft.f_91074_.m_5661_(Component.m_237113_(formatLane("Text functional draw", GunRenderProfiler.snapshotFunctionalTextAndReset())), false);
         minecraft.f_91074_.m_5661_(Component.m_237113_(formatLane("Effect functional draw", GunRenderProfiler.snapshotFunctionalEffectAndReset())), false);
         minecraft.f_91074_.m_5661_(Component.m_237113_(formatLane("Other functional draw", GunRenderProfiler.snapshotFunctionalOtherAndReset())), false);

         for (GunRenderProfiler.ClassSnapshot snapshot : GunRenderProfiler.snapshotOtherClassesAndReset()) {
            minecraft.f_91074_.m_5661_(Component.m_237113_(formatLane("Delegate " + snapshot.className(), snapshot.timing())), false);
         }

         if (Boolean.getBoolean("taczt.benchmark.exit")) {
            minecraft.execute(minecraft::m_91395_);
         }
      }
   }

   private static String formatLane(String name, BulletRenderProfiler.Snapshot snapshot) {
      return String.format(
         Locale.ROOT,
         "[TaCZ:Accel] %s. %d samples. Total %.3fms. Average %.2fus. Median %.2fus. P95 %.2fus. P99 %.2fus. Maximum %.2fus.",
         name,
         snapshot.renders(),
         snapshot.totalMillis(),
         snapshot.averageMicros(),
         snapshot.p50Micros(),
         snapshot.p95Micros(),
         snapshot.p99Micros(),
         snapshot.maximumMicros()
      );
   }

   private static String formatLane(String name, GunRenderProfiler.Snapshot snapshot) {
      return String.format(
         Locale.ROOT,
         "[TaCZ:Accel] %s. %d samples. Total %.3fms. Average %.2fus. Median %.2fus. P95 %.2fus. P99 %.2fus. Maximum %.2fus.",
         name,
         snapshot.renders(),
         snapshot.totalMillis(),
         snapshot.averageMicros(),
         snapshot.p50Micros(),
         snapshot.p95Micros(),
         snapshot.p99Micros(),
         snapshot.maximumMicros()
      );
   }
}

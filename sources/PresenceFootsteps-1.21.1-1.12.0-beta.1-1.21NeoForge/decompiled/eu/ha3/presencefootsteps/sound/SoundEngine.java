package eu.ha3.presencefootsteps.sound;

import eu.ha3.presencefootsteps.PFConfig;
import eu.ha3.presencefootsteps.config.EntitySelector;
import eu.ha3.presencefootsteps.sound.player.ImmediateSoundPlayer;
import eu.ha3.presencefootsteps.util.PlayerUtil;
import eu.ha3.presencefootsteps.world.PFSolver;
import eu.ha3.presencefootsteps.world.Solver;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.stream.Stream;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.PreparableReloadListener.PreparationBarrier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.FlyingMob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.entity.vehicle.Boat;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class SoundEngine implements PreparableReloadListener {
   private Isolator isolator = new Isolator(this);
   private final Solver solver = new PFSolver(this);
   final ImmediateSoundPlayer soundPlayer = new ImmediateSoundPlayer(this);
   private final PFConfig config;
   private boolean hasConfigurations;

   public SoundEngine(PFConfig config) {
      this.config = config;
   }

   public float getVolumeForSource(LivingEntity source) {
      float volume = this.config.getGlobalVolume() / 100.0F;
      if (source instanceof Player) {
         if (PlayerUtil.isClientPlayer(source)) {
            volume *= this.config.clientPlayerVolume.getPercentage();
         } else {
            volume *= this.config.otherPlayerVolume.getPercentage();
         }
      } else if (source instanceof Monster) {
         volume *= this.config.hostileEntitiesVolume.getPercentage();
      } else {
         volume *= this.config.passiveEntitiesVolume.getPercentage();
      }

      float runningProgress = ((StepSoundSource)source)
         .getStepGenerator(this)
         .map(generator -> generator.getMotionTracker().getSpeedScalingRatio(source))
         .orElse(0.0F);
      return volume * (1.0F + this.config.getRunningVolumeIncrease() / 100.0F * runningProgress);
   }

   public Isolator getIsolator() {
      return this.isolator;
   }

   public Solver getSolver() {
      return this.solver;
   }

   public PFConfig getConfig() {
      return this.config;
   }

   public void reload() {
      if (this.config.getEnabled()) {
         this.reloadEverything(Minecraft.getInstance().getResourceManager());
      } else {
         this.shutdown();
      }
   }

   public boolean isEnabledFor(Entity entity) {
      return this.hasData() && this.isRunning(Minecraft.getInstance()) && this.config.getEntitySelector().test(entity);
   }

   public boolean hasData() {
      return this.hasConfigurations;
   }

   public boolean isRunning(Minecraft client) {
      return this.hasData() && !client.isPaused() && this.config.getEnabled() && (client.isLocalServer() || this.config.getEnabledMP());
   }

   private Stream<? extends Entity> getTargets(Entity cameraEntity) {
      List<? extends Entity> entities = cameraEntity.level()
         .getEntities(
            (Entity)null,
            cameraEntity.getBoundingBox().inflate(16.0),
            e -> e instanceof LivingEntity
               && !(e instanceof WaterAnimal)
               && !(e instanceof FlyingMob)
               && !(e instanceof Shulker)
               && !(e instanceof ArmorStand)
               && !(e instanceof Boat)
               && !(e instanceof AbstractMinecart)
               && !this.isolator.golems().contains(e.getType())
               && !e.isPassenger()
               && !((LivingEntity)e).isSleeping()
               && (!(e instanceof Player) || !e.isSpectator())
               && e.distanceToSqr(cameraEntity) <= 256.0
               && this.config.getEntitySelector().test(e)
         );
      Comparator<Entity> nearest = Comparator.comparingDouble(e -> e.distanceToSqr(cameraEntity));
      if (entities.size() < this.config.getMaxSteppingEntities()) {
         return entities.stream();
      }

      Set<Integer> alreadyVisited = new HashSet<>();
      return entities.stream()
         .sorted(nearest)
         .filter(
            e -> e == cameraEntity
               || e instanceof Player
               || alreadyVisited.size() < this.config.getMaxSteppingEntities() && alreadyVisited.add(Objects.hash(e.getType(), e.blockPosition()))
         );
   }

   public void onFrame(Minecraft client, Entity cameraEntity) {
      if (this.isRunning(client)) {
         this.getTargets(cameraEntity).forEach(e -> {
            try {
               ((StepSoundSource)e).getStepGenerator(this).ifPresent(generator -> generator.generateFootsteps());
            } catch (Throwable t) {
               CrashReport report = CrashReport.forThrowable(t, "Generating PF sounds for entity");
               CrashReportCategory section = report.addCategory("Entity being ticked");
               if (e == null) {
                  section.setDetail("Entity Type", "null");
               } else {
                  e.fillCrashReportCategory(section);
                  section.setDetail("Entity's Locomotion Type", this.isolator.locomotions().lookup(e));
                  section.setDetail("Entity is Golem", this.isolator.golems().contains(e.getType()));
               }

               this.config.populateCrashReport(report.addCategory("PF Configuration"));
               throw new ReportedException(report);
            }
         });
         this.isolator.acoustics().think();
      }
   }

   public boolean onSoundRecieved(@Nullable Holder<SoundEvent> event, SoundSource category) {
      if (event != null && this.isRunning(Minecraft.getInstance())) {
         if (this.config.getEntitySelector() == EntitySelector.PLAYERS_ONLY && category != SoundSource.PLAYERS) {
            return false;
         } else if (this.config.getEntitySelector() == EntitySelector.PLAYERS_AND_HOSTILES
            && category != SoundSource.PLAYERS
            && category != SoundSource.HOSTILE) {
            return false;
         } else {
            return this.config.getEntitySelector() == EntitySelector.ALL
                  && category != SoundSource.PLAYERS
                  && category != SoundSource.HOSTILE
                  && category != SoundSource.NEUTRAL
               ? false
               : event.unwrap()
                  .right()
                  .filter(
                     sound -> {
                        if (event != SoundEvents.PLAYER_SWIM
                           && event != SoundEvents.PLAYER_SPLASH
                           && event != SoundEvents.PLAYER_BIG_FALL
                           && event != SoundEvents.PLAYER_SMALL_FALL) {
                           String[] name = sound.getLocation().getPath().split("\\.");
                           return name.length > 0 && "block".contentEquals(name[0]) && "step".contentEquals(name[name.length - 1]);
                        } else {
                           return true;
                        }
                     }
                  )
                  .isPresent();
         }
      } else {
         return false;
      }
   }

   @NotNull
   public CompletableFuture<Void> reload(
      PreparationBarrier sync,
      ResourceManager sender,
      ProfilerFiller serverProfiler,
      ProfilerFiller clientProfiler,
      Executor serverExecutor,
      Executor clientExecutor
   ) {
      return sync.wait(null).thenRunAsync(() -> {
         clientProfiler.startTick();
         clientProfiler.push("Reloading PF Sounds");
         this.reloadEverything(sender);
         clientProfiler.pop();
         clientProfiler.endTick();
      }, clientExecutor);
   }

   public void reloadEverything(ResourceManager manager) {
      this.shutdown();
      this.hasConfigurations = this.isolator.load(manager);
   }

   public void shutdown() {
      this.isolator = new Isolator(this);
      this.hasConfigurations = false;
   }
}

package net.mehvahdjukaar.supplementaries.common.network;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.datafixers.util.Either;
import it.unimi.dsi.fastutil.ints.IntListIterator;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import net.mehvahdjukaar.moonlight.api.client.util.ParticleUtil;
import net.mehvahdjukaar.moonlight.api.util.math.EntityAngles;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.client.cannon.CannonController;
import net.mehvahdjukaar.supplementaries.client.particles.CannonFireParticle;
import net.mehvahdjukaar.supplementaries.client.screens.widgets.PlayerSuggestionBoxWidget;
import net.mehvahdjukaar.supplementaries.common.block.blocks.FlintBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.MovingSlidyBlock;
import net.mehvahdjukaar.supplementaries.common.block.cannon.CannonUtils;
import net.mehvahdjukaar.supplementaries.common.block.hourglass.HourglassTimesManager;
import net.mehvahdjukaar.supplementaries.common.block.placeable_book.PlaceableBookManager;
import net.mehvahdjukaar.supplementaries.common.block.tiles.CannonBlockTile;
import net.mehvahdjukaar.supplementaries.common.block.tiles.MovingSlidyBlockEntity;
import net.mehvahdjukaar.supplementaries.common.block.tiles.SpeakerBlockTile;
import net.mehvahdjukaar.supplementaries.common.entities.CannonBallEntity;
import net.mehvahdjukaar.supplementaries.common.entities.IFluteParrot;
import net.mehvahdjukaar.supplementaries.common.entities.IPartyCreeper;
import net.mehvahdjukaar.supplementaries.common.entities.IQuiverEntity;
import net.mehvahdjukaar.supplementaries.common.inventories.RedMerchantMenu;
import net.mehvahdjukaar.supplementaries.common.items.AntiqueInkItem;
import net.mehvahdjukaar.supplementaries.common.items.SongInstrumentItem;
import net.mehvahdjukaar.supplementaries.common.misc.explosion.CannonBallExplosion;
import net.mehvahdjukaar.supplementaries.common.misc.mob_container.CapturedMobHandler;
import net.mehvahdjukaar.supplementaries.common.misc.mob_container.IMobContainerProvider;
import net.mehvahdjukaar.supplementaries.common.misc.mob_container.MobContainer;
import net.mehvahdjukaar.supplementaries.configs.ClientConfigs;
import net.mehvahdjukaar.supplementaries.reg.ModParticles;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.mehvahdjukaar.supplementaries.reg.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class ClientReceivers {
   private static void withPlayerDo(Consumer<Player> action) {
      LocalPlayer player = Minecraft.getInstance().player;
      if (player != null) {
         action.accept(player);
      }
   }

   private static void withLevelDo(Consumer<Level> action) {
      ClientLevel level = Minecraft.getInstance().level;
      if (level != null) {
         action.accept(level);
      }
   }

   public static void handlePlaySpeakerMessagePacket(ClientBoundPlaySpeakerMessagePacket message) {
      SpeakerBlockTile.Mode mode = message.mode;
      Component str = Minecraft.getInstance().isTextFilteringEnabled() ? message.filtered : message.message;
      if (mode == SpeakerBlockTile.Mode.NARRATOR && !ClientConfigs.Blocks.SPEAKER_BLOCK_MUTE.get()) {
         Minecraft.getInstance().getNarrator().narrator.say(str.getString(), true);
      } else if (mode == SpeakerBlockTile.Mode.TITLE) {
         Gui gui = Minecraft.getInstance().gui;
         gui.clear();
         gui.resetTitleTimes();
         gui.setTitle(str);
      } else {
         withPlayerDo(p -> p.displayClientMessage(str, mode == SpeakerBlockTile.Mode.STATUS_MESSAGE));
      }
   }

   public static void handleSendBombKnockbackPacket(ClientBoundSendKnockbackPacket message) {
      withLevelDo(l -> {
         Entity e = l.getEntity(message.id());
         if (e != null) {
            e.addDeltaMovement(message.knockback());
         }
      });
   }

   public static void handleLaunchCannonRiderPacket(ClientBoundLaunchCannonRiderPacket message) {
      withLevelDo(l -> {
         if (l.getEntity(message.playerId()) instanceof Player p) {
            CannonBlockTile.launchPlayer(p, message.velocity());
         }
      });
   }

   public static void handleLoginPacket(ClientBoundSendLoginPacket message) {
      withPlayerDo(p -> PlayerSuggestionBoxWidget.setUsernameCache(message.usernameCache()));
   }

   public static void handleSpawnBlockParticlePacket(ClientBoundParticlePacket message) {
      withLevelDo(
         l -> {
            RandomSource ran = l.random;
            switch (message.type) {
               case BOMB_EXPLOSION:
                  Integer scaledRadius = message.getFirstExtraData();
                  if (scaledRadius != null) {
                     l.addParticle(
                        (ParticleOptions)ModParticles.BOMB_EXPLOSION_PARTICLE_EMITTER.get(),
                        message.pos.x,
                        message.pos.y,
                        message.pos.z,
                        scaledRadius.intValue() / 10.0,
                        0.0,
                        0.0
                     );
                  }
                  break;
               case BUBBLE_BLOW:
                  ParticleUtil.spawnParticlesOnBlockFaces(
                     l, BlockPos.containing(message.pos), (ParticleOptions)ModParticles.SUDS_PARTICLE.get(), UniformInt.of(2, 4), 0.001F, 0.01F, true
                  );
                  break;
               case BUBBLE_CLEAN:
                  ParticleUtil.spawnParticleOnBlockShape(
                     l, BlockPos.containing(message.pos), (ParticleOptions)ModParticles.SUDS_PARTICLE.get(), UniformInt.of(2, 4), 0.01F
                  );
                  break;
               case WAX_ON:
                  ParticleUtil.spawnParticleOnBlockShape(l, BlockPos.containing(message.pos), ParticleTypes.WAX_ON, UniformInt.of(3, 5), 0.01F);
                  break;
               case GLOW_ON:
                  ParticleUtil.spawnParticleOnBlockShape(l, BlockPos.containing(message.pos), ParticleTypes.GLOW, UniformInt.of(3, 5), 0.0F);
                  break;
               case BUBBLE_CLEAN_ENTITY:
                  if (message.getFirstExtraData() != null) {
                     Entity e = l.getEntity(message.getFirstExtraData());
                     if (e != null) {
                        ParticleUtil.spawnParticleOnBoundingBox(
                           e.getBoundingBox(), l, (ParticleOptions)ModParticles.SUDS_PARTICLE.get(), UniformInt.of(2, 4), 0.01F
                        );
                     }
                  }
                  break;
               case BUBBLE_EAT:
                  Entity entity = l.getEntity(message.getFirstExtraData());
                  Vec3 v = message.dir.normalize();
                  double x = entity.getX() + v.x;
                  double y = entity.getEyeY() + v.y - 0.12;
                  double z = entity.getZ() + v.z;

                  for (int j = 0; j < 4; j++) {
                     v = v.scale(0.1 + ran.nextFloat() * 0.1F);
                     double dx = v.x + (0.5 - ran.nextFloat()) * 0.9;
                     double dy = v.y + (0.5 - ran.nextFloat()) * 0.06;
                     double dz = v.z + (0.5 - ran.nextFloat()) * 0.9;
                     l.addParticle((ParticleOptions)ModParticles.SUDS_PARTICLE.get(), x, y, z, dx, dy, dz);
                  }
                  break;
               case DISPENSER_MINECART:
                  int j1 = 0;
                  int j2 = 1;
                  int k2 = 0;
                  double d18 = message.pos.x + j1 * 0.6;
                  double d24 = message.pos.y + j2 * 0.6;
                  double d28 = message.pos.z + k2 * 0.6;

                  for (int i3 = 0; i3 < 10; i3++) {
                     double d4 = ran.nextDouble() * 0.2 + 0.01;
                     double d6 = d18 + j1 * 0.01 + (ran.nextDouble() - 0.5) * k2 * 0.5;
                     double d8 = d24 + j2 * 0.01 + (ran.nextDouble() - 0.5) * j2 * 0.5;
                     double d30 = d28 + k2 * 0.01 + (ran.nextDouble() - 0.5) * j1 * 0.5;
                     double d9 = j1 * d4 + ran.nextGaussian() * 0.01;
                     double d10 = j2 * d4 + ran.nextGaussian() * 0.01;
                     double d11 = k2 * d4 + ran.nextGaussian() * 0.01;
                     l.addParticle(ParticleTypes.SMOKE, d6, d8, d30, d9, d10, d11);
                  }
                  break;
               case FLINT_BLOCK_IGNITE:
                  if (message.getFirstExtraData() != null && message.pos != null) {
                     boolean isIronMoving = message.getFirstExtraData() == 1;
                     BlockPos pos = BlockPos.containing(message.pos);

                     for (Direction ironDir : Direction.values()) {
                        BlockPos facingPos = pos.relative(ironDir);
                        BlockState facingState = l.getBlockState(facingPos);
                        if (isIronMoving
                           ? facingState.is(ModRegistry.FLINT_BLOCK.get())
                           : FlintBlock.canBlockCreateSpark(facingState, l, facingPos, ironDir.getOpposite())) {
                           for (int i = 0; i < 6; i++) {
                              ParticleUtil.spawnParticleOnFace(l, facingPos, ironDir.getOpposite(), ParticleTypes.CRIT, -0.5F, 0.5F, false);
                           }
                        }
                     }
                  }
                  break;
               case CONFETTI:
                  spawnConfettiParticles(message, l, ran);
                  break;
               case CONFETTI_EXPLOSION:
                  int radius = message.getFirstExtraData();
                  ParticleUtil.spawnParticleInASphere(
                     l,
                     message.pos.x,
                     message.pos.y + 1.0,
                     message.pos.z,
                     () -> ran.nextInt(6) == 0 ? (ParticleOptions)ModParticles.STREAMER_PARTICLE.get() : (ParticleOptions)ModParticles.CONFETTI_PARTICLE.get(),
                     radius * 40,
                     radius / 9.0F,
                     0.05F,
                     0.15F * radius / 3.0F
                  );
                  l.playLocalSound(
                     message.pos.x,
                     message.pos.y,
                     message.pos.z,
                     ModSounds.CONFETTI_POPPER.get(),
                     SoundSource.HOSTILE,
                     4.0F,
                     ran.nextFloat() * 0.2F + 0.5F,
                     false
                  );
                  break;
               case FEATHER:
                  int amount = message.getFirstExtraData() == null ? 1 : message.getFirstExtraData();
                  double dy = Mth.clamp(0.03 * message.dir.y / 7.0, 0.03, 0.055);

                  for (int i = 0; i < amount; i++) {
                     l.addParticle(
                        (ParticleOptions)ModParticles.FEATHER_PARTICLE.get(),
                        message.pos.x + ran.nextGaussian() * 0.35,
                        message.pos.y,
                        message.pos.z + ran.nextGaussian() * 0.35,
                        ran.nextGaussian() * 0.007,
                        dy * 0.5,
                        ran.nextGaussian() * 0.007
                     );
                  }
                  break;
               case WRENCH_ROTATION:
                  if (ClientConfigs.Items.WRENCH_PARTICLES.get()) {
                     l.addParticle(
                        (ParticleOptions)ModParticles.ROTATION_TRAIL_EMITTER.get(),
                        message.pos.x(),
                        message.pos.y(),
                        message.pos.z(),
                        message.getFirstExtraData().intValue(),
                        0.71,
                        -1.0
                     );
                  }
                  break;
               case PEARL_TELEPORT:
                  Vec3 start = message.pos;
                  Vec3 end = message.dir;

                  for (int j = 0; j < 64; j++) {
                     double delta = ran.nextDouble();
                     float f = (ran.nextFloat() - 0.5F) * 0.2F;
                     float f1 = (ran.nextFloat() - 0.5F) * 0.2F;
                     float f2 = (ran.nextFloat() - 0.5F) * 0.2F;
                     double dx = Mth.lerp(delta, end.x(), start.x()) + (ran.nextDouble() - 0.5);
                     double dy = Mth.lerp(delta, end.y(), start.y()) + (ran.nextDouble() - 0.5) - 0.5;
                     double dz = Mth.lerp(delta, end.z(), start.z()) + (ran.nextDouble() - 0.5);
                     l.addParticle(ParticleTypes.PORTAL, dx, dy, dz, f, f1, f2);
                  }
            }
         }
      );
   }

   public static void spawnConfettiParticles(ClientBoundParticlePacket message, Level l, RandomSource ran) {
      float spread = 0.1F;
      Vec3 dir = message.dir;
      Vec3 pos = message.pos;
      float scale = (float)dir.length();

      for (int j = 0; j < 60; j++) {
         Vector3f facingDir = randomizeVector(ran, dir, spread).mul(scale * Mth.nextFloat(ran, 0.3F, 0.7F));
         ParticleOptions p = makeConfettiParticle(ran, message.getExtraData());
         l.addParticle(p, pos.x, pos.y, pos.z, facingDir.x, facingDir.y, facingDir.z);
      }

      l.playLocalSound(
         message.pos.x, message.pos.y, message.pos.z, ModSounds.CONFETTI_POPPER.get(), SoundSource.PLAYERS, 1.0F, ran.nextFloat() * 0.2F + 0.8F, false
      );
   }

   private static ParticleOptions makeConfettiParticle(RandomSource ran, List<Integer> colors) {
      boolean streamer = ran.nextInt(6) == 0;
      if (colors.isEmpty()) {
         return streamer ? (ParticleOptions)ModParticles.STREAMER_PARTICLE.get() : (ParticleOptions)ModParticles.CONFETTI_PARTICLE.get();
      }

      int pickedColor = colors.get(ran.nextInt(colors.size()));
      return streamer
         ? ColorParticleOption.create(ModParticles.STREAMER_PARTICLE_DYED.get(), pickedColor)
         : ColorParticleOption.create(ModParticles.CONFETTI_PARTICLE_DYED.get(), pickedColor);
   }

   public static void handleSetSlidingBlockEntityPacket(ClientBoundSetSlidingBlockEntityPacket m) {
      withLevelDo(l -> {
         if (!(l.getBlockEntity(m.pos()) instanceof MovingSlidyBlockEntity)) {
            BlockPos pos = m.pos();
            l.setBlock(m.pos(), m.state(), 64);
            Direction direction = m.direction();
            MovingSlidyBlockEntity be = MovingSlidyBlock.newMovingBlockEntity(pos, m.state(), m.movedState(), direction);
            l.setBlockEntity(be);
         }
      });
   }

   public static void handleSyncHourglassData(ClientBoundSendHourglassDataPacket packet) {
      withLevelDo(l -> {
         HourglassTimesManager.getInstance(l).setData(packet.hourglassTimes);
         Supplementaries.LOGGER.info("Synced Hourglass data");
      });
   }

   public static void handleSyncCapturedMobs(ClientBoundSendCapturedMobsPacket packet) {
      withLevelDo(l -> {
         CapturedMobHandler.getInstance(l).acceptData(packet.mobSet, packet.fish);
         Supplementaries.LOGGER.info("Synced Captured Mobs settings");
      });
   }

   public static void handleSyncCannonBoat(ClientBoundUpdateCannonBoatPacket packet) {
      withLevelDo(l -> {
         if (packet.target().findTileOrContainedTile(l) instanceof CannonBlockTile ct) {
            ct.loadWithComponents(packet.tileTag(), l.registryAccess());
         } else {
            Supplementaries.LOGGER.error("Could not find tile or contained tile for tile {}", packet.tileTag());
         }
      });
   }

   public static void handleFinalizeBookData(ClientBoundFinalizeBookDataPacket message) {
      withLevelDo(l -> PlaceableBookManager.registerBookPlacements(l.registryAccess()));
   }

   public static void showTime(ClientBoundDisplayClockTimePacket message) {
      withPlayerDo(p -> {
         Optional<Long> tOpt = message.time;
         String ob = "";
         String br = "";
         int time;
         if (tOpt.isEmpty()) {
            time = p.getRandom().nextInt(24000);
            ob = ob + ChatFormatting.OBFUSCATED;
            br = br + ChatFormatting.RESET;
         } else {
            time = (int)(tOpt.get() + 6000L) % 24000;
         }

         int minutes = (int)(time % 1000.0F / 1000.0F * 60.0F);
         int hours = time / 1000;
         String postfix = "";
         if (!ClientConfigs.Blocks.CLOCK_24H.get()) {
            postfix = time < 12000 ? " AM" : " PM";
            hours %= 12;
            if (hours == 0) {
               hours = 12;
            }
         }

         String text = ob + hours + br + ":" + ob + String.format("%02d", minutes) + br + postfix;
         p.displayClientMessage(Component.literal(text), true);
      });
   }

   public static Vector3f randomizeVector(RandomSource random, Vec3 mean, float spread) {
      Vector3f facing = mean.toVector3f();
      Vector3f ort = findOrthogonalVector(facing);
      ort.rotateAxis(random.nextFloat() * (float) (Math.PI * 2), facing.x, facing.y, facing.z);
      ort.mul((float)(random.nextGaussian() * spread));
      facing.add(ort).normalize();
      return facing;
   }

   private static Vector3f findOrthogonalVector(Vector3f v) {
      return Math.abs(v.x) > Math.abs(v.y) ? new Vector3f(-v.z, 0.0F, v.x).normalize() : new Vector3f(0.0F, v.z, -v.y).normalize();
   }

   public static void handleSyncAntiqueInkPacket(ClientBoundSyncAntiqueInk message) {
      withLevelDo(l -> {
         BlockEntity tile = l.getBlockEntity(message.pos());
         if (tile != null) {
            AntiqueInkItem.setAntiqueInk(tile, message.ink());
         }
      });
   }

   public static void handlePlaySongNotesPacket(ClientBoundPlaySongNotesPacket message) {
      withLevelDo(
         l -> {
            if (l.getEntity(message.entityID()) instanceof Player p && p.getUseItem().getItem() instanceof SongInstrumentItem instrumentItem) {
               IntListIterator var7 = message.notes().iterator();

               while (var7.hasNext()) {
                  int note = (Integer)var7.next();
                  if (note > 0) {
                     l.playSound(
                        Minecraft.getInstance().player,
                        p.getX(),
                        p.getY(),
                        p.getZ(),
                        instrumentItem.getSound(),
                        SoundSource.PLAYERS,
                        instrumentItem.getVolume(),
                        instrumentItem.getPitch(note)
                     );
                     instrumentItem.spawnNoteParticle(l, p, note);
                  }
               }
            }
         }
      );
   }

   public static void handleSyncTradesPacket(ClientBoundSyncTradesPacket message) {
      withPlayerDo(p -> {
         AbstractContainerMenu container = p.containerMenu;
         if (message.containerId == container.containerId && container instanceof RedMerchantMenu containerMenu) {
            containerMenu.setOffers(message.offers);
            containerMenu.setXp(message.villagerXp);
            containerMenu.setMerchantLevel(message.villagerLevel);
            containerMenu.setShowProgressBar(message.showProgress);
            containerMenu.setCanRestock(message.canRestock);
         }
      });
   }

   public static void handleSyncQuiverPacket(SyncEquippedQuiverPacket message) {
      withLevelDo(l -> {
         if (l.getEntity(message.entityID()) instanceof IQuiverEntity qe) {
            qe.supplementaries$setQuiver(message.heldQuiver());
         }
      });
   }

   public static void handleSyncPartyCreeper(SyncPartyCreeperPacket message) {
      withLevelDo(l -> {
         if (l.getEntity(message.entityID()) instanceof IPartyCreeper le) {
            le.supplementaries$setFestive(message.on());
         }
      });
   }

   public static void handleParrotPacket(ClientBoundFluteParrotsPacket message) {
      withLevelDo(l -> {
         Entity e = l.getEntity(message.playerId());
         if (!(e instanceof Player p)) {
            Supplementaries.LOGGER.error("Entity not found for parrot packet");
         } else {
            if (message.playing()) {
               BlockPos pos = e.blockPosition();

               for (LivingEntity livingEntity : l.getEntitiesOfClass(LivingEntity.class, new AABB(pos).inflate(3.0))) {
                  if (livingEntity instanceof IFluteParrot fp) {
                     fp.supplementaries$setPartyByFlute(p);
                  }
               }
            }

            setDisplayParrotsPartying(l, Either.left(p), message.playing());
         }
      });
   }

   public static void setDisplayParrotsPartying(Level level, Either<Player, BlockPos> source, boolean isPartying) {
      BlockPos pos;
      if (source.right().isPresent()) {
         pos = (BlockPos)source.right().get();
      } else {
         pos = ((Player)source.left().get()).blockPosition();
      }

      for (Player player : level.getEntitiesOfClass(Player.class, new AABB(pos).inflate(3.0))) {
         CompoundTag l = player.getShoulderEntityLeft();
         if (!l.isEmpty()) {
            l.putBoolean("record_playing", isPartying);
         }

         CompoundTag r = player.getShoulderEntityRight();
         if (!r.isEmpty()) {
            r.putBoolean("record_playing", isPartying);
         }
      }

      Player p = (Player)source.left().orElse(null);
      int r = 3;
      MutableBlockPos mut = pos.mutable();

      for (int x = pos.getX() - r; x < pos.getX() + r; x++) {
         for (int y = pos.getY() - r; y < pos.getY() + r; y++) {
            for (int z = pos.getZ() - r; z < pos.getZ() + r; z++) {
               MutableBlockPos ppp = mut.set(x, y, z);
               if (level.getBlockEntity(ppp) instanceof IMobContainerProvider te) {
                  MobContainer container = te.getMobContainer();
                  Entity e = container.getDisplayedMob(level, ppp.immutable());
                  if (p == null && e instanceof LivingEntity le) {
                     le.setRecordPlayingNearby(pos, isPartying);
                  } else if (p != null && e instanceof IFluteParrot fp && isPartying) {
                     fp.supplementaries$setPartyByFlute(p);
                  }
               }
            }
         }
      }
   }

   public static void handleExplosionPacket(ClientBoundCannonballExplosionPacket packet) {
      withLevelDo(l -> {
         Vec3 pos = packet.pos();
         float power = packet.power();
         List<BlockPos> toBlow = packet.toBlow();
         Vec3 knockback = packet.knockback();
         switch (packet.explosionType()) {
            case CANNONBALL:
               Explosion explosion = new CannonBallExplosion(l, null, pos.x, pos.y, pos.z, power, toBlow);
               explosion.finalizeExplosion(true);
               if (l.getEntity(packet.getId()) instanceof CannonBallEntity le && knockback != null) {
                  le.setDeltaMovement(knockback);
               }
         }
      });
   }

   public static void handleCannonControlPacket(ClientBoundControlCannonPacket message) {
      withLevelDo(l -> {
         if (message.target().findTileOrContainedTile(l) instanceof CannonBlockTile ct) {
            CannonController.startControlling(ct);
         }
      });
   }

   public static void handleCannonAnimation(ClientBoundCannonAnimationPacket message) {
      withLevelDo(l -> {
         if (message.target().findTileOrContainedTile(l) instanceof CannonBlockTile ct) {
            if (message.fire()) {
               playFiringEffects(ct);
            } else {
               playIgniteEffects(ct);
            }
         }
      });
   }

   private static void playIgniteEffects(CannonBlockTile tile) {
      Level level = tile.getLevel();
      Vec3 pos = tile.getGlobalPosition(1.0F);
      level.playLocalSound(pos.x, pos.y, pos.z, ModSounds.CANNON_IGNITE.get(), SoundSource.BLOCKS, 0.6F, 1.2F + level.getRandom().nextFloat() * 0.2F, false);
   }

   private static void playFiringEffects(CannonBlockTile cannon) {
      PoseStack poseStack = calculateGlobalCannonNozzleTransform(cannon);
      Level level = cannon.getLevel();
      Quaternionf rot = cannon.getWorldOrientation(1.0F);
      EntityAngles eulerAngles = EntityAngles.fromQuaternion(rot);
      float power = cannon.getPowerLevel();
      Vec3 pos = cannon.getGlobalPosition(1.0F);
      Vec3 speed = cannon.getGlobalVelocity();
      speed = speed.scale(0.3);
      CannonFireParticle.Options opt = new CannonFireParticle.Options(eulerAngles.pitch(), eulerAngles.yaw(), 1.0F);
      speed = Vec3.ZERO;
      Vec3 muzzle = cannon.getMuzzlePosition(1.0F);
      level.addParticle(opt, muzzle.x, muzzle.y, muzzle.z, speed.x, speed.y, speed.z);
      RandomSource ran = level.random;
      CannonUtils.spawnDustRing(level, poseStack, speed);
      CannonUtils.spawnSmokeTrail(level, poseStack, ran, speed);
      float soundPitch = 1.3F - power * 0.1F;
      float soundVolume = 2.0F + power * 0.6F;
      level.playLocalSound(pos.x, pos.y, pos.z, ModSounds.CANNON_FIRE.get(), SoundSource.BLOCKS, soundVolume, soundPitch, false);
   }

   private static PoseStack calculateGlobalCannonNozzleTransform(CannonBlockTile cannon) {
      PoseStack poseStack = new PoseStack();
      Vec3 muzzle = cannon.getMuzzlePosition(1.0F);
      poseStack.translate(muzzle.x, muzzle.y, muzzle.z);
      poseStack.mulPose(cannon.getWorldOrientation(1.0F));
      return poseStack;
   }
}

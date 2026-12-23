package com.railwayteam.railways.content.minecarts;

import com.railwayteam.railways.registry.CREntities;
import com.railwayteam.railways.registry.CRItems;
import com.railwayteam.railways.util.packet.PacketSender;
import java.lang.reflect.Field;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.AbstractMinecart.Type;
import net.minecraft.world.item.EitherHolder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.JukeboxPlayable;
import net.minecraft.world.item.JukeboxSong;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.JukeboxBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3d;

public class MinecartJukebox extends MinecartBlock {
   public static Type TYPE = null;
   private static final int COOLDOWN = 100;
   private static final int PARTICLE_INTERVAL = 20;
   private int cooldownCount = 0;
   private long ticksSinceSongStarted = 0L;
   private ItemStack disc = ItemStack.EMPTY;
   @OnlyIn(Dist.CLIENT)
   private MinecartJukebox.JukeboxCartSoundInstance sound;

   public static Type getJukeboxType() {
      if (TYPE == null) {
         TYPE = Type.valueOf("RAILWAY_JUKEBOX");
      }

      return TYPE;
   }

   public MinecartJukebox(EntityType<?> type, Level level) {
      super(type, level, Blocks.JUKEBOX);
   }

   public MinecartJukebox(Level level, double x, double y, double z) {
      super((EntityType<?>)CREntities.CART_JUKEBOX.get(), level, x, y, z, Blocks.JUKEBOX);
   }

   public int getComparatorOutput() {
      JukeboxPlayable playable = (JukeboxPlayable)this.disc.get(DataComponents.JUKEBOX_PLAYABLE);
      return playable != null ? playable.song().holder().map(Holder::value).<Integer>map(JukeboxSong::comparatorOutput).orElse(0) : 0;
   }

   public Type getMinecartType() {
      return TYPE;
   }

   public void tick() {
      super.tick();
      if (this.cooldownCount > 0) {
         this.cooldownCount--;
      }

      if (!this.disc.isEmpty()) {
         if (!this.level().isClientSide && this.ticksSinceSongStarted % 20L == 0L) {
            this.spawnMusicParticles();
         }

         this.ticksSinceSongStarted++;
      }
   }

   private void spawnMusicParticles() {
      if (this.level() instanceof ServerLevel serverLevel) {
         double offsetX = (this.level().getRandom().nextDouble() - 0.5) * 0.5;
         double offsetZ = (this.level().getRandom().nextDouble() - 0.5) * 0.5;
         Vec3 pos = this.position().add(offsetX, 1.2, offsetZ);
         float noteColor = this.level().getRandom().nextInt(4) / 24.0F;
         serverLevel.sendParticles(ParticleTypes.NOTE, pos.x(), pos.y(), pos.z(), 0, noteColor, 0.0, 0.0, 1.0);
      }
   }

   public void activateMinecart(int x, int y, int z, boolean active) {
      if (active && !this.level().isClientSide && this.cooldownCount <= 0) {
         this.cooldownCount = 100;
         if (!this.disc.isEmpty()) {
            PacketSender.updateJukeboxClientside(this, this.disc);
         }
      }
   }

   public ItemStack getPickResult() {
      return CRItems.ITEM_JUKEBOXCART.asStack();
   }

   @NotNull
   public InteractionResult interact(@NotNull Player player, @NotNull InteractionHand hand) {
      InteractionResult ret = super.interact(player, hand);
      if (ret.consumesAction()) {
         return ret;
      }

      if (!this.level().isClientSide) {
         if (this.disc.isEmpty()) {
            ItemStack handStack = player.getItemInHand(hand);
            if (!handStack.has(DataComponents.JUKEBOX_PLAYABLE)) {
               return InteractionResult.PASS;
            }

            this.insertRecord(handStack);
            if (!player.isCreative()) {
               player.setItemInHand(hand, ItemStack.EMPTY);
            }

            player.awardStat(Stats.PLAY_RECORD);
         } else {
            this.__ejectRecord();
         }
      }

      return InteractionResult.sidedSuccess(this.level().isClientSide);
   }

   protected void readAdditionalSaveData(CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      if (compound.contains("Disc", 10)) {
         this.disc = ItemStack.parseOptional(this.level().registryAccess(), compound.getCompound("Disc"));
      }
   }

   protected void addAdditionalSaveData(CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      if (!this.disc.isEmpty()) {
         compound.put("Disc", this.disc.save(this.level().registryAccess()));
      }
   }

   public void insertRecord(ItemStack record) {
      this.disc = record.copy();
      this.ticksSinceSongStarted = 0L;
      if (this.content == null) {
         this.content = Blocks.JUKEBOX.defaultBlockState();
      }

      this.content = (BlockState)this.content.setValue(JukeboxBlock.HAS_RECORD, !this.disc.isEmpty());
      if (!this.level().isClientSide) {
         if (!this.disc.isEmpty()) {
            PacketSender.updateJukeboxClientside(this, this.disc);
         }
      } else if (!this.disc.isEmpty()) {
         if (this.sound != null && !this.sound.isStopped()) {
            this.sound.requestStop();
         } else {
            this.startPlaying();
         }
      } else if (this.sound != null) {
         this.sound.requestStop();
      }
   }

   private void __ejectRecord() {
      if (!this.level().isClientSide) {
         Vector3d pos = new Vector3d(this.position().x + 0.5, this.position().y + 1.0, this.position().z + 0.5);
         ItemEntity out = new ItemEntity(this.level(), pos.x, pos.y, pos.z, this.disc);
         out.setDefaultPickUpDelay();
         this.level().addFreshEntity(out);
         this.insertRecord(ItemStack.EMPTY);
      }
   }

   private void __insertRecord(ItemStack record) {
      this.insertRecord(record);
   }

   @OnlyIn(Dist.CLIENT)
   private void startPlaying() {
      if (!this.disc.isEmpty()) {
         JukeboxPlayable playable = (JukeboxPlayable)this.disc.get(DataComponents.JUKEBOX_PLAYABLE);
         if (playable == null) {
            return;
         }

         EitherHolder<JukeboxSong> songHolder = playable.song();
         Optional<Holder<JukeboxSong>> holderOptional = songHolder.holder();
         if (holderOptional.isEmpty()) {
            try {
               Class<? extends EitherHolder> holderClass = (Class<? extends EitherHolder>)songHolder.getClass();
               Field keyField = holderClass.getDeclaredField("key");
               keyField.setAccessible(true);
               Object keyValue = keyField.get(songHolder);
               if (keyValue != null) {
                  Minecraft mc = Minecraft.getInstance();
                  if (mc.level != null) {
                     RegistryAccess registryAccess = mc.level.registryAccess();
                     Registry<JukeboxSong> registry = registryAccess.registryOrThrow(Registries.JUKEBOX_SONG);
                     ResourceKey<JukeboxSong> resourceKey = (ResourceKey<JukeboxSong>)keyValue;
                     Optional<Reference<JukeboxSong>> resolvedHolderRef = registry.getHolder(resourceKey);
                     if (resolvedHolderRef.isPresent()) {
                        Reference<JukeboxSong> holderRef = resolvedHolderRef.get();
                        holderOptional = Optional.of(holderRef);
                     }
                  }
               }
            } catch (Exception var13) {
            }

            if (holderOptional.isEmpty()) {
               return;
            }
         }

         holderOptional.map(holder -> {
            JukeboxSong song = (JukeboxSong)holder.value();
            return (SoundEvent)song.soundEvent().value();
         }).ifPresent(soundEvent -> {
            if (soundEvent != null) {
               this.sound = new MinecartJukebox.JukeboxCartSoundInstance(soundEvent);
               Minecraft.getInstance().getSoundManager().play(this.sound);
            }
         });
      }
   }

   public void destroy(@NotNull DamageSource source) {
      super.destroy(source);
      if (!source.is(DamageTypeTags.IS_EXPLOSION)
         && this.level().getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS)
         && this.disc != null
         && !this.disc.isEmpty()) {
         this.spawnAtLocation(this.disc.copy());
         this.disc = ItemStack.EMPTY;
      }
   }

   @OnlyIn(Dist.CLIENT)
   public class JukeboxCartSoundInstance extends AbstractTickableSoundInstance {
      public JukeboxCartSoundInstance(SoundEvent event) {
         super(event, SoundSource.RECORDS, SoundInstance.createUnseededRandom());
         this.x = MinecartJukebox.this.blockPosition().getX() + 0.5;
         this.y = MinecartJukebox.this.blockPosition().getY() + 0.5;
         this.z = MinecartJukebox.this.blockPosition().getZ() + 0.5;
         this.looping = false;
         this.delay = 0;
         this.volume = 1.0F;
         this.pitch = 1.0F;
      }

      public void tick() {
         if (MinecartJukebox.this.isRemoved()) {
            this.requestStop();
         } else {
            this.x = MinecartJukebox.this.blockPosition().getX() + 0.5;
            this.y = MinecartJukebox.this.blockPosition().getY() + 0.5;
            this.z = MinecartJukebox.this.blockPosition().getZ() + 0.5;
         }
      }

      public void requestStop() {
         this.stop();
      }
   }
}

package dev.acoustics.client;

import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.client.resource.GunDisplayInstance;
import com.tacz.guns.client.resource.pojo.display.SoundData;
import com.tacz.guns.config.client.SoundConfig;
import dev.acoustics.Acoustics;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Iterator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.AbstractSoundInstance;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.Sound.Type;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.ConstantFloat;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = "acoustics", dist = Dist.CLIENT)
public final class SpatialAudio {
   private static final Deque<SpatialAudio.Report> active = new ArrayDeque<>();

   public SpatialAudio() {
      Acoustics.receive = SpatialAudio::play;
      NeoForge.EVENT_BUS.addListener(var0 -> active.clear());
      NeoForge.EVENT_BUS.addListener(var0 -> {
         SoundInstance var1 = var0.getSound();
         if (var1 != null) {
            ResourceLocation var2 = var1.getLocation();
            if (var2.getNamespace().equals("fracturepoint")) {
               if (var2.getPath().equals("item.armor.warborn_plate_insert") || var2.getPath().equals("item.armor.warborn_plate_remove")) {
                  LocalPlayer var3 = Minecraft.getInstance().player;
                  if (var3 == null || var3.distanceToSqr(var1.getX(), var1.getY(), var1.getZ()) >= 256.0) {
                     var0.setSound(null);
                  }
               }
            }
         }
      });
   }

   public static void play(Acoustics.Shot var0) {
      Minecraft var1 = Minecraft.getInstance();
      if (var1.level != null && var1.player != null && !(var1.player.getEyePosition().distanceToSqr(var0.origin()) >= var0.range() * var0.range())) {
         GunDisplayInstance var2 = (GunDisplayInstance)TimelessAPI.getGunDisplay(var0.display(), var0.gun()).orElse(null);
         if (var2 != null) {
            String var3 = var0.suppressed() ? "silence" : "shoot";
            SoundData var4 = var2.getSounds(var3 + "_3p");
            if (var4 == null) {
               var4 = var2.getSounds(var3);
            }

            if (var4 == null && var0.suppressed()) {
               var4 = var2.getSounds("shoot_3p");
            }

            if (var4 == null && var0.suppressed()) {
               var4 = var2.getSounds("shoot");
            }

            if (var4 != null) {
               ResourceLocation var5 = var4.getSound();
               ResourceLocation var6 = var5.withPath(var0x -> "tacz_sounds/" + var0x + ".ogg");
               SoundManager var7 = var1.getSoundManager();
               if (var1.getResourceManager().getResource(var6).isEmpty()) {
                  WeighedSoundEvents var8 = var7.getSoundEvent(var5);
                  if (var8 == null) {
                     return;
                  }

                  var6 = var8.getSound(var1.level.random).getPath();
               }

               active.removeIf(var1x -> !var7.isActive(var1x));
               int var12 = (Integer)SoundConfig.HIGH_FREQUENCY_SOUND_CONCURRENCY_LIMIT.get();
               if (var12 > 0) {
                  int var9 = 0;
                  Iterator var10 = active.descendingIterator();

                  while (var10.hasNext()) {
                     SpatialAudio.Report var11 = (SpatialAudio.Report)var10.next();
                     if (var11.owner == var0.shooter()) {
                        if (++var9 >= var12) {
                           var7.stop(var11);
                           var10.remove();
                        }
                     }
                  }
               }

               SpatialAudio.Report var13 = new SpatialAudio.Report(var0, var4, var6);
               active.addLast(var13);
               var7.play(var13);
            }
         }
      }
   }

   private static final class Report extends AbstractSoundInstance {
      final int owner;

      Report(Acoustics.Shot var1, SoundData var2, ResourceLocation var3) {
         super(var2.getSound(), SoundSource.PLAYERS, RandomSource.create());
         this.owner = var1.shooter();
         this.x = var1.origin().x;
         this.y = var1.origin().y;
         this.z = var1.origin().z;
         this.volume = Math.clamp(var2.resolveVolume(this.random, var1.volume()), 0.0F, 1.0F);
         this.pitch = var2.resolvePitch(this.random, var1.pitch());
         final ResourceLocation var4 = ResourceLocation.fromNamespaceAndPath("acoustics", "mono/" + var3.getNamespace() + "/" + var3.getPath());
         this.sound = new Sound(this.location, ConstantFloat.of(1.0F), ConstantFloat.of(1.0F), 1, Type.FILE, false, false, var1.range()) {
            public ResourceLocation getPath() {
               return var4;
            }
         };
      }

      public WeighedSoundEvents resolve(SoundManager var1) {
         WeighedSoundEvents var2 = new WeighedSoundEvents(this.location, null);
         var2.addSound(this.sound);
         return var2;
      }
   }
}

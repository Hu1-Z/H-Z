package dev.acoustics;

import com.tacz.guns.entity.EntityKineticBullet;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class Flyby {
   private static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, "acoustics");
   private static final DeferredHolder<SoundEvent, SoundEvent> PASS = SOUNDS.register(
      "flyby", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.parse("acoustics:flyby"))
   );
   public static final ThreadLocal<Boolean> TRACING = new ThreadLocal<>();
   private static final double RADIUS = 3.0;
   private final Set<Integer> heard = new HashSet<>();
   private Vec3 start;
   private Vec3 end;

   static void register(IEventBus var0) {
      SOUNDS.register(var0);
   }

   public static boolean supported(EntityKineticBullet var0) {
      ResourceLocation var1 = var0.getGunId();
      return var1 != null && (var1.getNamespace().equals("tacz") || var1.getNamespace().equals("daffas_arsenal"));
   }

   public static boolean openwork(BlockState param0) {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      // java.lang.ClassCastException: class org.jetbrains.java.decompiler.modules.decompiler.exps.AssignmentExprent cannot be cast to class org.jetbrains.java.decompiler.modules.decompiler.exps.VarExprent (org.jetbrains.java.decompiler.modules.decompiler.exps.AssignmentExprent and org.jetbrains.java.decompiler.modules.decompiler.exps.VarExprent are in unnamed module of loader 'app')
      //   at org.jetbrains.java.decompiler.modules.decompiler.SwitchHelper.findSyntheticDupVar(SwitchHelper.java:430)
      //   at org.jetbrains.java.decompiler.modules.decompiler.SwitchHelper$StringSwitch.isValid(SwitchHelper.java:929)
      //   at org.jetbrains.java.decompiler.modules.decompiler.SwitchHelper$Merged.match(SwitchHelper.java:1111)
      //   at org.jetbrains.java.decompiler.modules.decompiler.SwitchHelper$StringSwitch.match(SwitchHelper.java:901)
      //   at org.jetbrains.java.decompiler.modules.decompiler.SwitchHelper.trySimplifyStringSwitch(SwitchHelper.java:221)
      //   at org.jetbrains.java.decompiler.modules.decompiler.SwitchHelper.simplify(SwitchHelper.java:210)
      //   at org.jetbrains.java.decompiler.modules.decompiler.SwitchHelper.simplifySwitches(SwitchHelper.java:30)
      //   at org.jetbrains.java.decompiler.modules.decompiler.SwitchHelper.simplifySwitches(SwitchHelper.java:34)
      //   at org.jetbrains.java.decompiler.modules.decompiler.SwitchHelper.simplifySwitches(SwitchHelper.java:34)
      //   at org.jetbrains.java.decompiler.modules.decompiler.SwitchHelper.simplifySwitches(SwitchHelper.java:34)
      //   at org.jetbrains.java.decompiler.main.rels.MethodProcessor.codeToJava(MethodProcessor.java:410)
      //
      // Bytecode:
      // 00: aload 0
      // 01: getstatic net/minecraft/world/level/block/Blocks.IRON_BARS Lnet/minecraft/world/level/block/Block;
      // 04: invokevirtual net/minecraft/world/level/block/state/BlockState.is (Lnet/minecraft/world/level/block/Block;)Z
      // 07: ifne 1e
      // 0a: aload 0
      // 0b: getstatic net/minecraft/tags/BlockTags.FENCES Lnet/minecraft/tags/TagKey;
      // 0e: invokevirtual net/minecraft/world/level/block/state/BlockState.is (Lnet/minecraft/tags/TagKey;)Z
      // 11: ifne 1e
      // 14: aload 0
      // 15: invokevirtual net/minecraft/world/level/block/state/BlockState.getBlock ()Lnet/minecraft/world/level/block/Block;
      // 18: instanceof net/minecraft/world/level/block/FenceBlock
      // 1b: ifeq 20
      // 1e: bipush 1
      // 1f: ireturn
      // 20: getstatic net/minecraft/core/registries/BuiltInRegistries.BLOCK Lnet/minecraft/core/DefaultedRegistry;
      // 23: aload 0
      // 24: invokevirtual net/minecraft/world/level/block/state/BlockState.getBlock ()Lnet/minecraft/world/level/block/Block;
      // 27: invokeinterface net/minecraft/core/DefaultedRegistry.getKey (Ljava/lang/Object;)Lnet/minecraft/resources/ResourceLocation; 2
      // 2c: astore 1
      // 2d: aload 1
      // 2e: invokevirtual net/minecraft/resources/ResourceLocation.getPath ()Ljava/lang/String;
      // 31: astore 2
      // 32: aload 1
      // 33: invokevirtual net/minecraft/resources/ResourceLocation.getNamespace ()Ljava/lang/String;
      // 36: dup
      // 37: astore 3
      // 38: invokevirtual java/lang/String.hashCode ()I
      // 3b: lookupswitch 122 3 -538303630 33 353740905 45 1369685929 57
      // 5c: aload 3
      // 5d: ldc "immersive_weathering"
      // 5f: invokevirtual java/lang/String.equals (Ljava/lang/Object;)Z
      // 62: ifne 80
      // 65: goto b5
      // 68: aload 3
      // 69: ldc "immersiveweathering"
      // 6b: invokevirtual java/lang/String.equals (Ljava/lang/Object;)Z
      // 6e: ifne 80
      // 71: goto b5
      // 74: aload 3
      // 75: ldc "createdeco"
      // 77: invokevirtual java/lang/String.equals (Ljava/lang/Object;)Z
      // 7a: ifne 89
      // 7d: goto b5
      // 80: aload 2
      // 81: ldc "iron_bars"
      // 83: invokevirtual java/lang/String.endsWith (Ljava/lang/String;)Z
      // 86: goto b6
      // 89: aload 2
      // 8a: ldc "_catwalk_stairs"
      // 8c: invokevirtual java/lang/String.endsWith (Ljava/lang/String;)Z
      // 8f: ifne b1
      // 92: aload 2
      // 93: ldc "_catwalk"
      // 95: invokevirtual java/lang/String.endsWith (Ljava/lang/String;)Z
      // 98: ifne b1
      // 9b: aload 2
      // 9c: ldc "_catwalk_railing"
      // 9e: invokevirtual java/lang/String.endsWith (Ljava/lang/String;)Z
      // a1: ifne b1
      // a4: aload 2
      // a5: ldc "_ladder"
      // a7: invokevirtual java/lang/String.endsWith (Ljava/lang/String;)Z
      // aa: ifne b1
      // ad: bipush 0
      // ae: goto b6
      // b1: bipush 1
      // b2: goto b6
      // b5: bipush 0
      // b6: ireturn
   }

   public void begin(Vec3 var1, Vec3 var2) {
      this.start = var1;
      this.end = var2;
   }

   public void hit(int var1, Vec3 var2, boolean var3) {
      this.heard.add(var1);
      if (var3) {
         this.end = var2;
      }
   }

   public void finish(EntityKineticBullet var1) {
      Level var3;
      if (this.start != null && (var3 = var1.level()) instanceof ServerLevel) {
         ServerLevel var2 = (ServerLevel)var3;
         Vec3 var4 = this.start;
         this.start = null;
         Vec3 var5 = this.end.subtract(var4);
         double var6 = var5.lengthSqr();
         if (!(var6 < 1.0E-6)) {
            for (ServerPlayer var8 : var2.players()) {
               if (var8 != var1.getOwner() && var8.isAlive() && !var8.isSpectator() && !this.heard.contains(var8.getId())) {
                  Vec3 var10 = var8.getEyePosition();
                  double var11 = var10.subtract(var4).dot(var5) / var6;
                  if (!(var11 < 0.0) && !(var11 > 1.0)) {
                     Vec3 var13 = var4.add(var5.scale(var11));
                     double var14 = var13.distanceTo(var10);
                     if (!(var14 >= 3.0) && !var8.getBoundingBox().clip(var4, this.end).isPresent()) {
                        this.heard.add(var8.getId());
                        float var16 = (float)(0.85 * (1.0 - var14 / 3.0));
                        var8.connection
                           .send(
                              new ClientboundSoundPacket(
                                 PASS, SoundSource.PLAYERS, var13.x, var13.y, var13.z, var16, 0.9F + var2.random.nextFloat() * 0.2F, var2.random.nextLong()
                              )
                           );
                     }
                  }
               }
            }
         }
      }
   }
}

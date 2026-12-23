package dev.fieldmed;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.function.Predicate;
import me.xjqsh.lrtactical.api.event.ConsumableUseEvent;

final class Medicine {
   private Medicine() {
   }

   static void finished(ConsumableUseEvent param0) {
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
      //   at org.jetbrains.java.decompiler.modules.decompiler.SwitchHelper.simplifySwitches(SwitchHelper.java:34)
      //   at org.jetbrains.java.decompiler.modules.decompiler.SwitchHelper.simplifySwitches(SwitchHelper.java:34)
      //   at org.jetbrains.java.decompiler.modules.decompiler.SwitchHelper.simplifySwitches(SwitchHelper.java:34)
      //   at org.jetbrains.java.decompiler.modules.decompiler.SwitchHelper.simplifySwitches(SwitchHelper.java:34)
      //   at org.jetbrains.java.decompiler.main.rels.MethodProcessor.codeToJava(MethodProcessor.java:410)
      //
      // Bytecode:
      // 000: aload 0
      // 001: invokevirtual me/xjqsh/lrtactical/api/event/ConsumableUseEvent.getUser ()Lnet/minecraft/world/entity/LivingEntity;
      // 004: dup
      // 005: astore 2
      // 006: instanceof net/minecraft/server/level/ServerPlayer
      // 009: ifeq 027
      // 00c: aload 2
      // 00d: checkcast net/minecraft/server/level/ServerPlayer
      // 010: astore 1
      // 011: aload 1
      // 012: invokevirtual net/minecraft/server/level/ServerPlayer.isAlive ()Z
      // 015: ifeq 027
      // 018: ldc "lrtactical"
      // 01a: aload 0
      // 01b: invokevirtual me/xjqsh/lrtactical/api/event/ConsumableUseEvent.getConsumableId ()Lnet/minecraft/resources/ResourceLocation;
      // 01e: invokevirtual net/minecraft/resources/ResourceLocation.getNamespace ()Ljava/lang/String;
      // 021: invokevirtual java/lang/String.equals (Ljava/lang/Object;)Z
      // 024: ifne 028
      // 027: return
      // 028: aload 1
      // 029: invokestatic dev/fieldmed/FieldMedicine.state (Lnet/minecraft/server/level/ServerPlayer;)Ldev/fieldmed/HealthState;
      // 02c: astore 3
      // 02d: aload 0
      // 02e: invokevirtual me/xjqsh/lrtactical/api/event/ConsumableUseEvent.getConsumableId ()Lnet/minecraft/resources/ResourceLocation;
      // 031: invokevirtual net/minecraft/resources/ResourceLocation.getPath ()Ljava/lang/String;
      // 034: dup
      // 035: astore 5
      // 037: invokevirtual java/lang/String.hashCode ()I
      // 03a: lookupswitch 515 10 -2028533954 90 -1367602500 103 -1224317007 116 -1148845762 129 -1027322149 142 -897679105 155 -891051833 168 96522 181 98633 194 417477903 207
      // 094: aload 5
      // 096: ldc "ibuprofen"
      // 098: invokevirtual java/lang/String.equals (Ljava/lang/Object;)Z
      // 09b: ifne 182
      // 09e: goto 23d
      // 0a1: aload 5
      // 0a3: ldc "carfak"
      // 0a5: invokevirtual java/lang/String.equals (Ljava/lang/Object;)Z
      // 0a8: ifne 14c
      // 0ab: goto 23d
      // 0ae: aload 5
      // 0b0: ldc "vaseline"
      // 0b2: invokevirtual java/lang/String.equals (Ljava/lang/Object;)Z
      // 0b5: ifne 15e
      // 0b8: goto 23d
      // 0bb: aload 5
      // 0bd: ldc "blood_pack"
      // 0bf: invokevirtual java/lang/String.equals (Ljava/lang/Object;)Z
      // 0c2: ifne 211
      // 0c5: goto 23d
      // 0c8: aload 5
      // 0ca: ldc "goldenstar"
      // 0cc: invokevirtual java/lang/String.equals (Ljava/lang/Object;)Z
      // 0cf: ifne 170
      // 0d2: goto 23d
      // 0d5: aload 5
      // 0d7: ldc "amoxicillin"
      // 0d9: invokevirtual java/lang/String.equals (Ljava/lang/Object;)Z
      // 0dc: ifne 1a1
      // 0df: goto 23d
      // 0e2: aload 5
      // 0e4: ldc "surv12"
      // 0e6: invokevirtual java/lang/String.equals (Ljava/lang/Object;)Z
      // 0e9: ifne 128
      // 0ec: goto 23d
      // 0ef: aload 5
      // 0f1: ldc "ai2"
      // 0f3: invokevirtual java/lang/String.equals (Ljava/lang/Object;)Z
      // 0f6: ifne 13a
      // 0f9: goto 23d
      // 0fc: aload 5
      // 0fe: ldc "cms"
      // 100: invokevirtual java/lang/String.equals (Ljava/lang/Object;)Z
      // 103: ifne 116
      // 106: goto 23d
      // 109: aload 5
      // 10b: ldc "amoxycillin"
      // 10d: invokevirtual java/lang/String.equals (Ljava/lang/Object;)Z
      // 110: ifne 1a1
      // 113: goto 23d
      // 116: aload 3
      // 117: bipush 1
      // 118: aload 3
      // 119: invokedynamic test (Ldev/fieldmed/HealthState;)Ljava/util/function/Predicate; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;)Z, dev/fieldmed/Medicine.lambda$0 (Ldev/fieldmed/HealthState;Ldev/fieldmed/BodyPart;)Z, (Ldev/fieldmed/BodyPart;)Z ]
      // 11e: bipush 0
      // 11f: invokestatic dev/fieldmed/Medicine.apply (Ldev/fieldmed/HealthState;ILjava/util/function/Predicate;Z)Z
      // 122: invokestatic java/lang/Boolean.valueOf (Z)Ljava/lang/Boolean;
      // 125: goto 23e
      // 128: aload 3
      // 129: bipush 2
      // 12a: aload 3
      // 12b: invokedynamic test (Ldev/fieldmed/HealthState;)Ljava/util/function/Predicate; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;)Z, dev/fieldmed/Medicine.lambda$1 (Ldev/fieldmed/HealthState;Ldev/fieldmed/BodyPart;)Z, (Ldev/fieldmed/BodyPart;)Z ]
      // 130: bipush 0
      // 131: invokestatic dev/fieldmed/Medicine.apply (Ldev/fieldmed/HealthState;ILjava/util/function/Predicate;Z)Z
      // 134: invokestatic java/lang/Boolean.valueOf (Z)Ljava/lang/Boolean;
      // 137: goto 23e
      // 13a: aload 3
      // 13b: bipush 1
      // 13c: aload 3
      // 13d: invokedynamic test (Ldev/fieldmed/HealthState;)Ljava/util/function/Predicate; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;)Z, dev/fieldmed/Medicine.lambda$2 (Ldev/fieldmed/HealthState;Ldev/fieldmed/BodyPart;)Z, (Ldev/fieldmed/BodyPart;)Z ]
      // 142: bipush 0
      // 143: invokestatic dev/fieldmed/Medicine.apply (Ldev/fieldmed/HealthState;ILjava/util/function/Predicate;Z)Z
      // 146: invokestatic java/lang/Boolean.valueOf (Z)Ljava/lang/Boolean;
      // 149: goto 23e
      // 14c: aload 3
      // 14d: bipush 2
      // 14e: aload 3
      // 14f: invokedynamic test (Ldev/fieldmed/HealthState;)Ljava/util/function/Predicate; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;)Z, dev/fieldmed/Medicine.lambda$3 (Ldev/fieldmed/HealthState;Ldev/fieldmed/BodyPart;)Z, (Ldev/fieldmed/BodyPart;)Z ]
      // 154: bipush 1
      // 155: invokestatic dev/fieldmed/Medicine.apply (Ldev/fieldmed/HealthState;ILjava/util/function/Predicate;Z)Z
      // 158: invokestatic java/lang/Boolean.valueOf (Z)Ljava/lang/Boolean;
      // 15b: goto 23e
      // 15e: aload 3
      // 15f: bipush 1
      // 160: aload 3
      // 161: invokedynamic test (Ldev/fieldmed/HealthState;)Ljava/util/function/Predicate; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;)Z, dev/fieldmed/Medicine.lambda$4 (Ldev/fieldmed/HealthState;Ldev/fieldmed/BodyPart;)Z, (Ldev/fieldmed/BodyPart;)Z ]
      // 166: bipush 1
      // 167: invokestatic dev/fieldmed/Medicine.apply (Ldev/fieldmed/HealthState;ILjava/util/function/Predicate;Z)Z
      // 16a: invokestatic java/lang/Boolean.valueOf (Z)Ljava/lang/Boolean;
      // 16d: goto 23e
      // 170: aload 3
      // 171: bipush 2
      // 172: aload 3
      // 173: invokedynamic test (Ldev/fieldmed/HealthState;)Ljava/util/function/Predicate; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;)Z, dev/fieldmed/Medicine.lambda$5 (Ldev/fieldmed/HealthState;Ldev/fieldmed/BodyPart;)Z, (Ldev/fieldmed/BodyPart;)Z ]
      // 178: bipush 1
      // 179: invokestatic dev/fieldmed/Medicine.apply (Ldev/fieldmed/HealthState;ILjava/util/function/Predicate;Z)Z
      // 17c: invokestatic java/lang/Boolean.valueOf (Z)Ljava/lang/Boolean;
      // 17f: goto 23e
      // 182: aload 3
      // 183: getstatic dev/fieldmed/HealthConfig.PAINKILLER Lnet/neoforged/neoforge/common/ModConfigSpec$IntValue;
      // 186: invokevirtual net/neoforged/neoforge/common/ModConfigSpec$IntValue.get ()Ljava/lang/Object;
      // 189: checkcast java/lang/Integer
      // 18c: invokevirtual java/lang/Integer.intValue ()I
      // 18f: putfield dev/fieldmed/HealthState.limbMedicine I
      // 192: aload 1
      // 193: aload 3
      // 194: getstatic net/minecraft/world/effect/MobEffects.MOVEMENT_SLOWDOWN Lnet/minecraft/core/Holder;
      // 197: invokestatic dev/fieldmed/HealthEffects.clearInjuryEffect (Lnet/minecraft/server/level/ServerPlayer;Ldev/fieldmed/HealthState;Lnet/minecraft/core/Holder;)V
      // 19a: bipush 1
      // 19b: invokestatic java/lang/Boolean.valueOf (Z)Ljava/lang/Boolean;
      // 19e: goto 23e
      // 1a1: aload 1
      // 1a2: invokestatic dev/fieldmed/HealthNetwork.stopConcussion (Lnet/minecraft/server/level/ServerPlayer;)V
      // 1a5: aload 3
      // 1a6: getstatic dev/fieldmed/HealthConfig.PAINKILLER Lnet/neoforged/neoforge/common/ModConfigSpec$IntValue;
      // 1a9: invokevirtual net/neoforged/neoforge/common/ModConfigSpec$IntValue.get ()Ljava/lang/Object;
      // 1ac: checkcast java/lang/Integer
      // 1af: invokevirtual java/lang/Integer.intValue ()I
      // 1b2: putfield dev/fieldmed/HealthState.coreMedicine I
      // 1b5: aload 1
      // 1b6: aload 3
      // 1b7: getstatic net/minecraft/world/effect/MobEffects.CONFUSION Lnet/minecraft/core/Holder;
      // 1ba: invokestatic dev/fieldmed/HealthEffects.clearInjuryEffect (Lnet/minecraft/server/level/ServerPlayer;Ldev/fieldmed/HealthState;Lnet/minecraft/core/Holder;)V
      // 1bd: aload 3
      // 1be: invokevirtual dev/fieldmed/HealthState.faintTicks ()I
      // 1c1: ifgt 1cc
      // 1c4: aload 1
      // 1c5: aload 3
      // 1c6: getstatic net/minecraft/world/effect/MobEffects.DARKNESS Lnet/minecraft/core/Holder;
      // 1c9: invokestatic dev/fieldmed/HealthEffects.clearInjuryEffect (Lnet/minecraft/server/level/ServerPlayer;Ldev/fieldmed/HealthState;Lnet/minecraft/core/Holder;)V
      // 1cc: getstatic dev/fieldmed/BodyPart.HEAD Ldev/fieldmed/BodyPart;
      // 1cf: getstatic dev/fieldmed/BodyPart.CHEST Ldev/fieldmed/BodyPart;
      // 1d2: invokestatic java/util/List.of (Ljava/lang/Object;Ljava/lang/Object;)Ljava/util/List;
      // 1d5: invokeinterface java/util/List.iterator ()Ljava/util/Iterator; 1
      // 1da: astore 7
      // 1dc: goto 200
      // 1df: aload 7
      // 1e1: invokeinterface java/util/Iterator.next ()Ljava/lang/Object; 1
      // 1e6: checkcast dev/fieldmed/BodyPart
      // 1e9: astore 6
      // 1eb: aload 3
      // 1ec: aload 6
      // 1ee: invokevirtual dev/fieldmed/HealthState.grade (Ldev/fieldmed/BodyPart;)Ldev/fieldmed/BodyPart$Grade;
      // 1f1: getstatic dev/fieldmed/BodyPart$Grade.YELLOW Ldev/fieldmed/BodyPart$Grade;
      // 1f4: if_acmpne 200
      // 1f7: aload 3
      // 1f8: aload 6
      // 1fa: getstatic dev/fieldmed/BodyPart$Grade.GREEN Ldev/fieldmed/BodyPart$Grade;
      // 1fd: invokevirtual dev/fieldmed/HealthState.treat (Ldev/fieldmed/BodyPart;Ldev/fieldmed/BodyPart$Grade;)V
      // 200: aload 7
      // 202: invokeinterface java/util/Iterator.hasNext ()Z 1
      // 207: ifne 1df
      // 20a: bipush 1
      // 20b: invokestatic java/lang/Boolean.valueOf (Z)Ljava/lang/Boolean;
      // 20e: goto 23e
      // 211: aload 3
      // 212: getfield dev/fieldmed/HealthState.blood I
      // 215: istore 6
      // 217: aload 3
      // 218: sipush 3000
      // 21b: aload 3
      // 21c: getfield dev/fieldmed/HealthState.blood I
      // 21f: sipush 1000
      // 222: iadd
      // 223: invokestatic java/lang/Math.min (II)I
      // 226: putfield dev/fieldmed/HealthState.blood I
      // 229: aload 3
      // 22a: getfield dev/fieldmed/HealthState.blood I
      // 22d: iload 6
      // 22f: if_icmpeq 236
      // 232: bipush 1
      // 233: goto 237
      // 236: bipush 0
      // 237: invokestatic java/lang/Boolean.valueOf (Z)Ljava/lang/Boolean;
      // 23a: goto 23e
      // 23d: aconst_null
      // 23e: astore 4
      // 240: aload 4
      // 242: ifnonnull 246
      // 245: return
      // 246: aload 1
      // 247: aload 3
      // 248: invokestatic dev/fieldmed/HealthEffects.updateMaxHealth (Lnet/minecraft/server/level/ServerPlayer;Ldev/fieldmed/HealthState;)V
      // 24b: aload 1
      // 24c: bipush 0
      // 24d: invokestatic dev/fieldmed/HealthNetwork.sync (Lnet/minecraft/server/level/ServerPlayer;Z)V
      // 250: aload 1
      // 251: aload 4
      // 253: invokevirtual java/lang/Boolean.booleanValue ()Z
      // 256: ifeq 25e
      // 259: ldc "fieldmed.med.applied"
      // 25b: goto 260
      // 25e: ldc "fieldmed.med.no_target"
      // 260: invokestatic net/minecraft/network/chat/Component.translatable (Ljava/lang/String;)Lnet/minecraft/network/chat/MutableComponent;
      // 263: bipush 1
      // 264: invokevirtual net/minecraft/server/level/ServerPlayer.displayClientMessage (Lnet/minecraft/network/chat/Component;Z)V
      // 267: return
   }

   private static boolean bleedingVein(HealthState var0, BodyPart var1) {
      return var1 == BodyPart.GROIN && var0.veinBleed;
   }

   private static boolean eligibleBalm(HealthState var0, BodyPart var1) {
      return var1 != BodyPart.GROIN && var0.grade(var1) == BodyPart.Grade.YELLOW;
   }

   private static boolean eligibleMedkit(HealthState var0, BodyPart var1) {
      return var0.grade(var1) == BodyPart.Grade.YELLOW
         || var0.grade(var1) == BodyPart.Grade.RED
         || bleedingVein(var0, var1) && var0.grade(var1) != BodyPart.Grade.GREY;
   }

   private static boolean apply(HealthState var0, int var1, Predicate<BodyPart> var2, boolean var3) {
      ArrayList var4 = new ArrayList();
      BodyPart[] var8 = BodyPart.ALL;
      int var7 = BodyPart.ALL.length;

      for (int var6 = 0; var6 < var7; var6++) {
         BodyPart var5 = var8[var6];
         if ((var0.visible(var5) || var0.grade(var5).severe() || bleedingVein(var0, var5)) && var2.test(var5)) {
            var4.add(var5);
         }
      }

      var4.sort(
         Comparator.<BodyPart>comparingInt(var1x -> var1x.ordinal() == var0.selected ? 0 : 1)
            .thenComparingInt(var1x -> bleedingVein(var0, var1x) ? -1 : 0)
            .thenComparingInt(var1x -> -var0.grade(var1x).ordinal())
            .thenComparingDouble(var1x -> var0.hp[var1x.ordinal()] / var1x.max)
      );

      for (int var9 = 0; var9 < Math.min(var1, var4.size()); var9++) {
         BodyPart var10 = (BodyPart)var4.get(var9);

         BodyPart.Grade var11 = switch (var0.grade(var10)) {
            case GREEN, YELLOW -> BodyPart.Grade.GREEN;
            case RED -> var3 ? BodyPart.Grade.GREEN : BodyPart.Grade.YELLOW;
            case GREY -> BodyPart.Grade.RED;
         };
         var0.treat(var10, var11);
         if (var10 == BodyPart.GROIN) {
            var0.veinBleed = false;
         }
      }

      return !var4.isEmpty();
   }
}

package tailorworks.betterbloodoverlay_1_20_1;

import com.mojang.logging.LogUtils;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;

final class BetterCombatCompat {
   static boolean active;
   private static boolean tried;
   private static final List<long[]> pending = new ArrayList<>();

   private BetterCombatCompat() {
   }

   static void ensure() {
      if (!tried) {
         tried = true;

         try {
            Class<?> ev = Class.forName("net.bettercombat.api.client.BetterCombatClientEvents");
            Object pub = ev.getField("ATTACK_START").get(null);
            Class<?> lt = Class.forName("net.bettercombat.api.client.BetterCombatClientEvents$PlayerAttackStart");
            InvocationHandler h = (proxy, m, args) -> {
               // $VF: Couldn't be decompiled
               // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
               // java.lang.RuntimeException: invalid constant type: Ljava/io/Serializable; with value BetterBloodOverlay-BetterCombat
               //   at org.jetbrains.java.decompiler.modules.decompiler.exps.ConstExprent.toJava(ConstExprent.java:364)
               //   at org.jetbrains.java.decompiler.modules.decompiler.exps.SwitchExprent.toJava(SwitchExprent.java:152)
               //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.getCastedExprent(ExprProcessor.java:1054)
               //   at org.jetbrains.java.decompiler.modules.decompiler.exps.ExitExprent.toJava(ExitExprent.java:85)
               //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.listToJava(ExprProcessor.java:925)
               //   at org.jetbrains.java.decompiler.modules.decompiler.stats.BasicBlockStatement.toJava(BasicBlockStatement.java:87)
               //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.jmpWrapper(ExprProcessor.java:860)
               //   at org.jetbrains.java.decompiler.modules.decompiler.stats.SequenceStatement.toJava(SequenceStatement.java:107)
               //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.jmpWrapper(ExprProcessor.java:860)
               //   at org.jetbrains.java.decompiler.modules.decompiler.stats.IfStatement.toJava(IfStatement.java:238)
               //   at org.jetbrains.java.decompiler.modules.decompiler.stats.RootStatement.toJava(RootStatement.java:36)
               //   at org.jetbrains.java.decompiler.main.ClassWriter.methodLambdaToJava(ClassWriter.java:1017)
               //
               // Bytecode:
               // 00: aload 1
               // 01: invokevirtual java/lang/reflect/Method.getDeclaringClass ()Ljava/lang/Class;
               // 04: ldc java/lang/Object
               // 06: if_acmpne 88
               // 09: aload 1
               // 0a: invokevirtual java/lang/reflect/Method.getName ()Ljava/lang/String;
               // 0d: astore 3
               // 0e: bipush -1
               // 0f: istore 4
               // 11: aload 3
               // 12: invokevirtual java/lang/String.hashCode ()I
               // 15: lookupswitch 56 2 -1295482945 43 147696667 27
               // 30: aload 3
               // 31: ldc_w "hashCode"
               // 34: invokevirtual java/lang/String.equals (Ljava/lang/Object;)Z
               // 37: ifeq 4d
               // 3a: bipush 0
               // 3b: istore 4
               // 3d: goto 4d
               // 40: aload 3
               // 41: ldc_w "equals"
               // 44: invokevirtual java/lang/String.equals (Ljava/lang/Object;)Z
               // 47: ifeq 4d
               // 4a: bipush 1
               // 4b: istore 4
               // 4d: iload 4
               // 4f: lookupswitch 53 2 0 25 1 35
               // 68: aload 0
               // 69: invokestatic java/lang/System.identityHashCode (Ljava/lang/Object;)I
               // 6c: invokestatic java/lang/Integer.valueOf (I)Ljava/lang/Integer;
               // 6f: goto 87
               // 72: aload 0
               // 73: aload 2
               // 74: bipush 0
               // 75: aaload
               // 76: if_acmpne 7d
               // 79: bipush 1
               // 7a: goto 7e
               // 7d: bipush 0
               // 7e: invokestatic java/lang/Boolean.valueOf (Z)Ljava/lang/Boolean;
               // 81: goto 87
               // 84: ldc_w "BetterBloodOverlay-BetterCombat"
               // 87: areturn
               // 88: ldc_w "onPlayerAttackStart"
               // 8b: aload 1
               // 8c: invokevirtual java/lang/reflect/Method.getName ()Ljava/lang/String;
               // 8f: invokevirtual java/lang/String.equals (Ljava/lang/Object;)Z
               // 92: ifeq a9
               // 95: aload 2
               // 96: ifnull a9
               // 99: aload 2
               // 9a: arraylength
               // 9b: bipush 2
               // 9c: if_icmpne a9
               // 9f: aload 2
               // a0: bipush 1
               // a1: aaload
               // a2: invokestatic tailorworks/betterbloodoverlay_1_20_1/BetterCombatCompat.onStart (Ljava/lang/Object;)V
               // a5: goto a9
               // a8: astore 3
               // a9: aconst_null
               // aa: areturn
               // try (54 -> 58): 59 java/lang/Throwable
            };
            Object listener = Proxy.newProxyInstance(lt.getClassLoader(), new Class[]{lt}, h);
            pub.getClass().getMethod("register", Object.class).invoke(pub, listener);
            active = true;
            LogUtils.getLogger().info("[BetterBloodOverlay] Better Combat compat: cast-off follows its attack animations");
         } catch (ClassNotFoundException var5) {
         } catch (Throwable t) {
            LogUtils.getLogger().warn("[BetterBloodOverlay] Better Combat compat disabled: {}", t.toString());
         }
      }
   }

   private static Object call(Object o, String name) throws ReflectiveOperationException {
      return o.getClass().getMethod(name).invoke(o);
   }

   private static void onStart(Object hand) throws ReflectiveOperationException {
      Minecraft mc = Minecraft.getInstance();
      if (mc.player != null && mc.level != null) {
         String anim = String.valueOf(call(call(hand, "attack"), "animation")).toLowerCase(Locale.ROOT);
         if (System.getProperty("bbo.autotest") != null) {
            LogUtils.getLogger().info("[BBO-COMBAT] attack start: {} bloody={}", anim, WoundStore.isWeaponBloody(mc.player.getUUID(), mc.level.getGameTime()));
         }

         double upswing = 0.5;

         try {
            upswing = ((Number)call(hand, "upswingRate")).doubleValue();
         } catch (Throwable var13) {
         }

         boolean off = false;

         try {
            off = (Boolean)call(hand, "isOffHand");
         } catch (Throwable var12) {
         }

         long style = !anim.contains("stab") && !anim.contains("pierce") && !anim.contains("thrust")
            ? (!anim.contains("horizontal") && !anim.contains("sweep") && !anim.contains("spin") ? 0L : 1L)
            : 2L;
         boolean left = anim.contains("left") ^ off;
         float duration = Math.max(4.0F, mc.player.getCurrentItemAttackStrengthDelay());
         long fire = mc.level.getGameTime() + Math.max(1L, Math.round(duration * upswing * 0.9));
         pending.add(new long[]{fire, style, left ? 1L : 0L});
         if (pending.size() > 8) {
            pending.remove(0);
         }
      }
   }

   static void tick(ClientLevel level, long now) {
      if (!pending.isEmpty()) {
         Minecraft mc = Minecraft.getInstance();
         Iterator<long[]> it = pending.iterator();

         while (it.hasNext()) {
            long[] p = it.next();
            if (now >= p[0]) {
               it.remove();
               if (mc.player != null) {
                  ClientEventHandler.castOffNow(mc.player, now, (int)p[1], p[2] == 1L);
               }
            }
         }
      }
   }
}

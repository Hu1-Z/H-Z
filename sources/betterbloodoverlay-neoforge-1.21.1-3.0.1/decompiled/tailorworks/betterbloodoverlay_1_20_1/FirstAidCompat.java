package tailorworks.betterbloodoverlay_1_20_1;

import com.mojang.logging.LogUtils;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

final class FirstAidCompat {
   private static boolean tried;
   private static boolean active;
   private static final Map<UUID, long[]> lastHit = new ConcurrentHashMap<>();

   private FirstAidCompat() {
   }

   static void noteWound(LivingEntity e, Limb limb, float normV, DamageCategory cat) {
      if (e instanceof Player) {
         ensure();
         if (active && cat != DamageCategory.BURN) {
            long now = e.level().getGameTime();
            long[] prev = lastHit.get(e.getUUID());
            if (prev == null || prev[2] != now) {
               lastHit.put(e.getUUID(), new long[]{limb.ordinal(), Math.round(normV * 1000.0F), now});
            }
         }
      }
   }

   static void ensure() {
      if (!tried) {
         tried = true;

         try {
            Class<?> ev = Class.forName("ichttt.mods.firstaid.api.event.FirstAidLivingDamageEvent");
            Consumer<Object> handler = FirstAidCompat::onDamage;
            if (registerFabric(ev, handler)
               || registerForgeLike(ev, handler, "net.minecraftforge.common.MinecraftForge", "net.minecraftforge.eventbus.api.EventPriority")
               || registerForgeLike(ev, handler, "net.neoforged.neoforge.common.NeoForge", "net.neoforged.bus.api.EventPriority")) {
               active = true;
               LogUtils.getLogger().info("[BetterBloodOverlay] First Aid compat: damage goes to the body part actually hit");
            }
         } catch (ClassNotFoundException var2) {
         } catch (Throwable t) {
            LogUtils.getLogger().warn("[BetterBloodOverlay] First Aid compat disabled: {}", t.toString());
         }
      }
   }

   private static boolean registerFabric(Class<?> ev, Consumer<Object> handler) throws ReflectiveOperationException {
      Field f;
      try {
         f = ev.getField("EVENT");
      } catch (NoSuchFieldException e) {
         return false;
      }

      Object event = f.get(null);
      Class<?> cb = Class.forName("ichttt.mods.firstaid.api.event.FirstAidLivingDamageEvent$Callback");
      InvocationHandler h = (proxy, m, args) -> {
         // $VF: Couldn't be decompiled
         // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
         // java.lang.RuntimeException: invalid constant type: Ljava/io/Serializable; with value BetterBloodOverlay-FirstAid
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
         // 00: aload 2
         // 01: invokevirtual java/lang/reflect/Method.getDeclaringClass ()Ljava/lang/Class;
         // 04: ldc java/lang/Object
         // 06: if_acmpne 8c
         // 09: aload 2
         // 0a: invokevirtual java/lang/reflect/Method.getName ()Ljava/lang/String;
         // 0d: astore 4
         // 0f: bipush -1
         // 10: istore 5
         // 12: aload 4
         // 14: invokevirtual java/lang/String.hashCode ()I
         // 17: lookupswitch 56 2 -1295482945 42 147696667 25
         // 30: aload 4
         // 32: ldc_w "hashCode"
         // 35: invokevirtual java/lang/String.equals (Ljava/lang/Object;)Z
         // 38: ifeq 4f
         // 3b: bipush 0
         // 3c: istore 5
         // 3e: goto 4f
         // 41: aload 4
         // 43: ldc_w "equals"
         // 46: invokevirtual java/lang/String.equals (Ljava/lang/Object;)Z
         // 49: ifeq 4f
         // 4c: bipush 1
         // 4d: istore 5
         // 4f: iload 5
         // 51: lookupswitch 55 2 0 27 1 37
         // 6c: aload 1
         // 6d: invokestatic java/lang/System.identityHashCode (Ljava/lang/Object;)I
         // 70: invokestatic java/lang/Integer.valueOf (I)Ljava/lang/Integer;
         // 73: goto 8b
         // 76: aload 1
         // 77: aload 3
         // 78: bipush 0
         // 79: aaload
         // 7a: if_acmpne 81
         // 7d: bipush 1
         // 7e: goto 82
         // 81: bipush 0
         // 82: invokestatic java/lang/Boolean.valueOf (Z)Ljava/lang/Boolean;
         // 85: goto 8b
         // 88: ldc_w "BetterBloodOverlay-FirstAid"
         // 8b: areturn
         // 8c: aload 3
         // 8d: ifnull 9f
         // 90: aload 3
         // 91: arraylength
         // 92: bipush 1
         // 93: if_icmpne 9f
         // 96: aload 0
         // 97: aload 3
         // 98: bipush 0
         // 99: aaload
         // 9a: invokeinterface java/util/function/Consumer.accept (Ljava/lang/Object;)V 2
         // 9f: aconst_null
         // a0: areturn
      };
      Object listener = Proxy.newProxyInstance(cb.getClassLoader(), new Class[]{cb}, h);
      Class.forName("net.fabricmc.fabric.api.event.Event").getMethod("register", Object.class).invoke(event, listener);
      return true;
   }

   private static boolean registerForgeLike(Class<?> ev, Consumer<Object> handler, String busHolder, String prioCls) throws ReflectiveOperationException {
      Class<?> holder;
      try {
         holder = Class.forName(busHolder);
      } catch (ClassNotFoundException e) {
         return false;
      }

      Object bus = holder.getField("EVENT_BUS").get(null);
      Class<? extends Enum> prio = (Class<? extends Enum>)Class.forName(prioCls);

      for (Method m : bus.getClass().getMethods()) {
         Class<?>[] p = m.getParameterTypes();
         if (m.getName().equals("addListener")
            && p.length == 4
            && p[0] == prio
            && p[1] == boolean.class
            && p[2] == Class.class
            && Consumer.class.isAssignableFrom(p[3])) {
            m.invoke(bus, Enum.valueOf(prio, "NORMAL"), false, ev, handler);
            return true;
         }
      }

      return false;
   }

   private static Object call(Object o, String name) throws ReflectiveOperationException {
      return o.getClass().getMethod(name).invoke(o);
   }

   private static void onDamage(Object ev) {
      try {
         Object pl;
         try {
            pl = call(ev, "getPlayer");
         } catch (NoSuchMethodException e) {
            pl = call(ev, "getEntity");
         }

         if (!(pl instanceof Player player)) {
            return;
         }

         DamageSource src = (DamageSource)call(ev, "getSource");
         if (src.getEntity() == null && src.getDirectEntity() == null) {
            return;
         }

         long[] hit = lastHit.remove(player.getUUID());
         if (hit == null || hit[2] != player.level().getGameTime()) {
            return;
         }

         Object m1 = call(ev, "getBeforeDamage");
         Object m2 = call(ev, "getAfterDamage");
         Class<?> partEnum = Class.forName("ichttt.mods.firstaid.api.enums.EnumPlayerPart");
         Method fromEnum = m1.getClass().getMethod("getFromEnum", partEnum);
         Object[] parts = partEnum.getEnumConstants();
         float h1 = 0.0F;
         float h2 = 0.0F;

         for (Object pe : parts) {
            Object a = fromEnum.invoke(m1, pe);
            Object b = fromEnum.invoke(m2, pe);
            h1 += a.getClass().getField("currentHealth").getFloat(a);
            h2 += b.getClass().getField("currentHealth").getFloat(b);
         }

         Object after = h1 <= h2 ? m1 : m2;
         Object before = after == m1 ? m2 : m1;
         Limb limb = Limb.values()[(int)hit[0]];

         String targetName = switch (limb) {
            case HEAD -> "HEAD";
            case TORSO -> "BODY";
            case RIGHT_ARM -> "RIGHT_ARM";
            case LEFT_ARM -> "LEFT_ARM";
            case RIGHT_LEG -> hit[1] > 750L ? "RIGHT_FOOT" : "RIGHT_LEG";
            case LEFT_LEG -> hit[1] > 750L ? "LEFT_FOOT" : "LEFT_LEG";
         };
         Object targetPart = null;
         float total = 0.0F;
         StringBuilder from = new StringBuilder();
         Object[] dmg = parts;
         int left = dmg.length;
         int body = 0;

         for (; body < left; body++) {
            Object pe = dmg[body];
            Object a = fromEnum.invoke(after, pe);
            Object b = fromEnum.invoke(before, pe);
            Field hf = a.getClass().getField("currentHealth");
            float lost = hf.getFloat(b) - hf.getFloat(a);
            if (pe.toString().equals(targetName) || ((Enum)pe).name().equals(targetName)) {
               targetPart = a;
            }

            if (lost > 0.0F) {
               from.append(pe).append(String.format("=%.1f ", lost));
            }

            if (lost > 0.0F) {
               total += lost;
               hf.setFloat(a, hf.getFloat(a) + lost);
            }
         }

         if (targetPart == null || total <= 0.0F) {
            return;
         }

         if (System.getProperty("bbo.autotest") != null) {
            LogUtils.getLogger()
               .info(
                  "[BBO-FIRSTAID] {} hit on {}: moved {} from [{}] to {}",
                  new Object[]{player.getName().getString(), limb, total, from.toString().trim(), targetName}
               );
         }

         Method dmgx = targetPart.getClass().getMethod("damage", float.class, Player.class, boolean.class);
         float leftx = ((Number)dmgx.invoke(targetPart, total, player, true)).floatValue();
         if (leftx > 0.0F) {
            Object bodyx = fromEnum.invoke(after, Enum.valueOf(partEnum, "BODY"));
            if (bodyx != targetPart) {
               dmgx.invoke(bodyx, leftx, player, true);
            }
         }
      } catch (Throwable t) {
         active = false;
         LogUtils.getLogger().warn("[BetterBloodOverlay] First Aid compat disabled (API changed): {}", t.toString());
      }
   }
}

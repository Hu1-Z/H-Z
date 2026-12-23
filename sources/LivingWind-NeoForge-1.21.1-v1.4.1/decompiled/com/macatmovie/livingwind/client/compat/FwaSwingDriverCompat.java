package com.macatmovie.livingwind.client.compat;

import com.macatmovie.livingwind.config.ClientWindConfig;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.ChainBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class FwaSwingDriverCompat {
   private static final Logger LOGGER = LoggerFactory.getLogger("LivingWind/FWA");
   private static boolean attempted;

   private FwaSwingDriverCompat() {
   }

   public static synchronized void register() {
      if (!attempted) {
         attempted = true;

         try {
            Class<?> driversClass = Class.forName("fr.madu59.fwa.api.animations.SwingDrivers");
            Class<?> driverClass = Class.forName("fr.madu59.fwa.api.animations.SwingDriver");
            Class<?> swingClass = Class.forName("fr.madu59.fwa.api.animations.HangingSwing");
            Method getDriver = driversClass.getMethod("getDriver");
            Method register = driversClass.getMethod("register", driverClass);
            Method getSwing = driverClass.getMethod("getSwing", BlockPos.class, BlockState.class, double.class, swingClass);
            Field tiltX = swingClass.getField("tiltX");
            Field tiltZ = swingClass.getField("tiltZ");
            Field spin = swingClass.getField("spin");
            Object originalDriver = getDriver.invoke(null);
            if (originalDriver == null) {
               return;
            }

            InvocationHandler adapter = (proxyx, method, args) -> {
               if (method.getDeclaringClass() == Object.class) {
                  return switch (method.getName()) {
                     case "toString" -> "Living Wind FWA SwingDriver (wrapping " + originalDriver + ")";
                     case "hashCode" -> System.identityHashCode(proxyx);
                     case "equals" -> proxyx == args[0];
                     default -> throw new UnsupportedOperationException(method.toString());
                  };
               } else {
                  if (!"getSwing".equals(method.getName())) {
                     return invokeOriginal(getSwing, originalDriver, args);
                  }

                  boolean hasSwing = (Boolean)invokeOriginal(getSwing, originalDriver, args);
                  if (hasSwing && (Boolean)ClientWindConfig.FWA_WIND_COMPAT.get()) {
                     BlockPos pos = (BlockPos)args[0];
                     BlockState state = (BlockState)args[1];
                     FwaWindMotion.ObjectType type;
                     if (!(state.getBlock() instanceof LanternBlock)
                        && (!state.hasProperty(BlockStateProperties.HANGING) || !(Boolean)state.getValue(BlockStateProperties.HANGING))) {
                        if (!(state.getBlock() instanceof ChainBlock)) {
                           return true;
                        }

                        type = FwaWindMotion.ObjectType.CHAIN;
                     } else {
                        type = FwaWindMotion.ObjectType.LANTERN;
                     }

                     Object swing = args[3];
                     float x = tiltX.getFloat(swing);
                     float z = tiltZ.getFloat(swing);
                     float y = spin.getFloat(swing);
                     FwaWindMotion.Angles updated = FwaWindMotion.swingingForTick(pos, x, z, y, type, ((Number)args[2]).doubleValue());
                     tiltX.setFloat(swing, updated.x());
                     tiltZ.setFloat(swing, updated.z());
                     spin.setFloat(swing, updated.spin());
                     return true;
                  } else {
                     return hasSwing;
                  }
               }
            };
            Object proxy = Proxy.newProxyInstance(driverClass.getClassLoader(), new Class[]{driverClass}, adapter);
            register.invoke(null, proxy);
            LOGGER.info("Registered Living Wind with Fancy World Animations' SwingDrivers API");
         } catch (ClassNotFoundException var12) {
         } catch (ReflectiveOperationException | LinkageError e) {
            LOGGER.warn("Could not register Fancy World Animations SwingDrivers API; FWA will use its default swings", e);
         }
      }
   }

   private static Object invokeOriginal(Method method, Object target, Object[] args) throws Throwable {
      try {
         return method.invoke(target, args);
      } catch (InvocationTargetException e) {
         throw e.getCause();
      }
   }
}

package org.admany.taczt.platform.forge.client;

import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.client.resource.GunDisplayInstance;
import java.lang.reflect.Method;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.admany.taczt.platform.forge.TacztForge;

final class ArcanaClientProbe {
   private static boolean complete;

   static void check(ItemStack original) {
      if (!complete && Boolean.getBoolean("taczt.benchmark.arcana")) {
         ItemStack stack = original.m_41777_();
         if (!stack.m_41784_().m_128461_("GunId").equals("tacztprobe:ak47")) {
            throw new IllegalStateException("Arcana probe needs the local underbarrel fixture");
         }

         Object renderer;
         Method getModel;
         Method getStateMachine;
         try {
            Class<?> rendererClass = Class.forName("com.tacz.guns.client.renderer.item.GunItemRendererWrapper");
            renderer = rendererClass.getConstructor().newInstance();
            getModel = rendererClass.getMethod("getModel", ItemStack.class);
            getStateMachine = rendererClass.getMethod("getStateMachine", ItemStack.class);
         } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot start Arcana renderer probe", failure);
         }

         for (int iteration = 0; iteration < 20; iteration++) {
            CompoundTag extras = stack.m_41784_().m_128469_("Extras");
            extras.m_128379_("UsingUnderBarrel", (iteration & 1) != 0);
            stack.m_41784_().m_128365_("Extras", extras);
            GunDisplayInstance expected = (GunDisplayInstance)TimelessAPI.getGunDisplay(
                  new ResourceLocation("tacztprobe", "sub_ak47_display"), new ResourceLocation("tacztprobe", "ak47")
               )
               .orElseThrow();
            GunDisplayInstance actual = BulletRenderLookupCache.getGunDisplay(stack).orElseThrow();

            try {
               if (actual != expected
                  || getModel.invoke(renderer, stack) != expected.getGunModel()
                  || getStateMachine.invoke(renderer, stack) != expected.getAnimationStateMachine()
                  || expected.getAnimationStateMachine() == null) {
                  throw new IllegalStateException("Arcana underbarrel display/model/state-machine mismatch at switch " + iteration);
               }
            } catch (ReflectiveOperationException failure) {
               throw new IllegalStateException("Arcana renderer probe failed", failure);
            }
         }

         complete = true;
         TacztForge.logBenchmark("ARCANA_PROBE_PASS switches=20 display/model/state-machine matched with cache warm");
      }
   }
}

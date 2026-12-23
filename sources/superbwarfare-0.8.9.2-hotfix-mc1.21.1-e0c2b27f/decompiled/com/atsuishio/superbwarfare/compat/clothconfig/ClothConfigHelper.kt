package com.atsuishio.superbwarfare.compat.clothconfig

import com.atsuishio.superbwarfare.compat.clothconfig.client.ControlClothConfig
import com.atsuishio.superbwarfare.compat.clothconfig.client.DisplayClothConfig
import com.atsuishio.superbwarfare.compat.clothconfig.client.KillMessageClothConfig
import com.atsuishio.superbwarfare.compat.clothconfig.client.ReloadClothConfig
import com.atsuishio.superbwarfare.compat.clothconfig.common.GameplayClothConfig
import java.util.function.Consumer
import me.shedaniel.clothconfig2.api.ConfigBuilder
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.Component
import net.neoforged.fml.ModContainer
import net.neoforged.fml.ModLoadingContext
import net.neoforged.neoforge.client.gui.IConfigScreenFactory
import net.neoforged.neoforge.common.ModConfigSpec.ConfigValue

public object ClothConfigHelper {
   public final val configBuilder: ConfigBuilder
      public final get() {
         val root: ConfigBuilder = ConfigBuilder.create().setTitle(Component.translatable("config.superbwarfare.title") as Component)
         root.setGlobalized(true)
         root.setGlobalizedExpanded(false)
         val entryBuilder: ConfigEntryBuilder = root.entryBuilder()
         val var10000: ReloadClothConfig = ReloadClothConfig.INSTANCE
         var10000.init(root, entryBuilder)
         KillMessageClothConfig.INSTANCE.init(root, entryBuilder)
         DisplayClothConfig.INSTANCE.init(root, entryBuilder)
         ControlClothConfig.INSTANCE.init(root, entryBuilder)
         GameplayClothConfig.INSTANCE.init(root, entryBuilder)
         return root
      }


   public fun registerScreen() {
      ModLoadingContext.get().registerExtensionPoint(IConfigScreenFactory::class.java, { 
         { var0: ModContainer, parent: Screen ->
            INSTANCE.getConfigScreen(parent)
         }
      })
   }

   public fun getConfigScreen(parent: Screen?): Screen {
      val var10000: Screen = this.configBuilder.setParentScreen(parent).build()
      return var10000
   }

   public fun <T : Any> setAndSave(spec: ConfigValue<T>, value: T) {
      spec.set(value)
      spec.save()
   }

   public fun <T : Any> save(spec: ConfigValue<T>): Consumer<T> {
      return { value: Any ->
         INSTANCE.setAndSave(`$spec`, value)
      }
   }
}

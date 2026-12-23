package com.atsuishio.superbwarfare

import com.atsuishio.superbwarfare.api.event.RegisterContainersEvent
import com.atsuishio.superbwarfare.client.MouseMovementHandler
import com.atsuishio.superbwarfare.client.renderer.ModParticleRenderTypes
import com.atsuishio.superbwarfare.client.renderer.molang.MolangVariable
import com.atsuishio.superbwarfare.compat.CompatHolder
import com.atsuishio.superbwarfare.compat.clothconfig.ClothConfigHelper
import com.atsuishio.superbwarfare.compat.coldsweat.ColdSweatCompatHandler
import com.atsuishio.superbwarfare.compat.ponder.SBWPonderPlugin
import com.atsuishio.superbwarfare.data.CustomData
import com.atsuishio.superbwarfare.init.ModAttachments
import com.atsuishio.superbwarfare.init.ModAttributes
import com.atsuishio.superbwarfare.init.ModBlockEntities
import com.atsuishio.superbwarfare.init.ModBlocks
import com.atsuishio.superbwarfare.init.ModCriteriaTriggers
import com.atsuishio.superbwarfare.init.ModDataComponents
import com.atsuishio.superbwarfare.init.ModDatapackRegistries
import com.atsuishio.superbwarfare.init.ModEntities
import com.atsuishio.superbwarfare.init.ModGameRules
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModMenuTypes
import com.atsuishio.superbwarfare.init.ModMobEffects
import com.atsuishio.superbwarfare.init.ModParticleTypes
import com.atsuishio.superbwarfare.init.ModPerks
import com.atsuishio.superbwarfare.init.ModPotions
import com.atsuishio.superbwarfare.init.ModRecipes
import com.atsuishio.superbwarfare.init.ModSerializers
import com.atsuishio.superbwarfare.init.ModSoundInstances
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.init.ModTabs
import com.atsuishio.superbwarfare.init.ModVillagers
import com.atsuishio.superbwarfare.network.NetworkRegistryKt
import com.atsuishio.superbwarfare.sound.SoundLimit
import com.atsuishio.superbwarfare.tiers.ModArmorMaterial
import java.util.ArrayList
import java.util.AbstractMap.SimpleEntry
import kotlin.jvm.internal.SourceDebugExtension
import net.createmod.ponder.foundation.PonderIndex
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.packs.PackType
import net.minecraft.server.packs.repository.PackSource
import net.minecraft.server.packs.repository.Pack.Position
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.IEventBus
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.ModContainer
import net.neoforged.fml.config.IConfigSpec
import net.neoforged.fml.config.ModConfig.Type
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent
import net.neoforged.fml.loading.FMLEnvironment
import net.neoforged.neoforge.client.event.RegisterShadersEvent
import net.neoforged.neoforge.common.NeoForge
import net.neoforged.neoforge.event.AddPackFindersEvent
import net.neoforged.neoforge.event.tick.ServerTickEvent.Post
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent
import net.neoforged.neoforge.registries.DataPackRegistryEvent.NewRegistry
import org.apache.logging.log4j.LogManager
import org.apache.logging.log4j.Logger
import org.jetbrains.annotations.NotNull

@net.neoforged.fml.common.Mod("superbwarfare")
@SourceDebugExtension(["SMAP\nMod.kt\nKotlin\n*S Kotlin\n*F\n+ 1 Mod.kt\ncom/atsuishio/superbwarfare/Mod\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n+ 3 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,169:1\n2756#2:170\n774#2:172\n865#2,2:173\n2756#2:175\n1#3:171\n1#3:176\n*S KotlinDebug\n*F\n+ 1 Mod.kt\ncom/atsuishio/superbwarfare/Mod\n*L\n117#1:170\n118#1:172\n118#1:173,2\n119#1:175\n117#1:171\n119#1:176\n*E\n"])
public class Mod(bus: IEventBus, container: ModContainer) {
   init {
      container.registerConfig(Type.CLIENT, CLIENT_CONFIG as IConfigSpec)
      container.registerConfig(Type.COMMON, COMMON_CONFIG as IConfigSpec)
      container.registerConfig(Type.SERVER, SERVER_CONFIG as IConfigSpec)
      ModPerks.INSTANCE.register(bus)
      ModSerializers.INSTANCE.REGISTRY.register(bus)
      ModSounds.INSTANCE.REGISTRY.register(bus)
      ModBlocks.INSTANCE.REGISTRY.register(bus)
      ModBlockEntities.REGISTRY.register(bus)
      ModItems.INSTANCE.register(bus)
      ModDataComponents.INSTANCE.register(bus)
      ModTabs.TABS.register(bus)
      ModEntities.INSTANCE.REGISTRY.register(bus)
      ModMobEffects.INSTANCE.REGISTRY.register(bus)
      ModParticleTypes.INSTANCE.REGISTRY.register(bus)
      ModPotions.INSTANCE.register(bus)
      ModMenuTypes.REGISTRY.register(bus)
      ModVillagers.INSTANCE.register(bus)
      ModRecipes.INSTANCE.register(bus)
      ModArmorMaterial.INSTANCE.MATERIALS.register(bus)
      ModAttributes.INSTANCE.ATTRIBUTES.register(bus)
      ModCriteriaTriggers.INSTANCE.REGISTRY.register(bus)
      ModAttachments.INSTANCE.ATTACHMENT_TYPES.register(bus)
      COMMAND_ARGUMENT_TYPES.register(bus)
      bus.addListener({ it: FMLClientSetupEvent ->
         `this$0`.onClientSetup(it)
      })
      bus.addListener({ it: FMLCommonSetupEvent ->
         `this$0`.onCommonSetup(`$bus`, it)
      })
      bus.addListener({ it: FMLCommonSetupEvent ->
         ModItems.INSTANCE.registerDispenserBehavior()
      })
      bus.addListener({ it: RegisterPayloadHandlersEvent ->
         NetworkRegistryKt.initializeNetwork(it)
      })
      bus.addListener({ it: AddPackFindersEvent ->
         `this$0`.onRegisterBuiltInResourcePacks(it)
      })
      bus.addListener({ it: NewRegistry ->
         val var10000: ModDatapackRegistries = ModDatapackRegistries.INSTANCE
         var10000.onNewRegistry(it)
      })
      bus.addListener({ it: RegisterShadersEvent ->
         val var10000: ModParticleRenderTypes = ModParticleRenderTypes.INSTANCE
         var10000.onRegisterShaders(it)
      })
      if (FMLEnvironment.dist === Dist.CLIENT) {
         CompatHolder.INSTANCE.hasMod("cloth_config", { 
            ClothConfigHelper.INSTANCE.registerScreen()
         })
      }

      if (ColdSweatCompatHandler.INSTANCE.hasMod()) {
         NeoForge.EVENT_BUS.addListener(com/atsuishio/superbwarfare/Mod##Lambda_8_229())
      }

      NeoForge.EVENT_BUS.register(this)
      if (FMLEnvironment.dist === Dist.CLIENT) {
         SoundLimit.INSTANCE.init()
      }

      CustomData.INSTANCE.load()
   }

   @SubscribeEvent
   private fun tick(event: Post) {
      this.executeWork(SERVER_QUEUE)
   }

   @SubscribeEvent
   private fun tick(event: net.neoforged.neoforge.client.event.ClientTickEvent.Post) {
      this.executeWork(CLIENT_QUEUE)
   }

   private fun executeWork(workQueueC: MutableCollection<SimpleEntry<Runnable, Int>>) {
      for (`element$iv` in workQueueC) {
         (`element$iv` as SimpleEntry).setValue(((`element$iv` as SimpleEntry).getValue() as java.lang.Number).intValue() - 1)
      }

      val var18: java.util.Collection = ArrayList()

      for (var24 in workQueueC) {
         if (((var24 as SimpleEntry).getValue() as java.lang.Number).intValue() <= 0) {
            var18.add(var24)
         }
      }

      for (var25 in var18 as java.util.List) {
         ((var25 as SimpleEntry).getKey() as Runnable).run()
      }

      workQueueC.removeAll(CollectionsKt.toSet(var18 as java.util.List))
   }

   private fun onCommonSetup(bus: IEventBus, event: FMLCommonSetupEvent) {
      bus.post(RegisterContainersEvent())
      event.enqueueWork({ 
         ModGameRules.INSTANCE.bootstrap()
      })
   }

   private fun onClientSetup(event: FMLClientSetupEvent) {
      MouseMovementHandler.init()
      MolangVariable.register()
      event.enqueueWork({ 
         ModSoundInstances.INSTANCE.init()
      })
      PonderIndex.addPlugin(SBWPonderPlugin.INSTANCE)
   }

   private fun onRegisterBuiltInResourcePacks(event: AddPackFindersEvent) {
      event.addPackFinders(
         Companion.loc("resourcepacks/sbw_legacy"),
         PackType.CLIENT_RESOURCES,
         Component.translatable("pack.superbwarfare.sbw_legacy") as Component,
         PackSource.BUILT_IN,
         false,
         Position.TOP
      )
   }

   @JvmStatic
   fun {
      val var10000: Logger = LogManager.getLogger(Mod.class)
      LOGGER = var10000
   }

   public companion object {
      public const val MODID: String = "superbwarfare"

      @JvmField
      @NotNull
      public final val ATTRIBUTE_MODIFIER: ResourceLocation

      @JvmField
      @NotNull
      public final val LOGGER: Logger

      private final val SERVER_QUEUE: MutableCollection<SimpleEntry<Runnable, Int>>
      private final val CLIENT_QUEUE: MutableCollection<SimpleEntry<Runnable, Int>>

      public fun loc(path: String): ResourceLocation {
         val var10000: ResourceLocation = ResourceLocation.fromNamespaceAndPath("superbwarfare", path)
         return var10000
      }

      public fun queueServerWork(tick: Int, action: Runnable): Boolean {
         return Mod.SERVER_QUEUE.add(SimpleEntry<>(action, tick))
      }

      public fun queueClientWork(tick: Int, action: Runnable): Boolean {
         return Mod.CLIENT_QUEUE.add(SimpleEntry<>(action, tick))
      }
   }
}

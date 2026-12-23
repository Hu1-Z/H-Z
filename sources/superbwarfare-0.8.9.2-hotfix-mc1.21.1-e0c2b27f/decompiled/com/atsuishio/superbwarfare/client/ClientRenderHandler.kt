package com.atsuishio.superbwarfare.client

import com.atsuishio.superbwarfare.client.animation.AnimationCurves
import com.atsuishio.superbwarfare.client.decorator.ContainerItemDecorator
import com.atsuishio.superbwarfare.client.decorator.LuckyContainerItemDecorator
import com.atsuishio.superbwarfare.client.decorator.VehicleKeyItemDecorator
import com.atsuishio.superbwarfare.client.model.curio.ParachuteModel
import com.atsuishio.superbwarfare.client.model.curio.ThermalImagingGogglesModel
import com.atsuishio.superbwarfare.client.overlay.AmmoBarOverlay
import com.atsuishio.superbwarfare.client.overlay.AmmoCountOverlay
import com.atsuishio.superbwarfare.client.overlay.ArmorPlateOverlay
import com.atsuishio.superbwarfare.client.overlay.CrossHairOverlay
import com.atsuishio.superbwarfare.client.overlay.DroneHudOverlay
import com.atsuishio.superbwarfare.client.overlay.GPWSOverlay
import com.atsuishio.superbwarfare.client.overlay.HandsomeFrameOverlay
import com.atsuishio.superbwarfare.client.overlay.HeatBarOverlay
import com.atsuishio.superbwarfare.client.overlay.IFFOverlay
import com.atsuishio.superbwarfare.client.overlay.IglaHudOverlay
import com.atsuishio.superbwarfare.client.overlay.ItemRendererFixOverlay
import com.atsuishio.superbwarfare.client.overlay.JavelinHudOverlay
import com.atsuishio.superbwarfare.client.overlay.KillMessageOverlay
import com.atsuishio.superbwarfare.client.overlay.MortarInfoOverlay
import com.atsuishio.superbwarfare.client.overlay.RedTriangleOverlay
import com.atsuishio.superbwarfare.client.overlay.SodayoRocketInfoOverlay
import com.atsuishio.superbwarfare.client.overlay.SpyglassRangeOverlay
import com.atsuishio.superbwarfare.client.overlay.StaminaOverlay
import com.atsuishio.superbwarfare.client.overlay.TowOverlay
import com.atsuishio.superbwarfare.client.overlay.Type63InfoOverlay
import com.atsuishio.superbwarfare.client.overlay.VehicleCrosshairOverlay
import com.atsuishio.superbwarfare.client.overlay.VehicleHudOverlay
import com.atsuishio.superbwarfare.client.overlay.VehicleMainWeaponHudOverlay
import com.atsuishio.superbwarfare.client.overlay.VehicleTeamOverlay
import com.atsuishio.superbwarfare.client.renderer.block.BlueprintResearchTableBlockEntityRenderer
import com.atsuishio.superbwarfare.client.renderer.block.ChargingStationBlockEntityRenderer
import com.atsuishio.superbwarfare.client.renderer.block.ContainerBlockEntityRenderer
import com.atsuishio.superbwarfare.client.renderer.block.FuMO25BlockEntityRenderer
import com.atsuishio.superbwarfare.client.renderer.block.LuckyContainerBlockEntityRenderer
import com.atsuishio.superbwarfare.client.renderer.block.SmallContainerBlockEntityRenderer
import com.atsuishio.superbwarfare.client.renderer.block.VehicleAssemblingTableBlockEntityRenderer
import com.atsuishio.superbwarfare.client.renderer.curio.ParachuteRenderer
import com.atsuishio.superbwarfare.client.renderer.curio.ThermalImagingGogglesRenderer
import com.atsuishio.superbwarfare.client.tooltip.component.BocekImageComponent
import com.atsuishio.superbwarfare.client.tooltip.component.CellImageComponent
import com.atsuishio.superbwarfare.client.tooltip.component.ChargingStationImageComponent
import com.atsuishio.superbwarfare.client.tooltip.component.DogTagImageComponent
import com.atsuishio.superbwarfare.client.tooltip.component.GunImageComponent
import com.atsuishio.superbwarfare.client.tooltip.component.SentinelImageComponent
import com.atsuishio.superbwarfare.init.ModBlockEntities
import com.atsuishio.superbwarfare.init.ModItems
import com.mojang.blaze3d.vertex.PoseStack
import java.util.UUID
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent
import net.minecraft.client.player.LocalPlayer
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.item.Item
import net.minecraft.world.level.ItemLike
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.phys.Vec3
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent
import net.neoforged.neoforge.client.event.RegisterItemDecorationsEvent
import net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterLayerDefinitions
import net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers
import top.theillusivec4.curios.api.client.CuriosRendererRegistry
import top.theillusivec4.curios.api.client.ICurioRenderer

@EventBusSubscriber([Dist.CLIENT])
public object ClientRenderHandler {
   @JvmStatic
   public final var bulletRenderOffset: Vec3?

   @JvmStatic
   public fun transformVirtualRenderPosition(stack: PoseStack, projectile: Projectile, partialTick: Float) {
      if (bulletRenderOffset != null) {
         val player: LocalPlayer = localPlayer
         if (player != null && projectile.getOwner() != null) {
            val var10000: UUID = player.getUUID()
            val var10001: Entity = projectile.getOwner()
            if (var10000 == var10001.getUUID()) {
               val var7: Double = 1
               val var9: Any = AnimationCurves.EASE_OUT_CIRC.apply(Math.min(1.0, (double)((float)projectile.tickCount + partialTick) / 5.0))
               val rate: Double = var7 - (var9 as java.lang.Number).doubleValue()
               val var8: Vec3 = bulletRenderOffset
               val offset: Vec3 = var8.subtract(projectile.position()).multiply(rate, rate, rate)
               stack.translate(offset.x, offset.y, offset.z)
               return
            }
         }
      }
   }

   @SubscribeEvent
   public fun registerTooltip(event: RegisterClientTooltipComponentFactoriesEvent) {
      event.register(GunImageComponent::class.java, { p0: Any ->
         `$tmp0`(p0) as ClientTooltipComponent
      })
      event.register(BocekImageComponent::class.java, { p0: Any ->
         `$tmp0`(p0) as ClientTooltipComponent
      })
      event.register(CellImageComponent::class.java, { p0: Any ->
         `$tmp0`(p0) as ClientTooltipComponent
      })
      event.register(SentinelImageComponent::class.java, { p0: Any ->
         `$tmp0`(p0) as ClientTooltipComponent
      })
      event.register(ChargingStationImageComponent::class.java, { p0: Any ->
         `$tmp0`(p0) as ClientTooltipComponent
      })
      event.register(DogTagImageComponent::class.java, { p0: Any ->
         `$tmp0`(p0) as ClientTooltipComponent
      })
   }

   @SubscribeEvent
   public fun registerRenderers(event: RegisterRenderers) {
      event.registerBlockEntityRenderer(ModBlockEntities.CONTAINER.get() as BlockEntityType, { var0: Context ->
         ContainerBlockEntityRenderer() as BlockEntityRenderer
      })
      event.registerBlockEntityRenderer(ModBlockEntities.FUMO_25.get() as BlockEntityType, { var0: Context ->
         FuMO25BlockEntityRenderer() as BlockEntityRenderer
      })
      event.registerBlockEntityRenderer(ModBlockEntities.CHARGING_STATION.get() as BlockEntityType, { var0: Context ->
         ChargingStationBlockEntityRenderer() as BlockEntityRenderer
      })
      event.registerBlockEntityRenderer(ModBlockEntities.SMALL_CONTAINER.get() as BlockEntityType, { var0: Context ->
         SmallContainerBlockEntityRenderer() as BlockEntityRenderer
      })
      event.registerBlockEntityRenderer(ModBlockEntities.LUCKY_CONTAINER.get() as BlockEntityType, { var0: Context ->
         LuckyContainerBlockEntityRenderer() as BlockEntityRenderer
      })
      event.registerBlockEntityRenderer(ModBlockEntities.VEHICLE_ASSEMBLING_TABLE.get() as BlockEntityType, { var0: Context ->
         VehicleAssemblingTableBlockEntityRenderer() as BlockEntityRenderer
      })
      event.registerBlockEntityRenderer(ModBlockEntities.BLUEPRINT_RESEARCH_TABLE.get() as BlockEntityType, { var0: Context ->
         BlueprintResearchTableBlockEntityRenderer() as BlockEntityRenderer
      })
   }

   @SubscribeEvent
   public fun registerOverlays(event: RegisterGuiLayersEvent) {
      event.registerBelowAll(KillMessageOverlay.INSTANCE.getID(), KillMessageOverlay.INSTANCE)
      event.registerBelow(KillMessageOverlay.INSTANCE.getID(), ArmorPlateOverlay.INSTANCE.getID(), ArmorPlateOverlay.INSTANCE)
      event.registerBelow(ArmorPlateOverlay.INSTANCE.getID(), AmmoBarOverlay.INSTANCE.getID(), AmmoBarOverlay.INSTANCE)
      event.registerBelow(AmmoBarOverlay.INSTANCE.getID(), IFFOverlay.INSTANCE.getID(), IFFOverlay.INSTANCE)
      event.registerBelow(IFFOverlay.INSTANCE.getID(), VehicleTeamOverlay.INSTANCE.getID(), VehicleTeamOverlay.INSTANCE)
      event.registerBelow(VehicleTeamOverlay.INSTANCE.getID(), JavelinHudOverlay.INSTANCE.getID(), JavelinHudOverlay.INSTANCE)
      event.registerBelow(JavelinHudOverlay.INSTANCE.getID(), IglaHudOverlay.INSTANCE.getID(), IglaHudOverlay.INSTANCE)
      event.registerBelow(IglaHudOverlay.INSTANCE.getID(), VehicleHudOverlay.INSTANCE.getID(), VehicleHudOverlay.INSTANCE)
      event.registerBelow(VehicleHudOverlay.INSTANCE.getID(), VehicleMainWeaponHudOverlay.INSTANCE.getID(), VehicleMainWeaponHudOverlay.INSTANCE)
      event.registerBelow(VehicleMainWeaponHudOverlay.INSTANCE.getID(), GPWSOverlay.INSTANCE.getID(), GPWSOverlay.INSTANCE)
      event.registerBelow(GPWSOverlay.INSTANCE.getID(), VehicleCrosshairOverlay.INSTANCE.getID(), VehicleCrosshairOverlay.INSTANCE)
      event.registerBelowAll(StaminaOverlay.INSTANCE.getID(), StaminaOverlay.INSTANCE)
      event.registerBelowAll(AmmoCountOverlay.INSTANCE.getID(), AmmoCountOverlay.INSTANCE)
      event.registerBelowAll(ItemRendererFixOverlay.INSTANCE.getID(), ItemRendererFixOverlay.INSTANCE)
      event.registerBelowAll(CrossHairOverlay.INSTANCE.getID(), CrossHairOverlay.INSTANCE)
      event.registerBelowAll(HeatBarOverlay.INSTANCE.getID(), HeatBarOverlay.INSTANCE)
      event.registerBelowAll(DroneHudOverlay.INSTANCE.getID(), DroneHudOverlay.INSTANCE)
      event.registerBelowAll(RedTriangleOverlay.INSTANCE.getID(), RedTriangleOverlay.INSTANCE)
      event.registerBelowAll(HandsomeFrameOverlay.INSTANCE.getID(), HandsomeFrameOverlay.INSTANCE)
      event.registerBelowAll(SpyglassRangeOverlay.INSTANCE.getID(), SpyglassRangeOverlay.INSTANCE)
      event.registerBelowAll(TowOverlay.INSTANCE.getID(), TowOverlay.INSTANCE)
      event.registerBelowAll(MortarInfoOverlay.INSTANCE.getID(), MortarInfoOverlay.INSTANCE)
      event.registerBelowAll(Type63InfoOverlay.INSTANCE.getID(), Type63InfoOverlay.INSTANCE)
      event.registerBelowAll(SodayoRocketInfoOverlay.INSTANCE.getID(), SodayoRocketInfoOverlay.INSTANCE)
   }

   @SubscribeEvent
   public fun registerItemDecorations(event: RegisterItemDecorationsEvent) {
      event.register(ModItems.CONTAINER.get() as ItemLike, ContainerItemDecorator())
      event.register(ModItems.LUCKY_CONTAINER.get() as ItemLike, LuckyContainerItemDecorator())
      event.register(ModItems.VEHICLE_KEY.get() as ItemLike, VehicleKeyItemDecorator())
   }

   @SubscribeEvent
   public fun onClientSetup(event: FMLClientSetupEvent) {
      CuriosRendererRegistry.register(ModItems.PARACHUTE.get() as Item, { 
         ParachuteRenderer() as ICurioRenderer
      })
      CuriosRendererRegistry.register(ModItems.THERMAL_IMAGING_GOGGLES.get() as Item, { 
         ThermalImagingGogglesRenderer() as ICurioRenderer
      })
   }

   @SubscribeEvent
   public fun registerLayer(event: RegisterLayerDefinitions) {
      event.registerLayerDefinition(ParachuteModel.Companion.LAYER_LOCATION, { 
         ParachuteModel.Companion.createBodyLayer()
      })
      event.registerLayerDefinition(ThermalImagingGogglesModel.Companion.LAYER_LOCATION, { 
         ThermalImagingGogglesModel.Companion.createBodyLayer()
      })
   }
}

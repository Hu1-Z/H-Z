package com.atsuishio.superbwarfare.client.screens

import com.atsuishio.superbwarfare.inventory.menu.FuMO25Menu
import com.atsuishio.superbwarfare.tools.SeekTool
import net.minecraft.client.player.LocalPlayer
import net.minecraft.core.BlockPos
import net.minecraft.core.Position
import net.minecraft.world.entity.Entity
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.client.event.ClientTickEvent.Post

@EventBusSubscriber([Dist.CLIENT])
public object FuMO25ScreenHelper {
   public const val TOLERANCE_DISTANCE_SQR: Int = 256

   @JvmStatic
   public final var pos: BlockPos?

   @JvmStatic
   public final var entities: List<Entity>?

   @SubscribeEvent
   public fun onClientTick(event: Post) {
      val var10000: LocalPlayer = mc.player
      if (var10000 != null) {
         val cameraPos: Vec3 = mc.gameRenderer.getMainCamera().getPosition()
         val var7: AbstractContainerMenu = var10000.containerMenu
         val var8: FuMO25Menu = var10000.containerMenu as? FuMO25Menu
         if ((var10000.containerMenu as? FuMO25Menu) != null) {
            if (pos != null) {
               val var9: BlockPos = pos
               if (var9.distToCenterSqr(cameraPos as Position) > 256.0) {
                  pos = BlockPos.containing(cameraPos as Position)
               }

               if (var8.energy <= 0L) {
                  resetEntities()
               } else {
                  val funcType: Long = var8.funcType
                  val var10: BlockPos = pos
                  val var10001: Level = var10000.level()
                  entities = SeekTool.getEntitiesWithinRange(var10, var10001, if (funcType == 1L) 128.0 else 96.0)
               }
            }
         }
      }
   }

   @JvmStatic
   public fun resetEntities() {
      if (entities != null) {
         entities = null
      }
   }
}

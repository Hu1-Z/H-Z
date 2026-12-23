package com.atsuishio.superbwarfare.script

import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BakedModelInstance
import com.mojang.blaze3d.vertex.PoseStack
import org.mozillaa.javascript.Context
import org.mozillaa.javascript.Function
import org.mozillaa.javascript.Script
import org.mozillaa.javascript.Scriptable
import org.mozillaa.javascript.ScriptableObject

public object VehicleScriptManager {
   public final val RHINO_CONTEXT: Context
   public final val SHARED_SCOPE: ScriptableObject

   public fun invokeTransform(
      scriptFunc: com.atsuishio.superbwarfare.script.VehicleScriptManager.ScriptFunction,
      vehicle: Any,
      model: BakedModelInstance,
      poseStack: PoseStack,
      entityYaw: Float,
      partialTicks: Float,
      renderer: Any
   ) {
      val ctx: Context = RHINO_CONTEXT
      val scope: Scriptable = scriptFunc.scope
      val func: Any = scope.get("transformCustomModelPart", scope)
      if (func is Function) {
         (func as Function).call(ctx, scope, scope, arrayOf(vehicle, model, poseStack, entityYaw, partialTicks, renderer))
      }
   }

   @JvmStatic
   fun {
      val var10000: Context = Context.enter()
      RHINO_CONTEXT = var10000
      val var0: ScriptableObject = RHINO_CONTEXT.initStandardObjects()
      SHARED_SCOPE = var0
   }

   public class ScriptFunction(script: Script, scope: Scriptable) {
      public final val script: Script
      public final val scope: Scriptable

      init {
         this.script = script
         this.scope = scope
      }
   }
}

package com.atsuishio.superbwarfare.script

import kotlin.jvm.internal.SourceDebugExtension
import org.mozillaa.javascript.Context
import org.mozillaa.javascript.Function
import org.mozillaa.javascript.Script
import org.mozillaa.javascript.Scriptable
import org.mozillaa.javascript.ScriptableObject

public object ScriptManager {
   public fun createSafeScript(name: String, source: String): com.atsuishio.superbwarfare.script.ScriptManager.CustomScript? {
      val cx: Context = Context.enter()

      try {
         if (!cx.stringIsCompilableUnit(source)) {
            return null
         } else {
            val scope: ScriptableObject = cx.initSafeStandardObjects()
            val script: Script = cx.compileString(source, name, 1, null)
            return ScriptManager.CustomScript(name, scope, script)
         }
      } finally {
         Context.exit()
      }
   }

   public fun createScript(name: String, source: String): com.atsuishio.superbwarfare.script.ScriptManager.CustomScript? {
      val cx: Context = Context.enter()

      try {
         if (!cx.stringIsCompilableUnit(source)) {
            return null
         } else {
            val scope: ScriptableObject = cx.initStandardObjects()
            val script: Script = cx.compileString(source, name, 1, null)
            return ScriptManager.CustomScript(name, scope, script)
         }
      } finally {
         Context.exit()
      }
   }

   @SourceDebugExtension(["SMAP\nScriptManager.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ScriptManager.kt\ncom/atsuishio/superbwarfare/script/ScriptManager$CustomScript\n+ 2 ArraysJVM.kt\nkotlin/collections/ArraysKt__ArraysJVMKt\n*L\n1#1,98:1\n37#2,2:99\n*S KotlinDebug\n*F\n+ 1 ScriptManager.kt\ncom/atsuishio/superbwarfare/script/ScriptManager$CustomScript\n*L\n61#1:99,2\n*E\n"])
   @JvmRecord
   public data class CustomScript(name: String, scope: ScriptableObject, script: Script) : Record {
      public final val name: String
      public final val scope: ScriptableObject
      public final val script: Script

      init {
         this.name = name
         this.scope = scope
         this.script = script
      }

      public fun exec(): Any {
         val cx: Context = Context.enter()

         try {
            val var10000: Any = this.script.exec(cx, this.scope as Scriptable, this.scope as Scriptable)
            return var10000
         } finally {
            Context.exit()
         }
      }

      public fun putProperty(name: String, value: Any) {
         ScriptableObject.putProperty(this.scope as Scriptable, name, value)
      }

      public fun putConstant(name: String, value: Any) {
         ScriptableObject.putConstProperty(this.scope as Scriptable, name, value)
      }

      public fun callFunction(functionName: String, vararg args: Any): Any? {
         val cx: Context = Context.enter()

         label39:
         try {
            val `$i$f$toTypedArray`: Any = this.scope.get(functionName, this.scope as Scriptable)
            return if ((`$i$f$toTypedArray` as? Function) == null)
               null
               else
               (`$i$f$toTypedArray` as? Function).call(cx, this.scope as Scriptable, this.scope as Scriptable, ArraysKt.toList(args).toArray(arrayOfNulls(0)))
            } finally {
            Context.exit()
         }
      }

      public operator fun component1(): String {
         return this.name
      }

      public operator fun component2(): ScriptableObject {
         return this.scope
      }

      public operator fun component3(): Script {
         return this.script
      }

      public fun copy(name: String = this.name, scope: ScriptableObject = this.scope, script: Script = this.script): com.atsuishio.superbwarfare.script.ScriptManager.CustomScript {
         return ScriptManager.CustomScript(name, scope, script)
      }

      public override fun toString(): String {
         return "CustomScript(name=${this.name}, scope=${this.scope}, script=${this.script})"
      }

      public override fun hashCode(): Int {
         return (this.name.hashCode() * 31 + this.scope.hashCode()) * 31 + this.script.hashCode()
      }

      public override operator fun equals(other: Any?): Boolean {
         label34@
         if (this === other) {
            return true
         } else {
            return other is ScriptManager.CustomScript
               && this.name == (other as ScriptManager.CustomScript).name
               && this.scope == (other as ScriptManager.CustomScript).scope
               && this.script == (other as ScriptManager.CustomScript).script
            }
      }
   }
}

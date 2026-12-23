package com.atsuishio.superbwarfare.data

import java.lang.annotation.ElementType
import java.lang.annotation.RetentionPolicy
import kotlin.reflect.KClass
import kotlinx.serialization.SerialInfo

@Retention(AnnotationRetention.RUNTIME)
@Target(allowedTargets = [AnnotationTarget.CLASS])
@java.lang.annotation.Retention(RetentionPolicy.RUNTIME)
@java.lang.annotation.Target([ElementType.TYPE])
@SerialInfo
annotation class STOFactory(
   val factory: KClass<out StringInstanceBuilder<*>>
) {
   // $VF: Class flags could not be determined
   @JvmSynthetic
   internal class Impl : STOFactory {
      fun Impl(factory: KClass<? extends StringInstanceBuilder<?>>) {
         this.factory = JvmClassMappingKt.getJavaClass(factory)
      }
   }
}

package com.atsuishio.superbwarfare.entity

import kotlin.reflect.KProperty
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.world.entity.Entity
import software.bernie.geckolib.animatable.GeoAnimatable
import software.bernie.geckolib.animation.AnimationState
import software.bernie.geckolib.animation.PlayState
import software.bernie.geckolib.animation.RawAnimation
import software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar

public fun <T : GeoAnimatable> AnimationState<T>.thenPlay(name: String): PlayState {
   val var10000: PlayState = `$this$thenPlay`.setAndContinue(RawAnimation.begin().thenPlay(name))
   return var10000
}

public fun <T : GeoAnimatable> AnimationState<T>.thenLoop(name: String): PlayState {
   val var10000: PlayState = `$this$thenLoop`.setAndContinue(RawAnimation.begin().thenLoop(name))
   return var10000
}

public inline fun <T : GeoAnimatable> T.buildControllers(data: ControllerRegistrar, builder: (ControllerBuilder<T>) -> Unit) {
   builder(ControllerBuilder<>(`$this$buildControllers`, data))
}

public operator fun <T : Any> EntityDataAccessor<T>.getValue(entity: Any?, prop: KProperty<*>): T {
   val var10000: Any = (entity as Entity).getEntityData().get(`$this$getValue`)
   return (T)var10000
}

public operator fun <T : Any> EntityDataAccessor<T>.setValue(entity: Any?, prop: KProperty<*>, value: T) {
   (entity as Entity).getEntityData().set(`$this$setValue`, value)
}

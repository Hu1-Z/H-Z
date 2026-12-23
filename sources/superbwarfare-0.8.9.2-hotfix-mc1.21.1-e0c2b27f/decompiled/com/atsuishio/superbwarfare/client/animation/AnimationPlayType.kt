package com.atsuishio.superbwarfare.client.animation

import com.google.gson.annotations.SerializedName
import com.maydaymemory.mae.control.runner.IAnimationState
import com.maydaymemory.mae.control.runner.LoopingState
import com.maydaymemory.mae.control.runner.PauseState
import com.maydaymemory.mae.control.runner.PlayingState
import com.maydaymemory.mae.control.runner.StopState
import java.util.Locale
import java.util.function.Supplier
import kotlin.enums.EnumEntries

public enum class AnimationPlayType(supplier: Supplier<IAnimationState>) {
   @SerializedName("play_once_stop")
   PLAY_ONCE_STOP({ 
      PlayingState({ 
         System.nanoTime()
      }, { 
         StopState() as IAnimationState
      }) as IAnimationState
   }),
   @SerializedName("play_once_hold")
   PLAY_ONCE_HOLD({ 
      PlayingState({ 
         System.nanoTime()
      }, { 
         PauseState() as IAnimationState
      }) as IAnimationState
   }),
   @SerializedName("loop")
   LOOP({ 
      LoopingState({ 
         System.nanoTime()
      }) as IAnimationState
   });

   public final val supplier: Supplier<IAnimationState>

   init {
      this.supplier = supplier
   }

   public fun state(): IAnimationState {
      val var10000: Any = this.supplier.get()
      return var10000 as IAnimationState
   }

   @JvmStatic
   fun getEntries(): EnumEntries<AnimationPlayType> {
      $ENTRIES
   }

   public companion object {
      public fun fromString(str: String?): AnimationPlayType {
         if (str == null) {
            return AnimationPlayType.LOOP
         } else {
            val var10000: Locale = Locale.ROOT
            val var4: java.lang.String = str.toLowerCase(var10000)
            return if (var4 == "play_once_stop")
               AnimationPlayType.PLAY_ONCE_STOP
               else
               (if (var4 == "play_once_hold") AnimationPlayType.PLAY_ONCE_HOLD else AnimationPlayType.LOOP)
            }
      }
   }
}

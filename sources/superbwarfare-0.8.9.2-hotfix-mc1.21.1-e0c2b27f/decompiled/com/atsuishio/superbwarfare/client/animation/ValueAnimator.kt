package com.atsuishio.superbwarfare.client.animation

public open class ValueAnimator<T>(duration: Long, defaultValue: Any) : AnimationTimer(duration, 0L, 2) {
   private final var oldValue: Any
   private final var newValue: Any

   init {
      this.oldValue = (T)defaultValue
      this.newValue = (T)defaultValue
   }

   public fun update(value: Any) {
      this.oldValue = this.newValue
      this.newValue = (T)value
   }

   public fun compareAndUpdate(value: Any) {
      this.compareAndUpdate((T)value, null)
   }

   public fun compareAndUpdate(value: Any, callback: Runnable?) {
      if (!(this.newValue == value)) {
         this.update((T)value)
         if (callback != null) {
            callback.run()
         }
      }
   }

   public fun reset(value: Any) {
      this.oldValue = (T)value
      this.newValue = (T)value
   }

   public fun oldValue(): Any {
      return this.oldValue
   }

   public fun newValue(): Any {
      return this.newValue
   }

   public companion object {
      public fun <T> create(size: Int, duration: Long, defaultValue: T): Array<ValueAnimator<T>> {
         var var5: Int = 0
         val var6: Array<ValueAnimator> = arrayOfNulls(size)

         while (var5 < size) {
            var6[var5] = ValueAnimator<>(duration, defaultValue)
            var5++
         }

         return var6
      }
   }
}

package com.atsuishio.superbwarfare.tools

import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import kotlin.reflect.KProperty1

@JvmName(name = "asIntCodecField")
public fun <O> KProperty1<O, Int>.asCodecField(name: String? = ...): RecordCodecBuilder<O, Int> {
   return createIntCodecField(`$this$asCodecField`, name)
}

@JvmName(name = "createIntCodecField")
public fun <O> createCodecField(prop: KProperty1<O, Int>, name: String? = ...): RecordCodecBuilder<O, Int> {
   var var10001: java.lang.String = name
   if (name == null) {
      var10001 = prop.getName()
   }

   val var10000: RecordCodecBuilder = Codec.INT.fieldOf(var10001).forGetter({ it: Any ->
      `$prop`.get(it) as Int
   })
   return var10000
}

@JvmName(name = "asFloatCodecField")
public fun <O> KProperty1<O, Float>.asCodecField(name: String? = ...): RecordCodecBuilder<O, Float> {
   return createFloatCodecField(`$this$asCodecField`, name)
}

@JvmName(name = "createFloatCodecField")
public fun <O> createCodecField(prop: KProperty1<O, Float>, name: String? = ...): RecordCodecBuilder<O, Float> {
   var var10001: java.lang.String = name
   if (name == null) {
      var10001 = prop.getName()
   }

   val var10000: RecordCodecBuilder = Codec.FLOAT.fieldOf(var10001).forGetter({ it: Any ->
      `$prop`.get(it) as java.lang.Float
   })
   return var10000
}

@JvmName(name = "asBooleanCodecField")
public fun <O> KProperty1<O, Boolean>.asCodecField(name: String? = ...): RecordCodecBuilder<O, Boolean> {
   return createBooleanCodecField(`$this$asCodecField`, name)
}

@JvmName(name = "createBooleanCodecField")
public fun <O> createCodecField(prop: KProperty1<O, Boolean>, name: String? = ...): RecordCodecBuilder<O, Boolean> {
   var var10001: java.lang.String = name
   if (name == null) {
      var10001 = prop.getName()
   }

   val var10000: RecordCodecBuilder = Codec.BOOL.fieldOf(var10001).forGetter({ it: Any ->
      `$prop`.get(it) as java.lang.Boolean
   })
   return var10000
}

package com.atsuishio.superbwarfare.command

import com.atsuishio.superbwarfare.tools.JavaUtilKt
import com.google.gson.JsonObject
import com.mojang.brigadier.ImmutableStringReader
import com.mojang.brigadier.StringReader
import com.mojang.brigadier.arguments.ArgumentType
import com.mojang.brigadier.context.CommandContext
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType
import com.mojang.brigadier.suggestion.Suggestions
import com.mojang.brigadier.suggestion.SuggestionsBuilder
import java.util.ArrayList
import java.util.Locale
import java.util.concurrent.CompletableFuture
import java.util.function.Function
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.commands.CommandBuildContext
import net.minecraft.commands.SharedSuggestionProvider
import net.minecraft.commands.synchronization.ArgumentTypeInfo
import net.minecraft.network.FriendlyByteBuf

@SourceDebugExtension(["SMAP\nLowerCamelCaseEnumArgument.kt\nKotlin\n*S Kotlin\n*F\n+ 1 LowerCamelCaseEnumArgument.kt\ncom/atsuishio/superbwarfare/command/LowerCamelCaseEnumArgument\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n+ 3 _Arrays.kt\nkotlin/collections/ArraysKt___ArraysKt\n+ 4 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n+ 5 ArraysJVM.kt\nkotlin/collections/ArraysKt__ArraysJVMKt\n*L\n1#1,103:1\n1#2:104\n11561#3:105\n11896#3,3:106\n739#4,9:109\n37#5,2:118\n*S KotlinDebug\n*F\n+ 1 LowerCamelCaseEnumArgument.kt\ncom/atsuishio/superbwarfare/command/LowerCamelCaseEnumArgument\n*L\n29#1:105\n29#1:106,3\n36#1:109,9\n36#1:118,2\n*E\n"])
public class LowerCamelCaseEnumArgument<T extends java.lang.Enum<T>> private constructor(enumClass: Class<Any>) : ArgumentType<T> {
   private final val enumClass: Class<Any>

   private final val names: List<String>
      private final get() {
         return this.names$delegate.getValue() as MutableList<java.lang.String>
      }


   public final val valueMapper: Function<Any, String>

   init {
      this.enumClass = enumClass
      this.names$delegate = LazyKt.lazy({ 
         val var10000: Array<Any> = `this$0`.enumClass.getEnumConstants()
         val `destination$iv$iv`: java.util.Collection = ArrayList(var10000.length)

         for (`item$iv$iv` in var10000) {
            `destination$iv$iv`.add(`this$0`.valueMapper.apply((T)`item$iv$iv`))
         }

         CollectionsKt.toList(`destination$iv$iv` as java.util.List)
      })
      this.valueMapper = lambda_5@{ e: java.lang.Enum ->
         val input: java.lang.String = StringsKt.trim(e.name()).toString()
         val var9: java.lang.CharSequence = Regex("^_+|_+$").replace(input, "")
         if (var9.length() == 0) {
            return@lambda_5 input
         } else {
            var var25: java.util.List
            run label64@{
               val var10000: java.lang.String = (var9 as java.lang.String).toLowerCase(Locale.ROOT)
               val var12: java.util.List = Regex("_+").split(var10000, 0)
               if (!var12.isEmpty()) {
                  val var20: java.util.ListIterator = var12.listIterator(var12.size())

                  while (var20.hasPrevious()) {
                     if ((var20.previous() as java.lang.String).length() != 0) {
                        var25 = CollectionsKt.take(var12, var20.nextIndex() + 1)
                        return@label64
                     }
                  }
               }

               var25 = CollectionsKt.emptyList()
            }

            val var10: Array<java.lang.String> = var25.toArray(arrayOfNulls(0))
            val var14: StringBuilder = StringBuilder()
            val var19: StringBuilder = var14
            var14.append(var10[0])
            var var23: Int = 1

            for (var24 in var10.length..var23) {
               if (var10[var23].length() != 0) {
                  var19.append(Character.toUpperCase(var10[var23].charAt(0)))
                  val var10001: java.lang.String = var10[var23].substring(1)
                  var19.append(var10001)
               }
            }

            return@lambda_5 var14.toString()
         }
      }
   }

   @Throws(com/mojang/brigadier/exceptions/CommandSyntaxException::class)
   public open fun parse(reader: StringReader): Any {
      val input: java.lang.String = reader.readUnquotedString()
      var var10000: java.lang.Enum = this.enumClass.getEnumConstants()
      val var3: Array<Any> = var10000
      var var4: Int = 0
      val var5: Int = ((Object[])var10000).length

      while (true) {
         if (var4 >= var5) {
            var10000 = null
            break
         }

         val var6: Any = var3[var4]
         if (JavaUtilKt.invoke(this.valueMapper, (T)var3[var4]) == input) {
            var10000 = (java.lang.Enum)var6
            break
         }

         var4++
      }

      var10000 = var10000
      if (var10000 == null) {
         throw INVALID_ENUM.createWithContext(reader as ImmutableStringReader, input, this.names.toString())
      } else {
         return (T)var10000
      }
   }

   public open fun <S> listSuggestions(context: CommandContext<S>, builder: SuggestionsBuilder): CompletableFuture<Suggestions> {
      val var10000: CompletableFuture = SharedSuggestionProvider.suggest(this.names, builder)
      return var10000
   }

   public open fun getExamples(): List<String> {
      return this.names
   }

   public companion object {
      private final val INVALID_ENUM: Dynamic2CommandExceptionType

      public fun <T : Enum<T>> enumArgument(enumClass: Class<T>): LowerCamelCaseEnumArgument<T> {
         return LowerCamelCaseEnumArgument<>(enumClass, null)
      }
   }

   public class Info : ArgumentTypeInfo<LowerCamelCaseEnumArgument<?>, LowerCamelCaseEnumArgument.Info.Template> {
      public open fun serializeToNetwork(template: com.atsuishio.superbwarfare.command.LowerCamelCaseEnumArgument.Info.Template, buffer: FriendlyByteBuf) {
         buffer.writeUtf(template.enumClass.getName())
      }

      public open fun deserializeFromNetwork(buffer: FriendlyByteBuf): com.atsuishio.superbwarfare.command.LowerCamelCaseEnumArgument.Info.Template {
         val var10003: Class = Class.forName(buffer.readUtf())
         return LowerCamelCaseEnumArgument.Info.Template(var10003)
      }

      public open fun serializeToJson(template: com.atsuishio.superbwarfare.command.LowerCamelCaseEnumArgument.Info.Template, json: JsonObject) {
         json.addProperty("enum", template.enumClass.getName())
      }

      public open fun unpack(argument: LowerCamelCaseEnumArgument<*>): com.atsuishio.superbwarfare.command.LowerCamelCaseEnumArgument.Info.Template {
         return LowerCamelCaseEnumArgument.Info.Template(argument.enumClass)
      }

      public inner class Template(enumClass: Class<out Enum<*>>) :
         net.minecraft.commands.synchronization.ArgumentTypeInfo.Template<LowerCamelCaseEnumArgument<?>> {
         public final val enumClass: Class<out Enum<*>>

         init {
            this.enumClass = enumClass
         }

         public open fun instantiate(pStructure: CommandBuildContext): LowerCamelCaseEnumArgument<*> {
            val var10002: Class = this.enumClass
            return LowerCamelCaseEnumArgument(var10002, null)
         }

         public open fun type(): com.atsuishio.superbwarfare.command.LowerCamelCaseEnumArgument.Info {
            return Info.this
         }
      }
   }
}

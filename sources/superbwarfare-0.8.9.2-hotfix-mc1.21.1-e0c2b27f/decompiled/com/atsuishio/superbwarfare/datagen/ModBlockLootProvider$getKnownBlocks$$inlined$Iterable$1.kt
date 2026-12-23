package com.atsuishio.superbwarfare.datagen

import com.atsuishio.superbwarfare.init.ModBlocks
import kotlin.jvm.internal.SourceDebugExtension
import kotlin.jvm.internal.markers.KMappedMarker
import net.minecraft.world.level.block.Block

@SourceDebugExtension(["SMAP\nIterables.kt\nKotlin\n*S Kotlin\n*F\n+ 1 Iterables.kt\nkotlin/collections/CollectionsKt__IterablesKt$Iterable$1\n+ 2 ModBlockLootProvider.kt\ncom/atsuishio/superbwarfare/datagen/ModBlockLootProvider\n*L\n1#1,70:1\n154#2:71\n*E\n"])
// $VF: local visibility outside of methodSupplier
internal class `ModBlockLootProvider$getKnownBlocks$$inlined$Iterable$1` : java.lang.Iterable<Block>, KMappedMarker {
   public override operator fun iterator(): Iterator<Any> {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      // java.lang.IllegalStateException: Anonymous class does not have Class Kotlin metadata
      //   at org.vineflower.kotlin.KotlinWriter.writeClassDefinition(KotlinWriter.java:742)
      //   at org.vineflower.kotlin.KotlinWriter.writeClass(KotlinWriter.java:309)
      //   at org.vineflower.kotlin.expr.KNewExprent.toJava(KNewExprent.java:178)
      //   at org.vineflower.kotlin.expr.KFunctionExprent.toJava(KFunctionExprent.java:196)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.getCastedExprent(ExprProcessor.java:1054)
      //   at org.jetbrains.java.decompiler.modules.decompiler.exps.InvocationExprent.appendParamList(InvocationExprent.java:1151)
      //   at org.jetbrains.java.decompiler.modules.decompiler.exps.InvocationExprent.toJava(InvocationExprent.java:921)
      //
      // Bytecode:
      // 00: bipush 0
      // 01: istore 1
      // 02: getstatic com/atsuishio/superbwarfare/init/ModBlocks.INSTANCE Lcom/atsuishio/superbwarfare/init/ModBlocks;
      // 05: invokevirtual com/atsuishio/superbwarfare/init/ModBlocks.getREGISTRY ()Lnet/neoforged/neoforge/registries/DeferredRegister;
      // 08: invokevirtual net/neoforged/neoforge/registries/DeferredRegister.getEntries ()Ljava/util/Collection;
      // 0b: invokeinterface java/util/Collection.stream ()Ljava/util/stream/Stream; 1
      // 10: getstatic com/atsuishio/superbwarfare/datagen/ModBlockLootProvider$getKnownBlocks$1$1.INSTANCE Lcom/atsuishio/superbwarfare/datagen/ModBlockLootProvider$getKnownBlocks$1$1;
      // 13: checkcast kotlin/jvm/functions/Function1
      // 16: astore 2
      // 17: new com/atsuishio/superbwarfare/datagen/ModBlockLootProvider$sam$java_util_function_Function$0
      // 1a: dup
      // 1b: aload 2
      // 1c: invokespecial com/atsuishio/superbwarfare/datagen/ModBlockLootProvider$sam$java_util_function_Function$0.<init> (Lkotlin/jvm/functions/Function1;)V
      // 1f: checkcast java/util/function/Function
      // 22: invokeinterface java/util/stream/Stream.map (Ljava/util/function/Function;)Ljava/util/stream/Stream; 2
      // 27: invokeinterface java/util/stream/Stream.iterator ()Ljava/util/Iterator; 1
      // 2c: dup
      // 2d: ldc "iterator(...)"
      // 2f: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNullExpressionValue (Ljava/lang/Object;Ljava/lang/String;)V
      // 32: areturn
   }
}

package com.atsuishio.superbwarfare.item.curio

import com.atsuishio.superbwarfare.client.TooltipTool
import com.atsuishio.superbwarfare.client.screens.DogTagEditorScreen
import com.atsuishio.superbwarfare.client.tooltip.component.DogTagImageComponent
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.item.IVehicleInteract
import com.atsuishio.superbwarfare.item.ItemScreenProvider
import java.util.ArrayList
import java.util.Optional
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.Component
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.tooltip.TooltipComponent
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.Item.Properties
import net.minecraft.world.item.Item.TooltipContext
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn
import top.theillusivec4.curios.api.CuriosApi
import top.theillusivec4.curios.api.SlotContext
import top.theillusivec4.curios.api.type.capability.ICurioItem

@SourceDebugExtension(["SMAP\nDogTagItem.kt\nKotlin\n*S Kotlin\n*F\n+ 1 DogTagItem.kt\ncom/atsuishio/superbwarfare/item/curio/DogTagItem\n+ 2 _Arrays.kt\nkotlin/collections/ArraysKt___ArraysKt\n*L\n1#1,83:1\n11561#2:84\n11896#2,3:85\n*S KotlinDebug\n*F\n+ 1 DogTagItem.kt\ncom/atsuishio/superbwarfare/item/curio/DogTagItem\n*L\n58#1:84\n58#1:85,3\n*E\n"])
public class DogTagItem : Item(Properties().stacksTo(1)), ICurioItem, ItemScreenProvider, IVehicleInteract {
   public open fun appendHoverText(stack: ItemStack, context: TooltipContext, tooltipComponents: MutableList<Component>, tooltipFlag: TooltipFlag) {
      TooltipTool.addScreenProviderText(tooltipComponents)
   }

   public open fun canEquip(slotContext: SlotContext, stack: ItemStack?): Boolean {
      val var3: Any = CuriosApi.getCuriosInventory(slotContext.entity()).map({ p0: Any ->
         `$tmp0`(p0) as java.lang.Boolean
      }).orElseGet({ 
         false
      })
      return var3 as java.lang.Boolean
   }

   public open fun getTooltipImage(pStack: ItemStack): Optional<TooltipComponent> {
      val var10000: Optional = Optional.of(DogTagImageComponent(pStack))
      return var10000
   }

   @OnlyIn(Dist.CLIENT)
   public override fun getItemScreen(stack: ItemStack, player: Player, hand: InteractionHand): Screen {
      return DogTagEditorScreen(stack, hand)
   }

   public override fun onInteractVehicle(vehicle: VehicleEntity, stack: ItemStack, player: Player, hand: InteractionHand): InteractionResult? {
      if (!player.isShiftKeyDown()) {
         return null
      } else {
         val `$this$map$iv`: Array<Any> = Companion.getColors(stack) as Array<Any>
         val `destination$iv$iv`: java.util.Collection = ArrayList(`$this$map$iv`.length)

         for (`item$iv$iv` in `$this$map$iv`) {
            `destination$iv$iv`.add(ArraysKt.toList(`item$iv$iv` as ShortArray))
         }

         vehicle.dogTagIcon = CollectionsKt.toList(`destination$iv$iv` as java.util.List)
         return InteractionResult.SUCCESS
      }
   }

   @SourceDebugExtension(["SMAP\nDogTagItem.kt\nKotlin\n*S Kotlin\n*F\n+ 1 DogTagItem.kt\ncom/atsuishio/superbwarfare/item/curio/DogTagItem$Companion\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,83:1\n1#2:84\n*E\n"])
   public companion object {
      public fun getColors(stack: ItemStack): Array<ShortArray> {
         // $VF: Couldn't be decompiled
         // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
         // java.lang.IndexOutOfBoundsException: Index 1 out of bounds for length 1
         //   at java.base/jdk.internal.util.Preconditions.outOfBounds(Preconditions.java:100)
         //   at java.base/jdk.internal.util.Preconditions.outOfBoundsCheckIndex(Preconditions.java:106)
         //   at java.base/jdk.internal.util.Preconditions.checkIndex(Preconditions.java:302)
         //   at java.base/java.util.Objects.checkIndex(Objects.java:385)
         //   at java.base/java.util.ArrayList.get(ArrayList.java:427)
         //   at org.vineflower.kotlin.expr.KNewExprent.toJava(KNewExprent.java:257)
         //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.getCastedExprent(ExprProcessor.java:1054)
         //   at org.jetbrains.java.decompiler.modules.decompiler.exps.AssignmentExprent.toJava(AssignmentExprent.java:161)
         //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.listToJava(ExprProcessor.java:925)
         //   at org.jetbrains.java.decompiler.modules.decompiler.stats.BasicBlockStatement.toJava(BasicBlockStatement.java:87)
         //
         // Bytecode:
         // 000: aload 1
         // 001: ldc "stack"
         // 003: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNullParameter (Ljava/lang/Object;Ljava/lang/String;)V
         // 006: bipush 0
         // 007: istore 3
         // 008: bipush 16
         // 00a: anewarray 24
         // 00d: astore 4
         // 00f: iload 3
         // 010: bipush 16
         // 012: if_icmpge 027
         // 015: iload 3
         // 016: istore 5
         // 018: aload 4
         // 01a: iload 5
         // 01c: bipush 16
         // 01e: newarray 9
         // 020: aastore
         // 021: iinc 3 1
         // 024: goto 00f
         // 027: aload 4
         // 029: astore 2
         // 02a: bipush 0
         // 02b: istore 3
         // 02c: aload 2
         // 02d: checkcast [Ljava/lang/Object;
         // 030: arraylength
         // 031: istore 4
         // 033: iload 3
         // 034: iload 4
         // 036: if_icmpge 04a
         // 039: aload 2
         // 03a: iload 3
         // 03b: aaload
         // 03c: astore 5
         // 03e: aload 5
         // 040: bipush -1
         // 041: invokestatic java/util/Arrays.fill ([SS)V
         // 044: iinc 3 1
         // 047: goto 033
         // 04a: aload 1
         // 04b: getstatic com/atsuishio/superbwarfare/init/ModDataComponents.DOG_TAG_IMAGE Lnet/neoforged/neoforge/registries/DeferredHolder;
         // 04e: checkcast java/util/function/Supplier
         // 051: invokevirtual net/minecraft/world/item/ItemStack.get (Ljava/util/function/Supplier;)Ljava/lang/Object;
         // 054: astore 5
         // 056: aload 5
         // 058: checkcast java/util/List
         // 05b: astore 6
         // 05d: bipush 0
         // 05e: istore 7
         // 060: aload 6
         // 062: checkcast java/util/Collection
         // 065: astore 8
         // 067: aload 8
         // 069: ifnull 076
         // 06c: aload 8
         // 06e: invokeinterface java/util/Collection.isEmpty ()Z 1
         // 073: ifeq 07a
         // 076: bipush 1
         // 077: goto 07b
         // 07a: bipush 0
         // 07b: ifne 082
         // 07e: bipush 1
         // 07f: goto 083
         // 082: bipush 0
         // 083: ifeq 08b
         // 086: aload 5
         // 088: goto 08c
         // 08b: aconst_null
         // 08c: checkcast java/util/List
         // 08f: dup
         // 090: ifnonnull 096
         // 093: pop
         // 094: aload 2
         // 095: areturn
         // 096: astore 3
         // 097: aload 3
         // 098: checkcast java/util/Collection
         // 09b: invokestatic kotlin/collections/CollectionsKt.getIndices (Ljava/util/Collection;)Lkotlin/ranges/IntRange;
         // 09e: checkcast java/lang/Iterable
         // 0a1: aload 2
         // 0a2: checkcast [Ljava/lang/Object;
         // 0a5: invokestatic kotlin/collections/ArraysKt.getIndices ([Ljava/lang/Object;)Lkotlin/ranges/IntRange;
         // 0a8: checkcast java/lang/Iterable
         // 0ab: invokestatic kotlin/collections/CollectionsKt.union (Ljava/lang/Iterable;Ljava/lang/Iterable;)Ljava/util/Set;
         // 0ae: invokeinterface java/util/Set.iterator ()Ljava/util/Iterator; 1
         // 0b3: astore 4
         // 0b5: aload 4
         // 0b7: invokeinterface java/util/Iterator.hasNext ()Z 1
         // 0bc: ifeq 15c
         // 0bf: aload 4
         // 0c1: invokeinterface java/util/Iterator.next ()Ljava/lang/Object; 1
         // 0c6: checkcast java/lang/Number
         // 0c9: invokevirtual java/lang/Number.intValue ()I
         // 0cc: istore 5
         // 0ce: aload 3
         // 0cf: iload 5
         // 0d1: invokeinterface java/util/List.get (I)Ljava/lang/Object; 2
         // 0d6: astore 8
         // 0d8: aload 8
         // 0da: checkcast java/util/List
         // 0dd: astore 9
         // 0df: bipush 0
         // 0e0: istore 10
         // 0e2: aload 9
         // 0e4: checkcast java/util/Collection
         // 0e7: invokeinterface java/util/Collection.isEmpty ()Z 1
         // 0ec: ifne 0f3
         // 0ef: bipush 1
         // 0f0: goto 0f4
         // 0f3: bipush 0
         // 0f4: nop
         // 0f5: ifeq 0fd
         // 0f8: aload 8
         // 0fa: goto 0fe
         // 0fd: aconst_null
         // 0fe: checkcast java/util/List
         // 101: dup
         // 102: ifnonnull 109
         // 105: pop
         // 106: goto 0b5
         // 109: astore 6
         // 10b: aload 6
         // 10d: checkcast java/util/Collection
         // 110: invokestatic kotlin/collections/CollectionsKt.getIndices (Ljava/util/Collection;)Lkotlin/ranges/IntRange;
         // 113: checkcast java/lang/Iterable
         // 116: aload 2
         // 117: iload 5
         // 119: aaload
         // 11a: invokestatic kotlin/collections/ArraysKt.getIndices ([S)Lkotlin/ranges/IntRange;
         // 11d: checkcast java/lang/Iterable
         // 120: invokestatic kotlin/collections/CollectionsKt.union (Ljava/lang/Iterable;Ljava/lang/Iterable;)Ljava/util/Set;
         // 123: invokeinterface java/util/Set.iterator ()Ljava/util/Iterator; 1
         // 128: astore 7
         // 12a: aload 7
         // 12c: invokeinterface java/util/Iterator.hasNext ()Z 1
         // 131: ifeq 0b5
         // 134: aload 7
         // 136: invokeinterface java/util/Iterator.next ()Ljava/lang/Object; 1
         // 13b: checkcast java/lang/Number
         // 13e: invokevirtual java/lang/Number.intValue ()I
         // 141: istore 8
         // 143: aload 2
         // 144: iload 5
         // 146: aaload
         // 147: iload 8
         // 149: aload 6
         // 14b: iload 8
         // 14d: invokeinterface java/util/List.get (I)Ljava/lang/Object; 2
         // 152: checkcast java/lang/Number
         // 155: invokevirtual java/lang/Number.shortValue ()S
         // 158: sastore
         // 159: goto 12a
         // 15c: aload 2
         // 15d: areturn
      }
   }
}

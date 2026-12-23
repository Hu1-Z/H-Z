package com.atsuishio.superbwarfare.data.gun

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.data.DeserializeFromString
import com.atsuishio.superbwarfare.data.ModColor
import com.atsuishio.superbwarfare.data.ObjectToList
import com.atsuishio.superbwarfare.data.PMC
import com.atsuishio.superbwarfare.data.Prop
import com.atsuishio.superbwarfare.data.StringToObject
import com.atsuishio.superbwarfare.init.ModPerks
import com.atsuishio.superbwarfare.perk.Perk
import java.util.ArrayList
import java.util.Map.Entry
import kotlin.jvm.internal.SourceDebugExtension
import kotlin.reflect.KMutableProperty1
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.phys.Vec3
import org.jetbrains.annotations.NotNull

@SourceDebugExtension(["SMAP\nGunProp.kt\nKotlin\n*S Kotlin\n*F\n+ 1 GunProp.kt\ncom/atsuishio/superbwarfare/data/gun/GunProp\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n+ 3 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n+ 4 GunProp.kt\ncom/atsuishio/superbwarfare/data/gun/GunProp$Companion\n*L\n1#1,414:1\n1#2:415\n1#2:434\n1#2:447\n1#2:454\n1#2:456\n1#2:458\n1#2:460\n1#2:462\n1#2:464\n1#2:466\n1#2:468\n1#2:470\n1#2:472\n1#2:474\n1#2:476\n1#2:478\n1#2:480\n1#2:482\n1#2:484\n1#2:486\n1#2:488\n1#2:490\n1#2:492\n1#2:494\n1#2:496\n1#2:498\n1#2:500\n1#2:502\n1#2:504\n1#2:506\n1#2:508\n1#2:510\n1#2:512\n1#2:514\n1#2:516\n1#2:518\n1#2:520\n1#2:522\n1#2:524\n1#2:526\n1#2:528\n1#2:530\n1#2:532\n1#2:534\n1#2:536\n1#2:538\n1#2:540\n1#2:542\n1#2:544\n1#2:546\n1#2:548\n1#2:550\n1#2:552\n1#2:554\n1#2:556\n1#2:558\n1#2:560\n1#2:562\n1#2:564\n1#2:566\n1#2:568\n1#2:570\n1#2:572\n1#2:574\n1#2:576\n1#2:578\n1#2:580\n1#2:582\n1#2:584\n1#2:586\n1#2:588\n1#2:590\n1#2:592\n1#2:594\n1#2:596\n1#2:598\n1#2:600\n1#2:602\n1#2:604\n1#2:606\n1#2:608\n1#2:610\n1#2:612\n1#2:614\n1#2:616\n1#2:618\n1#2:620\n1#2:622\n1#2:624\n1#2:626\n1#2:628\n1#2:630\n1#2:632\n1#2:634\n1#2:636\n1#2:638\n1#2:640\n1#2:642\n1#2:644\n1563#3:416\n1634#3,3:417\n1563#3:420\n1634#3,3:421\n1617#3,9:424\n1869#3:433\n1870#3:435\n1626#3:436\n1617#3,9:437\n1869#3:446\n1870#3:448\n1626#3:449\n774#3:450\n865#3,2:451\n26#4:453\n26#4:455\n26#4:457\n26#4:459\n26#4:461\n26#4:463\n26#4:465\n26#4:467\n26#4:469\n26#4:471\n26#4:473\n26#4:475\n26#4:477\n26#4:479\n26#4:481\n26#4:483\n26#4:485\n26#4:487\n26#4:489\n26#4:491\n26#4:493\n26#4:495\n26#4:497\n26#4:499\n26#4:501\n26#4:503\n26#4:505\n26#4:507\n26#4:509\n26#4:511\n33#4:513\n26#4:515\n26#4:517\n26#4:519\n33#4:521\n33#4:523\n26#4:525\n33#4:527\n33#4:529\n33#4:531\n26#4:533\n26#4:535\n26#4:537\n26#4:539\n26#4:541\n26#4:543\n26#4:545\n26#4:547\n26#4:549\n26#4:551\n33#4:553\n26#4:555\n26#4:557\n26#4:559\n26#4:561\n26#4:563\n26#4:565\n26#4:567\n26#4:569\n26#4:571\n26#4:573\n26#4:575\n26#4:577\n26#4:579\n26#4:581\n26#4:583\n26#4:585\n26#4:587\n26#4:589\n26#4:591\n26#4:593\n26#4:595\n26#4:597\n26#4:599\n26#4:601\n26#4:603\n26#4:605\n33#4:607\n33#4:609\n33#4:611\n33#4:613\n33#4:615\n26#4:617\n33#4:619\n26#4:621\n26#4:623\n33#4:625\n26#4:627\n26#4:629\n26#4:631\n26#4:633\n26#4:635\n26#4:637\n26#4:639\n26#4:641\n26#4:643\n*S KotlinDebug\n*F\n+ 1 GunProp.kt\ncom/atsuishio/superbwarfare/data/gun/GunProp\n*L\n291#1:434\n292#1:447\n38#1:454\n41#1:456\n44#1:458\n47#1:460\n50#1:462\n53#1:464\n56#1:466\n59#1:468\n62#1:470\n65#1:472\n68#1:474\n71#1:476\n74#1:478\n77#1:480\n80#1:482\n83#1:484\n86#1:486\n89#1:488\n92#1:490\n95#1:492\n98#1:494\n101#1:496\n104#1:498\n107#1:500\n110#1:502\n113#1:504\n116#1:506\n119#1:508\n122#1:510\n126#1:512\n129#1:514\n132#1:516\n135#1:518\n138#1:520\n142#1:522\n146#1:524\n149#1:526\n152#1:528\n155#1:530\n158#1:532\n162#1:534\n165#1:536\n168#1:538\n171#1:540\n174#1:542\n177#1:544\n180#1:546\n183#1:548\n186#1:550\n189#1:552\n192#1:554\n197#1:556\n200#1:558\n203#1:560\n206#1:562\n209#1:564\n212#1:566\n215#1:568\n218#1:570\n221#1:572\n224#1:574\n227#1:576\n230#1:578\n233#1:580\n236#1:582\n239#1:584\n242#1:586\n245#1:588\n248#1:590\n251#1:592\n254#1:594\n257#1:596\n260#1:598\n263#1:600\n266#1:602\n269#1:604\n272#1:606\n275#1:608\n325#1:610\n328#1:612\n331#1:614\n334#1:616\n338#1:618\n341#1:620\n344#1:622\n347#1:624\n350#1:626\n353#1:628\n356#1:630\n359#1:632\n362#1:634\n365#1:636\n368#1:638\n371#1:640\n374#1:642\n377#1:644\n146#1:416\n146#1:417,3\n194#1:420\n194#1:421,3\n291#1:424,9\n291#1:433\n291#1:435\n291#1:436\n292#1:437,9\n292#1:446\n292#1:448\n292#1:449\n302#1:450\n302#1:451,2\n38#1:453\n41#1:455\n44#1:457\n47#1:459\n50#1:461\n53#1:463\n56#1:465\n59#1:467\n62#1:469\n65#1:471\n68#1:473\n71#1:475\n74#1:477\n77#1:479\n80#1:481\n83#1:483\n86#1:485\n89#1:487\n92#1:489\n95#1:491\n98#1:493\n101#1:495\n104#1:497\n107#1:499\n110#1:501\n113#1:503\n116#1:505\n119#1:507\n122#1:509\n126#1:511\n129#1:513\n132#1:515\n135#1:517\n138#1:519\n142#1:521\n146#1:523\n149#1:525\n152#1:527\n155#1:529\n158#1:531\n162#1:533\n165#1:535\n168#1:537\n171#1:539\n174#1:541\n177#1:543\n180#1:545\n183#1:547\n186#1:549\n189#1:551\n192#1:553\n197#1:555\n200#1:557\n203#1:559\n206#1:561\n209#1:563\n212#1:565\n215#1:567\n218#1:569\n221#1:571\n224#1:573\n227#1:575\n230#1:577\n233#1:579\n236#1:581\n239#1:583\n242#1:585\n245#1:587\n248#1:589\n251#1:591\n254#1:593\n257#1:595\n260#1:597\n263#1:599\n266#1:601\n269#1:603\n272#1:605\n275#1:607\n325#1:609\n328#1:611\n331#1:613\n334#1:615\n338#1:617\n341#1:619\n344#1:621\n347#1:623\n350#1:625\n353#1:627\n356#1:629\n359#1:631\n362#1:633\n365#1:635\n368#1:637\n371#1:639\n374#1:641\n377#1:643\n*E\n"])
public class GunProp<T, R>(prop: KMutableProperty1<DefaultGunData, Any>, transform: (Any) -> Any) : Prop(prop, transform) {
   public override fun toString(): String {
      return "GunProp[${this.getSerializationName()}]"
   }

   @JvmStatic
   fun {
      var `this_$iv`: GunProp.Companion = Companion
      var `$i$f$complexProp`: GunProp = GunProp(
         <unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$1.INSTANCE
      )
      Companion.entries.add(`$i$f$complexProp`)
      MAX_DURABILITY = `$i$f$complexProp`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$2.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      DURABILITY_PER_SHOOT = `$i$f$complexProp`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$3.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      MAX_ENERGY = `$i$f$complexProp`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$4.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      MAX_RECEIVE_ENERGY = `$i$f$complexProp`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$5.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      MAX_EXTRACT_ENERGY = `$i$f$complexProp`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$6.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      RECOIL_X = `$i$f$complexProp`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$7.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      RECOIL_Y = `$i$f$complexProp`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$8.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      RECOIL = `$i$f$complexProp`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$9.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      RECOIL_TIME = `$i$f$complexProp`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$10.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      RECOIL_FORCE = `$i$f$complexProp`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$11.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      SHOOT_SHAKE = `$i$f$complexProp`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$12.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      SPREAD = `$i$f$complexProp`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$13.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      DAMAGE = `$i$f$complexProp`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$14.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      HEADSHOT = `$i$f$complexProp`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$15.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      VELOCITY = `$i$f$complexProp`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$16.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      MELEE_DAMAGE = `$i$f$complexProp`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$17.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      MELEE_DURATION = `$i$f$complexProp`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$18.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      MELEE_RANGE = `$i$f$complexProp`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$19.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      MELEE_ANGLE = `$i$f$complexProp`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$20.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      ZOOM_SPREAD_RATE = `$i$f$complexProp`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$21.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      SEEK_TIME = `$i$f$complexProp`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$22.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      SEEK_ANGLE = `$i$f$complexProp`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$23.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      SEEK_RANGE = `$i$f$complexProp`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$24.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      MAX_GUIDED_RANGE = `$i$f$complexProp`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$25.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      CAN_GUIDED_BY_RADAR = `$i$f$complexProp`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$26.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      AFFECTED_BY_STEALTH_TARGET = `$i$f$complexProp`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$27.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      MIN_TARGET_HEIGHT = `$i$f$complexProp`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$28.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      MAX_TARGET_HEIGHT = `$i$f$complexProp`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$29.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      RANGE = `$i$f$complexProp`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$30.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      MELEE_DAMAGE_TIME = `$i$f$complexProp`
      `this_$iv` = Companion
      var `it$ivx`: GunProp = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, { it: StringToObject ->
         it.value as ProjectileInfo
      })
      Companion.entries.add(`it$ivx`)
      PROJECTILE = `it$ivx`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$31.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      AMMO_COST_PER_SHOOT = `$i$f$complexProp`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$32.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      PROJECTILE_AMOUNT = `$i$f$complexProp`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$33.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      WEIGHT = `$i$f$complexProp`
      `this_$iv` = Companion
      `it$ivx` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, { it: java.lang.String ->
         (if (it.length() == 0) FireMode.SEMI.typeName else it as java.lang.CharSequence) as java.lang.String
      })
      Companion.entries.add(`it$ivx`)
      DEFAULT_FIRE_MODE = `it$ivx`
      `this_$iv` = Companion
      `it$ivx` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, { it: ObjectToList ->
         val `$this$mapTo$iv$iv`: java.lang.Iterable = it.list
         val `destination$iv$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(it.list, 10))

         for (`item$iv$iv` in `$this$mapTo$iv$iv`) {
            `destination$iv$iv`.add((T)((`item$iv$iv` as StringToObject).value as FireModeInfo))
         }

         `destination$iv$iv` as java.util.List
      })
      Companion.entries.add(`it$ivx`)
      AVAILABLE_FIRE_MODES = `it$ivx`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$34.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      MAGAZINE = `$i$f$complexProp`
      `this_$iv` = Companion
      `it$ivx` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, { it: java.util.Set ->
         it
      })
      Companion.entries.add(`it$ivx`)
      RELOAD_TYPES = `it$ivx`
      `this_$iv` = Companion
      `it$ivx` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, { it: SeekType ->
         var var10000: SeekType = it
         if (it == null) {
            var10000 = SeekType.NONE
         }

         var10000
      })
      Companion.entries.add(`it$ivx`)
      SEEK_TYPE = `it$ivx`
      `this_$iv` = Companion
      `it$ivx` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, { it: GunType ->
         it
      })
      Companion.entries.add(`it$ivx`)
      GUN_TYPE = `it$ivx`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$35.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      AUTO_RELOAD = `$i$f$complexProp`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$36.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      WITHDRAW_AMMO_WHEN_CHANGE_SLOT = `$i$f$complexProp`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$37.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      ZOOM_RELOAD = `$i$f$complexProp`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$38.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      CLEAR_HOLD_PROGRESS_AFTER_SHOOT = `$i$f$complexProp`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$39.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      DEFAULT_ZOOM = `$i$f$complexProp`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$40.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      BOUND_BONES = `$i$f$complexProp`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$41.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      BOUND_BONES_YAW = `$i$f$complexProp`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$42.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      BOUND_BONES_PITCH = `$i$f$complexProp`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$43.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      BURST_AMOUNT = `$i$f$complexProp`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$44.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      BYPASSES_ARMOR = `$i$f$complexProp`
      `this_$iv` = Companion
      `it$ivx` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, { it: ObjectToList ->
         val `$this$mapTo$iv$iv`: java.lang.Iterable = it.list
         val `destination$iv$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(it.list, 10))

         for (`item$iv$iv` in `$this$mapTo$iv$iv`) {
            val var10: DeserializeFromString = (`item$iv$iv` as StringToObject).value
            ((`item$iv$iv` as StringToObject).value as AmmoConsumer).init()
            `destination$iv$iv`.add(var10 as AmmoConsumer)
         }

         `destination$iv$iv` as java.util.List
      })
      Companion.entries.add(`it$ivx`)
      AMMO_CONSUMER = `it$ivx`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$45.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      NORMAL_RELOAD_TIME = `$i$f$complexProp`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$46.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      EMPTY_RELOAD_TIME = `$i$f$complexProp`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$47.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      BOLT_ACTION_TIME = `$i$f$complexProp`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$48.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      PREPARE_TIME = `$i$f$complexProp`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$49.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      PREPARE_LOAD_TIME = `$i$f$complexProp`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$50.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      PREPARE_AMMO_LOAD_TIME = `$i$f$complexProp`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$51.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      PREPARE_EMPTY_TIME = `$i$f$complexProp`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$52.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      ITERATIVE_TIME = `$i$f$complexProp`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$53.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      ITERATIVE_AMMO_LOAD_TIME = `$i$f$complexProp`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$54.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      ITERATIVE_LOAD_AMOUNT = `$i$f$complexProp`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$55.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      FINISH_TIME = `$i$f$complexProp`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$56.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      BURST_COOLDOWN = `$i$f$complexProp`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$57.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      SOUND_RADIUS = `$i$f$complexProp`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$58.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      RPM = `$i$f$complexProp`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$59.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      EXPLOSION_DAMAGE = `$i$f$complexProp`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$60.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      EXPLOSION_RADIUS = `$i$f$complexProp`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$61.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      GRAVITY = `$i$f$complexProp`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$62.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      SHOOT_DELAY = `$i$f$complexProp`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$63.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      SHOOT_DELAY_TIME = `$i$f$complexProp`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$64.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      HEAT_PER_SHOOT = `$i$f$complexProp`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$65.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      NATURAL_COOLDOWN = `$i$f$complexProp`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$66.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      IN_WATER_COOLDOWN_RATE = `$i$f$complexProp`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$67.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      IN_SNOW_COOLDOWN_RATE = `$i$f$complexProp`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$68.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      IN_FIRE_COOLDOWN_RATE = `$i$f$complexProp`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$69.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      IN_LAVA_COOLDOWN_RATE = `$i$f$complexProp`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$70.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      USE_NACELLE_CAMERA = `$i$f$complexProp`
      `this_$iv` = Companion
      `it$ivx` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, lambda_18@{ it: ObjectToList ->
         val availablePerks: java.util.List = ArrayList()
         var sortedNames: java.util.List = it.list
         if (it.list.isEmpty()) {
            return@lambda_18 availablePerks
         } else {
            sortedNames = CollectionsKt.sortedWith(CollectionsKt.distinct(sortedNames), { p0: Any, p1: Any ->
               (`$tmp0`(p0, p1) as java.lang.Number).intValue()
            })
            val perks: java.util.Set = ModPerks.PERK_REGISTRY.entrySet()
            val name: java.lang.Iterable = perks
            val index: java.util.Collection = ArrayList()

            for (`element$iv$iv$iv` in name) {
               val var10000: Any = if (`element$iv$iv$iv` as Entry != null) (`element$iv$iv$iv` as Entry).getValue() as Perk else null
               if (var10000 != null) {
                  index.add(var10000)
               }
            }

            val perkValues: java.util.List = index as java.util.List
            val `$this$forEach$iv$iv$ivx`: java.lang.Iterable = perks
            val `destination$iv$ivx`: java.util.Collection = ArrayList()

            for (var45 in `$this$forEach$iv$iv$ivx`) {
               var var59: ResourceLocation
               run label134@{
                  val var51: Entry = var45 as Entry
                  if (var45 as Entry != null) {
                     val var58: ResourceKey = var51.getKey() as ResourceKey
                     if (var58 != null) {
                        var59 = var58.location()
                        return@label134
                     }
                  }

                  var59 = null
               }

               val var60: Any = java.lang.String.valueOf(var59)
               if (var60 != null) {
                  `destination$iv$ivx`.add(var60)
               }
            }

            val var25: java.util.List = `destination$iv$ivx` as java.util.List

            for (var29 in sortedNames) {
               if (StringsKt.startsWith$default(var29, "@", false, 2, null)) {
                  var var63: Perk.Type
                  run label142@{
                     val var62: java.lang.String = var29.substring(1)
                     when (var62.hashCode()) {
                        2044654 -> {
                           if (var62.equals("Ammo")) {
                              var63 = Perk.Type.AMMO
                              return@label142
                           }
                        }
                        1930675747 -> {
                           if (var62.equals("Functional")) {
                              var63 = Perk.Type.FUNCTIONAL
                              return@label142
                           }
                        }
                        2039707535 -> {
                           if (var62.equals("Damage")) {
                              var63 = Perk.Type.DAMAGE
                              return@label142
                           }
                        }
                        else -> {}
                     }

                     var63 = null
                  }

                  if (var63 != null) {
                     val var38: Perk.Type = var63
                     val var42: java.lang.Iterable = perkValues
                     val `destination$iv$ivxx`: java.util.Collection = ArrayList()

                     for (var56 in var42) {
                        if ((var56 as Perk).type === var38) {
                           `destination$iv$ivxx`.add(var56)
                        }
                     }

                     availablePerks.addAll(`destination$iv$ivxx` as java.util.List)
                  }
               } else if (StringsKt.startsWith$default(var29, "!", false, 2, null)) {
                  val var61: java.lang.String = var29.substring(1)
                  val var35: Int = var25.indexOf(var61)
                  if (var35 != -1) {
                     availablePerks.remove(perkValues.get(var35))
                  } else {
                     Mod.LOGGER.info("Perk {} not found", var61)
                  }
               } else {
                  val var32: Int = var25.indexOf(var29)
                  if (var32 != -1) {
                     availablePerks.add(perkValues.get(var32))
                  } else {
                     Mod.LOGGER.info("Perk {} not found", var29)
                  }
               }
            }

            return@lambda_18 CollectionsKt.toList(availablePerks)
         }
      })
      Companion.entries.add(`it$ivx`)
      AVAILABLE_PERKS = `it$ivx`
      `this_$iv` = Companion
      `it$ivx` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, { it: ResourceLocation ->
         it
      })
      Companion.entries.add(`it$ivx`)
      ICON = `it$ivx`
      `this_$iv` = Companion
      `it$ivx` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, { it: java.lang.String ->
         (if (it.length() == 0) "@GunDefault" else it as java.lang.CharSequence) as java.lang.String
      })
      Companion.entries.add(`it$ivx`)
      CROSSHAIR = `it$ivx`
      `this_$iv` = Companion
      `it$ivx` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, { it: java.lang.String ->
         (if (it.length() == 0) "@Empty" else it as java.lang.CharSequence) as java.lang.String
      })
      Companion.entries.add(`it$ivx`)
      CROSSHAIR_ZOOMING = `it$ivx`
      `this_$iv` = Companion
      `it$ivx` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, { it: ModColor ->
         it
      })
      Companion.entries.add(`it$ivx`)
      CROSSHAIR_COLOR = `it$ivx`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$71.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      NAME = `$i$f$complexProp`
      `this_$iv` = Companion
      `it$ivx` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, { it: ShootPos ->
         it
      })
      Companion.entries.add(`it$ivx`)
      SHOOT_POS = `it$ivx`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$72.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      SEEK_WEAPON_INFO = `$i$f$complexProp`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$73.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      PROJECTILE_DUMMY_INFO = `$i$f$complexProp`
      `this_$iv` = Companion
      `it$ivx` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, { it: SoundInfo ->
         it
      })
      Companion.entries.add(`it$ivx`)
      SOUND_INFO = `it$ivx`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$74.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      SHOOT_ANIMATION_TIME = `$i$f$complexProp`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$75.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      SPREAD_AMOUNT = `$i$f$complexProp`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$76.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      SPREAD_ANGLE = `$i$f$complexProp`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$77.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      ADD_SHOOTER_DELTA_MOVEMENT = `$i$f$complexProp`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$78.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      SHELL_TYPE = `$i$f$complexProp`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$79.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      PROJECTILE_LIFE = `$i$f$complexProp`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$80.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      AP_DURABILITY = `$i$f$complexProp`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$81.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      UNDERWATER_MOTION_SCALE = `$i$f$complexProp`
      `this_$iv` = Companion
      `$i$f$complexProp` = GunProp(<unrepresentable>.INSTANCE as KMutableProperty1<DefaultGunData, T>, GunProp$special$$inlined$plainProp$82.INSTANCE)
      Companion.entries.add(`$i$f$complexProp`)
      EXPLOSION_DESTROY = `$i$f$complexProp`
   }

   @SourceDebugExtension(["SMAP\nGunProp.kt\nKotlin\n*S Kotlin\n*F\n+ 1 GunProp.kt\ncom/atsuishio/superbwarfare/data/gun/GunProp$Companion\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,414:1\n1#2:415\n*E\n"])
   public companion object {
      public final val entries: MutableList<GunProp<*, *>>

      @JvmField
      @NotNull
      public final val MAX_DURABILITY: GunProp<Int, Int>

      @JvmField
      @NotNull
      public final val DURABILITY_PER_SHOOT: GunProp<Int, Int>

      @JvmField
      @NotNull
      public final val MAX_ENERGY: GunProp<Int, Int>

      @JvmField
      @NotNull
      public final val MAX_RECEIVE_ENERGY: GunProp<Int, Int>

      @JvmField
      @NotNull
      public final val MAX_EXTRACT_ENERGY: GunProp<Int, Int>

      @JvmField
      @NotNull
      public final val RECOIL_X: GunProp<Double, Double>

      @JvmField
      @NotNull
      public final val RECOIL_Y: GunProp<Double, Double>

      @JvmField
      @NotNull
      public final val RECOIL: GunProp<Double, Double>

      @JvmField
      @NotNull
      public final val RECOIL_TIME: GunProp<Int, Int>

      @JvmField
      @NotNull
      public final val RECOIL_FORCE: GunProp<Float, Float>

      @JvmField
      @NotNull
      public final val SHOOT_SHAKE: GunProp<Vec3?, Vec3?>

      @JvmField
      @NotNull
      public final val SPREAD: GunProp<Double, Double>

      @JvmField
      @NotNull
      public final val DAMAGE: GunProp<Double, Double>

      @JvmField
      @NotNull
      public final val HEADSHOT: GunProp<Double, Double>

      @JvmField
      @NotNull
      public final val VELOCITY: GunProp<Double, Double>

      @JvmField
      @NotNull
      public final val MELEE_DAMAGE: GunProp<Double, Double>

      @JvmField
      @NotNull
      public final val MELEE_DURATION: GunProp<Int, Int>

      @JvmField
      @NotNull
      public final val MELEE_RANGE: GunProp<Double, Double>

      @JvmField
      @NotNull
      public final val MELEE_ANGLE: GunProp<Int, Int>

      @JvmField
      @NotNull
      public final val ZOOM_SPREAD_RATE: GunProp<Double, Double>

      @JvmField
      @NotNull
      public final val SEEK_TIME: GunProp<Int, Int>

      @JvmField
      @NotNull
      public final val SEEK_ANGLE: GunProp<Double, Double>

      @JvmField
      @NotNull
      public final val SEEK_RANGE: GunProp<Double, Double>

      @JvmField
      @NotNull
      public final val MAX_GUIDED_RANGE: GunProp<Double, Double>

      @JvmField
      @NotNull
      public final val CAN_GUIDED_BY_RADAR: GunProp<Boolean, Boolean>

      @JvmField
      @NotNull
      public final val AFFECTED_BY_STEALTH_TARGET: GunProp<Boolean, Boolean>

      @JvmField
      @NotNull
      public final val MIN_TARGET_HEIGHT: GunProp<Double, Double>

      @JvmField
      @NotNull
      public final val MAX_TARGET_HEIGHT: GunProp<Double, Double>

      @JvmField
      @NotNull
      public final val RANGE: GunProp<Int, Int>

      @JvmField
      @NotNull
      public final val MELEE_DAMAGE_TIME: GunProp<Int, Int>

      @JvmField
      @NotNull
      public final val PROJECTILE: GunProp<StringToObject<ProjectileInfo>, ProjectileInfo>

      @JvmField
      @NotNull
      public final val AMMO_COST_PER_SHOOT: GunProp<Int, Int>

      @JvmField
      @NotNull
      public final val PROJECTILE_AMOUNT: GunProp<Int, Int>

      @JvmField
      @NotNull
      public final val WEIGHT: GunProp<Double, Double>

      @JvmField
      @NotNull
      public final val DEFAULT_FIRE_MODE: GunProp<String, String>

      @JvmField
      @NotNull
      public final val AVAILABLE_FIRE_MODES: GunProp<ObjectToList<StringToObject<FireModeInfo>>, List<FireModeInfo>>

      @JvmField
      @NotNull
      public final val MAGAZINE: GunProp<Int, Int>

      @JvmField
      @NotNull
      public final val RELOAD_TYPES: GunProp<Set<ReloadType>, Set<ReloadType>>

      @JvmField
      @NotNull
      public final val SEEK_TYPE: GunProp<SeekType?, SeekType>

      @JvmField
      @NotNull
      public final val GUN_TYPE: GunProp<GunType, GunType>

      @JvmField
      @NotNull
      public final val AUTO_RELOAD: GunProp<Boolean?, Boolean?>

      @JvmField
      @NotNull
      public final val WITHDRAW_AMMO_WHEN_CHANGE_SLOT: GunProp<Boolean, Boolean>

      @JvmField
      @NotNull
      public final val ZOOM_RELOAD: GunProp<Boolean, Boolean>

      @JvmField
      @NotNull
      public final val CLEAR_HOLD_PROGRESS_AFTER_SHOOT: GunProp<Boolean, Boolean>

      @JvmField
      @NotNull
      public final val DEFAULT_ZOOM: GunProp<Double, Double>

      @JvmField
      @NotNull
      public final val BOUND_BONES: GunProp<ObjectToList<String>?, ObjectToList<String>?>

      @JvmField
      @NotNull
      public final val BOUND_BONES_YAW: GunProp<ObjectToList<String>?, ObjectToList<String>?>

      @JvmField
      @NotNull
      public final val BOUND_BONES_PITCH: GunProp<ObjectToList<String>?, ObjectToList<String>?>

      @JvmField
      @NotNull
      public final val BURST_AMOUNT: GunProp<Int, Int>

      @JvmField
      @NotNull
      public final val BYPASSES_ARMOR: GunProp<Double, Double>

      @JvmField
      @NotNull
      public final val AMMO_CONSUMER: GunProp<ObjectToList<StringToObject<AmmoConsumer>>, List<AmmoConsumer>>

      @JvmField
      @NotNull
      public final val NORMAL_RELOAD_TIME: GunProp<Int, Int>

      @JvmField
      @NotNull
      public final val EMPTY_RELOAD_TIME: GunProp<Int, Int>

      @JvmField
      @NotNull
      public final val BOLT_ACTION_TIME: GunProp<Int, Int>

      @JvmField
      @NotNull
      public final val PREPARE_TIME: GunProp<Int, Int>

      @JvmField
      @NotNull
      public final val PREPARE_LOAD_TIME: GunProp<Int, Int>

      @JvmField
      @NotNull
      public final val PREPARE_AMMO_LOAD_TIME: GunProp<Int, Int>

      @JvmField
      @NotNull
      public final val PREPARE_EMPTY_TIME: GunProp<Int, Int>

      @JvmField
      @NotNull
      public final val ITERATIVE_TIME: GunProp<Int, Int>

      @JvmField
      @NotNull
      public final val ITERATIVE_AMMO_LOAD_TIME: GunProp<Int, Int>

      @JvmField
      @NotNull
      public final val ITERATIVE_LOAD_AMOUNT: GunProp<Int, Int>

      @JvmField
      @NotNull
      public final val FINISH_TIME: GunProp<Int, Int>

      @JvmField
      @NotNull
      public final val BURST_COOLDOWN: GunProp<Int, Int>

      @JvmField
      @NotNull
      public final val SOUND_RADIUS: GunProp<Double, Double>

      @JvmField
      @NotNull
      public final val RPM: GunProp<Int, Int>

      @JvmField
      @NotNull
      public final val EXPLOSION_DAMAGE: GunProp<Double, Double>

      @JvmField
      @NotNull
      public final val EXPLOSION_RADIUS: GunProp<Double, Double>

      @JvmField
      @NotNull
      public final val GRAVITY: GunProp<Double, Double>

      @JvmField
      @NotNull
      public final val SHOOT_DELAY: GunProp<Int, Int>

      @JvmField
      @NotNull
      public final val SHOOT_DELAY_TIME: GunProp<Int, Int>

      @JvmField
      @NotNull
      public final val HEAT_PER_SHOOT: GunProp<Double, Double>

      @JvmField
      @NotNull
      public final val NATURAL_COOLDOWN: GunProp<Double, Double>

      @JvmField
      @NotNull
      public final val IN_WATER_COOLDOWN_RATE: GunProp<Double, Double>

      @JvmField
      @NotNull
      public final val IN_SNOW_COOLDOWN_RATE: GunProp<Double, Double>

      @JvmField
      @NotNull
      public final val IN_FIRE_COOLDOWN_RATE: GunProp<Double, Double>

      @JvmField
      @NotNull
      public final val IN_LAVA_COOLDOWN_RATE: GunProp<Double, Double>

      @JvmField
      @NotNull
      public final val USE_NACELLE_CAMERA: GunProp<Boolean, Boolean>

      @JvmField
      @NotNull
      public final val AVAILABLE_PERKS: GunProp<ObjectToList<String>, List<Perk>>

      @JvmField
      @NotNull
      public final val ICON: GunProp<ResourceLocation, ResourceLocation>

      @JvmField
      @NotNull
      public final val CROSSHAIR: GunProp<String, String>

      @JvmField
      @NotNull
      public final val CROSSHAIR_ZOOMING: GunProp<String, String>

      @JvmField
      @NotNull
      public final val CROSSHAIR_COLOR: GunProp<ModColor, ModColor>

      @JvmField
      @NotNull
      public final val NAME: GunProp<String?, String?>

      @JvmField
      @NotNull
      public final val SHOOT_POS: GunProp<ShootPos, ShootPos>

      @JvmField
      @NotNull
      public final val SEEK_WEAPON_INFO: GunProp<SeekWeaponInfo?, SeekWeaponInfo?>

      @JvmField
      @NotNull
      public final val PROJECTILE_DUMMY_INFO: GunProp<ProjectileDummyInfo?, ProjectileDummyInfo?>

      @JvmField
      @NotNull
      public final val SOUND_INFO: GunProp<SoundInfo, SoundInfo>

      @JvmField
      @NotNull
      public final val SHOOT_ANIMATION_TIME: GunProp<Int, Int>

      @JvmField
      @NotNull
      public final val SPREAD_AMOUNT: GunProp<Int, Int>

      @JvmField
      @NotNull
      public final val SPREAD_ANGLE: GunProp<Int, Int>

      @JvmField
      @NotNull
      public final val ADD_SHOOTER_DELTA_MOVEMENT: GunProp<Boolean, Boolean>

      @JvmField
      @NotNull
      public final val SHELL_TYPE: GunProp<String, String>

      @JvmField
      @NotNull
      public final val PROJECTILE_LIFE: GunProp<Int, Int>

      @JvmField
      @NotNull
      public final val AP_DURABILITY: GunProp<Int, Int>

      @JvmField
      @NotNull
      public final val UNDERWATER_MOTION_SCALE: GunProp<Float, Float>

      @JvmField
      @NotNull
      public final val EXPLOSION_DESTROY: GunProp<Boolean, Boolean>

      public fun modifyProperty(modifier: PMC<GunData, DefaultGunData>) {
         modifier.modify((T)(GunProp.MAX_DURABILITY as Prop), { it: Int ->
            RangesKt.coerceAtLeast(it, 0)
         })
         modifier.modify((T)(GunProp.DURABILITY_PER_SHOOT as Prop), { it: Int ->
            RangesKt.coerceAtLeast(it, 0)
         })
         modifier.modify((T)(GunProp.MAX_ENERGY as Prop), { it: Int ->
            RangesKt.coerceAtLeast(it, 0)
         })
         modifier.modify((T)(GunProp.MAX_RECEIVE_ENERGY as Prop), { it: Int ->
            val maxEnergy: Int = `$modifier`.get((T)(GunProp.MAX_ENERGY as Prop)).intValue()
            val value: Int = RangesKt.coerceIn(it, -1, maxEnergy)
            if (value < 0) maxEnergy else value
         })
         modifier.modify((T)(GunProp.MAX_EXTRACT_ENERGY as Prop), { it: Int ->
            val maxEnergy: Int = `$modifier`.get((T)(GunProp.MAX_ENERGY as Prop)).intValue()
            val value: Int = RangesKt.coerceIn(it, -1, maxEnergy)
            if (value < 0) maxEnergy else value
         })
         modifier.modify((T)(GunProp.MELEE_DURATION as Prop), { it: Int ->
            RangesKt.coerceAtLeast(it, 1)
         })
         modifier.modify((T)(GunProp.MELEE_ANGLE as Prop), { it: Int ->
            RangesKt.coerceIn(it, 1, 180)
         })
         modifier.modify((T)(GunProp.ZOOM_SPREAD_RATE as Prop), { it: Double ->
            RangesKt.coerceIn(it, 0.0, 1.0)
         })
         modifier.modify((T)(GunProp.RANGE as Prop), { it: Int ->
            RangesKt.coerceAtLeast(it, 1)
         })
         modifier.modify((T)(GunProp.MELEE_DAMAGE_TIME as Prop), { it: Int ->
            Math.min(`$modifier`.get((T)(GunProp.MELEE_DURATION as Prop)).intValue() - 1, it)
         })
         modifier.modify((T)(GunProp.AMMO_COST_PER_SHOOT as Prop), { it: Int ->
            RangesKt.coerceAtLeast(it, 0)
         })
         modifier.modify((T)(GunProp.PROJECTILE_AMOUNT as Prop), { it: Int ->
            RangesKt.coerceAtLeast(it, 0)
         })
         modifier.modify((T)(GunProp.WEIGHT as Prop), { it: Double ->
            RangesKt.coerceAtLeast(it, 1.0)
         })
         modifier.modify(
            (T)(GunProp.MAGAZINE as Prop),
            { it: Int ->
               if (`$modifier`.get((T)(GunProp.PROJECTILE_AMOUNT as Prop)).intValue() <= 0
                     && `$modifier`.get((T)(GunProp.MELEE_DAMAGE as Prop)).doubleValue() > 0.0)
                  0
                  else
                  RangesKt.coerceAtLeast(it, 0)
               }
         )
         modifier.modify((T)(GunProp.BURST_AMOUNT as Prop), { it: Int ->
            RangesKt.coerceAtLeast(it, 0)
         })
         modifier.modify((T)(GunProp.RPM as Prop), { it: Int ->
            RangesKt.coerceIn(it, 1, 114514)
         })
         modifier.modify((T)(GunProp.UNDERWATER_MOTION_SCALE as Prop), { it: Float ->
            RangesKt.coerceIn(it, 0.0F, 1.0F)
         })
      }
   }
}

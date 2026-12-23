package chovysapocalypsemod.init;

import chovysapocalypsemod.item.AluminiumbatItem;
import chovysapocalypsemod.item.AntibioticsItem;
import chovysapocalypsemod.item.BananaItem;
import chovysapocalypsemod.item.BandageItem;
import chovysapocalypsemod.item.Baseballbat2Item;
import chovysapocalypsemod.item.BaseballbatItem;
import chovysapocalypsemod.item.BrokenwatchItem;
import chovysapocalypsemod.item.CannedbeefItem;
import chovysapocalypsemod.item.CannedmuttonItem;
import chovysapocalypsemod.item.CannedpatatoItem;
import chovysapocalypsemod.item.CannedsalmonItem;
import chovysapocalypsemod.item.CannedtunaItem;
import chovysapocalypsemod.item.CheeseItem;
import chovysapocalypsemod.item.ChocolateItem;
import chovysapocalypsemod.item.ClothItem;
import chovysapocalypsemod.item.CookedanchovyItem;
import chovysapocalypsemod.item.CornItem;
import chovysapocalypsemod.item.CroissanItem;
import chovysapocalypsemod.item.CrowbarItem;
import chovysapocalypsemod.item.DonutItem;
import chovysapocalypsemod.item.EpmtycanItem;
import chovysapocalypsemod.item.ExplosivearrowItem;
import chovysapocalypsemod.item.FireaxeItem;
import chovysapocalypsemod.item.FlourItem;
import chovysapocalypsemod.item.GasmaskitemtabItem;
import chovysapocalypsemod.item.IronstickItem;
import chovysapocalypsemod.item.KatanaItem;
import chovysapocalypsemod.item.LettuceItem;
import chovysapocalypsemod.item.LockpickItem;
import chovysapocalypsemod.item.MREItem;
import chovysapocalypsemod.item.MacheteItem;
import chovysapocalypsemod.item.MilitaryknifeItem;
import chovysapocalypsemod.item.MilkbottleItem;
import chovysapocalypsemod.item.NecroshroomItem;
import chovysapocalypsemod.item.OnionItem;
import chovysapocalypsemod.item.PepperItem;
import chovysapocalypsemod.item.PitchforkItem;
import chovysapocalypsemod.item.PolicabatonItem;
import chovysapocalypsemod.item.PolicevestItem;
import chovysapocalypsemod.item.ProteinbarItem;
import chovysapocalypsemod.item.RawanchovyItem;
import chovysapocalypsemod.item.RiotshieldItem;
import chovysapocalypsemod.item.SledgehammerItem;
import chovysapocalypsemod.item.SodaItem;
import chovysapocalypsemod.item.Tape1Item;
import chovysapocalypsemod.item.TapeItem;
import chovysapocalypsemod.item.TomatoItem;
import chovysapocalypsemod.item.WrenchItem;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.block.Block;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredRegister.Items;

public class ChovysApocalypseModModItems {
   public static final Items REGISTRY = DeferredRegister.createItems("chovys_apocalypse_mod");
   public static final DeferredItem<Item> CARGOBOX = block(ChovysApocalypseModModBlocks.CARGOBOX);
   public static final DeferredItem<Item> FIREAXE = REGISTRY.register("fireaxe", FireaxeItem::new);
   public static final DeferredItem<Item> BASEBALLBAT = REGISTRY.register("baseballbat", BaseballbatItem::new);
   public static final DeferredItem<Item> WRENCH = REGISTRY.register("wrench", WrenchItem::new);
   public static final DeferredItem<Item> KATANA = REGISTRY.register("katana", KatanaItem::new);
   public static final DeferredItem<Item> MACHETE = REGISTRY.register("machete", MacheteItem::new);
   public static final DeferredItem<Item> TAPE = REGISTRY.register("tape", TapeItem::new);
   public static final DeferredItem<Item> GASMASKITEMTAB = REGISTRY.register("gasmaskitemtab", GasmaskitemtabItem::new);
   public static final DeferredItem<Item> DRAWER = block(ChovysApocalypseModModBlocks.DRAWER);
   public static final DeferredItem<Item> WIRE = block(ChovysApocalypseModModBlocks.WIRE);
   public static final DeferredItem<Item> CANNEDBEEF = REGISTRY.register("cannedbeef", CannedbeefItem::new);
   public static final DeferredItem<Item> CANNEDMUTTON = REGISTRY.register("cannedmutton", CannedmuttonItem::new);
   public static final DeferredItem<Item> CANNEDSALMON = REGISTRY.register("cannedsalmon", CannedsalmonItem::new);
   public static final DeferredItem<Item> CANNEDPATATO = REGISTRY.register("cannedpatato", CannedpatatoItem::new);
   public static final DeferredItem<Item> EPMTYCAN = REGISTRY.register("epmtycan", EpmtycanItem::new);
   public static final DeferredItem<Item> SODA = REGISTRY.register("soda", SodaItem::new);
   public static final DeferredItem<Item> BANDAGE = REGISTRY.register("bandage", BandageItem::new);
   public static final DeferredItem<Item> LOCKPICK = REGISTRY.register("lockpick", LockpickItem::new);
   public static final DeferredItem<Item> BROKENWATCH = REGISTRY.register("brokenwatch", BrokenwatchItem::new);
   public static final DeferredItem<Item> CLOTH = REGISTRY.register("cloth", ClothItem::new);
   public static final DeferredItem<Item> MILITARYKNIFE = REGISTRY.register("militaryknife", MilitaryknifeItem::new);
   public static final DeferredItem<Item> OLDBRICKS = block(ChovysApocalypseModModBlocks.OLDBRICKS);
   public static final DeferredItem<Item> BARRICADE = block(ChovysApocalypseModModBlocks.BARRICADE);
   public static final DeferredItem<Item> TRAFFICBARRICADE = block(ChovysApocalypseModModBlocks.TRAFFICBARRICADE);
   public static final DeferredItem<Item> CONE = block(ChovysApocalypseModModBlocks.CONE);
   public static final DeferredItem<Item> WOODBOARDS = block(ChovysApocalypseModModBlocks.WOODBOARDS);
   public static final DeferredItem<Item> NEWSPAPER = block(ChovysApocalypseModModBlocks.NEWSPAPER);
   public static final DeferredItem<Item> FOODCRATE = block(ChovysApocalypseModModBlocks.FOODCRATE);
   public static final DeferredItem<Item> WEAPONCRATE = block(ChovysApocalypseModModBlocks.WEAPONCRATE);
   public static final DeferredItem<Item> ANTIBIOTICS = REGISTRY.register("antibiotics", AntibioticsItem::new);
   public static final DeferredItem<Item> CHOCOLATE = REGISTRY.register("chocolate", ChocolateItem::new);
   public static final DeferredItem<Item> MILKBOTTLE = REGISTRY.register("milkbottle", MilkbottleItem::new);
   public static final DeferredItem<Item> TOILETPAPER = block(ChovysApocalypseModModBlocks.TOILETPAPER);
   public static final DeferredItem<Item> ALUMINIUMBAT = REGISTRY.register("aluminiumbat", AluminiumbatItem::new);
   public static final DeferredItem<Item> SLEDGEHAMMER = REGISTRY.register("sledgehammer", SledgehammerItem::new);
   public static final DeferredItem<Item> CROWBAR = REGISTRY.register("crowbar", CrowbarItem::new);
   public static final DeferredItem<Item> PITCHFORK = REGISTRY.register("pitchfork", PitchforkItem::new);
   public static final DeferredItem<Item> CANNEDTUNA = REGISTRY.register("cannedtuna", CannedtunaItem::new);
   public static final DeferredItem<Item> MRE = REGISTRY.register("mre", MREItem::new);
   public static final DeferredItem<Item> RIOTSHIELD = REGISTRY.register("riotshield", RiotshieldItem::new);
   public static final DeferredItem<Item> METALWALL = block(ChovysApocalypseModModBlocks.METALWALL);
   public static final DeferredItem<Item> POLICEVEST_CHESTPLATE = REGISTRY.register("policevest_chestplate", PolicevestItem.Chestplate::new);
   public static final DeferredItem<Item> PROTEINBAR = REGISTRY.register("proteinbar", ProteinbarItem::new);
   public static final DeferredItem<Item> TOMATO = REGISTRY.register("tomato", TomatoItem::new);
   public static final DeferredItem<Item> LETTUCE = REGISTRY.register("lettuce", LettuceItem::new);
   public static final DeferredItem<Item> CORN = REGISTRY.register("corn", CornItem::new);
   public static final DeferredItem<Item> PEPPER = REGISTRY.register("pepper", PepperItem::new);
   public static final DeferredItem<Item> CHEESE = REGISTRY.register("cheese", CheeseItem::new);
   public static final DeferredItem<Item> BANANA = REGISTRY.register("banana", BananaItem::new);
   public static final DeferredItem<Item> DONUT = REGISTRY.register("donut", DonutItem::new);
   public static final DeferredItem<Item> ONION = REGISTRY.register("onion", OnionItem::new);
   public static final DeferredItem<Item> BASEBALLBAT_2 = REGISTRY.register("baseballbat_2", Baseballbat2Item::new);
   public static final DeferredItem<Item> FLOUR = REGISTRY.register("flour", FlourItem::new);
   public static final DeferredItem<Item> IRONSTICK = REGISTRY.register("ironstick", IronstickItem::new);
   public static final DeferredItem<Item> POLICABATON = REGISTRY.register("policabaton", PolicabatonItem::new);
   public static final DeferredItem<Item> TAPE_1 = REGISTRY.register("tape_1", Tape1Item::new);
   public static final DeferredItem<Item> RAWANCHOVY = REGISTRY.register("rawanchovy", RawanchovyItem::new);
   public static final DeferredItem<Item> ANCHOVY_SPAWN_EGG = REGISTRY.register(
      "anchovy_spawn_egg", () -> new DeferredSpawnEggItem(ChovysApocalypseModModEntities.ANCHOVY, -13395457, -16737844, new Properties())
   );
   public static final DeferredItem<Item> COOKEDANCHOVY = REGISTRY.register("cookedanchovy", CookedanchovyItem::new);
   public static final DeferredItem<Item> NECROSHROOM = REGISTRY.register("necroshroom", NecroshroomItem::new);
   public static final DeferredItem<Item> CROISSAN = REGISTRY.register("croissan", CroissanItem::new);
   public static final DeferredItem<Item> EXPLOSIVEARROW = REGISTRY.register("explosivearrow", ExplosivearrowItem::new);

   private static DeferredItem<Item> block(DeferredHolder<Block, Block> block) {
      return REGISTRY.register(block.getId().getPath(), () -> new BlockItem((Block)block.get(), new Properties()));
   }

   @EventBusSubscriber(bus = Bus.MOD, value = Dist.CLIENT)
   public static class ItemsClientSideHandler {
      @SubscribeEvent
      @OnlyIn(Dist.CLIENT)
      public static void clientLoad(FMLClientSetupEvent event) {
         event.enqueueWork(
            () -> ItemProperties.register(
               (Item)ChovysApocalypseModModItems.RIOTSHIELD.get(),
               ResourceLocation.parse("minecraft:blocking"),
               ItemProperties.getProperty(new ItemStack(net.minecraft.world.item.Items.SHIELD), ResourceLocation.parse("minecraft:blocking"))
            )
         );
      }
   }
}

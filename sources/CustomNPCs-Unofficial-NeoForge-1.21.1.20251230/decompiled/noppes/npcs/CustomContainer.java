package noppes.npcs;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.network.IContainerFactory;
import net.neoforged.neoforge.registries.RegisterEvent;
import noppes.npcs.containers.ContainerCarpentryBench;
import noppes.npcs.containers.ContainerCustomGui;
import noppes.npcs.containers.ContainerMail;
import noppes.npcs.containers.ContainerManageBanks;
import noppes.npcs.containers.ContainerManageRecipes;
import noppes.npcs.containers.ContainerMerchantAdd;
import noppes.npcs.containers.ContainerNPCBankInterface;
import noppes.npcs.containers.ContainerNPCBankLarge;
import noppes.npcs.containers.ContainerNPCBankSmall;
import noppes.npcs.containers.ContainerNPCBankUnlock;
import noppes.npcs.containers.ContainerNPCBankUpgrade;
import noppes.npcs.containers.ContainerNPCCompanion;
import noppes.npcs.containers.ContainerNPCFollower;
import noppes.npcs.containers.ContainerNPCFollowerHire;
import noppes.npcs.containers.ContainerNPCFollowerSetup;
import noppes.npcs.containers.ContainerNPCInv;
import noppes.npcs.containers.ContainerNPCTrader;
import noppes.npcs.containers.ContainerNPCTraderSetup;
import noppes.npcs.containers.ContainerNpcItemGiver;
import noppes.npcs.containers.ContainerNpcQuestReward;
import noppes.npcs.containers.ContainerNpcQuestTypeItem;

@EventBusSubscriber(bus = Bus.MOD, modid = "customnpcs")
public class CustomContainer {
   public static MenuType<ContainerCarpentryBench> container_carpentrybench;
   public static MenuType<ContainerCustomGui> container_customgui;
   public static MenuType<ContainerMail> container_mail;
   public static MenuType<ContainerManageBanks> container_managebanks;
   public static MenuType<ContainerManageRecipes> container_managerecipes;
   public static MenuType<ContainerMerchantAdd> container_merchantadd;
   public static MenuType<ContainerNPCBankInterface> container_banklarge;
   public static MenuType<ContainerNPCBankInterface> container_banksmall;
   public static MenuType<ContainerNPCBankInterface> container_bankunlock;
   public static MenuType<ContainerNPCBankInterface> container_bankupgrade;
   public static MenuType<ContainerNPCCompanion> container_companion;
   public static MenuType<ContainerNPCFollower> container_follower;
   public static MenuType<ContainerNPCFollowerHire> container_followerhire;
   public static MenuType<ContainerNPCFollowerSetup> container_followersetup;
   public static MenuType<ContainerNPCInv> container_inv;
   public static MenuType<ContainerNpcItemGiver> container_itemgiver;
   public static MenuType<ContainerNpcQuestReward> container_questreward;
   public static MenuType<ContainerNpcQuestTypeItem> container_questtypeitem;
   public static MenuType<ContainerNPCTrader> container_trader;
   public static MenuType<ContainerNPCTraderSetup> container_tradersetup;

   @SubscribeEvent
   public static void registerBlocks(RegisterEvent event) {
      if (event.getRegistry() == BuiltInRegistries.MENU) {
         container_carpentrybench = (MenuType<ContainerCarpentryBench>)Registry.register(
            BuiltInRegistries.MENU,
            "customnpcs:container_carpentrybench",
            createContainer((containerId, inv, data) -> new ContainerCarpentryBench(containerId, inv, data.readBlockPos()))
         );
         container_customgui = (MenuType<ContainerCustomGui>)Registry.register(
            BuiltInRegistries.MENU,
            "customnpcs:container_customgui",
            createContainer((containerId, inv, data) -> new ContainerCustomGui(containerId, data.readNbt()))
         );
         container_mail = (MenuType<ContainerMail>)Registry.register(
            BuiltInRegistries.MENU,
            "customnpcs:container_mail",
            createContainer((containerId, inv, data) -> new ContainerMail(containerId, inv, data.readBoolean(), data.readBoolean()))
         );
         container_managebanks = (MenuType<ContainerManageBanks>)Registry.register(
            BuiltInRegistries.MENU, "customnpcs:container_managebanks", createContainer((containerId, inv, data) -> new ContainerManageBanks(containerId, inv))
         );
         container_managerecipes = (MenuType<ContainerManageRecipes>)Registry.register(
            BuiltInRegistries.MENU,
            "customnpcs:container_managerecipes",
            createContainer((containerId, inv, data) -> new ContainerManageRecipes(containerId, inv, data.readInt()))
         );
         container_merchantadd = (MenuType<ContainerMerchantAdd>)Registry.register(
            BuiltInRegistries.MENU, "customnpcs:container_merchantadd", createContainer((containerId, inv, data) -> new ContainerMerchantAdd(containerId, inv))
         );
         container_banklarge = (MenuType<ContainerNPCBankInterface>)Registry.register(
            BuiltInRegistries.MENU,
            "customnpcs:container_banklarge",
            createContainer((containerId, inv, data) -> new ContainerNPCBankLarge(containerId, inv, data.readInt(), data.readInt()))
         );
         container_banksmall = (MenuType<ContainerNPCBankInterface>)Registry.register(
            BuiltInRegistries.MENU,
            "customnpcs:container_banksmall",
            createContainer((containerId, inv, data) -> new ContainerNPCBankSmall(containerId, inv, data.readInt(), data.readInt()))
         );
         container_bankunlock = (MenuType<ContainerNPCBankInterface>)Registry.register(
            BuiltInRegistries.MENU,
            "customnpcs:container_bankunlock",
            createContainer((containerId, inv, data) -> new ContainerNPCBankUnlock(containerId, inv, data.readInt(), data.readInt()))
         );
         container_bankupgrade = (MenuType<ContainerNPCBankInterface>)Registry.register(
            BuiltInRegistries.MENU,
            "customnpcs:container_bankupgrade",
            createContainer((containerId, inv, data) -> new ContainerNPCBankUpgrade(containerId, inv, data.readInt(), data.readInt()))
         );
         container_companion = (MenuType<ContainerNPCCompanion>)Registry.register(
            BuiltInRegistries.MENU,
            "customnpcs:container_companion",
            createContainer((containerId, inv, data) -> new ContainerNPCCompanion(containerId, inv, data.readInt()))
         );
         container_follower = (MenuType<ContainerNPCFollower>)Registry.register(
            BuiltInRegistries.MENU,
            "customnpcs:container_follower",
            createContainer((containerId, inv, data) -> new ContainerNPCFollower(containerId, inv, data.readInt()))
         );
         container_followerhire = (MenuType<ContainerNPCFollowerHire>)Registry.register(
            BuiltInRegistries.MENU,
            "customnpcs:container_followerhire",
            createContainer((containerId, inv, data) -> new ContainerNPCFollowerHire(containerId, inv, data.readInt()))
         );
         container_followersetup = (MenuType<ContainerNPCFollowerSetup>)Registry.register(
            BuiltInRegistries.MENU,
            "customnpcs:container_followersetup",
            createContainer((containerId, inv, data) -> new ContainerNPCFollowerSetup(containerId, inv, data.readInt()))
         );
         container_inv = (MenuType<ContainerNPCInv>)Registry.register(
            BuiltInRegistries.MENU,
            "customnpcs:container_inv",
            createContainer((containerId, inv, data) -> new ContainerNPCInv(containerId, inv, data.readInt()))
         );
         container_itemgiver = (MenuType<ContainerNpcItemGiver>)Registry.register(
            BuiltInRegistries.MENU,
            "customnpcs:container_itemgiver",
            createContainer((containerId, inv, data) -> new ContainerNpcItemGiver(containerId, inv, data.readInt()))
         );
         container_questreward = (MenuType<ContainerNpcQuestReward>)Registry.register(
            BuiltInRegistries.MENU,
            "customnpcs:container_questreward",
            createContainer((containerId, inv, data) -> new ContainerNpcQuestReward(containerId, inv))
         );
         container_questtypeitem = (MenuType<ContainerNpcQuestTypeItem>)Registry.register(
            BuiltInRegistries.MENU,
            "customnpcs:container_questtypeitem",
            createContainer((containerId, inv, data) -> new ContainerNpcQuestTypeItem(containerId, inv))
         );
         container_trader = (MenuType<ContainerNPCTrader>)Registry.register(
            BuiltInRegistries.MENU,
            "customnpcs:container_trader",
            createContainer((containerId, inv, data) -> new ContainerNPCTrader(containerId, inv, data.readInt()))
         );
         container_tradersetup = (MenuType<ContainerNPCTraderSetup>)Registry.register(
            BuiltInRegistries.MENU,
            "customnpcs:container_tradersetup",
            createContainer((containerId, inv, data) -> new ContainerNPCTraderSetup(containerId, inv, data.readInt()))
         );
      }
   }

   private static <T extends AbstractContainerMenu> MenuType<T> createContainer(IContainerFactory<T> factoryIn) {
      return new MenuType(factoryIn, FeatureFlags.VANILLA_SET);
   }
}

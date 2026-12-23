package com.mrcrayfish.furniture.refurbished;

import com.mrcrayfish.framework.api.config.BoolProperty;
import com.mrcrayfish.framework.api.config.ConfigProperty;
import com.mrcrayfish.framework.api.config.ConfigType;
import com.mrcrayfish.framework.api.config.DoubleProperty;
import com.mrcrayfish.framework.api.config.FrameworkConfig;
import com.mrcrayfish.framework.api.config.IntProperty;
import com.mrcrayfish.framework.api.config.ListProperty;
import com.mrcrayfish.framework.api.config.LongProperty;
import com.mrcrayfish.framework.api.config.validate.Validator;
import com.mrcrayfish.furniture.refurbished.platform.Services;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class Config {
   @FrameworkConfig(id = "refurbished_furniture", name = "client", type = ConfigType.CLIENT)
   public static final Config.Client CLIENT = new Config.Client();
   @FrameworkConfig(id = "refurbished_furniture", name = "server", type = ConfigType.SERVER_SYNC)
   public static final Config.Server SERVER = new Config.Server();

   public static class Client {
      @ConfigProperty(name = "experimental", comment = "Experimental options")
      public final Config.Client.Experimental experimental = new Config.Client.Experimental();
      @ConfigProperty(name = "doorbellNotification", comment = "If enabled, displays a toast notification when another player rings one of your doorbells.")
      public final BoolProperty doorbellNotification = BoolProperty.create(true);
      @ConfigProperty(name = "electricityViewDistance", comment = "The maximum distance that electricity nodes and connections can be seen by the camera.")
      public final IntProperty electricityViewDistance = IntProperty.create(48, 1, 128);
      @ConfigProperty(
         name = "showCuttingBoardHelper",
         comment = "If enabled, shows an overlay on the HUD to help with cutting board slicing and combining recipes.\nNote: This is an experimental feature."
      )
      public final BoolProperty showCuttingBoardHelper = BoolProperty.create(false);
      @ConfigProperty(
         name = "ceilingFanMaxSpeed",
         comment = "The maximum speed the ceiling fan will spin when powered. This is visual only and does not affect damage."
      )
      public final DoubleProperty ceilingFanMaxSpeed = DoubleProperty.create(50.0, 1.0, 50.0);

      public static class Experimental {
         @ConfigProperty(
            name = "electricityShadersFix",
            comment = "This config option is only if you have a shaders mod install, like Iris or Optifine.\nIf enabled, this will fix an issue where if an entity with the glow effect is in view\nthat it prevents electricity links and nodes from rendering. It may not fix 100% for\nevery shader pack.\nWARNING: This will break the entity glow effect, this may or may not be a problem for you."
         )
         public final BoolProperty electricityShadersFix = BoolProperty.create(false);
      }
   }

   public static class Server {
      @ConfigProperty(name = "mailing", comment = "Mailing related properties")
      public final Config.Server.Mailing mailing = new Config.Server.Mailing();
      @ConfigProperty(name = "electricity", comment = "Electricity related properties")
      public final Config.Server.Electricity electricity = new Config.Server.Electricity();
      @ConfigProperty(name = "recycleBin", comment = "Recycle Bin related properties")
      public final Config.Server.RecycleBin recycleBin = new Config.Server.RecycleBin();
      @ConfigProperty(name = "trampoline", comment = "Trampoline related properties")
      public final Config.Server.Trampoline trampoline = new Config.Server.Trampoline();
      @ConfigProperty(name = "kitchenSink", comment = "Kitchen Sink related properties")
      public final Config.Server.FluidStorage kitchenSink = new Config.Server.FluidStorage(Services.FLUID.getBucketCapacity() * 3L);
      @ConfigProperty(name = "basin", comment = "Basin related properties")
      public final Config.Server.FluidStorage basin = new Config.Server.FluidStorage(Services.FLUID.getBucketCapacity());
      @ConfigProperty(name = "bath", comment = "Bath related properties")
      public final Config.Server.FluidStorage bath = new Config.Server.FluidStorage(Services.FLUID.getBucketCapacity() * 10L);
      @ConfigProperty(name = "toilet", comment = "Toilet related properties")
      public final Config.Server.FluidStorage toilet = new Config.Server.FluidStorage(Services.FLUID.getBucketCapacity());
      @ConfigProperty(name = "recipes", comment = "Recipe related properties")
      public final Config.Server.Recipes recipes = new Config.Server.Recipes();
      @ConfigProperty(name = "television", comment = "Television related properties")
      public final Config.Server.Television television = new Config.Server.Television();

      public static class Electricity {
         @ConfigProperty(
            name = "powerableAreaRadius",
            comment = "The maximum area radius determines the size of the area which electricity nodes must\nbe inside of to be powered by a source node (like the Electricity Generator). The\nradius is represented as blocks. The center of the area is the source node providing\nthe power, and area radius expands in each cardinal direction, including up and down.\nFor example, if we have an area radius of 16 blocks, a source node can provide power\nto other electricity nodes from (x-16,y-16,z-16) to (x+16,y+16,z+16) with x,y,z being\nthe block position of the source. Electricity nodes still must be connected with\nlinks to be powered, this config value just determines the acceptable area."
         )
         public final IntProperty powerableAreaRadius = IntProperty.create(80, 1, 256);
         @ConfigProperty(name = "maximumLinksPerElectricityNode", comment = "The maximum amount of links that can be connected to a single electricity node.")
         public final IntProperty maximumLinksPerElectricityNode = IntProperty.create(6, 1, 64);
         @ConfigProperty(
            name = "maximumLinksPerElectricityGenerator",
            comment = "The maximum amount of links that can be connected to an Electricity Generator."
         )
         public final IntProperty maximumLinksPerElectricityGenerator = IntProperty.create(12, 1, 64);
         @ConfigProperty(
            name = "fuelToPowerRatio",
            comment = "The amount of power that is generated by the electricity generator per fuel tick.\nFor example, coal has 1600 ticks of fuel, and at a ratio of 4, it would produce\n6400 units of power. The default value of 8 means that the electricity generator\nwould consume almost 2 coal per in-game day."
         )
         public final IntProperty fuelToPowerRatio = IntProperty.create(16, 1, 128);
         @ConfigProperty(
            name = "maximumNodesInNetwork",
            comment = "The maximum amount of nodes in a network that can be powered by an electricity\nsource, like the electricity generator."
         )
         public final IntProperty maximumNodesInNetwork = IntProperty.create(64, 1, 512);
         @ConfigProperty(name = "cheats", comment = "Cheats for electricity. Free power, etc.")
         public final Config.Server.Electricity.Cheats cheats = new Config.Server.Electricity.Cheats();

         public static class Cheats {
            @ConfigProperty(name = "freeGeneratorPower", comment = "Electricity Generators will now output free power, and stay on forever.")
            public final BoolProperty freeGeneratorPower = BoolProperty.create(false);
            @ConfigProperty(
               name = "everythingIsPowered",
               comment = "Makes all blocks that require electricity always be powered without them being\nconnected to an Electricity Generator. Warning, some blocks may no longer work as\nexpected. Use at your own risk of a downgraded experience."
            )
            public final BoolProperty everythingIsPowered = BoolProperty.create(false);
         }
      }

      public static class FluidStorage {
         @ConfigProperty(
            name = "fluidCapacity",
            comment = "The storage capacity of the fluid tank contained in this block. If you're using Forge,\n1000 units represents the capacity of a bucket, while it's 81000 on Fabric. So if you\nwant 3 buckets worth of storage, it will be 3000 (Forge) or 243000 (Fabric)"
         )
         public final LongProperty fluidCapacity;
         @ConfigProperty(
            name = "dispenseWater",
            comment = "If enabled, when interacting with this block it will dispense free water into\nit's fluid tank, assuming the tank is empty or contains water but has not reached it's\ncapacity."
         )
         public final BoolProperty dispenseWater = BoolProperty.create(true);

         public FluidStorage(long capacity) {
            this.fluidCapacity = LongProperty.create(capacity, 1L, Long.MAX_VALUE);
         }
      }

      public static class Mailing {
         @ConfigProperty(name = "maxMailboxesPerPlayer", comment = "The maximum amount of mailboxes a player is allowed to register/own.")
         public final IntProperty maxMailboxesPerPlayer = IntProperty.create(16, 1, Integer.MAX_VALUE);
         @ConfigProperty(
            name = "mailboxInventoryRows",
            comment = "The amount of inventory rows in a mailbox. If you change this value from a larger to\na smaller value, items contained in the removed rows will be deleted. Use caution\nwhen changing this value to avoid inconvenience and backup your saves."
         )
         public final IntProperty mailboxInventoryRows = IntProperty.create(1, 1, 6);
         @ConfigProperty(
            name = "deliveryQueueSize",
            comment = "The maximum amount of items that can be queued for delivery to a mailbox. Items become\nqueued when the receiving mailbox's inventory is full. This is to prevent infinite storage."
         )
         public final IntProperty deliveryQueueSize = IntProperty.create(32, 0, 256);
         @ConfigProperty(
            name = "banSendingItemsWithInventories",
            comment = "If enabled, this will ban items with an inventory (like a Shulker Box) being sent through\na Post Box. This prevents players from creating massive NBT on a single item, which can\ncause issues for your server/world save."
         )
         public final BoolProperty banSendingItemsWithInventories = BoolProperty.create(true);
         @ConfigProperty(
            name = "bannedItems",
            comment = "Prevents items contained in this list from being sent through a Post Box.\nAn example of how the list is defined:\nbannedItems = [\n    \"minecraft:water_bucket\",\n    \"minecraft:diamond\",\n    \"refurbished_furniture:mailbox\"\n    ...\n]\n^ Note: This is just an example. Write your list below."
         )
         public final ListProperty<String> bannedItems = ListProperty.create(ListProperty.STRING);
         @ConfigProperty(
            name = "allowedDimensions",
            comment = "A list of dimensions you are allowed to place mailboxes. An empty list means that\nmailboxes can be placed in any dimension.\nAn example of how the list is defined:\nallowedDimensions = [\n    \"minecraft:overworld\",\n    \"minecraft:the_nether\",\n    ...\n]\n^ Note: This is just an example. Write your list below."
         )
         public final ListProperty<String> allowedDimensions = ListProperty.create(ListProperty.STRING, new Validator<String>() {
            public boolean test(String value) {
               return ResourceLocation.tryParse(value) != null;
            }

            public Component getHint() {
               return Component.literal("Must a valid ResourceLocation, e.g. \"namespace:path\"");
            }
         });
      }

      public static class Recipes {
         @ConfigProperty(
            name = "inheritCampfireRecipes",
            comment = "If enabled, the Frying Pan and Grill will inherit all the cooking recipes from the\nvanilla Campfire."
         )
         public final BoolProperty inheritCampfireRecipes = BoolProperty.create(true);
      }

      public static class RecycleBin {
         @ConfigProperty(name = "processingTime", comment = "The amount of time in ticks that it takes to perform one cycle of recycling")
         public final IntProperty processingTime = IntProperty.create(10, 1, Integer.MAX_VALUE);
         @ConfigProperty(name = "experiencePerItem", comment = "The amount of experience to add when recycling an item.")
         public final DoubleProperty experiencePerItem = DoubleProperty.create(0.05, 0.0, Double.MAX_VALUE);
         @ConfigProperty(
            name = "maximumExperienceLevels",
            comment = "The maximum amount of experience levels that the recycling bin can hold. Recycling stops once it reaches that level."
         )
         public final IntProperty maximumExperienceLevels = IntProperty.create(5, 1, 100);
      }

      public static class Television {
         @ConfigProperty(
            name = "looseSignalDuringThunderstorm",
            comment = "If enabled, when the weather is thunder, the television will strangely loose signal.\nThere should be no reason this should happen, none at all. It might be a good idea\nto turn your television off until it clears up."
         )
         public final BoolProperty looseSignalDuringThunderstorm = BoolProperty.create(true);
      }

      public static class Trampoline {
         @ConfigProperty(
            name = "maxBounceHeight",
            comment = "The maximum height that can be achieved from bouncing on the trampoline. The maximum\nheight is affected the shape of the trampoline, the center trampoline in a 3x3 will\nbe able to reach the maximum bounce height, while a single trampoline will only reach\nhalf."
         )
         public final DoubleProperty maxBounceHeight = DoubleProperty.create(8.0, 0.0, 64.0);
      }
   }
}

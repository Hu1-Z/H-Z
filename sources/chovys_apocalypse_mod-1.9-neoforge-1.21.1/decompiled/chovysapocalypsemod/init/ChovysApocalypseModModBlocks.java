package chovysapocalypsemod.init;

import chovysapocalypsemod.block.BarricadeBlock;
import chovysapocalypsemod.block.CargoboxBlock;
import chovysapocalypsemod.block.ConeBlock;
import chovysapocalypsemod.block.DrawerBlock;
import chovysapocalypsemod.block.FoodcrateBlock;
import chovysapocalypsemod.block.MetalwallBlock;
import chovysapocalypsemod.block.NewspaperBlock;
import chovysapocalypsemod.block.OldbricksBlock;
import chovysapocalypsemod.block.ToiletpaperBlock;
import chovysapocalypsemod.block.TrafficbarricadeBlock;
import chovysapocalypsemod.block.WeaponcrateBlock;
import chovysapocalypsemod.block.WireBlock;
import chovysapocalypsemod.block.WoodboardsBlock;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredRegister.Blocks;

public class ChovysApocalypseModModBlocks {
   public static final Blocks REGISTRY = DeferredRegister.createBlocks("chovys_apocalypse_mod");
   public static final DeferredBlock<Block> CARGOBOX = REGISTRY.register("cargobox", CargoboxBlock::new);
   public static final DeferredBlock<Block> DRAWER = REGISTRY.register("drawer", DrawerBlock::new);
   public static final DeferredBlock<Block> WIRE = REGISTRY.register("wire", WireBlock::new);
   public static final DeferredBlock<Block> OLDBRICKS = REGISTRY.register("oldbricks", OldbricksBlock::new);
   public static final DeferredBlock<Block> BARRICADE = REGISTRY.register("barricade", BarricadeBlock::new);
   public static final DeferredBlock<Block> TRAFFICBARRICADE = REGISTRY.register("trafficbarricade", TrafficbarricadeBlock::new);
   public static final DeferredBlock<Block> CONE = REGISTRY.register("cone", ConeBlock::new);
   public static final DeferredBlock<Block> WOODBOARDS = REGISTRY.register("woodboards", WoodboardsBlock::new);
   public static final DeferredBlock<Block> NEWSPAPER = REGISTRY.register("newspaper", NewspaperBlock::new);
   public static final DeferredBlock<Block> FOODCRATE = REGISTRY.register("foodcrate", FoodcrateBlock::new);
   public static final DeferredBlock<Block> WEAPONCRATE = REGISTRY.register("weaponcrate", WeaponcrateBlock::new);
   public static final DeferredBlock<Block> TOILETPAPER = REGISTRY.register("toiletpaper", ToiletpaperBlock::new);
   public static final DeferredBlock<Block> METALWALL = REGISTRY.register("metalwall", MetalwallBlock::new);
}

package frontline.combat.fcp.init;

import frontline.combat.fcp.entity.projectile.FcpMineEntity;
import frontline.combat.fcp.entity.projectile.Hellfire.LockOnHellfireEntity;
import frontline.combat.fcp.entity.projectile.Hellfire.WireGuidedHellfireEntity;
import frontline.combat.fcp.entity.projectile.Himars.HimarsMissileEntity;
import frontline.combat.fcp.entity.projectile.Khrizantema.LockOn9M123Entity;
import frontline.combat.fcp.entity.projectile.Malyutka.MalyutkaEntity;
import frontline.combat.fcp.entity.projectile.Sidewinder.SidewinderEntity;
import frontline.combat.fcp.entity.vehicle.Aavp.AAVPEntity;
import frontline.combat.fcp.entity.vehicle.Abrams.M1a1Entity;
import frontline.combat.fcp.entity.vehicle.Bmp.Bmp1.BMP1AMEntity;
import frontline.combat.fcp.entity.vehicle.Bmp.Bmp1.BMP1Entity;
import frontline.combat.fcp.entity.vehicle.Bmp.Bmp1.BMP1PEntity;
import frontline.combat.fcp.entity.vehicle.Bmp.Bmp1.BMP1UEntity;
import frontline.combat.fcp.entity.vehicle.Bmp.Bmp2.BMP2DEntity;
import frontline.combat.fcp.entity.vehicle.Bmp.Bmp2.BMP2Entity;
import frontline.combat.fcp.entity.vehicle.Bmp.Bmp2.BMP2MDEntity;
import frontline.combat.fcp.entity.vehicle.Bmp.Bmp2.BMP2MEntity;
import frontline.combat.fcp.entity.vehicle.Bmp.Bmp2.BMP2NoAtgmEntity;
import frontline.combat.fcp.entity.vehicle.Bmp3.Bmp3Entity;
import frontline.combat.fcp.entity.vehicle.Bradley.BradleyEntity;
import frontline.combat.fcp.entity.vehicle.Brdm.Brdm2Entity;
import frontline.combat.fcp.entity.vehicle.Btr.BTR3EEntity;
import frontline.combat.fcp.entity.vehicle.Btr.BTR4E1Entity;
import frontline.combat.fcp.entity.vehicle.Btr.BTR4EEntity;
import frontline.combat.fcp.entity.vehicle.Btr.BTR4MV1Entity;
import frontline.combat.fcp.entity.vehicle.Btr.BTR80CopeEntity;
import frontline.combat.fcp.entity.vehicle.Btr.BTR80Entity;
import frontline.combat.fcp.entity.vehicle.Btr.BTR82ATEntity;
import frontline.combat.fcp.entity.vehicle.Btr.BTR82CopeEntity;
import frontline.combat.fcp.entity.vehicle.Btr.BTR82Entity;
import frontline.combat.fcp.entity.vehicle.Ch47.Ch47Entity;
import frontline.combat.fcp.entity.vehicle.Ch53.Ch53aEntity;
import frontline.combat.fcp.entity.vehicle.Ch53.Ch53eEntity;
import frontline.combat.fcp.entity.vehicle.Ch53.Mh53Entity;
import frontline.combat.fcp.entity.vehicle.Civ.CivCarEntity;
import frontline.combat.fcp.entity.vehicle.Dpv.DpvM240Entity;
import frontline.combat.fcp.entity.vehicle.Dpv.DpvMinigunEntity;
import frontline.combat.fcp.entity.vehicle.Emplacement.EmplAgs17Entity;
import frontline.combat.fcp.entity.vehicle.Emplacement.EmplDshkEntity;
import frontline.combat.fcp.entity.vehicle.Emplacement.EmplKornetEntity;
import frontline.combat.fcp.entity.vehicle.Emplacement.EmplM2Entity;
import frontline.combat.fcp.entity.vehicle.Emplacement.EmplMg3Entity;
import frontline.combat.fcp.entity.vehicle.Emplacement.EmplMk19Entity;
import frontline.combat.fcp.entity.vehicle.Emplacement.EmplTowEntity;
import frontline.combat.fcp.entity.vehicle.Emplacement.EmplZis3Entity;
import frontline.combat.fcp.entity.vehicle.Fmtv.FMTVEntity;
import frontline.combat.fcp.entity.vehicle.Fmtv4x4.FMTV4x4Entity;
import frontline.combat.fcp.entity.vehicle.Gaz66.Gaz66Entity;
import frontline.combat.fcp.entity.vehicle.GazTigr.GazTigrDualEntity;
import frontline.combat.fcp.entity.vehicle.GazTigr.GazTigrEntity;
import frontline.combat.fcp.entity.vehicle.GazTigr.GazTigrGLEntity;
import frontline.combat.fcp.entity.vehicle.GazTigr.GazTigrMGEntity;
import frontline.combat.fcp.entity.vehicle.GazTigr.GazTigrRWSEntity;
import frontline.combat.fcp.entity.vehicle.GenericSuv.GenericSuvEntity;
import frontline.combat.fcp.entity.vehicle.Himars.HimarsEntity;
import frontline.combat.fcp.entity.vehicle.Huey.HueyEntity;
import frontline.combat.fcp.entity.vehicle.Huey.HueyM134DoorGunsEntity;
import frontline.combat.fcp.entity.vehicle.Huey.HueyM134GunshipEntity;
import frontline.combat.fcp.entity.vehicle.Huey.HueyM60DoorGunsEntity;
import frontline.combat.fcp.entity.vehicle.Huey.HueyM60GunshipEntity;
import frontline.combat.fcp.entity.vehicle.Huey.VenomDoorGunsEntity;
import frontline.combat.fcp.entity.vehicle.Huey.VenomEntity;
import frontline.combat.fcp.entity.vehicle.Huey.VenomGunshipEntity;
import frontline.combat.fcp.entity.vehicle.Humvee.HumveeUnarmedEntity;
import frontline.combat.fcp.entity.vehicle.JohnDeere.CombineEntity;
import frontline.combat.fcp.entity.vehicle.JohnDeere.CultivatorEntity;
import frontline.combat.fcp.entity.vehicle.JohnDeere.JohnDeereEntity;
import frontline.combat.fcp.entity.vehicle.JohnDeere.SeederEntity;
import frontline.combat.fcp.entity.vehicle.Ka52.Ka52Entity;
import frontline.combat.fcp.entity.vehicle.Kamaz.KamazEntity;
import frontline.combat.fcp.entity.vehicle.Kamaz.KamazKungEntity;
import frontline.combat.fcp.entity.vehicle.Kamaz.KamazLongEntity;
import frontline.combat.fcp.entity.vehicle.Khrizantema.KhrizantemaEntity;
import frontline.combat.fcp.entity.vehicle.Komatsu.KomatsuLavEntity;
import frontline.combat.fcp.entity.vehicle.Kozak.Kozak2m1Entity;
import frontline.combat.fcp.entity.vehicle.Kozak.Kozak5Entity;
import frontline.combat.fcp.entity.vehicle.Kozak.KozakAmbulanceEntity;
import frontline.combat.fcp.entity.vehicle.LandRover110.LandRover110Entity;
import frontline.combat.fcp.entity.vehicle.Lav.Lav25Entity;
import frontline.combat.fcp.entity.vehicle.Leopard2.Leopard2Entity;
import frontline.combat.fcp.entity.vehicle.Littlebird.LittlebirdArmedEntity;
import frontline.combat.fcp.entity.vehicle.Littlebird.LittlebirdEntity;
import frontline.combat.fcp.entity.vehicle.Littlebird.LittlebirdHeavyEntity;
import frontline.combat.fcp.entity.vehicle.M109.M109Entity;
import frontline.combat.fcp.entity.vehicle.M113.M113Entity;
import frontline.combat.fcp.entity.vehicle.M939.M939Entity;
import frontline.combat.fcp.entity.vehicle.ManHx58.ManHx58Entity;
import frontline.combat.fcp.entity.vehicle.ManHx58.ManHx58Mg3Entity;
import frontline.combat.fcp.entity.vehicle.ManHx60.ManHx60Entity;
import frontline.combat.fcp.entity.vehicle.Marder.MarderEntity;
import frontline.combat.fcp.entity.vehicle.Matv.MATV9In1Entity;
import frontline.combat.fcp.entity.vehicle.Matv.MATVCrowsEntity;
import frontline.combat.fcp.entity.vehicle.Matv.MATVEntity;
import frontline.combat.fcp.entity.vehicle.Matv.MATVTOWEntity;
import frontline.combat.fcp.entity.vehicle.MemeVehicles.BigBirdEntity;
import frontline.combat.fcp.entity.vehicle.MemeVehicles.WolfEntity;
import frontline.combat.fcp.entity.vehicle.Mi17.MI17DoorGunsEntity;
import frontline.combat.fcp.entity.vehicle.Mi17.MI17Entity;
import frontline.combat.fcp.entity.vehicle.Mi8.MI8AMTShEntity;
import frontline.combat.fcp.entity.vehicle.Mi8.MI8DoorGunsEntity;
import frontline.combat.fcp.entity.vehicle.Mi8.MI8Entity;
import frontline.combat.fcp.entity.vehicle.Mi8.MI8MTVEntity;
import frontline.combat.fcp.entity.vehicle.Msta.MstaEntity;
import frontline.combat.fcp.entity.vehicle.Novator.NovatorEntity;
import frontline.combat.fcp.entity.vehicle.NovatorUnarmed.NovatorUnarmedEntity;
import frontline.combat.fcp.entity.vehicle.Oh1.Oh1Entity;
import frontline.combat.fcp.entity.vehicle.Pantsir.PantsirEntity;
import frontline.combat.fcp.entity.vehicle.Puma.PumaEntity;
import frontline.combat.fcp.entity.vehicle.Rg33.RG33Entity;
import frontline.combat.fcp.entity.vehicle.Stryker.StrykerDragoonEntity;
import frontline.combat.fcp.entity.vehicle.Stryker.StrykerM2Entity;
import frontline.combat.fcp.entity.vehicle.Stryker.StrykerMGSEntity;
import frontline.combat.fcp.entity.vehicle.Stryker.StrykerMk19Entity;
import frontline.combat.fcp.entity.vehicle.Stryker.StrykerMortarEntity;
import frontline.combat.fcp.entity.vehicle.Stryker.StrykerTowEntity;
import frontline.combat.fcp.entity.vehicle.Stugna.StugnaControllerEntity;
import frontline.combat.fcp.entity.vehicle.Stugna.StugnaLauncherEntity;
import frontline.combat.fcp.entity.vehicle.T72.T72Entity;
import frontline.combat.fcp.entity.vehicle.T90M.T90MEntity;
import frontline.combat.fcp.entity.vehicle.Toyota.ToyotaHiluxBMPEntity;
import frontline.combat.fcp.entity.vehicle.Toyota.ToyotaHiluxEntity;
import frontline.combat.fcp.entity.vehicle.Toyota.ToyotaHiluxMortarEntity;
import frontline.combat.fcp.entity.vehicle.Toyota.ToyotaHiluxRocketPodEntity;
import frontline.combat.fcp.entity.vehicle.Toyota.ToyotaHiluxSpg9Entity;
import frontline.combat.fcp.entity.vehicle.Toyota.ToyotaHiluxZu23Entity;
import frontline.combat.fcp.entity.vehicle.Trailers.ExampleTrailer.ExampleTrailerEntity;
import frontline.combat.fcp.entity.vehicle.Type10.Type10Entity;
import frontline.combat.fcp.entity.vehicle.TyphoonVdv.TyphoonVdvEntity;
import frontline.combat.fcp.entity.vehicle.TyphoonVdvUnarmed.TyphoonVdvUnarmedEntity;
import frontline.combat.fcp.entity.vehicle.Uaz.UAZ3303Entity;
import frontline.combat.fcp.entity.vehicle.Uaz.UAZ452Entity;
import frontline.combat.fcp.entity.vehicle.Uaz.UAZDSHKAEntity;
import frontline.combat.fcp.entity.vehicle.Uaz.UAZEntity;
import frontline.combat.fcp.entity.vehicle.Uaz.UAZSPG9Entity;
import frontline.combat.fcp.entity.vehicle.Uh60.Mh60lEntity;
import frontline.combat.fcp.entity.vehicle.Uh60.Uh60Entity;
import frontline.combat.fcp.entity.vehicle.Uh60.Uh60MinigunEntity;
import frontline.combat.fcp.entity.vehicle.Ural.UralEntity;
import frontline.combat.fcp.entity.vehicle.Ural.UralFuelEntity;
import frontline.combat.fcp.entity.vehicle.Ural.UralGradEntity;
import frontline.combat.fcp.entity.vehicle.Ural.UralKungEntity;
import frontline.combat.fcp.entity.vehicle.Vena.VenaEntity;
import frontline.combat.fcp.entity.vehicle.Viper.ViperEntity;
import frontline.combat.fcp.entity.vehicle.Zis5.Zis5Entity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.EntityType.Builder;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModEntities {
   public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, "fcp");
   public static final DeferredHolder<EntityType<?>, EntityType<ToyotaHiluxEntity>> TOYOTA_HILUX = register(
      "toyota_hilux", Builder.of(ToyotaHiluxEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<DpvM240Entity>> DPV_M240 = register(
      "dpv_m240", Builder.of(DpvM240Entity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<DpvMinigunEntity>> DPV_MINIGUN = register(
      "dpv_minigun", Builder.of(DpvMinigunEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<ToyotaHiluxRocketPodEntity>> TOYOTA_HILUX_ROCKET_POD = register(
      "toyota_hilux_rocket_pod",
      Builder.of(ToyotaHiluxRocketPodEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<ToyotaHiluxBMPEntity>> TOYOTA_HILUX_BMP = register(
      "toyota_hilux_bmp", Builder.of(ToyotaHiluxBMPEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<ToyotaHiluxSpg9Entity>> TOYOTA_HILUX_SPG9 = register(
      "toyota_hilux_spg9", Builder.of(ToyotaHiluxSpg9Entity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<ToyotaHiluxSpg9Entity>> TOYOTA_HILUX_KORNET = register(
      "toyota_hilux_kornet", Builder.of(ToyotaHiluxSpg9Entity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<ToyotaHiluxMortarEntity>> TOYOTA_HILUX_MORTAR = register(
      "toyota_hilux_mortar",
      Builder.of(ToyotaHiluxMortarEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<ToyotaHiluxZu23Entity>> TOYOTA_HILUX_ZU23 = register(
      "toyota_hilux_zu23", Builder.of(ToyotaHiluxZu23Entity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<UAZEntity>> UAZ = register(
      "uaz", Builder.of(UAZEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(2.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<UAZDSHKAEntity>> UAZ_DSHKA = register(
      "uaz_dshka", Builder.of(UAZDSHKAEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(2.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<UAZSPG9Entity>> UAZ_SPG9 = register(
      "uaz_spg9", Builder.of(UAZSPG9Entity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(2.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<UAZ452Entity>> UAZ_452 = register(
      "uaz_452", Builder.of(UAZ452Entity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(2.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<UAZ3303Entity>> UAZ_3303 = register(
      "uaz_3303", Builder.of(UAZ3303Entity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(2.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<StrykerMGSEntity>> STRYKER_MGS = register(
      "stryker_mgs", Builder.of(StrykerMGSEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<StrykerM2Entity>> STRYKER_M2 = register(
      "stryker_m2", Builder.of(StrykerM2Entity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<StrykerDragoonEntity>> STRYKER_DRAGOON = register(
      "stryker_dragoon", Builder.of(StrykerDragoonEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<StrykerMk19Entity>> STRYKER_MK19 = register(
      "stryker_mk19", Builder.of(StrykerMk19Entity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<StrykerTowEntity>> STRYKER_TOW = register(
      "stryker_tow", Builder.of(StrykerTowEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<StrykerMortarEntity>> STRYKER_MORTAR = register(
      "stryker_mortar", Builder.of(StrykerMortarEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<LittlebirdEntity>> LITTLEBIRD = register(
      "littlebird", Builder.of(LittlebirdEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(2.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<LittlebirdArmedEntity>> LITTLEBIRD_ARMED = register(
      "littlebird_armed", Builder.of(LittlebirdArmedEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(2.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<LittlebirdHeavyEntity>> LITTLEBIRD_HEAVY = register(
      "littlebird_heavy", Builder.of(LittlebirdHeavyEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(2.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<BMP1Entity>> BMP1 = register(
      "bmp1", Builder.of(BMP1Entity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<BMP1UEntity>> BMP1U = register(
      "bmp1u", Builder.of(BMP1UEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<BMP1AMEntity>> BMP1AM = register(
      "bmp1am", Builder.of(BMP1AMEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<BMP2Entity>> BMP2 = register(
      "bmp2", Builder.of(BMP2Entity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<PumaEntity>> PUMA = register(
      "puma", Builder.of(PumaEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<PumaEntity>> PUMA_ATGM = register(
      "puma_atgm", Builder.of(PumaEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<MarderEntity>> MARDER1A3 = register(
      "marder1a3", Builder.of(MarderEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<BradleyEntity>> M2A2 = bradley("m2a2");
   public static final DeferredHolder<EntityType<?>, EntityType<BradleyEntity>> M6A2 = bradley("m6a2");
   public static final DeferredHolder<EntityType<?>, EntityType<BradleyEntity>> M2A2_BUSK = bradley("m2a2_busk");
   public static final DeferredHolder<EntityType<?>, EntityType<BradleyEntity>> M2A3 = bradley("m2a3");
   public static final DeferredHolder<EntityType<?>, EntityType<BradleyEntity>> M2A3_BUSK = bradley("m2a3_busk");
   public static final DeferredHolder<EntityType<?>, EntityType<KhrizantemaEntity>> KHRIZANTEMA = register(
      "khrizantema", Builder.of(KhrizantemaEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.4F, 2.3F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<Bmp3Entity>> BMP3 = register(
      "bmp3", Builder.of(Bmp3Entity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.4F, 2.3F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<Bmp3Entity>> BMP3_CAGE = register(
      "bmp3_cage", Builder.of(Bmp3Entity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.4F, 2.3F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<Bmp3Entity>> BMP3M = register(
      "bmp3m", Builder.of(Bmp3Entity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.4F, 2.3F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<Bmp3Entity>> BRM3K = register(
      "brm3k", Builder.of(Bmp3Entity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.4F, 2.3F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<BMP1PEntity>> BMP1P = register(
      "bmp1p", Builder.of(BMP1PEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<BMP2DEntity>> BMP2D = register(
      "bmp2d", Builder.of(BMP2DEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<BMP2MEntity>> BMP2M = register(
      "bmp2m", Builder.of(BMP2MEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<BMP2NoAtgmEntity>> BMP2_NOATGM = register(
      "bmp2_noatgm", Builder.of(BMP2NoAtgmEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<BMP2MDEntity>> BMP2MD = register(
      "bmp2md", Builder.of(BMP2MDEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<AAVPEntity>> AAVP = register(
      "aavp", Builder.of(AAVPEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<Lav25Entity>> LAV25 = register(
      "lav25", Builder.of(Lav25Entity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<Lav25Entity>> LAV25_MG = register(
      "lav25_mg", Builder.of(Lav25Entity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<T72Entity>> T72A = register(
      "t72a", Builder.of(T72Entity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<T72Entity>> T72AV = register(
      "t72av", Builder.of(T72Entity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<T72Entity>> T72B = register(
      "t72b", Builder.of(T72Entity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<T72Entity>> T72B_1985 = register(
      "t72b_1985", Builder.of(T72Entity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<T72Entity>> T72B_1989 = register(
      "t72b_1989", Builder.of(T72Entity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<T72Entity>> T72B2 = register(
      "t72b2", Builder.of(T72Entity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<T72Entity>> T72B3 = register(
      "t72b3", Builder.of(T72Entity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<T72Entity>> T72B3_2016 = register(
      "t72b3_2016", Builder.of(T72Entity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<T72Entity>> T72B3M = register(
      "t72b3m", Builder.of(T72Entity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<T72Entity>> T72M2_MODERNA = register(
      "t72m2_moderna", Builder.of(T72Entity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<T72Entity>> T90A = register(
      "t90a", Builder.of(T72Entity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<T90MEntity>> T90M = t90m("t90m");
   public static final DeferredHolder<EntityType<?>, EntityType<T90MEntity>> T90M_2022 = t90m("t90m_2022");
   public static final DeferredHolder<EntityType<?>, EntityType<T90MEntity>> T90M_2024 = t90m("t90m_2024");
   public static final DeferredHolder<EntityType<?>, EntityType<T90MEntity>> T90MS = t90m("t90ms");
   public static final DeferredHolder<EntityType<?>, EntityType<UralEntity>> URAL = register(
      "ural", Builder.of(UralEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<Gaz66Entity>> GAZ66 = register(
      "gaz66", Builder.of(Gaz66Entity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.5F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<Zis5Entity>> ZIS5 = register(
      "zis5", Builder.of(Zis5Entity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.5F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<UralFuelEntity>> URAL_FUEL = register(
      "ural_fuel", Builder.of(UralFuelEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 3.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<UralKungEntity>> URAL_KUNG = register(
      "ural_kung", Builder.of(UralKungEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 3.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<UralGradEntity>> URAL_GRAD = register(
      "ural_grad", Builder.of(UralGradEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<HimarsEntity>> HIMARS = register(
      "himars", Builder.of(HimarsEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<KamazEntity>> KAMAZ = register(
      "kamaz", Builder.of(KamazEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<KamazKungEntity>> KAMAZ_KUNG = register(
      "kamaz_kung", Builder.of(KamazKungEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 3.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<KamazLongEntity>> KAMAZ_LONG = register(
      "kamaz_long", Builder.of(KamazLongEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 3.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<ViperEntity>> VIPER = register(
      "viper", Builder.of(ViperEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<Ka52Entity>> KA52 = register(
      "ka52", Builder.of(Ka52Entity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.5F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<Oh1Entity>> OH1 = register(
      "oh1", Builder.of(Oh1Entity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<Ch53aEntity>> CH53A = register(
      "ch53a", Builder.of(Ch53aEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<Ch53eEntity>> CH53E = register(
      "ch53e", Builder.of(Ch53eEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<Ch47Entity>> CH47 = register(
      "ch47", Builder.of(Ch47Entity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<Mh53Entity>> MH53 = register(
      "mh53", Builder.of(Mh53Entity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<Uh60Entity>> UH60 = register(
      "uh60", Builder.of(Uh60Entity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<Uh60MinigunEntity>> UH60_MINIGUN = register(
      "uh60_minigun", Builder.of(Uh60MinigunEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<Mh60lEntity>> MH60L = register(
      "mh60l", Builder.of(Mh60lEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<GazTigrEntity>> GAZ_TIGR = register(
      "gaz_tigr", Builder.of(GazTigrEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<GazTigrRWSEntity>> GAZ_TIGR_RWS = register(
      "gaz_tigr_rws", Builder.of(GazTigrRWSEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<GazTigrMGEntity>> GAZ_TIGR_MG = register(
      "gaz_tigr_mg", Builder.of(GazTigrMGEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<GazTigrGLEntity>> GAZ_TIGR_GL = register(
      "gaz_tigr_gl", Builder.of(GazTigrGLEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<GazTigrDualEntity>> GAZ_TIGR_DUAL = register(
      "gaz_tigr_dual", Builder.of(GazTigrDualEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<HueyEntity>> HUEY = register(
      "huey", Builder.of(HueyEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<HueyM60DoorGunsEntity>> HUEY_M60_DOOR_GUNS = register(
      "huey_m60_door_guns", Builder.of(HueyM60DoorGunsEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<HueyM60GunshipEntity>> HUEY_M60_GUNSHIP = register(
      "huey_m60_gunship", Builder.of(HueyM60GunshipEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<HueyM134DoorGunsEntity>> HUEY_M134_DOOR_GUNS = register(
      "huey_m134_door_guns",
      Builder.of(HueyM134DoorGunsEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<HueyM134GunshipEntity>> HUEY_M134_GUNSHIP = register(
      "huey_m134_gunship", Builder.of(HueyM134GunshipEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<VenomEntity>> VENOM = register(
      "venom", Builder.of(VenomEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<VenomGunshipEntity>> VENOM_GUNSHIP = register(
      "venom_gunship", Builder.of(VenomGunshipEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<VenomDoorGunsEntity>> VENOM_DOOR_GUNS = register(
      "venom_door_guns", Builder.of(VenomDoorGunsEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<NovatorEntity>> NOVATOR = register(
      "novator", Builder.of(NovatorEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<NovatorUnarmedEntity>> NOVATOR_UNARMED = register(
      "novator_unarmed", Builder.of(NovatorUnarmedEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<NovatorEntity>> NOVATOR_STUGNA = register(
      "novator_stugna", Builder.of(NovatorEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<MATVEntity>> MATV = register(
      "matv", Builder.of(MATVEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<RG33Entity>> RG_33 = register(
      "rg_33", Builder.of(RG33Entity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<EmplTowEntity>> EMPL_TOW = register(
      "empl_tow", Builder.of(EmplTowEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(0.8F, 1.4F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<EmplKornetEntity>> EMPL_KORNET = register(
      "empl_kornet", Builder.of(EmplKornetEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(0.8F, 1.4F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<StugnaLauncherEntity>> STUGNA_LAUNCHER = register(
      "stugna_launcher", Builder.of(StugnaLauncherEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(0.8F, 1.4F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<StugnaControllerEntity>> STUGNA_CONTROLLER = register(
      "stugna_controller", Builder.of(StugnaControllerEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(0.8F, 0.6F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<EmplDshkEntity>> EMPL_DSHK = register(
      "empl_dshk", Builder.of(EmplDshkEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(0.8F, 1.4F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<EmplMk19Entity>> EMPL_MK19 = register(
      "empl_mk19", Builder.of(EmplMk19Entity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(0.8F, 0.84F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<EmplAgs17Entity>> EMPL_AGS17 = register(
      "empl_ags17", Builder.of(EmplAgs17Entity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(0.8F, 0.84F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<EmplM2Entity>> EMPL_M2 = register(
      "empl_m2", Builder.of(EmplM2Entity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(0.8F, 0.84F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<EmplMg3Entity>> EMPL_MG3 = register(
      "empl_mg3", Builder.of(EmplMg3Entity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(0.8F, 0.84F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<EmplZis3Entity>> EMPL_ZIS3 = register(
      "empl_zis3", Builder.of(EmplZis3Entity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(0.8F, 0.84F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<PantsirEntity>> PANTSIR = register(
      "pantsir", Builder.of(PantsirEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(4.0F, 4.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<Brdm2Entity>> BRDM2 = register(
      "brdm2", Builder.of(Brdm2Entity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.5F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<Brdm2Entity>> BRDM2_KORNET = register(
      "brdm2_kornet", Builder.of(Brdm2Entity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.5F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<M113Entity>> M113 = m113("m113");
   public static final DeferredHolder<EntityType<?>, EntityType<M113Entity>> M113A2 = m113("m113a2");
   public static final DeferredHolder<EntityType<?>, EntityType<M113Entity>> SKIF = m113("skif");
   public static final DeferredHolder<EntityType<?>, EntityType<KomatsuLavEntity>> KOMATSU_LAV = komatsu("komatsu_lav");
   public static final DeferredHolder<EntityType<?>, EntityType<KomatsuLavEntity>> KOMATSU_LAV_SHIELD = komatsu("komatsu_lav_shield");
   public static final DeferredHolder<EntityType<?>, EntityType<KomatsuLavEntity>> KOMATSU_LAV_UNARMED = komatsu("komatsu_lav_unarmed");
   public static final DeferredHolder<EntityType<?>, EntityType<FcpMineEntity>> MINE = register(
      "mine", Builder.of(FcpMineEntity::new, MobCategory.MISC).setTrackingRange(64).setUpdateInterval(1).sized(0.5F, 0.15F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<M939Entity>> M939 = register(
      "m939", Builder.of(M939Entity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 3.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<ManHx58Entity>> MAN_HX58 = register(
      "man_hx58", Builder.of(ManHx58Entity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 3.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<ManHx58Mg3Entity>> MAN_HX58_MG3 = register(
      "man_hx58_mg3", Builder.of(ManHx58Mg3Entity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 3.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<ManHx60Entity>> MAN_HX60 = register(
      "man_hx60", Builder.of(ManHx60Entity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 3.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<GenericSuvEntity>> GENERIC_SUV = register(
      "generic_suv", Builder.of(GenericSuvEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.5F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<CivCarEntity>> BMW_E34 = register(
      "bmw_e34", Builder.of(CivCarEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<CivCarEntity>> LAND_CRUISER_80 = register(
      "land_cruiser_80", Builder.of(CivCarEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<CivCarEntity>> SUBURBAN = register(
      "suburban", Builder.of(CivCarEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<CivCarEntity>> VW_T4 = register(
      "vw_t4", Builder.of(CivCarEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<FMTV4x4Entity>> FMTV_4X4 = register(
      "fmtv_4x4", Builder.of(FMTV4x4Entity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<Kozak5Entity>> KOZAK5 = register(
      "kozak5", Builder.of(Kozak5Entity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<Kozak2m1Entity>> KOZAK2M1 = register(
      "kozak2m1", Builder.of(Kozak2m1Entity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<KozakAmbulanceEntity>> KOZAK_AMBULANCE = register(
      "kozak_ambulance", Builder.of(KozakAmbulanceEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<MATVTOWEntity>> MATV_TOW = register(
      "matv_tow", Builder.of(MATVTOWEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<MATVCrowsEntity>> MATV_CROW = register(
      "matv_crow", Builder.of(MATVCrowsEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<MATV9In1Entity>> MATV_9IN1 = register(
      "matv_9in1", Builder.of(MATV9In1Entity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<MATV9In1Entity>> MATV_MK19 = register(
      "matv_mk19", Builder.of(MATV9In1Entity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<HumveeUnarmedEntity>> DINGO = register(
      "dingo", Builder.of(HumveeUnarmedEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<HumveeUnarmedEntity>> DINGO_MG3 = register(
      "dingo_mg3", Builder.of(HumveeUnarmedEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<HumveeUnarmedEntity>> DINGO_M2 = register(
      "dingo_m2", Builder.of(HumveeUnarmedEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<HumveeUnarmedEntity>> DINGO_GMG = register(
      "dingo_gmg", Builder.of(HumveeUnarmedEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<HumveeUnarmedEntity>> TYPE73 = register(
      "type73", Builder.of(HumveeUnarmedEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<HumveeUnarmedEntity>> TYPE73_M2 = register(
      "type73_m2", Builder.of(HumveeUnarmedEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<HumveeUnarmedEntity>> HMMWV_AMBULANCE = register(
      "hmmwv_ambulance", Builder.of(HumveeUnarmedEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<HumveeUnarmedEntity>> HMMWV_ARMORED_M2 = register(
      "hmmwv_armored_m2", Builder.of(HumveeUnarmedEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<HumveeUnarmedEntity>> HMMWV_ARMORED_MK19 = register(
      "hmmwv_armored_mk19", Builder.of(HumveeUnarmedEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<HumveeUnarmedEntity>> HMMWV_ARMORED_UNARMED = register(
      "hmmwv_armored_unarmed", Builder.of(HumveeUnarmedEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<HumveeUnarmedEntity>> HMMWV_ASRAD = register(
      "hmmwv_asrad", Builder.of(HumveeUnarmedEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<HumveeUnarmedEntity>> HMMWV_AVENGER = register(
      "hmmwv_avenger", Builder.of(HumveeUnarmedEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<HumveeUnarmedEntity>> HMMWV_CARGO = register(
      "hmmwv_cargo", Builder.of(HumveeUnarmedEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<HumveeUnarmedEntity>> HMMWV_SHELTER = register(
      "hmmwv_shelter", Builder.of(HumveeUnarmedEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<HumveeUnarmedEntity>> HMMWV_SOFT_TOP = register(
      "hmmwv_soft_top", Builder.of(HumveeUnarmedEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<HumveeUnarmedEntity>> HMMWV_SOFT_TOP_NO_DOORS = register(
      "hmmwv_soft_top_no_doors",
      Builder.of(HumveeUnarmedEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<HumveeUnarmedEntity>> TOYOTA_HMV = register(
      "toyota_hmv", Builder.of(HumveeUnarmedEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<HumveeUnarmedEntity>> HMMWV_UNARMORED_M2 = register(
      "hmmwv_unarmored_m2", Builder.of(HumveeUnarmedEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<HumveeUnarmedEntity>> HMMWV_UNARMORED_M2_SHIELD = register(
      "hmmwv_unarmored_m2_shield",
      Builder.of(HumveeUnarmedEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<HumveeUnarmedEntity>> HMMWV_UNARMORED_M2_TURRET = register(
      "hmmwv_unarmored_m2_turret",
      Builder.of(HumveeUnarmedEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<HumveeUnarmedEntity>> HMMWV_UNARMORED_TOW = register(
      "hmmwv_unarmored_tow", Builder.of(HumveeUnarmedEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<HumveeUnarmedEntity>> HMMWV_UNARMORED_TOW_TURRET = register(
      "hmmwv_unarmored_tow_turret",
      Builder.of(HumveeUnarmedEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<HumveeUnarmedEntity>> HMMWV_UNARMORED_UNARMED = register(
      "hmmwv_unarmored_unarmed",
      Builder.of(HumveeUnarmedEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<HumveeUnarmedEntity>> CAIMAN = register(
      "caiman", Builder.of(HumveeUnarmedEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.5F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<HumveeUnarmedEntity>> CAIMAN_UNARMED = register(
      "caiman_unarmed", Builder.of(HumveeUnarmedEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.5F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<HumveeUnarmedEntity>> CAIMAN_POLICE = register(
      "caiman_police", Builder.of(HumveeUnarmedEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.5F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<HumveeUnarmedEntity>> CAIMAN_UPARMORED = register(
      "caiman_uparmored", Builder.of(HumveeUnarmedEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.5F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<HumveeUnarmedEntity>> CAIMAN_UPARMORED_UNARMED = register(
      "caiman_uparmored_unarmed",
      Builder.of(HumveeUnarmedEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.5F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<BTR3EEntity>> BTR3E = register(
      "btr3e", Builder.of(BTR3EEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<BTR4MV1Entity>> BTR4MV1 = register(
      "btr4mv1", Builder.of(BTR4MV1Entity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<BTR4E1Entity>> BTR4E1 = register(
      "btr4e1", Builder.of(BTR4E1Entity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<BTR4EEntity>> BTR4E = register(
      "btr4e", Builder.of(BTR4EEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<BTR82Entity>> BTR82 = register(
      "btr82", Builder.of(BTR82Entity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<BTR82ATEntity>> BTR82AT = register(
      "btr82at", Builder.of(BTR82ATEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<BTR80Entity>> BTR80 = register(
      "btr80", Builder.of(BTR80Entity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<BTR80CopeEntity>> BTR80_COPE = register(
      "btr80_cope", Builder.of(BTR80CopeEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<BTR82CopeEntity>> BTR82_COPE = register(
      "btr82_cope", Builder.of(BTR82CopeEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<FMTVEntity>> FMTV = register(
      "fmtv", Builder.of(FMTVEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<M1a1Entity>> M1A1 = register(
      "m1a1", Builder.of(M1a1Entity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<M1a1Entity>> M1A1_AIM = register(
      "m1a1_aim", Builder.of(M1a1Entity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<M1a1Entity>> M1A1_UKR = register(
      "m1a1_ukr", Builder.of(M1a1Entity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<M1a1Entity>> M1A2 = register(
      "m1a2", Builder.of(M1a1Entity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<M1a1Entity>> M1A2_TUSK1 = register(
      "m1a2_tusk1", Builder.of(M1a1Entity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<M1a1Entity>> M1A2_TUSK2 = register(
      "m1a2_tusk2", Builder.of(M1a1Entity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<Type10Entity>> TYPE10 = register(
      "type10", Builder.of(Type10Entity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<Leopard2Entity>> LEOPARD2A4 = register(
      "leopard2a4", Builder.of(Leopard2Entity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<Leopard2Entity>> LEOPARD2A4_UKR = register(
      "leopard2a4_ukr", Builder.of(Leopard2Entity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<Leopard2Entity>> LEOPARD2A6 = register(
      "leopard2a6", Builder.of(Leopard2Entity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<Leopard2Entity>> LEOPARD2A7V = register(
      "leopard2a7v", Builder.of(Leopard2Entity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<TyphoonVdvEntity>> TYPHOON_VDV = register(
      "typhoon_vdv", Builder.of(TyphoonVdvEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 3.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<TyphoonVdvUnarmedEntity>> TYPHOON_VDV_UNARMED = register(
      "typhoon_vdv_unarmed",
      Builder.of(TyphoonVdvUnarmedEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 3.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<LandRover110Entity>> LANDROVER_110 = register(
      "landrover_110", Builder.of(LandRover110Entity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.5F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<LockOnHellfireEntity>> LOCK_ON_HELLFIRE = register(
      "lock_on_hellfire",
      Builder.of(LockOnHellfireEntity::new, MobCategory.MISC)
         .setShouldReceiveVelocityUpdates(false)
         .setTrackingRange(256)
         .setUpdateInterval(1)
         .noSave()
         .fireImmune()
         .sized(0.5F, 0.5F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<HimarsMissileEntity>> HIMARS_MISSILE = register(
      "himars_missile",
      Builder.of(HimarsMissileEntity::new, MobCategory.MISC)
         .setShouldReceiveVelocityUpdates(false)
         .setTrackingRange(256)
         .setUpdateInterval(1)
         .noSave()
         .fireImmune()
         .sized(0.5F, 0.5F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<LockOn9M123Entity>> LOCK_ON_9M123 = register(
      "lock_on_9m123",
      Builder.of(LockOn9M123Entity::new, MobCategory.MISC)
         .setShouldReceiveVelocityUpdates(false)
         .setTrackingRange(256)
         .setUpdateInterval(1)
         .noSave()
         .fireImmune()
         .sized(0.5F, 0.5F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<WireGuidedHellfireEntity>> WIRE_GUIDED_HELLFIRE = register(
      "wire_guided_hellfire",
      Builder.of(WireGuidedHellfireEntity::new, MobCategory.MISC)
         .setShouldReceiveVelocityUpdates(false)
         .setTrackingRange(256)
         .setUpdateInterval(1)
         .noSave()
         .fireImmune()
         .sized(0.5F, 0.5F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<SidewinderEntity>> SIDEWINDER = register(
      "sidewinder",
      Builder.of(SidewinderEntity::new, MobCategory.MISC)
         .setShouldReceiveVelocityUpdates(false)
         .setTrackingRange(256)
         .setUpdateInterval(1)
         .noSave()
         .fireImmune()
         .sized(0.5F, 0.5F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<MalyutkaEntity>> MALYUTKA = register(
      "malyutka",
      Builder.of(MalyutkaEntity::new, MobCategory.MISC)
         .setShouldReceiveVelocityUpdates(false)
         .setTrackingRange(256)
         .setUpdateInterval(1)
         .noSave()
         .fireImmune()
         .sized(0.5F, 0.5F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<BigBirdEntity>> BIGBIRD = register(
      "bigbird", Builder.of(BigBirdEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(2.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<WolfEntity>> T14_ARMATA = register(
      "t14_armata", Builder.of(WolfEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(0.5F, 0.5F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<M109Entity>> M109 = register(
      "m109", Builder.of(M109Entity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<MstaEntity>> MSTA = register(
      "msta", Builder.of(MstaEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(4.0F, 3.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<VenaEntity>> VENA = register(
      "2s31", Builder.of(VenaEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.4F, 2.3F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<MI17Entity>> MI17 = register(
      "mi17", Builder.of(MI17Entity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<MI8Entity>> MI8 = register(
      "mi8", Builder.of(MI8Entity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<MI17DoorGunsEntity>> MI17_DOOR_GUNS = register(
      "mi17_door_guns", Builder.of(MI17DoorGunsEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<MI8DoorGunsEntity>> MI8_DOOR_GUNS = register(
      "mi8_door_guns", Builder.of(MI8DoorGunsEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<MI8MTVEntity>> MI8_MTV = register(
      "mi8_mtv", Builder.of(MI8MTVEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<MI8AMTShEntity>> MI8_AMTSH = register(
      "mi8_amtsh", Builder.of(MI8AMTShEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<JohnDeereEntity>> JOHN_DEERE = register(
      "john_deere", Builder.of(JohnDeereEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(2.0F, 3.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<CombineEntity>> COMBINE = register(
      "combine", Builder.of(CombineEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(2.0F, 3.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<SeederEntity>> SEEDER = register(
      "seeder", Builder.of(SeederEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(4.0F, 3.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<CultivatorEntity>> CULTIVATOR = register(
      "cultivator", Builder.of(CultivatorEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(4.0F, 3.0F)
   );
   public static final DeferredHolder<EntityType<?>, EntityType<ExampleTrailerEntity>> EXAMPLE_TRAILER = register(
      "example_trailer", Builder.of(ExampleTrailerEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(5.0F, 3.0F)
   );

   private static <T extends Entity> DeferredHolder<EntityType<?>, EntityType<T>> register(String name, Builder<T> entityTypeBuilder) {
      return ENTITY_TYPES.register(name, () -> entityTypeBuilder.build("fcp:" + name));
   }

   private static DeferredHolder<EntityType<?>, EntityType<T90MEntity>> t90m(String name) {
      return register(name, Builder.of(T90MEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F));
   }

   private static DeferredHolder<EntityType<?>, EntityType<BradleyEntity>> bradley(String name) {
      return register(name, Builder.of(BradleyEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F));
   }

   private static DeferredHolder<EntityType<?>, EntityType<M113Entity>> m113(String name) {
      return register(name, Builder.of(M113Entity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(3.0F, 2.0F));
   }

   private static DeferredHolder<EntityType<?>, EntityType<KomatsuLavEntity>> komatsu(String name) {
      return register(name, Builder.of(KomatsuLavEntity::new, MobCategory.MISC).setTrackingRange(512).setUpdateInterval(1).fireImmune().sized(2.5F, 2.0F));
   }

   public static void register(IEventBus eventBus) {
      ENTITY_TYPES.register(eventBus);
   }
}

package me.moonscenty.thaumicrekindled.registry;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.entity.AngryZombie;
import me.moonscenty.thaumicrekindled.entity.FireBat;
import me.moonscenty.thaumicrekindled.entity.FuriousZombie;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import me.moonscenty.thaumicrekindled.wand.spell.Ember;
import me.moonscenty.thaumicrekindled.wand.spell.FireOrb;
import me.moonscenty.thaumicrekindled.wand.spell.ShockOrb;
import me.moonscenty.thaumicrekindled.wand.spell.FrostShard;
import me.moonscenty.thaumicrekindled.wand.spell.PrimalOrb;
import me.moonscenty.thaumicrekindled.wand.spell.PechBlast;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.ENTITY_TYPE, ThaumicRekindled.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.thaumicrekindled.entity.AspectOrb>> ASPECT_ORB =
            ENTITIES.register("aspect_orb", () -> EntityType.Builder
                    .<me.moonscenty.thaumicrekindled.entity.AspectOrb>of(me.moonscenty.thaumicrekindled.entity.AspectOrb::new,
                            MobCategory.MISC)
                    .sized(0.125F, 0.125F)
                    .clientTrackingRange(6)
                    .updateInterval(20)
                    .noSummon()
                    .build("aspect_orb"));



    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.thaumicrekindled.entity.SpecialItem>>
            SPECIAL_ITEM = ENTITIES.register("special_item", () -> EntityType.Builder
                    .<me.moonscenty.thaumicrekindled.entity.SpecialItem>of(me.moonscenty.thaumicrekindled.entity.SpecialItem::new,
                            MobCategory.MISC)
                    .sized(0.25F, 0.25F)
                    .eyeHeight(0.2125F)
                    .clientTrackingRange(6)
                    .updateInterval(20)
                    .noSummon()
                    .build("special_item"));
    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.thaumicrekindled.entity.PermanentItem>>
            PERMANENT_ITEM = ENTITIES.register("permanent_item", () -> EntityType.Builder
                    .<me.moonscenty.thaumicrekindled.entity.PermanentItem>of(me.moonscenty.thaumicrekindled.entity.PermanentItem::new,
                            MobCategory.MISC)
                    .sized(0.25F, 0.25F)
                    .eyeHeight(0.2125F)
                    .clientTrackingRange(6)
                    .updateInterval(20)
                    .noSummon()
                    .build("permanent_item"));
    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.thaumicrekindled.entity.FollowingItem>>
            FOLLOWING_ITEM = ENTITIES.register("following_item", () -> EntityType.Builder
                    .<me.moonscenty.thaumicrekindled.entity.FollowingItem>of(me.moonscenty.thaumicrekindled.entity.FollowingItem::new,
                            MobCategory.MISC)
                    .sized(0.25F, 0.25F)
                    .eyeHeight(0.2125F)
                    .clientTrackingRange(4)
                    .updateInterval(20)
                    .noSummon()
                    .build("following_item"));

    public static final DeferredHolder<EntityType<?>, EntityType<PechBlast>> PECH_BLAST =
            ENTITIES.register("pech_blast", () -> EntityType.Builder
                    .<PechBlast>of(PechBlast::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .noSummon()
                    .build("pech_blast"));


    public static final DeferredHolder<EntityType<?>, EntityType<Ember>> EMBER =
            ENTITIES.register("ember", () -> EntityType.Builder
                    .<Ember>of(Ember::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .noSummon()
                    .build("ember"));

    public static final DeferredHolder<EntityType<?>, EntityType<FrostShard>> FROST_SHARD =
            ENTITIES.register("frost_shard", () -> EntityType.Builder
                    .<FrostShard>of(FrostShard::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .noSummon()
                    .build("frost_shard"));


    public static final DeferredHolder<EntityType<?>, EntityType<PrimalOrb>> PRIMAL_ORB =
            ENTITIES.register("primal_orb", () -> EntityType.Builder
                    .<PrimalOrb>of(PrimalOrb::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F)
                    .clientTrackingRange(8)
                    .updateInterval(4)
                    .noSummon()
                    .build("primal_orb"));

    public static final DeferredHolder<EntityType<?>, EntityType<FireOrb>> FIRE_ORB =
            ENTITIES.register("fire_orb", () -> EntityType.Builder
                    .<FireOrb>of(FireOrb::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F)
                    .clientTrackingRange(8)
                    .updateInterval(4)
                    .noSummon()
                    .build("fire_orb"));

    public static final DeferredHolder<EntityType<?>, EntityType<ShockOrb>> SHOCK_ORB =
            ENTITIES.register("shock_orb", () -> EntityType.Builder
                    .<ShockOrb>of(ShockOrb::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F)
                    .clientTrackingRange(8)
                    .updateInterval(4)
                    .noSummon()
                    .build("shock_orb"));



    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.thaumicrekindled.entity.boss.EldritchWarden>> ELDRITCH_WARDEN =
            ENTITIES.register("eldritch_warden", () -> EntityType.Builder
                    .<me.moonscenty.thaumicrekindled.entity.boss.EldritchWarden>of(me.moonscenty.thaumicrekindled.entity.boss.EldritchWarden::new, MobCategory.MONSTER)
                    .sized(1.5F, 3.5F).eyeHeight(3.1F).clientTrackingRange(10).updateInterval(3)
                    .build("eldritch_warden"));
    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.thaumicrekindled.entity.boss.EldritchGolem>> ELDRITCH_GOLEM =
            ENTITIES.register("eldritch_golem", () -> EntityType.Builder
                    .<me.moonscenty.thaumicrekindled.entity.boss.EldritchGolem>of(me.moonscenty.thaumicrekindled.entity.boss.EldritchGolem::new, MobCategory.MONSTER)
                    .sized(1.75F, 3.5F).eyeHeight(3.0F).fireImmune().clientTrackingRange(10).updateInterval(3)
                    .build("eldritch_golem"));
    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.thaumicrekindled.entity.boss.CultistLeader>> CULTIST_LEADER =
            ENTITIES.register("cultist_leader", () -> EntityType.Builder
                    .<me.moonscenty.thaumicrekindled.entity.boss.CultistLeader>of(me.moonscenty.thaumicrekindled.entity.boss.CultistLeader::new, MobCategory.MONSTER)
                    .sized(0.75F, 2.25F).clientTrackingRange(10).updateInterval(3)
                    .build("cultist_leader"));
    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.thaumicrekindled.entity.boss.CultistPortal>> CULTIST_PORTAL =
            ENTITIES.register("cultist_portal", () -> EntityType.Builder
                    .<me.moonscenty.thaumicrekindled.entity.boss.CultistPortal>of(me.moonscenty.thaumicrekindled.entity.boss.CultistPortal::new, MobCategory.MONSTER)
                    .sized(1.5F, 3.0F).fireImmune().clientTrackingRange(10).updateInterval(20)
                    .build("cultist_portal"));
    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.thaumicrekindled.entity.boss.TaintacleGiant>> TAINTACLE_GIANT =
            ENTITIES.register("taintacle_giant", () -> EntityType.Builder
                    .<me.moonscenty.thaumicrekindled.entity.boss.TaintacleGiant>of(me.moonscenty.thaumicrekindled.entity.boss.TaintacleGiant::new, MobCategory.MONSTER)
                    .sized(1.1F, 6.0F).clientTrackingRange(12).updateInterval(3)
                    .build("taintacle_giant"));


    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.thaumicrekindled.entity.ThrownAlumentum>> ALUMENTUM =
            ENTITIES.register("alumentum", () -> EntityType.Builder
                    .<me.moonscenty.thaumicrekindled.entity.ThrownAlumentum>of(
                            me.moonscenty.thaumicrekindled.entity.ThrownAlumentum::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build("alumentum"));

    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.thaumicrekindled.entity.ThrownTaintBottle>> TAINT_BOTTLE =
            ENTITIES.register("bottle_taint", () -> EntityType.Builder
                    .<me.moonscenty.thaumicrekindled.entity.ThrownTaintBottle>of(
                            me.moonscenty.thaumicrekindled.entity.ThrownTaintBottle::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build("bottle_taint"));

    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.thaumicrekindled.entity.PrimalArrow>> PRIMAL_ARROW =
            ENTITIES.register("primal_arrow", () -> EntityType.Builder
                    .<me.moonscenty.thaumicrekindled.entity.PrimalArrow>of(me.moonscenty.thaumicrekindled.entity.PrimalArrow::new,
                            MobCategory.MISC)
                    .sized(0.5F, 0.5F)
                    .eyeHeight(0.13F)
                    .clientTrackingRange(4)
                    .updateInterval(20)
                    .build("primal_arrow"));

    public static final DeferredHolder<EntityType<?>, EntityType<FireBat>> FIRE_BAT =
            ENTITIES.register("firebat", () -> EntityType.Builder
                    .<FireBat>of(FireBat::new, MobCategory.MONSTER)
                    .sized(0.5F, 0.9F)
                    .fireImmune()
                    .clientTrackingRange(8)
                    .updateInterval(3)
                    .build("firebat"));

    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.thaumicrekindled.entity.Wisp>> WISP =
            ENTITIES.register("wisp", () -> EntityType.Builder
                    .<me.moonscenty.thaumicrekindled.entity.Wisp>of(me.moonscenty.thaumicrekindled.entity.Wisp::new,
                            MobCategory.MONSTER)
                    .sized(0.9F, 0.9F)
                    .clientTrackingRange(8)
                    .updateInterval(3)
                    .build("wisp"));

    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.thaumicrekindled.entity.Pech>> PECH =
            ENTITIES.register("pech", () -> EntityType.Builder
                    .<me.moonscenty.thaumicrekindled.entity.Pech>of(me.moonscenty.thaumicrekindled.entity.Pech::new,
                            MobCategory.MONSTER)
                    .sized(0.6F, 1.8F)
                    .eyeHeight(1.188F)
                    .clientTrackingRange(8)
                    .build("pech"));

    // original tracks golems 64 blocks out, every 3 ticks
    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.thaumicrekindled.entity.golem.GolemDart>> GOLEM_DART =
            ENTITIES.register("golem_dart", () -> EntityType.Builder
                    .<me.moonscenty.thaumicrekindled.entity.golem.GolemDart>of(me.moonscenty.thaumicrekindled.entity.golem.GolemDart::new,
                            MobCategory.MISC)
                    .sized(0.5F, 0.5F)
                    .clientTrackingRange(4)
                    .updateInterval(20)
                    .build("golem_dart"));
    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.thaumicrekindled.entity.golem.TravelingTrunk>>
            TRAVELING_TRUNK = ENTITIES.register("traveling_trunk", () -> EntityType.Builder
                    .<me.moonscenty.thaumicrekindled.entity.golem.TravelingTrunk>of(
                            me.moonscenty.thaumicrekindled.entity.golem.TravelingTrunk::new, MobCategory.MISC)
                    .sized(0.8F, 0.8F)
                    .fireImmune()
                    .clientTrackingRange(4)
                    .updateInterval(3)
                    .build("traveling_trunk"));
    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.thaumicrekindled.entity.golem.GolemBobber>> GOLEM_BOBBER =
            ENTITIES.register("golem_bobber", () -> EntityType.Builder
                    .<me.moonscenty.thaumicrekindled.entity.golem.GolemBobber>of(me.moonscenty.thaumicrekindled.entity.golem.GolemBobber::new,
                            MobCategory.MISC)
                    .sized(0.25F, 0.25F)
                    .noSave()
                    .noSummon()
                    .clientTrackingRange(4)
                    .updateInterval(64)
                    .setShouldReceiveVelocityUpdates(false)
                    .build("golem_bobber"));
    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.thaumicrekindled.entity.golem.Golem>> GOLEM =
            ENTITIES.register("golem", () -> EntityType.Builder
                    .<me.moonscenty.thaumicrekindled.entity.golem.Golem>of(me.moonscenty.thaumicrekindled.entity.golem.Golem::new,
                            MobCategory.MISC)
                    .sized(0.4F, 0.95F)
                    .clientTrackingRange(4)
                    .updateInterval(3)
                    .build("golem"));

    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.thaumicrekindled.entity.TaintCrawler>>
            TAINT_CRAWLER = ENTITIES.register("taint_crawler", () -> EntityType.Builder
                    .<me.moonscenty.thaumicrekindled.entity.TaintCrawler>of(me.moonscenty.thaumicrekindled.entity.TaintCrawler::new,
                            MobCategory.MONSTER)
                    .sized(0.4F, 0.3F)
                    .eyeHeight(0.1F)
                    .clientTrackingRange(8)
                    .build("taint_crawler"));
    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.thaumicrekindled.entity.TaintSwarm>>
            TAINT_SWARM = ENTITIES.register("taint_swarm", () -> EntityType.Builder
                    .<me.moonscenty.thaumicrekindled.entity.TaintSwarm>of(me.moonscenty.thaumicrekindled.entity.TaintSwarm::new,
                            MobCategory.MONSTER)
                    .sized(2.0F, 2.0F)
                    .clientTrackingRange(8)
                    .updateInterval(3)
                    .build("taint_swarm"));
    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.thaumicrekindled.entity.TaintSpore>>
            TAINT_SPORE = ENTITIES.register("taint_spore", () -> EntityType.Builder
                    .<me.moonscenty.thaumicrekindled.entity.TaintSpore>of(me.moonscenty.thaumicrekindled.entity.TaintSpore::new,
                            MobCategory.MONSTER)
                    .sized(0.5F, 0.5F)
                    .clientTrackingRange(4)
                    .updateInterval(20)
                    .build("taint_spore"));
    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.thaumicrekindled.entity.TaintSporeSwarmer>>
            TAINT_SPORE_SWARMER = ENTITIES.register("taint_spore_swarmer", () -> EntityType.Builder
                    .<me.moonscenty.thaumicrekindled.entity.TaintSporeSwarmer>of(
                            me.moonscenty.thaumicrekindled.entity.TaintSporeSwarmer::new, MobCategory.MONSTER)
                    .sized(1.0F, 1.0F)
                    .clientTrackingRange(4)
                    .updateInterval(20)
                    .build("taint_spore_swarmer"));
    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.thaumicrekindled.entity.Taintacle>>
            TAINTACLE = ENTITIES.register("taintacle", () -> EntityType.Builder
                    .<me.moonscenty.thaumicrekindled.entity.Taintacle>of(me.moonscenty.thaumicrekindled.entity.Taintacle::new,
                            MobCategory.MONSTER)
                    .sized(0.66F, 3.0F)
                    .clientTrackingRange(8)
                    .build("taintacle"));
    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.thaumicrekindled.entity.TaintacleTiny>>
            TAINTACLE_TINY = ENTITIES.register("taintacle_tiny", () -> EntityType.Builder
                    .<me.moonscenty.thaumicrekindled.entity.TaintacleTiny>of(
                            me.moonscenty.thaumicrekindled.entity.TaintacleTiny::new, MobCategory.MONSTER)
                    .sized(0.22F, 1.0F)
                    .clientTrackingRange(8)
                    .noSummon()
                    .build("taintacle_tiny"));

    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.thaumicrekindled.entity.TaintedCow>>
            TAINTED_COW = ENTITIES.register("tainted_cow", () -> EntityType.Builder
                    .<me.moonscenty.thaumicrekindled.entity.TaintedCow>of(me.moonscenty.thaumicrekindled.entity.TaintedCow::new,
                            MobCategory.MONSTER)
                    .sized(0.9F, 1.3F)
                    .clientTrackingRange(8)
                    .build("tainted_cow"));
    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.thaumicrekindled.entity.TaintedPig>>
            TAINTED_PIG = ENTITIES.register("tainted_pig", () -> EntityType.Builder
                    .<me.moonscenty.thaumicrekindled.entity.TaintedPig>of(me.moonscenty.thaumicrekindled.entity.TaintedPig::new,
                            MobCategory.MONSTER)
                    .sized(0.9F, 0.9F)
                    .clientTrackingRange(8)
                    .build("tainted_pig"));
    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.thaumicrekindled.entity.TaintedChicken>>
            TAINTED_CHICKEN = ENTITIES.register("tainted_chicken", () -> EntityType.Builder
                    .<me.moonscenty.thaumicrekindled.entity.TaintedChicken>of(me.moonscenty.thaumicrekindled.entity.TaintedChicken::new,
                            MobCategory.MONSTER)
                    .sized(0.5F, 0.8F)
                    .clientTrackingRange(8)
                    .build("tainted_chicken"));
    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.thaumicrekindled.entity.TaintedSheep>>
            TAINTED_SHEEP = ENTITIES.register("tainted_sheep", () -> EntityType.Builder
                    .<me.moonscenty.thaumicrekindled.entity.TaintedSheep>of(me.moonscenty.thaumicrekindled.entity.TaintedSheep::new,
                            MobCategory.MONSTER)
                    .sized(0.9F, 1.3F)
                    .clientTrackingRange(8)
                    .build("tainted_sheep"));
    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.thaumicrekindled.entity.TaintedCreeper>>
            TAINTED_CREEPER = ENTITIES.register("tainted_creeper", () -> EntityType.Builder
                    .<me.moonscenty.thaumicrekindled.entity.TaintedCreeper>of(me.moonscenty.thaumicrekindled.entity.TaintedCreeper::new,
                            MobCategory.MONSTER)
                    .sized(0.6F, 1.8F)
                    .clientTrackingRange(8)
                    .build("tainted_creeper"));
    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.thaumicrekindled.entity.TaintedVillager>>
            TAINTED_VILLAGER = ENTITIES.register("tainted_villager", () -> EntityType.Builder
                    .<me.moonscenty.thaumicrekindled.entity.TaintedVillager>of(
                            me.moonscenty.thaumicrekindled.entity.TaintedVillager::new,
                            MobCategory.MONSTER)
                    .sized(0.6F, 1.8F)
                    .clientTrackingRange(8)
                    .build("tainted_villager"));
    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.thaumicrekindled.entity.ThaumicSlime>>
            THAUMIC_SLIME = ENTITIES.register("thaumic_slime", () -> EntityType.Builder
                    .<me.moonscenty.thaumicrekindled.entity.ThaumicSlime>of(me.moonscenty.thaumicrekindled.entity.ThaumicSlime::new,
                            MobCategory.MONSTER)
                    .sized(0.52F, 0.52F)
                    .eyeHeight(0.325F)
                    .clientTrackingRange(10)
                    .build("thaumic_slime"));

    public static final DeferredHolder<EntityType<?>, EntityType<AngryZombie>> ANGRY_ZOMBIE =
            ENTITIES.register("angry_zombie", () -> EntityType.Builder
                    .<AngryZombie>of(AngryZombie::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.95F)
                    .eyeHeight(1.74F)
                    .passengerAttachments(2.0125F)
                    .ridingOffset(-0.7F)
                    .clientTrackingRange(8)
                    .build("angry_zombie"));

    public static final DeferredHolder<EntityType<?>, EntityType<FuriousZombie>> FURIOUS_ZOMBIE =
            ENTITIES.register("furious_zombie", () -> EntityType.Builder
                    .<FuriousZombie>of(FuriousZombie::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.95F)
                    .eyeHeight(1.74F)
                    .passengerAttachments(2.0125F)
                    .ridingOffset(-0.7F)
                    .clientTrackingRange(8)
                    .build("furious_zombie"));



    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.thaumicrekindled.entity.cult.CultistKnight>>
            CULTIST_KNIGHT = ENTITIES.register("cultist_knight", () -> EntityType.Builder
                    .<me.moonscenty.thaumicrekindled.entity.cult.CultistKnight>of(
                            me.moonscenty.thaumicrekindled.entity.cult.CultistKnight::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.8F)
                    .clientTrackingRange(8)
                    .build("cultist_knight"));
    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.thaumicrekindled.entity.cult.CultistCleric>>
            CULTIST_CLERIC = ENTITIES.register("cultist_cleric", () -> EntityType.Builder
                    .<me.moonscenty.thaumicrekindled.entity.cult.CultistCleric>of(
                            me.moonscenty.thaumicrekindled.entity.cult.CultistCleric::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.8F)
                    .clientTrackingRange(8)
                    .build("cultist_cleric"));
    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.thaumicrekindled.entity.EldritchCrab>>
            ELDRITCH_CRAB = ENTITIES.register("eldritch_crab", () -> EntityType.Builder
                    .<me.moonscenty.thaumicrekindled.entity.EldritchCrab>of(
                            me.moonscenty.thaumicrekindled.entity.EldritchCrab::new, MobCategory.MONSTER)
                    .sized(0.8F, 0.6F)
                    .clientTrackingRange(8)
                    .build("eldritch_crab"));
    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.thaumicrekindled.entity.InhabitedZombie>>
            INHABITED_ZOMBIE = ENTITIES.register("inhabited_zombie", () -> EntityType.Builder
                    .<me.moonscenty.thaumicrekindled.entity.InhabitedZombie>of(
                            me.moonscenty.thaumicrekindled.entity.InhabitedZombie::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.95F)
                    .eyeHeight(1.74F)
                    .passengerAttachments(2.0125F)
                    .ridingOffset(-0.7F)
                    .clientTrackingRange(8)
                    .build("inhabited_zombie"));

    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.thaumicrekindled.entity.EldritchGuardian>>
            ELDRITCH_GUARDIAN = ENTITIES.register("eldritch_guardian", () -> EntityType.Builder
                    .<me.moonscenty.thaumicrekindled.entity.EldritchGuardian>of(
                            me.moonscenty.thaumicrekindled.entity.EldritchGuardian::new, MobCategory.MONSTER)
                    .sized(0.8F, 2.25F)
                    .eyeHeight(2.1F)
                    .clientTrackingRange(8)
                    .build("eldritch_guardian"));
    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.thaumicrekindled.entity.MindSpider>>
            MIND_SPIDER = ENTITIES.register("mind_spider", () -> EntityType.Builder
                    .<me.moonscenty.thaumicrekindled.entity.MindSpider>of(
                            me.moonscenty.thaumicrekindled.entity.MindSpider::new, MobCategory.MONSTER)
                    .sized(0.3F, 0.3F)
                    .eyeHeight(0.25F)
                    .clientTrackingRange(8)
                    .build("mind_spider"));
    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.thaumicrekindled.entity.EldritchOrb>>
            ELDRITCH_ORB = ENTITIES.register("eldritch_orb", () -> EntityType.Builder
                    .<me.moonscenty.thaumicrekindled.entity.EldritchOrb>of(
                            me.moonscenty.thaumicrekindled.entity.EldritchOrb::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F)
                    .clientTrackingRange(8)
                    .updateInterval(10)
                    .noSummon()
                    .build("eldritch_orb"));

    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.thaumicrekindled.entity.cult.GolemOrb>>
            GOLEM_ORB = ENTITIES.register("golem_orb", () -> EntityType.Builder
                    .<me.moonscenty.thaumicrekindled.entity.cult.GolemOrb>of(
                            me.moonscenty.thaumicrekindled.entity.cult.GolemOrb::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F)
                    .clientTrackingRange(8)
                    .updateInterval(3)
                    .noSummon()
                    .build("golem_orb"));

    public static void attributes(EntityAttributeCreationEvent event) {
        event.put(ELDRITCH_WARDEN.get(), me.moonscenty.thaumicrekindled.entity.boss.EldritchWarden.attributes().build());
        event.put(ELDRITCH_GOLEM.get(), me.moonscenty.thaumicrekindled.entity.boss.EldritchGolem.attributes().build());
        event.put(CULTIST_LEADER.get(), me.moonscenty.thaumicrekindled.entity.boss.CultistLeader.attributes().build());
        event.put(CULTIST_PORTAL.get(), me.moonscenty.thaumicrekindled.entity.boss.CultistPortal.attributes().build());
        event.put(TAINTACLE_GIANT.get(), me.moonscenty.thaumicrekindled.entity.boss.TaintacleGiant.attributes().build());
        event.put(CULTIST_KNIGHT.get(), me.moonscenty.thaumicrekindled.entity.cult.CultistKnight.attributes().build());
        event.put(ELDRITCH_CRAB.get(), me.moonscenty.thaumicrekindled.entity.EldritchCrab.attributes().build());
        event.put(ELDRITCH_GUARDIAN.get(), me.moonscenty.thaumicrekindled.entity.EldritchGuardian.attributes().build());
        event.put(MIND_SPIDER.get(), me.moonscenty.thaumicrekindled.entity.MindSpider.attributes().build());
        event.put(INHABITED_ZOMBIE.get(), me.moonscenty.thaumicrekindled.entity.InhabitedZombie.attributes().build());
        event.put(CULTIST_CLERIC.get(), me.moonscenty.thaumicrekindled.entity.cult.CultistCleric.attributes().build());
        event.put(FIRE_BAT.get(), FireBat.attributes().build());
        event.put(WISP.get(), me.moonscenty.thaumicrekindled.entity.Wisp.attributes().build());
        event.put(PECH.get(), me.moonscenty.thaumicrekindled.entity.Pech.attributes().build());
        event.put(GOLEM.get(), me.moonscenty.thaumicrekindled.entity.golem.Golem.attributes().build());
        event.put(TRAVELING_TRUNK.get(), me.moonscenty.thaumicrekindled.entity.golem.TravelingTrunk.attributes().build());
        event.put(TAINT_CRAWLER.get(), me.moonscenty.thaumicrekindled.entity.TaintCrawler.attributes().build());
        event.put(TAINT_SWARM.get(), me.moonscenty.thaumicrekindled.entity.TaintSwarm.attributes().build());
        event.put(TAINT_SPORE.get(), me.moonscenty.thaumicrekindled.entity.TaintSpore.attributes().build());
        event.put(TAINT_SPORE_SWARMER.get(), me.moonscenty.thaumicrekindled.entity.TaintSporeSwarmer.attributes().build());
        event.put(TAINTACLE.get(), me.moonscenty.thaumicrekindled.entity.Taintacle.attributes().build());
        event.put(TAINTACLE_TINY.get(), me.moonscenty.thaumicrekindled.entity.TaintacleTiny.attributes().build());
        event.put(TAINTED_COW.get(), me.moonscenty.thaumicrekindled.entity.TaintedCow.attributes().build());
        event.put(TAINTED_PIG.get(), me.moonscenty.thaumicrekindled.entity.TaintedPig.attributes().build());
        event.put(TAINTED_CHICKEN.get(), me.moonscenty.thaumicrekindled.entity.TaintedChicken.attributes().build());
        event.put(TAINTED_SHEEP.get(), me.moonscenty.thaumicrekindled.entity.TaintedSheep.attributes().build());
        event.put(TAINTED_CREEPER.get(), me.moonscenty.thaumicrekindled.entity.TaintedCreeper.attributes().build());
        event.put(TAINTED_VILLAGER.get(), me.moonscenty.thaumicrekindled.entity.TaintedVillager.attributes().build());
        event.put(THAUMIC_SLIME.get(), me.moonscenty.thaumicrekindled.entity.ThaumicSlime.attributes().build());
        event.put(ANGRY_ZOMBIE.get(), AngryZombie.attributes().build());
        event.put(FURIOUS_ZOMBIE.get(), FuriousZombie.attributes().build());
    }

    public static void spawnPlacements(RegisterSpawnPlacementsEvent event) {
        event.register(INHABITED_ZOMBIE.get(), SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, me.moonscenty.thaumicrekindled.entity.InhabitedZombie::checkSpawnRules,
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ELDRITCH_GUARDIAN.get(), SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                when(me.moonscenty.thaumicrekindled.ThaumicRekindledConfig.SPAWN_ELDER_CREATURES, me.moonscenty.thaumicrekindled.entity.EldritchGuardian::checkSpawnRules),
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ELDRITCH_CRAB.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Monster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ANGRY_ZOMBIE.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                when(me.moonscenty.thaumicrekindled.ThaumicRekindledConfig.SPAWN_ANGRY_ZOMBIES, Monster::checkMonsterSpawnRules), RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(FURIOUS_ZOMBIE.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Monster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(FIRE_BAT.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                when(me.moonscenty.thaumicrekindled.ThaumicRekindledConfig.SPAWN_FIRE_BATS, FireBat::checkSpawnRules), RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(WISP.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                when(me.moonscenty.thaumicrekindled.ThaumicRekindledConfig.SPAWN_WISPS, me.moonscenty.thaumicrekindled.entity.Wisp::checkSpawnRules), RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(PECH.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                when(me.moonscenty.thaumicrekindled.ThaumicRekindledConfig.SPAWN_PECHS, me.moonscenty.thaumicrekindled.entity.Pech::checkSpawnRules), RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(TAINTACLE.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                when(me.moonscenty.thaumicrekindled.ThaumicRekindledConfig.SPAWN_TAINTACLES, me.moonscenty.thaumicrekindled.entity.Taintacle::checkSpawnRules),
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }

    // original spawn_* switches took the creature off the spawn lists, so only natural spawning stops
    private static <T extends net.minecraft.world.entity.Entity> net.minecraft.world.entity.SpawnPlacements.SpawnPredicate<T> when(
            java.util.function.Supplier<Boolean> on, net.minecraft.world.entity.SpawnPlacements.SpawnPredicate<T> rule) {
        return (type, level, why, pos, random) -> (on.get() || why != net.minecraft.world.entity.MobSpawnType.NATURAL
                && why != net.minecraft.world.entity.MobSpawnType.CHUNK_GENERATION) && rule.test(type, level, why, pos, random);
    }

    private ModEntities() {
    }
}

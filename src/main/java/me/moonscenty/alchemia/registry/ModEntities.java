package me.moonscenty.alchemia.registry;

import me.moonscenty.alchemia.Alchemia;
import me.moonscenty.alchemia.entity.AngryZombie;
import me.moonscenty.alchemia.entity.FireBat;
import me.moonscenty.alchemia.entity.FuriousZombie;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import me.moonscenty.alchemia.wand.spell.Ember;
import me.moonscenty.alchemia.wand.spell.FireOrb;
import me.moonscenty.alchemia.wand.spell.ShockOrb;
import me.moonscenty.alchemia.wand.spell.FrostShard;
import me.moonscenty.alchemia.wand.spell.PrimalOrb;
import me.moonscenty.alchemia.wand.spell.PechBlast;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.ENTITY_TYPE, Alchemia.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.alchemia.entity.AspectOrb>> ASPECT_ORB =
            ENTITIES.register("aspect_orb", () -> EntityType.Builder
                    .<me.moonscenty.alchemia.entity.AspectOrb>of(me.moonscenty.alchemia.entity.AspectOrb::new,
                            MobCategory.MISC)
                    .sized(0.125F, 0.125F)
                    .clientTrackingRange(6)
                    .updateInterval(20)
                    .noSummon()
                    .build("aspect_orb"));



    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.alchemia.entity.SpecialItem>>
            SPECIAL_ITEM = ENTITIES.register("special_item", () -> EntityType.Builder
                    .<me.moonscenty.alchemia.entity.SpecialItem>of(me.moonscenty.alchemia.entity.SpecialItem::new,
                            MobCategory.MISC)
                    .sized(0.25F, 0.25F)
                    .eyeHeight(0.2125F)
                    .clientTrackingRange(6)
                    .updateInterval(20)
                    .noSummon()
                    .build("special_item"));
    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.alchemia.entity.PermanentItem>>
            PERMANENT_ITEM = ENTITIES.register("permanent_item", () -> EntityType.Builder
                    .<me.moonscenty.alchemia.entity.PermanentItem>of(me.moonscenty.alchemia.entity.PermanentItem::new,
                            MobCategory.MISC)
                    .sized(0.25F, 0.25F)
                    .eyeHeight(0.2125F)
                    .clientTrackingRange(6)
                    .updateInterval(20)
                    .noSummon()
                    .build("permanent_item"));
    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.alchemia.entity.FollowingItem>>
            FOLLOWING_ITEM = ENTITIES.register("following_item", () -> EntityType.Builder
                    .<me.moonscenty.alchemia.entity.FollowingItem>of(me.moonscenty.alchemia.entity.FollowingItem::new,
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



    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.alchemia.entity.boss.EldritchWarden>> ELDRITCH_WARDEN =
            ENTITIES.register("eldritch_warden", () -> EntityType.Builder
                    .<me.moonscenty.alchemia.entity.boss.EldritchWarden>of(me.moonscenty.alchemia.entity.boss.EldritchWarden::new, MobCategory.MONSTER)
                    .sized(1.5F, 3.5F).eyeHeight(3.1F).clientTrackingRange(10).updateInterval(3)
                    .build("eldritch_warden"));
    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.alchemia.entity.boss.EldritchGolem>> ELDRITCH_GOLEM =
            ENTITIES.register("eldritch_golem", () -> EntityType.Builder
                    .<me.moonscenty.alchemia.entity.boss.EldritchGolem>of(me.moonscenty.alchemia.entity.boss.EldritchGolem::new, MobCategory.MONSTER)
                    .sized(1.75F, 3.5F).eyeHeight(3.0F).fireImmune().clientTrackingRange(10).updateInterval(3)
                    .build("eldritch_golem"));
    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.alchemia.entity.boss.CultistLeader>> CULTIST_LEADER =
            ENTITIES.register("cultist_leader", () -> EntityType.Builder
                    .<me.moonscenty.alchemia.entity.boss.CultistLeader>of(me.moonscenty.alchemia.entity.boss.CultistLeader::new, MobCategory.MONSTER)
                    .sized(0.75F, 2.25F).clientTrackingRange(10).updateInterval(3)
                    .build("cultist_leader"));
    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.alchemia.entity.boss.CultistPortal>> CULTIST_PORTAL =
            ENTITIES.register("cultist_portal", () -> EntityType.Builder
                    .<me.moonscenty.alchemia.entity.boss.CultistPortal>of(me.moonscenty.alchemia.entity.boss.CultistPortal::new, MobCategory.MONSTER)
                    .sized(1.5F, 3.0F).fireImmune().clientTrackingRange(10).updateInterval(20)
                    .build("cultist_portal"));
    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.alchemia.entity.boss.TaintacleGiant>> TAINTACLE_GIANT =
            ENTITIES.register("taintacle_giant", () -> EntityType.Builder
                    .<me.moonscenty.alchemia.entity.boss.TaintacleGiant>of(me.moonscenty.alchemia.entity.boss.TaintacleGiant::new, MobCategory.MONSTER)
                    .sized(1.1F, 6.0F).clientTrackingRange(12).updateInterval(3)
                    .build("taintacle_giant"));


    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.alchemia.entity.ThrownAlumentum>> ALUMENTUM =
            ENTITIES.register("alumentum", () -> EntityType.Builder
                    .<me.moonscenty.alchemia.entity.ThrownAlumentum>of(
                            me.moonscenty.alchemia.entity.ThrownAlumentum::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build("alumentum"));

    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.alchemia.entity.ThrownTaintBottle>> TAINT_BOTTLE =
            ENTITIES.register("bottle_taint", () -> EntityType.Builder
                    .<me.moonscenty.alchemia.entity.ThrownTaintBottle>of(
                            me.moonscenty.alchemia.entity.ThrownTaintBottle::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build("bottle_taint"));

    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.alchemia.entity.PrimalArrow>> PRIMAL_ARROW =
            ENTITIES.register("primal_arrow", () -> EntityType.Builder
                    .<me.moonscenty.alchemia.entity.PrimalArrow>of(me.moonscenty.alchemia.entity.PrimalArrow::new,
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

    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.alchemia.entity.Wisp>> WISP =
            ENTITIES.register("wisp", () -> EntityType.Builder
                    .<me.moonscenty.alchemia.entity.Wisp>of(me.moonscenty.alchemia.entity.Wisp::new,
                            MobCategory.MONSTER)
                    .sized(0.9F, 0.9F)
                    .clientTrackingRange(8)
                    .updateInterval(3)
                    .build("wisp"));

    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.alchemia.entity.Pech>> PECH =
            ENTITIES.register("pech", () -> EntityType.Builder
                    .<me.moonscenty.alchemia.entity.Pech>of(me.moonscenty.alchemia.entity.Pech::new,
                            MobCategory.MONSTER)
                    .sized(0.6F, 1.8F)
                    .eyeHeight(1.188F)
                    .clientTrackingRange(8)
                    .build("pech"));

    // original tracks golems 64 blocks out, every 3 ticks
    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.alchemia.entity.golem.GolemDart>> GOLEM_DART =
            ENTITIES.register("golem_dart", () -> EntityType.Builder
                    .<me.moonscenty.alchemia.entity.golem.GolemDart>of(me.moonscenty.alchemia.entity.golem.GolemDart::new,
                            MobCategory.MISC)
                    .sized(0.5F, 0.5F)
                    .clientTrackingRange(4)
                    .updateInterval(20)
                    .build("golem_dart"));
    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.alchemia.entity.golem.TravelingTrunk>>
            TRAVELING_TRUNK = ENTITIES.register("traveling_trunk", () -> EntityType.Builder
                    .<me.moonscenty.alchemia.entity.golem.TravelingTrunk>of(
                            me.moonscenty.alchemia.entity.golem.TravelingTrunk::new, MobCategory.MISC)
                    .sized(0.8F, 0.8F)
                    .fireImmune()
                    .clientTrackingRange(4)
                    .updateInterval(3)
                    .build("traveling_trunk"));
    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.alchemia.entity.golem.GolemBobber>> GOLEM_BOBBER =
            ENTITIES.register("golem_bobber", () -> EntityType.Builder
                    .<me.moonscenty.alchemia.entity.golem.GolemBobber>of(me.moonscenty.alchemia.entity.golem.GolemBobber::new,
                            MobCategory.MISC)
                    .sized(0.25F, 0.25F)
                    .noSave()
                    .noSummon()
                    .clientTrackingRange(4)
                    .updateInterval(64)
                    .setShouldReceiveVelocityUpdates(false)
                    .build("golem_bobber"));
    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.alchemia.entity.golem.Golem>> GOLEM =
            ENTITIES.register("golem", () -> EntityType.Builder
                    .<me.moonscenty.alchemia.entity.golem.Golem>of(me.moonscenty.alchemia.entity.golem.Golem::new,
                            MobCategory.MISC)
                    .sized(0.4F, 0.95F)
                    .clientTrackingRange(4)
                    .updateInterval(3)
                    .build("golem"));

    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.alchemia.entity.TaintCrawler>>
            TAINT_CRAWLER = ENTITIES.register("taint_crawler", () -> EntityType.Builder
                    .<me.moonscenty.alchemia.entity.TaintCrawler>of(me.moonscenty.alchemia.entity.TaintCrawler::new,
                            MobCategory.MONSTER)
                    .sized(0.4F, 0.3F)
                    .eyeHeight(0.1F)
                    .clientTrackingRange(8)
                    .build("taint_crawler"));
    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.alchemia.entity.TaintSwarm>>
            TAINT_SWARM = ENTITIES.register("taint_swarm", () -> EntityType.Builder
                    .<me.moonscenty.alchemia.entity.TaintSwarm>of(me.moonscenty.alchemia.entity.TaintSwarm::new,
                            MobCategory.MONSTER)
                    .sized(2.0F, 2.0F)
                    .clientTrackingRange(8)
                    .updateInterval(3)
                    .build("taint_swarm"));
    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.alchemia.entity.TaintSpore>>
            TAINT_SPORE = ENTITIES.register("taint_spore", () -> EntityType.Builder
                    .<me.moonscenty.alchemia.entity.TaintSpore>of(me.moonscenty.alchemia.entity.TaintSpore::new,
                            MobCategory.MONSTER)
                    .sized(0.5F, 0.5F)
                    .clientTrackingRange(4)
                    .updateInterval(20)
                    .build("taint_spore"));
    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.alchemia.entity.TaintSporeSwarmer>>
            TAINT_SPORE_SWARMER = ENTITIES.register("taint_spore_swarmer", () -> EntityType.Builder
                    .<me.moonscenty.alchemia.entity.TaintSporeSwarmer>of(
                            me.moonscenty.alchemia.entity.TaintSporeSwarmer::new, MobCategory.MONSTER)
                    .sized(1.0F, 1.0F)
                    .clientTrackingRange(4)
                    .updateInterval(20)
                    .build("taint_spore_swarmer"));
    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.alchemia.entity.Taintacle>>
            TAINTACLE = ENTITIES.register("taintacle", () -> EntityType.Builder
                    .<me.moonscenty.alchemia.entity.Taintacle>of(me.moonscenty.alchemia.entity.Taintacle::new,
                            MobCategory.MONSTER)
                    .sized(0.66F, 3.0F)
                    .clientTrackingRange(8)
                    .build("taintacle"));
    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.alchemia.entity.TaintacleTiny>>
            TAINTACLE_TINY = ENTITIES.register("taintacle_tiny", () -> EntityType.Builder
                    .<me.moonscenty.alchemia.entity.TaintacleTiny>of(
                            me.moonscenty.alchemia.entity.TaintacleTiny::new, MobCategory.MONSTER)
                    .sized(0.22F, 1.0F)
                    .clientTrackingRange(8)
                    .noSummon()
                    .build("taintacle_tiny"));

    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.alchemia.entity.TaintedCow>>
            TAINTED_COW = ENTITIES.register("tainted_cow", () -> EntityType.Builder
                    .<me.moonscenty.alchemia.entity.TaintedCow>of(me.moonscenty.alchemia.entity.TaintedCow::new,
                            MobCategory.MONSTER)
                    .sized(0.9F, 1.3F)
                    .clientTrackingRange(8)
                    .build("tainted_cow"));
    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.alchemia.entity.TaintedPig>>
            TAINTED_PIG = ENTITIES.register("tainted_pig", () -> EntityType.Builder
                    .<me.moonscenty.alchemia.entity.TaintedPig>of(me.moonscenty.alchemia.entity.TaintedPig::new,
                            MobCategory.MONSTER)
                    .sized(0.9F, 0.9F)
                    .clientTrackingRange(8)
                    .build("tainted_pig"));
    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.alchemia.entity.TaintedChicken>>
            TAINTED_CHICKEN = ENTITIES.register("tainted_chicken", () -> EntityType.Builder
                    .<me.moonscenty.alchemia.entity.TaintedChicken>of(me.moonscenty.alchemia.entity.TaintedChicken::new,
                            MobCategory.MONSTER)
                    .sized(0.5F, 0.8F)
                    .clientTrackingRange(8)
                    .build("tainted_chicken"));
    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.alchemia.entity.TaintedSheep>>
            TAINTED_SHEEP = ENTITIES.register("tainted_sheep", () -> EntityType.Builder
                    .<me.moonscenty.alchemia.entity.TaintedSheep>of(me.moonscenty.alchemia.entity.TaintedSheep::new,
                            MobCategory.MONSTER)
                    .sized(0.9F, 1.3F)
                    .clientTrackingRange(8)
                    .build("tainted_sheep"));
    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.alchemia.entity.TaintedCreeper>>
            TAINTED_CREEPER = ENTITIES.register("tainted_creeper", () -> EntityType.Builder
                    .<me.moonscenty.alchemia.entity.TaintedCreeper>of(me.moonscenty.alchemia.entity.TaintedCreeper::new,
                            MobCategory.MONSTER)
                    .sized(0.6F, 1.8F)
                    .clientTrackingRange(8)
                    .build("tainted_creeper"));
    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.alchemia.entity.TaintedVillager>>
            TAINTED_VILLAGER = ENTITIES.register("tainted_villager", () -> EntityType.Builder
                    .<me.moonscenty.alchemia.entity.TaintedVillager>of(
                            me.moonscenty.alchemia.entity.TaintedVillager::new,
                            MobCategory.MONSTER)
                    .sized(0.6F, 1.8F)
                    .clientTrackingRange(8)
                    .build("tainted_villager"));
    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.alchemia.entity.ThaumicSlime>>
            THAUMIC_SLIME = ENTITIES.register("thaumic_slime", () -> EntityType.Builder
                    .<me.moonscenty.alchemia.entity.ThaumicSlime>of(me.moonscenty.alchemia.entity.ThaumicSlime::new,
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



    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.alchemia.entity.cult.CultistKnight>>
            CULTIST_KNIGHT = ENTITIES.register("cultist_knight", () -> EntityType.Builder
                    .<me.moonscenty.alchemia.entity.cult.CultistKnight>of(
                            me.moonscenty.alchemia.entity.cult.CultistKnight::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.8F)
                    .clientTrackingRange(8)
                    .build("cultist_knight"));
    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.alchemia.entity.cult.CultistCleric>>
            CULTIST_CLERIC = ENTITIES.register("cultist_cleric", () -> EntityType.Builder
                    .<me.moonscenty.alchemia.entity.cult.CultistCleric>of(
                            me.moonscenty.alchemia.entity.cult.CultistCleric::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.8F)
                    .clientTrackingRange(8)
                    .build("cultist_cleric"));
    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.alchemia.entity.EldritchCrab>>
            ELDRITCH_CRAB = ENTITIES.register("eldritch_crab", () -> EntityType.Builder
                    .<me.moonscenty.alchemia.entity.EldritchCrab>of(
                            me.moonscenty.alchemia.entity.EldritchCrab::new, MobCategory.MONSTER)
                    .sized(0.8F, 0.6F)
                    .clientTrackingRange(8)
                    .build("eldritch_crab"));
    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.alchemia.entity.InhabitedZombie>>
            INHABITED_ZOMBIE = ENTITIES.register("inhabited_zombie", () -> EntityType.Builder
                    .<me.moonscenty.alchemia.entity.InhabitedZombie>of(
                            me.moonscenty.alchemia.entity.InhabitedZombie::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.95F)
                    .eyeHeight(1.74F)
                    .passengerAttachments(2.0125F)
                    .ridingOffset(-0.7F)
                    .clientTrackingRange(8)
                    .build("inhabited_zombie"));

    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.alchemia.entity.EldritchGuardian>>
            ELDRITCH_GUARDIAN = ENTITIES.register("eldritch_guardian", () -> EntityType.Builder
                    .<me.moonscenty.alchemia.entity.EldritchGuardian>of(
                            me.moonscenty.alchemia.entity.EldritchGuardian::new, MobCategory.MONSTER)
                    .sized(0.8F, 2.25F)
                    .eyeHeight(2.1F)
                    .clientTrackingRange(8)
                    .build("eldritch_guardian"));
    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.alchemia.entity.MindSpider>>
            MIND_SPIDER = ENTITIES.register("mind_spider", () -> EntityType.Builder
                    .<me.moonscenty.alchemia.entity.MindSpider>of(
                            me.moonscenty.alchemia.entity.MindSpider::new, MobCategory.MONSTER)
                    .sized(0.3F, 0.3F)
                    .eyeHeight(0.25F)
                    .clientTrackingRange(8)
                    .build("mind_spider"));
    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.alchemia.entity.EldritchOrb>>
            ELDRITCH_ORB = ENTITIES.register("eldritch_orb", () -> EntityType.Builder
                    .<me.moonscenty.alchemia.entity.EldritchOrb>of(
                            me.moonscenty.alchemia.entity.EldritchOrb::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F)
                    .clientTrackingRange(8)
                    .updateInterval(10)
                    .noSummon()
                    .build("eldritch_orb"));

    public static final DeferredHolder<EntityType<?>, EntityType<me.moonscenty.alchemia.entity.cult.GolemOrb>>
            GOLEM_ORB = ENTITIES.register("golem_orb", () -> EntityType.Builder
                    .<me.moonscenty.alchemia.entity.cult.GolemOrb>of(
                            me.moonscenty.alchemia.entity.cult.GolemOrb::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F)
                    .clientTrackingRange(8)
                    .updateInterval(3)
                    .noSummon()
                    .build("golem_orb"));

    public static void attributes(EntityAttributeCreationEvent event) {
        event.put(ELDRITCH_WARDEN.get(), me.moonscenty.alchemia.entity.boss.EldritchWarden.attributes().build());
        event.put(ELDRITCH_GOLEM.get(), me.moonscenty.alchemia.entity.boss.EldritchGolem.attributes().build());
        event.put(CULTIST_LEADER.get(), me.moonscenty.alchemia.entity.boss.CultistLeader.attributes().build());
        event.put(CULTIST_PORTAL.get(), me.moonscenty.alchemia.entity.boss.CultistPortal.attributes().build());
        event.put(TAINTACLE_GIANT.get(), me.moonscenty.alchemia.entity.boss.TaintacleGiant.attributes().build());
        event.put(CULTIST_KNIGHT.get(), me.moonscenty.alchemia.entity.cult.CultistKnight.attributes().build());
        event.put(ELDRITCH_CRAB.get(), me.moonscenty.alchemia.entity.EldritchCrab.attributes().build());
        event.put(ELDRITCH_GUARDIAN.get(), me.moonscenty.alchemia.entity.EldritchGuardian.attributes().build());
        event.put(MIND_SPIDER.get(), me.moonscenty.alchemia.entity.MindSpider.attributes().build());
        event.put(INHABITED_ZOMBIE.get(), me.moonscenty.alchemia.entity.InhabitedZombie.attributes().build());
        event.put(CULTIST_CLERIC.get(), me.moonscenty.alchemia.entity.cult.CultistCleric.attributes().build());
        event.put(FIRE_BAT.get(), FireBat.attributes().build());
        event.put(WISP.get(), me.moonscenty.alchemia.entity.Wisp.attributes().build());
        event.put(PECH.get(), me.moonscenty.alchemia.entity.Pech.attributes().build());
        event.put(GOLEM.get(), me.moonscenty.alchemia.entity.golem.Golem.attributes().build());
        event.put(TRAVELING_TRUNK.get(), me.moonscenty.alchemia.entity.golem.TravelingTrunk.attributes().build());
        event.put(TAINT_CRAWLER.get(), me.moonscenty.alchemia.entity.TaintCrawler.attributes().build());
        event.put(TAINT_SWARM.get(), me.moonscenty.alchemia.entity.TaintSwarm.attributes().build());
        event.put(TAINT_SPORE.get(), me.moonscenty.alchemia.entity.TaintSpore.attributes().build());
        event.put(TAINT_SPORE_SWARMER.get(), me.moonscenty.alchemia.entity.TaintSporeSwarmer.attributes().build());
        event.put(TAINTACLE.get(), me.moonscenty.alchemia.entity.Taintacle.attributes().build());
        event.put(TAINTACLE_TINY.get(), me.moonscenty.alchemia.entity.TaintacleTiny.attributes().build());
        event.put(TAINTED_COW.get(), me.moonscenty.alchemia.entity.TaintedCow.attributes().build());
        event.put(TAINTED_PIG.get(), me.moonscenty.alchemia.entity.TaintedPig.attributes().build());
        event.put(TAINTED_CHICKEN.get(), me.moonscenty.alchemia.entity.TaintedChicken.attributes().build());
        event.put(TAINTED_SHEEP.get(), me.moonscenty.alchemia.entity.TaintedSheep.attributes().build());
        event.put(TAINTED_CREEPER.get(), me.moonscenty.alchemia.entity.TaintedCreeper.attributes().build());
        event.put(TAINTED_VILLAGER.get(), me.moonscenty.alchemia.entity.TaintedVillager.attributes().build());
        event.put(THAUMIC_SLIME.get(), me.moonscenty.alchemia.entity.ThaumicSlime.attributes().build());
        event.put(ANGRY_ZOMBIE.get(), AngryZombie.attributes().build());
        event.put(FURIOUS_ZOMBIE.get(), FuriousZombie.attributes().build());
    }

    public static void spawnPlacements(RegisterSpawnPlacementsEvent event) {
        event.register(INHABITED_ZOMBIE.get(), SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, me.moonscenty.alchemia.entity.InhabitedZombie::checkSpawnRules,
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ELDRITCH_GUARDIAN.get(), SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                when(me.moonscenty.alchemia.AlchemiaConfig.SPAWN_ELDER_CREATURES, me.moonscenty.alchemia.entity.EldritchGuardian::checkSpawnRules),
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ELDRITCH_CRAB.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Monster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ANGRY_ZOMBIE.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                when(me.moonscenty.alchemia.AlchemiaConfig.SPAWN_ANGRY_ZOMBIES, Monster::checkMonsterSpawnRules), RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(FURIOUS_ZOMBIE.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Monster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(FIRE_BAT.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                when(me.moonscenty.alchemia.AlchemiaConfig.SPAWN_FIRE_BATS, FireBat::checkSpawnRules), RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(WISP.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                when(me.moonscenty.alchemia.AlchemiaConfig.SPAWN_WISPS, me.moonscenty.alchemia.entity.Wisp::checkSpawnRules), RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(PECH.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                when(me.moonscenty.alchemia.AlchemiaConfig.SPAWN_PECHS, me.moonscenty.alchemia.entity.Pech::checkSpawnRules), RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(TAINTACLE.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                when(me.moonscenty.alchemia.AlchemiaConfig.SPAWN_TAINTACLES, me.moonscenty.alchemia.entity.Taintacle::checkSpawnRules),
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

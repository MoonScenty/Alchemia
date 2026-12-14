package me.moonscenty.alchemia.datagen;

import java.util.Locale;
import java.util.Map;

import me.moonscenty.alchemia.Alchemia;
import me.moonscenty.alchemia.block.CrystalType;
import me.moonscenty.alchemia.player.effect.ModEffects;
import me.moonscenty.alchemia.registry.ModBlocks;
import me.moonscenty.alchemia.registry.ModItems;
import me.moonscenty.alchemia.registry.StoneSet;
import me.moonscenty.alchemia.registry.WoodSet;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.DyeColor;
import net.neoforged.neoforge.common.data.LanguageProvider;

public abstract class ModLanguageProvider extends LanguageProvider {
    protected ModLanguageProvider(PackOutput output, String locale) {
        super(output, Alchemia.MODID, locale);
    }

    private void foci() {
        add("item.alchemia.focus.cost", pick("Vis Cost:", "비스 값:"));
        add("item.alchemia.focus.cost_per_tick", pick("Vis Cost (per tick):", "비스 값 (틱당):"));
        add("item.alchemia.focus.cost_line", "  %s x %s");
        add("item.alchemia.focus.copying", pick("Copying: %s", "복사 중: %s"));
        addBlock(ModBlocks.HOLE, pick("Hole", "구멍"));
        addItem(ModItems.FOCUS_POUCH, pick("Focus Pouch", "포커스 주머니"));
        addItem(ModItems.ENCHANTED_FABRIC, pick("Enchanted Fabric", "마법 천"));
        robes();
        add("item.alchemia.focus_pouch.holding", pick("Holding %s of %s", "%s / %s 들었음"));
        add("item.alchemia.focus.upgrade_level", "%s %s");
        add("item.alchemia.focus.area", pick("Area %s × %s", "범위 %s × %s"));
        add("item.alchemia.focus.volume", pick("Area %s × %s × %s", "범위 %s × %s × %s"));
        add("item.alchemia.focus.changing3.0", pick("Changing every side", "모든 변을 함께 바꿈"));
        add("item.alchemia.focus.changing3.1", pick("Changing the first side", "첫째 변을 바꿈"));
        add("item.alchemia.focus.changing3.2", pick("Changing the second side", "둘째 변을 바꿈"));
        add("item.alchemia.focus.changing3.3", pick("Changing the depth", "깊이를 바꿈"));
        add("item.alchemia.focus.changing.0", pick("Changing both sides", "두 변을 함께 바꿈"));
        add("item.alchemia.focus.changing.1", pick("Changing the first side", "첫째 변을 바꿈"));
        add("item.alchemia.focus.changing.2", pick("Changing the second side", "둘째 변을 바꿈"));
        upgrades();

        String[][] foci = {
                {"fire", "Fire", "불꽃"},
                {"frost", "Frost", "서리"},
                {"shock", "Shock", "충격"},
                {"excavation", "Excavation", "발굴"},
                {"hellbat", "Nine Hells", "아홉 지옥"},
                {"pech", "Pech's Curse", "펙의 저주"},
                {"hole", "Portable Hole", "이동식 구멍"},
                {"primal", "Primal", "원시"},
                {"trade", "Equal Trade", "등가교환"},
                {"warding", "Warding", "수호"},
        };
        for (String[] focus : foci) {
            add("item.alchemia.focus_" + focus[0],
                    pick("Wand Focus: " + focus[1], "완드 포커스: " + focus[2]));
        }
    }

    private void upgrades() {
        addBlock(ModBlocks.FOCAL_MANIPULATOR, pick("Focal Manipulator", "포커스 조작기"));

        String[][] upgrades = {
                {"potency", "Potency", "강화",
                 "Harder. About a fifth more per rank, though each focus counts that its own way.",
                 "더 세진다. 등급마다 대략 오분의 일씩이고, 그것을 어떻게 세는지는 포커스마다 다르다."},
                {"frugal", "Frugal", "절약",
                 "A tenth off the bill per rank. It pays for this focus's own working and nothing else.",
                 "등급마다 값의 십분의 일을 깎는다. 이 포커스가 제 일을 할 때만이고, 작업대에서 쓰는 값은 그대로다."},
                {"treasure", "Treasure", "보물",
                 "More out of what is broken, the way fortune and looting give more.",
                 "부순 것에서 더 많이 나온다. 행운과 약탈이 하는 일과 같다."},
                {"enlarge", "Enlarge", "확대",
                 "Wider, or more of them at once, depending on what the focus does to begin with.",
                 "더 넓게, 또는 한 번에 더 많이. 어느 쪽인지는 그 포커스가 본래 하는 일에 달렸다."},
                {"extend", "Extend", "연장",
                 "Whatever the focus leaves behind on what it touches stays longer.",
                 "포커스가 닿은 것에 남기고 가는 것이 더 오래간다."},
                {"silk_touch", "Silk Touch", "섬세한 손길",
                 "The block comes up as it stood rather than as what it breaks into. It is not cheap.",
                 "블록이 부서진 모습이 아니라 선 모습 그대로 나온다. 싸지 않다."},
                {"architect", "Architect", "설계",
                 "The square the focus will work on is shown and can be set, rather than guessed at.",
                 "포커스가 건드릴 자리를 짐작하는 대신 눈으로 보고 정한다."},
                {"alchemists_fire", "Alchemist's Fire", "연금술사의 불",
                 "Whatever it sets alight burns far longer.",
                 "불이 붙은 것이 훨씬 오래 탄다."},
                {"alchemists_frost", "Alchemist's Frost", "연금술사의 서리",
                 "Whatever it touches is chilled as well as hurt, and walks away slowly.",
                 "닿은 것은 다치는 데 더해 얼어붙어 느리게 걷는다."},
                {"fireball", "Fireball", "화염구",
                 "A ball to throw instead of a spray to hold down. It costs eight times as much and waits a second.",
                 "누르고 있는 분사 대신 던지는 공이 된다. 값은 여덟 배고 한 번 쏘면 일 초를 기다린다."},
                {"firebeam", "Fire Beam", "화염 광선",
                 "The spray drawn into a line. Narrower, hotter, and it burns through what stands in it.",
                 "퍼지던 불이 한 줄로 모인다. 좁고 뜨겁고, 선 것을 뚫고 지나간다."},
                {"scattershot", "Scattershot", "산탄",
                 "A volley of splinters instead of one spike. Each is little; together they are not.",
                 "창 하나 대신 조각 여럿이 날아간다. 하나하나는 약하고 한꺼번에는 그렇지 않다."},
                {"ice_boulder", "Ice Boulder", "얼음 바위",
                 "One boulder, which bounces. Where it ends up is partly the thrower's skill.",
                 "바위 하나가 튀며 굴러간다. 어디까지 가는지는 던진 사람 솜씨에 달렸다."},
                {"chain_lightning", "Chain Lightning", "연쇄 번개",
                 "Slower and harder, and the bolt jumps on to whatever is standing near what it struck.",
                 "느려지고 세지며, 맞은 것 옆에 선 것으로 번개가 옮겨붙는다."},
                {"earth_shock", "Earth Shock", "대지 충격",
                 "A ball lobbed at the ground instead of a bolt, which leaves the ground live for a while.",
                 "번개 대신 땅으로 공을 던진다. 떨어진 자리의 땅이 한동안 감전된 채로 남는다."},
                {"bat_bombs", "Bat Bombs", "폭탄 박쥐",
                 "The bats always burst, and burst harder.",
                 "박쥐가 반드시 터지고, 더 세게 터진다."},
                {"devil_bats", "Devil Bats", "악마 박쥐",
                 "Bigger bats that never burst and keep at their mark until one of them is done.",
                 "더 크고 터지지 않는 박쥐다. 둘 중 하나가 끝날 때까지 물고 늘어진다."},
                {"vampire_bats", "Vampire Bats", "흡혈 박쥐",
                 "The bats drink what they bite, and hand some of it back to whoever called them.",
                 "문 것을 마시고, 그 일부를 부른 사람에게 돌려준다."},
                {"nightshade", "Nightshade", "가지독",
                 "All three curses at once rather than whichever one the burst happens to pick.",
                 "터질 때 하나를 고르는 대신 셋을 한꺼번에 건다."},
                {"seeker", "Seeker", "추적",
                 "The orb goes straight at the nearest living thing instead of wandering, and never goes wrong.",
                 "구슬이 헤매지 않고 가장 가까운 산 것에게 곧장 간다. 잘못되는 일도 없다."},
                {"dowsing", "Dowsing", "탐광",
                 "Ore sometimes comes up as a cluster, which smelts to twice as much.",
                 "광석이 이따금 덩이째 나온다. 제련하면 두 배가 된다."},
        };
        for (String[] upgrade : upgrades) {
            add("focus_upgrade." + Alchemia.MODID + "." + upgrade[0], pick(upgrade[1], upgrade[2]));
            add("focus_upgrade." + Alchemia.MODID + "." + upgrade[0] + ".note", pick(upgrade[3], upgrade[4]));
        }
    }

    private void robes() {
        String[][] pieces = {
                {"cloth_chest", "Robe", "로브"},
                {"cloth_legs", "Robe Leggings", "로브 바지"},
                {"cloth_boots", "Robe Boots", "로브 신"},
                {"void_robe_helm", "Void Robe Hood", "공허 로브 두건"},
                {"void_robe_chest", "Void Robe", "공허 로브"},
                {"void_robe_legs", "Void Robe Leggings", "공허 로브 바지"},
                {"fortress_helm", "Fortress Helm", "요새 투구"},
                {"fortress_chest", "Fortress Cuirass", "요새 흉갑"},
                {"fortress_legs", "Fortress Greaves", "요새 각반"},
        };
        for (String[] piece : pieces) {
            add("item.alchemia." + piece[0], pick(piece[1], piece[2]));
        }
        add("item.alchemia.vis_discount", pick("Wands spend %s%% less", "완드가 %s%% 덜 씀"));
        add("item.alchemia.vis_discount.aspect", pick("Wands spend %s%% less %s", "%2$s: 완드가 %1$s%% 덜 씀"));
        add("item.alchemia.fortress.fitted", pick("Worked in: %s", "박아 넣음: %s"));
        add("helm_fitting.alchemia.goggles", pick("Goggles of Revealing", "계시의 고글"));
        add("helm_fitting.alchemia.grinning_devil", pick("Mask of the Grinning Devil", "웃는 악귀의 가면"));
        add("helm_fitting.alchemia.angry_ghost", pick("Mask of the Angry Ghost", "성난 망령의 가면"));
        add("helm_fitting.alchemia.sipping_fiend", pick("Mask of the Sipping Fiend", "들이켜는 마귀의 가면"));
        add("item.alchemia.fortress.turns",
                pick("Each piece turns %s%% of a blow, %s%% of fire and blasts, %s%% of a working",
                        "한 점마다 타격 %s%%, 불과 폭발 %s%%, 주술 %s%%를 흘림"));
    }

    protected abstract String pick(String english, String korean);

    // the TC4 mobs, Crimson Cult gear and drops that stayed when the TC5 things were taken out
    private void kept() {
        add("block.alchemia.sapping", pick("Sapping", "흡취"));
        add("block.alchemia.shock", pick("Shock", "전격"));
        add("entity.alchemia.angry_zombie", pick("Angry Zombie", "성난 좀비"));
        add("entity.alchemia.aura_node", pick("Aura Node", "오라 노드"));
        add("entity.alchemia.cultist_cleric", pick("Crimson Cleric", "진홍 사제"));
        add("entity.alchemia.cultist_knight", pick("Crimson Knight", "진홍 기사"));
        add("entity.alchemia.cultist_leader", pick("Crimson Praetor", "진홍 집정관"));
        add("entity.alchemia.cultist_leader.titled", pick("Praetor %s the %s", "%2$s 집정관 %1$s"));
        add("entity.alchemia.eldritch_crab", pick("Eldritch Crab", "엘드리치 게"));
        add("entity.alchemia.eldritch_golem", pick("Eldritch Construct", "엘드리치 구조체"));
        add("entity.alchemia.eldritch_golem.titled", pick("%s Eldritch Construct", "%s 엘드리치 구조체"));
        add("entity.alchemia.eldritch_guardian", pick("Eldritch Guardian", "엘드리치 수호자"));
        add("entity.alchemia.eldritch_orb", pick("Eldritch Orb", "엘드리치 구체"));
        add("entity.alchemia.eldritch_warden", pick("Eldritch Warden", "엘드리치 감시자"));
        add("entity.alchemia.eldritch_warden.titled", pick("%s the %s", "%2$s %1$s"));
        add("entity.alchemia.firebat", pick("Firebat", "불박쥐"));
        add("entity.alchemia.furious_zombie", pick("Furious Zombie", "격노한 좀비"));
        add("entity.alchemia.golem_orb", pick("Energy Orb", "에너지 구체"));
        add("entity.alchemia.cultist_portal", pick("Crimson Portal", "진홍 차원문"));
        add("entity.alchemia.inhabited_zombie", pick("Shambling Husk", "비틀거리는 껍데기"));
        add("entity.alchemia.mind_spider", pick("Mind Spider", "정신 거미"));
        add("entity.alchemia.pech", pick("Pech Forager", "페크 채집꾼"));
        add("entity.alchemia.pech.mage", pick("Pech Mage", "페크 마법사"));
        add("entity.alchemia.pech.stalker", pick("Pech Stalker", "페크 추적자"));
        add("entity.alchemia.taint_crawler", pick("Tainted Crawler", "오염 크롤러"));
        add("entity.alchemia.taint_swarm", pick("Taint Swarm", "오염 떼"));
        add("entity.alchemia.taint_spore", pick("Taint Spore", "오염 포자"));
        add("entity.alchemia.taint_spore_swarmer", pick("Taint Spore Swarmer", "떼를 내는 오염 포자"));
        add("entity.alchemia.taintacle", pick("Taintacle", "오염 촉수"));
        add("entity.alchemia.taintacle_giant", pick("Giant Taintacle", "거대 오염 촉수"));
        add("entity.alchemia.taintacle_tiny", pick("Taint Tendril", "오염 덩굴손"));
        add("entity.alchemia.tainted_chicken", pick("Tainted Chicken", "오염된 닭"));
        add("entity.alchemia.tainted_cow", pick("Tainted Cow", "오염된 소"));
        add("entity.alchemia.tainted_creeper", pick("Tainted Creeper", "오염된 크리퍼"));
        add("entity.alchemia.tainted_pig", pick("Tainted Pig", "오염된 돼지"));
        add("entity.alchemia.tainted_sheep", pick("Tainted Sheep", "오염된 양"));
        add("entity.alchemia.tainted_villager", pick("Tainted Villager", "오염된 주민"));
        add("entity.alchemia.thaumic_slime", pick("Thaumic Slime", "타우믹 슬라임"));
        add("entity.alchemia.wisp", pick("Wisp", "위습"));
        add("item.alchemia.angry_zombie_spawn_egg", pick("Angry Zombie Spawn Egg", "성난 좀비 생성 알"));
        add("item.alchemia.coin", pick("Gold Coin", "금화"));
        add("item.alchemia.crimson_blade", pick("Crimson Blade", "진홍 검"));
        add("item.alchemia.crimson_blade.sapping", pick("Greater Sapping", "큰 흡취"));
        add("item.alchemia.crimson_boots", pick("Crimson Cult Boots", "진홍 교단 장화"));
        add("item.alchemia.crimson_plate_chest", pick("Crimson Cult Chestplate", "진홍 교단 흉갑"));
        add("item.alchemia.crimson_plate_helm", pick("Crimson Cult Helm", "진홍 교단 투구"));
        add("item.alchemia.crimson_plate_legs", pick("Crimson Cult Greaves", "진홍 교단 각반"));
        add("item.alchemia.crimson_praetor_chest", pick("Crimson Praetor Chestplate", "진홍 집정관 흉갑"));
        add("item.alchemia.crimson_praetor_helm", pick("Crimson Praetor Helm", "진홍 집정관 투구"));
        add("item.alchemia.crimson_praetor_legs", pick("Crimson Praetor Greaves", "진홍 집정관 각반"));
        add("item.alchemia.crimson_rites", pick("Crimson Rites", "진홍 의식서"));
        add("item.alchemia.crimson_rites.text.0", pick("The book is filled with strange symbols.", "낯선 기호로 가득한 책이다."));
        add("item.alchemia.crimson_rites.text.1", pick("Use it to study it.", "써서 읽어 본다."));
        add("item.alchemia.crimson_robe_chest", pick("Crimson Cult Robe", "진홍 교단 로브"));
        add("item.alchemia.crimson_robe_helm", pick("Crimson Cult Hood", "진홍 교단 두건"));
        add("item.alchemia.crimson_robe_legs", pick("Crimson Cult Leggings", "진홍 교단 바지"));
        add("item.alchemia.cultist_cleric_spawn_egg", pick("Crimson Cleric Spawn Egg", "진홍 사제 생성 알"));
        add("item.alchemia.cultist_knight_spawn_egg", pick("Crimson Knight Spawn Egg", "진홍 기사 생성 알"));
        add("item.alchemia.eldritch_crab_spawn_egg", pick("Eldritch Crab Spawn Egg", "엘드리치 게 생성 알"));
        add("item.alchemia.eldritch_eye", pick("Eldritch Eye", "엘드리치의 눈"));
        add("item.alchemia.eldritch_guardian_spawn_egg", pick("Eldritch Guardian Spawn Egg", "엘드리치 수호자 생성 알"));
        add("item.alchemia.firebat_spawn_egg", pick("Firebat Spawn Egg", "불박쥐 생성 알"));
        add("item.alchemia.furious_zombie_spawn_egg", pick("Furious Zombie Spawn Egg", "격노한 좀비 생성 알"));
        add("item.alchemia.inhabited_zombie_spawn_egg", pick("Shambling Husk Spawn Egg", "비틀거리는 껍데기 생성 알"));
        add("item.alchemia.mind_spider_spawn_egg", pick("Mind Spider Spawn Egg", "정신 거미 생성 알"));
        add("item.alchemia.pech_spawn_egg", pick("Pech Spawn Egg", "페크 생성 알"));
        add("item.alchemia.taint_crawler_spawn_egg", pick("Tainted Crawler Spawn Egg", "오염 크롤러 생성 알"));
        add("item.alchemia.taint_swarm_spawn_egg", pick("Taint Swarm Spawn Egg", "오염 떼 생성 알"));
        add("item.alchemia.taint_spore_spawn_egg", pick("Taint Spore Spawn Egg", "오염 포자 생성 알"));
        add("item.alchemia.taint_spore_swarmer_spawn_egg", pick("Taint Spore Swarmer Spawn Egg",
                "떼를 내는 오염 포자 생성 알"));
        add("item.alchemia.taint_tendril", pick("Taint Tendril", "오염 덩굴손"));
        add("item.alchemia.taintacle_spawn_egg", pick("Taintacle Spawn Egg", "오염 촉수 생성 알"));
        add("item.alchemia.tainted_chicken_spawn_egg", pick("Tainted Chicken Spawn Egg", "오염된 닭 생성 알"));
        add("item.alchemia.tainted_cow_spawn_egg", pick("Tainted Cow Spawn Egg", "오염된 소 생성 알"));
        add("item.alchemia.tainted_creeper_spawn_egg", pick("Tainted Creeper Spawn Egg", "오염된 크리퍼 생성 알"));
        add("item.alchemia.tainted_goo", pick("Tainted Goo", "오염된 점액"));
        add("item.alchemia.tainted_pig_spawn_egg", pick("Tainted Pig Spawn Egg", "오염된 돼지 생성 알"));
        add("item.alchemia.tainted_sheep_spawn_egg", pick("Tainted Sheep Spawn Egg", "오염된 양 생성 알"));
        add("item.alchemia.tainted_villager_spawn_egg", pick("Tainted Villager Spawn Egg", "오염된 주민 생성 알"));
        add("item.alchemia.thaumic_slime_spawn_egg", pick("Thaumic Slime Spawn Egg", "타우믹 슬라임 생성 알"));
        add("item.alchemia.wisp_spawn_egg", pick("Wisp Spawn Egg", "위습 생성 알"));
        add("item.alchemia.wispy_essence", pick("Ethereal Essence", "에테르 정수"));
        add("item.alchemia.mana_bean", pick("Mana Bean", "마나 콩"));
        add("entity.minecraft.villager.alchemia.wizard", pick("Wizard", "마법사"));
        add("entity.minecraft.villager.alchemia.banker", pick("Banker", "은행원"));
        addBlock(ModBlocks.MANA_POD, pick("Mana Pod", "마나 꼬투리"));
        add("item.alchemia.wispy_essence.holding", pick("Two points of %s", "%s 두 점"));
        add("item.alchemia.zombie_brain", pick("Zombie Brain", "좀비 뇌"));
    }

    @Override
    protected void addTranslations() {
        add("itemGroup.alchemia", "Alchemia");
        kept();
        add("alchemia.configuration.title", pick("Alchemia Configs", "Alchemia 설정"));
        add("alchemia.configuration.section.alchemia.client.toml", pick("Display", "표시"));
        add("alchemia.configuration.section.alchemia.client.toml.title", pick("Display", "표시"));
        add("alchemia.configuration.alwaysShowAspects", pick("Always Show Aspects", "상 항상 표시"));
        add("alchemia.configuration.section.alchemia.common.toml", pick("Alchemia Configs", "Alchemia 설정"));
        add("alchemia.configuration.section.alchemia.common.toml.title", pick("Alchemia Configs", "Alchemia 설정"));
        add("pack.alchemia.legacy.title", pick("Original Thaumcraft Assets", "원본 Thaumcraft 에셋"));
        add("pack.alchemia.legacy.description",
                pick("Read from the original jars in mods/", "mods/ 안의 원본 jar에서 읽어 옴"));

        addBlock(ModBlocks.AMBER_ORE, pick("Amber Ore", "호박 광석"));
        addBlock(ModBlocks.DEEPSLATE_AMBER_ORE, pick("Deepslate Amber Ore", "심층암 호박 광석"));
        addBlock(ModBlocks.CINNABAR_ORE, pick("Cinnabar Ore", "진사 광석"));
        addBlock(ModBlocks.DEEPSLATE_CINNABAR_ORE, pick("Deepslate Cinnabar Ore", "심층암 진사 광석"));

        Map<CrystalType, String[]> aspectNames = Map.of(
                CrystalType.AIR, new String[] {"Air", "공기"},
                CrystalType.FIRE, new String[] {"Fire", "불"},
                CrystalType.WATER, new String[] {"Water", "물"},
                CrystalType.EARTH, new String[] {"Earth", "땅"},
                CrystalType.ORDER, new String[] {"Order", "질서"},
                CrystalType.ENTROPY, new String[] {"Entropy", "엔트로피"});
        aspectNames.forEach((type, names) -> {
            addBlock(ModBlocks.CRYSTALS.get(type), pick(names[0] + " Crystal Cluster", names[1] + " 결정 덩이"));
            addBlock(ModBlocks.INFUSED_STONES.get(type), pick(names[0] + " Infused Stone", names[1] + " 주입석"));
            addItem(ModItems.SHARDS.get(type), pick(names[0] + " Shard", names[1] + " 조각"));
        });
        addItem(ModItems.BALANCED_SHARD, pick("Balanced Shard", "균형 조각"));
        addBlock(ModBlocks.MIXED_CRYSTAL, pick("Mixed Crystal Cluster", "혼합 결정 덩이"));
        addBlock(ModBlocks.STRANGE_CRYSTALS, pick("Strange Crystals", "기묘한 결정"));

        addBlock(ModBlocks.THAUMIUM_BLOCK, pick("Block of Thaumium", "타우미움 블록"));
        addItem(ModItems.THAUMIUM_INGOT, pick("Thaumium Ingot", "타우미움 주괴"));
        addItem(ModItems.THAUMIUM_NUGGET, pick("Thaumium Nugget", "타우미움 조각"));
        addItem(ModItems.COPPER_NUGGET, pick("Copper Nugget", "구리 조각"));
        addItem(ModItems.QUICKSILVER_DROP, pick("Quicksilver Drop", "수은 방울"));
        addItem(ModItems.SALIS_MUNDUS, pick("Salis Mundus", "살리스 문두스"));
        addItem(ModItems.ALUMENTUM, pick("Alumentum", "알루멘툼"));
        // not "Aer Crystal": that name belongs to the crystal growing on a node
        addItem(ModItems.CRYSTALLIZED_ESSENCE, pick("Crystallized Essence", "결정화된 에센시아"));
        addMetalGear();
        addItem(ModItems.TRAVELLER_BOOTS, pick("Traveller's Boots", "여행자의 장화"));
        addItem(ModItems.GOGGLES, pick("Goggles of Revealing", "계시의 고글"));
        add("item.alchemia.crystallized_essence.of", pick("Crystallized %s", "결정화된 %s"));
        add("item.alchemia.crystallized_essence.holding", pick("One point of %s", "%s 한 점"));
        elementalTools();
        addBlock(ModBlocks.NITOR, pick("Nitor", "니토르"));
        addItem(ModItems.VOID_SEED, pick("Void Seed", "공허 씨앗"));
        addItem(ModItems.VOID_INGOT, pick("Void Ingot", "공허 주괴"));
        addItem(ModItems.VOID_NUGGET, pick("Void Nugget", "공허 조각"));
        addItem(ModItems.TALLOW, pick("Magic Tallow", "마법 수지"));
        addBlock(ModBlocks.FLESH_BLOCK, pick("Block of Flesh", "살덩이 블록"));
        addItem(ModItems.SANITY_SOAP, pick("Sanitizing Soap", "정신 정화 비누"));
        java.util.Map<me.moonscenty.alchemia.block.CrystalType, String[]> arrows = java.util.Map.of(
                me.moonscenty.alchemia.block.CrystalType.AIR, new String[] {"Air Arrow", "공기 화살"},
                me.moonscenty.alchemia.block.CrystalType.FIRE, new String[] {"Fire Arrow", "불 화살"},
                me.moonscenty.alchemia.block.CrystalType.WATER, new String[] {"Water Arrow", "물 화살"},
                me.moonscenty.alchemia.block.CrystalType.EARTH, new String[] {"Earth Arrow", "흙 화살"},
                me.moonscenty.alchemia.block.CrystalType.ORDER, new String[] {"Order Arrow", "질서 화살"},
                me.moonscenty.alchemia.block.CrystalType.ENTROPY, new String[] {"Entropy Arrow", "엔트로피 화살"});
        ModItems.PRIMAL_ARROWS.forEach((type, arrow) -> addItem(arrow, pick(arrows.get(type)[0], arrows.get(type)[1])));
        add("entity.alchemia.primal_arrow", pick("Primal Arrow", "원시 화살"));
        addItem(ModItems.BONE_BOW, pick("Bow of Bone", "뼈 활"));
        addItem(ModItems.BOTTLE_TAINT, pick("Bottle of Taint", "오염 병"));
        addItem(ModItems.THAUMOSTATIC_HARNESS, pick("Thaumostatic Harness", "타우모스태틱 하네스"));
        add("enchantment.alchemia.haste", pick("Haste", "서두름"));
        add("enchantment.alchemia.repair", pick("Repair", "수리"));
        addBlock(ModBlocks.ALCHEMICAL_CONSTRUCT, pick("Alchemical Construct", "연금술 구조체"));
        addBlock(ModBlocks.ADVANCED_ALCHEMICAL_CONSTRUCT, pick("Advanced Alchemical Construct", "고급 연금술 구조체"));
        add("item.alchemia.thaumostatic_harness.holds", pick("%s x %s", "%s x %s"));
        add("item.alchemia.unknown_aspect", pick("Unknown aspect", "알 수 없는 상"));
        add("key.alchemia.hover", pick("Thaumostatic harness", "타우모스태틱 하네스"));
        add("screen.alchemia.missing_jars.title", pick("Alchemia needs the original Thaumcraft",
                "Alchemia에는 원본 Thaumcraft가 필요합니다"));
        add("screen.alchemia.missing_jars.message", pick(
                "Alchemia draws with the original Thaumcraft's pictures, models and sounds, read from its jars. Download the missing jars from the author's CurseForge page, put them in the mods folder, %s (any file name; the game will not load them as mods, only Alchemia reads them), and start the game again.",
                "Alchemia는 원본 Thaumcraft jar에서 그림·모델·소리를 읽어 씁니다. 빠진 jar를 작성자의 CurseForge 페이지에서 받아 mods 폴더(%s)에 넣고(파일 이름은 상관없습니다. 게임은 모드로 불러오지 않고 Alchemia만 읽습니다) 게임을 다시 시작하세요."));
        add("screen.alchemia.missing_jars.download", pick("Download %s (CurseForge)", "%s 받기 (CurseForge)"));
        add("screen.alchemia.missing_jars.folder", pick("Open the mods folder", "mods 폴더 열기"));
        add("entity.alchemia.bottle_taint", pick("Bottled Taint", "병에 든 오염"));
        for (String kind : new String[] {"air_arrow", "fire_arrow", "order_arrow"}) {
            add("death.attack.alchemia." + kind, pick("%1$s was shot by a primal arrow",
                    "%1$s이(가) 원시 화살에 맞았다"));
            add("death.attack.alchemia." + kind + ".player", pick("%1$s was shot by %2$s",
                    "%1$s이(가) %2$s에게 원시 화살로 맞았다"));
        }
        addItem(ModItems.SINISTER_STONE, pick("Sinister Lodestone", "불길한 자석"));
        add("subtitles.alchemia.key", pick("Dial clicks", "다이얼이 딸깍인다"));
        add("subtitles.alchemia.doorfail", pick("Door holds fast", "문이 버틴다"));
        java.util.Map<net.minecraft.world.item.DyeColor, String[]> dyes = java.util.Map.ofEntries(
                java.util.Map.entry(net.minecraft.world.item.DyeColor.WHITE, new String[] {"White", "흰색"}),
                java.util.Map.entry(net.minecraft.world.item.DyeColor.ORANGE, new String[] {"Orange", "주황색"}),
                java.util.Map.entry(net.minecraft.world.item.DyeColor.MAGENTA, new String[] {"Magenta", "자홍색"}),
                java.util.Map.entry(net.minecraft.world.item.DyeColor.LIGHT_BLUE, new String[] {"Light Blue", "하늘색"}),
                java.util.Map.entry(net.minecraft.world.item.DyeColor.YELLOW, new String[] {"Yellow", "노란색"}),
                java.util.Map.entry(net.minecraft.world.item.DyeColor.LIME, new String[] {"Lime", "연두색"}),
                java.util.Map.entry(net.minecraft.world.item.DyeColor.PINK, new String[] {"Pink", "분홍색"}),
                java.util.Map.entry(net.minecraft.world.item.DyeColor.GRAY, new String[] {"Gray", "회색"}),
                java.util.Map.entry(net.minecraft.world.item.DyeColor.LIGHT_GRAY, new String[] {"Light Gray", "회백색"}),
                java.util.Map.entry(net.minecraft.world.item.DyeColor.CYAN, new String[] {"Cyan", "청록색"}),
                java.util.Map.entry(net.minecraft.world.item.DyeColor.PURPLE, new String[] {"Purple", "보라색"}),
                java.util.Map.entry(net.minecraft.world.item.DyeColor.BLUE, new String[] {"Blue", "파란색"}),
                java.util.Map.entry(net.minecraft.world.item.DyeColor.BROWN, new String[] {"Brown", "갈색"}),
                java.util.Map.entry(net.minecraft.world.item.DyeColor.GREEN, new String[] {"Green", "초록색"}),
                java.util.Map.entry(net.minecraft.world.item.DyeColor.RED, new String[] {"Red", "빨간색"}),
                java.util.Map.entry(net.minecraft.world.item.DyeColor.BLACK, new String[] {"Black", "검은색"}));
        ModBlocks.TALLOW_CANDLES.forEach((dye, candle) -> addBlock(candle,
                pick(dyes.get(dye)[0] + " Tallow Candle", dyes.get(dye)[1] + " 수지 양초")));
        addBlock(ModBlocks.WOODEN_TABLE, pick("Wooden Table", "나무 탁자"));
        addBlock(ModBlocks.DECONSTRUCTION_TABLE, pick("Deconstruction Table", "분해 탁자"));
        add("container.alchemia.deconstruction_table", pick("Deconstruction Table", "분해 탁자"));

        // --- biomes ---
        add("biome.alchemia.magical_forest", pick("Magical Forest", "마법의 숲"));
        add("biome.alchemia.eerie", pick("Eerie", "으스스한 땅"));
        add("biome.alchemia.tainted_land", pick("Tainted Land", "오염된 땅"));

        addItem(ModItems.THAUMOMETER, pick("Thaumometer", "타우모미터"));
        addItem(ModItems.ESSENTIA_RESONATOR, pick("Essentia Resonator", "에센시아 공명기"));
        add("item.alchemia.essentia_resonator.contains", pick("Holds %s %s", "%2$s %1$s 담김"));
        add("item.alchemia.essentia_resonator.draws", pick("Draws %s", "당기는 것: %s"));
        add("item.alchemia.essentia_resonator.anything", pick("any essentia", "모든 에센시아"));
        add("item.alchemia.essentia_resonator.nothing", pick("nothing", "없음"));
        addItem(ModItems.SANITY_CHECKER, pick("Sanity Checker", "정신 검사기"));
        add("item.alchemia.creative_only", pick("Creative only", "크리에이티브 전용"));
        addBlock(ModBlocks.RESEARCH_TABLE, pick("Research Table", "연구 탁자"));
        addBlock(ModBlocks.CRUCIBLE, pick("Crucible", "도가니"));
        addBlock(ModBlocks.ESSENTIA_SMELTER, pick("Essentia Smelter", "에센시아 제련로"));
        addBlock(ModBlocks.ALEMBIC, pick("Arcane Alembic", "비전 증류기"));
        addBlock(ModBlocks.TUBE, pick("Essentia Tube", "에센시아 관"));
        addBlock(ModBlocks.TUBE_VALVE, pick("Essentia Valve", "에센시아 밸브"));
        addBlock(ModBlocks.TUBE_ONEWAY, pick("One-way Essentia Tube", "역류방지 에센시아 관"));
        addBlock(ModBlocks.TUBE_RESTRICT, pick("Restricted Essentia Tube", "제한 에센시아 관"));
        addBlock(ModBlocks.TUBE_FILTER, pick("Essentia Filter Tube", "여과 에센시아 관"));
        addBlock(ModBlocks.TUBE_BUFFER, pick("Essentia Buffer", "에센시아 완충기"));
        add("block.alchemia.tube_filter.open", pick("Lets anything by", "아무것이나 지나간다"));
        add("block.alchemia.tube_filter.only", pick("Lets only %s by", "%s만 지나간다"));
        add("block.alchemia.tube_buffer.empty", pick("Empty", "비어 있다"));
        add("block.alchemia.tube_buffer.holding", pick("%s — %s / %s", "%s — %s / %s"));
        addBlock(ModBlocks.JAR, pick("Warded Jar", "봉인된 단지"));
        addBlock(ModBlocks.VOID_JAR, pick("Void Jar", "공허 단지"));
        add("research.alchemia.clue", pick("You have discovered something that could aid future research",
                "앞으로의 연구에 도움이 될 무언가를 발견했다"));
        add("research.alchemia.needs_knowledge", pick("Needs practical knowledge of %s", "%s에 대한 실제 지식이 필요하다"));
        add("research.alchemia.needs_clue", pick("Something is still to be found out in the world",
                "세상에서 아직 알아내야 할 것이 있다"));
        add("warp.alchemia.headaches", pick("Surely there must be a way to stop these headaches?",
                "이 끔찍한 두통을 멈출 방법이 있지 않을까?"));
        addBlock(ModBlocks.ETHEREAL_BLOOM, pick("Ethereal Bloom", "에테르 꽃"));
        add("entity.alchemia.alumentum", pick("Alumentum", "알루멘텀"));
        addBlock(ModBlocks.ARCANE_PEDESTAL, pick("Arcane Pedestal", "비전 받침대"));
        addBlock(ModBlocks.ELDRITCH_ALTAR, pick("Eldritch Altar", "엘드리치 제단"));
        addBlock(ModBlocks.ELDRITCH_CAP, pick("Eldritch Capstone", "엘드리치 갓돌"));
        addBlock(ModBlocks.ELDRITCH_OBELISK, pick("Eldritch Obelisk", "엘드리치 오벨리스크"));
        addBlock(ModBlocks.ELDRITCH_OBELISK_BODY, pick("Eldritch Obelisk", "엘드리치 오벨리스크"));
        addBlock(ModBlocks.ELDRITCH_PORTAL, pick("Eldritch Portal", "엘드리치 차원문"));
        addBlock(ModBlocks.BANNER, pick("Banner", "깃발"));
        addItem(ModItems.CRIMSON_BANNER, pick("Crimson Cult Banner", "진홍 교단 깃발"));
        addItem(ModItems.PRIMORDIAL_PEARL, pick("Primordial Pearl", "원시 진주"));
        addItem(ModItems.LOOT_BAG_COMMON, pick("Bag of Loot", "전리품 주머니"));
        addItem(ModItems.LOOT_BAG_UNCOMMON, pick("Bag of Uncommon Loot", "드문 전리품 주머니"));
        addItem(ModItems.LOOT_BAG_RARE, pick("Bag of Rare Loot", "귀한 전리품 주머니"));
        String[][] banners = {{"white", "White Banner", "흰 깃발"}, {"orange", "Orange Banner", "주황 깃발"},
                {"magenta", "Magenta Banner", "자홍 깃발"}, {"light_blue", "Light Blue Banner", "하늘색 깃발"},
                {"yellow", "Yellow Banner", "노란 깃발"}, {"lime", "Lime Banner", "연두 깃발"},
                {"pink", "Pink Banner", "분홍 깃발"}, {"gray", "Gray Banner", "회색 깃발"},
                {"light_gray", "Light Gray Banner", "연회색 깃발"}, {"cyan", "Cyan Banner", "청록 깃발"},
                {"purple", "Purple Banner", "보라 깃발"}, {"blue", "Blue Banner", "파란 깃발"},
                {"brown", "Brown Banner", "갈색 깃발"}, {"green", "Green Banner", "초록 깃발"},
                {"red", "Red Banner", "빨간 깃발"}, {"black", "Black Banner", "검은 깃발"}};
        for (String[] banner : banners) {
            add("item.alchemia.banner." + banner[0], pick(banner[1], banner[2]));
        }
        addBlock(ModBlocks.ANCIENT_STONE.block(), pick("Ancient Stone", "고대 돌"));
        addBlock(ModBlocks.ANCIENT_STONE.stairs(), pick("Ancient Stone Stairs", "고대 돌 계단"));
        addBlock(ModBlocks.ANCIENT_STONE.slab(), pick("Ancient Stone Slab", "고대 돌 반 블록"));
        addBlock(ModBlocks.ANCIENT_STONE_NO_SPAWN, pick("Ancient Stone", "고대 돌"));
        addBlock(ModBlocks.RUNED_STONE, pick("Runed Stone", "룬 새긴 돌"));
        addBlock(ModBlocks.OBSIDIAN_TILE, pick("Obsidian Tile", "흑요석 타일"));
        addBlock(ModBlocks.OBSIDIAN_TOTEM, pick("Obsidian Totem", "흑요석 토템"));
        addBlock(ModBlocks.CHARGED_OBSIDIAN_TOTEM, pick("Charged Obsidian Totem", "충전된 흑요석 토템"));
        addBlock(ModBlocks.ANCIENT_ROCK, pick("Ancient Rock", "고대 암석"));
        addBlock(ModBlocks.ANCIENT_TILE, pick("Ancient Stone Pedestal", "고대 돌 받침대"));
        addBlock(ModBlocks.GLYPHED_STONE, pick("Glyphed Stone", "문자 새긴 돌"));
        addBlock(ModBlocks.ANCIENT_DOORWAY, pick("Ancient Doorway", "고대 문간"));
        addBlock(ModBlocks.CRUSTED_STONE, pick("Crusted Stone", "딱지 앉은 돌"));
        addBlock(ModBlocks.GLOWING_CRUSTED_STONE, pick("Glowing Crusted Stone", "빛나는 딱지 앉은 돌"));
        addBlock(ModBlocks.LOOT_URN, pick("Ancient Urn", "오래된 항아리"));
        addBlock(ModBlocks.LOOT_CRATE, pick("Old Crate", "오래된 상자"));
        addBlock(ModBlocks.ELDRITCH_NOTHING, pick("Eldritch Nothing", "엘드리치 허무"));
        addBlock(ModBlocks.ELDRITCH_LOCK, pick("Eldritch Lock", "엘드리치 자물쇠"));
        addBlock(ModBlocks.IMPASSABLE, pick("Impassable", "통행 불가"));
        addBlock(ModBlocks.CRAB_SPAWNER, pick("Crab Vent", "게 구멍"));
        addBlock(ModBlocks.LIQUID_DEATH, pick("Liquid Death", "액체 죽음"));
        addItem(ModItems.RUNED_TABLET, pick("Runed Tablet", "룬 석판"));
        addItem(ModItems.MUNDANE_AMULET, pick("Mundane Amulet", "평범한 부적"));
        addItem(ModItems.MUNDANE_RING, pick("Mundane Ring", "평범한 반지"));
        addItem(ModItems.MUNDANE_BELT, pick("Mundane Belt", "평범한 허리띠"));
        add("item.alchemia.apprentice_ring", pick("Apprentice's Ring of %s", "%s의 견습생 반지"));
        ModItems.APPRENTICE_RINGS.values().forEach(ring -> addItem(ring, pick("Apprentice's Ring", "견습생 반지")));
        addItem(ModItems.RUNIC_AMULET, pick("Amulet of Runic Shielding", "룬 보호막 부적"));
        addItem(ModItems.EMERGENCY_RUNIC_AMULET, pick("Amulet of Emergency Shielding", "비상 보호막 부적"));
        addItem(ModItems.PROTECTION_RING, pick("Ring of Protection", "보호의 반지"));
        addItem(ModItems.RUNIC_RING, pick("Ring of Runic Shielding", "룬 보호막 반지"));
        addItem(ModItems.CHARGED_RUNIC_RING, pick("Charged Ring of Shielding", "충전된 보호막 반지"));
        addItem(ModItems.REVITALIZING_RUNIC_RING, pick("Revitalizing Ring of Shielding", "회복의 보호막 반지"));
        addItem(ModItems.RUNIC_GIRDLE, pick("Girdle of Runic Shielding", "룬 보호막 허리띠"));
        addItem(ModItems.KINETIC_RUNIC_GIRDLE, pick("Kinetic Girdle of Shielding", "반동의 보호막 허리띠"));
        addItem(ModItems.VIS_STONE, pick("Vis Stone", "비스 돌"));
        add("item.alchemia.vis_stone.text", pick("Bit by bit, fills the wand in your hand", "손에 든 완드를 조금씩 채운다"));
        add("item.alchemia.vis_amulet.capacity", pick("Holds up to %s of each", "종류마다 %s까지 담는다"));
        add("item.alchemia.vis_amulet.vis", pick("%s %s", "%s %s"));
        addItem(ModItems.VIS_AMULET, pick("Amulet of Vis Storage", "비스 저장 부적"));
        addItem(ModItems.THAUMOSTATIC_GIRDLE, pick("Thaumostatic Girdle", "타우모스태틱 허리띠"));
        add("item.alchemia.runic_charge", pick("Runic shield +%s", "룬 보호막 +%s"));
        addItem(ModItems.TRIPLE_MEAT_TREAT, pick("Triple Meat Treat", "세 고기 간식"));
        addItem(ModItems.MEAT_CHUNKS.get("beef"), pick("Beef Nugget", "소고기 조각"));
        addItem(ModItems.MEAT_CHUNKS.get("chicken"), pick("Chicken Nugget", "닭고기 조각"));
        addItem(ModItems.MEAT_CHUNKS.get("pork"), pick("Pork Nugget", "돼지고기 조각"));
        addItem(ModItems.MEAT_CHUNKS.get("fish"), pick("Fish Nugget", "생선 조각"));
        add("jei.alchemia.instability", pick("Instability: %s", "불안정: %s"));
        add("subtitles.alchemia.runicshieldeffect", pick("Runic shield flares", "룬 보호막이 번쩍인다"));
        add("curios.identifier.necklace", pick("Amulet", "부적"));
        add("curios.identifier.ring", pick("Ring", "반지"));
        add("curios.identifier.belt", pick("Belt", "허리띠"));
        add("item.alchemia.runed_tablet.text", pick("It seems to be part of something larger.",
                "더 큰 무언가의 일부인 것 같다."));
        addItem(ModItems.LIQUID_DEATH_BUCKET, pick("Bucket of Liquid Death", "액체 죽음 양동이"));
        add("subtitles.alchemia.wind", pick("Wind howls", "바람이 운다"));
        add("subtitles.alchemia.pump", pick("Lock turns", "자물쇠가 돈다"));
        add("subtitles.alchemia.runicshieldcharge", pick("Runes catch", "룬이 깨어난다"));
        add("subtitles.alchemia.evilportal", pick("Way hums", "길이 웅웅거린다"));
        add("subtitles.alchemia.poof", pick("Something vanishes in a puff", "펑 하고 연기가 터진다"));
        add("subtitles.alchemia.spill", pick("Crucible spills", "도가니가 넘친다"));
        add("subtitles.alchemia.bubble", pick("Crucible bubbles", "도가니가 보글거린다"));
        add("subtitles.alchemia.jar", pick("Glass clinks", "유리가 달그락거린다"));
        add("subtitles.alchemia.page", pick("Page rustles", "종이가 바스락거린다"));
        add("subtitles.alchemia.crystal", pick("Crystal chimes", "수정이 울린다"));
        add("subtitles.alchemia.craftfail", pick("Working fails", "작업이 실패한다"));
        add("subtitles.alchemia.cameraticks", pick("Focus clicks into place", "초점이 딸깍 끼워진다"));
        add("subtitles.alchemia.squeek", pick("Valve squeaks", "밸브가 끼익거린다"));
        add("subtitles.alchemia.creak", pick("Tube creaks", "관이 삐걱거린다"));
        add("subtitles.alchemia.rumble", pick("Ground rumbles", "땅이 우르릉거린다"));
        add("subtitles.alchemia.fireloop", pick("Flames roar", "불길이 으르렁거린다"));
        add("subtitles.alchemia.brain", pick("Brain sighs", "뇌가 한숨을 쉰다"));
        add("subtitles.alchemia.infuserstart", pick("Infusion stirs", "주입이 시작된다"));
        add("subtitles.alchemia.infuser", pick("Infusion hums", "주입 제단이 웅웅거린다"));
        add("subtitles.alchemia.hhon", pick("Mechanism engages", "장치가 맞물린다"));
        add("subtitles.alchemia.hhoff", pick("Mechanism releases", "장치가 풀린다"));
        add("subtitles.alchemia.write", pick("Quill scratches", "깃펜이 사각거린다"));
        add("subtitles.alchemia.erase", pick("Ink is scraped away", "잉크를 긁어낸다"));
        add("subtitles.alchemia.swing", pick("Blade sweeps", "칼날이 휩쓴다"));
        add("subtitles.alchemia.heartbeat", pick("Heart pounds", "심장이 쿵쾅거린다"));
        add("subtitles.alchemia.whispers", pick("Something whispers", "무언가가 속삭인다"));
        addBlock(ModBlocks.INFUSION_MATRIX, pick("Runic Matrix", "룬 결계"));
        addBlock(ModBlocks.ARCANE_PILLAR, pick("Arcane Pillar", "비전 기둥"));
        add("block.alchemia.infusion_matrix.asleep", pick("The stones hang still", "돌이 가만히 떠 있다"));
        add("block.alchemia.infusion_matrix.steady", pick("Awake, and evenly laid out", "깨어 있고, 고르게 놓였다"));
        add("block.alchemia.infusion_matrix.lopsided", pick("Awake, but the ring pulls one way (%s)", "깨어 있지만 고리가 한쪽으로 쏠렸다 (%s)"));
        add("block.alchemia.infusion_matrix.steadied", pick("Awake, and held steady (%s)", "깨어 있고, 단단히 붙들려 있다 (%s)"));
        add("block.alchemia.infusion_matrix.woken", pick("The altar wakes", "제단이 깨어난다"));
        add("block.alchemia.infusion_matrix.unbuilt", pick("The altar is not finished", "제단이 아직 완성되지 않았다"));
        add("block.alchemia.infusion_matrix.busy", pick("Already working", "이미 일하고 있다"));
        add("block.alchemia.infusion_matrix.nothing", pick("What is laid out here makes nothing", "여기 놓인 것으로는 아무것도 되지 않는다"));
        add("block.alchemia.infusion_matrix.gathering", pick("Drawing in what it needs", "필요한 것을 끌어당기고 있다"));
        add("block.alchemia.infusion_matrix.owed", pick("Still thirsty for %s", "아직 %s을(를) 원한다"));
        addItem(ModItems.FILTER, pick("Filter", "여과망"));
        addItem(ModItems.PHIAL, pick("Phial", "유리병"));
        add("item.alchemia.phial.filled", pick("Phial of %s", "%s 유리병"));
        add("item.alchemia.phial.holding", pick("%s — %s points", "%s — %s점"));
        addItem(ModItems.JAR_LABEL, pick("Jar Label", "단지 라벨"));
        add("item.alchemia.jar_label.written", pick("Label: %s", "%s 라벨"));
        add("item.alchemia.jar_label.blank", pick("Nothing written on it yet", "아직 아무것도 적혀 있지 않다"));
        add("block.alchemia.jar.empty", pick("Empty", "비어 있다"));
        add("item.alchemia.jar.labelled", pick("Labelled: %s", "라벨: %s"));
        add("block.alchemia.jar.holding", pick("%s — %s of %s", "%s — %s / %s"));
        add("block.alchemia.alembic.empty", pick("Empty", "비어 있다"));
        add("gui.alchemia.essentia_held", pick("Essentia  %s / %s", "에센시아  %s / %s"));
        add("gui.alchemia.essentia_empty", pick("Nothing in it yet", "아직 아무것도 없다"));
        add("block.alchemia.alembic.holding", pick("%s — %s of %s", "%s — %s / %s"));
        addBlock(ModBlocks.ARCANE_WORKBENCH, pick("Arcane Workbench", "비전 작업대"));

        // --- wand ---
        add("item.alchemia.wand", pick("Wand", "완드"));
        add("item.alchemia.wand.named", pick("%s Capped %s Wand", "%s 씌운 %s 완드"));
        add("item.alchemia.staff.named", pick("%s Capped %s Staff", "%s 씌운 %s 지팡이"));
        add("item.alchemia.sceptre.named", pick("%s Capped %s Sceptre", "%s 씌운 %s 셉터"));
        add("item.alchemia.wand.vis", pick("%s %s / %s", "%s %s / %s"));
        add("item.alchemia.wand.discount", pick("Spends %s%% more", "%s%% 더 씀"));
        add("item.alchemia.wand.discount_for", pick("%s: spends %s%% more", "%s: %s%% 더 씀"));
        add("item.alchemia.wand.focus", pick("Focus: %s", "포커스: %s"));
        add("item.alchemia.wand.focus_fitted", pick("Fitted %s", "%s 끼움"));
        add("item.alchemia.wand.focus_removed", pick("Took off %s", "%s 뺌"));
        add("key.categories.alchemia", "Alchemia");
        add("key.alchemia.change_focus", pick("Change Wand Focus", "완드 포커스 바꾸기"));
        add("key.alchemia.tool_setting", pick("Change Tool Setting", "도구 설정 바꾸기"));
        foci();
        addWandRod("wood", "Wooden", "나무");
        addWandRod("greatwood", "Greatwood", "거대나무");
        addWandRod("silverwood", "Silverwood", "은빛나무");
        addWandRod("reed", "Reed", "갈대");
        addWandRod("obsidian", "Obsidian", "흑요석");
        addWandRod("blaze", "Blaze", "블레이즈");
        addWandRod("ice", "Ice", "얼음");
        addWandRod("quartz", "Quartz", "석영");
        addWandRod("bone", "Bone", "뼈");
        for (String[] staff : new String[][] {{"greatwood", "Greatwood", "거대나무"},
                {"silverwood", "Silverwood", "은빛나무"}, {"reed", "Reed", "갈대"}, {"obsidian", "Obsidian", "흑요석"},
                {"blaze", "Blaze", "블레이즈"}, {"ice", "Ice", "얼음"}, {"quartz", "Quartz", "석영"},
                {"bone", "Bone", "뼈"}, {"primal", "Primal", "원시"}}) {
            add("wand_rod.alchemia." + staff[0] + "_staff", pick(staff[1], staff[2]));
            add("item.alchemia.wand_rod_" + staff[0] + "_staff",
                    pick(staff[1] + " Staff Core", staff[2] + " 지팡이 심"));
        }
        addWandCap("iron", "Iron", "철");
        addWandCap("copper", "Copper", "구리");
        addWandCap("gold", "Gold", "금");
        addWandCap("thaumium", "Thaumium", "타우미움");
        addWandCap("void", "Void", "공허");
        add("gui.alchemia.vis_cost", pick("%s of %s", "%s / %s"));
        add("gui.alchemia.no_wand", pick("A wand must be laid on the bench", "작업대에 완드를 올려야 한다"));
        add("gui.alchemia.not_enough_vis", pick("The wand does not hold enough", "완드에 든 것이 모자라다"));
        add("gui.alchemia.not_researched", pick("You do not know how this is made", "만드는 법을 아직 모른다"));
        addItem(ModItems.SCRIBING_TOOLS, pick("Scribing Tools", "필기구"));
        addItem(ModItems.RESEARCH_NOTES, pick("Research Notes", "연구 노트"));
        addItem(ModItems.THAUMONOMICON, pick("Thaumonomicon", "타우모노미콘"));
        add("research.alchemia.locked", pick("Something must come first", "먼저 알아내야 할 것이 있다"));
        add("research.alchemia.purchase", pick("Click to learn this with your research points",
                "클릭하면 연구 점수로 배운다"));
        add("research.alchemia.short", pick("You do not have the research points for this yet",
                "아직 연구 점수가 모자란다"));
        add("research.alchemia.complete", pick("Research complete", "연구 완료"));
        add("item.alchemia.thaumometer.key", pick("Press %s to change what it reads", "%s 키로 읽을 것을 바꾼다"));
        add("item.alchemia.warping", pick("Warping %s", "뒤틀림 %s"));
        add("item.alchemia.sapless", pick("Lesser Sapping", "약한 흡수"));
        add("item.alchemia.loot_bag.use", pick("Use to open, or keep it to trade", "써서 열거나, 거래용으로 둔다"));
        String[][] charm = {{"It seems to be seeping", "무언가 스며 나오는 것 같다"},
                {"You could swear it is whispering", "속삭이는 소리가 들리는 것만 같다"},
                {"It shakes in your hand", "손 안에서 떨린다"},
                {"Its hum is oddly calming", "웅웅거리는 소리가 묘하게 편안하다"},
                {"Was that a seventh colour?", "방금 일곱 번째 색이 보였던가?"}};
        for (int line = 0; line < charm.length; line++) {
            add("item.alchemia.primal_charm." + line, pick(charm[line][0], charm[line][1]));
        }
        add("item.alchemia.wand.vis_cost", pick(" %s: %s%% of the price", " %s: 값의 %s%%"));
        add("item.alchemia.wand.focus_cost", pick(", %s a cast", ", 한 번에 %s"));
        add("item.alchemia.wand.focus_cost_tick", pick(", %s a tick", ", 틱마다 %s"));
        add("item.alchemia.wand.vis_cost_average", pick("(%s%% of the price on average)", "(평균 값의 %s%%)"));
        add("gui.alchemia.no_ink.0", pick("Your scribing tools have run dry!", "필기구의 잉크가 다 떨어졌다!"));
        add("gui.alchemia.no_ink.1", pick("Refill them to carry on.", "다시 채워야 계속할 수 있다."));
        add("gui.alchemia.manipulator.vis_cost", pick("Vis cost", "비스 값"));
        add("gui.alchemia.manipulator.experience_cost", pick("Experience cost", "경험치 값"));
        add("gui.alchemia.manipulator.start", pick("Start the upgrade", "강화 시작"));
        add("research.alchemia.has_note", pick("You already carry a note for this", "이미 이것의 노트를 지니고 있다"));
        add("research.alchemia.need_scribing", pick("You need scribing tools and paper to take a note",
                "노트를 쓰려면 필기구와 종이가 필요하다"));
        add("research.alchemia.forbidden", pick("Forbidden knowledge (%s)", "금지된 지식 (%s)"));
        String[][] forbidden = {{"Mostly harmless", "거의 무해"}, {"Minor", "가벼움"}, {"Moderate", "보통"},
                {"Dangerous", "위험"}, {"Taboo", "금기"}};
        for (int level = 1; level <= forbidden.length; level++) {
            add("research.alchemia.forbidden." + level, pick(forbidden[level - 1][0], forbidden[level - 1][1]));
        }
        add("research.alchemia.instability", pick("Instability: %s", "불안정도: %s"));
        String[][] instability = {{"Negligible", "미미함", "§1"}, {"Minor", "낮음", "§9"}, {"Moderate", "보통", "§5"},
                {"High", "높음", "§e"}, {"Very High", "매우 높음", "§6"}, {"Dangerous", "위험", "§4"}};
        for (int level = 0; level < instability.length; level++) {
            add("research.alchemia.instability." + level, pick(instability[level][2] + instability[level][0] + "§r",
                    instability[level][2] + instability[level][1] + "§r"));
        }
        add("research.alchemia.construct", pick("Construct", "구조물"));
        add("research.alchemia.primal_aspect", pick("Primal aspect", "원시 상"));
        add("research.alchemia.cant_understand", pick("You lack the knowledge to make sense of this.",
                "이것을 이해할 만한 지식이 없다."));
        add("message.alchemia.primal_charm", pick(
                "Strange energies flicker around the primal charm and fade, and you are left oddly inspired...",
                "원시 부적 주위에 이상한 기운이 일렁이다 사라진다. 묘하게 영감이 떠오른다..."));
        add("item.alchemia.research_notes.unknown", pick("Unread Knowledge", "읽지 않은 지식"));
        add("item.alchemia.research_notes.reveal", pick("Right-click to read it through", "우클릭해서 읽어 본다"));
        add("item.alchemia.research_notes.on", pick("Research Notes: %s", "연구 노트: %s"));
        add("item.alchemia.research_notes.unsolved", pick("Not worked out yet", "아직 풀지 못했다"));
        add("item.alchemia.research_notes.solved", pick("Worked out", "풀어냈다"));

        add("note.alchemia.written", pick("You draw up a fresh set of notes.", "새 연구 노트를 그려냈다."));
        add("note.alchemia.already_carried", pick("You are already carrying those notes.", "이미 그 연구 노트를 지니고 있다."));
        add("note.alchemia.not_ready", pick("There is nothing there to work on yet.", "아직 그것을 연구할 수 없다."));
        add("note.alchemia.no_paper", pick("You have no paper to write on.", "쓸 종이가 없다."));
        addBlock(ModBlocks.NODE_STABILIZER, pick("Node Stabilizer", "노드 안정기"));
        addBlock(ModBlocks.ESSENTIA_RESERVOIR, pick("Essentia Reservoir", "에센시아 저장고"));
        addBlock(ModBlocks.NODE_JAR, pick("Node in a Jar", "병 속의 노드"));
        addBlock(ModBlocks.ADVANCED_NODE_STABILIZER, pick("Advanced Node Stabilizer", "고급 노드 안정기"));
        addBlock(ModBlocks.NODE_TRANSDUCER, pick("Node Transducer", "노드 변환기"));
        addBlock(ModBlocks.VIS_RELAY, pick("Vis Relay", "비스 중계기"));
        addBlock(ModBlocks.WORKBENCH_CHARGER, pick("Vis Charge Relay", "비스 충전 중계기"));
        addBlock(ModBlocks.ENERGIZED_NODE, pick("Energized Aura Node", "활성화된 오라 노드"));
        addBlock(ModBlocks.FLUX_GAS, pick("Flux Gas", "플럭스 기체"));
        addBlock(ModBlocks.TAINT_FIBRE, pick("Fibrous Taint", "오염 섬유"));
        addBlock(ModBlocks.TAINT_SOIL, pick("Tainted Soil", "오염된 흙"));
        addBlock(ModBlocks.TAINT_CRUST, pick("Crusted Taint", "오염 껍질"));
        addBlock(ModBlocks.FLUX_GOO, pick("Flux Goo", "플럭스 구스"));
        addBlock(ModBlocks.AURA_NODE, pick("Aura Node", "오라 노드"));
        addBlock(ModBlocks.SILVERWOOD_KNOT, pick("Silverwood Log", "은빛나무 원목"));
        add("entity.alchemia.aspect_orb", pick("Aspect Orb", "상 구슬"));
        add("entity.alchemia.following_item", pick("Following Item", "따라오는 물건"));
        add("node_type.alchemia.normal", pick("Normal", "평범함"));
        add("node_type.alchemia.unstable", pick("Unstable", "불안정함"));
        add("node_type.alchemia.dark", pick("Sinister", "불길함"));
        add("node_type.alchemia.tainted", pick("Tainted", "오염됨"));
        add("node_type.alchemia.hungry", pick("Hungry", "굶주림"));
        add("node_type.alchemia.pure", pick("Pure", "순수함"));
        add("node_modifier.alchemia.bright", pick("Bright", "밝음"));
        add("node_modifier.alchemia.pale", pick("Pale", "흐림"));
        add("node_modifier.alchemia.fading", pick("Fading", "사그라듦"));
        add("note.alchemia.no_such_mix", pick("These two make nothing", "이 둘로는 아무것도 만들어지지 않는다"));
        add("note.alchemia.copy", pick("Copy these notes", "이 노트를 베낀다"));
        add("note.alchemia.copy_cost", pick("%s: %s", "%s: %s"));
        add("note.alchemia.pinned", pick("Pinned by the subject", "주제가 고정한 자리"));
        add("note.alchemia.would_hold", pick("This would hold", "여기라면 이어진다"));
        add("note.alchemia.would_not_hold", pick("Nothing here to hold on to", "이어 붙일 것이 없다"));
        add("note.alchemia.claim", pick("Worked out. Read it back to learn %s.", "풀어냈다. 손에 들고 우클릭하면 %s을(를) 익한다."));
        add("note.alchemia.learned", pick("You work out %s.", "%s을(를) 알아냈다."));
        add("entity.alchemia.boss.enraged", pick("%s flies into a rage at the weight of your blows.",
                "%s: 거센 일격에 격분한다."));
        add("boss.alchemia.golem", pick("Something huge stands still in the room ahead. Then its old frame starts to hum.",
                "앞 방에 거대한 것이 멈춰 서 있다. 그러다 낡은 몸체가 웅웅 울리기 시작한다."));
        add("boss.alchemia.warden", pick("Darkness gathers over the far pedestal. Something is on its way.",
                "먼 받침대 위로 어둠이 모여든다. 무언가가 오고 있다."));
        add("boss.alchemia.crimson", pick("A red portal tears open close by. The Crimson Cult is coming through; shut it fast.",
                "가까이에서 붉은 차원문이 찢어지듯 열린다. 진홍 교단이 넘어오고 있다. 서둘러 닫아라."));
        add("boss.alchemia.taint", pick("Something wet stirs in the next room, something that keeps on growing.",
                "옆 방에서 축축한 것이 꿈틀거린다. 멈추지 않고 자라나는 무언가다."));
        add("warp.alchemia.secrets", pick("Something murmurs to you, and part of it makes sense.",
                "무언가가 속삭이고, 그중 일부는 이해가 된다."));
        add("warp.alchemia.gained.permanent", pick("You have gained permanent Warp!", "영구 뒤틀림을 얻었다!"));
        add("warp.alchemia.gained.sticky", pick("You have gained Warp!", "뒤틀림을 얻었다!"));
        add("warp.alchemia.gained.temporary", pick("You have gained temporary Warp!", "일시적 뒤틀림을 얻었다!"));
        add("warp.alchemia.lost.permanent", pick("You have lost permanent Warp!", "영구 뒤틀림을 잃었다!"));
        add("warp.alchemia.lost.sticky", pick("You have lost Warp!", "뒤틀림을 잃었다!"));
        add("warp.alchemia.hunger.unsatisfied", pick("Ordinary food does nothing for this hunger.",
                "평범한 음식으로는 이 허기를 달랠 수 없다."));
        add("warp.alchemia.hunger.fading", pick("The hunger starts to ebb.", "허기가 가라앉기 시작한다."));
        add("message.alchemia.no_flight", pick("Something here will not let you stay aloft.",
                "이곳의 무언가가 비행을 막는다."));
        add("message.alchemia.taint_item_poison", pick("The %s melts away and leaves its taint in you.",
                "%s이(가) 녹아내리며 오염을 옮겼다."));
        add("death.attack.alchemia.dissolve", pick("%1$s melted away", "%1$s이(가) 녹아 없어졌다"));
        add("death.attack.alchemia.taint", pick("%1$s was eaten through by Taint", "%1$s이(가) 오염에 잠식되었다"));
        add("death.attack.alchemia.taint.player", pick("%1$s was eaten through by Taint while fighting %2$s",
                "%1$s이(가) %2$s와(과) 싸우다 오염에 잠식되었다"));
        add("death.attack.alchemia.tentacle", pick("%1$s was wrung out by %2$s", "%1$s이(가) %2$s에게 졸려 죽었다"));
        add("death.attack.alchemia.dissolve.player", pick("%1$s melted away while fighting %2$s",
                "%1$s이(가) %2$s와(과) 싸우다 녹아 없어졌다"));
        add("note.alchemia.already_known", pick("You already know that.", "이미 알고 있다."));
        add("note.alchemia.no_ink", pick("Your scribing tools have run dry.", "필기구의 잉크가 말랐다."));

        add("research.alchemia.take_note", pick("Click to draw up notes", "클릭해 연구 노트 그리기"));
        add("research.alchemia.popup", pick("Research notes for %s are now in your pack", "%s의 연구 노트를 가방에 넣었다"));
        add("research.alchemia.crafting", pick("On the bench", "작업대에서"));
        add("research.alchemia.arcane_crafting", pick("At the arcane workbench", "비전 작업대에서"));
        add("research.alchemia.in_crucible", pick("In the crucible", "도가니에서"));
        add("research.alchemia.in_matrix", pick("At the matrix", "룬 결계에서"));
        add("research.alchemia.smelting", pick("In the fire", "불에서"));
        add("research.alchemia.recipe_missing", pick("The page has faded.", "지면이 바래 알아볼 수 없다."));
        add("scan.alchemia.nothing_there", pick("There is nothing there to read.", "읽을 것이 없다."));
        add("scan.alchemia.nothing", pick("You learn nothing from the %s.", "%s에서는 아무것도 알아낼 수 없다."));
        add("scan.alchemia.already_known", pick("The %s holds nothing new.", "%s에는 새로운 것이 없다."));
        add("scan.alchemia.learned", pick("From the %s you gain research points: %s", "%s에서 연구 점수를 얻었다: %s"));
        add("scan.alchemia.points", pick("%s +%s", "%s +%s"));
        add("scan.alchemia.discovered", pick("You have found a new aspect: %s", "새로운 상을 찾았다: %s"));
        add("scan.alchemia.parent", pick("To make sense of this you must first study %s", "이걸 이해하려면 먼저 %s을(를) 알아야 한다"));
        add("scan.alchemia.hint.unread", pick("%s — not yet read", "%s — 아직 읽지 않음"));
        add("scan.alchemia.hint.read", pick("%s — nothing further", "%s — 더 알아낼 것 없음"));

        // --- research categories ---
        String[][] categories = {
                {"basics", "Basics", "기초"},
                {"thaumaturgy", "Thaumaturgy", "마법학"},
                {"alchemy", "Alchemy", "연금술"},
                {"artifice", "Artifice", "기교"},
                {"golemancy", "Golemancy", "골렘학"},
                {"eldritch", "Eldritch", "이계"},
        };
        for (String[] category : categories) {
            add("research_category." + Alchemia.MODID + "." + category[0], pick(category[1], category[2]));
        }

        String[][] research = {
                {"alchemical_duplication", "Alchemical Duplication", "연금 복제",
                 "There are many substances in the world that are alchemical in nature. By carefully adding the proper aspects to them you can make more of them: gunpowder, slime, glowstone, ink and the two prismarines, each doubled.",
                 "세상에는 본디 연금술적인 물질이 많다. 알맞은 상을 조심스레 더하면 그것을 더 만들 수 있다. 화약, 슬라임, 발광석 가루, 먹물, 두 가지 프리즈머린을 각각 둘로 불린다."},
                {"alchemical_manufacture", "Alchemical Manufacture", "연금 제조",
                 "You have mastered the basics of alchemy and are ready to make more complex substances from scratch: clay, cobweb, mossy cobblestone, ice, lava and grass, all hard to come by otherwise.",
                 "연금술의 기초를 익혀 더 복잡한 물질을 처음부터 만들 수 있다. 점토, 거미줄, 이끼 낀 조약돌, 얼음, 용암, 잔디처럼 달리 얻기 어려운 것들이다."},
                {"alumentum", "Alumentum", "알루멘툼",
                 "Coal that has been round again. What comes out of the water holds four times the fire it went in with, and in an essentia smelter it does one thing more: the work goes a fifth quicker while it lasts. A slow furnace is the price of a smelter, and this is the one thing that can be spent against it. Thrown, it goes off where it lands; a dispenser will throw it too.",
                 "한 번 더 돌린 석탄이다. 물에서 나온 것은 들어갈 때의 네 배를 품고 있고, 에센시아 제련로에서는 한 가지를 더 한다 — 타는 동안 일이 5분의 1만큼 빨라진다. 느린 것이 제련로의 값인데, 그 값에 맞설 수 있는 것이 이것 하나다. 던지면 떨어진 곳에서 터진다. 디스펜서로도 던질 수 있다."},
                {"arc_table", "Arcane Workbench", "비전 작업대",
                 "A bench with a cloth laid over it and a place to set a wand down. Lay a wand on a wooden table and it becomes one. What is shaped here costs vis as well as materials, and the vis comes out of the wand — so the bench is only ever as good as what is lying on it.",
                 "천을 덮고 완드를 놓을 자리를 낸 작업대. 나무 탁자에 완드를 올려 두면 이것이 된다. 여기서 만드는 것은 재료 말고도 비스를 먹으며, 그 비스는 완드에서 나온다. 그러니 작업대는 그 위에 놓인 것만큼만 쓸모가 있다."},
                {"arcane_bore", "Arcane Bore", "비전 굴착기",
                 "A machine that carries an excavation focus further than any wand, and without anyone standing over it. It goes directly above or below its base; point it with a wand and give it a redstone signal, and it eats a tunnel out the way it faces, sixty-four blocks deep, sweeping a spiral as it goes. It wants an excavation focus in its left slot and any pickaxe in its right: whatever is worked into either -- force, efficiency, widening, treasure, fortune, silk touch, dowsing -- goes into what it mines. The pickaxe wears a point a block, and the bore stops while it has one left. Everything mined comes out of the base's nozzle, into a container there if there is one; a wand on the base turns the nozzle. Entropy piped into the base drives it fast, twenty blocks a point; without it, it draws entropy out of the air, a block a point and far slower.",
                 "완드로는 닿지 않는 데까지, 지켜보는 사람 없이도 발굴 포커스를 부리는 기계다. 받침 바로 위나 아래에 놓는다. 완드로 방향을 잡고 레드스톤 신호를 주면 바라보는 쪽으로 나선을 그리며 예순네 칸 깊이의 굴을 판다. 왼쪽 칸에 발굴 포커스를, 오른쪽 칸에 아무 곡괭이나 넣는다. 둘에 깃든 것 — 힘, 효율, 넓히기, 보물, 행운, 섬세한 손길, 탐광 — 이 캐는 것에 그대로 들어간다. 곡괭이는 한 칸마다 한 점씩 닳고, 한 점 남으면 굴착기가 멈춘다. 캔 것은 모두 받침의 주둥이로 나온다. 거기 상자가 있으면 상자로. 받침을 완드로 치면 주둥이가 돈다. 받침에 관으로 혼돈을 넣으면 한 점에 스무 칸을 빠르게 판다. 없으면 공기에서 혼돈을 끌어 쓰는데, 한 점에 한 칸이고 훨씬 느리다."},
                {"arcane_ear", "Arcane Ear", "비전 귀",
                 "An ear that hears note blocks. Tune it as you would a note block, a click a semitone up; it listens in the voice of whatever it is fixed to, the way a note block plays in the voice of what it stands on. When a note block within sixty-four blocks plays its note, it gives a short, full redstone pulse, through what it is fixed to as well. It can be fixed to any face.",
                 "소리 블록을 듣는 귀다. 소리 블록처럼 누를 때마다 반음씩 올려 맞춘다. 소리 블록이 딛고 선 것의 음색으로 울리듯, 귀는 붙어 있는 것의 음색으로 듣는다. 64칸 안의 소리 블록이 그 음을 울리면 짧고 꽉 찬 레드스톤 신호를 낸다. 붙은 블록을 통해서도 낸다. 어느 면에나 붙일 수 있다."},
                {"arcane_lamp", "Arcane Lamp", "비전 램프",
                 "A lamp of brass and amber that lights more than itself. Every quarter of a second it sets a point of light down somewhere dark within fifteen blocks, where it can see, so that over a few minutes the cave or cellar round it fills with light from nowhere in particular. Hang it from any face. A redstone signal puts it out, and every light it set down goes out with it.",
                 "놋쇠와 호박으로 만든 램프인데 저 자신보다 넓게 밝힌다. 0.25초마다 열다섯 칸 안의 어두운 곳 중 보이는 곳에 빛 한 점을 놓는다. 몇 분이면 둘레의 동굴이나 지하실이 어디서 오는지 모를 빛으로 찬다. 어느 면에나 매달 수 있다. 레드스톤 신호가 들어오면 꺼지고, 놓아 둔 빛도 모두 함께 꺼진다."},
                {"arcane_spa", "Arcane Spa", "비전 스파",
                 "Throwing salts into water is a chore, easily done away with. The spa takes water, by bucket or by pipe from any side, and bath salts, through its panel or from a hopper on any side but the top, and every two seconds mixes a bucket of the one with a dose of the other and pumps it into the pool above. The pool spreads a block at a time to five by five, wherever there is floor. Switched over on its panel it pumps whatever is in its tank, unmixed -- nearly any liquid that can stand in the world. A redstone signal stops it.",
                 "소금을 물에 던지는 일은 번거롭고, 쉽게 덜 수 있다. 스파는 물을 양동이로든 관으로든 어느 면으로나 받고, 목욕 소금을 화면으로든 위를 뺀 어느 면의 깔때기로든 받는다. 그리고 2초마다 물 한 양동이에 소금 한 줌을 섞어 위쪽 웅덩이로 퍼 올린다. 웅덩이는 바닥이 있는 곳으로 한 칸씩 퍼져 5×5까지 된다. 화면에서 바꾸면 섞지 않고 통에 담긴 것을 그대로 퍼 올린다. 세상에 놓일 수 있는 액체라면 거의 무엇이든 된다. 레드스톤 신호가 들어오면 멈춘다."},
                {"arcane_stone", "Arcane Stone", "비전 석재",
                 "Common stone with a shard worked into it, and it stops being common. It takes the aura the way a wick takes oil, which is why every worthwhile structure in this craft is built of it.",
                 "흔한 돌에 조각을 섞어 넣으면 더는 흔하지 않게 된다. 심지가 기름을 빨아들이듯 오라를 머금는다. 이 기예에서 값나가는 구조물이 하나같이 이것으로 지어지는 이유다."},
                {"armor_fortress", "Fortress Armour", "요새 갑옷",
                 "A finished suit of thaumium goes under the matrix and comes back out as plate. It stops what void metal stops and lasts as long as the thaumium it was, which no single metal manages, and no enchanting table will ever be offered better steel. The more of the four is worn the less any one blow gets through, and a blow of fire or a blast is turned worse than a blade is. Falling does not wear it at all -- whatever the ground does to the wearer, it does nothing to the plate. A mask worked onto the helm does more than look: the grinning devil keeps the worst of warp at bay, the angry ghost withers what strikes its wearer, and the sipping fiend drinks a little life from what its wearer strikes.",
                 "완성된 타우미움 한 벌을 결계 아래에 두면 판금이 되어 나온다. 공허 금속이 막는 만큼 막으면서 원래의 타우미움만큼 간다. 어느 금속 하나로도 둘 다 되지 않는다. 마법 탁자가 이보다 나은 쇠를 받아 본 적도 없다. 넷 중 많이 갖춰 입을수록 한 대가 덜 들어오고, 불과 폭발은 칼날보다 더 많이 튕겨 낸다. 떨어지는 것으로는 닳지 않는다. 땅이 입은 사람에게 무슨 짓을 하든 판금에는 아무 짓도 하지 않는다. 투구에 씌운 가면은 모양만이 아니다. 웃는 악귀는 뒤틀림의 해를 덜어 주고, 성난 망령은 쓴 사람을 친 것을 시들게 하며, 들이켜는 마귀는 쓴 사람이 친 것에게서 생명을 조금 마신다."},
                {"armor_void_fortress", "Void Robes", "공허 로브",
                 "A suit of void metal taken apart on the altar and sewn back onto cloth. It stops what the metal stopped and comes apart as fast as the metal did, and in exchange it takes five parts in a hundred off every price, at each of its three pieces. This one has a hood and no boots -- the metal never made a good shoe, and the robe never made a good helm until there was metal to line it with. Its hood sees what the goggles of revealing see: aura nodes, and the notes of arcane ears.",
                 "공허 금속 한 벌을 제단에서 뜯어 천에 다시 꿰맨 것이다. 금속이 막던 만큼 막고 금속이 부서지던 만큼 빨리 부서지며, 그 대신 세 점이 저마다 모든 값에서 백분의 오를 깎는다. 이쪽은 두건이 있고 신이 없다. 그 금속으로는 쓸 만한 신이 나온 적이 없고, 천으로는 안을 댈 금속이 생기기 전까지 쓸 만한 투구가 나온 적이 없다. 두건은 계시의 고글이 보는 것을 본다. 오라 노드와 비전 귀의 음이다."},
                {"aspects", "Aspects", "상",
                 "Everything is made of six primal essences and the things they combine into. An thaumometer will name them for you, one object at a time, and what it names is written down here as you go. To work out what you have found, set scribing tools down on a wooden table: it becomes a research table.",
                 "모든 것은 여섯 가지 원시 정수와 그것들이 결합한 것으로 이루어져 있다. 타우모미터는 한 번에 하나씩 그것들의 이름을 알려주며, 알아낸 이름은 이곳에 차곡차곡 적힌다. 알아낸 것을 연구하려면 나무 탁자에 필기구를 올려 두어라. 연구 탁자가 된다."},
                {"banners", "Banners", "깃발",
                 "Dyed cloth on a pole, or hung from a wall. Put a filled phial to one to paint its aspect on it; crouch and touch it to wipe it off again.",
                 "장대에 매달거나 벽에 거는 물들인 천이다. 채운 유리병을 대면 그 상을 그려 넣고, 웅크리고 대면 지운다."},
                {"basic_artiface", "Primal Charm", "원시 부적",
                 "Where artifice starts: a shard of every primal and the balanced shard that holds them, worked round a ring of gold. Nothing much is done with a charm on its own; a great deal is built round one. Quicksilver laid on the back of a pane of glass makes a mirror, which is the other thing nearly every device needs.",
                 "인공물이 시작되는 자리다. 원시마다 조각 하나와 그것들을 붙드는 균형 조각을 금 고리에 둘러 엮었다. 부적 하나로 하는 일은 별로 없지만, 이것을 둘러싸고 짓는 것은 많다. 판유리 뒤에 수은을 바르면 거울이 되는데, 장치 거의 모두가 필요로 하는 또 하나다."},
                {"basic_thaumaturgy", "Wands", "완드",
                 "A rod with a cap at each end, and nothing else. The caps let vis in and out; the rod decides how much of it will sit still. It does not fill itself: set it on a recharge pedestal near an aura node, or wear an amulet of vis.",
                 "양 끝에 캡을 씌운 막대, 그게 전부다. 캡은 비스가 드나드는 문이고, 막대는 얼마나 머무를지를 정한다. 스스로 차지는 않는다. 오라 노드 가까이의 재충전 받침대에 올려 두거나 비스 부적을 걸어야 한다."},
                {"bath_salts", "Purifying Bath Salts", "정화의 목욕 소금",
                 "Warp is a danger to the most careful of thaumaturges, and for those who have dabbled a little too much its effects are more than a nuisance. These salts help. Toss them into still water and when they dissolve the water turns to a silvery purifying fluid. Step into it and it soothes away the day, warding you against warp for a while; it is used up doing so. The deeper warp has set in, the shorter the ward. The salts are fragile, and dissolve within ten seconds of being dropped, wherever they lie.",
                 "뒤틀림은 아무리 조심하는 마법사에게도 위험이고, 조금 지나치게 손댄 이에게는 성가신 정도로 끝나지 않는다. 이 소금이 도움이 된다. 고인 물에 던져 두면 녹으면서 물이 은빛 정화의 액체로 바뀐다. 그 안에 들어가면 하루의 피로가 풀리며 한동안 뒤틀림에서 지켜 준다. 그러고 나면 액체는 다 쓰인다. 뒤틀림이 깊이 박혔을수록 지켜 주는 시간은 짧다. 소금은 약해서, 떨어뜨리면 어디에 있든 10초 안에 녹아 버린다."},
                {"bellows", "Bellows", "풀무",
                 "Two boards and a hide, with a nozzle. Set against a furnace they hurry what is in it by half again. Set against an essentia smelter from the side or the back they cut the time it takes to boil anything down by an eighth apiece, three at most. They pump for as long as nothing stops them, and a redstone signal does. They blow the way you were looking when you put them down; crouch to turn them round.",
                 "판자 둘과 가죽 하나에 주둥이를 달았다. 화로에 대면 굽는 것을 절반만큼 더 빨리 굽는다. 에센시아 제련로 옆이나 뒤에 대면 하나마다 끓여 내는 시간을 팔분의 일씩 줄인다. 셋까지다. 무엇이 막기 전까지 계속 불고, 레드스톤 신호가 막는다. 놓을 때 바라보던 쪽으로 분다. 웅크리고 놓으면 반대로 놓인다."},
                {"bone_bow", "Bone Bow", "뼈 활",
                 "Sticks and stones... A bow can be made of bone and string with entropy worked into its heart. It is drawn fully in half the time a bow takes, and looses by itself if held too long; the arrows it sends fly faster and hit harder, though never as a critical shot.",
                 "막대기와 돌멩이로... 뼈와 실로 활을 짜고 그 한가운데에 엔트로피를 불어넣을 수 있다. 활의 절반 시간이면 끝까지 당겨지고, 너무 오래 쥐고 있으면 저절로 쏜다. 쏘아 보낸 화살은 더 빠르게 날아 더 세게 맞힌다. 다만 치명타는 나지 않는다."},
                {"boots_traveller", "Traveller's Boots", "여행자의 장화",
                 "They stop almost nothing. What they are worth is the walking: a step up a whole block without jumping, a push along the ground, a hold on the air that is not quite flying, and a fall that is forgotten as fast as it happens. Somebody who spends the day between a works and a mine will not take them off for a suit that stops arrows.",
                 "막아 주는 것은 거의 없다. 값어치는 걷는 데 있다. 뛰지 않고 한 칸을 오르고, 땅을 밀어 나아가고, 허공에서도 발이 듣고, 떨어지는 동안 떨어진 것이 잊힌다. 하루를 공방과 광산 사이에서 보내는 사람은 화살을 막아 주는 갑옷을 위해 이것을 벗지 않는다."},
                {"bottle_taint", "Bottled Taint", "병에 든 오염",
                 "Why would you want this? Cleaning taint is one thing, but spreading it? A phial of flux steeped in more flux and water concentrates the essence of taint into a bottle that need only be thrown. Where it breaks, everything living nearby is poisoned by the taint, and the ground about it goes over to tainted land with flux goo lying in it. Why you would want to do this is up to you.",
                 "이걸 왜 원하겠는가? 오염을 치우는 것과 퍼뜨리는 것은 다른 일이다. 플럭스 약병을 플럭스와 물에 더 우려내면 오염의 정수가 병 하나에 모이고, 던지기만 하면 된다. 깨진 자리 가까이의 산 것은 모두 오염에 중독되고, 그 주변 땅은 오염된 땅으로 바뀌며 플럭스 끈적이가 고인다. 왜 그러고 싶은지는 당신이 정할 일이다."},
                {"cap_copper", "Copper Caps", "구리 캡",
                 "Copper wastes vis as freely as iron does, a tenth of every working, except where the working is order or entropy. Those two it carries as cleanly as gold.",
                 "구리는 철만큼 비스를 흘려 일할 때마다 열에 하나를 잃는다. 다만 질서와 엔트로피만은 금처럼 깔끔하게 옮긴다."},
                {"cap_gold", "Gold Caps", "금 캡",
                 "Iron grips vis badly and lets a tenth of every working slip. Gold does not. It is softer and dearer and worth both, for the first cap that does not charge for the privilege.",
                 "철은 비스를 어설프게 붙들어 일할 때마다 열에 하나를 흘린다. 금은 그러지 않는다. 무르고 비싸지만 둘 다 값한다. 값을 더 받지 않는 첫 캡이다."},
                {"cap_thaumium", "Thaumium Caps", "타우미움 캡",
                 "Metal that has been taught what it is for. A tenth of every working comes back, which is the first time a cap has given anything rather than taken it.",
                 "무엇에 쓰이는지를 배운 금속. 일할 때마다 열에 하나가 되돌아온다. 캡이 가져가는 대신 내어준 것은 이번이 처음이다."},
                {"cap_void", "Void Metal Wand Caps", "공허 금속 완드 캡",
                 "Caps drawn from void metal, charged on the altar. They give back a third of every working, and are the last caps a wand will ever want.",
                 "공허 금속으로 뽑아 제단에서 깨운 캡이다. 일할 때마다 셋에 하나를 돌려주며, 완드가 바랄 마지막 캡이다."},
                {"centrifuge", "Alchemical Centrifuge", "연금술 원심분리기",
                 "Compound essentia piped in from below is spun until it comes apart, and one of the two things it was made of, either one, is drawn off the top. Only one: the other half is lost in the spinning. It holds one point coming in and one going out, takes nothing while either is full, and will not take the six primals, which have nothing to come apart into. It never pushes; something above has to draw on it. A redstone signal stops it.",
                 "아래에서 관으로 들어온 합성 에센시아를 갈라질 때까지 돌리고, 그것을 이루던 둘 가운데 하나를 위로 뽑아낸다. 하나만이다. 나머지 반은 도는 동안 사라진다. 들어오는 것 하나, 나가는 것 하나만 담고, 어느 쪽이든 차 있으면 받지 않는다. 더 쪼갤 것이 없는 여섯 원시는 받지 않는다. 스스로 밀어내지 않으니 위에서 무언가가 뽑아 가야 한다. 레드스톤 신호가 멈춘다."},
                {"crimson", "The Crimson Cult", "진홍 교단",
                 "Most of the book is in a crabbed script you cannot read, but enough of it is plain to say what the cult is after. Nobody knows where they came from. They are working towards a rite they call Apertis Oculis, the Opening of the Eye. What opening it would do, the book does not say; you doubt very much that it is anything good. Knights in crimson plate and clerics in crimson robes come through rips in the air wherever the cult has a mind to be, and fight as one.",
                 "책 대부분은 읽을 수 없는 꼬부랑 글씨지만, 교단이 무엇을 노리는지 알 만큼은 읽힌다. 그들이 어디서 왔는지는 아무도 모른다. 그들은 '아페르티스 오쿨리스', 곧 눈 뜨기라 부르는 의식을 완성하려 한다. 무엇을 여는 의식인지 책은 말하지 않는다. 좋은 것일 리는 없을 것 같다. 진홍 판금의 기사와 진홍 로브의 사제가 교단이 마음먹은 곳마다 허공의 틈으로 건너와 한 몸처럼 싸운다."},
                {"crucible", "Crucible", "도가니",
                 "A pot of water kept over a fire. Anything dropped into it comes apart into what it is made of, and once the right things are floating in the water, one last thing thrown in boils the lot into something new.",
                 "불 위에 올려 둔 물 냄비. 떨어뜨린 것은 무엇이든 제 본바탕으로 풀어지고, 물에 알맞은 것들이 떠 있게 되면 마지막 하나를 던져 넣어 전부를 새것으로 끓여낸다."},
                {"distil_essentia", "Distillation", "증류",
                 "Burning a thing is a crude way to ask what it is made of, but it is an honest one. A smelter sends the answer up as smoke, and alembics stacked above it catch that smoke one aspect at a time.",
                 "무엇으로 이루어졌는지 묻는 데에 태우는 것은 거칠지만 정직한 방법이다. 제련로가 그 답을 연기로 올려 보내고, 위에 쌓아 올린 증류기가 연기를 상 하나씩 받아 낸다."},
                {"eldritch_major", "Eldritch Revelation", "엘드리치의 계시",
                 "You understand now what the stone rings are. Each is a door to the Outer Lands, held shut by the altar at its heart; the obelisk over it is the lock's weight. The Crimson Cult wants them open. What they would let through, you would rather not see.",
                 "이제 돌 고리가 무엇인지 안다. 저마다 바깥 땅으로 가는 문이고, 한가운데 제단이 그것을 닫아 두며, 그 위의 오벨리스크는 자물쇠의 무게다. 진홍 교단은 그것을 열고 싶어 한다. 그리로 무엇이 건너올지는 보고 싶지 않다."},
                {"eldritch_minor", "Eldritch Epiphany", "엘드리치의 깨달음",
                 "Warp that does not pass has started to teach. In the moments when the world goes wrong you have glimpsed something under it -- a place outside, older than the aura and colder, that leans against this one. The void seed is a little of it: a seed sown in the crucible with darkness and the void worked into it, that grows something the world did not make.",
                 "사라지지 않는 뒤틀림이 무언가를 가르치기 시작했다. 세상이 어긋나는 순간마다 그 밑의 무언가를 언뜻 보았다. 오라보다 오래되고 차가운 바깥의 장소가 이쪽에 기대어 있다. 공허 씨앗은 그것의 한 조각이다. 도가니에 어둠과 공허를 함께 넣어 기른 씨앗은 이 세상이 만들지 않은 것을 키운다."},
                {"elemental_axe", "Axe of the Stream", "흐름의 도끼",
                 "A thaumium axe with water bound into it on the altar. It fells a tree from its top and sends what falls to whoever felled it, and held up it draws every loose thing nearby in. Crouch with it and it is only an axe.",
                 "제단에서 타우미움 도끼에 물을 묶은 것이다. 나무를 꼭대기부터 베고 떨어진 것을 벤 사람에게 보내며, 들고 있으면 둘레의 떨어진 것을 모두 끌어온다. 웅크리고 쓰면 그냥 도끼다."},
                {"elemental_hoe", "Hoe of Growth", "성장의 괭이",
                 "A thaumium hoe with life bound into it on the altar. It tills three by three, and makes things grow where there is nothing to till. Crouch with it and it is only a hoe.",
                 "제단에서 타우미움 괭이에 생명을 묶은 것이다. 3×3으로 갈고, 갈 것이 없으면 자라게 한다. 웅크리고 쓰면 그냥 괭이다."},
                {"elemental_pick", "Pickaxe of the Core", "핵의 곡괭이",
                 "A thaumium pickaxe with fire bound into it on the altar. It refines ore into clusters now and then, sounds out the stone it is tapped against, and sets alight whatever it strikes. Crouch with it and it is only a pickaxe.",
                 "제단에서 타우미움 곡괭이에 불을 묶은 것이다. 광석을 이따금 군집으로 정련하고, 두드린 돌 너머를 짚어 보며, 친 것에 불을 붙인다. 웅크리고 쓰면 그냥 곡괭이다."},
                {"elemental_shovel", "Shovel of the Earthmover", "흙꾼의 삽",
                 "A thaumium shovel with earth bound into it on the altar. It digs three by three, and used against a face it lays three by three of that same block out of the bag; the setting key turns which way the square stands. Crouch with it and it is only a shovel.",
                 "제단에서 타우미움 삽에 흙을 묶은 것이다. 3×3으로 파고, 면에 대고 쓰면 그 블록을 가방에서 꺼내 3×3으로 깐다. 설정 키로 네모가 서는 방향을 바꾼다. 웅크리고 쓰면 그냥 삽이다."},
                {"elemental_sword", "Sword of the Zephyr", "미풍의 검",
                 "A thaumium sword with air bound into it on the altar. It carries a blow on to what is standing about, and held up it raises a whirlwind that lifts its bearer and throws back anything that comes close.",
                 "제단에서 타우미움 검에 공기를 묶은 것이다. 맞은 것 옆에 선 것까지 베고, 들고 있으면 회오리를 일으켜 든 사람을 띄우고 다가오는 것을 밀쳐 낸다."},
                {"ench_fabric", "Enchanted Fabric", "마법 천",
                 "Wool and string are worked together at the bench with a little of all six primals, and what comes off is cloth that will hold a working the way a wand holds vis. Nothing is made of it that could not be made of cloth; what is different is that it does not forget. A robe stops arrows about as well as a shirt does. That is not what it is for. Cloth that remembers a working sits between a wand and the air it draws from, and every price the wand is asked comes down a little. Two parts in a hundred at the chest and at the legs, one at the feet. There is no hood: a head wants something else on it, and the robe was never cut for one.",
                 "양털과 실을 작업대에서 여섯 원시를 조금씩 먹여 가며 함께 짠다. 나오는 것은 완드가 비스를 머금듯 걸린 것을 머금는 천이다. 이것으로 만드는 물건 가운데 천으로 못 만들 것은 없다. 다른 점은 이 천이 잊지 않는다는 것뿐이다. 로브가 화살을 막는 정도는 셔츠와 비슷하다. 그러자고 입는 것이 아니다. 걸린 것을 기억하는 천은 완드와 완드가 길어 올리는 공기 사이에 놓이고, 완드가 치르는 모든 값이 조금씩 내려간다. 가슴과 다리에서 백분의 이, 발에서 백분의 일. 두건은 없다. 머리에는 쓸 것이 따로 있고, 이 로브는 애초에 머리 몫을 재고 자른 것이 아니다."},
                {"enchant", "Enchantments", "마법부여",
                 "New enchantments, found at the enchanting table and in enchanted books. Haste goes on footwear of any kind and makes its wearer quicker on the ground; the higher its level, the quicker. On a thaumostatic harness it makes flying quicker instead. Repair goes on the tools, weapons and armour of thaumaturgy, and mends them, a point or two every two seconds while they are worn or in the hotbar, paid for with vis out of an amulet of vis or a wand you carry. It will not go with unbreaking.",
                 "새 마법부여다. 마법부여대와 마법부여된 책에서 얻는다. 서두름은 어떤 신발에든 붙일 수 있고, 신은 사람을 땅에서 더 빠르게 한다. 단계가 높을수록 빠르다. 타우모스태틱 하네스에 붙이면 대신 나는 속도가 빨라진다. 수리는 마법학의 도구·무기·갑옷에 붙는다. 입거나 핫바에 두면 2초마다 한두 점씩 고치고, 그 값은 비스 부적이나 지닌 완드의 비스로 치른다. 내구성과는 함께 붙지 않는다."},
                {"enter_outer", "The Outer Lands", "바깥 땅",
                 "You have gone through. Beyond the altar is a maze cut out of a black rock that nothing breaks and that the stars show through, and the fog never lifts. Break through to the rock and the void behind it pours out and pulls at you. Somewhere in the maze a runed tablet lies on a pedestal under guard, and somewhere a great hall is sealed with a lock it fits. The way back is the portal you came in by.",
                 "건너왔다. 제단 너머에는 아무것도 부수지 못하고 별이 비쳐 보이는 검은 바위를 깎아 낸 미로가 있고, 안개는 걷히지 않는다. 그 바위까지 뚫으면 뒤에 있던 공허가 쏟아져 나와 몸을 끌어당긴다. 미로 어딘가에 룬 석판이 받침대 위에 지켜지고 있고, 어딘가에는 그것이 맞는 자물쇠로 잠긴 큰 방이 있다. 돌아가는 길은 들어온 차원문이다."},
                {"entropic_processing", "Entropic Processing", "엔트로피 처리",
                 "Sometimes you just want to break things down into their parts, and what is simpler than adding entropy to them? There are several reasons why this is a bad idea, but what is progress without some risk? Bones to bone meal, blaze rods to powder, rotten flesh to leather, wool to string, dirt to mycelium.",
                 "때로는 그저 무언가를 부분으로 쪼개고 싶다. 엔트로피를 더하는 것보다 쉬운 길이 있을까? 좋지 않은 생각인 이유는 여럿이지만, 위험 없는 진보가 어디 있겠는가. 뼈는 뼛가루로, 블레이즈 막대는 가루로, 썩은 살은 가죽으로, 양털은 실로, 흙은 균사체로."},
                {"essentia_crystal", "Essentia Crystallization", "에센시아 결정화",
                 "Essentia piped in at its back is set into crystals one point at a time, which come out of the other end into whatever container stands there, or onto the ground. Any aspect will do. It works on earth drawn out of the air, four points at a time; with none in the air it simply waits. A redstone signal stops it.",
                 "뒤로 관을 통해 들어온 에센시아를 한 점씩 결정으로 굳혀 반대쪽 끝으로 내보낸다. 그쪽에 상자가 있으면 거기에, 없으면 바닥에 떨군다. 어느 상이든 된다. 공기 중의 흙을 네 점씩 끌어다 쓰고, 공기에 흙이 없으면 그저 기다린다. 레드스톤 신호가 멈춘다."},
                {"ethereal_bloom", "Ethereal Bloom", "에테르 꽃",
                 "Shimmerleaf is overshadowed by the silverwood it grows beside, but it has a purifying nature of its own that lies dormant. Woken in a crucible, it becomes an ethereal bloom, which slowly but surely puts land corrupted by magic back the way it was, taint included: few tainted growths survive long outside their own land. It purifies only what its light falls on, out to about eight blocks.",
                 "반짝잎은 곁에 자라는 은빛나무에 가려지지만, 잠들어 있는 정화의 성질을 지녔다. 도가니에서 깨우면 에테르 꽃이 되어, 마법으로 더럽혀진 땅을 느리지만 확실하게 원래대로 되돌린다. 오염도 마찬가지다. 오염된 생장물은 제 땅을 벗어나면 오래 버티지 못한다. 빛이 닿는 곳, 약 8칸까지만 정화한다."},
                {"vis_power", "Harnessing Vis", "비스의 이용",
                 "A node only lets a trickle of vis through, and a drained one takes ages to recover. Pried open, it gives far more. Hold a node with a stabilizer, set a Node Transducer on top of it and give the transducer a redstone signal. The node is emptied as it charges, and in time it becomes an energized node. From then on it can no longer be tapped with a wand, but every tick it gives a little of each primal it was made of, measured in hundredths of a vis. Vis relays within eight blocks carry that on, relay to relay, each taking from one source and passing to any number of others. A shard sets a relay to one primal, and a wand steps through them; a set relay links only with unset ones or ones set alike. Take the stabilizer or the transducer away from an energized node and it bursts into flux. Cut the signal and it slowly turns back into an ordinary node with nothing in it.",
                 "노드는 비스를 조금씩만 흘려보내고, 바닥난 노드는 회복에 오래 걸린다. 그 틈을 억지로 벌리면 훨씬 많이 나온다. 안정기로 노드를 붙잡고 그 위에 노드 변환기를 얹은 뒤 변환기에 레드스톤 신호를 준다. 노드는 충전되는 동안 비워지고, 시간이 지나면 활성화된 노드가 된다. 그때부터는 완드로 끌어쓸 수 없지만, 매 틱마다 자신을 이루던 원초 상을 백분의 일 비스 단위로 조금씩 내놓는다. 여덟 블록 안의 비스 중계기가 이것을 받아 중계기에서 중계기로 나른다. 중계기 하나는 한 곳에서만 받고 여러 곳으로 넘겨준다. 파편을 대면 중계기를 원초 상 하나에 맞추고, 완드를 대면 차례로 바뀐다. 맞춰진 중계기는 맞추지 않은 것이나 같은 상에 맞춘 것하고만 이어진다. 활성화된 노드에서 안정기나 변환기를 치우면 플럭스로 터져 버린다. 신호를 끊으면 천천히 빈 평범한 노드로 돌아간다."},
                {"vis_charge_relay", "Vis Charging Relay", "비스 충전 중계기",
                 "A relay made to sit on an arcane workbench. It draws from the vis net like any other relay and pours what it gets into the wand lying in the workbench, a little of each primal at a time. Slower than a pedestal or your own hand, but it never needs minding.",
                 "아케인 작업대 위에 얹도록 만든 중계기. 다른 중계기처럼 비스 그물에서 끌어와, 작업대에 놓인 완드에 원초 상마다 조금씩 채워 넣는다. 받침대나 손으로 채우는 것보다 느리지만 지켜볼 필요가 없다."},
                {"focal_manipulation", "Focal Manipulator", "포커스 조작기",
                 "A bench for working one more thing into a focus. Five things will go into any focus, one to a rank, and which are on offer depends on the focus and on how deep the rank is -- the shallow ones give a focus more of what it already does, and the deep ones turn it into something else. The price is levels paid up front and vis drawn out of the air afterwards, a little every few ticks, so the bench wants a thick sky above it and a while to work. Take the focus off the bench part-way and the work is lost.",
                 "포커스에 한 가지를 더 박아 넣는 자리다. 어느 포커스든 다섯까지 들어가고 등급마다 하나씩이며, 어떤 것이 올라오는지는 포커스와 등급의 깊이에 달렸다. 얕은 등급은 본래 하던 일을 더 하게 해 주고, 깊은 등급은 아예 다른 것으로 바꾼다. 값은 먼저 경험치 레벨로 치르고 그 뒤로 몇 틱마다 조금씩 공기에서 비스를 길어 올린다. 그래서 하늘이 두터운 곳에 놓아야 하고 시간이 걸린다. 도중에 포커스를 들어내면 하던 일은 사라진다."},
                {"focus_warding", "Wand Focus: Warding", "완드 포커스: 수호",
                 "Use this focus on a solid block and a ward settles over it. The block looks and behaves as it did, but no tool, creature or explosion can break or move it any more. Each block warded costs a little vis. Only the one who laid a ward can lift it: use the focus on a warded block and it, and the warded blocks joined to it, go back to how they were. Blocks that hold anything inside them cannot be warded.",
                 "이 포커스를 단단한 블록에 쓰면 그 위에 수호가 내려앉는다. 블록은 보기에도 쓰기에도 그대로지만, 이제 어떤 도구도 생물도 폭발도 그것을 부수거나 옮기지 못한다. 블록 하나마다 비스가 조금씩 든다. 수호는 건 사람만 거둘 수 있다. 수호된 블록에 포커스를 쓰면 그 블록과 이어진 수호된 블록들이 본래대로 돌아간다. 안에 무언가를 담는 블록에는 수호를 걸 수 없다."},
                {"focus_excavation", "Wand Focus: Excavation", "완드 포커스: 굴착",
                 "Point it at earth or stone and it is dug away. Tougher stuff, and anything that is not of the earth, takes a great deal longer.",
                 "흙이나 돌을 가리키면 파여 나간다. 단단한 것이나 흙의 것이 아닌 것은 훨씬 오래 걸린다."},
                {"focus_fire", "Wand Foci", "완드 포커스",
                 "Vis shards laid round a heart of quartz align into a matrix that shapes vis to one task. Fitted to a wand, such a focus is what the wand does when it is used; press the focus key with a wand in hand to choose among those you carry. The first anybody learns is fire, a cone of elemental flame sprayed for as long as the wand is held.",
                 "석영 심을 둘러 비스 조각을 놓으면 비스를 한 가지 일로 빚는 틀로 정렬된다. 완드에 끼우면 그 포커스가 완드를 쓸 때 하는 일이 된다. 완드를 든 채 포커스 키를 누르면 가진 포커스 중에서 고를 수 있다. 누구나 처음 배우는 것은 불로, 완드를 쥐고 있는 동안 원소의 불길을 원뿔 모양으로 뿜는다."},
                {"focus_frost", "Wand Focus: Frost", "완드 포커스: 서리",
                 "Hurls chunks of ice that bounce off what they hit, so they can be sent round corners or through several foes.",
                 "얼음 덩어리를 던진다. 맞은 곳에서 튕겨 나가므로 모퉁이 너머로 보내거나 여럿을 꿰뚫게 할 수 있다."},
                {"focus_hellbat", "Wand Focus: Nine Hells", "완드 포커스: 아홉 지옥",
                 "Trips to the Nether have taught you to fear its burning bats. Now you can call them up yourself and send them after your enemies.",
                 "네더에 다녀오면서 불타는 박쥐를 두려워하게 되었다. 이제는 직접 불러내 적에게 보낼 수 있다."},
                {"focus_portable_hole", "Wand Focus: Portable Hole", "완드 포커스: 이동식 구멍",
                 "Opens a passage through a wall into the space between spaces, for a few seconds, and then the wall is back. Some matter, and some complicated things, will not let it through.",
                 "벽에 공간과 공간 사이로 통하는 통로를 몇 초 동안 연다. 그 뒤 벽은 돌아온다. 어떤 물질과 복잡한 것들은 뚫리지 않는다."},
                {"focus_pouch", "Focus Pouch", "포커스 주머니",
                 "A belt pouch with a slot for every focus you own, worn or carried. With it on you, a wand can swap its focus for any of those in the pouch without the pouch ever being opened.",
                 "가진 포커스를 하나씩 꽂아 두는 허리 주머니. 차고 있든 들고 있든, 지니고만 있으면 완드가 주머니를 열지 않고도 그 안의 포커스로 바꿔 끼운다."},
                {"focus_primal", "Wand Focus: Primal", "완드 포커스: 원시",
                 "A dangerous, erratic orb of raw primal energy that does terrible damage where it lands. What it costs is never quite the same twice.",
                 "날것의 원시 기운으로 된 위험하고 변덕스러운 구체로, 떨어진 곳에 끔찍한 피해를 준다. 드는 값이 매번 조금씩 다르다."},
                {"focus_shock", "Wand Focus: Shock", "완드 포커스: 전격",
                 "Elemental energy gathered and thrown as a bolt of lightning at whatever you point at.",
                 "원소의 기운을 모아 가리키는 곳에 번개로 던진다."},
                {"focus_trade", "Wand Focus: Equal Trade", "완드 포커스: 등가교환",
                 "Crouch and use it on a block to choose what to trade for. Then strike a block to swap one, or use it to swap a whole swathe. You must carry the blocks you are swapping in, and only blocks open to the air can be swapped.",
                 "웅크리고 블록에 쓰면 바꿔 넣을 것을 고른다. 그다음 블록을 치면 하나를, 쓰면 한 무리를 바꾼다. 바꿔 넣을 블록을 가지고 있어야 하고, 공기에 드러난 블록만 바뀐다."},
                {"goggles", "Goggles of Revealing", "계시의 고글",
                 "Two thaumometers looking through brass. An aura node is invisible to anyone not wearing a pair, which makes these the first thing to build and the last thing to take off: half of what this craft is built on cannot be seen at all until they are on your face.",
                 "놋쇠에 물린 타우모미터 둘. 이것을 쓰지 않은 사람에게 오라 노드는 보이지 않는다. 그래서 가장 먼저 만들고 가장 나중에 벗는 물건이 된다 — 이 기예가 딛고 선 것의 절반이 이걸 쓰기 전에는 아예 보이지 않는다."},
                {"helm_goggles", "Helm of Revealing", "발견의 투구",
                 "Goggles of revealing worked into a fortress helm, so that the helm sees what the goggles see.",
                 "발견의 고글을 요새 투구에 덧대어, 투구가 고글이 보는 것을 보게 한다."},
                {"hover_girdle", "Thaumostatic Girdle", "타우모스태틱 허리띠",
                 "A belt worked with air and motion that takes a third of a block off every fall for every moment its wearer falls, which is enough that most falls do no harm at all.",
                 "공기와 움직임을 엮은 허리띠다. 착용자가 떨어지는 동안 매 순간 낙하 거리를 3분의 1블록씩 덜어 주어, 웬만한 낙하는 아무 해도 없다."},
                {"hover_harness", "Thaumostatic Harness", "타우모스태틱 하네스",
                 "Is it a bird? You have unlocked the secret of flight: a harness that holds you up against gravity. It runs on energy: use it in your hand to open it and set in a jar holding energy, and every point in the jar keeps you aloft for eighteen seconds. Press H while wearing it to switch it on and off; switched on, you fly as you would in creative, only slower. It also takes a little off what wands spend, and more off air. Worn with a thaumostatic girdle it flies faster, but a point lasts under fifteen seconds. Even switched off, it softens a fall.",
                 "새인가? 비행의 비밀을 풀었다. 중력을 거슬러 몸을 붙들어 주는 하네스다. 에너지로 움직인다. 손에 들고 사용해 열고 에너지가 든 단지를 넣으면, 단지의 한 점마다 18초를 떠 있는다. 입은 채 H를 누르면 켜고 끈다. 켜면 크리에이티브처럼 날 수 있지만 그보다 느리다. 완드가 쓰는 비스도 조금 덜어 주고, 공기는 더 덜어 준다. 타우모스태틱 허리띠를 함께 차면 더 빨리 날지만 한 점이 15초를 못 간다. 꺼져 있어도 떨어질 때 충격을 줄여 준다."},
                {"hungry_chest", "Hungry Chest", "굶주린 상자",
                 "A chest in every way, except that whatever comes to rest on its lid it eats: whole stacks where there is room, part of one where there is only room for part. What will not fit stays where it fell. It never pairs into a double chest.",
                 "어느 모로 보나 상자인데, 뚜껑 위에 떨어져 멎은 것을 먹는다. 자리가 있으면 통째로, 일부만 들어가면 일부만 먹는다. 안 들어가는 것은 떨어진 자리에 남는다. 큰 상자로 이어지지 않는다."},
                {"infernal_furnace", "Infernal Furnace", "지옥의 화로",
                 "A furnace of obsidian and nether brick round a heart of lava, which needs no fuel. Build it three blocks every way: nether brick at the corners, obsidian on the edges and the floor, still lava in the middle with air above it, and iron bars in place of one of the four obsidian blocks beside the lava. Work it with a wand. Things dropped in through the top are smelted and spat out where the bars were; anything that will not smelt is burned to nothing. It is slow on its own, and much quicker on fire drawn out of the air; bellows blowing into it from two blocks out make it quicker still. Ores come out with a nugget besides now and then, more often with bellows. A little flux escapes now and again.",
                 "흑요석과 네더 벽돌로 용암의 심장을 감싼 화로로, 연료가 필요 없다. 사방 세 칸으로 쌓는다. 모서리는 네더 벽돌, 변과 바닥은 흑요석, 가운데는 위가 비어 있는 고인 용암, 그리고 용암 옆 흑요석 넷 가운데 하나 자리에 철창. 완드로 다룬다. 위로 떨어뜨린 것은 녹여서 철창이 있던 쪽으로 뱉는다. 녹지 않는 것은 타서 없어진다. 혼자서는 느리지만 공기의 불을 끌어 쓰면 훨씬 빠르고, 두 칸 밖에서 안으로 부는 풀무가 있으면 더 빠르다. 광석은 이따금 덩어리를 하나 더 내놓고, 풀무가 있으면 더 자주 그런다. 이따금 플럭스가 조금 새어 나온다."},
                {"infusion", "Infusion", "주입",
                 "An infusion matrix set over an arcane pedestal, between pillars of arcane stone, makes an altar. Lay things on pedestals around it, strike the matrix with a wand, and they are bound with essentia drawn from nearby jars into whatever lies on the middle pedestal. Whatever stands nearby that does not belong makes the work less steady.",
                 "비전 받침대 위에 주입 매트릭스를 두고 비전석 기둥 사이에 세우면 제단이 된다. 둘레의 받침대에 물건을 올리고 매트릭스를 완드로 치면, 그것들이 근처 단지에서 끌어온 에센시아와 함께 가운데 받침대 위의 물건에 묶인다. 근처에 어울리지 않는 것이 있으면 작업이 덜 안정된다."},
                {"infusion_enchantment", "Infusion Enchantment", "주입 마법부여",
                 "An enchanting table works blind and charges dearly. The altar does neither: the tool goes under the matrix, the ring is laid, and it comes back with one more level of exactly what was asked for. The essentia is only part of the price. Some of it is life, and the matrix takes that as levels of experience from whoever is standing near, one at a time and not quite painlessly; if nobody near has any to give, the essentia it wants keeps climbing while it waits. A second level costs twice the first, and every level of anything else already on the tool adds a tenth more and makes the work less steady. What will not sit together on a table will not sit together here either. Two workings no table offers come with it: haste, for the feet, and repair, which slowly undoes wear.",
                 "마법 부여대는 눈을 가린 채 일하고 값도 비싸게 받는다. 제단은 둘 다 하지 않는다. 도구를 결계 아래에 두고 둘레에 재료를 놓으면, 청한 그것이 정확히 한 단계 더 붙어서 돌아온다. 에센시아는 값의 일부일 뿐이다. 나머지는 생기이고, 결계는 그것을 가까이 선 사람의 경험치에서 한 단계씩, 그리 아프지 않게만은 아니게 거둬 간다. 가까이 줄 사람이 없으면 기다리는 동안 원하는 에센시아가 자꾸 늘어난다. 두 번째 단계는 첫 단계의 두 배가 들고, 도구에 이미 붙은 다른 것의 단계마다 값이 십분의 일씩 오르며 작업도 그만큼 불안해진다. 부여대에서 함께 붙지 않는 것은 여기서도 함께 붙지 않는다. 부여대가 내놓지 않는 둘도 함께 딸려 온다. 발을 재게 하는 신속, 그리고 닳은 것을 천천히 되돌리는 수리다."},
                {"jar_brain", "Brain in a Jar", "단지 속 두뇌",
                 "A zombie's brain, woken and sealed in a warded jar. It keeps some of its hunger, and though it cannot eat brains any more it enjoys the thoughts and experience of whatever dies nearby, drawing them in from six blocks off, up to two thousand. A good shake makes it give some back. When it is full it lets off wisps. It counts as two bookshelves to an enchanting table.",
                 "깨워서 봉인된 단지에 담은 좀비의 두뇌다. 굶주림을 얼마간 간직하고 있어서, 이제 뇌를 먹을 수는 없지만 가까이에서 죽은 것들의 생각과 경험은 즐겨 먹는다. 여섯 칸 밖에서부터 끌어당겨 이천까지 담는다. 세게 흔들면 얼마를 돌려준다. 가득 차면 위로 빛줄기를 피운다. 마법 부여대에는 책장 두 개로 친다."},
                {"jar_label", "Jars and Labels", "단지와 라벨",
                 "Essentia will not sit in the open. A warded jar holds sixty-four of one kind and refuses the rest; a label tells it which kind before there is any, so a shelf can be laid out empty and filled later. A brace lets a jar be filled and never emptied.",
                 "에센시아는 열린 데에 머물지 않는다. 봉인된 단지는 한 가지를 예순넷까지 담고 나머지는 받지 않는다. 라벨은 아직 아무것도 없을 때 무엇을 담을지 미리 일러 주니, 선반을 빈 채로 먼저 늘어놓고 나중에 채울 수 있다. 고정대를 물리면 채우기만 되고 비울 수는 없다."},
                {"jar_void", "Void Jar", "공허 단지",
                 "A warded jar with obsidian and blaze powder worked into it. It holds what any jar holds, but when it is full it goes on taking essentia all the same and lets what will not fit go into the void, now and then leaving a little flux in the air. Put one at the end of a pipe run to keep it moving. It will not draw from other jars.",
                 "흑요석과 블레이즈 가루를 넣어 만든 봉인된 단지다. 다른 단지만큼 담지만, 가득 차도 에센시아를 계속 받아 들어가지 않는 것을 공허로 흘려보낸다. 그때 이따금 공기에 플럭스가 조금 남는다. 관 끝에 두면 관이 막히지 않는다. 다른 단지에서는 끌어오지 않는다."},
                {"know_frag", "Knowledge Fragments", "지식의 조각",
                 "Scraps of lost learning turn up in old and forgotten places. Reading one gives a point or two of every primal aspect, and is gone as soon as it is read. Nine of them pieced together make a set of unread notes; reading those through may turn up research you would not have found otherwise, or else prove a false lead and leave you with most of the scraps back.",
                 "잊힌 옛 장소에서 잃어버린 배움의 부스러기가 나온다. 하나를 읽으면 원시 상마다 연구 점수를 한두 점 얻고, 읽자마자 사라진다. 아홉 개를 맞추면 읽지 않은 노트가 된다. 읽어 보면 달리는 찾지 못했을 연구가 나오기도 하고, 헛짚은 것이라면 부스러기 대부분이 남는다."},
                {"lamp_fertility", "Lamp of Fertility", "풍요의 램프",
                 "An arcane lamp worked on with gold, wheat and carrots. It burns victus, piped in through the face it hangs from, and every fifteen seconds it sets two grown animals of the same kind within seven blocks to courting, at two points a pair. It leaves a pen of more than seven of a kind alone.",
                 "비전 램프에 금과 밀과 당근을 먹인 것이다. 매달린 면으로 관을 대어 생명 에센시아를 태우고, 15초마다 일곱 칸 안의 다 자란 같은 종 동물 둘을 짝짓게 한다. 한 쌍에 두 점이다. 같은 종이 일곱보다 많은 우리는 건드리지 않는다."},
                {"lamp_growth", "Lamp of Growth", "성장의 램프",
                 "An arcane lamp worked on with gold and bone meal. It burns herba, piped in through the face it hangs from, and every point is a hundred nudges to whatever is still growing within six blocks -- each nudge one more turn of growing, taken or not as the plant would take it anyway. It goes dark when it runs out.",
                 "비전 램프에 금과 뼛가루를 먹인 것이다. 매달린 면으로 관을 대어 식물 에센시아를 태우고, 한 점마다 여섯 칸 안에서 아직 자라는 것에 백 번 손을 댄다. 한 번 손댈 때마다 한 번 더 자랄 기회가 생기고, 자라고 말고는 원래 그 식물이 하던 대로다. 다 떨어지면 꺼진다."},
                {"levitator", "Arcane Levitator", "비전 부양기",
                 "Not flight, but the next best thing. A levitator lifts whatever is in front of it -- things dropped, animals, you -- up to eight blocks, or as far as the first solid block. Crouch over one and you are let down slowly. Put on its side it pushes along instead, holding up what it pushes; put it down facing whichever way you like, crouching to turn it round. It asks for nothing to run on. An empty hand on it steps its range through four, eight, sixteen and thirty-two blocks. A redstone signal stops it.",
                 "나는 것은 아니지만 그 다음쯤은 된다. 부양기는 앞에 있는 것 — 떨어진 물건, 동물, 당신 — 을 여덟 칸까지, 아니면 처음 막히는 블록까지 들어 올린다. 그 위에서 웅크리면 천천히 내려온다. 옆으로 눕히면 대신 밀어 보내고, 미는 동안 떠받친다. 어느 쪽으로든 놓을 수 있고, 웅크리고 놓으면 반대로 놓인다. 돌리는 데 드는 것은 없다. 빈손으로 누르면 범위가 넷, 여덟, 열여섯, 서른둘로 바뀐다. 레드스톤 신호가 들어오면 멈춘다."},
                {"liquid_death", "Liquid Death", "액체 죽음",
                 "For external use only. Death, crystal and entropy steeped together in a crucible and caught in a bucket make a liquid so toxic that almost nothing keeps it from dissolving flesh, bone and harder things. Nothing alive, or with any semblance of life, survives it. What essentia a creature held as it dissolved is said to settle out as crystals.",
                 "외용으로만 쓸 것. 죽음·결정·엔트로피를 도가니에서 함께 우려 양동이에 받으면, 살과 뼈와 그보다 단단한 것까지 녹여 버리는 지독한 액체가 된다. 살아 있는 것, 살아 있는 척이라도 하는 것은 아무것도 견디지 못한다. 녹아 버린 것이 지녔던 에센시아는 결정으로 가라앉는다고 한다."},
                {"mask_angry_ghost", "Angry Ghost Faceplate", "성난 망령 가면",
                 "A mask worked onto a fortress helm. The angry ghost withers whatever strikes its wearer.",
                 "요새 투구에 덧댄 가면이다. 성난 망령은 쓴 사람을 친 것을 시들게 한다."},
                {"mask_grinning_devil", "Grinning Devil Faceplate", "웃는 악귀 가면",
                 "A mask worked onto a fortress helm. The grinning devil keeps the worst of warp at bay.",
                 "요새 투구에 덧댄 가면이다. 웃는 악귀는 뒤틀림의 해를 덜어 준다."},
                {"mask_sipping_fiend", "Sipping Fiend Faceplate", "들이켜는 마귀 가면",
                 "A mask worked onto a fortress helm. The sipping fiend drinks a little life from whatever its wearer strikes.",
                 "요새 투구에 덧댄 가면이다. 들이켜는 마귀는 쓴 사람이 친 것에게서 생명을 조금 마신다."},
                {"mirror", "Mirror Magic", "거울 마법",
                 "Two mirrors made a pair pass to each other whatever is thrown or piped into either -- even from one world to another -- but never anything living. Put one up, hold a second against it, then put the second up wherever it should open. A pair is two and only two. A mirror taken down remembers its partner, and either can be put up again elsewhere. Moving a great deal unsettles a pair, and an unsettled mirror is slow to pass things on; it settles with time, quicker with order drawn from the vis net.",
                 "짝을 이룬 두 거울은 어느 한쪽에 던지거나 관으로 넣은 것을 서로 건넨다. 다른 세계로도 건넨다. 살아 있는 것은 건네지 않는다. 하나를 걸고, 둘째 거울을 그것에 대었다가, 둘째를 열고 싶은 곳에 건다. 짝은 둘뿐이다. 떼어 낸 거울은 짝을 기억하니 어느 쪽이든 다른 곳에 다시 걸 수 있다. 많이 건네면 짝이 흔들리고, 흔들린 거울은 건네는 것이 느려진다. 시간이 지나면 가라앉고, 비스 망에서 질서를 끌어오면 더 빨리 가라앉는다."},
                {"mirror_essentia", "Essentia Mirrors", "에센시아 거울",
                 "Essentia cannot be piped through a mirror. But an essentia mirror stands in for whatever essentia is held within eight blocks in front of its partner, so that an altar or a lamp reaching for essentia near one draws on jars by the other. It is unsettled by use as the other mirrors are.",
                 "에센시아는 거울로 관을 통해 넣을 수 없다. 하지만 에센시아 거울은 짝 거울 앞 여덟 칸 안에 담긴 에센시아를 대신해 준다. 한쪽 근처에서 에센시아를 찾는 제단이나 램프가 다른 쪽 단지에서 끌어 쓴다. 다른 거울처럼 쓰면 흔들린다."},
                {"mirror_hand", "Magical Hand Mirror", "마법 손거울",
                 "A mirror on a handle. Held against a magic mirror it remembers it, even one already paired; opened anywhere, whatever is put in it comes out of that mirror. It only sends, never receives.",
                 "손잡이 달린 거울이다. 마법 거울에 대면 그것을 기억한다. 이미 짝이 있는 거울이어도 된다. 어디서든 열어서 넣은 것은 그 거울로 나온다. 보내기만 하고 받지는 않는다."},
                {"nitor", "Nitor", "니토르",
                 "Light with nothing burning under it. It never goes out and never wants feeding, which is worth the glowstone it costs, and it hangs wherever it is put -- floor, wall, ceiling, open air. A flame that needed something to stand on would be a torch. A dye put to one changes its colour and nothing else; there are sixteen and none is the original.",
                 "밑에서 타는 것이 없는 불빛이다. 꺼지지 않고 먹일 것도 없으니 발광석 값을 한다. 바닥이든 벽이든 천장이든 허공이든 놓은 자리에 그대로 걸린다. 받칠 것이 있어야 하는 불꽃은 횃불이다. 염료를 대면 색만 바뀐다. 열여섯 가지가 있고 그중 원래 것은 없다."},
                {"node_jar", "Node in a Jar", "병 속의 노드",
                 "A jar can hold more than essentia. Build a large one around a node -- a three by three box of glass with the node in the middle of it and a lid of wooden slabs on top -- and strike the glass with a wand. The box shrinks around the node into a jar you can carry. The catch is rough: more often than not it leaves the node weaker than it was. Inside the jar the node is frozen as it was caught. It neither regrows nor gives vis, and whatever it had lost it will never get back. To let it go, set the jar down where you want it and use a wand on it; the jar breaks and the node stays.",
                 "병은 에센시아 말고도 담을 수 있다. 노드 둘레에 큰 병을 짓는다. 유리로 3×3 상자를 쌓아 노드를 한가운데 두고, 위에 나무 반 블록으로 뚜껑을 덮은 뒤 지팡이로 유리를 친다. 상자는 노드를 감싼 채 들고 다닐 만한 병으로 줄어든다. 다만 붙잡는 일이 거칠어서, 대개 노드가 전보다 약해진다. 병 안의 노드는 잡힌 그대로 멈춘다. 다시 차오르지도 비스를 내주지도 않으며, 이미 잃은 것은 끝내 되찾지 못한다. 풀어 주려면 원하는 곳에 병을 내려놓고 지팡이를 쓴다. 병은 깨지고 노드는 그 자리에 남는다."},
                {"node_preserve", "Node Preserver", "노드 보존",
                 "You can now hold back as you draw, so a node is always left with at least one vis of every aspect it holds and can grow back. Crouch to take everything anyway. A plain wooden rod or iron caps are too crude for this restraint.",
                 "끌어올 때 손을 늦출 수 있게 되어, 노드에 든 모든 상마다 적어도 비스 하나씩은 남겨 다시 자라게 한다. 그래도 전부 가져가려면 웅크리면 된다. 평범한 나무 막대나 쇠 마개로는 이만큼 조절할 수 없다."},
                {"node_stabilizer_adv", "Advanced Node Stabilizer", "고급 노드 안정기",
                 "An advanced stabilizer does all a lesser one does, with two differences. The node over it still cannot be drained by lesser nodes nearby, but it may now drain them in turn. And it is likelier to mend a node that is unstable or fading. The price is paid by the node it holds: not so much that the node loses vis, but even the brightest node will barely recharge at all while it sits there.",
                 "고급 안정기는 일반 안정기가 하는 일을 다 하되 두 가지가 다르다. 위의 노드는 여전히 둘레의 약한 노드에게 비스를 빼앗기지 않지만, 이제는 거꾸로 그 노드들에게서 빼앗아 올 수 있다. 또 불안정하거나 사그라지는 노드를 고쳐 놓을 가능성도 더 높다. 그 값은 붙들린 노드가 치른다. 비스가 빠져나갈 만큼은 아니지만, 아무리 밝은 노드라도 여기 앉아 있는 동안에는 거의 다시 차오르지 않는다."},
                {"node_stabilizer", "Node Stabilizer", "노드 안정기",
                 "Four pistons and a lock, set under a node. It reaches up and takes hold of the nearest node above it, and its pistons push further out the longer it holds. A held node is not dragged off or swallowed by another. A redstone signal makes it let go.",
                 "노드 밑에 두는 피스톤 넷과 잠금쇠. 위쪽의 가장 가까운 노드를 붙잡고, 오래 붙들수록 피스톤이 더 밀려 나온다. 붙들린 노드는 다른 노드에 끌려가거나 먹히지 않는다. 레드스톤 신호를 주면 놓아준다."},
                {"node_tapper1", "Advanced Node Tapping", "고급 노드 끌어쓰기",
                 "Holding a wand to a node and drawing its vis out used to be a slow business. You have found a better grip on it: each pull now takes twice as much.",
                 "노드에 완드를 대고 비스를 뽑아내는 일은 예전에는 더뎠다. 더 나은 요령을 찾아서, 이제 한 번 끌어올 때마다 두 배를 가져온다."},
                {"node_tapper2", "Master Node Tapping", "노드 끌어쓰기 숙달",
                 "Further practice with nodes. Each pull from a node now takes three times what it once did.",
                 "노드를 다루는 솜씨를 더 다듬었다. 이제 노드에서 한 번 끌어올 때 예전의 세 배를 가져온다."},
                {"nodes", "Auras and Nodes", "오라와 노드",
                 "Vis gathers in the world in knots called nodes, each holding a store of aspects that slowly fills again. A wand held up to a node draws on it. Goggles of revealing or a thaumometer show what a node holds and what kind it is.",
                 "비스는 세상 곳곳에 노드라 불리는 매듭으로 모인다. 노드마다 상을 담고 있고, 그것은 천천히 다시 찬다. 완드를 노드에 대고 있으면 거기서 길어 온다. 발견의 고글이나 타우모미터로 노드가 무엇을 담았는지, 어떤 노드인지 볼 수 있다."},
                {"oculus", "Opening the Eye", "눈 뜨기",
                 "It is simple, and you cannot think why the cult has never seen it. Set four eldritch eyes into the altar at the heart of a stone ring, one to a side, and touch it with a wand holding five hundred of every primal. The way over the altar opens. An eldritch eye is an ender eye worked on the altar with a void seed and gold.",
                 "너무 간단해서 교단이 왜 몰랐는지 모를 일이다. 돌 고리 한가운데 제단에 엘드리치의 눈 넷을 한 면에 하나씩 끼우고, 원시마다 오백씩 담은 완드를 대면 된다. 제단 위의 길이 열린다. 엘드리치의 눈은 엔더의 눈을 공허 씨앗과 금으로 제단에서 주입한 것이다."},
                {"ore", "Ores", "광석",
                 "Sap that hardened around something long ago, and held it there. It breaks out of the ore whole, and takes a polish that the stone around it never will. A metal that will not keep still, coaxed out of cinnabar by fire. It pools rather than sits, and every alchemist learns early to keep a lid on it. Where the aura runs thick, it settles into stone as crystal. Each shade of crystal carries the essence it grew out of, and the stone around it remembers that too. Six shards of one shade, or one of every shade, can be pressed back together into a cluster. A cluster does nothing but catch the light, and it comes apart into its shards again when broken.",
                 "오래전 무언가를 감싼 채 굳어버린 수액. 그것은 아직 갇혀 있다. 광석에서 통째로 떨어져 나오며, 주변의 돌은 결코 내지 못할 광택을 낸다. 가만히 있지 못하는 금속. 불로 진사에서 끌어낸다. 놓아두면 앉지 않고 고이며, 연금술사라면 일찍이 뚜껑을 덮어두는 법부터 배운다. 오라가 짙게 고인 곳에서는 돌 속에 결정으로 내려앉는다. 결정의 빛깔마다 자라난 근원의 정수를 품고 있으며, 주변의 돌 또한 그것을 기억한다. 같은 빛깔의 조각 여섯, 또는 빛깔마다 하나씩을 눌러 붙이면 덩이가 된다. 덩이는 빛을 받아 반짝일 뿐 아무 쓸모가 없고, 깨뜨리면 다시 조각으로 흩어진다."},
                {"outer_rev", "Revelations of the Outer Lands", "바깥 땅의 계시",
                 "Your suspicions are confirmed: this is not the home of the beings you have taken to calling the Eldritch. The place is something else entirely, and you doubt it belongs to reality as you understand it. It is as much a thing of the mind as of stone, and you cannot say whose mind could hold it. Of what is carved on its walls you have made out only a little.",
                 "의심이 맞았다. 이곳은 엘드리치라고 불러 온 존재들의 고향이 아니다. 전혀 다른 무언가이며, 알고 있는 현실에 속한 곳인지도 의심스럽다. 돌로 된 곳인 만큼이나 생각으로 된 곳이기도 한데, 그것을 담을 수 있는 생각이 누구의 것인지는 알 수 없다. 벽에 새겨진 것 가운데 읽어 낸 것은 아직 얼마 되지 않는다."},
                {"pave_travel", "Paving Stone of Travel", "여행의 포석",
                 "Arcane brick whose magical structure you have altered to put a new bounce in the step of anything walking across it. Whatever crosses it is quicker and more agile for a couple of seconds after.",
                 "비전 벽돌의 마법 구조를 바꿔, 그 위를 걷는 것의 발걸음에 새로운 탄력을 불어넣은 포석이다. 그 위를 지나간 것은 몇 초 동안 더 빠르고 날렵해진다."},
                {"pave_ward", "Barrier Stone", "장벽석",
                 "Arcane brick worked into a ward. A barrier stone raises an unseen wall over itself, two blocks high, that no creature will cross; players pass through it, and it keeps golems in or out as well. Anything jumping or flying over is pushed back. Lay them in an unbroken line between what you would keep safe and the world outside; it is not perfectly sure, but it keeps most common threats at bay. A redstone signal turns a stone off. Its runes tell how it is: purple while it holds something back, blue while a signal turns it off, red while something stands where its ward should be.",
                 "비전 벽돌을 결계로 만든 것이다. 장벽석은 자기 위로 두 칸 높이의 보이지 않는 벽을 세우고, 어떤 생물도 그것을 넘지 못한다. 플레이어는 지나갈 수 있고, 골렘도 막는다. 뛰어넘거나 날아 넘으려는 것은 밀려난다. 지키려는 곳과 바깥 사이에 끊김 없이 한 줄로 깔아라. 완벽하지는 않지만 흔한 위협은 대부분 막는다. 레드스톤 신호를 받으면 꺼진다. 위의 룬이 상태를 알려 준다. 보라색은 무언가를 막는 중, 파란색은 신호로 꺼진 것, 빨간색은 결계 자리에 무언가 들어서 있는 것이다."},
                {"pech", "The Pech", "페치",
                 "Small hooded scavengers of the magical forests. They pick up whatever catches their eye and keep it, and they remember who has wronged them. One that has been given something it values may be willing to trade.",
                 "마법의 숲을 떠도는 작은 두건 쓴 넝마주이들이다. 눈에 띄는 것은 무엇이든 주워 간직하고, 자기에게 해를 끼친 자를 기억한다. 아끼는 것을 받은 페치는 거래에 응하기도 한다."},
                {"phial", "Glass Phial", "유리 약병",
                 "A small stoppered phial. Held against a jar it takes a little essentia out, or puts it back in.",
                 "마개를 단 작은 약병이다. 단지에 대면 에센시아를 조금 덜어 내거나 다시 부어 넣는다."},
                {"plants", "Plants and Trees", "풀과 나무",
                 "A tree that grows broader and older than any other. Its trunk thickens where lesser wood would split, and a single one will keep a workshop in timber for a season. Pale wood that draws the aura to itself, and glows faintly for it. Little that is unnatural will settle near one, which makes a grove of them a quiet place to work.",
                 "다른 어떤 나무보다 굵고 오래 자라는 나무. 약한 나무라면 갈라졌을 곳에서 오히려 줄기가 두꺼워진다. 한 그루면 작업장의 한 철 목재를 댈 수 있다. 오라를 끌어당기는 창백한 나무. 그 탓에 희미하게 빛난다. 부자연스러운 것들은 그 곁에 좀처럼 자리 잡지 못하니, 은빛나무 숲은 일하기에 조용한 곳이다."},
                {"adv_alchemy_furnace", "Advanced Alchemical Furnace", "고급 연금술 화로",
                 "The ordinary furnace is slow, eats fuel, and cannot take in much before its slurry turns dangerous. The pearl suggests a better way. Alchemical constructs braced with void metal and steeped in a primordial pearl's strange energy can hold far more slurry and work far faster. Set an alchemical furnace in the middle of a ring of eight advanced constructs, crown it with alchemical constructs on the edges and alembics on the corners, and strike it with a wand. Instead of fuel it is heated by fire vis from a vis relay; entropy vis tears whatever falls into it apart almost at once, and water vis keeps the slurry moving so it never settles. Toss items in from above. It needs a great deal of heat, and keeps drawing fire vis even while idle; entropy and water are spent only on what it melts. Its essentia is drawn off by tubes from the four constructs in the middle of its lower sides.",
                 "보통 화로는 느리고, 연료를 먹으며, 슬러리가 위험해지기 전까지 많이 받지도 못한다. 진주가 더 나은 길을 알려 준다. 공허 금속으로 보강하고 태고의 진주가 내는 기묘한 기운에 담근 연금술 구조체는 훨씬 많은 슬러리를 훨씬 빨리 다룬다. 연금술 화로를 가운데 두고 고급 구조체 여덟 개로 둘러싼 뒤, 위층 모서리 가운데에는 연금술 구조체를, 꼭짓점에는 비전 증류기를 올리고 완드로 친다. 연료 대신 비스 중계기에서 오는 불 비스로 달궈지고, 엔트로피 비스는 떨어진 것을 거의 곧바로 부수며, 물 비스는 슬러리가 가라앉지 않게 계속 휘젓는다. 위에서 물건을 던져 넣는다. 열이 아주 많이 필요하고 놀고 있을 때도 불 비스를 계속 끌어가지만, 엔트로피와 물은 녹일 때만 쓴다. 에센시아는 아래층 네 옆면 가운데의 구조체에서 튜브로 뽑는다."},
                {"essentia_reservoir", "Advanced Essentia Storage", "고급 에센시아 저장",
                 "Jars are fine until there are too many of them. The Essentia Reservoir holds up to 256 points of essentia, and unlike a jar it does not care how many different aspects are mixed inside. It opens on one face only: that is the side a tube must meet it from. It is placed facing the block it was set against, and striking it with a wand turns the opening to the far side of the face struck, or to the struck face itself if you sneak. It cannot be filled or emptied by hand; only tubes reach it, and jars along the same line will draw from it before it draws from them. A comparator beside it reads how full it is. Breaking a full reservoir is a poor idea: everything inside escapes at once as a burst of flux.",
                 "병은 좋지만 너무 많아지면 곤란하다. 에센시아 저장고는 에센시아를 256점까지 담으며, 병과 달리 안에 몇 가지 상이 섞이든 상관하지 않는다. 열린 면은 하나뿐이고, 튜브는 그 면으로만 닿는다. 놓을 때는 맞댄 블록 쪽을 향하며, 완드로 치면 친 면의 반대쪽으로, 웅크리고 치면 친 면 쪽으로 입구가 돌아간다. 손으로 채우거나 비울 수는 없고 튜브로만 닿으며, 같은 줄에 있는 병은 저장고가 병에서 끌어오기 전에 먼저 저장고에서 끌어간다. 비교기를 옆에 두면 얼마나 찼는지 읽을 수 있다. 가득 찬 저장고를 부수는 것은 나쁜 생각이다. 안에 든 것이 한꺼번에 플럭스가 되어 터져 나온다."},
                {"prim_node", "Primordial Node Manipulation", "태고의 노드 다루기",
                 "A reckless idea: press a primordial pearl into an aura node and see what the two raw sources make of each other. The pearl is spent, the node is shaken out of shape, and the blast that follows tears up the ground and leaves flux everywhere. Afterwards the node may hold more of each primal than before, may lose some of its compound aspects, and may even come out brighter. Anyone can try it; having studied it, you push the odds a little your way and the blast is a little smaller.",
                 "무모한 생각이다. 태고의 진주를 오라 노드에 밀어 넣어 두 날것의 근원이 서로를 어떻게 바꾸는지 본다. 진주는 사라지고 노드는 모양이 흔들리며, 뒤따르는 폭발이 땅을 헤집고 사방에 플럭스를 남긴다. 그 뒤 노드는 원초 상을 전보다 더 품게 될 수도, 복합 상 일부를 잃을 수도, 더 밝아질 수도 있다. 누구나 해 볼 수 있지만, 이것을 연구해 두면 운이 조금 더 내 편으로 기울고 폭발도 조금 작아진다."},
                {"prim_pearl", "Primordial Pearl", "태고의 진주",
                 "For once you hold a puzzle you doubt you can solve. The pearl is pure primal essence, yet nothing like the primals you know. Perhaps it is matter left over from the first moments of the world; perhaps it is something older than magic as you understand it. Whichever is true, it holds a vast and nearly limitless power, and it is time to put it to use.",
                 "이번만은 풀 수 없을 것 같은 수수께끼를 손에 쥐었다. 이 진주는 순수한 원시 기운이지만, 알고 있는 원시와는 전혀 다르다. 세상이 처음 생겨날 때 남은 물질일 수도 있고, 지금 알고 있는 마법보다 오래된 무언가일 수도 있다. 어느 쪽이든 거의 끝없는 힘을 품고 있으니, 이제 쓸 때가 되었다."},
                {"primal_arrow", "Primal Arrows", "원시 화살",
                 "Arrows each bound with one primal, laid eight round a shard. Air arrows hurt as an arrow does but as magic, past any armour. Fire arrows burn and set their targets alight. Water arrows chill the target to the bone and slow it badly. Earth arrows simply hit a great deal harder, and knock back further. Order arrows hit a little less but past armour, and leave the target weak. Entropy arrows hit a little less and wither what they strike. A bow reaches for them before any other arrow. They cannot be picked up again, and Infinity spares one only a time in three.",
                 "화살마다 원시 하나를 묶은 것으로, 조각 하나에 화살 여덟을 둘러 만든다. 공기 화살은 화살만큼 다치게 하되 마법이라 어떤 갑옷도 막지 못한다. 불 화살은 불로 다치게 하고 맞은 것에 불을 붙인다. 물 화살은 뼛속까지 얼려 크게 느리게 한다. 흙 화살은 그저 훨씬 세게 맞히고 더 멀리 밀쳐 낸다. 질서 화살은 조금 약하지만 갑옷을 뚫고 맞은 것을 나약하게 한다. 엔트로피 화살은 조금 약하지만 맞은 것을 시들게 한다. 활은 다른 화살보다 이것을 먼저 집는다. 다시 주울 수 없고, 무한은 세 번에 한 번만 아껴 준다."},
                {"primal_crusher", "Primal Crusher", "원시 분쇄기",
                 "Both elemental diggers and both of their void-metal counterparts beaten together round something that should not be able to hold all four. What comes out is a pickaxe and a shovel at once that digs three by three and refines ore as it goes. It has lost the building and the sounding; what is left only breaks things. Like void metal it mends itself, a point a second, and unlike anything else it is uneasy in the hand -- it carries two points of warp while it is held.",
                 "원소 굴착 도구 둘과 그 공허 금속 짝 둘을, 넷을 다 품을 수 없어야 마땅한 것 둘레에 두들겨 합친 것이다. 나온 것은 곡괭이이자 삽이고, 3×3으로 파며 파는 대로 광석을 정련한다. 짓는 일과 짚어 보는 일은 잃었고 남은 것은 부수는 일뿐이다. 공허 금속처럼 초마다 한 점씩 스스로 고쳐지고, 다른 무엇과도 달리 손에 들기가 꺼림칙하다 — 들고 있는 동안 뒤틀림 2를 지닌다."},
                {"pure_copper", "Copper Purification", "구리 정제",
                 "Copper ore can be purified into native clusters the same way iron can.",
                 "구리 광석도 철과 같은 방법으로 정제해 자연 덩어리로 만들 수 있다."},
                {"pure_gold", "Gold Purification", "금 정제",
                 "Gold ore can be purified into native clusters the same way iron can.",
                 "금 광석도 철과 같은 방법으로 정제해 자연 덩어리로 만들 수 있다."},
                {"pure_iron", "Metal Purification", "금속 정제",
                 "Native clusters are rare concentrations of metal in its purest form. You have found a way to purify and concentrate ordinary ore into one; smelted, a cluster gives twice the ingots.",
                 "자연 덩어리는 가장 순수한 금속이 드물게 모인 것이다. 평범한 광석을 정제하고 모아 덩어리로 만드는 법을 찾았다. 녹이면 주괴가 두 배로 나온다."},
                {"res_table", "Research Table", "연구 탁자",
                 "Scribing tools set down on a wooden table make it a research table, where research notes are worked out with ink and paper.",
                 "나무 탁자에 필기구를 내려놓으면 연구 탁자가 된다. 그 위에서 잉크와 종이로 연구 노트를 풀어낸다."},
                {"research", "Research", "연구",
                 "Point a thaumometer at something you have not looked at before and you gain research points in the aspects it is made of, and a few more for any aspect new to you. You cannot make sense of an aspect until you know the two it is made from. Points are spent at a research table: every aspect written on a note costs one, and two aspects can be combined into the one they make. Some places lend the table a free point now and then. Lesser entries in this book are not worked out on paper at all but bought outright with points. Scribing tools hold the ink, and can be filled again.",
                 "타우모미터로 처음 보는 것을 비추면 그것을 이루는 상마다 연구 점수를 얻고, 처음 알게 된 상이면 몇 점을 더 얻는다. 어떤 상을 이루는 두 상을 모르면 그 상은 이해할 수 없다. 점수는 연구 탁자에서 쓴다. 노트에 상을 하나 적을 때마다 한 점이 들고, 두 상을 섞어 그 둘이 만드는 상을 얻을 수도 있다. 어떤 곳에서는 탁자가 이따금 공짜 점수를 내준다. 이 책의 작은 항목들은 종이에 풀지 않고 점수로 바로 산다. 필기구가 잉크를 담으며, 다시 채울 수 있다."},
                {"researcher1", "Research Expertise", "연구 숙련",
                 "You have become more efficient at performing research. Whenever you remove an aspect that you placed in a hex, there is a 25% chance that you will regain the research point. You are also able to see what aspects you need to combine to create an aspect you are hovering over.",
                 "연구가 한결 능숙해졌다. 칸에 놓았던 상을 지우면 25% 확률로 그 점을 돌려받는다. 상 위에 마우스를 올리면 그것을 만드는 데 섞을 두 상이 보인다."},
                {"researcher2", "Research Mastery", "연구 통달",
                 "You have become even more efficient at performing research. Whenever you remove an aspect that you placed in a hex, there is a 50% chance that you will regain the research point. Additionally there is a 10% chance that whenever you place an aspect that it will not cost any research points to do so. Lastly you are able to combine aspects in the research table by shift-clicking on the aspect you wish to create. If you have enough of the component aspects they will automatically combine to create the clicked aspect.",
                 "연구가 더욱 능숙해졌다. 칸에 놓았던 상을 지우면 50% 확률로 그 점을 돌려받는다. 상을 놓을 때 10% 확률로 점이 들지 않는다. 마지막으로 연구 탁자에서 만들고 싶은 상을 Shift를 누른 채 누르면, 섞을 두 상이 넉넉할 때 저절로 섞여 그 상이 만들어진다."},
                {"deconstructor", "Deconstruction Table", "분해 탁자",
                 "When there is nothing left to point a thaumometer at, things can be taken apart instead. Put something in the deconstruction table and it is broken down, slowly, piece by piece. Every compound in it is split into its parts until only primal aspects are left, and at most one of those is made out before the rest is lost. Click the aspect the table shows to take a research point of it. The more there is in a thing, the better the chance anything is made out at all. Hoppers can feed it from the sides and below.",
                 "타우모미터로 비춰 볼 것이 더 없을 때는 사물을 뜯어 볼 수 있다. 분해 탁자에 무언가를 넣으면 하나씩 천천히 부서진다. 그 안의 복합 상은 원초 상만 남을 때까지 쪼개지고, 그 가운데 많아야 하나만 알아낼 뿐 나머지는 사라진다. 탁자에 떠오른 상을 누르면 그 상의 연구 점수를 한 점 얻는다. 담긴 상이 많을수록 무언가를 알아낼 확률이 높다. 깔때기로 옆과 아래에서 채울 수 있다."},
                {"research_dupe", "Research Duplication", "연구 복제",
                 "Once a set of notes is worked out you can copy it at the research table, with a sheet of paper and an ink sac from your pack. Every copy costs the research points the notes first asked for, and one more of each for every copy already made. A copy can be handed to someone else to read.",
                 "다 풀어낸 노트는 연구 탁자에서 베낄 수 있다. 가방에 종이 한 장과 먹물 주머니가 있어야 한다. 베낄 때마다 노트가 처음 요구했던 연구 점수가 들고, 이미 베낀 횟수만큼 상마다 한 점씩 더 든다. 베낀 노트는 다른 사람에게 건네 읽게 할 수 있다."},
                {"rod_blaze", "Blaze Rods", "블레이즈 막대",
                 "A wand rod of blaze, worked on the altar. It holds half as much again as greatwood, and slowly makes fire of its own.",
                 "제단에서 다듬은 블레이즈 막대다. 거대나무보다 절반을 더 담고, 불를 천천히 스스로 만들어 낸다."},
                {"rod_blaze_staff", "Blaze Staff Core", "블레이즈 지팡이 심",
                 "Two blaze rods joined into a staff core. Like the rod, it slowly makes fire of its own.",
                 "블레이즈 막대 둘을 이어 지팡이 심으로 만든 것이다. 막대처럼 불를 천천히 스스로 만들어 낸다."},
                {"rod_bone", "Bone Rods", "뼈 막대",
                 "A wand rod of bone, worked on the altar. It holds half as much again as greatwood, and slowly makes entropy of its own.",
                 "제단에서 다듬은 뼈 막대다. 거대나무보다 절반을 더 담고, 엔트로피를 천천히 스스로 만들어 낸다."},
                {"rod_bone_staff", "Bone Staff Core", "뼈 지팡이 심",
                 "Two bone rods joined into a staff core. Like the rod, it slowly makes entropy of its own.",
                 "뼈 막대 둘을 이어 지팡이 심으로 만든 것이다. 막대처럼 엔트로피를 천천히 스스로 만들어 낸다."},
                {"rod_greatwood", "Greatwood Rods", "거대나무 막대",
                 "Cut from a tree that grew slowly and held on to it. A greatwood rod carries two and a half times what a stick will, which is the difference between working and stopping to wait.",
                 "느리게 자라며 그것을 품어온 나무에서 잘라낸다. 거대나무 막대는 막대기의 두 배 반을 담는다. 일을 계속하느냐 기다리느냐의 차이다."},
                {"rod_greatwood_staff", "Staves", "지팡이",
                 "Two rods joined end to end with a primal charm to hold them true make a staff core, and caps on that make a staff. A staff holds half as much again as a wand of the same wood, works whatever focus is on it a tenth cheaper, and is heavy enough to club something with. It is too long to lie on a workbench, so a wand is still wanted for that.",
                 "막대 둘을 끝과 끝으로 잇고 원시 부적으로 곧게 잡으면 지팡이 심이 되고, 거기에 캡을 씌우면 지팡이가 된다. 지팡이는 같은 나무의 완드보다 절반을 더 담고, 끼운 포커스를 열에 하나만큼 싸게 부리며, 무언가를 후려칠 만큼 묵직하다. 작업대에 눕히기에는 너무 길어서 그 일에는 여전히 완드가 필요하다."},
                {"rod_ice", "Ice Rods", "얼음 막대",
                 "A wand rod of ice, worked on the altar. It holds half as much again as greatwood, and slowly makes water of its own.",
                 "제단에서 다듬은 얼음 막대다. 거대나무보다 절반을 더 담고, 물를 천천히 스스로 만들어 낸다."},
                {"rod_ice_staff", "Ice Staff Core", "얼음 지팡이 심",
                 "Two ice rods joined into a staff core. Like the rod, it slowly makes water of its own.",
                 "얼음 막대 둘을 이어 지팡이 심으로 만든 것이다. 막대처럼 물를 천천히 스스로 만들어 낸다."},
                {"rod_obsidian", "Obsidian Rods", "흑요석 막대",
                 "A wand rod of obsidian, worked on the altar. It holds half as much again as greatwood, and slowly makes earth of its own.",
                 "제단에서 다듬은 흑요석 막대다. 거대나무보다 절반을 더 담고, 흙를 천천히 스스로 만들어 낸다."},
                {"rod_obsidian_staff", "Obsidian Staff Core", "흑요석 지팡이 심",
                 "Two obsidian rods joined into a staff core. Like the rod, it slowly makes earth of its own.",
                 "흑요석 막대 둘을 이어 지팡이 심으로 만든 것이다. 막대처럼 흙를 천천히 스스로 만들어 낸다."},
                {"rod_primal_staff", "Primal Staff", "원시 지팡이 심",
                 "A silverwood rod ringed on the altar with a rod of every primal and two primal charms becomes something more than any of them. A staff on this core makes all six primals of its own, one at a time, and whatever focus is fitted to it works a step harder than it was made to. Knowing how to make it leaves a mark.",
                 "제단 위에서 은빛나무 막대를 모든 원시 상의 막대와 원시 부적 둘로 둘러싸면 그 어느 것보다 나은 것이 된다. 이 심으로 만든 지팡이는 여섯 원시 상을 모두 스스로 하나씩 만들어 내고, 끼운 포커스는 만들어진 것보다 한 단계 세게 일한다. 만드는 법을 아는 것만으로도 흔적이 남는다."},
                {"rod_quartz", "Quartz Rods", "석영 막대",
                 "A wand rod of quartz, worked on the altar. It holds half as much again as greatwood, and slowly makes order of its own.",
                 "제단에서 다듬은 석영 막대다. 거대나무보다 절반을 더 담고, 질서를 천천히 스스로 만들어 낸다."},
                {"rod_quartz_staff", "Quartz Staff Core", "석영 지팡이 심",
                 "Two quartz rods joined into a staff core. Like the rod, it slowly makes order of its own.",
                 "석영 막대 둘을 이어 지팡이 심으로 만든 것이다. 막대처럼 질서를 천천히 스스로 만들어 낸다."},
                {"rod_reed", "Reed Rods", "갈대 막대",
                 "A wand rod of reed, worked on the altar. It holds half as much again as greatwood, and slowly makes air of its own.",
                 "제단에서 다듬은 갈대 막대다. 거대나무보다 절반을 더 담고, 공기를 천천히 스스로 만들어 낸다."},
                {"rod_reed_staff", "Reed Staff Core", "갈대 지팡이 심",
                 "Two reed rods joined into a staff core. Like the rod, it slowly makes air of its own.",
                 "갈대 막대 둘을 이어 지팡이 심으로 만든 것이다. 막대처럼 공기를 천천히 스스로 만들어 낸다."},
                {"rod_silverwood", "Silverwood Rods", "은빛나무 막대",
                 "Silverwood takes to holding vis better than any other wood. A silverwood rod carries twice what a greatwood rod will.",
                 "은빛나무는 어떤 나무보다 비스를 잘 품는다. 은빛나무 막대는 거대나무 막대의 두 배를 담는다."},
                {"rod_silverwood_staff", "Silverwood Staff", "은빛나무 지팡이",
                 "Silverwood takes to being a staff as it took to being a rod: a silverwood staff holds three times what a greatwood rod will.",
                 "은빛나무는 막대가 될 때처럼 지팡이가 되는 것도 잘 받아들인다. 은빛나무 지팡이는 거대나무 막대의 세 배를 담는다."},
                {"runic_armor", "Runic Shielding", "룬 보호막",
                 "Runes cut into a bauble with a primal charm, amber and enchanted cloth hold up a shield over whoever wears it: a pool of hits that are taken before their own, shown as golden hearts. It fills again by itself, a point every two seconds, paying half a point each of air and earth out of an amulet of vis or a carried wand, and waits four seconds after it has been beaten down before it starts. Amulet, ring and girdle hold eight, five and ten.",
                 "부적·호박·마법부여된 천으로 장신구에 새긴 룬이 착용자 위에 보호막을 세운다. 자기 체력보다 먼저 깎이는 몇 번의 타격이고, 황금 하트로 보인다. 스스로 다시 차는데 2초마다 1씩, 그때마다 비스 부적이나 지닌 완드에서 공기와 흙을 반 점씩 치른다. 다 깎이면 4초 기다렸다가 다시 차기 시작한다. 부적·반지·허리띠가 각각 8·5·10을 든다."},
                {"runic_augmentation", "Runic Shielding Augmentation", "룬 보호막 강화",
                 "Any of the mod's armour and any bauble can be worked on the altar to hold one more point of shield: a diamond and salis mundus round it, one salis mundus more for every point it already holds, and essentia that doubles with every point. It can be done again and again, for as long as the essentia can be found.",
                 "이 모드의 갑옷이나 장신구라면 무엇이든 제단에서 보호막을 1 더 들게 할 수 있다. 둘레에 다이아몬드와 소금 문디를 놓되 이미 든 보호막마다 소금 문디를 하나씩 더 놓고, 에센시아는 1마다 두 배가 된다. 에센시아를 구할 수 있는 한 몇 번이고 거듭할 수 있다."},
                {"runic_charged", "Charged Ring of Shielding", "충전된 보호의 반지",
                 "A runic ring that gives up a little shield to bring it back faster. It holds four, and each one worn brings the shield back a quarter faster.",
                 "보호막을 조금 내주고 더 빨리 되찾는 룬 반지다. 4를 들고, 하나 낄 때마다 보호막이 4분의 1씩 빨리 찬다."},
                {"runic_emergency", "Amulet of Emergency Shielding", "비상 보호 부적",
                 "A runic amulet that holds seven, and when the shield is beaten down puts eight back at once, once a minute.",
                 "7을 드는 룬 부적으로, 보호막이 깎이면 8을 곧바로 되돌린다. 1분에 한 번이다."},
                {"runic_healing", "Revitalizing Ring of Shielding", "회복의 보호 반지",
                 "A runic ring that holds four, and when the shield is beaten down mends its wearer for twelve seconds, once in twenty.",
                 "4를 드는 룬 반지로, 보호막이 깎이면 착용자를 12초 동안 낫게 한다. 20초에 한 번이다."},
                {"runic_kinetic", "Kinetic Girdle of Shielding", "반동의 보호 허리띠",
                 "A runic girdle that holds nine, and when the shield is beaten down throws everything near away in a blast that breaks nothing, once in twenty seconds.",
                 "9를 드는 룬 허리띠로, 보호막이 깎이면 아무것도 부수지 않는 폭발로 가까운 것을 날려 보낸다. 20초에 한 번이다."},
                {"sane_soap", "Sanitizing Soap", "정신 정화 비누",
                 "The body can be scrubbed clean, so why not the mind? A block of flesh steeped in a crucible with knowledge, the alien, order and life makes a soap. Hold it and wash for ten seconds: all temporary warp goes, and there is a small chance a point of the warp that sticks goes with it. Warp ward, or standing in purifying fluid while you wash, makes that much likelier. Warp that has been written into you for good is beyond any soap.",
                 "몸을 씻을 수 있다면 정신이라고 못 씻을까. 살덩이 블록을 도가니에서 지식·이질·질서·생명과 함께 우려내면 비누가 된다. 들고 10초 동안 씻으면 일시적 뒤틀림이 모두 씻겨 나가고, 작은 확률로 들러붙은 뒤틀림도 1 줄어든다. 뒤틀림 방호를 받았거나 정화의 액체 속에 서서 씻으면 그 확률이 크게 오른다. 영원히 새겨진 뒤틀림은 어떤 비누로도 지워지지 않는다."},
                {"sanity_check", "Sanity Check", "정신 검사",
                 "There has been a good deal going on in your head lately, and it would be as well to look in and see that all is still in order. An thaumometer turned inwards, with a brain and a mirror to look through, shows how much warp has settled on the mind while it is held: the part that passes off, the part that clings, and the part that will never leave.",
                 "요즘 머릿속이 꽤 어수선했으니 한번 들여다보고 모든 것이 아직 괜찮은지 확인해 두는 편이 좋겠다. 두뇌와 거울을 달아 안쪽을 향하게 한 타우모미터를 손에 들면, 정신에 얼마나 뒤틀림이 쌓였는지 보여 준다. 지나갈 것, 들러붙은 것, 영영 떠나지 않을 것을 나누어서."},
                {"sceptre", "Sceptres", "셉터",
                 "A wand with a crossbar of the same metal as its caps, and a primal charm where the bar crosses the shaft. It holds half as much again as the wand it was built on and makes everything it pays for a tenth cheaper, at the bench as much as through a focus. It is not cheap to make: the bench asks ten times the cost of the cap times the cost of the rod, of every primal. A staff core will not take a crossbar.",
                 "캡과 같은 금속으로 가로대를 대고, 가로대가 자루와 만나는 자리에 원시 부적을 박은 완드다. 바탕이 된 완드보다 절반을 더 담고, 무엇을 치르든 열에 하나만큼 싸게 치른다. 포커스로 일할 때나 작업대에서나 마찬가지다. 만들기는 싸지 않다. 작업대가 캡 값에 막대 값을 곱한 것의 열 배를 원시 상마다 받는다. 지팡이 심에는 가로대를 댈 수 없다."},
                {"sin_stone", "Sinister Lodestone", "불길한 자석",
                 "Studying the rite of the opening eye, you found that the place where the eye opens gives off a distinct energy even while it is shut. Flint infused with the right things lights up whenever it is pointed towards such a place, through stone and all. Its reach is limited, but the ritual stones are hard enough to find that it is worth carrying.",
                 "눈이 열리는 의식을 연구하다가, 눈이 열리는 자리는 닫혀 있을 때도 뚜렷한 기운을 낸다는 것을 알아냈다. 알맞은 것을 주입한 부싯돌은 그런 자리를 향하면 돌벽 너머라도 빛난다. 닿는 거리에는 한계가 있지만, 의식의 돌을 찾기가 워낙 어려워 들고 다닐 만하다."},
                {"table", "Table", "탁자",
                 "A plain wooden table. Set scribing tools on it and it becomes a research table; lay a wand on it and it becomes an arcane workbench.",
                 "평범한 나무 탁자다. 필기구를 올려 두면 연구 탁자가 되고, 완드를 눕혀 두면 비전 작업대가 된다."},
                {"tallow", "Magic Tallow", "마법 수지",
                 "Rotten flesh stewed in a crucible with a little fire renders down to a clean, waxy tallow, which holds an arcane charge well. It is what control seals are made with, and a wick of string set in two of it makes three candles, which a dye colours and bone meal bleaches again.",
                 "썩은 살점을 불을 조금 넣은 도가니에서 고면 깨끗한 밀랍 같은 수지가 된다. 비전의 기운을 잘 붙든다. 제어 봉인을 만드는 데 쓰고, 실 심지를 수지 둘에 박으면 양초 셋이 된다. 염료로 물들이고 뼛가루로 다시 하얗게 한다."},
                {"thaumatorium", "Automated Alchemy", "자동 연금술",
                 "A crucible that works on its own. Stand two alchemical constructs on a crucible and work them with a wand, from the side you want it to face: what it makes comes out of that side, into a container there if there is one, onto the ground if not. Put a catalyst in it and choose, from the recipes you know that catalyst finishes, what it is to make; it draws the essentia up the pipes itself, an aspect at a time, and as long as there is catalyst it makes the thing perfectly, every time. The crucible under it needs no water, but it does need heat: lava, fire or a nitor directly below. It keeps one recipe in mind; every mnemonic matrix fixed to its sides or top, facing in, lets it keep two more. A redstone signal stops it.",
                 "스스로 일하는 도가니다. 도가니 위에 연금술 구조체 둘을 세우고, 앞으로 삼을 쪽에서 완드로 다룬다. 만든 것은 그쪽으로 나온다. 거기에 상자가 있으면 상자로, 없으면 바닥으로. 촉매를 넣고, 그 촉매로 마무리되는 알고 있는 레시피 가운데 무엇을 만들지 고른다. 에센시아는 관으로 상 하나씩 스스로 끌어오고, 촉매가 남아 있는 한 언제나 틀림없이 만든다. 아래의 도가니에 물은 필요 없지만 열은 필요하다. 바로 아래에 용암, 불, 또는 니토르. 레시피는 하나만 기억한다. 옆이나 위에 안쪽을 보게 붙인 기억 행렬 하나마다 둘씩 더 기억한다. 레드스톤 신호가 멈춘다."},
                {"thaumium", "Thaumium", "타우미움",
                 "Iron does not want to be anything else, and a crucible is how you argue with it. Steeped in earth and order it comes out thaumium. The metal is worth forging with. A tool of it cuts about as fast as diamond, lasts twice what iron does, and takes an enchantment better than anything that can be dug up. A suit of it stops what iron stops and outlasts diamond by half again. Nothing about the shapes is new -- the sticks go where they always went.",
                 "철은 다른 것이 되기를 원하지 않으며, 도가니는 그와 다투는 방법이다. 땅과 질서에 담그면 타우미움으로 나온다. 이 금속은 벼려 볼 값어치가 있다. 도구는 다이아몬드만큼 빠르게 깎고 철의 두 배를 가며, 캐낼 수 있는 어떤 것보다 마법을 잘 받는다. 갑옷은 철이 막는 만큼 막으면서 다이아몬드보다 절반 더 간다. 모양은 새로울 것이 없다 — 막대는 늘 있던 자리에 있다."},
                {"thaumometer", "Thaumometer", "타우모미터",
                 "A lens in a frame of gold and shards that names the aspects of whatever it is pointed at. What it reads is written into this book.",
                 "금과 조각으로 틀을 짠 렌즈로, 비추는 것의 상을 알려 준다. 읽어 낸 것은 이 책에 적힌다."},
                {"thaumonomicon", "Thaumonomicon", "타우모노미콘",
                 "Strike a bookshelf with a wand and it gives up this book. It keeps everything you have learned and shows where there is more to find.",
                 "책장을 완드로 치면 이 책이 나온다. 배운 것을 모두 담아 두고, 더 알아낼 것이 어디 있는지 보여 준다."},
                {"trans_copper", "Copper Transmutation", "구리 변환",
                 "Copper nuggets multiply too, steeped in metal with a touch of exchange.",
                 "구리 조각도 금속에 교환을 조금 섞어 담그면 불어난다."},
                {"trans_gold", "Gold Transmutation", "금 변환",
                 "Gold nuggets can be multiplied as iron ones are, steeped in metal and a little greed.",
                 "금 조각도 철 조각처럼 금속과 탐욕을 조금 넣어 불릴 수 있다."},
                {"trans_iron", "Metal Transmutation", "금속 변환",
                 "You have found a way to multiply metals by steeping nuggets of them in metallum and other aspects.",
                 "금속 조각을 메탈룸과 다른 상에 담가 금속을 불리는 법을 찾았다."},
                {"tube_filter", "Sorting the Flow", "흐름 가려 쓰기",
                 "Four ways of telling a length of pipe what to do with what passes through it: let one thing by and turn the rest back, let it by one way only, let it by half as fast, or keep a little in hand for when the works wants it.",
                 "관에게 지나가는 것을 어찌하라 이를 방법 넷. 하나만 지나가게 하고 나머지는 돌려보내거나, 한쪽으로만 내보내거나, 절반만 흘리거나, 공방이 찾을 때를 대비해 조금 쥐고 있게 하거나."},
                {"tubes", "Essentia Tubes", "에센시아 관",
                 "Brass pipe with glass in the middle of it. The far end does the pulling rather than the near one, so a run fills whatever still has room instead of whatever it reached first. A valve on the line shuts it, by hand or by redstone. An essentia resonator held to a vessel or a length of pipe tells what is in it and what it draws through that side.",
                 "가운데에 유리를 끼운 황동 관. 당기는 쪽은 보내는 끝이 아니라 받는 끝이다. 그래서 한 줄기는 먼저 닿은 곳이 아니라 아직 자리가 남은 곳을 채운다. 줄기에 밸브를 물리면 손으로도 레드스톤으로도 막을 수 있다. 에센시아 공명기를 그릇이나 관에 대면 그 안에 무엇이 들었고 그쪽 면으로 무엇을 당기는지 알려 준다."},
                {"vamp_bat", "Upgrade: Vampire Bats", "업그레이드: 흡혈 박쥐",
                 "Vicious little bloodsuckers. At the fifth rank a Nine Hells focus may be given bats that drain the life of what they bite and hand some of it back to whoever called them. The focal manipulator will not offer it until this is understood.",
                 "사나운 작은 흡혈귀들. 아홉 지옥 포커스의 5단계에서, 문 것의 생명을 빨아 일부를 부른 이에게 돌려주는 박쥐를 줄 수 있다. 이것을 알기 전에는 초점 조작기가 내놓지 않는다."},
                {"vis_amulet", "Portable Vis Recharging", "들고 다니는 비스 충전",
                 "An amulet that holds vis of its own, two hundred and fifty of each primal, and pours it a little at a time into the wand in your hand. It fills from a recharge pedestal, or by itself near a vis relay. What runic shielding and repair ask for is taken from it before any wand. The vis stone sometimes found holds a tenth as much.",
                 "원소마다 250씩 비스를 제 안에 담아 두었다가 손에 든 완드에 조금씩 부어 주는 부적이다. 재충전 받침대에서 채우거나, 비스 중계기 곁에 있으면 저절로 찬다. 룬 보호막과 수리가 요구하는 비스는 어느 완드보다 먼저 이것에서 나간다. 가끔 발견되는 비스 돌은 그 10분의 1을 담는다."},
                {"void_metal", "Void Metal", "공허 금속",
                 "A seed steeped in darkness stops being a seed, and what it becomes, steeped again in metal, sets as an ingot. It will not set at all without a point of flux in the water: the metal wants something wrong in it. What is drawn from it gives back a third of every working, and the caps drawn from it are the last a wand will ever want. The other sort of good. It cuts faster and hits harder than anything, reaches what netherite reaches, and wears out in a hundred and fifty swings. A suit of it stops nearly what diamond stops and goes to pieces faster than leather. It is not the better metal; it is the metal for the one job that has to be done now.",
                 "어둠에 담근 씨앗은 씨앗이기를 그만두고, 그렇게 된 것을 다시 금속에 담그면 주괴로 굳는다. 물에 플럭스가 한 점 없으면 아예 굳지 않는다. 이 금속은 제 안에 잘못된 것을 원한다. 여기서 뽑아낸 캡은 일할 때마다 셋에 하나를 돌려주며, 완드가 바랄 마지막 캡이다. 다른 종류의 좋음이다. 무엇보다 빠르게 깎고 세게 치며 네더라이트가 닿는 데까지 닿는데, 백쉰 번을 휘두르면 닳아 없어진다. 갑옷은 다이아몬드에 가깝게 막으면서 가죽보다 빨리 부서진다. 더 나은 금속이 아니라, 지금 당장 해야 하는 한 가지 일을 위한 금속이다."},
                {"wand_ped", "Recharge Pedestal", "재충전 받침대",
                 "Travelling the countryside to fill a wand is all very well, but a pedestal that does it for you is better. Set a wand or an amulet of vis on it and it draws a point at a time, four times a second, from the aura nodes within eight blocks. It leaves each node its last point, unless the wand is the humblest kind, with iron caps or a wooden rod. A hopper can set a wand on it and take one off.",
                 "지팡이를 채우러 들판을 돌아다니는 것도 좋지만, 대신 해 주는 받침대가 더 낫다. 지팡이나 비스 부적을 올려 두면 여덟 칸 안의 오라 노드에서 1초에 네 번, 한 점씩 끌어 채운다. 노드마다 마지막 한 점은 남겨 두는데, 철 캡이나 나무 막대를 쓴 가장 수수한 지팡이라면 그것까지 가져간다. 깔때기로 지팡이를 올리고 내릴 수도 있다."},
                {"flux_scrub", "Flux Scrubber", "플럭스 정화기",
                 "Flux is the mess every thaumaturge leaves sooner or later, and clearing it by hand is tedious work this device does instead. Fixed to a block and fed aer vis through a vis network, it wears down flux goo and flux gas within sixteen blocks of itself, one layer at a time. Some of the magic it scrubs away is not lost: now and then it condenses a point of praecantatio, up to four held at once, which a tube can draw out through the face it is fixed to.",
                 "플럭스는 어느 타우마투르기 술사든 언젠가 남기는 찌꺼기이고, 손으로 치우는 건 지루한 일이다. 그 일을 이 장치가 대신한다. 블록에 붙여 두고 비스 망으로 아에르 비스를 대 주면, 열여섯 칸 안의 플럭스 점액과 플럭스 가스를 한 겹씩 깎아 없앤다. 지워진 마법이 다 사라지지는 않는다. 가끔 프라이칸타티오 한 점으로 맺혀 네 점까지 모이고, 붙어 있는 면으로 관을 대면 뽑아 갈 수 있다."},
                {"wand_ped_foc", "Compound Recharge Focus", "복합 재충전 집속기",
                 "Plenty of nodes hold compound aspects, and until now there was no way to get at that vis. Set this focus on top of a recharge pedestal and whatever wand or amulet sits there can draw compound vis out of the nodes nearby as well. Every point of it is broken down into a single point of one of the primals it is made from, and the rest of its strength is lost -- wasteful, but a beginning.",
                 "복합 상을 품은 노드는 흔한데, 지금껏 그 비스를 쓸 길이 없었다. 이 집속기를 재충전 받침대 위에 얹으면, 받침대에 놓인 지팡이나 부적이 둘레 노드의 복합 비스도 빨아들인다. 한 점마다 그것을 이루는 원초 상 하나의 한 점으로 쪼개지고 나머지 힘은 버려진다. 낭비지만 시작이다."},
                {"grate", "Item Grate", "아이템 격자",
                 "A grate set into the floor, with a hatch to shut it. Open, it lets anything dropped on it fall straight through while people and beasts walk across; shut, it holds everything. Your hand opens and shuts it, and so does redstone -- a signal shuts it. While it is open, a hopper or anything else feeding it from above drops what it is given out underneath.",
                 "바닥에 끼우는 격자로, 덮개로 닫을 수 있다. 열려 있으면 떨어뜨린 것은 그대로 빠져나가고 사람과 짐승은 위를 걸어 다닌다. 닫혀 있으면 무엇이든 받친다. 손으로 여닫을 수 있고 레드스톤으로도 된다. 신호가 들어오면 닫힌다. 열려 있는 동안에는 깔때기 같은 것으로 위에서 넣어 준 것을 아래로 떨어뜨린다."},
                {"warded_arcana", "Warded Arcana", "결계 비전",
                 "A memory can be pressed into a thing that has none, and the first use of it is a door. An arcane door knows who set it up and opens for no one else; it cannot be broken, burned or blown apart, nothing pushes it, and redstone means nothing to it. Its owner takes it down again with a wand, and only its owner can. To let others through, cut a key: an iron key touched to the door by its owner comes away linked to it, and whoever uses that linked key on the door after that can open it for good. A gold key does the same and also lets its holder cut iron keys for the door in turn. Keys are spent when they are used. The arcane pressure plate is warded the same way and keys the same way. Its owner, or anyone holding gold access, cycles it between three settings: it triggers on everything, on everything except its own people, or on its own people alone. A door opens when a plate of its owner's, or of anyone the door lets in, is pressed beside it, and closes when that plate lets up -- so a door can open for you and stay shut for everyone else. Warded glass is only for looking through, but like the rest it is unbreakable by anyone but whoever placed it. Ender pearls thrown near any warded thing are torn apart before they land.",
                 "기억이 없는 물건에도 기억을 눌러 담을 수 있는데, 그것을 처음 써먹은 곳이 문이다. 비전 문은 자기를 세운 사람을 알고, 그 사람에게만 열린다. 부술 수도, 태울 수도, 터뜨릴 수도 없고, 무엇도 밀어내지 못하며, 레드스톤은 아무 뜻도 없다. 거둘 때는 주인이 지팡이로 거두는데, 주인만 그럴 수 있다. 다른 사람을 들이려면 열쇠를 깎는다. 주인이 철 열쇠를 문에 대면 그 문에 이어진 열쇠가 나오고, 그 뒤로 그 열쇠를 문에 쓴 사람은 언제든 문을 열 수 있다. 금 열쇠도 같지만, 받은 사람이 그 문의 철 열쇠를 다시 깎을 수도 있게 된다. 열쇠는 쓰면 사라진다. 비전 압력판도 똑같이 지켜지고 똑같이 열쇠를 받는다. 주인이나 금 열쇠로 들어온 사람이 누르면 세 가지 설정이 돌아간다. 무엇에나 눌리거나, 제 사람만 빼고 눌리거나, 제 사람에게만 눌린다. 문 옆에 문 주인이나 문이 들이는 사람의 압력판이 있으면, 그 판이 눌릴 때 문이 열리고 떼면 닫힌다. 그러니 문이 나에게만 열리고 다른 이에게는 닫혀 있게 할 수 있다. 결계 유리는 내다보는 것 말고는 쓸모가 없지만, 다른 것들처럼 놓은 사람이 아니면 누구도 깨지 못한다. 결계가 걸린 것 가까이에 던진 엔더 진주는 떨어지기도 전에 찢겨 나간다."},
                {"warp", "Warp", "뒤틀림",
                 "Look too long into what should not be, and it begins looking back. The damage is not to the world but to the one studying it, and it does not undo itself with rest.",
                 "있어서는 안 될 것을 오래 들여다보면, 그것도 당신을 들여다보기 시작한다. 상하는 것은 세계가 아니라 그것을 연구하는 자이며, 쉰다고 해서 되돌아오지 않는다."},
        };
        for (String[] entry : research) {
            add("research." + Alchemia.MODID + "." + entry[0], pick(entry[1], entry[2]));
            add("research." + Alchemia.MODID + "." + entry[0] + ".page", pick(entry[3], entry[4]));
        }

        String[][] subtitles = {
                {"alchemical_duplication", "Something from a little more", "조금 더 넣어 하나 더"},
                {"alchemical_manufacture", "Common things, uncommonly made", "흔한 것을 흔치 않게"},
                {"alumentum", "Fire in a bottle", "병에 담은 불"},
                {"arc_table", "Crafting with vis", "비스로 만드는 법"},
                {"arcane_bore", "Digging without hands", "손 없이 파는 법"},
                {"arcane_ear", "Listening for notes", "음을 듣는 귀"},
                {"arcane_lamp", "Light where it is wanted", "필요한 곳에 빛을"},
                {"arcane_spa", "A bath that heals", "치유하는 목욕"},
                {"arcane_stone", "Stone that holds magic", "마법을 품은 돌"},
                {"armor_fortress", "Plate against everything", "모든 것을 막는 판금"},
                {"armor_void_fortress", "Cloth of the void", "공허의 천"},
                {"aspects", "What things are made of", "모든 것을 이루는 것"},
                {"banners", "Colours to fly", "내걸 깃발"},
                {"basic_artiface", "The six in balance", "균형 잡힌 여섯"},
                {"basic_thaumaturgy", "The tool of the trade", "이 일의 도구"},
                {"bath_salts", "A soak against the dark", "어둠을 씻는 목욕"},
                {"bellows", "A breath for the fire", "불에 불어넣는 숨"},
                {"bone_bow", "Quick and quiet", "빠르고 조용하게"},
                {"boots_traveller", "Fleet of foot", "가벼운 발걸음"},
                {"bottle_taint", "Corruption, stoppered", "마개 막은 부패"},
                {"cap_copper", "Better than iron, sometimes", "가끔은 철보다 낫다"},
                {"cap_gold", "Caps of gold", "금 캡"},
                {"cap_thaumium", "Caps of magic metal", "마법 금속 캡"},
                {"cap_void", "Power from beyond", "저 너머의 힘"},
                {"centrifuge", "Spinning things apart", "돌려서 가르기"},
                {"crimson", "Those who serve the dark", "어둠을 섬기는 이들"},
                {"crucible", "Boiling things down", "끓여서 풀어내기"},
                {"distil_essentia", "Essentia from anything", "무엇에서든 에센시아"},
                {"eldritch_major", "Beyond the veil", "장막 너머"},
                {"eldritch_minor", "A glimpse of something else", "다른 무언가의 그림자"},
                {"elemental_axe", "Rivers of wood", "나무의 강"},
                {"elemental_hoe", "The balance of nature", "자연의 균형"},
                {"elemental_pick", "Purifying heat", "정화하는 열"},
                {"elemental_shovel", "Shifting earth", "옮겨지는 땅"},
                {"elemental_sword", "Angry winds", "성난 바람"},
                {"ench_fabric", "Cloth that remembers", "기억하는 천"},
                {"enchant", "Old magic, new uses", "오래된 마법의 새 쓰임"},
                {"enter_outer", "The way through", "건너가는 길"},
                {"entropic_processing", "Breaking things down", "허물어 다시 쓰기"},
                {"essentia_crystal", "Essentia made solid", "굳어진 에센시아"},
                {"ethereal_bloom", "Cleansing blossom", "정화의 꽃"},
                {"focal_manipulation", "Reshaping a focus", "포커스를 다시 빚기"},
                {"vis_power", "Prying a node open", "노드를 억지로 열기"},
                {"vis_charge_relay", "A workbench that fills its wand", "완드를 채우는 작업대"},
                {"focus_warding", "What is yours stays put", "내 것은 그 자리에"},
                {"focus_excavation", "Digging at a distance", "멀리서 파기"},
                {"focus_fire", "Magic at your fingertips", "손끝의 마법"},
                {"focus_frost", "Cold to the bone", "뼛속까지 차갑게"},
                {"focus_hellbat", "Calling up the Nether", "네더를 불러내기"},
                {"focus_portable_hole", "Walking through walls", "벽을 지나가기"},
                {"focus_pouch", "Foci close at hand", "손 닿는 곳의 포커스"},
                {"focus_primal", "All six at once", "여섯을 한꺼번에"},
                {"focus_shock", "Lightning from a wand", "완드에서 번개를"},
                {"focus_trade", "Swap one for another", "하나를 다른 하나로"},
                {"goggles", "Seeing what is there", "거기 있는 것을 보기"},
                {"helm_goggles", "A helm that sees", "보는 투구"},
                {"hover_girdle", "A steadier flight", "더 안정된 비행"},
                {"hover_harness", "Flight on energy", "에너지로 나는 법"},
                {"hungry_chest", "A chest that eats", "먹어 치우는 상자"},
                {"infernal_furnace", "The Nether, bricked up", "벽돌에 가둔 네더"},
                {"infusion", "Binding essentia into things", "물건에 에센시아를 묶기"},
                {"infusion_enchantment", "Tools made better", "더 나아진 도구"},
                {"jar_brain", "Thoughts kept in glass", "유리에 담은 생각"},
                {"jar_label", "Keeping things apart", "섞이지 않게 두기"},
                {"jar_void", "Room for the excess", "넘치는 것을 위한 자리"},
                {"know_frag", "Scraps of lost lore", "잃어버린 지식의 부스러기"},
                {"lamp_fertility", "Light for the herd", "가축을 위한 빛"},
                {"lamp_growth", "Light for the fields", "밭을 위한 빛"},
                {"levitator", "Rising on nothing at all", "아무것도 없이 떠오르기"},
                {"liquid_death", "Not for drinking", "마시지 말 것"},
                {"mask_angry_ghost", "A face for the helm", "투구의 얼굴"},
                {"mask_grinning_devil", "A face for the helm", "투구의 얼굴"},
                {"mask_sipping_fiend", "A face for the helm", "투구의 얼굴"},
                {"mirror", "Here and there at once", "여기와 저기를 한 번에"},
                {"mirror_essentia", "Essentia through glass", "유리를 지나는 에센시아"},
                {"mirror_hand", "A pocket full of elsewhere", "주머니 속의 다른 곳"},
                {"nitor", "A flame that needs no fuel", "땔감 없는 불꽃"},
                {"node_jar", "A node to take along", "들고 다니는 노드"},
                {"node_preserve", "Some left for later", "나중을 위해 남겨 두기"},
                {"node_stabilizer_adv", "Holding a node, and letting it feed", "붙들되 먹게 두기"},
                {"node_stabilizer", "Holding a node still", "노드를 붙잡아 두기"},
                {"node_tapper1", "A better grip", "더 단단히 쥐기"},
                {"node_tapper2", "Drawing deep", "깊이 끌어오기"},
                {"nodes", "Where vis gathers", "비스가 모이는 곳"},
                {"oculus", "The eye opens", "눈이 뜨인다"},
                {"ore", "Treasures in the stone", "돌 속의 보물"},
                {"outer_rev", "Not what it seems", "보이는 것과 다르다"},
                {"pave_travel", "A quicker road", "더 빠른 길"},
                {"pave_ward", "No further", "여기까지"},
                {"pech", "Little thieves of the woods", "숲의 작은 도둑"},
                {"phial", "A little essentia to carry", "들고 다니는 에센시아 조금"},
                {"plants", "Magical growth", "마법의 초목"},
                {"adv_alchemy_furnace", "Melting made quick", "빨라진 녹이기"},
                {"essentia_reservoir", "Room for everything", "무엇이든 담을 자리"},
                {"prim_node", "Two sources, one node", "두 근원, 한 노드"},
                {"prim_pearl", "What came before", "그 이전의 것"},
                {"primal_arrow", "Arrows of the elements", "원소의 화살"},
                {"primal_crusher", "Nothing stands before it", "앞을 막을 것이 없다"},
                {"pure_copper", "Copper made pure", "순수해진 구리"},
                {"pure_gold", "Gold made pure", "순수해진 금"},
                {"pure_iron", "Ore made purer", "더 순수해진 광석"},
                {"res_table", "Where notes are worked out", "노트를 풀어내는 곳"},
                {"research", "How things are found out", "알아내는 방법"},
                {"researcher1", "Better notes", "더 나은 노트"},
                {"researcher2", "The best notes", "가장 좋은 노트"},
                {"research_dupe", "Notes worth sharing", "나눌 만한 노트"},
                {"deconstructor", "Taking things apart", "뜯어 보기"},
                {"rod_blaze", "Fire in the rod", "막대 속의 불"},
                {"rod_blaze_staff", "A staff of blaze", "블레이즈 지팡이"},
                {"rod_bone", "Entropy in the rod", "막대 속의 엔트로피"},
                {"rod_bone_staff", "A staff of bone", "뼈 지팡이"},
                {"rod_greatwood", "A rod of greatwood", "거대나무 막대"},
                {"rod_greatwood_staff", "A longer reach", "더 긴 손"},
                {"rod_ice", "Water in the rod", "막대 속의 물"},
                {"rod_ice_staff", "A staff of ice", "얼음 지팡이"},
                {"rod_obsidian", "Earth in the rod", "막대 속의 흙"},
                {"rod_obsidian_staff", "A staff of obsidian", "흑요석 지팡이"},
                {"rod_primal_staff", "The six in one staff", "지팡이 하나에 여섯"},
                {"rod_quartz", "Order in the rod", "막대 속의 질서"},
                {"rod_quartz_staff", "A staff of quartz", "석영 지팡이"},
                {"rod_reed", "Air in the rod", "막대 속의 공기"},
                {"rod_reed_staff", "A staff of reed", "갈대 지팡이"},
                {"rod_silverwood", "Magical to the core", "속까지 마법"},
                {"rod_silverwood_staff", "A staff of silver", "은빛 지팡이"},
                {"runic_armor", "A shield of runes", "룬의 방패"},
                {"runic_augmentation", "A stronger shield", "더 단단한 방패"},
                {"runic_charged", "Faster shields", "더 빠른 보호막"},
                {"runic_emergency", "A last defence", "마지막 방어"},
                {"runic_healing", "Mending when it breaks", "깨지면 낫게"},
                {"runic_kinetic", "Pushing back", "되밀기"},
                {"sane_soap", "Washing the mind", "마음을 씻기"},
                {"sanity_check", "How far gone", "얼마나 멀리 갔는지"},
                {"sceptre", "A wand for the workbench", "작업대를 위한 완드"},
                {"sin_stone", "Pointing at danger", "위험을 가리키는 돌"},
                {"table", "Something to work on", "일할 자리"},
                {"tallow", "Fat with a spark", "불씨 품은 기름"},
                {"thaumatorium", "Alchemy without the stirring", "젓지 않는 연금술"},
                {"thaumium", "Where metal meets magic", "금속과 마법이 만나는 곳"},
                {"thaumometer", "Measuring magic", "마법을 재는 일"},
                {"thaumonomicon", "A record of all you know", "아는 모든 것의 기록"},
                {"trans_copper", "More copper", "더 많은 구리"},
                {"trans_gold", "More gold", "더 많은 금"},
                {"trans_iron", "One metal into another", "금속을 다른 금속으로"},
                {"tube_filter", "Sending it the right way", "제 길로 보내기"},
                {"tubes", "Pipes for essentia", "에센시아의 관"},
                {"vamp_bat", "A taste for blood", "피 맛"},
                {"vis_amulet", "Vis on the go", "들고 다니는 비스"},
                {"void_metal", "Metal from nowhere", "어디에서도 오지 않은 금속"},
                {"wand_ped", "A place to refill", "다시 채우는 자리"},
                {"flux_scrub", "Cleaning up after yourself", "뒷정리"},
                {"wand_ped_foc", "Every node a source", "모든 노드를 쓰기"},
                {"grate", "A floor that lets things drop", "떨어질 것만 빠지는 바닥"},
                {"warded_arcana", "Keeping others out", "남을 들이지 않는 법"},
                {"warp", "The price of knowing", "앎의 대가"},
        };
        for (String[] subtitle : subtitles) {
            add("research." + Alchemia.MODID + "." + subtitle[0] + ".description", pick(subtitle[1], subtitle[2]));
        }

        addEffect(ModEffects.TAINT_POISON, pick("Taint Poison", "오염 중독"));
        addEffect(ModEffects.FLUX_FLU, pick("Flux Flu", "플럭스 감기"));
        addEffect(ModEffects.FLUX_PHAGE, pick("Flux Phage", "플럭스 역병"));
        addEffect(ModEffects.UNNATURAL_HUNGER, pick("Unnatural Hunger", "부자연스러운 허기"));
        addEffect(ModEffects.SUN_SCORNED, pick("Sun Scorned", "햇빛 거부"));
        addEffect(ModEffects.BLURRED_VISION, pick("Blurred Vision", "흐릿한 시야"));
        addEffect(ModEffects.DEADLY_GAZE, pick("Deadly Gaze", "죽음의 응시"));
        addEffect(ModEffects.THAUMARHIA, pick("Thaumarhia", "타우마리아"));
        addEffect(ModEffects.WARP_WARD, pick("Warp Ward", "뒤틀림 방호"));

        // --- warp messages, numbered by severity tier ---
        String[][] whispers = {
                {"You feel like you are being watched.", "누군가 지켜보고 있는 것 같다."},
                {"Something moves at the edge of your sight.", "시야 끝에서 무언가 움직인다."},
                {"For a moment, nothing is where you left it.", "잠깐, 모든 것이 제자리에 있지 않았다."},
                {"The air itself feels thin and wrong.", "공기가 얇고 잘못된 느낌이다."},
                {"Something is seeping out of you.", "무언가가 몸에서 배어 나온다."},
                {"A hunger takes you that food will not answer.", "음식으로는 달랠 수 없는 허기가 덮친다."},
                {"You hear your own name, spoken wrong.", "누군가 당신의 이름을 잘못 부른다."},
                {"The silence has a shape to it.", "침묵에 형태가 있다."},
                {"Your eyes will not settle on anything.", "눈이 어디에도 초점을 맞추지 못한다."},
                {"The sun looks at you and does not approve.", "태양이 당신을 못마땅하게 내려다본다."},
                {"Darkness closes without waiting for night.", "밤을 기다리지 않고 어둠이 닫힌다."},
                {"What ails you is looking for company.", "당신을 괴롭히는 것이 동행을 찾고 있다."},
                {"You are no longer entirely alone in here.", "이 안에 당신만 있는 것이 아니다."},
                {"Whatever you look at, looks back.", "무엇을 보든, 그것도 당신을 본다."},
                {"For a moment, your thoughts are your own again.", "잠시나마 생각이 온전히 내 것으로 돌아온다."},
                {"Somewhere close, voices are chanting.", "가까운 어딘가에서 읊조리는 소리가 들린다."},
        };
        for (int line = 0; line < whispers.length; line++) {
            add("warp." + Alchemia.MODID + ".text." + line, pick(whispers[line][0], whispers[line][1]));
        }

        addBlock(ModBlocks.ARCANE_STONE, pick("Arcane Stone", "신비한 돌"));
        StoneSet bricks = ModBlocks.ARCANE_STONE_BRICKS;
        addBlock(bricks.block(), pick("Arcane Stone Bricks", "신비한 돌 벽돌"));
        addBlock(bricks.stairs(), pick("Arcane Stone Bricks Stairs", "신비한 돌 벽돌 계단"));
        addBlock(bricks.slab(), pick("Arcane Stone Bricks Slab", "신비한 돌 벽돌 반 블록"));
        addBlock(ModBlocks.AMBER_BLOCK, pick("Block of Amber", "호박 블록"));
        addBlock(ModBlocks.AMBER_BRICKS, pick("Amber Bricks", "호박 벽돌"));

        // --- aspects ---
        String[][] aspects = {
                {"aer", "Air", "공기"},
                {"terra", "Earth", "땅"},
                {"ignis", "Fire", "불"},
                {"aqua", "Water", "물"},
                {"ordo", "Order, Regularity, Purity", "질서"},
                {"perditio", "Entropy, Chaos, Destruction", "엔트로피"},
                {"vacuos", "Void", "공허"},
                {"lux", "Light", "빛"},
                {"tempestas", "Weather", "날씨"},
                {"motus", "Motion, Animation", "움직임"},
                {"gelum", "Ice, Frost, Cold", "냉기"},
                {"vitreus", "Crystal, Glass, Clear", "결정"},
                {"victus", "Life", "생명"},
                {"venenum", "Poison", "독"},
                {"potentia", "Energy", "에너지"},
                {"permutatio", "Exchange, Barter", "교환"},
                {"metallum", "Metal", "금속"},
                {"mortuus", "Death", "죽음"},
                {"volatus", "Flight", "비행"},
                {"tenebrae", "Darkness", "어둠"},
                {"spiritus", "Soul", "영혼"},
                {"sano", "Heal, Cure", "치유"},
                {"iter", "Travel, Journey", "여행"},
                {"alienis", "Alien, Strange, The Eldritch", "이계"},
                {"praecantatio", "Magic", "마법"},
                {"auram", "Aura", "오라"},
                {"vitium", "Taint", "오염"},
                {"limus", "Slime, Sticky", "점액"},
                {"herba", "Plant", "식물"},
                {"arbor", "Tree, Wood", "나무"},
                {"bestia", "Beast", "야수"},
                {"corpus", "Flesh", "살"},
                {"exanimis", "Undead", "언데드"},
                {"cognitio", "Mind, Memory, Cognition", "정신"},
                {"sensus", "Senses", "감각"},
                {"humanus", "Man", "인간"},
                {"messis", "Crop", "작물"},
                {"perfodio", "Mine", "채굴"},
                {"instrumentum", "Tool, Instrument", "도구"},
                {"meto", "Harvest", "수확"},
                {"telum", "Weapon, Attack, Harm", "무기"},
                {"tutamen", "Armor, Protection", "갑옷"},
                {"fames", "Hunger", "굶주림"},
                {"lucrum", "Greed, Avarice", "탐욕"},
                {"fabrico", "Craft", "제작"},
                {"pannus", "Cloth, Material, Covering", "천"},
                {"machina", "Mechanism, Machine", "기계"},
                {"vinculum", "Trap, Imprison", "속박"}
        };
        for (String[] aspect : aspects) {
            String key = "aspect." + Alchemia.MODID + "." + aspect[0];
            add(key, aspect[0].substring(0, 1).toUpperCase(Locale.ROOT) + aspect[0].substring(1));
            add(key + ".description", pick(aspect[1], aspect[2]));
        }

        addBlock(ModBlocks.SHIMMERLEAF, pick("Shimmerleaf", "반짝잎"));
        addBlock(ModBlocks.CINDERPEARL, pick("Cinderpearl", "재진주"));
        addBlock(ModBlocks.VISHROOM, pick("Vishroom", "비스버섯"));

        Map<WoodSet, String[]> woodNames = Map.of(
                ModBlocks.GREATWOOD, new String[] {"Greatwood", "거대나무"},
                ModBlocks.SILVERWOOD, new String[] {"Silverwood", "은빛나무"});
        woodNames.forEach((wood, names) -> {
            addBlock(wood.log(), pick(names[0] + " Log", names[1] + " 원목"));
            addBlock(wood.planks(), pick(names[0] + " Planks", names[1] + " 판자"));
            addBlock(wood.leaves(), pick(names[0] + " Leaves", names[1] + " 잎"));
            addBlock(wood.sapling(), pick(names[0] + " Sapling", names[1] + " 묘목"));
            addBlock(wood.stairs(), pick(names[0] + " Stairs", names[1] + " 계단"));
            addBlock(wood.slab(), pick(names[0] + " Slab", names[1] + " 반 블록"));
        });

        addItem(ModItems.AMBER, pick("Amber", "호박"));
        addItem(ModItems.KNOWLEDGE_FRAGMENT, pick("Knowledge Fragment", "지식의 조각"));
        add("item.alchemia.knowledge_fragment.help", pick("Right-click for a point or two of every primal",
                "우클릭하면 원시 상마다 연구 점수를 한두 점 얻는다"));
        addItem(ModItems.QUICKSILVER, pick("Quicksilver", "수은"));
        addItem(ModItems.RAW_CINNABAR, pick("Raw Cinnabar", "진사 원석"));
        addItem(ModItems.IRON_CLUSTER, pick("Iron Cluster", "철 군집"));
        addItem(ModItems.GOLD_CLUSTER, pick("Gold Cluster", "금 군집"));
        addItem(ModItems.COPPER_CLUSTER, pick("Copper Cluster", "구리 군집"));
        addItem(ModItems.CINNABAR_CLUSTER, pick("Cinnabar Cluster", "진사 군집"));
    }

    public static class English extends ModLanguageProvider {
        public English(PackOutput output) {
            super(output, "en_us");
        }

        @Override
        protected String pick(String english, String korean) {
            return english;
        }
    }

    public static class Korean extends ModLanguageProvider {
        public Korean(PackOutput output) {
            super(output, "ko_kr");
        }

        @Override
        protected String pick(String english, String korean) {
            return korean;
        }
    }

    private void addWandRod(String rod, String english, String korean) {
        add("wand_rod.alchemia." + rod, pick(english, korean));
        if (!rod.equals("wood")) {
            add("item.alchemia.wand_rod_" + rod, pick(english + " Wand Rod", korean + " 완드 막대"));
        }
    }

    private void addMetalGear() {
        String[][] metals = {{"thaumium", "Thaumium", "타우미움"}, {"void", "Void", "공허"}};
        String[][] shapes = {
                {"pickaxe", "Pickaxe", "곡괭이"}, {"axe", "Axe", "도끼"}, {"shovel", "Shovel", "삽"},
                {"sword", "Sword", "검"}, {"hoe", "Hoe", "괭이"},
                {"helmet", "Helmet", "투구"}, {"chestplate", "Chestplate", "흉갑"},
                {"leggings", "Leggings", "각반"}, {"boots", "Boots", "장화"},
        };
        for (String[] metal : metals) {
            for (String[] shape : shapes) {
                add("item.alchemia." + metal[0] + "_" + shape[0],
                        pick(metal[1] + " " + shape[1], metal[2] + " " + shape[2]));
            }
        }
    }

    private void elementalTools() {
        add("item.alchemia.elemental_axe", pick("Axe of the Stream", "흐름의 도끼"));
        add("item.alchemia.elemental_pickaxe", pick("Pickaxe of the Core", "핵의 곡괭이"));
        add("item.alchemia.elemental_sword", pick("Sword of the Zephyr", "미풍의 검"));
        add("item.alchemia.elemental_shovel", pick("Shovel of the Earthmover", "흙꾼의 삽"));
        add("item.alchemia.elemental_hoe", pick("Hoe of Growth", "성장의 괭이"));
        add("item.alchemia.primal_crusher", pick("Primal Crusher", "원시 분쇄기"));
        add("item.alchemia.primal_charm", pick("Primal Charm", "원시 부적"));
        add("item.alchemia.mirrored_glass", pick("Mirrored Glass", "거울 유리"));
        add("block.alchemia.bellows", pick("Bellows", "풀무"));
        add("block.alchemia.centrifuge", pick("Essentia Centrifuge", "에센시아 원심분리기"));
        add("block.alchemia.arcane_bore", pick("Arcane Bore", "비전 굴착기"));
        add("block.alchemia.mirror", pick("Magic Mirror", "마법 거울"));
        add("block.alchemia.mirror_essentia", pick("Essentia Mirror", "에센시아 거울"));
        add("block.alchemia.mirror.linked_to", pick("Linked to %s, %s, %s in %s", "%4$s의 %1$s, %2$s, %3$s에 이어짐"));
        add("block.alchemia.mirror.already_linked", pick("That mirror is already linked to a valid destination.",
                "그 거울은 이미 짝이 있다."));
        addItem(ModItems.HAND_MIRROR, pick("Magic Hand Mirror", "마법 손거울"));
        add("dimension.minecraft.overworld", pick("Overworld", "오버월드"));
        add("dimension.minecraft.the_nether", pick("Nether", "네더"));
        add("dimension.minecraft.the_end", pick("The End", "엔드"));
        add("dimension.alchemia.outer_lands", pick("The Outer Lands", "바깥 땅"));
        add("item.alchemia.hand_mirror.linked", pick("Link established.", "이어졌다."));
        add("item.alchemia.hand_mirror.error", pick("Destination mirror is missing or misplaced. Link broken.",
                "이어진 거울이 없거나 자리를 옮겼다. 끊어졌다."));
        add("block.alchemia.infernal_furnace", pick("Infernal Furnace", "지옥의 화로"));
        add("block.alchemia.furnace_shell", pick("Infernal Furnace", "지옥의 화로"));
        add("block.alchemia.arcane_bore_base", pick("Arcane Bore Base", "비전 굴착기 받침"));
        add("gui.alchemia.arcane_bore.width", pick("Width: %s", "너비: %s"));
        add("gui.alchemia.arcane_bore.speed", pick("Speed: +%s", "속도: +%s"));
        add("gui.alchemia.arcane_bore.other", pick("Other properties:", "그 밖의 성질:"));
        add("gui.alchemia.arcane_bore.clusters", pick("Native Clusters", "천연 군집"));
        add("gui.alchemia.arcane_bore.fortune", pick("Fortune %s", "행운 %s"));
        add("gui.alchemia.arcane_bore.silk", pick("Silk Touch", "섬세한 손길"));
        addBlock(ModBlocks.ADVANCED_ALCHEMICAL_FURNACE, pick("Advanced Alchemical Furnace", "고급 연금술 화로"));
        add("block.alchemia.thaumatorium", pick("Thaumatorium", "타우마토리움"));
        add("block.alchemia.brain_jar", pick("Brain in a Jar", "단지 속 두뇌"));
        add("block.alchemia.brain_jar.xp", pick("%s xp", "경험치 %s"));
        add("block.alchemia.mnemonic_matrix", pick("Mnemonic Matrix", "기억 행렬"));
        add("block.alchemia.crystallizer", pick("Essentia Crystallizer", "에센시아 결정화기"));
        add("block.alchemia.levitator", pick("Arcane Levitator", "비전 부양기"));
        add("block.alchemia.levitator.range", pick("Range set to %s blocks", "범위를 %s칸으로 맞췄다"));
        add("block.alchemia.arcane_ear", pick("Arcane Ear", "비전 귀"));
        add("block.alchemia.flux_scrubber", pick("Flux Scrubber", "플럭스 정화기"));
        add("block.alchemia.compound_recharge_focus", pick("Compound Recharge Focus", "복합 재충전 집속기"));
        add("block.alchemia.item_grate", pick("Item Grate", "아이템 격자"));
        add("block.alchemia.arcane_door", pick("Arcane Door", "비전 문"));
        add("block.alchemia.arcane_pressure_plate", pick("Arcane Pressure Plate", "비전 압력판"));
        add("block.alchemia.warded_glass", pick("Warded Glass", "결계 유리"));
        add("item.alchemia.iron_arcane_key", pick("Iron Arcane Key", "비전 철 열쇠"));
        add("item.alchemia.gold_arcane_key", pick("Gold Arcane Key", "비전 금 열쇠"));
        add("item.alchemia.arcane_key.grants", pick("Lets its holder through the", "이 열쇠로 들어갈 수 있는 곳:"));
        add("item.alchemia.arcane_key.door", pick("arcane door at", "비전 문 위치"));
        add("item.alchemia.arcane_key.plate", pick("arcane pressure plate at", "비전 압력판 위치"));
        add("item.alchemia.arcane_key.at", pick("x %s, z %s, y %s", "x %s, z %s, y %s"));
        add("message.alchemia.key.cut_door", pick("The key now answers to this arcane door.",
                "열쇠가 이 비전 문에 이어졌다."));
        add("message.alchemia.key.cut_plate", pick("The key now answers to this arcane pressure plate.",
                "열쇠가 이 비전 압력판에 이어졌다."));
        add("message.alchemia.key.used_door", pick("This door will open for you now.", "이제 이 문이 당신에게 열린다."));
        add("message.alchemia.key.used_door.gold", pick(" You may let others in, too.",
                " 다른 이를 들일 수도 있다."));
        add("message.alchemia.key.used_plate", pick("This plate now takes you for one of its own.",
                "이제 이 압력판이 당신을 제 사람으로 여긴다."));
        add("message.alchemia.key.used_plate.gold", pick(" You may let others in and change how it triggers, too.",
                " 다른 이를 들이고 눌리는 방식을 바꿀 수도 있다."));
        add("message.alchemia.key.elsewhere", pick("This key belongs to something else.",
                "이 열쇠는 다른 것에 이어져 있다."));
        add("message.alchemia.key.already", pick("You are already let in.", "이미 들어갈 수 있다."));
        add("message.alchemia.door_refuses", pick("The door will not move.", "문이 꿈쩍도 하지 않는다."));
        add("message.alchemia.plate_setting.0", pick("It now triggers on everything.", "이제 무엇에나 눌린다."));
        add("message.alchemia.plate_setting.1", pick("It now triggers on everything but you.",
                "이제 당신만 빼고 무엇에나 눌린다."));
        add("message.alchemia.plate_setting.2", pick("It now triggers on you alone.", "이제 당신에게만 눌린다."));
        add("message.alchemia.warded_pearl", pick("A warded thing nearby tears the ender pearl apart.",
                "가까이 있는 결계가 엔더 진주를 찢어 버린다."));
        add("block.alchemia.barrier_stone", pick("Barrier Stone", "장벽석"));
        add("block.alchemia.travel_stone", pick("Paving Stone of Travel", "여행의 포석"));
        add("block.alchemia.warding_aura", pick("Warding Aura", "보호 오라"));
        add("block.alchemia.spa", pick("Arcane Spa", "비전 스파"));
        add("block.alchemia.recharge_pedestal", pick("Recharge Pedestal", "재충전 받침대"));
        add("block.alchemia.purifying_fluid", pick("Purifying Fluid", "정화의 액체"));
        add("item.alchemia.bath_salts", pick("Purifying Bath Salts", "정화의 목욕 소금"));
        add("item.alchemia.purifying_fluid_bucket", pick("Bucket of Purifying Fluid", "정화의 액체 양동이"));
        add("gui.alchemia.spa.mixing", pick("Mix with ingredient", "소금을 섞어 붓는다"));
        add("gui.alchemia.spa.pouring", pick("Use just the fluid", "담긴 것만 붓는다"));
        add("gui.alchemia.spa.amount", pick("%s mB", "%s mB"));
        add("block.alchemia.arcane_lamp", pick("Arcane Lamp", "비전 램프"));
        add("block.alchemia.growth_lamp", pick("Lamp of Growth", "성장의 램프"));
        add("block.alchemia.fertility_lamp", pick("Lamp of Fertility", "풍요의 램프"));
        add("block.alchemia.lamp_light", pick("Lamp Light", "램프 빛"));
        add("block.alchemia.hungry_chest", pick("Hungry Chest", "굶주린 상자"));
        add("item.alchemia.elemental_shovel.laying.0", pick("Laying flat against the face", "면에 납작하게 깐다"));
        add("item.alchemia.elemental_shovel.laying.1", pick("Laying upright out of the face", "면에서 세로로 세운다"));
        add("item.alchemia.elemental_shovel.laying.2", pick("Laying across out of the face", "면에서 가로로 뻗는다"));
    }

    private void addWandCap(String cap, String english, String korean) {
        add("wand_cap.alchemia." + cap, pick(english, korean));
        add("item.alchemia.wand_cap_" + cap, pick(english + " Wand Cap", korean + " 완드 캡"));
        if (ModItems.INERT_CAPS.containsKey(cap)) {
            add("item.alchemia.wand_cap_" + cap + "_inert",
                    pick("Inert " + english + " Wand Cap", "불활성 " + korean + " 완드 캡"));
        }
    }
}

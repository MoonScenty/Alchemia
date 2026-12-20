package me.moonscenty.thaumicrekindled.datagen;

import java.util.Locale;
import java.util.Map;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.block.CrystalType;
import me.moonscenty.thaumicrekindled.player.effect.ModEffects;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import me.moonscenty.thaumicrekindled.registry.ModItems;
import me.moonscenty.thaumicrekindled.registry.StoneSet;
import me.moonscenty.thaumicrekindled.registry.WoodSet;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.DyeColor;
import net.neoforged.neoforge.common.data.LanguageProvider;

public abstract class ModLanguageProvider extends LanguageProvider {
    protected ModLanguageProvider(PackOutput output, String locale) {
        super(output, ThaumicRekindled.MODID, locale);
    }

    private void foci() {
        add("item.thaumicrekindled.focus.cost", pick("Vis Cost:", "비스 값:"));
        add("item.thaumicrekindled.focus.cost_per_tick", pick("Vis Cost (per tick):", "비스 값 (틱당):"));
        add("item.thaumicrekindled.focus.cost_line", "  %s x %s");
        addBlock(ModBlocks.HOLE, pick("Empty Space", "빈 공간"));
        addItem(ModItems.FOCUS_POUCH, pick("Focus Pouch", "포커스 주머니"));
        addItem(ModItems.ENCHANTED_FABRIC, pick("Enchanted Fabric", "마법 천"));
        robes();
        add("item.thaumicrekindled.focus.upgrade_level", "%s %s");
        add("item.thaumicrekindled.focus.area", pick("Area %s × %s", "범위 %s × %s"));
        add("item.thaumicrekindled.focus.volume", pick("Area %s × %s × %s", "범위 %s × %s × %s"));
        add("item.thaumicrekindled.focus.changing3.0", pick("Changing every side", "모든 변을 함께 바꿈"));
        add("item.thaumicrekindled.focus.changing3.1", pick("Changing the first side", "첫째 변을 바꿈"));
        add("item.thaumicrekindled.focus.changing3.2", pick("Changing the second side", "둘째 변을 바꿈"));
        add("item.thaumicrekindled.focus.changing3.3", pick("Changing the depth", "깊이를 바꿈"));
        add("item.thaumicrekindled.focus.changing.0", pick("Changing both sides", "두 변을 함께 바꿈"));
        add("item.thaumicrekindled.focus.changing.1", pick("Changing the first side", "첫째 변을 바꿈"));
        add("item.thaumicrekindled.focus.changing.2", pick("Changing the second side", "둘째 변을 바꿈"));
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
            add("item.thaumicrekindled.focus_" + focus[0],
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
            add("focus_upgrade." + ThaumicRekindled.MODID + "." + upgrade[0], pick(upgrade[1], upgrade[2]));
            add("focus_upgrade." + ThaumicRekindled.MODID + "." + upgrade[0] + ".note", pick(upgrade[3], upgrade[4]));
        }
    }

    private void robes() {
        String[][] pieces = {
                {"cloth_chest", "Thaumaturge's Robe", "마법사의 로브"},
                {"cloth_legs", "Thaumaturge's Leggings", "마법사의 바지"},
                {"cloth_boots", "Thaumaturge's Boots", "마법사의 신"},
                {"void_robe_helm", "Void Thaumaturge Hood", "공허 마법사 두건"},
                {"void_robe_chest", "Void Thaumaturge Robe", "공허 마법사 로브"},
                {"void_robe_legs", "Void Thaumaturge Leggings", "공허 마법사 바지"},
                {"fortress_helm", "Thaumium Fortress Helm", "타우미움 요새 투구"},
                {"fortress_chest", "Thaumium Fortress Cuirass", "타우미움 요새 흉갑"},
                {"fortress_legs", "Thaumium Fortress Thigh Guards", "타우미움 요새 허벅지 보호대"},
        };
        for (String[] piece : pieces) {
            add("item.thaumicrekindled." + piece[0], pick(piece[1], piece[2]));
        }
        add("item.thaumicrekindled.vis_discount", pick("Wands spend %s%% less", "완드가 %s%% 덜 씀"));
        add("item.thaumicrekindled.vis_discount.aspect", pick("Wands spend %s%% less %s", "%2$s: 완드가 %1$s%% 덜 씀"));
        add("item.thaumicrekindled.fortress.fitted", pick("Worked in: %s", "박아 넣음: %s"));
        add("helm_fitting.thaumicrekindled.goggles", pick("Goggles of Revealing", "계시의 고글"));
        add("helm_fitting.thaumicrekindled.grinning_devil", pick("Mask of the Grinning Devil", "웃는 악귀의 가면"));
        add("helm_fitting.thaumicrekindled.angry_ghost", pick("Mask of the Angry Ghost", "성난 망령의 가면"));
        add("helm_fitting.thaumicrekindled.sipping_fiend", pick("Mask of the Sipping Fiend", "들이켜는 마귀의 가면"));
        add("item.thaumicrekindled.fortress.turns",
                pick("Each piece turns %s%% of a blow, %s%% of fire and blasts, %s%% of a working",
                        "한 점마다 타격 %s%%, 불과 폭발 %s%%, 주술 %s%%를 흘림"));
    }

    protected abstract String pick(String english, String korean);

    // the TC4 mobs, Crimson Cult gear and drops that stayed when the TC5 things were taken out
    private void kept() {
        add("block.thaumicrekindled.sapping", pick("Sapping Field", "흡취장"));
        add("block.thaumicrekindled.shock", pick("Static Field", "정전기장"));
        add("entity.thaumicrekindled.angry_zombie", pick("Angry Zombie", "성난 좀비"));
        add("entity.thaumicrekindled.aura_node", pick("Aura Node", "오라 노드"));
        add("entity.thaumicrekindled.special_item", pick("Magic Item", "마법 아이템"));
        add("entity.thaumicrekindled.cultist_cleric", pick("Crimson Cleric", "진홍 사제"));
        add("entity.thaumicrekindled.cultist_knight", pick("Crimson Knight", "진홍 기사"));
        add("entity.thaumicrekindled.cultist_leader", pick("Crimson Praetor", "진홍 집정관"));
        add("entity.thaumicrekindled.cultist_leader.titled", pick("Praetor %s the %s", "%2$s 집정관 %1$s"));
        add("entity.thaumicrekindled.eldritch_crab", pick("Eldritch Crab", "엘드리치 게"));
        add("entity.thaumicrekindled.eldritch_golem", pick("Eldritch Construct", "엘드리치 구조체"));
        add("entity.thaumicrekindled.eldritch_golem.titled", pick("%s Eldritch Construct", "%s 엘드리치 구조체"));
        add("entity.thaumicrekindled.eldritch_guardian", pick("Eldritch Guardian", "엘드리치 수호자"));
        add("entity.thaumicrekindled.eldritch_orb", pick("Eldritch Orb", "엘드리치 구체"));
        add("entity.thaumicrekindled.fire_orb", pick("Explosive Fireball", "폭발 화염구"));
        add("entity.thaumicrekindled.frost_shard", pick("Frost Shard", "서리 조각"));
        add("entity.thaumicrekindled.primal_orb", pick("Orb of Primal Energy", "원시 에너지 구체"));
        add("entity.thaumicrekindled.shock_orb", pick("Shocking Orb", "전격 구체"));
        add("entity.thaumicrekindled.eldritch_warden", pick("Eldritch Warden", "엘드리치 감시자"));
        add("entity.thaumicrekindled.eldritch_warden.titled", pick("%s the %s", "%2$s %1$s"));
        add("entity.thaumicrekindled.firebat", pick("Firebat", "불박쥐"));
        add("entity.thaumicrekindled.furious_zombie", pick("Furious Zombie", "격노한 좀비"));
        add("entity.thaumicrekindled.golem_orb", pick("Energy Orb", "에너지 구체"));
        add("entity.thaumicrekindled.cultist_portal", pick("Crimson Portal", "진홍 차원문"));
        add("entity.thaumicrekindled.inhabited_zombie", pick("Shambling Husk", "비틀거리는 껍데기"));
        add("entity.thaumicrekindled.mind_spider", pick("Mind Spider", "정신 거미"));
        add("entity.thaumicrekindled.pech", pick("Pech Forager", "페크 채집꾼"));
        add("entity.thaumicrekindled.pech.mage", pick("Pech Mage", "페크 마법사"));
        add("entity.thaumicrekindled.pech.stalker", pick("Pech Stalker", "페크 추적자"));
        add("entity.thaumicrekindled.taint_crawler", pick("Tainted Crawler", "오염 크롤러"));
        add("entity.thaumicrekindled.taint_swarm", pick("Taint Swarm", "오염 떼"));
        add("entity.thaumicrekindled.taint_spore", pick("Taint Spore", "오염 포자"));
        add("entity.thaumicrekindled.taint_spore_swarmer", pick("Taint Spore Swarmer", "떼를 내는 오염 포자"));
        add("entity.thaumicrekindled.taintacle", pick("Taintacle", "오염 촉수"));
        add("entity.thaumicrekindled.taintacle_giant", pick("Giant Taintacle", "거대 오염 촉수"));
        add("entity.thaumicrekindled.taintacle_tiny", pick("Taint Tendril", "오염 덩굴손"));
        add("entity.thaumicrekindled.tainted_chicken", pick("Tainted Chicken", "오염된 닭"));
        add("entity.thaumicrekindled.tainted_cow", pick("Tainted Cow", "오염된 소"));
        add("entity.thaumicrekindled.tainted_creeper", pick("Tainted Creeper", "오염된 크리퍼"));
        add("entity.thaumicrekindled.tainted_pig", pick("Tainted Pig", "오염된 돼지"));
        add("entity.thaumicrekindled.tainted_sheep", pick("Tainted Sheep", "오염된 양"));
        add("entity.thaumicrekindled.tainted_villager", pick("Tainted Villager", "오염된 주민"));
        add("entity.thaumicrekindled.thaumic_slime", pick("Thaumic Slime", "타우믹 슬라임"));
        add("entity.thaumicrekindled.wisp", pick("Wisp", "위습"));
        add("item.thaumicrekindled.angry_zombie_spawn_egg", pick("Angry Zombie Spawn Egg", "성난 좀비 생성 알"));
        add("item.thaumicrekindled.coin", pick("Gold Coin", "금화"));
        add("item.thaumicrekindled.crimson_blade", pick("Crimson Blade", "진홍 검"));
        add("item.thaumicrekindled.crimson_blade.sapping", pick("Greater Sapping", "큰 흡취"));
        add("item.thaumicrekindled.crimson_boots", pick("Crimson Cult Boots", "진홍 교단 장화"));
        add("item.thaumicrekindled.crimson_plate_chest", pick("Crimson Cult Chestplate", "진홍 교단 흉갑"));
        add("item.thaumicrekindled.crimson_plate_helm", pick("Crimson Cult Helm", "진홍 교단 투구"));
        add("item.thaumicrekindled.crimson_plate_legs", pick("Crimson Cult Greaves", "진홍 교단 각반"));
        add("item.thaumicrekindled.crimson_praetor_chest", pick("Crimson Praetor Chestplate", "진홍 집정관 흉갑"));
        add("item.thaumicrekindled.crimson_praetor_helm", pick("Crimson Praetor Helm", "진홍 집정관 투구"));
        add("item.thaumicrekindled.crimson_praetor_legs", pick("Crimson Praetor Greaves", "진홍 집정관 각반"));
        add("item.thaumicrekindled.crimson_rites", pick("Crimson Rites", "진홍 의식서"));
        add("item.thaumicrekindled.crimson_rites.text.0", pick("Its pages crawl with unfamiliar signs.", "낯선 기호가 쪽마다 빼곡하다."));
        add("item.thaumicrekindled.crimson_rites.text.1", pick("Use it to read it.", "써서 읽어 본다."));
        add("item.thaumicrekindled.primordial_pearl.text.0", pick("Each time it throbs, the weave", "맥박이 뛸 때마다"));
        add("item.thaumicrekindled.primordial_pearl.text.1", pick("of magic around it seems to bend.", "둘레의 마법이 휘는 듯하다."));
        add("item.thaumicrekindled.crimson_robe_chest", pick("Crimson Cult Robe", "진홍 교단 로브"));
        add("item.thaumicrekindled.crimson_robe_helm", pick("Crimson Cult Hood", "진홍 교단 두건"));
        add("item.thaumicrekindled.crimson_robe_legs", pick("Crimson Cult Leggings", "진홍 교단 바지"));
        add("item.thaumicrekindled.cultist_cleric_spawn_egg", pick("Crimson Cleric Spawn Egg", "진홍 사제 생성 알"));
        add("item.thaumicrekindled.cultist_leader_spawn_egg", pick("Crimson Praetor Spawn Egg", "진홍 집정관 생성 알"));
        add("item.thaumicrekindled.cultist_portal_spawn_egg", pick("Crimson Portal Spawn Egg", "진홍 차원문 생성 알"));
        add("item.thaumicrekindled.eldritch_golem_spawn_egg", pick("Eldritch Construct Spawn Egg", "엘드리치 구조체 생성 알"));
        add("item.thaumicrekindled.eldritch_warden_spawn_egg", pick("Eldritch Warden Spawn Egg", "엘드리치 감시자 생성 알"));
        add("item.thaumicrekindled.taintacle_giant_spawn_egg", pick("Giant Taintacle Spawn Egg", "거대 오염 촉수 생성 알"));
        add("item.thaumicrekindled.taintacle_tiny_spawn_egg", pick("Taint Tendril Spawn Egg", "오염 덩굴손 생성 알"));
        add("item.thaumicrekindled.cultist_knight_spawn_egg", pick("Crimson Knight Spawn Egg", "진홍 기사 생성 알"));
        add("item.thaumicrekindled.eldritch_crab_spawn_egg", pick("Eldritch Crab Spawn Egg", "엘드리치 게 생성 알"));
        add("item.thaumicrekindled.eldritch_eye", pick("Eldritch Eye", "엘드리치의 눈"));
        add("item.thaumicrekindled.obelisk_placer", pick("Eldritch Obelisk Placer", "엘드리치 오벨리스크 세우개"));
        add("item.thaumicrekindled.eldritch_guardian_spawn_egg", pick("Eldritch Guardian Spawn Egg", "엘드리치 수호자 생성 알"));
        add("item.thaumicrekindled.firebat_spawn_egg", pick("Firebat Spawn Egg", "불박쥐 생성 알"));
        add("item.thaumicrekindled.furious_zombie_spawn_egg", pick("Furious Zombie Spawn Egg", "격노한 좀비 생성 알"));
        add("item.thaumicrekindled.inhabited_zombie_spawn_egg", pick("Shambling Husk Spawn Egg", "비틀거리는 껍데기 생성 알"));
        add("item.thaumicrekindled.mind_spider_spawn_egg", pick("Mind Spider Spawn Egg", "정신 거미 생성 알"));
        add("item.thaumicrekindled.pech_spawn_egg", pick("Pech Spawn Egg", "페크 생성 알"));
        add("item.thaumicrekindled.taint_crawler_spawn_egg", pick("Tainted Crawler Spawn Egg", "오염 크롤러 생성 알"));
        add("item.thaumicrekindled.taint_swarm_spawn_egg", pick("Taint Swarm Spawn Egg", "오염 떼 생성 알"));
        add("item.thaumicrekindled.taint_spore_spawn_egg", pick("Taint Spore Spawn Egg", "오염 포자 생성 알"));
        add("item.thaumicrekindled.taint_spore_swarmer_spawn_egg", pick("Taint Spore Swarmer Spawn Egg",
                "떼를 내는 오염 포자 생성 알"));
        add("item.thaumicrekindled.taint_tendril", pick("Taint Tendril", "오염 덩굴손"));
        add("item.thaumicrekindled.taintacle_spawn_egg", pick("Taintacle Spawn Egg", "오염 촉수 생성 알"));
        add("item.thaumicrekindled.tainted_chicken_spawn_egg", pick("Tainted Chicken Spawn Egg", "오염된 닭 생성 알"));
        add("item.thaumicrekindled.tainted_cow_spawn_egg", pick("Tainted Cow Spawn Egg", "오염된 소 생성 알"));
        add("item.thaumicrekindled.tainted_creeper_spawn_egg", pick("Tainted Creeper Spawn Egg", "오염된 크리퍼 생성 알"));
        add("item.thaumicrekindled.tainted_goo", pick("Tainted Goo", "오염된 점액"));
        add("item.thaumicrekindled.tainted_pig_spawn_egg", pick("Tainted Pig Spawn Egg", "오염된 돼지 생성 알"));
        add("item.thaumicrekindled.tainted_sheep_spawn_egg", pick("Tainted Sheep Spawn Egg", "오염된 양 생성 알"));
        add("item.thaumicrekindled.tainted_villager_spawn_egg", pick("Tainted Villager Spawn Egg", "오염된 주민 생성 알"));
        add("item.thaumicrekindled.thaumic_slime_spawn_egg", pick("Thaumic Slime Spawn Egg", "타우믹 슬라임 생성 알"));
        add("item.thaumicrekindled.wisp_spawn_egg", pick("Wisp Spawn Egg", "위습 생성 알"));
        add("item.thaumicrekindled.wispy_essence", pick("Ethereal Essence", "에테르 정수"));
        add("item.thaumicrekindled.mana_bean", pick("Mana Bean", "마나 콩"));
        add("entity.minecraft.villager.thaumicrekindled.wizard", pick("Wizard", "마법사"));
        add("entity.minecraft.villager.thaumicrekindled.banker", pick("Banker", "은행원"));
        addBlock(ModBlocks.MANA_POD, pick("Mana Pod", "마나 꼬투리"));
        add("item.thaumicrekindled.zombie_brain", pick("Zombie Brain", "좀비 뇌"));
    }

    @Override
    protected void addTranslations() {
        add("itemGroup.thaumicrekindled", "Thaumic Rekindled");
        kept();
        add("thaumicrekindled.configuration.title", pick("Thaumic Rekindled Configs", "Thaumic Rekindled 설정"));
        add("thaumicrekindled.configuration.section.thaumicrekindled.client.toml", pick("Display", "표시"));
        add("thaumicrekindled.configuration.section.thaumicrekindled.client.toml.title", pick("Display", "표시"));
        add("thaumicrekindled.configuration.alwaysShowAspects", pick("Always Show Aspects", "상 항상 표시"));
        add("thaumicrekindled.configuration.section.thaumicrekindled.common.toml", pick("Thaumic Rekindled Configs", "Thaumic Rekindled 설정"));
        add("thaumicrekindled.configuration.section.thaumicrekindled.common.toml.title", pick("Thaumic Rekindled Configs", "Thaumic Rekindled 설정"));
        add("pack.thaumicrekindled.legacy.title", pick("Original Thaumcraft Assets", "원본 Thaumcraft 에셋"));
        add("pack.thaumicrekindled.legacy.description",
                pick("Read from the original jars in mods/", "mods/ 안의 원본 jar에서 읽어 옴"));

        addBlock(ModBlocks.AMBER_ORE, pick("Amber Bearing Stone", "호박이 박힌 돌"));
        addBlock(ModBlocks.DEEPSLATE_AMBER_ORE, pick("Deepslate Amber Bearing Stone", "호박이 박힌 심층암"));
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

        addBlock(ModBlocks.THAUMIUM_BLOCK, pick("Thaumium Block", "타우미움 블록"));
        addItem(ModItems.THAUMIUM_INGOT, pick("Thaumium Ingot", "타우미움 주괴"));
        addItem(ModItems.THAUMIUM_NUGGET, pick("Thaumium Nugget", "타우미움 조각"));
        addItem(ModItems.COPPER_NUGGET, pick("Copper Nugget", "구리 조각"));
        addItem(ModItems.QUICKSILVER_DROP, pick("Quicksilver Drop", "수은 방울"));
        addItem(ModItems.SALIS_MUNDUS, pick("Salis Mundus", "살리스 문두스"));
        addItem(ModItems.ALUMENTUM, pick("Alumentum", "알루멘툼"));
        // not "Aer Crystal": that name belongs to the crystal growing on a node
        addItem(ModItems.CRYSTALLIZED_ESSENCE, pick("Crystallized Essence", "결정화된 에센시아"));
        addMetalGear();
        addItem(ModItems.TRAVELLER_BOOTS, pick("Boots of the Traveler", "여행자의 장화"));
        addItem(ModItems.GOGGLES, pick("Goggles of Revealing", "계시의 고글"));
        elementalTools();
        addBlock(ModBlocks.NITOR, pick("Nitor", "니토르"));
        addItem(ModItems.VOID_SEED, pick("Void Seed", "공허 씨앗"));
        addItem(ModItems.VOID_INGOT, pick("Void metal Ingot", "공허 금속 주괴"));
        addItem(ModItems.VOID_NUGGET, pick("Void metal Nugget", "공허 금속 조각"));
        addItem(ModItems.TALLOW, pick("Magic Tallow", "마법 수지"));
        addBlock(ModBlocks.FLESH_BLOCK, pick("Block of Flesh", "살덩이 블록"));
        addItem(ModItems.SANITY_SOAP, pick("Sanitizing Soap", "정신 정화 비누"));
        java.util.Map<me.moonscenty.thaumicrekindled.block.CrystalType, String[]> arrows = java.util.Map.of(
                me.moonscenty.thaumicrekindled.block.CrystalType.AIR, new String[] {"Air Arrow", "공기 화살"},
                me.moonscenty.thaumicrekindled.block.CrystalType.FIRE, new String[] {"Fire Arrow", "불 화살"},
                me.moonscenty.thaumicrekindled.block.CrystalType.WATER, new String[] {"Water Arrow", "물 화살"},
                me.moonscenty.thaumicrekindled.block.CrystalType.EARTH, new String[] {"Earth Arrow", "흙 화살"},
                me.moonscenty.thaumicrekindled.block.CrystalType.ORDER, new String[] {"Order Arrow", "질서 화살"},
                me.moonscenty.thaumicrekindled.block.CrystalType.ENTROPY, new String[] {"Entropy Arrow", "엔트로피 화살"});
        ModItems.PRIMAL_ARROWS.forEach((type, arrow) -> addItem(arrow, pick(arrows.get(type)[0], arrows.get(type)[1])));
        add("entity.thaumicrekindled.primal_arrow", pick("Primal Arrow", "원시 화살"));
        addItem(ModItems.BONE_BOW, pick("Bow of Bone", "뼈 활"));
        addItem(ModItems.BOTTLE_TAINT, pick("Bottled Taint", "병에 담긴 오염"));
        addItem(ModItems.THAUMOSTATIC_HARNESS, pick("Thaumostatic Harness", "타우모스태틱 하네스"));
        add("enchantment.thaumicrekindled.haste", pick("Haste", "서두름"));
        add("enchantment.thaumicrekindled.repair", pick("Repair", "수리"));
        addBlock(ModBlocks.ALCHEMICAL_CONSTRUCT, pick("Alchemical Construct", "연금술 구조체"));
        addBlock(ModBlocks.ADVANCED_ALCHEMICAL_CONSTRUCT, pick("Advanced Alchemical Construct", "고급 연금술 구조체"));
        add("item.thaumicrekindled.thaumostatic_harness.holds", pick("%s x %s", "%s x %s"));
        add("item.thaumicrekindled.unknown_aspect", pick("Unknown aspect", "알 수 없는 상"));
        add("item.thaumicrekindled.obelisk_placer.tooltip", pick("For creative mode only", "크리에이티브 모드 전용"));
        add("item.thaumicrekindled.eldritch_eye.tooltip", pick("You feel it looking back at you.", "이쪽을 마주 보고 있는 느낌이 든다."));
        add("item.thaumicrekindled.aspect_amount", "%s x %s");
        add("item.thaumicrekindled.aspect_amount_tight", "%s x%s");
        add("key.thaumicrekindled.hover", pick("Thaumostatic harness", "타우모스태틱 하네스"));
        add("screen.thaumicrekindled.missing_jars.title", pick("Thaumic Rekindled needs the original Thaumcraft",
                "Thaumic Rekindled에는 원본 Thaumcraft가 필요합니다"));
        add("screen.thaumicrekindled.missing_jars.message", pick(
                "Thaumic Rekindled draws with the original Thaumcraft's pictures, models and sounds, read from its jars. Download the missing jars from the author's CurseForge page, put them in the mods folder, %s (any file name; the game will not load them as mods, only Thaumic Rekindled reads them), and start the game again.",
                "Thaumic Rekindled는 원본 Thaumcraft jar에서 그림·모델·소리를 읽어 씁니다. 빠진 jar를 작성자의 CurseForge 페이지에서 받아 mods 폴더(%s)에 넣고(파일 이름은 상관없습니다. 게임은 모드로 불러오지 않고 Thaumic Rekindled만 읽습니다) 게임을 다시 시작하세요."));
        add("screen.thaumicrekindled.missing_jars.download", pick("Download %s (CurseForge)", "%s 받기 (CurseForge)"));
        add("screen.thaumicrekindled.missing_jars.folder", pick("Open the mods folder", "mods 폴더 열기"));
        add("entity.thaumicrekindled.bottle_taint", pick("Bottled Taint", "병에 든 오염"));
        for (String kind : new String[] {"air_arrow", "fire_arrow", "order_arrow"}) {
            add("death.attack.thaumicrekindled." + kind, pick("%1$s was shot by a primal arrow",
                    "%1$s이(가) 원시 화살에 맞았다"));
            add("death.attack.thaumicrekindled." + kind + ".player", pick("%1$s was shot by %2$s",
                    "%1$s이(가) %2$s에게 원시 화살로 맞았다"));
        }
        addItem(ModItems.SINISTER_STONE, pick("Sinister Lodestone", "불길한 자석"));
        add("subtitles.thaumicrekindled.key", pick("Dial clicks", "다이얼이 딸깍인다"));
        add("subtitles.thaumicrekindled.doorfail", pick("Door holds fast", "문이 버틴다"));
        add("subtitles.thaumicrekindled.alembicknock", pick("Glassware knocks", "유리 기구가 똑똑 울린다"));
        add("subtitles.thaumicrekindled.coins", pick("Coins jingle", "동전이 짤랑인다"));
        add("subtitles.thaumicrekindled.learn", pick("Something is understood", "깨달음이 온다"));
        add("subtitles.thaumicrekindled.egattack", pick("Eldritch force strikes", "섬뜩한 기운이 덮친다"));
        add("subtitles.thaumicrekindled.chant", pick("Cultist chants", "교단원이 주문을 읊는다"));
        add("subtitles.thaumicrekindled.monolith", pick("Portal hums", "차원문이 웅웅거린다"));
        add("subtitles.thaumicrekindled.wandfail", pick("Magic fizzles", "마법이 픽 꺼진다"));
        add("subtitles.thaumicrekindled.crabtalk", pick("Eldritch Crab clicks", "엘드리치 게가 딸깍거린다"));
        add("subtitles.thaumicrekindled.crabclaw", pick("Claw snaps", "집게가 딱 문다"));
        add("subtitles.thaumicrekindled.crabdeath", pick("Eldritch Crab dies", "엘드리치 게가 죽는다"));
        add("subtitles.thaumicrekindled.egidle", pick("Eldritch Guardian murmurs", "엘드리치 수호자가 웅얼거린다"));
        add("subtitles.thaumicrekindled.egdeath", pick("Eldritch Guardian dies", "엘드리치 수호자가 쓰러진다"));
        add("subtitles.thaumicrekindled.egscreech", pick("Eldritch Guardian screeches", "엘드리치 수호자가 비명을 지른다"));
        add("subtitles.thaumicrekindled.cameraclack", pick("Something clicks", "무언가 딸깍인다"));
        add("subtitles.thaumicrekindled.tool", pick("Tool clinks", "도구가 달그락거린다"));
        add("subtitles.thaumicrekindled.shock", pick("Electricity crackles", "전기가 지직거린다"));
        add("subtitles.thaumicrekindled.craftstart", pick("Working begins", "작업이 시작된다"));
        add("subtitles.thaumicrekindled.gore", pick("Flesh squelches", "살덩이가 철퍽인다"));
        add("subtitles.thaumicrekindled.jacobs", pick("Sparks buzz", "불꽃이 지지직 튄다"));
        add("subtitles.thaumicrekindled.wand", pick("Magic chimes", "마법이 울린다"));
        add("subtitles.thaumicrekindled.pech.idle", pick("Pech mutters", "페크가 중얼거린다"));
        add("subtitles.thaumicrekindled.ice", pick("Ice cracks", "얼음이 갈라진다"));
        add("subtitles.thaumicrekindled.pech.charge", pick("Pech charges", "페크가 달려든다"));
        add("subtitles.thaumicrekindled.pech.death", pick("Pech dies", "페크가 죽는다"));
        add("subtitles.thaumicrekindled.pech.dice", pick("Dice rattle", "주사위가 달그락 구른다"));
        add("subtitles.thaumicrekindled.pech.hit", pick("Pech hurts", "페크가 다친다"));
        add("subtitles.thaumicrekindled.pech.trade", pick("Pech haggles", "페크가 흥정한다"));
        add("subtitles.thaumicrekindled.swarm", pick("Swarm buzzes", "떼가 윙윙거린다"));
        add("subtitles.thaumicrekindled.swarm.attack", pick("Swarm stings", "떼가 쏘아 댄다"));
        add("subtitles.thaumicrekindled.fly", pick("Something flits", "무언가 붕붕 날아다닌다"));
        add("subtitles.thaumicrekindled.roots", pick("Roots creep", "뿌리가 꿈틀거린다"));
        add("subtitles.thaumicrekindled.tentacle", pick("Tentacle lashes", "촉수가 후려친다"));
        add("subtitles.thaumicrekindled.urnbreak", pick("Urn shatters", "항아리가 깨진다"));
        add("subtitles.thaumicrekindled.wisp.live", pick("Wisp hums", "위습이 웅웅거린다"));
        add("subtitles.thaumicrekindled.wisp.dead", pick("Wisp fades", "위습이 사그라진다"));
        add("subtitles.thaumicrekindled.zap", pick("Energy zaps", "기운이 찌릿 튄다"));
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
        addBlock(ModBlocks.WOODEN_TABLE, pick("Table", "탁자"));
        addBlock(ModBlocks.DECONSTRUCTION_TABLE, pick("Deconstruction Table", "분해 탁자"));
        add("container.thaumicrekindled.deconstruction_table", pick("Deconstruction Table", "분해 탁자"));

        // --- biomes ---
        add("biome.thaumicrekindled.magical_forest", pick("Magical Forest", "마법의 숲"));
        add("biome.thaumicrekindled.eerie", pick("Eerie", "으스스한 땅"));
        add("biome.thaumicrekindled.tainted_land", pick("Tainted Land", "오염된 땅"));

        addItem(ModItems.THAUMOMETER, pick("Thaumometer", "타우모미터"));
        addItem(ModItems.ESSENTIA_RESONATOR, pick("Essentia Resonator", "에센시아 공명기"));
        add("item.thaumicrekindled.essentia_resonator.contains", pick("Holds %s %s", "%2$s %1$s 담김"));
        add("item.thaumicrekindled.essentia_resonator.suction", pick("Suction %s, %s", "흡입 %s, %s"));
        add("item.thaumicrekindled.essentia_resonator.untyped", pick("any kind", "종류 없음"));
        addItem(ModItems.SANITY_CHECKER, pick("Sanity Checker", "정신 검사기"));
        add("item.thaumicrekindled.creative_only", pick("Creative only", "크리에이티브 전용"));
        addBlock(ModBlocks.RESEARCH_TABLE, pick("Research Table", "연구 탁자"));
        addBlock(ModBlocks.CRUCIBLE, pick("Crucible", "도가니"));
        addBlock(ModBlocks.ALCHEMICAL_FURNACE, pick("Alchemical Furnace", "연금 화로"));
        addBlock(ModBlocks.ALEMBIC, pick("Arcane Alembic", "비전 증류기"));
        addBlock(ModBlocks.TUBE, pick("Essentia Tube", "에센시아 관"));
        addBlock(ModBlocks.TUBE_VALVE, pick("Essentia Valve", "에센시아 밸브"));
        addBlock(ModBlocks.TUBE_ONEWAY, pick("Directional Essentia Tube", "방향 에센시아 관"));
        addBlock(ModBlocks.TUBE_RESTRICT, pick("Restricted Essentia Tube", "제한 에센시아 관"));
        addBlock(ModBlocks.TUBE_FILTER, pick("Filtered Essentia Tube", "여과 에센시아 관"));
        addBlock(ModBlocks.TUBE_BUFFER, pick("Essentia Buffer", "에센시아 완충기"));
        add("block.thaumicrekindled.tube_buffer.empty", pick("Empty", "비어 있다"));
        add("block.thaumicrekindled.tube_buffer.holding", pick("%s — %s / %s", "%s — %s / %s"));
        addBlock(ModBlocks.JAR, pick("Warded Jar", "봉인된 단지"));
        addBlock(ModBlocks.VOID_JAR, pick("Void Jar", "공허 단지"));
        add("research.thaumicrekindled.clue", pick("You have discovered something that could aid future research",
                "앞으로의 연구에 도움이 될 무언가를 발견했다"));
        add("research.thaumicrekindled.needs_knowledge", pick("Needs practical knowledge of %s", "%s에 대한 실제 지식이 필요하다"));
        add("research.thaumicrekindled.needs_clue", pick("Something is still to be found out in the world",
                "세상에서 아직 알아내야 할 것이 있다"));
        addBlock(ModBlocks.ETHEREAL_BLOOM, pick("Ethereal Bloom", "에테르 꽃"));
        add("entity.thaumicrekindled.alumentum", pick("Alumentum", "알루멘텀"));
        addBlock(ModBlocks.ARCANE_PEDESTAL, pick("Arcane Pedestal", "비전 받침대"));
        addBlock(ModBlocks.ELDRITCH_ALTAR, pick("Eldritch Altar", "엘드리치 제단"));
        addBlock(ModBlocks.ELDRITCH_CAP, pick("Eldritch Capstone", "엘드리치 갓돌"));
        addBlock(ModBlocks.ELDRITCH_OBELISK, pick("Eldritch Obelisk", "엘드리치 오벨리스크"));
        addBlock(ModBlocks.ELDRITCH_OBELISK_BODY, pick("Eldritch Obelisk", "엘드리치 오벨리스크"));
        addBlock(ModBlocks.ELDRITCH_PORTAL, pick("Eldritch Portal", "엘드리치 차원문"));
        addBlock(ModBlocks.BANNER, pick("Crimson Cult Banner", "진홍 교단 깃발"));
        addItem(ModItems.CRIMSON_BANNER, pick("Crimson Cult Banner", "진홍 교단 깃발"));
        addItem(ModItems.PRIMORDIAL_PEARL, pick("Primordial Pearl", "원시 진주"));
        addItem(ModItems.LOOT_BAG_COMMON, pick("Common Treasure", "평범한 보물"));
        addItem(ModItems.LOOT_BAG_UNCOMMON, pick("Uncommon Treasure", "드문 보물"));
        addItem(ModItems.LOOT_BAG_RARE, pick("Rare Treasure", "귀한 보물"));
        String[][] banners = {{"white", "White Banner", "흰 깃발"}, {"orange", "Orange Banner", "주황 깃발"},
                {"magenta", "Magenta Banner", "자홍 깃발"}, {"light_blue", "Light Blue Banner", "하늘색 깃발"},
                {"yellow", "Yellow Banner", "노란 깃발"}, {"lime", "Lime Banner", "연두 깃발"},
                {"pink", "Pink Banner", "분홍 깃발"}, {"gray", "Gray Banner", "회색 깃발"},
                {"light_gray", "Light Gray Banner", "연회색 깃발"}, {"cyan", "Cyan Banner", "청록 깃발"},
                {"purple", "Purple Banner", "보라 깃발"}, {"blue", "Blue Banner", "파란 깃발"},
                {"brown", "Brown Banner", "갈색 깃발"}, {"green", "Green Banner", "초록 깃발"},
                {"red", "Red Banner", "빨간 깃발"}, {"black", "Black Banner", "검은 깃발"}};
        for (String[] banner : banners) {
            add("item.thaumicrekindled.banner." + banner[0], pick(banner[1], banner[2]));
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
        addBlock(ModBlocks.LOOT_URN, pick("Old Urn", "오래된 항아리"));
        addBlock(ModBlocks.LOOT_CRATE, pick("Abandoned Crate", "버려진 상자"));
        addBlock(ModBlocks.ELDRITCH_NOTHING, pick("Eldritch Nothing", "엘드리치 허무"));
        addBlock(ModBlocks.ELDRITCH_LOCK, pick("Ancient Locking Mechanism", "고대 잠금 장치"));
        addBlock(ModBlocks.IMPASSABLE, pick("Impassable", "통행 불가"));
        addBlock(ModBlocks.CRAB_SPAWNER, pick("Crusted Opening", "딱지 앉은 구멍"));
        addBlock(ModBlocks.LIQUID_DEATH, pick("Liquid Death", "액체 죽음"));
        addItem(ModItems.RUNED_TABLET, pick("Runed Tablet", "룬 석판"));
        addItem(ModItems.MUNDANE_AMULET, pick("Mundane Amulet", "평범한 부적"));
        addItem(ModItems.MUNDANE_RING, pick("Mundane Ring", "평범한 반지"));
        addItem(ModItems.MUNDANE_BELT, pick("Mundane Belt", "평범한 허리띠"));
        add("item.thaumicrekindled.apprentice_ring", pick("Apprentice's Ring of %s", "%s의 견습생 반지"));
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
        add("item.thaumicrekindled.vis_stone.text", pick("Bit by bit, fills the wand in your hand", "손에 든 완드를 조금씩 채운다"));
        add("item.thaumicrekindled.vis_amulet.capacity", pick("Holds up to %s of each", "종류마다 %s까지 담는다"));
        add("item.thaumicrekindled.vis_amulet.vis", pick("%s %s", "%s %s"));
        addItem(ModItems.VIS_AMULET, pick("Amulet of Vis Storage", "비스 저장 부적"));
        addItem(ModItems.THAUMOSTATIC_GIRDLE, pick("Thaumostatic Girdle", "타우모스태틱 허리띠"));
        add("item.thaumicrekindled.runic_charge", pick("Runic shield +%s", "룬 보호막 +%s"));
        addItem(ModItems.TRIPLE_MEAT_TREAT, pick("Triple Meat Treat", "세 고기 간식"));
        addItem(ModItems.MEAT_CHUNKS.get("beef"), pick("Beef Nugget", "소고기 조각"));
        addItem(ModItems.MEAT_CHUNKS.get("chicken"), pick("Chicken Nugget", "닭고기 조각"));
        addItem(ModItems.MEAT_CHUNKS.get("pork"), pick("Pork Nugget", "돼지고기 조각"));
        addItem(ModItems.MEAT_CHUNKS.get("fish"), pick("Fish Nugget", "생선 조각"));
        add("jei.thaumicrekindled.instability", pick("Instability: %s", "불안정: %s"));
        add("subtitles.thaumicrekindled.runicshieldeffect", pick("Runic shield flares", "룬 보호막이 번쩍인다"));
        add("curios.identifier.necklace", pick("Amulet", "부적"));
        add("curios.identifier.ring", pick("Ring", "반지"));
        add("curios.identifier.belt", pick("Belt", "허리띠"));
        add("item.thaumicrekindled.runed_tablet.text", pick("It seems to be part of something larger.",
                "더 큰 무언가의 일부인 것 같다."));
        addItem(ModItems.LIQUID_DEATH_BUCKET, pick("Bucket of Liquid Death", "액체 죽음 양동이"));
        add("subtitles.thaumicrekindled.wind", pick("Wind howls", "바람이 운다"));
        add("subtitles.thaumicrekindled.pump", pick("Lock turns", "자물쇠가 돈다"));
        add("subtitles.thaumicrekindled.runicshieldcharge", pick("Runes catch", "룬이 깨어난다"));
        add("subtitles.thaumicrekindled.evilportal", pick("Way hums", "길이 웅웅거린다"));
        add("subtitles.thaumicrekindled.spill", pick("Crucible spills", "도가니가 넘친다"));
        add("subtitles.thaumicrekindled.bubble", pick("Crucible bubbles", "도가니가 보글거린다"));
        add("subtitles.thaumicrekindled.jar", pick("Glass clinks", "유리가 달그락거린다"));
        add("subtitles.thaumicrekindled.page", pick("Page rustles", "종이가 바스락거린다"));
        add("subtitles.thaumicrekindled.crystal", pick("Crystal chimes", "수정이 울린다"));
        add("subtitles.thaumicrekindled.craftfail", pick("Working fails", "작업이 실패한다"));
        add("subtitles.thaumicrekindled.cameraticks", pick("Focus clicks into place", "초점이 딸깍 끼워진다"));
        add("subtitles.thaumicrekindled.squeek", pick("Valve squeaks", "밸브가 끼익거린다"));
        add("subtitles.thaumicrekindled.creak", pick("Tube creaks", "관이 삐걱거린다"));
        add("subtitles.thaumicrekindled.rumble", pick("Ground rumbles", "땅이 우르릉거린다"));
        add("subtitles.thaumicrekindled.fireloop", pick("Flames roar", "불길이 으르렁거린다"));
        add("subtitles.thaumicrekindled.brain", pick("Brain sighs", "뇌가 한숨을 쉰다"));
        add("subtitles.thaumicrekindled.infuserstart", pick("Infusion stirs", "주입이 시작된다"));
        add("subtitles.thaumicrekindled.infuser", pick("Infusion hums", "주입 제단이 웅웅거린다"));
        add("subtitles.thaumicrekindled.hhon", pick("Mechanism engages", "장치가 맞물린다"));
        add("subtitles.thaumicrekindled.hhoff", pick("Mechanism releases", "장치가 풀린다"));
        add("subtitles.thaumicrekindled.write", pick("Quill scratches", "깃펜이 사각거린다"));
        add("subtitles.thaumicrekindled.erase", pick("Ink is scraped away", "잉크를 긁어낸다"));
        add("subtitles.thaumicrekindled.swing", pick("Blade sweeps", "칼날이 휩쓴다"));
        add("subtitles.thaumicrekindled.heartbeat", pick("Heart pounds", "심장이 쿵쾅거린다"));
        add("subtitles.thaumicrekindled.whispers", pick("Something whispers", "무언가가 속삭인다"));
        addBlock(ModBlocks.INFUSION_MATRIX, pick("Runic Matrix", "룬 결계"));
        addBlock(ModBlocks.ARCANE_PILLAR, pick("Infusion Pillar", "주입 기둥"));
        add("block.thaumicrekindled.infusion_matrix.asleep", pick("The stones hang still", "돌이 가만히 떠 있다"));
        add("block.thaumicrekindled.infusion_matrix.steady", pick("Awake, and evenly laid out", "깨어 있고, 고르게 놓였다"));
        add("block.thaumicrekindled.infusion_matrix.lopsided", pick("Awake, but the ring pulls one way (%s)", "깨어 있지만 고리가 한쪽으로 쏠렸다 (%s)"));
        add("block.thaumicrekindled.infusion_matrix.steadied", pick("Awake, and held steady (%s)", "깨어 있고, 단단히 붙들려 있다 (%s)"));
        add("block.thaumicrekindled.infusion_matrix.woken", pick("The altar wakes", "제단이 깨어난다"));
        add("block.thaumicrekindled.infusion_matrix.unbuilt", pick("The altar is not finished", "제단이 아직 완성되지 않았다"));
        add("block.thaumicrekindled.infusion_matrix.busy", pick("Already working", "이미 일하고 있다"));
        add("block.thaumicrekindled.infusion_matrix.nothing", pick("What is laid out here makes nothing", "여기 놓인 것으로는 아무것도 되지 않는다"));
        add("block.thaumicrekindled.infusion_matrix.gathering", pick("Drawing in what it needs", "필요한 것을 끌어당기고 있다"));
        add("block.thaumicrekindled.infusion_matrix.owed", pick("Still thirsty for %s", "아직 %s을(를) 원한다"));
        addItem(ModItems.FILTER, pick("Vis Filter", "비스 여과망"));
        addItem(ModItems.PHIAL, pick("Glass Phial", "유리 약병"));
        addItem(ModItems.JAR_LABEL, pick("Jar Label", "단지 라벨"));
        add("item.thaumicrekindled.jar_label.written", pick("Label: %s", "%s 라벨"));
        add("item.thaumicrekindled.jar_label.blank", pick("Nothing written on it yet", "아직 아무것도 적혀 있지 않다"));
        add("block.thaumicrekindled.alembic.msg.1", pick("Nothing sloshes inside.", "안에서 아무것도 찰랑이지 않는다."));
        add("block.thaumicrekindled.alembic.msg.2", pick("Something sloshes about at the bottom.", "바닥에서 무언가 조금 찰랑인다."));
        add("block.thaumicrekindled.alembic.msg.3", pick("It sounds about half full.", "반쯤 찬 소리가 난다."));
        add("block.thaumicrekindled.alembic.msg.4", pick("It sounds nearly full.", "거의 찬 소리가 난다."));
        add("block.thaumicrekindled.alembic.msg.5", pick("It sounds full to the brim.", "가득 찬 소리가 난다."));
        addBlock(ModBlocks.ARCANE_WORKBENCH, pick("Arcane Worktable", "비전 작업대"));

        // --- wand ---
        add("item.thaumicrekindled.wand", pick("Wand", "완드"));
        add("item.thaumicrekindled.wand.named", pick("%s Capped %s Wand", "%s 씌운 %s 완드"));
        add("item.thaumicrekindled.staff.named", pick("%s Capped %s Staff", "%s 씌운 %s 지팡이"));
        add("item.thaumicrekindled.sceptre.named", pick("%s Capped %s Sceptre", "%s 씌운 %s 셉터"));
        add("key.categories.thaumicrekindled", "Thaumic Rekindled");
        add("key.thaumicrekindled.change_focus", pick("Change Wand Focus", "완드 포커스 바꾸기"));
        add("key.thaumicrekindled.tool_setting", pick("Change Tool Setting", "도구 설정 바꾸기"));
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
            add("wand_rod.thaumicrekindled." + staff[0] + "_staff", pick(staff[1], staff[2]));
            add("item.thaumicrekindled.wand_rod_" + staff[0] + "_staff", pick(staff[0].equals("primal")
                    ? "Staff Core of the Primal" : rodItem(staff[1]) + " Staff Core", staff[2] + " 지팡이 심"));
        }
        addWandCap("iron", "Iron", "철");
        addWandCap("copper", "Copper", "구리");
        addWandCap("gold", "Gold", "금");
        addWandCap("silver", "Silver", "은");
        addWandCap("thaumium", "Thaumium", "타우미움");
        addWandCap("void", "Void", "공허");
        add("gui.thaumicrekindled.not_enough_vis", pick("The wand does not hold enough", "완드에 든 것이 모자라다"));
        add("gui.thaumicrekindled.research_missing", pick("You have not learned how to work this yet.",
                "아직 이것을 다루는 법을 배우지 못했다."));
        addItem(ModItems.SCRIBING_TOOLS, pick("Scribing Tools", "필기구"));
        addItem(ModItems.RESEARCH_NOTES, pick("Research Notes", "연구 노트"));
        addItem(ModItems.THAUMONOMICON, pick("Thaumonomicon", "타우모노미콘"));
        addItem(ModItems.THAUMONOMICON_CHEAT, pick("Thaumonomicon", "타우모노미콘"));
        add("item.thaumicrekindled.thaumonomicon_cheat.tooltip", pick("Cheat Sheet", "치트 시트"));
        add("research.thaumicrekindled.locked", pick("Something must come first", "먼저 알아내야 할 것이 있다"));
        add("research.thaumicrekindled.purchase", pick("Click to learn this with your research points",
                "클릭하면 연구 점수로 배운다"));
        add("research.thaumicrekindled.short", pick("You do not have the research points for this yet",
                "아직 연구 점수가 모자란다"));
        add("research.thaumicrekindled.complete", pick("Research complete", "연구 완료"));
        add("item.thaumicrekindled.warping", pick("Warping %s", "뒤틀림 %s"));
        add("item.thaumicrekindled.sapless", pick("Lesser Sapping", "약한 흡수"));
        add("item.thaumicrekindled.loot_bag.use", pick("Use to open, or keep it to trade", "써서 열거나, 거래용으로 둔다"));
        String[][] charm = {{"It seems to be seeping", "무언가 스며 나오는 것 같다"},
                {"You could swear it is whispering", "속삭이는 소리가 들리는 것만 같다"},
                {"It shakes in your hand", "손 안에서 떨린다"},
                {"Its hum is oddly calming", "웅웅거리는 소리가 묘하게 편안하다"},
                {"Was that a seventh colour?", "방금 일곱 번째 색이 보였던가?"}};
        for (int line = 0; line < charm.length; line++) {
            add("item.thaumicrekindled.primal_charm." + line, pick(charm[line][0], charm[line][1]));
        }
        add("item.thaumicrekindled.wand.capacity", pick("Capacity %s", "용량 %s"));
        add("item.thaumicrekindled.wand.vis_cost", pick("(%s%% vis cost)", "(비스 값 %s%%)"));
        add("item.thaumicrekindled.wand.focus_cost", pick(", %s a cast", ", 한 번에 %s"));
        add("item.thaumicrekindled.wand.focus_cost_tick", pick(", %s a tick", ", 틱마다 %s"));
        add("item.thaumicrekindled.wand.vis_cost_average", pick(" (%s%% vis cost on average)", " (평균 비스 값 %s%%)"));
        add("gui.thaumicrekindled.no_ink.0", pick("Your scribing tools have run dry!", "필기구의 잉크가 다 떨어졌다!"));
        add("gui.thaumicrekindled.no_ink.1", pick("Refill them to carry on.", "다시 채워야 계속할 수 있다."));
        add("gui.thaumicrekindled.manipulator.vis_cost", pick("Vis cost", "비스 값"));
        add("gui.thaumicrekindled.manipulator.experience_cost", pick("Experience cost", "경험치 값"));
        add("gui.thaumicrekindled.manipulator.start", pick("Start the upgrade", "강화 시작"));
        add("research.thaumicrekindled.has_note", pick("You already carry a note for this", "이미 이것의 노트를 지니고 있다"));
        add("research.thaumicrekindled.need_scribing", pick("You need scribing tools and paper to take a note",
                "노트를 쓰려면 필기구와 종이가 필요하다"));
        add("research.thaumicrekindled.forbidden", pick("Forbidden knowledge (%s)", "금지된 지식 (%s)"));
        String[][] forbidden = {{"Mostly harmless", "거의 무해"}, {"Minor", "가벼움"}, {"Moderate", "보통"},
                {"Dangerous", "위험"}, {"Taboo", "금기"}};
        for (int level = 1; level <= forbidden.length; level++) {
            add("research.thaumicrekindled.forbidden." + level, pick(forbidden[level - 1][0], forbidden[level - 1][1]));
        }
        add("research.thaumicrekindled.instability", pick("Instability: %s", "불안정도: %s"));
        String[][] instability = {{"Negligible", "미미함", "§1"}, {"Minor", "낮음", "§9"}, {"Moderate", "보통", "§5"},
                {"High", "높음", "§e"}, {"Very High", "매우 높음", "§6"}, {"Dangerous", "위험", "§4"}};
        for (int level = 0; level < instability.length; level++) {
            add("research.thaumicrekindled.instability." + level, pick(instability[level][2] + instability[level][0] + "§r",
                    instability[level][2] + instability[level][1] + "§r"));
        }
        add("research.thaumicrekindled.construct", pick("Construct", "구조물"));
        add("research.thaumicrekindled.primal_aspect", pick("Primal aspect", "원시 상"));
        add("research.thaumicrekindled.cant_understand", pick("You lack the knowledge to make sense of this.",
                "이것을 이해할 만한 지식이 없다."));
        add("message.thaumicrekindled.primal_charm", pick(
                "Strange energies flicker around the primal charm and fade, and you are left oddly inspired...",
                "원시 부적 주위에 이상한 기운이 일렁이다 사라진다. 묘하게 영감이 떠오른다..."));
        add("item.thaumicrekindled.research_notes.unknown", pick("Unread Knowledge", "읽지 않은 지식"));
        add("item.thaumicrekindled.research_notes.reveal", pick("Right-click to read it through", "우클릭해서 읽어 본다"));
        add("item.thaumicrekindled.research_notes.on", pick("Research Notes: %s", "연구 노트: %s"));

        add("note.thaumicrekindled.written", pick("You draw up a fresh set of notes.", "새 연구 노트를 그려냈다."));
        add("note.thaumicrekindled.already_carried", pick("You are already carrying those notes.", "이미 그 연구 노트를 지니고 있다."));
        add("note.thaumicrekindled.not_ready", pick("There is nothing there to work on yet.", "아직 그것을 연구할 수 없다."));
        add("note.thaumicrekindled.no_paper", pick("You have no paper to write on.", "쓸 종이가 없다."));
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
        add("block.thaumicrekindled.taint_fibre.1", pick("Tainted Grass", "오염된 풀"));
        add("block.thaumicrekindled.taint_fibre.2", pick("Tainted Plant", "오염된 식물"));
        add("block.thaumicrekindled.taint_fibre.3", pick("Spore Stalk", "포자 줄기"));
        add("block.thaumicrekindled.taint_fibre.4", pick("Mature Spore Stalk", "다 자란 포자 줄기"));
        addBlock(ModBlocks.TAINT_SOIL, pick("Tainted Soil", "오염된 흙"));
        addBlock(ModBlocks.TAINT_CRUST, pick("Crusted Taint", "오염 껍질"));
        addBlock(ModBlocks.FLUX_GOO, pick("Flux Goo", "플럭스 구스"));
        addBlock(ModBlocks.AURA_NODE, pick("Aura Node", "오라 노드"));
        addBlock(ModBlocks.SILVERWOOD_KNOT, pick("Silverwood Log", "은빛나무 원목"));
        add("entity.thaumicrekindled.aspect_orb", pick("Aspect Orb", "상 구슬"));
        add("entity.thaumicrekindled.following_item", pick("Following Item", "따라오는 물건"));
        add("node_type.thaumicrekindled.normal", pick("Normal", "평범함"));
        add("node_type.thaumicrekindled.unstable", pick("Unstable", "불안정함"));
        add("node_type.thaumicrekindled.dark", pick("Sinister", "불길함"));
        add("node_type.thaumicrekindled.tainted", pick("Tainted", "오염됨"));
        add("node_type.thaumicrekindled.hungry", pick("Hungry", "굶주림"));
        add("node_type.thaumicrekindled.pure", pick("Pure", "순수함"));
        add("node_modifier.thaumicrekindled.bright", pick("Bright", "밝음"));
        add("node_modifier.thaumicrekindled.pale", pick("Pale", "흐림"));
        add("node_modifier.thaumicrekindled.fading", pick("Fading", "사그라듦"));
        add("note.thaumicrekindled.copy", pick("Copy these notes", "이 노트를 베낀다"));
        add("note.thaumicrekindled.learned", pick("You work out %s.", "%s을(를) 알아냈다."));
        add("entity.thaumicrekindled.boss.enraged", pick("%s flies into a rage at the weight of your blows.",
                "%s: 거센 일격에 격분한다."));
        add("boss.thaumicrekindled.golem", pick("Something huge stands still in the room ahead. Then its old frame starts to hum.",
                "앞 방에 거대한 것이 멈춰 서 있다. 그러다 낡은 몸체가 웅웅 울리기 시작한다."));
        add("boss.thaumicrekindled.warden", pick("Darkness gathers over the far pedestal. Something is on its way.",
                "먼 받침대 위로 어둠이 모여든다. 무언가가 오고 있다."));
        add("boss.thaumicrekindled.crimson", pick("A red portal tears open close by. The Crimson Cult is coming through; shut it fast.",
                "가까이에서 붉은 차원문이 찢어지듯 열린다. 진홍 교단이 넘어오고 있다. 서둘러 닫아라."));
        add("boss.thaumicrekindled.taint", pick("Something wet stirs in the next room, something that keeps on growing.",
                "옆 방에서 축축한 것이 꿈틀거린다. 멈추지 않고 자라나는 무언가다."));
        add("warp.thaumicrekindled.gained.permanent", pick("You have gained permanent Warp!", "영구 뒤틀림을 얻었다!"));
        add("warp.thaumicrekindled.gained.sticky", pick("You have gained Warp!", "뒤틀림을 얻었다!"));
        add("warp.thaumicrekindled.gained.temporary", pick("You have gained temporary Warp!", "일시적 뒤틀림을 얻었다!"));
        add("warp.thaumicrekindled.lost.sticky", pick("You have lost Warp!", "뒤틀림을 잃었다!"));
        add("warp.thaumicrekindled.hunger.unsatisfied", pick("Ordinary food does nothing for this hunger.",
                "평범한 음식으로는 이 허기를 달랠 수 없다."));
        add("warp.thaumicrekindled.hunger.fading", pick("The hunger starts to ebb.", "허기가 가라앉기 시작한다."));
        add("message.thaumicrekindled.no_flight", pick("Something here will not let you stay aloft.",
                "이곳의 무언가가 비행을 막는다."));
        add("message.thaumicrekindled.taint_item_poison", pick("The %s melts away and leaves its taint in you.",
                "%s이(가) 녹아내리며 오염을 옮겼다."));
        add("death.attack.thaumicrekindled.dissolve", pick("%1$s melted away", "%1$s이(가) 녹아 없어졌다"));
        add("death.attack.thaumicrekindled.taint", pick("%1$s was eaten through by Taint", "%1$s이(가) 오염에 잠식되었다"));
        add("death.attack.thaumicrekindled.taint.player", pick("%1$s was eaten through by Taint while fighting %2$s",
                "%1$s이(가) %2$s와(과) 싸우다 오염에 잠식되었다"));
        add("death.attack.thaumicrekindled.tentacle", pick("%1$s was wrung out by %2$s", "%1$s이(가) %2$s에게 졸려 죽었다"));
        add("death.attack.thaumicrekindled.dissolve.player", pick("%1$s melted away while fighting %2$s",
                "%1$s이(가) %2$s와(과) 싸우다 녹아 없어졌다"));
        add("note.thaumicrekindled.no_ink", pick("Your scribing tools have run dry.", "필기구의 잉크가 말랐다."));

        add("research.thaumicrekindled.take_note", pick("Click to draw up notes", "클릭해 연구 노트 그리기"));
        add("research.thaumicrekindled.popup", pick("Research notes for %s are now in your pack", "%s의 연구 노트를 가방에 넣었다"));
        add("research.thaumicrekindled.crafting", pick("On the bench", "작업대에서"));
        add("research.thaumicrekindled.arcane_crafting", pick("At the arcane worktable", "비전 작업대에서"));
        add("research.thaumicrekindled.in_crucible", pick("In the crucible", "도가니에서"));
        add("research.thaumicrekindled.in_matrix", pick("At the matrix", "룬 결계에서"));
        add("research.thaumicrekindled.in_matrix_enchanting", pick("Enchanting at the matrix", "룬 결계에서 마법부여"));
        add("research.thaumicrekindled.levels", pick("%s levels", "%s 레벨"));
        add("research.thaumicrekindled.click_through", pick("Click to read how it is made", "눌러서 만드는 법 보기"));
        add("research.thaumicrekindled.go_back", pick("Back", "돌아가기"));
        add("research.thaumicrekindled.smelting", pick("In the fire", "불에서"));
        add("research.thaumicrekindled.recipe_missing", pick("The page has faded.", "지면이 바래 알아볼 수 없다."));
        add("notice.thaumicrekindled.unknown", pick("There is nothing to learn here.", "여기서는 배울 것이 없다."));
        add("notice.thaumicrekindled.points", pick("%2$s: +%1$s research points", "%2$s 연구 점수 +%1$s"));
        add("notice.thaumicrekindled.discovered", pick("You have found a new aspect: %s", "새로운 상을 찾았다: %s"));
        add("notice.thaumicrekindled.study", pick("To make sense of this you must first study %s",
                "이걸 이해하려면 먼저 %s을(를) 알아야 한다"));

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
            add("research_category." + ThaumicRekindled.MODID + "." + category[0], pick(category[1], category[2]));
        }

        String[][] research = {
                {"alchemical_duplication", "Alchemical Duplication", "연금 복제",
                 "There are many substances in the world that are alchemical in nature. By carefully adding the proper aspects to them you can make more of them: gunpowder, slime, glowstone, ink and the two prismarines, each doubled.",
                 "세상에는 본디 연금술적인 물질이 많다. 알맞은 상을 조심스레 더하면 그것을 더 만들 수 있다. 화약, 슬라임, 발광석 가루, 먹물, 두 가지 프리즈머린을 각각 둘로 불린다."},
                {"alchemical_manufacture", "Alchemical Manufacture", "연금 제조",
                 "You have mastered the basics of alchemy and are ready to make more complex substances from scratch: clay, cobweb, mossy cobblestone, ice, lava and grass, all hard to come by otherwise.",
                 "연금술의 기초를 익혀 더 복잡한 물질을 처음부터 만들 수 있다. 점토, 거미줄, 이끼 낀 조약돌, 얼음, 용암, 잔디처럼 달리 얻기 어려운 것들이다."},
                {"alumentum", "Alumentum", "알루멘툼",
                 "Coal that has been round again. What comes out of the water holds four times the fire it went in with, and in an alchemical furnace it does one thing more: while it burns, the furnace sends its slurry up to the alembics twice as often. Thrown, it goes off where it lands; a dispenser will throw it too.",
                 "한 번 더 돌린 석탄이다. 물에서 나온 것은 들어갈 때의 네 배를 품고 있고, 연금 화로에서는 한 가지를 더 한다 — 타는 동안 화로가 증류기로 슬러리를 두 배 자주 올려 보낸다. 던지면 떨어진 곳에서 터진다. 디스펜서로도 던질 수 있다."},
                {"arc_table", "Arcane Worktable", "비전 작업대",
                 "A bench with a cloth laid over it and a place to set a wand down. Lay a wand on a table and it becomes one. What is shaped here costs vis as well as materials, and the vis comes out of the wand — so the bench is only ever as good as what is lying on it.",
                 "천을 덮고 완드를 놓을 자리를 낸 작업대. 탁자에 완드를 올려 두면 이것이 된다. 여기서 만드는 것은 재료 말고도 비스를 먹으며, 그 비스는 완드에서 나온다. 그러니 작업대는 그 위에 놓인 것만큼만 쓸모가 있다."},
                {"arcane_bore", "Arcane Bore", "비전 굴착기",
                 "The arcane bore carries an excavation focus further than any wand can, and needs nobody standing over it. Set it directly above or below its base, point it with a wand and give it a redstone signal, and it eats a tunnel out the way it faces, sixty-four blocks deep, sweeping round in a spiral as it goes. Its left slot takes the excavation focus, and whatever has been worked into that focus goes into the digging as well.",
                 "비전 굴착기는 완드로는 닿지 않는 데까지, 지켜보는 사람 없이도 발굴 포커스를 부린다. 받침 바로 위나 아래에 놓고 완드로 방향을 잡은 뒤 레드스톤 신호를 주면, 바라보는 쪽으로 나선을 그리며 예순네 칸 깊이의 굴을 파 나간다. 왼쪽 칸에는 발굴 포커스를 넣는다. 그 포커스에 깃든 것은 굴착기가 파는 데에도 그대로 실린다."},
                {"arcane_ear", "Arcane Ear", "비전 귀",
                 "An ear that hears note blocks. Tune it as you would a note block, a click a semitone up; it listens in the voice of whatever it is fixed to, the way a note block plays in the voice of what it stands on. When a note block within sixty-four blocks plays its note, it gives a short, full redstone pulse, through what it is fixed to as well. It can be fixed to any face.",
                 "소리 블록을 듣는 귀다. 소리 블록처럼 누를 때마다 반음씩 올려 맞춘다. 소리 블록이 딛고 선 것의 음색으로 울리듯, 귀는 붙어 있는 것의 음색으로 듣는다. 64칸 안의 소리 블록이 그 음을 울리면 짧고 꽉 찬 레드스톤 신호를 낸다. 붙은 블록을 통해서도 낸다. 어느 면에나 붙일 수 있다."},
                {"arcane_lamp", "Arcane Lamp", "비전 램프",
                 "A lamp of brass and amber that lights more than itself. It hangs from a wall, a floor or a ceiling, and many times a second it tries to set a point of light down somewhere dim within fifteen blocks, so that within a minute or two the cave or cellar round it fills with light from nowhere in particular. It never goes out, but when the lamp is taken away every light it set down goes out with it.",
                 "놋쇠와 호박으로 만든 램프인데 저 자신보다 넓게 밝힌다. 벽이든 바닥이든 천장이든 매달 수 있고, 1초에도 여러 번 열다섯 칸 안의 어둑한 곳에 빛 한 점을 놓으려 한다. 한두 분이면 둘레의 동굴이나 지하실이 어디서 오는지 모를 빛으로 찬다. 꺼지는 일은 없지만, 램프를 치우면 놓아 둔 빛도 모두 함께 꺼진다."},
                {"arcane_spa", "Arcane Spa", "비전 스파",
                 "Throwing salts into water is a chore. The spa takes water, by bucket or by pipe from any side, and bath salts, through its panel or from a hopper on any side but the top. Every two seconds it mixes a bucket of the one with a dose of the other and pumps it into the pool above, which spreads a block at a time to five by five wherever there is floor. Switched over on its panel, it pumps whatever its tank holds, unmixed. A redstone signal stops it.",
                 "소금을 물에 던지는 일은 번거롭고, 쉽게 덜 수 있다. 스파는 물을 양동이로든 관으로든 어느 면으로나 받고, 목욕 소금을 화면으로든 위를 뺀 어느 면의 깔때기로든 받는다. 그리고 2초마다 물 한 양동이에 소금 한 줌을 섞어 위쪽 웅덩이로 퍼 올린다. 웅덩이는 바닥이 있는 곳으로 한 칸씩 퍼져 5×5까지 된다. 화면에서 바꾸면 섞지 않고 통에 담긴 것을 그대로 퍼 올리는데, 액체라면 거의 무엇이든 된다. 레드스톤 신호가 들어오면 멈춘다."},
                {"arcane_stone", "Arcane Stone", "비전 석재",
                 "Common stone with a shard worked into it, and it stops being common. It takes the aura the way a wick takes oil, which is why every worthwhile structure in this craft is built of it.",
                 "흔한 돌에 조각을 섞어 넣으면 더는 흔하지 않게 된다. 심지가 기름을 빨아들이듯 오라를 머금는다. 이 기예에서 값나가는 구조물이 하나같이 이것으로 지어지는 이유다."},
                {"armor_fortress", "Fortress Armour", "요새 갑옷",
                 "Thaumium armour is plainly made; worked with more care, it becomes something better. A finished suit of thaumium goes under the matrix and comes back out as fortress plate. It stops what void metal stops and lasts as long as the thaumium it was, which no single metal manages, and no enchanting table will ever be offered better steel. Fire and blasts it turns aside most surely of all, and it takes a little of the bite out of magic as well.",
                 "타우미움 갑옷은 내세울 것이 많지만 판금으로서는 투박하게 만들어졌고, 더 공들여 다듬으면 더 나은 것이 된다. 완성된 타우미움 한 벌을 룬 결계 아래에 두면 요새 판금이 되어 나온다. 공허 금속이 막는 만큼 막으면서 원래의 타우미움만큼 간다. 어느 금속 하나로도 둘 다 되지 않는다. 마법 부여대가 이보다 나은 쇠를 받아 본 적도 없다. 불과 폭발은 무엇보다 확실히 튕겨 내고, 마법도 조금은 무디게 한다."},
                {"armor_void_fortress", "Void Robes", "공허 로브",
                 "A suit of void metal taken apart on the altar and sewn back onto cloth. It stops what the metal stopped and comes apart as fast as the metal did, and in exchange it takes five parts in a hundred off every price, at each of its three pieces. This one has a hood and no boots -- the metal never made a good shoe, and the robe never made a good helm until there was metal to line it with. Its hood sees what the goggles of revealing see: aura nodes, and the notes of arcane ears.",
                 "공허 금속 한 벌을 제단에서 뜯어 천에 다시 꿰맨 것이다. 금속이 막던 만큼 막고 금속이 부서지던 만큼 빨리 부서지며, 그 대신 세 점이 저마다 모든 값에서 백분의 오를 깎는다. 이쪽은 두건이 있고 신이 없다. 그 금속으로는 쓸 만한 신이 나온 적이 없고, 천으로는 안을 댈 금속이 생기기 전까지 쓸 만한 투구가 나온 적이 없다. 두건은 계시의 고글이 보는 것을 본다. 오라 노드와 비전 귀의 음이다."},
                {"aspects", "Aspects", "상",
                 "Every object and every creature is bound up with mystical elements called aspects. They tell what a thing is made of and which way it leans: a plain stone may hold earth and nothing else, while a tree or an animal is a mixture of several in differing amounts. Nearly fifty are known. A thaumometer will name them for you, one object at a time, and what it names is written down here as you go. Aspects come in two kinds, primal and compound.",
                 "물건이든 생물이든 모든 것은 상이라 불리는 신비한 원소에 묶여 있다. 상은 그것이 무엇으로 이루어졌고 어느 쪽으로 기우는지를 말해 준다. 평범한 돌은 흙만 지닐 수도 있지만, 나무나 짐승은 여러 상이 저마다 다른 양으로 섞여 있다. 알려진 것은 쉰 가지에 가깝다. 타우모미터는 한 번에 하나씩 그 이름을 알려 주고, 알아낸 이름은 이곳에 차곡차곡 적힌다. 상은 원초 상과 복합 상, 두 갈래로 나뉜다."},
                {"banners", "Banners", "깃발",
                 "Dyed cloth on a pole, or hung from a wall. Put a filled phial to one to paint its aspect on it; crouch and touch it to wipe it off again.",
                 "장대에 매달거나 벽에 거는 물들인 천이다. 채운 유리병을 대면 그 상을 그려 넣고, 웅크리고 대면 지운다."},
                {"basic_artiface", "Primal Charm", "원시 부적",
                 "Where artifice starts: a shard of every primal and the balanced shard that holds them, worked round a ring of gold. Nothing much is done with a charm on its own; a great deal is built round one. Quicksilver laid on the back of a pane of glass makes a mirror, which is the other thing nearly every device needs.",
                 "인공물이 시작되는 자리다. 원시마다 조각 하나와 그것들을 붙드는 균형 조각을 금 고리에 둘러 엮었다. 부적 하나로 하는 일은 별로 없지만, 이것을 둘러싸고 짓는 것은 많다. 판유리 뒤에 수은을 바르면 거울이 되는데, 장치 거의 모두가 필요로 하는 또 하나다."},
                {"basic_thaumaturgy", "Wands", "완드",
                 "The wand is the plainest of a thaumaturge's tools and the most important. It shapes things at the workbench, wakes devices such as the crucible, and does a great deal else besides. It holds vis, not much of it in a plain wand, and spends it as it works. It does not fill itself: hold use on an aura node to draw vis out of it, set the wand on a wand recharge pedestal near one, or wear an amulet of vis. While it is in hand, a dial at the top left shows what it holds.",
                 "완드는 가장 수수하면서 가장 중요한 도구다. 작업대에서 물건을 빚고, 도가니 같은 장치를 깨우며, 그 밖에도 많은 일을 한다. 비스를 담아 두었다가 일할 때 쓰는데, 수수한 완드에 드는 양은 얼마 되지 않는다. 스스로 차지는 않는다. 오라 노드에 대고 사용 키를 누르고 있으면 노드에서 비스를 길어 오고, 노드 가까이의 완드 재충전 받침대에 올려 두거나 비스 부적을 걸어도 된다. 손에 든 동안에는 화면 왼쪽 위의 눈금판이 담긴 양을 보여 준다."},
                {"bath_salts", "Purifying Bath Salts", "정화의 목욕 소금",
                 "Warp is a danger to even the careful thaumaturge, and to those who have dabbled too far it is more than a nuisance. These salts help. Toss them into still water and as they dissolve it turns to a silvery purifying fluid. Step in and it soothes away the day and wards you against warp for a while, used up in doing so. The deeper warp has set in, the shorter the ward. Dropped anywhere, the fragile salts dissolve within ten seconds.",
                 "뒤틀림은 아무리 조심하는 마법사에게도 위험이고, 지나치게 손댄 이에게는 성가신 정도로 끝나지 않는다. 이 소금이 도움이 된다. 고인 물에 던지면 녹으면서 물이 은빛 정화의 액체로 바뀐다. 그 안에 들어가면 하루의 피로가 풀리며 한동안 뒤틀림에서 지켜 주고, 그러고 나면 액체는 다 쓰인다. 뒤틀림이 깊이 박혔을수록 지켜 주는 시간은 짧다. 소금은 약해서, 떨어뜨리면 어디에 있든 10초 안에 녹아 버린다."},
                {"bellows", "Arcane Bellows", "비전 풀무",
                 "Arcane bellows do what ordinary bellows do, except that nobody has to work them. They pump away on their own, one steady breath that never runs out. Set against an infernal furnace, facing in, they make it smelt faster, and the cleaner flame gives a better chance of the bonus nuggets it now and then throws out. Up to three can blow on it at once, one to a side.",
                 "비전 풀무는 보통 풀무가 하는 일을 하되, 누가 눌러 줄 필요가 없다. 혼자서 쉬지 않고 한결같이 바람을 보낸다. 지옥의 화로를 향하게 붙여 두면 굽는 속도가 빨라지고, 더 맑게 타는 불길 덕에 이따금 나오는 덤 조각이 나올 확률도 오른다. 한 번에 셋까지, 면마다 하나씩 불어 넣을 수 있다."},
                {"bone_bow", "Bone Bow", "뼈 활",
                 "Sticks and stones... A bow can be made of bone and string with entropy worked into its heart. It is drawn fully in half the time a bow takes, and looses by itself if held too long; the arrows it sends fly faster and hit harder, though never as a critical shot.",
                 "막대기와 돌멩이로... 뼈와 실로 활을 짜고 그 한가운데에 엔트로피를 불어넣을 수 있다. 활의 절반 시간이면 끝까지 당겨지고, 너무 오래 쥐고 있으면 저절로 쏜다. 쏘아 보낸 화살은 더 빠르게 날아 더 세게 맞힌다. 다만 치명타는 나지 않는다."},
                {"boots_traveller", "Boots of the Traveler", "여행자의 장화",
                 "They stop almost nothing. What they are worth is the walking: a step up a whole block without jumping, a push along the ground, a hold on the air that is not quite flying, and a fall that is forgotten as fast as it happens. Somebody who spends the day between a works and a mine will not take them off for a suit that stops arrows.",
                 "막아 주는 것은 거의 없다. 값어치는 걷는 데 있다. 뛰지 않고 한 칸을 오르고, 땅을 밀어 나아가고, 허공에서도 발이 듣고, 떨어지는 동안 떨어진 것이 잊힌다. 하루를 공방과 광산 사이에서 보내는 사람은 화살을 막아 주는 갑옷을 위해 이것을 벗지 않는다."},
                {"bottle_taint", "Bottled Taint", "병에 든 오염",
                 "Why would you want this? Cleaning taint is one thing, but spreading it? A phial of flux steeped in more flux and water concentrates the essence of taint into a bottle that need only be thrown. Where it breaks, everything living nearby is poisoned by the taint, and the ground about it goes over to tainted land with flux goo lying in it. Why you would want to do this is up to you.",
                 "이걸 왜 원하겠는가? 오염을 치우는 것과 퍼뜨리는 것은 다른 일이다. 플럭스 약병을 플럭스와 물에 더 우려내면 오염의 정수가 병 하나에 모이고, 던지기만 하면 된다. 깨진 자리 가까이의 산 것은 모두 오염에 중독되고, 그 주변 땅은 오염된 땅으로 바뀌며 플럭스 끈적이가 고인다. 왜 그러고 싶은지는 당신이 정할 일이다."},
                {"cap_silver", "Silver Caps", "은 캡",
                 "Silver loses nothing of the vis that passes through it, and of air, earth, fire and water it even spares a twentieth. Order and entropy it carries at full price. Fresh from the workbench the silver is dead to vis, and has to be woken in an infusion before a wand will take it.",
                 "은은 지나가는 비스를 조금도 잃지 않고, 공기·흙·불·물은 스무 분의 하나를 아껴 주기까지 한다. 질서와 엔트로피는 값을 다 받는다. 작업대에서 막 나온 은은 비스에 무디어서, 완드에 끼우려면 먼저 주입으로 깨워야 한다."},
                {"cap_copper", "Copper Caps", "구리 캡",
                 "Copper wastes vis as freely as iron does, a tenth of every working, except where the working is order or entropy. Those two it carries as cleanly as gold.",
                 "구리는 철만큼 비스를 흘려 일할 때마다 열에 하나를 잃는다. 다만 질서와 엔트로피만은 금처럼 깔끔하게 옮긴다."},
                {"cap_gold", "Gold Caps", "금 캡",
                 "Iron grips vis badly and lets a tenth of every working slip. Gold does not. It is softer and dearer and worth both, for the first cap that does not charge for the privilege.",
                 "철은 비스를 어설프게 붙들어 일할 때마다 열에 하나를 흘린다. 금은 그러지 않는다. 무르고 비싸지만 둘 다 값한다. 값을 더 받지 않는 첫 캡이다."},
                {"cap_thaumium", "Thaumium Caps", "타우미움 캡",
                 "Metal that has been taught what it is for. A tenth of every working comes back, which is the first time a cap has given anything rather than taken it.",
                 "무엇에 쓰이는지를 배운 금속. 일할 때마다 열에 하나가 되돌아온다. 캡이 가져가는 대신 내어준 것은 이번이 처음이다."},
                {"cap_void", "Void metal Wand Caps", "공허 금속 완드 캡",
                 "Caps drawn from void metal, charged on the altar. They give back a third of every working, and are the last caps a wand will ever want.",
                 "공허 금속으로 뽑아 제단에서 깨운 캡이다. 일할 때마다 셋에 하나를 돌려주며, 완드가 바랄 마지막 캡이다."},
                {"centrifuge", "Alchemical Centrifuge", "연금술 원심분리기",
                 "Compound essentia piped in from below is spun apart, and one of the two aspects it was made of, either one, is drawn off the top. Only one: the other half is lost in the spinning. It holds one point coming in and one going out, takes nothing while either is full, and refuses the six primals, which have nothing to come apart into. It never pushes; something above must draw on it, and the buffer that follows suits that best. A redstone signal stops it.",
                 "아래에서 관으로 들어온 합성 에센시아를 갈라질 때까지 돌리고, 그것을 이루던 두 상 가운데 하나를 위로 뽑아낸다. 어느 쪽이 나올지는 모른다. 하나만이다. 나머지 반은 도는 동안 사라진다. 들어오는 것 하나, 나가는 것 하나만 담고, 어느 쪽이든 차 있으면 받지 않는다. 더 쪼갤 것이 없는 여섯 원시는 받지 않는다. 스스로 밀어내지 않으니 위에서 무언가가 뽑아 가야 하며, 다음 쪽의 에센시아 완충기가 그 일에 알맞다. 레드스톤 신호가 멈춘다."},
                {"crimson", "The Crimson Cult", "진홍 교단",
                 "Most of the book is in a crabbed script you cannot read, but enough of it is plain to say what the cult is after. Nobody knows where they came from. They are working towards a rite they call Apertis Oculis, the Opening of the Eye. What opening it would do, the book does not say; you doubt very much that it is anything good. Knights in crimson plate and clerics in crimson robes come through rips in the air wherever the cult has a mind to be, and fight as one.",
                 "책 대부분은 읽을 수 없는 꼬부랑 글씨지만, 교단이 무엇을 노리는지 알 만큼은 읽힌다. 그들이 어디서 왔는지는 아무도 모른다. 그들은 '아페르티스 오쿨리스', 곧 눈 뜨기라 부르는 의식을 완성하려 한다. 무엇을 여는 의식인지 책은 말하지 않는다. 좋은 것일 리는 없을 것 같다. 진홍 판금의 기사와 진홍 로브의 사제가 교단이 마음먹은 곳마다 허공의 틈으로 건너와 한 몸처럼 싸운다."},
                {"crucible", "Crucible", "도가니",
                 "Strike an ordinary cauldron with a wand and it becomes a crucible, a tool no thaumaturge goes long without. It takes things apart into the essentia they are made of, and lets that essentia be put together again another way. Set it over steady heat, a fire, lava, a magma block, a lit campfire or a nitor, and fill it with water; a bellows beside it hurries the boil. Then whatever is thrown in comes apart into essentia, and what has none is spat back out.",
                 "평범한 가마솥을 완드로 치면 도가니가 된다. 이 기예에서 이만큼 자주 손이 가는 도구도 없다. 사물을 그것을 이루는 에센시아로 풀어 놓고, 그 에센시아를 다른 모양으로 다시 엮게 해 준다. 불, 용암, 마그마 블록, 불 붙은 모닥불, 니토르처럼 꺼지지 않는 열 위에 올리고 물을 채운다. 옆에 풀무를 두면 물이 더 빨리 끓는다. 물이 끓기 시작하면 던져 넣은 것은 무엇이든 풀어져 에센시아로 떠 있게 된다. 에센시아가 없는 것은 도로 튀어나온다."},
                {"distil_essentia", "Distillation", "증류",
                 "Sooner or later you will need many kinds of essentia close at hand, not only the primals a wand draws in. Burning a thing is a crude way to ask what it is made of, but an honest one, and the alchemical furnace asks it. It burns fuel like any furnace, but instead of smelting what is put in, it boils it down into a murky slurry of raw essentia, every aspect still mixed together.",
                 "언젠가는 완드가 길어 오는 원초 상만이 아니라 여러 가지 에센시아를 가까이 두어야 한다. 무엇으로 이루어졌는지 묻는 데에 태우는 것은 거칠지만 정직한 방법이고, 연금 화로가 바로 그렇게 묻는다. 여느 화로처럼 연료를 때지만, 넣은 것을 굽는 대신 끓여서 상이 모두 뒤섞인 탁한 날것의 에센시아 슬러리로 만든다."},
                {"eldritch_major", "Eldritch Revelation", "엘드리치의 계시",
                 "A veil has lifted. The stone rings are doors to the Outer Lands. The Crimson Cult would open them.\n<IMG>thaumicrekindled:textures/misc/eldritchajor1.png:0:0:255:255:.5</IMG>",
                 "장막이 걷혔다. 돌 고리는 바깥 땅으로 가는 문이고 제단이 그것을 닫아 둔다. 진홍 교단은 그 문을 열려 한다.\n<IMG>thaumicrekindled:textures/misc/eldritchajor1.png:0:0:255:255:.5</IMG>"},
                {"eldritch_minor", "Eldritch Epiphany", "엘드리치의 깨달음",
                 "Warp that does not pass has started to teach. In the moments when the world goes wrong you have glimpsed something under it -- a place outside, older than the aura and colder, that leans against this one. The void seed is a little of it: a seed sown in the crucible with darkness and the void worked into it, that grows something the world did not make.",
                 "사라지지 않는 뒤틀림이 무언가를 가르치기 시작했다. 세상이 어긋나는 순간마다 그 밑의 무언가를 언뜻 보았다. 오라보다 오래되고 차가운 바깥의 장소가 이쪽에 기대어 있다. 공허 씨앗은 그것의 한 조각이다. 도가니에 어둠과 공허를 함께 넣어 기른 씨앗은 이 세상이 만들지 않은 것을 키운다."},
                {"elemental_axe", "Axe of the Stream", "흐름의 도끼",
                 "A thaumium axe with water bound into it on the altar carries something of motion and flow. On most things it is only an axe. On a log it is something else. Strike any log in a trunk and the axe goes looking along the wood for the furthest log of the same kind still joined to it, and takes that one instead. However low you swing, the trunk comes down from the top, a log at a time, and the log you struck is the last to go.",
                 "제단에서 타우미움 도끼에 물을 묶으면 움직임과 흐름을 품은 도구가 된다. 대부분의 것에는 그냥 도끼다. 통나무에는 다르다. 줄기의 어느 통나무를 치든, 도끼는 나무를 따라 아직 이어져 있는 같은 종류의 통나무 가운데 가장 먼 것을 찾아가 그것을 대신 벤다. 아무리 낮게 휘둘러도 줄기는 꼭대기부터 하나씩 내려오고, 친 통나무는 맨 마지막에 넘어간다."},
                {"elemental_hoe", "Hoe of Growth", "성장의 괭이",
                 "A thaumium hoe with life bound into it on the altar. It tills three by three, and makes things grow where there is nothing to till. Crouch with it and it is only a hoe.",
                 "제단에서 타우미움 괭이에 생명을 묶은 것이다. 3×3으로 갈고, 갈 것이 없으면 자라게 한다. 웅크리고 쓰면 그냥 괭이다."},
                {"elemental_pick", "Pickaxe of the Core", "핵의 곡괭이",
                 "A thaumium pickaxe with fire bound into it on the altar, so that it glows with the heat of a forge. Ore broken with it now and then comes up as a native cluster instead, and a cluster smelts into twice the metal the ore would give; Fortune makes it likelier. Whatever it strikes is set alight.",
                 "제단에서 타우미움 곡괭이에 불을 묶어, 대장간의 열기로 달아오르게 한 것이다. 이것으로 캔 광석은 이따금 천연 군집으로 나오며, 군집은 녹이면 광석보다 두 배의 금속을 낸다. 행운이 붙어 있으면 더 자주 그렇다. 친 것에는 불이 붙는다."},
                {"elemental_shovel", "Shovel of the Earthmover", "흙꾼의 삽",
                 "Earth bound into a thaumium shovel on the altar makes a digging tool without equal. On dirt, sand, gravel and the like it takes out three by three at a stroke. Used against the face of a block, it lays down three by three of that same block, taking them out of your bag for as long as they last. Both the digging and the laying follow the face you struck.",
                 "제단에서 타우미움 삽에 흙을 묶으면 견줄 데 없는 파는 도구가 된다. 흙, 모래, 자갈 같은 것은 한 번에 3×3으로 파낸다. 블록의 면에 대고 쓰면 그와 같은 블록을 가방에서 꺼내 3×3으로 깔고, 가진 것이 떨어질 때까지 그렇게 한다. 파는 것도 까는 것도 친 면을 따른다."},
                {"elemental_sword", "Sword of the Zephyr", "미풍의 검",
                 "A thaumium sword with air bound into it on the altar. It carries a blow on to what is standing about, and held up it raises a whirlwind that lifts its bearer and throws back anything that comes close.",
                 "제단에서 타우미움 검에 공기를 묶은 것이다. 맞은 것 옆에 선 것까지 베고, 들고 있으면 회오리를 일으켜 든 사람을 띄우고 다가오는 것을 밀쳐 낸다."},
                {"ench_fabric", "Enchanted Fabric", "마법 천",
                 "Wool and string are worked together at the bench with a little of all six primals, and what comes off is cloth that holds a working the way a wand holds vis. From it you can cut a robe, leggings and boots. They turn a blow about as well as leather does, which is to say not very well, but they outlast leather many times over and wear longer even than iron. What sets them apart is how readily they take an enchantment. Few armours, however costly, take one better.",
                 "양털과 실을 작업대에서 여섯 원초 상을 조금씩 먹여 가며 함께 짠다. 나오는 것은 완드가 비스를 머금듯 걸린 것을 머금는 천이다. 이 천으로 로브와 로브 바지, 로브 신을 짓는다. 막는 힘은 가죽과 비슷한데, 곧 그리 대단하지 않다는 뜻이다. 그래도 가죽보다 몇 곱절 오래 가고 철보다도 오래 간다. 남다른 점은 마법 부여를 얼마나 잘 받느냐다. 값비싼 갑옷이라도 이보다 잘 받는 것은 드물다."},
                {"enchant", "Enchantments", "마법부여",
                 "The craft has enchantments of its own, found at the enchanting table and in enchanted books. Haste goes on footwear of any kind and makes its wearer quicker on the ground; the higher its level, the quicker. On a thaumostatic harness it makes flying quicker instead. Repair slowly undoes wear, paying for it with vis taken from an amulet of vis or a wand you carry; what it costs depends on what the item is made of.",
                 "이 기예에는 제 나름의 마법부여가 있다. 마법부여대와 마법부여된 책에서 얻는다. 서두름은 어떤 신발에든 붙일 수 있고, 신은 사람을 땅에서 더 빠르게 한다. 단계가 높을수록 빠르다. 타우모스태틱 하네스에 붙이면 대신 나는 속도가 빨라진다. 수리는 닳은 것을 천천히 되돌리고, 그 값은 비스 부적이나 지닌 완드의 비스로 치른다. 얼마가 드는지는 그 물건이 무엇으로 만들어졌는지에 달렸다."},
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
                 "Shimmerleaf is overshadowed by the silverwood it grows beside, but it has a purifying nature of its own that lies dormant. You have found how to wake it in a crucible, and what wakes is an ethereal bloom. Planted, it slowly but surely puts land corrupted by magic back the way it was, and that includes taint. It cannot fight taint directly, but few tainted growths survive long once the land around them is no longer their own.",
                 "반짝잎은 곁에 자라는 은빛나무에 가려지지만, 잠들어 있는 정화의 성질을 지녔다. 도가니에서 그것을 깨우는 법을 알아냈고, 깨어난 것이 에테르 꽃이다. 심어 두면 마법으로 더럽혀진 땅을 느리지만 확실하게 원래대로 되돌리며, 오염도 마찬가지다. 오염을 직접 물리치지는 못하지만, 오염된 생장물은 둘레의 땅이 더 이상 제 것이 아니게 되면 오래 버티지 못한다."},
                {"vis_power", "Harnessing Vis", "비스의 이용",
                 "Without nodes there would be no thaumaturgy at all, yet a node is a poor thing to build on. It holds little, it empties quickly, and once empty it takes a long while to gather vis again from wherever its vis comes from. Think of a node as a pinhole in a wall with something vast pressing on the far side. Only a trickle gets through, and what a wand draws is just what has pooled around the hole. Widen the hole and the trickle becomes a flood.",
                 "노드가 없었다면 마법학은 시작도 못 했을 것이다. 그러나 노드는 기대어 일하기에는 변변찮다. 담는 양이 적고, 금세 바닥나며, 한번 바닥나면 제 비스가 오는 곳에서 다시 모으기까지 한참 걸린다. 노드를 벽에 난 바늘구멍으로 생각해 보라. 벽 너머에서 거대한 무언가가 밀고 있는데 새어 드는 것은 한 줄기뿐이고, 완드가 끌어 쓰는 비스는 그 구멍 둘레에 고인 것에 지나지 않는다. 구멍을 넓히면 한 줄기가 홍수가 된다."},
                {"vis_charge_relay", "Vis Charging Relay", "비스 충전 중계기",
                 "A relay made to sit on an arcane worktable. It draws from the vis net like any other relay and pours what it gets into the wand lying in the workbench, a little of each primal at a time. Slower than a pedestal or your own hand, but it never needs minding.",
                 "아케인 작업대 위에 얹도록 만든 중계기. 다른 중계기처럼 비스 그물에서 끌어와, 작업대에 놓인 완드에 원초 상마다 조금씩 채워 넣는다. 받침대나 손으로 채우는 것보다 느리지만 지켜볼 필요가 없다."},
                {"focal_manipulation", "Focal Manipulator", "포커스 조작기",
                 "A focus can do remarkable things, but only one thing each, and always in the same way. The focal manipulator changes that. Set a focus on it and choose an improvement to work into it. The price is paid first in experience levels, eight a rank, then in vis drawn from vis relays a little every few ticks, so it takes a while. Take the focus off part-way and the work is lost. A focus will take five improvements, one to a rank,",
                 "포커스는 놀라운 일을 해내지만 저마다 한 가지뿐이고, 늘 같은 방식으로만 한다. 포커스 조작기는 그것을 바꾼다. 포커스를 올려놓고 개량을 하나 고르면 그것이 포커스에 새겨진다. 값은 먼저 경험치 레벨로, 등급마다 여덟씩 치르고, 그 뒤로 비스 중계기에서 몇 틱마다 조금씩 비스를 받아 채운다. 그래서 시간이 걸린다. 도중에 포커스를 들어내면 하던 일은 사라진다. 포커스 하나에는 등급마다 하나씩 다섯 가지 개량이 들어가며,"},
                {"focus_warding", "Wand Focus: Warding", "완드 포커스: 수호",
                 "Use this focus on a solid block and a ward settles over it. The block looks and behaves as it did, but no tool, creature or explosion can break or move it any more. Each block warded costs a little vis. Only the one who laid a ward can lift it: use the focus on a warded block and it, and the warded blocks joined to it, go back to how they were. Blocks that hold anything inside them cannot be warded.",
                 "이 포커스를 단단한 블록에 쓰면 그 위에 수호가 내려앉는다. 블록은 보기에도 쓰기에도 그대로지만, 이제 어떤 도구도 생물도 폭발도 그것을 부수거나 옮기지 못한다. 블록 하나마다 비스가 조금씩 든다. 수호는 건 사람만 거둘 수 있다. 수호된 블록에 포커스를 쓰면 그 블록과 이어진 수호된 블록들이 본래대로 돌아간다. 안에 무언가를 담는 블록에는 수호를 걸 수 없다."},
                {"focus_excavation", "Wand Focus: Excavation", "완드 포커스: 굴착",
                 "Point it at earth or stone and it is dug away. Tougher stuff, and anything that is not of the earth, takes a great deal longer.",
                 "흙이나 돌을 가리키면 파여 나간다. 단단한 것이나 흙의 것이 아닌 것은 훨씬 오래 걸린다."},
                {"focus_fire", "Wand Foci", "완드 포커스",
                 "Careful experiment has shown you how to give even the plainest wand more to do. Vis shards laid round a heart of quartz and steeped in magic align themselves into a matrix: a focus. Vis of the right kinds, passed through it in the right amounts, comes out no longer raw but shaped and held in check, bent to one particular task. Fitted to a wand, a focus is what the wand does when it is used.",
                 "꼼꼼한 실험 끝에 가장 수수한 완드에게도 할 일을 더 주는 법을 알아냈다. 석영 심을 둘러 비스 조각을 놓고 마법에 담그면, 조각들이 정렬되어 하나의 틀, 곧 포커스가 된다. 알맞은 종류의 비스를 알맞은 양만큼 그 틀에 흘려보내면, 날것이던 기운이 다듬어지고 다잡혀 한 가지 일에 맞춰 나온다. 완드에 끼우면 그 포커스가 완드를 쓸 때 하는 일이 된다."},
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
                 "Is it a bird? You have unlocked the secret of flight: a harness that holds you up against gravity. Oddly, the only vis it ever takes goes into its making. What it burns in the air is energy. Use it in your hand to open it and set in a jar holding energy; every point in the jar keeps you aloft for eighteen seconds. Press H while wearing it to switch it on and off. Switched on, you fly much as you would in creative, only slower.",
                 "새인가? 비행의 비밀을 풀었다. 중력을 거슬러 몸을 붙들어 주는 하네스다. 이상하게도 비스는 만들 때 들어가는 것이 전부다. 날 때 태우는 것은 에너지다. 손에 들고 사용해 열고 에너지가 든 단지를 넣으면, 단지의 한 점마다 18초를 떠 있는다. 입은 채 H를 누르면 켜고 끈다. 켜면 크리에이티브처럼 날 수 있지만 그보다 느리다."},
                {"hungry_chest", "Hungry Chest", "굶주린 상자",
                 "A chest in every way, except that whatever comes to rest on its lid it eats: whole stacks where there is room, part of one where there is only room for part. What will not fit stays where it fell. It never pairs into a double chest.",
                 "어느 모로 보나 상자인데, 뚜껑 위에 떨어져 멎은 것을 먹는다. 자리가 있으면 통째로, 일부만 들어가면 일부만 먹는다. 안 들어가는 것은 떨어진 자리에 남는다. 큰 상자로 이어지지 않는다."},
                {"infernal_furnace", "Infernal Furnace", "지옥의 화로",
                 "Raw fire, harnessed within a furnace of obsidian and nether brick around a heart of lava, makes a furnace that needs no fuel at all, and that works so cleanly that ores now and then come out with a nugget besides. Left to itself, though, it is slow. Fire vis brought to it through a vis relay makes it much quicker, and bellows blowing into it from two blocks out quicken it further and bring out the extra nuggets more often.",
                 "흑요석과 네더 벽돌로 용암의 심장을 감싼 화로 안에 날것의 불을 붙들어 두면, 연료가 전혀 필요 없는 화로가 된다. 어찌나 깔끔하게 일하는지 광석은 이따금 덩어리를 하나 더 내놓는다. 다만 혼자 두면 느리다. 비스 중계기로 불 비스를 끌어다 주면 훨씬 빨라지고, 두 칸 밖에서 안으로 부는 풀무가 있으면 더 빨라지며 덤으로 나오는 덩어리도 더 잦아진다."},
                {"infusion", "Infusion", "주입",
                 "Arcane crafting and alchemy go a long way, but not all the way. Infusion takes a single object and works into it both raw essentia and something of the nature of other objects: bind air and a feather into a stone, say, and the stone comes out light. In practice nothing in thaumaturgy is that easy. Before you begin you will need a runic matrix, a number of arcane pedestals and a good store of essentia.",
                 "비전 제작과 연금술로도 멀리 갈 수 있지만 끝까지 가지는 못한다. 그 너머에서 만들 만한 것에는 다른 기술이 필요하다. 주입은 물건 하나에 날것의 에센시아와 다른 물건들의 성질을 함께 불어넣는다. 이를테면 돌에 공기와 깃털을 묶으면 가벼운 돌이 나온다. 실제로 마법학에서 그렇게 쉬운 일은 없다. 시작하기 전에 룬 결계와 비전 받침대 여럿, 그리고 넉넉한 에센시아가 있어야 한다."},
                {"infusion_enchantment", "Infusion Enchantment", "주입 마법부여",
                 "Enchanters have long worked by pouring something of their own life into a tool, and the method has two faults: it costs dearly, and what comes out is anyone's guess. An enchanting table works blind. The altar does neither. Set the tool on the middle pedestal beneath the runic matrix, lay out the components and the essentia that the enchantment you want calls for, and the tool comes back with one more level of exactly that.",
                 "마법을 부여하는 이들은 오래도록 제 생기를 도구에 부어 넣는 식으로 일해 왔고, 그 방법에는 흠이 둘 있다. 값이 비싸고, 무엇이 나올지 아무도 모른다. 마법 부여대는 눈을 가린 채 일한다. 제단은 둘 다 하지 않는다. 도구를 룬 결계 아래 가운데 받침대에 두고, 원하는 마법이 요구하는 재료와 에센시아를 갖추면, 도구는 청한 그것이 정확히 한 단계 더 붙어서 돌아온다."},
                {"jar_brain", "Brain in a Jar", "단지 속 두뇌",
                 "A zombie's brain, woken and sealed in a warded jar. It keeps some of its hunger, and though it cannot eat brains any more it enjoys the thoughts and experience of whatever dies nearby, drawing them in from six blocks off, up to two thousand. A good shake makes it give some back. When it is full it lets off wisps. It counts as two bookshelves to an enchanting table.",
                 "깨워서 봉인된 단지에 담은 좀비의 두뇌다. 굶주림을 얼마간 간직하고 있어서, 이제 뇌를 먹을 수는 없지만 가까이에서 죽은 것들의 생각과 경험은 즐겨 먹는다. 여섯 칸 밖에서부터 끌어당겨 이천까지 담는다. 세게 흔들면 얼마를 돌려준다. 가득 차면 위로 빛줄기를 피운다. 마법 부여대에는 책장 두 개로 친다."},
                {"jar_label", "Jars and Labels", "단지와 라벨",
                 "Essentia will not sit in the open, so it is kept in warded jars. A jar stands in the world like any block and keeps what is put into it for as long as you please, up to sixty-four points of a single aspect, refusing any other. Its wards make filling and emptying it easy. Hold a jar against an alembic to scoop the alembic out, or pour in and draw off with a phial, eight points at a time.",
                 "에센시아는 열린 데에 머물지 않으니 봉인된 단지에 담아 둔다. 단지는 여느 블록처럼 세상에 놓이고, 한 가지 상을 예순넷까지 얼마든지 오래 담아 두며 다른 것은 받지 않는다. 걸린 봉인 덕분에 채우고 비우기도 쉽다. 단지를 증류기에 대면 안의 것을 떠 오고, 유리병으로는 여덟 점씩 붓거나 덜어 낸다."},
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
                 "An arcane lamp worked on with gold and bone meal. It burns herba, piped in through the face it hangs from, and every point is a hundred nudges to whatever is still growing within six blocks -- each nudge one more turn of growing, taken or not as the plant would take it anyway. It dims when it runs out.",
                 "비전 램프에 금과 뼛가루를 먹인 것이다. 매달린 면으로 관을 대어 식물 에센시아를 태우고, 한 점마다 여섯 칸 안에서 아직 자라는 것에 백 번 손을 댄다. 한 번 손댈 때마다 한 번 더 자랄 기회가 생기고, 자라고 말고는 원래 그 식물이 하던 대로다. 다 떨어지면 어두워진다."},
                {"levitator", "Arcane Levitator", "비전 부양기",
                 "Not flight, but the next best thing. A levitator lifts whatever is over it, things dropped, animals or you, up to ten blocks, or as far as the first solid block. Stack more levitators beneath it and each adds another ten blocks to the one on top. Crouch over one to be let down slowly instead. A redstone signal at the levitator, or at the block over it, stops it, and a stopped levitator adds nothing to the stack. It takes a few seconds to notice that the space over it has changed.",
                 "나는 것은 아니지만 그 다음쯤은 된다. 부양기는 위에 있는 것 — 떨어진 물건, 동물, 당신 — 을 열 칸까지, 아니면 처음 막히는 블록까지 들어 올린다. 아래에 부양기를 더 쌓으면 하나마다 맨 위 부양기의 범위가 열 칸씩 늘어난다. 그 위에서 웅크리면 대신 천천히 내려온다. 부양기나 그 바로 위 칸에 레드스톤 신호가 들어오면 멈추고, 멈춘 부양기는 쌓아도 범위를 보태지 않는다. 위쪽 공간이 바뀐 것을 알아채는 데는 몇 초가 걸린다."},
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
                 "A pair of mirrors can now be enchanted into doorways onto the gap between worlds. Whatever is thrown or piped into one mirror crosses that gap and comes out of the other, even when the two hang in different dimensions. Living things are another matter. Nothing alive will pass. To make a pair, first put one mirror up where you want it. Then take a second mirror in hand and use it on the first.",
                 "이제 거울 한 쌍에 마법을 걸어 세계와 세계 사이의 틈으로 난 문으로 만들 수 있다. 한쪽 거울에 던지거나 관으로 넣은 것은 그 틈을 건너 다른 쪽 거울로 나온다. 두 거울이 서로 다른 차원에 걸려 있어도 마찬가지다. 살아 있는 것은 사정이 다르다. 살아 있는 것은 아무것도 건너가지 못한다. 짝을 지으려면 먼저 거울 하나를 원하는 곳에 건다. 그런 다음 둘째 거울을 손에 들고 첫째 거울에 쓴다."},
                {"mirror_essentia", "Essentia Mirrors", "에센시아 거울",
                 "Magic mirrors carry items across great distances, and you have found a way to do the same for essentia. An essentia mirror is paired with its partner much as a magic mirror is, but it has its limits. Essentia cannot be piped into one. Instead the mirror stands in for whatever essentia is held within eight blocks in front of its partner.",
                 "마법 거울은 물건을 먼 곳까지 실어 나르는데, 에센시아도 그렇게 옮길 길을 찾아냈다. 에센시아 거울은 마법 거울처럼 짝 거울과 이어지지만 한계가 있다. 에센시아는 거울로 관을 통해 넣을 수 없다. 대신 이 거울은 짝 거울 앞 여덟 칸 안에 담긴 에센시아를 대신해 준다."},
                {"mirror_hand", "Magical Hand Mirror", "마법 손거울",
                 "A mirror on a handle. Held against a magic mirror it remembers it, even one already paired; opened anywhere, whatever is put in it comes out of that mirror. It only sends, never receives.",
                 "손잡이 달린 거울이다. 마법 거울에 대면 그것을 기억한다. 이미 짝이 있는 거울이어도 된다. 어디서든 열어서 넣은 것은 그 거울로 나온다. 보내기만 하고 받지는 않는다."},
                {"nitor", "Nitor", "니토르",
                 "Light with nothing burning under it. It never goes out and never wants feeding, which is worth the glowstone it costs, and it hangs wherever it is put -- floor, wall, ceiling, open air. A flame that needed something to stand on would be a torch. A dye put to one changes its colour and nothing else; there are sixteen and none is the original.",
                 "밑에서 타는 것이 없는 불빛이다. 꺼지지 않고 먹일 것도 없으니 발광석 값을 한다. 바닥이든 벽이든 천장이든 허공이든 놓은 자리에 그대로 걸린다. 받칠 것이 있어야 하는 불꽃은 횃불이다. 염료를 대면 색만 바뀐다. 열여섯 가지가 있고 그중 원래 것은 없다."},
                {"node_jar", "Node in a Jar", "병 속의 노드",
                 "Warded jars have held every sort of thing, mundane and otherwise, and they can hold a node as well. Build a large one around it: a three by three box of glass with the node in the middle and a lid of wooden slabs on top. Then strike the glass with a wand. The box shrinks round the node into a jar you can pick up and carry. The catch is rough, though, and more often than not it leaves the node weaker than it was.",
                 "봉인된 단지는 평범한 것이든 아니든 온갖 것을 담아 왔고, 노드도 담을 수 있다. 노드 둘레에 큰 병을 짓는다. 유리로 3×3 상자를 쌓아 노드를 한가운데 두고, 위에 나무 반 블록으로 뚜껑을 덮는다. 그런 다음 완드로 유리를 친다. 상자는 노드를 감싼 채 들고 다닐 만한 병으로 줄어든다. 다만 붙잡는 일이 거칠어서, 대개 노드가 전보다 약해진다."},
                {"node_preserve", "Node Preserver", "노드 보존",
                 "You can now hold back as you draw, so a node is always left with at least one vis of every aspect it holds and can grow back. Crouch to take everything anyway. A plain wooden rod or iron caps are too crude for this restraint.",
                 "끌어올 때 손을 늦출 수 있게 되어, 노드에 든 모든 상마다 적어도 비스 하나씩은 남겨 다시 자라게 한다. 그래도 전부 가져가려면 웅크리면 된다. 평범한 나무 막대나 쇠 마개로는 이만큼 조절할 수 없다."},
                {"node_stabilizer_adv", "Advanced Node Stabilizer", "고급 노드 안정기",
                 "An advanced stabilizer does all a lesser one does, with two differences. The node over it still cannot be drained by lesser nodes nearby, but it may now drain them in turn. And it is likelier to mend a node that is unstable or fading. The price is paid by the node it holds: not so much that the node loses vis, but even the brightest node will barely recharge at all while it sits there.",
                 "고급 안정기는 일반 안정기가 하는 일을 다 하되 두 가지가 다르다. 위의 노드는 여전히 둘레의 약한 노드에게 비스를 빼앗기지 않지만, 이제는 거꾸로 그 노드들에게서 빼앗아 올 수 있다. 또 불안정하거나 사그라지는 노드를 고쳐 놓을 가능성도 더 높다. 그 값은 붙들린 노드가 치른다. 비스가 빠져나갈 만큼은 아니지만, 아무리 밝은 노드라도 여기 앉아 있는 동안에는 거의 다시 차오르지 않는다."},
                {"node_stabilizer", "Node Stabilizer", "노드 안정기",
                 "Four pistons and a lock, set directly beneath a node, which they do much good. A held node no longer drains vis from its neighbours, nor can they drain it. An unstable node stops shedding its vis, and has a tiny chance of settling for good. A fading node has a slimmer chance of becoming merely pale.\nThe stabilizer draws its power from the node itself: too little to lessen what the node holds, but a held node refills at half its usual pace.",
                 "노드 바로 밑에 두도록 만든 피스톤 넷과 잠금쇠로, 노드에 여러 모로 이롭다. 이것에 붙들린 노드는 더 이상 이웃 노드에서 비스를 빨아들이지 않고, 이웃에게 빨리지도 않는다. 불안정한 노드는 비스를 흘리지 않게 되며, 아주 드물게 아예 가라앉기도 한다. 사그라드는 노드는 그보다도 더 드물게 흐린 노드로 되살아난다.\n안정기는 힘을 노드 자신에게서 얻는다. 노드가 담은 것을 줄일 만큼은 아니지만, 붙들린 노드는 평소의 절반 빠르기로만 다시 찬다."},
                {"node_tapper1", "Advanced Node Tapping", "고급 노드 끌어쓰기",
                 "Holding a wand to a node and drawing its vis out used to be a slow business. You have found a better grip on it: each pull now takes twice as much.",
                 "노드에 완드를 대고 비스를 뽑아내는 일은 예전에는 더뎠다. 더 나은 요령을 찾아서, 이제 한 번 끌어올 때마다 두 배를 가져온다."},
                {"node_tapper2", "Master Node Tapping", "노드 끌어쓰기 숙달",
                 "Further practice with nodes. Each pull from a node now takes three times what it once did.",
                 "노드를 다루는 솜씨를 더 다듬었다. 이제 노드에서 한 번 끌어올 때 예전의 세 배를 가져온다."},
                {"nodes", "Auras and Nodes", "오라와 노드",
                 "The aura is a field of magic laid over the whole world. Nobody knows for certain where it comes from: some say the gathered life of living things, others something seeping in from elsewhere. Plainly, though, it gathers most thickly in knots of power called aura nodes. Every node holds a store of aspects, which slowly fills again when drawn down. Most nodes hold primal aspects; now and then one holds a compound among them.",
                 "오라는 온 세상에 깔린 마법의 장이다. 그것이 어디서 오는지는 아무도 확실히 말하지 못한다. 살아 있는 것들의 생명이 모인 것이라는 이도 있고, 다른 곳에서 스며드는 무언가라는 이도 있다. 분명한 것은 오라 노드라 불리는 힘의 매듭에 가장 짙게 모인다는 점이다. 노드마다 상을 담고 있으며, 끌어 쓰면 천천히 다시 찬다. 노드는 대개 원초 상을 담지만, 이따금 합성 상이 섞인 것도 있다."},
                {"oculus", "Opening the Eye", "눈 뜨기",
                 "The answer was in front of the cult all along, and you cannot think how they missed it. The rite is worked at one of the stone rings where you first came upon them. Set four eldritch eyes into the marked altar at its heart, one to each side, and leave the sinister node that hangs over the altar as it is; without it there is nothing to open. Then touch the altar with a wand holding at least a hundred of every primal. The rite takes that much of each.",
                 "답은 줄곧 교단의 눈앞에 있었는데, 그들이 어째서 놓쳤는지 알 수 없다. 의식은 그들을 처음 만났던 돌 고리 가운데 한 곳에서 치른다. 고리 한가운데 표시된 제단에 엘드리치의 눈 넷을 한 면에 하나씩 끼우고, 제단 위에 걸린 불길한 노드는 그대로 둔다. 그것이 없으면 열 것도 없다. 그런 다음 원초 상마다 적어도 백씩 담은 완드를 제단에 댄다. 의식은 상마다 그만큼을 가져간다."},
                {"ore", "Ores", "광석",
                 "Infused Stone\n<IMG>thaumicrekindled:textures/misc/research4.png:0:0:128:128:.6</IMG>\nWhere the aura runs thick, some of its primal energy sinks into the rock and sets as crystal. This infused stone lies underground like any ore, and breaks into shards.",
                 "주입석\n<IMG>thaumicrekindled:textures/misc/research4.png:0:0:128:128:.6</IMG>\n오라가 짙은 곳에서는 원초의 기운 일부가 바위에 스며들어 결정으로 굳는다. 이 주입석은 다른 광석처럼 땅속에 묻혀 있고, 깨면 조각이 떨어져 나온다."},
                {"outer_rev", "Revelations of the Outer Lands", "바깥 땅의 계시",
                 "Your suspicions are confirmed: this is not the home of the beings you have taken to calling the Eldritch. The place is something else entirely, and you doubt it belongs to reality as you understand it. It is as much a thing of the mind as of stone, and you cannot say whose mind could hold it. Of what is carved on its walls you have made out only a little.",
                 "의심이 맞았다. 이곳은 엘드리치라고 불러 온 존재들의 고향이 아니다. 전혀 다른 무언가이며, 알고 있는 현실에 속한 곳인지도 의심스럽다. 돌로 된 곳인 만큼이나 생각으로 된 곳이기도 한데, 그것을 담을 수 있는 생각이 누구의 것인지는 알 수 없다. 벽에 새겨진 것 가운데 읽어 낸 것은 아직 얼마 되지 않는다."},
                {"pave_travel", "Paving Stone of Travel", "여행의 포석",
                 "Arcane brick whose magical structure you have altered to put a new bounce in the step of anything walking across it. Whatever crosses it is quicker and more agile for a couple of seconds after.",
                 "비전 벽돌의 마법 구조를 바꿔, 그 위를 걷는 것의 발걸음에 새로운 탄력을 불어넣은 포석이다. 그 위를 지나간 것은 몇 초 동안 더 빠르고 날렵해진다."},
                {"pave_ward", "Paving Stone of Warding", "수호의 포석",
                 "Arcane brick can be worked into a ward most creatures will not cross. A paving stone of warding raises an unseen wall over itself, two blocks high, and anything jumping or flying over is pushed back. It is not perfectly sure, and other players pass through as if it were not there, but it keeps most common threats at bay. The stones must lie in an unbroken line between what you would keep safe and the world outside. A redstone signal switches a stone off.",
                 "비전 벽돌을 결계로 만들면 대부분의 생물이 넘지 못한다. 수호의 포석은 자기 위로 두 칸 높이의 보이지 않는 벽을 세우고, 뛰어넘거나 날아 넘으려는 것은 밀려난다. 완벽하지는 않고, 다른 플레이어는 아무것도 없는 듯 지나가지만, 흔한 위협은 대부분 막는다. 쓸모가 있으려면 지키려는 곳과 바깥 사이에 끊김 없이 한 줄로 깔아야 한다. 레드스톤 신호를 받으면 꺼진다."},
                {"pech", "The Pech", "페치",
                 "Small hooded folk found where magic lies thickest, in the magical forests. Their size is deceiving: they hit hard. A pech left in peace keeps well away from people, but strike one and every pech nearby joins in, hunting the attacker down until their temper cools. Pechs are greedy beyond measure, and pick up whatever catches their eye and keep it.",
                 "마법이 가장 짙게 깔린 곳, 마법의 숲에 사는 작은 두건 쓴 무리다. 몸집이 작다고 얕보면 안 된다. 때리는 힘이 세다. 가만히 두면 사람을 멀리 피하지만, 하나를 치면 근처의 페치가 모두 달려들어 화가 가라앉을 때까지 공격한 자를 쫓는다. 페치는 끝도 없이 탐욕스러워서, 눈에 띄는 것은 무엇이든 주워 간직한다."},
                {"phial", "Glass Phial", "유리 약병",
                 "A small stoppered phial. Held against a jar it takes a little essentia out, or puts it back in.",
                 "마개를 단 작은 약병이다. 단지에 대면 에센시아를 조금 덜어 내거나 다시 부어 넣는다."},
                {"plants", "Plants and Trees", "풀과 나무",
                 "<IMG>thaumicrekindled:textures/misc/research4.png:128:128:128:128:.6</IMG>\nGreatwood grows broader and older than any other tree, scattered across the open country. Its wood soaks up magic and keeps it, which is why so many devices of the craft begin as greatwood planks.",
                 "<IMG>thaumicrekindled:textures/misc/research4.png:128:128:128:128:.6</IMG>\n거대나무는 어떤 나무보다 굵고 오래 자라며 들판 여기저기에 서 있다. 이 나무는 마법을 빨아들여 머금으니, 이 기예의 장치 가운데 거대나무 판자에서 시작하는 것이 많다."},
                {"adv_alchemy_furnace", "Advanced Alchemical Furnace", "고급 연금술 화로",
                 "The alchemical furnace is slow and eats fuel, and neither would matter much if only it could take in more; but its slurry is unstable, and too much of it in one place turns dangerous. The primordial pearl points a way round that. Alchemical constructs braced with void metal and steeped in a pearl's strange energy can hold far more slurry and work it far faster, and from these advanced constructs a far better furnace can be built.",
                 "연금 화로는 느리고 연료를 먹는다. 더 많이 받을 수만 있다면 둘 다 별일 아니겠지만, 슬러리가 불안정해서 한곳에 너무 많이 모이면 위험해진다. 태고의 진주가 그것을 비켜 갈 길을 보여 준다. 공허 금속으로 보강하고 진주의 기묘한 기운에 담근 연금술 구조체는 훨씬 많은 슬러리를 훨씬 빨리 다루고, 이 고급 구조체로 훨씬 나은 화로를 지을 수 있다."},
                {"essentia_reservoir", "Advanced Essentia Storage", "고급 에센시아 저장",
                 "Most essentia is restless stuff that must be stored with care, which is why jars are warded. Jars are fine until there are too many of them. Void metal offers something better. The essentia reservoir holds up to 256 points of essentia, and unlike a jar it does not care how many aspects are mixed inside: chambers of the metal shift and reshape themselves within it, keeping every kind apart from the rest.",
                 "에센시아는 대개 들뜬 것이라 조심해서 담아 두어야 하고, 단지에 봉인을 거는 것도 그래서다. 단지는 좋지만 너무 많아지면 곤란하다. 공허 금속이 더 나은 길을 준다. 에센시아 저장고는 에센시아를 256점까지 담으며, 단지와 달리 안에 몇 가지 상이 섞이든 상관하지 않는다. 안에서 그 금속으로 된 칸들이 스스로 모양을 바꿔 가며 저마다를 따로 떼어 두기 때문이다."},
                {"prim_node", "Primordial Node Manipulation", "태고의 노드 다루기",
                 "A reckless idea: press a primordial pearl into an aura node and see what the two raw sources make of each other. The pearl is spent, the node is shaken out of shape, and the blast that follows tears up the ground and leaves flux everywhere. Afterwards the node may hold more of each primal than before, may lose some of its compound aspects, and may even come out brighter. Anyone can try it; having studied it, you push the odds a little your way and the blast is a little smaller.",
                 "무모한 생각이다. 태고의 진주를 오라 노드에 밀어 넣어 두 날것의 근원이 서로를 어떻게 바꾸는지 본다. 진주는 사라지고 노드는 모양이 흔들리며, 뒤따르는 폭발이 땅을 헤집고 사방에 플럭스를 남긴다. 그 뒤 노드는 원초 상을 전보다 더 품게 될 수도, 복합 상 일부를 잃을 수도, 더 밝아질 수도 있다. 누구나 해 볼 수 있지만, 이것을 연구해 두면 운이 조금 더 내 편으로 기울고 폭발도 조금 작아진다."},
                {"prim_pearl", "Primordial Pearl", "태고의 진주",
                 "For once you hold a puzzle you doubt you can solve. The pearl is pure primal essence, yet it behaves like none of the primals you know from everyday work. You have a theory or two. Perhaps it is what remains of the first matter of the world, magic as it was in the beginning, before it mingled and merged into the compounds.",
                 "이번만은 풀 수 없을 것 같은 수수께끼를 손에 쥐었다. 이 진주는 순수한 원시 기운이지만, 늘 다루던 원시와는 전혀 다르게 군다. 짐작 가는 것이 한둘 있다. 세상이 처음 생길 때의 물질이 남은 것일지도 모른다. 섞이고 엉겨 합성 상이 되기 전, 처음 그대로의 마법 말이다."},
                {"primal_arrow", "Primal Arrows", "원시 화살",
                 "Each of these arrows is bound with one of the primal energies, and each one strikes in its own way. An air arrow crackles as it flies; it hurts as much as a plain arrow, but the hurt is magic and goes straight past any armour. A fire arrow does its harm as fire, and sets whatever it hits alight.",
                 "이 화살들은 하나하나에 원초의 기운을 하나씩 묶은 것으로, 저마다 다른 식으로 맞힌다. 공기 화살은 날아가며 지직거린다. 보통 화살만큼 다치게 하지만 그 상처가 마법이라 어떤 갑옷도 그냥 지나친다. 불 화살은 불로 다치게 하고, 맞은 것에 불을 붙인다."},
                {"primal_crusher", "Primal Crusher", "원시 분쇄기",
                 "Infusion binds the nature of other things into one object, and there is a limit to how much one object will hold. The primordial pearl seems to push that limit back. On a whim you tried binding wholly different tools into one around it, and it worked. Both elemental diggers and both of their void-metal counterparts, beaten together round something that should not be able to hold all four, become the Primal Crusher.",
                 "주입은 다른 것들의 성질을 물건 하나에 묶는데, 물건 하나가 품을 수 있는 데에는 한계가 있다. 원시 진주는 그 한계를 뒤로 밀어내는 듯하다. 문득 생각이 나서 그것을 둘레로 전혀 다른 도구들을 하나로 묶어 보았더니, 정말로 되었다. 원소 굴착 도구 둘과 그 공허 금속 짝 둘을, 넷을 다 품을 수 없어야 마땅한 것 둘레에 두들겨 합치면 원시 분쇄기가 된다."},
                {"pure_copper", "Copper Purification", "구리 정제",
                 "Copper ore can be purified into native clusters the same way iron can.",
                 "구리 광석도 철과 같은 방법으로 정제해 자연 덩어리로 만들 수 있다."},
                {"pure_tin", "Tin Purification", "주석 정제",
                 "Tin ore gives up its native clusters to the crucible as readily as iron does.",
                 "주석 광석도 철처럼 도가니에서 자연 덩어리를 순순히 내놓는다."},
                {"pure_silver", "Silver Purification", "은 정제",
                 "Silver ore, too, can be refined in the crucible into native clusters.",
                 "은 광석 또한 도가니에서 걸러 자연 덩어리로 만들 수 있다."},
                {"pure_lead", "Lead Purification", "납 정제",
                 "Even dull lead ore yields native clusters when the crucible works it like iron.",
                 "칙칙한 납 광석조차 도가니가 철처럼 다루면 자연 덩어리를 내준다."},
                {"pure_gold", "Gold Purification", "금 정제",
                 "Gold ore can be purified into native clusters the same way iron can.",
                 "금 광석도 철과 같은 방법으로 정제해 자연 덩어리로 만들 수 있다."},
                {"pure_iron", "Metal Purification", "금속 정제",
                 "Native clusters are rare concentrations of metal in its purest form. You have found a way to purify and concentrate ordinary ore into one; smelted, a cluster gives twice the ingots.",
                 "자연 덩어리는 가장 순수한 금속이 드물게 모인 것이다. 평범한 광석을 정제하고 모아 덩어리로 만드는 법을 찾았다. 녹이면 주괴가 두 배로 나온다."},
                {"res_table", "Research Table", "연구 탁자",
                 "Push two tables side by side and set scribing tools on one of them, and the pair becomes a research table: one long desk, opened from either end. Research notes are worked out there with ink and paper. Take either table away and the desk is two plain tables again, dropping whatever was left on it.",
                 "탁자 둘을 나란히 붙이고 한쪽에 필기구를 내려놓으면, 둘이 연구 탁자가 된다. 어느 끝에서든 열 수 있는 기다란 책상 하나다. 그 위에서 잉크와 종이로 연구 노트를 풀어낸다. 어느 탁자든 치우면 책상은 다시 평범한 탁자 둘이 되고, 위에 남은 것은 떨어진다."},
                {"research", "Research", "연구",
                 "Most of what this book describes cannot be made until you have worked out how, and that takes three steps. First, examine blocks, items and creatures with a thaumometer to gather research points. Second, spend the points at a research table, combining known aspects into the compounds they make. Third, use what you know at that table to work out the entries of this book. The pages that follow take each in turn.",
                 "이 책에 적힌 것은 대부분 만드는 법을 먼저 알아내야 만들 수 있고, 알아내는 일은 세 단계로 이루어진다. 첫째, 세상에 나가 블록과 물건과 생물을 타우모미터로 살피며 연구 점수를 모은다. 둘째, 그 점수를 연구 탁자로 가져가 알고 있는 상들을 섞어 그것들이 이루는 상을 얻고, 상에 대한 앎을 넓힌다. 셋째, 같은 탁자에서 그 앎을 부려 이 책의 항목을 하나씩 풀어 가며 장치와 제조법과 기예를 익힌다. 이어지는 쪽에서 단계마다 차례로 다룬다."},
                {"researcher1", "Research Expertise", "연구 숙련",
                 "You have become more efficient at performing research. Whenever you remove an aspect that you placed in a hex, there is a 25% chance that you will regain the research point. You are also able to see what aspects you need to combine to create an aspect you are hovering over.",
                 "연구가 한결 능숙해졌다. 칸에 놓았던 상을 지우면 25% 확률로 그 점을 돌려받는다. 상 위에 마우스를 올리면 그것을 만드는 데 섞을 두 상이 보인다."},
                {"researcher2", "Research Mastery", "연구 통달",
                 "Your hand at research has grown surer still. When you rub out an aspect you set on a note, its point now comes back to you half the time, and one placement in every ten costs no point at all. At the research table you can also shift-click an aspect to make it outright: if you hold enough of the two aspects it is made from, they are combined into it for you.",
                 "연구하는 손이 한층 더 능숙해졌다. 노트에 놓았던 상을 지우면 절반은 그 점수를 돌려받고, 상을 열 번 놓으면 한 번은 점수가 들지 않는다. 또 연구 탁자에서 Shift를 누른 채 상을 누르면 그 상을 곧바로 만들 수 있다. 그것을 이루는 두 상이 넉넉하면 알아서 섞어 준다."},
                {"deconstructor", "Deconstruction Table", "분해 탁자",
                 "Sooner or later there is nothing left to point a thaumometer at, and research stalls. The deconstruction table offers a way on, taking a thing apart into its simplest parts for study. It has its limits. Every compound aspect in the thing is broken into its components, and those again, until only primal aspects remain, and at most one of those is made out before the rest is lost. Metal, for instance, comes down to earth and order.",
                 "언젠가는 타우모미터로 비춰 볼 것이 더 없어지고, 앎이 모자라 연구가 막힌다. 분해 탁자가 그 길을 터 준다. 사물을 가장 단순한 조각으로 뜯어 살필 수 있게 하는 것이다. 다만 한계가 있다. 그 안의 복합 상은 원초 상만 남을 때까지 쪼개고 또 쪼개지며, 그 가운데 많아야 하나만 알아낼 뿐 나머지는 사라진다. 이를테면 금속은 땅과 질서로 내려간다."},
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
                 "Wands are the everyday tool of the craft, but there are times when more is wanted. A staff is, in the end, a bigger wand, and it holds a good deal more vis. Being longer and stouter, it also makes a fair club in a pinch. The same bulk makes it too clumsy for the fine work of an arcane worktable: it will not lie on one, so a wand is still wanted for that.",
                 "완드는 이 기예의 일상 도구이지만 때로는 그 이상이 필요하다. 지팡이는 결국 더 큰 완드이고, 비스를 훨씬 많이 담는다. 더 길고 단단하니 급할 때는 몽둥이로도 쓸 만하다. 같은 덩치 탓에 비전 작업대의 섬세한 일에는 맞지 않는다. 작업대에 눕힐 수 없으니 그 일에는 여전히 완드가 필요하다."},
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
                 "Your study of protective magic has led you to runic shielding. It is not armour as a smith would know it, but charms worn alongside your everyday clothes: an amulet, a ring, a girdle, each cut with runes. They hold up a barrier over the wearer, a pool of hits spent before the wearer's own health, shown as golden hearts. Only once it is used up do blows land as they normally would. An amulet holds eight, a ring five and a girdle ten.",
                 "보호 마법을 파고든 끝에 룬 보호막을 알아냈다. 대장장이가 아는 그런 갑옷이 아니라, 평소 옷차림에 곁들여 지니는 장신구들이다. 부적, 반지, 허리띠마다 룬을 새긴다. 이것들은 함께 착용자 위에 보호막을 세운다. 자기 체력보다 먼저 깎이는 몇 번의 타격으로, 황금 하트로 보인다. 그것이 다 깎인 뒤에야 공격이 여느 때처럼 들어온다. 부적은 8, 반지는 5, 허리띠는 10을 든다."},
                {"runic_augmentation", "Runic Shielding Augmentation", "룬 보호막 강화",
                 "Rings, amulets and girdles of runic shielding are well and good, but surely the same ward can be laid on other things. It can. Any armour of this craft, and any bauble, can be worked on the infusion altar to hold one more point of shield. Each working adds just that one point, but the same piece can go back under the matrix again and again, for as long as the essentia can be found.",
                 "룬 보호막 반지와 부적, 허리띠도 좋지만, 같은 결계를 다른 것에도 걸 수 있지 않을까. 걸 수 있다. 이 기예로 만든 갑옷이나 장신구라면 무엇이든 제단에서 보호막을 1 더 들게 할 수 있다. 한 번에 더해지는 것은 그 1뿐이지만, 에센시아를 구할 수 있는 한 같은 물건을 몇 번이고 다시 결계 아래에 둘 수 있다."},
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
                 "Studying the rite of the opening eye, you found that the sinister nodes hanging over the cult's altars give off a distinct pulse every few moments. Flint infused with the right things lights up whenever it is pointed towards a sinister node that has pulsed lately, through stone and all. Its reach is limited, but the ritual stones are hard enough to find that it is worth carrying.",
                 "눈이 열리는 의식을 연구하다가, 교단의 제단 위에 떠 있는 불길한 노드가 잠깐마다 뚜렷한 맥박을 낸다는 것을 알아냈다. 알맞은 것을 주입한 부싯돌은 얼마 전 맥박을 낸 불길한 노드를 향하면 돌벽 너머라도 빛난다. 닿는 거리에는 한계가 있지만, 의식의 돌을 찾기가 워낙 어려워 들고 다닐 만하다."},
                {"table", "Table", "탁자",
                 "A plain table. Set scribing tools on one that stands beside another and the two become a research table; touch one with a wand and it becomes an arcane worktable.",
                 "평범한 탁자다. 다른 탁자 옆에 놓인 탁자에 필기구를 올려 두면 둘이 연구 탁자가 되고, 완드로 건드리면 비전 작업대가 된다."},
                {"tallow", "Magic Tallow", "마법 수지",
                 "Rotten flesh stewed in a crucible with a little fire renders down to a clean, waxy tallow, which holds an arcane charge well. It is what control seals are made with, and a wick of string set in two of it makes three candles, which a dye colours and bone meal bleaches again.",
                 "썩은 살점을 불을 조금 넣은 도가니에서 고면 깨끗한 밀랍 같은 수지가 된다. 비전의 기운을 잘 붙든다. 제어 봉인을 만드는 데 쓰고, 실 심지를 수지 둘에 박으면 양초 셋이 된다. 염료로 물들이고 뼛가루로 다시 하얗게 한다."},
                {"thaumatorium", "Automated Alchemy", "자동 연금술",
                 "Alchemy has so far been care and luck: aspects miscounted, every ingredient thrown in by hand. The Thaumatorium puts an end to that. It is a crucible that works on its own. Tell it what to make and give it the catalyst; it draws the essentia up the tubes itself, an aspect at a time, and for as long as the catalyst lasts it makes the thing perfectly, every time. The crucible under it needs no water, but it does need heat: lava, fire or a nitor directly below.",
                 "지금까지 연금술은 정성과 운에 달린 일이었다. 상을 잘못 세기도 하고, 재료는 하나하나 손으로 던져 넣어야 했다. 타우마토리움이 그것을 끝낸다. 스스로 일하는 도가니다. 무엇을 만들지 이르고 촉매를 주면, 에센시아는 관으로 상 하나씩 스스로 끌어올리고, 촉매가 남아 있는 한 언제나 틀림없이 만든다. 아래의 도가니에 물은 필요 없지만 열은 필요하다. 바로 아래에 용암이나 불, 또는 니토르가 있어야 한다."},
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
                {"trans_tin", "Tin Transmutation", "주석 변환",
                 "A tin nugget dropped into metal with a little crystal comes out as three.",
                 "주석 조각을 금속과 결정 조금에 떨어뜨리면 셋이 되어 나온다."},
                {"trans_silver", "Silver Transmutation", "은 변환",
                 "Silver nuggets breed in metal and a little greed, as gold ones do.",
                 "은 조각은 금 조각처럼 금속과 탐욕 조금 속에서 불어난다."},
                {"trans_lead", "Lead Transmutation", "납 변환",
                 "Lead nuggets multiply in metal with a little order to keep them in line.",
                 "납 조각은 금속에 질서를 조금 더해 붙잡아 두면 불어난다."},
                {"trans_gold", "Gold Transmutation", "금 변환",
                 "Gold nuggets can be multiplied as iron ones are, steeped in metal and a little greed.",
                 "금 조각도 철 조각처럼 금속과 탐욕을 조금 넣어 불릴 수 있다."},
                {"trans_iron", "Metal Transmutation", "금속 변환",
                 "You have found a way to multiply metals by steeping nuggets of them in metallum and other aspects.",
                 "금속 조각을 메탈룸과 다른 상에 담가 금속을 불리는 법을 찾았다."},
                {"tube_filter", "Sorting the Flow", "흐름 가려 쓰기",
                 "Plain tubes carry whatever is asked of them, and sometimes you want a length of pipe to be choosier. A filtered essentia tube works as any other tube does until you mark it. Press a jar label with an aspect written on it against the tube, and from then on it carries only the pull for that aspect. Two filters set to different aspects on one run shut it off entirely. Crouch and use it to peel the label off; it comes back blank.",
                 "보통 관은 요구받는 것이면 무엇이든 나르는데, 때로는 관이 좀 더 가려 주었으면 싶다. 여과 에센시아 관은 표시하기 전까지는 다른 관과 똑같이 일한다. 상이 적힌 단지 라벨을 관에 붙이면, 그때부터는 그 상을 당기는 힘만 실어 나른다. 한 줄에 서로 다른 상으로 맞춘 여과관이 둘 있으면 그 줄은 아예 막힌다. 웅크리고 쓰면 라벨이 떨어지는데, 돌아올 때는 빈 라벨이다."},
                {"tubes", "Essentia Tubes", "에센시아 관",
                 "Jars and phials will move essentia a little at a time, but nothing like the amounts serious alchemy calls for. Glass is enough for ordinary liquids, yet some kinds of essentia eat through it or slip straight out. Sheathe a glass pipe in iron and treat it with quicksilver, though, and it will hold even the most restless kinds; gold at the joints finishes the work. That is the essentia tube.",
                 "단지와 유리병으로도 에센시아를 옮길 수는 있지만, 조금씩일 뿐 제대로 된 연금술이 바라는 양에는 한참 못 미친다. 흔한 액체라면 유리로 충분하나, 어떤 에센시아는 유리를 녹이거나 그대로 빠져나간다. 그러나 유리관을 쇠로 감싸고 수은으로 다스리면 가장 사나운 것까지 붙들어 두고, 이음매에 금을 대면 마무리된다. 그것이 에센시아 관이다."},
                {"vamp_bat", "Upgrade: Vampire Bats", "업그레이드: 흡혈 박쥐",
                 "Vicious little bloodsuckers. At the fifth rank a Nine Hells focus may be given bats that drain the life of what they bite and hand some of it back to whoever called them. The focal manipulator will not offer it until this is understood.",
                 "사나운 작은 흡혈귀들. 아홉 지옥 포커스의 5단계에서, 문 것의 생명을 빨아 일부를 부른 이에게 돌려주는 박쥐를 줄 수 있다. 이것을 알기 전에는 초점 조작기가 내놓지 않는다."},
                {"vis_amulet", "Portable Vis Recharging", "들고 다니는 비스 충전",
                 "For most work one wand holds enough. Now and then it does not, and carrying a second is one answer. There is another. An amulet can be made to hold vis of its own, two hundred and fifty of each primal, and worn about the neck it pours that vis into the wand in your hand. It is not quick about it: it feeds only the wand you are actually holding, and only a fifth of a point of each primal a second. It is a reserve for the field, not a way to fill a wand in a hurry.",
                 "대부분의 일에는 완드 하나로 넉넉하다. 가끔은 그렇지 않은데, 완드를 하나 더 들고 다니는 것도 한 방법이다. 다른 방법도 있다. 원초 상마다 250씩 비스를 제 안에 담아 두는 부적을 만들 수 있고, 목에 걸면 손에 든 완드에 그 비스를 부어 준다. 빠르지는 않다. 실제로 손에 쥔 완드에만, 그것도 원초 상마다 1초에 5분의 1점씩만 부어 준다. 급히 완드를 채우는 수단이 아니라 바깥에서 쓰는 예비다."},
                {"void_metal", "Void Metal", "공허 금속",
                 "Thaumium was a worthy discovery, but its time has passed; leave it to the dabblers. A strange dream, half forgotten on waking, has turned your mind elsewhere. What if metal were steeped not only in magic, but in what magic itself is drawn from: the darkness, and the void between the stars? A seed steeped in darkness and the void stops being a seed, and what it becomes, steeped again in metal in the crucible, sets as an ingot.",
                 "타우미움은 값진 발견이었지만 이제 그 때는 지났다. 어설픈 이들에게나 맡겨 두라. 깨고 나면 반쯤 잊히는 기이한 꿈이 생각을 다른 데로 돌려놓았다. 금속을 마법만이 아니라 마법이 길어 올려지는 근원, 곧 어둠과 별 사이의 공허에 담근다면 어떨까? 어둠과 공허에 담근 씨앗은 씨앗이기를 그만두고, 그렇게 된 것을 도가니에서 다시 금속에 담그면 주괴로 굳는다."},
                {"wand_ped", "Wand Recharge Pedestal", "완드 재충전 받침대",
                 "Travelling the countryside to fill a wand is all very well, but a pedestal that does it for you is better. Set a wand or an amulet of vis on it and it draws a point at a time, four times a second, from the aura nodes within eight blocks. It leaves each node its last point, unless the wand is the humblest kind, with iron caps or a wooden rod. A hopper can set a wand on it and take one off.",
                 "지팡이를 채우러 들판을 돌아다니는 것도 좋지만, 대신 해 주는 받침대가 더 낫다. 지팡이나 비스 부적을 올려 두면 여덟 칸 안의 오라 노드에서 1초에 네 번, 한 점씩 끌어 채운다. 노드마다 마지막 한 점은 남겨 두는데, 철 캡이나 나무 막대를 쓴 가장 수수한 지팡이라면 그것까지 가져간다. 깔때기로 지팡이를 올리고 내릴 수도 있다."},
                {"flux_scrub", "Flux Scrubber", "플럭스 정화기",
                 "Flux is the mess every thaumaturge leaves sooner or later, and clearing it by hand is tedious work this device does instead. Fixed to a block and fed aer vis through a vis network, it wears down flux goo and flux gas within sixteen blocks of itself, one layer at a time. Some of the magic it scrubs away is not lost: now and then it condenses a point of praecantatio, up to four held at once, which a tube can draw out through the face it is fixed to.",
                 "플럭스는 어느 타우마투르기 술사든 언젠가 남기는 찌꺼기이고, 손으로 치우는 건 지루한 일이다. 그 일을 이 장치가 대신한다. 블록에 붙여 두고 비스 망으로 아에르 비스를 대 주면, 열여섯 칸 안의 플럭스 점액과 플럭스 가스를 한 겹씩 깎아 없앤다. 지워진 마법이 다 사라지지는 않는다. 가끔 프라이칸타티오 한 점으로 맺혀 네 점까지 모이고, 붙어 있는 면으로 관을 대면 뽑아 갈 수 있다."},
                {"wand_ped_foc", "Compound Recharge Focus", "복합 재충전 집속기",
                 "Plenty of nodes hold compound aspects, and until now there was no way to get at that vis. Set this focus on top of a wand recharge pedestal and whatever wand or amulet sits there can draw compound vis out of the nodes nearby as well. Every point of it is broken down into a single point of one of the primals it is made from, and the rest of its strength is lost -- wasteful, but a beginning.",
                 "복합 상을 품은 노드는 흔한데, 지금껏 그 비스를 쓸 길이 없었다. 이 집속기를 완드 재충전 받침대 위에 얹으면, 받침대에 놓인 지팡이나 부적이 둘레 노드의 복합 비스도 빨아들인다. 한 점마다 그것을 이루는 원초 상 하나의 한 점으로 쪼개지고 나머지 힘은 버려진다. 낭비지만 시작이다."},
                {"grate", "Item Grate", "아이템 격자",
                 "A grate set into the floor, with a hatch to shut it. Open, it lets anything dropped on it fall straight through while people and beasts walk across; shut, it holds everything. Your hand opens and shuts it, and so does redstone -- a signal shuts it. While it is open, a hopper or anything else feeding it from above drops what it is given out underneath.",
                 "바닥에 끼우는 격자로, 덮개로 닫을 수 있다. 열려 있으면 떨어뜨린 것은 그대로 빠져나가고 사람과 짐승은 위를 걸어 다닌다. 닫혀 있으면 무엇이든 받친다. 손으로 여닫을 수 있고 레드스톤으로도 된다. 신호가 들어오면 닫힌다. 열려 있는 동안에는 깔때기 같은 것으로 위에서 넣어 준 것을 아래로 떨어뜨린다."},
                {"warded_arcana", "Warded Arcana", "결계 비전",
                 "A memory can be pressed into a thing that has none, and the first use you have found for it is a door. An arcane door knows who set it up and opens for no one else. It cannot be broken, burned or blown apart, nothing pushes it, and redstone means nothing to it. Its owner takes it down again with a wand, and only its owner can. To let others through, cut a key: an iron key touched to the door by its owner comes away linked to that door.",
                 "기억이 없는 물건에도 기억을 눌러 담을 수 있는데, 그것을 처음 써먹은 곳이 문이다. 비전 문은 자기를 세운 사람을 알고, 그 사람에게만 열린다. 부술 수도, 태울 수도, 터뜨릴 수도 없고, 무엇도 밀어내지 못하며, 레드스톤은 아무 뜻도 없다. 거둘 때는 주인이 완드로 거두는데, 주인만 그럴 수 있다. 다른 사람을 들이려면 열쇠를 깎는다. 주인이 비전 철 열쇠를 문에 대면 그 문에 이어진 열쇠가 된다."},
                {"warp", "Warp", "뒤틀림",
                 "Look too long into what should not be, and it begins looking back. Many hold that people were never meant to meddle with magic, and warp is their best argument. Study forbidden things, or make what ought not be made, and your sense of the real begins to bend, and your body with it. Some warp fades by itself. Some clings, and washes out only with effort. And some is permanent: once it is yours there is no known way to be rid of it.",
                 "있어서는 안 될 것을 오래 들여다보면, 그것도 당신을 들여다보기 시작한다. 사람은 애초에 마법에 손대서는 안 되었다는 말이 있는데, 뒤틀림만큼 그 말을 뒷받침하는 것도 없다. 금지된 것을 연구하거나 만들어서는 안 될 것을 만들면, 무엇이 참인지 가늠하는 감각이 휘기 시작하고 몸도 함께 휜다. 어떤 뒤틀림은 잠시뿐이어서 저절로 걷힌다. 어떤 것은 들러붙어서 애를 써야만 씻겨 나간다. 그리고 어떤 것은 영구하다. 한번 얻으면 떨쳐 낼 방법이 알려져 있지 않다."},
        };
        for (String[] entry : research) {
            add("research." + ThaumicRekindled.MODID + "." + entry[0], pick(entry[1], entry[2]));
            add("research." + ThaumicRekindled.MODID + "." + entry[0] + ".page", pick(entry[3], entry[4]));
        }
        // the original's later text pages, in its order
        String[][] laterPages = {
                {"research", "2",
                 "(1) Exploration\nResearch runs on research points, and the surest way to come by them is to go out and look closely at the world. For that you need a thaumometer, made as the next page shows. Point it at a block or a creature and hold down use. The reading takes only a moment, but slows your walk while it lasts. When it is done you are told which aspects the thing is made of and how many points of each you gained. The points are kept for each aspect, to be spent in the later steps.",
                 "(1) 탐사\n연구에는 연구 점수가 들고, 그것을 얻는 가장 확실한 길은 밖으로 나가 세상을 자세히 들여다보는 것이다. 그러려면 타우모미터가 있어야 하며, 만드는 법은 다음 쪽에 있다. 블록이나 생물에 겨누고 사용 키를 누르고 있으면 된다. 읽는 데는 잠깐이면 되지만 그동안 걸음이 느려진다. 다 읽고 나면 그것이 어떤 상으로 이루어졌는지, 그 덕에 상마다 몇 점을 얻었는지 알려 준다. 얻은 점수는 상마다 따로 모이며, 뒤의 단계에서 쓰인다."},
                {"research", "3",
                 "<IMG>thaumicrekindled:textures/misc/research1.png:0:0:255:208:.5</IMG>\nA compound aspect means nothing to you until you know both of its parts, and a thing holding one yields nothing; the thaumometer names what to study first. Begin with simple things, and each new aspect opens the way to more.",
                 "<IMG>thaumicrekindled:textures/misc/research1.png:0:0:255:208:.5</IMG>\n합성 상은 이루는 두 상을 모두 알기 전에는 이해할 수 없고, 그런 상이 하나라도 든 것은 아무것도 내주지 않는다. 먼저 공부할 상은 타우모미터가 알려 준다. 단순한 것부터 살피면 새로 만나는 상마다 길이 열린다."},
                {"research", "4",
                 "The first time an aspect turns up in something you examine, you gain two points of it more than the thing alone would give. Each kind of block, item or creature can be examined only once; looking a second time teaches nothing. Once you hold a hundred points of an aspect, further readings bring in far fewer of it. Now and then an examination turns up a clue to research you never knew existed, which then appears in this book for you to pursue. The next step needs scribing tools, whose making follows.",
                 "어떤 상이 살피던 것에서 처음 나오면, 그것만으로 얻을 점수보다 두 점을 더 얻는다. 블록이든 물건이든 생물이든 한 종류는 한 번만 살필 수 있고, 다시 들여다봐도 배울 것이 없다. 한 상의 점수가 백 점에 이르면, 그 뒤로 읽어 들이는 점수는 훨씬 적어진다. 이따금 살피다가 그 이상의 것이 나오기도 한다. 있는 줄도 몰랐던 연구의 실마리로, 그러면 그 연구가 이 책에 나타나 파고들 수 있게 된다. 다음 단계에는 필기구가 필요하며, 만드는 법이 뒤따른다."},
                {"research", "5",
                 "(2) Combining Aspects\nWith some points in hand you can begin combining aspects at a research table. To make one, set two tables side by side and use a set of scribing tools on one of them; the tools stay in that table from then on, and its ink is theirs. The table is made as described elsewhere in this book. Open the research table and you will find the aspects you know set out in a list, each with the number of points you hold in it.",
                 "(2) 상 섞기\n점수가 어느 정도 모이면 연구 탁자에서 상을 섞기 시작할 수 있다. 연구 탁자는 탁자 둘을 나란히 놓고 한쪽에 필기구를 대고 사용하면 만들어진다. 필기구는 그때부터 탁자 안에 남고, 탁자의 잉크는 곧 필기구의 잉크다. 탁자를 만드는 법은 이 책의 다른 곳에 있다. 연구 탁자를 열면 알고 있는 상들이 목록으로 늘어서 있고, 상마다 가진 점수가 적혀 있다."},
                {"research", "6",
                 "<IMG>thaumicrekindled:textures/misc/research2.png:0:0:128:83:1</IMG>\nYou start out knowing the six primals. The first time you enter a world you are also handed a small store of each, fifteen to nineteen points, so there is something to begin with; after that, points come from examining things.\nThe table also draws on its surroundings: water, fire, crystals, height, darkness, books. Each may lend a free point, spent only when you have none.",
                 "<IMG>thaumicrekindled:textures/misc/research2.png:0:0:128:83:1</IMG>\n마법사는 누구나 여섯 원초 상을 알고 시작한다. 세상에 처음 들어설 때는 시작할 밑천으로 원초 상마다 열다섯에서 열아홉 점씩을 받는다. 그 뒤로 점수는 무언가를 살펴야만 생긴다.\n탁자는 둘레에서도 무언가를 얻는다. 가까운 물이나 불, 결정, 높은 곳, 밤의 어두운 방, 책장이 저마다 한 점을 빌려주고, 빌린 점수는 내 점수가 없을 때에만 쓰인다."},
                {"research", "7",
                 "To combine, choose two aspects and press the button between them. A point of each is spent, and you gain a point of the aspect the pair makes together; if you have never met that aspect before, you gain two more besides. A pair that makes nothing still costs its two points, so know what you are mixing. Combining needs neither notes nor ink, so it can be done whenever you like, and it is how most compound aspects first come into your hands, long before you find them out in the world.",
                 "섞으려면 두 상을 골라 그 사이의 단추를 누른다. 두 상에서 한 점씩 들고, 둘이 함께 이루는 상을 한 점 얻는다. 처음 만나는 상이라면 두 점을 더 얻는다. 아무것도 이루지 못하는 짝이라도 두 점은 그대로 들어가니, 무엇을 섞는지 알고 섞어야 한다. 섞는 데는 노트도 잉크도 필요 없으니 언제든 할 수 있다. 합성 상은 대개 세상에서 찾아내기 훨씬 전에 이렇게 처음 손에 들어온다."},
                {"research", "8",
                 "(3) Primary Research\n<IMG>thaumicrekindled:textures/misc/research2.png:0:88:255:158:.5</IMG>\nFor this you must carry paper and scribing tools with ink left in them. Your Thaumonomicon shows what you know and what you may now pursue; entries within reach pulse softly. Square and round icons mark primary research, the kind worked out on paper.",
                 "(3) 1차 연구\n<IMG>thaumicrekindled:textures/misc/research2.png:0:88:255:158:.5</IMG>\n이 단계에서는 종이와 잉크가 남은 필기구를 지녀야 한다. 타우모노미콘에는 아는 것과 이제 파고들 수 있는 것이 보이고, 손이 닿는 항목은 은은하게 깜박인다. 네모나거나 둥근 아이콘이 종이 위에서 풀어내는 1차 연구다."},
                {"research", "9",
                 "Click one of these and a sheet of paper and a little ink are taken from what you carry, and you receive research notes on the subject. You cannot draw up a second set while you still carry the first. Take the notes to the research table and set them in it. The sheet is covered in hexagonal cells, with the subject's aspects pinned around its edge. Any of those you have not yet discovered must be learned before the notes can be finished.",
                 "그런 아이콘을 누르면 지닌 것에서 종이 한 장과 잉크가 조금 들고, 그 주제의 연구 노트를 받는다. 노트를 지니고 있는 동안에는 같은 노트를 또 만들 수 없다. 노트를 연구 탁자로 가져가 넣는다. 종이는 육각형 칸으로 덮여 있고, 가장자리에는 주제의 상들이 박혀 있다. 그 가운데 아직 발견하지 못한 상이 있으면, 그것을 먼저 익혀야 노트를 마칠 수 있다."},
                {"research", "10",
                 "To work the notes out, join the pinned aspects into a chain. Set an aspect from your list on an empty cell beside one on the sheet; neighbours hold only when one is a component of the other.\n<IMG>thaumicrekindled:textures/misc/research3.png:0:0:150:95:.75</IMG>\nEach aspect set down costs a point of it. Click a mistake to rub it out, but the point is lost. Pinned aspects cannot be moved.",
                 "노트를 풀려면 박혀 있는 상들을 사슬로 이어야 한다. 목록의 상을 종이 위 상 옆의 빈 칸에 놓되, 이웃한 두 상은 한쪽이 다른 쪽의 재료일 때에만 이어진다.\n<IMG>thaumicrekindled:textures/misc/research3.png:0:0:150:95:.75</IMG>\n상을 놓을 때마다 그 상의 점수가 한 점 든다. 잘못 놓은 것은 눌러 지울 수 있지만 점수는 돌아오지 않는다. 박혀 있는 상은 옮길 수 없다."},
                {"research", "11",
                 "Keep on until every pinned aspect belongs to one connected chain. They need not all touch one another, so long as the whole hangs together in a single piece. When it does, the notes are worked out. Right-click them to read them through, and the research is yours.\nEvery aspect set down or rubbed out uses ink from the scribing tools in the table. When they run dry you can go no further until they are filled again.",
                 "박혀 있는 상이 모두 이어진 사슬 하나에 들 때까지 계속한다. 서로 다 맞닿을 필요는 없고, 전체가 한 덩어리로 이어지기만 하면 된다. 그렇게 되면 노트가 풀린 것이다. 노트를 우클릭해 읽어 보면 그 연구를 얻는다.\n상을 놓거나 지울 때마다 탁자 안 필기구의 잉크가 든다. 잉크가 바닥나면 다시 채우기 전까지는 더 나아갈 수 없다."},
                {"research", "12",
                 "Secondary Research\nHexagonal icons in this book mark secondary research. These are not worked out on paper at all. Click one and pay the research points it asks for, and you learn it on the spot. No notes are drawn up, and you need carry neither paper nor scribing tools; the points alone are the price. Hover over such an entry to see what it costs.",
                 "2차 연구\n이 책에서 육각형 아이콘은 2차 연구를 나타낸다. 이것은 종이 위에서 풀지 않는다. 누르고 요구하는 연구 점수를 치르면 그 자리에서 익힌다. 노트를 만들지 않으며, 종이도 필기구도 지닐 필요가 없다. 값은 점수뿐이다. 항목 위에 마우스를 올리면 얼마가 드는지 볼 수 있다."},
                {"ore", "2",
                 "Each shard carries the essence it grew out of, and shards are wanted again and again in thaumaturgy. There are six kinds of infused stone, one for each primal aspect, and the stone remembers its shade too.\n<IMG>thaumicrekindled:textures/misc/research3.png:0:104:96:16:1</IMG>\nSix shards of one shade, or one of every shade, can be pressed back together into a crystal cluster. A cluster does nothing but catch the light and lend a room some grace, and when broken it comes apart into its shards again.",
                 "조각마다 자라난 근원의 정수를 품고 있으며, 마법 일에서 거듭 쓰인다. 주입석은 원초 상마다 하나씩 여섯 가지가 있고, 돌 또한 제 빛깔을 기억한다.\n<IMG>thaumicrekindled:textures/misc/research3.png:0:104:96:16:1</IMG>\n같은 빛깔의 조각 여섯, 또는 빛깔마다 하나씩을 눌러 붙이면 결정 덩이가 된다. 덩이는 빛을 받아 반짝이며 방을 조금 우아하게 해 줄 뿐 아무 쓸모가 없고, 깨뜨리면 다시 조각으로 흩어진다."},
                {"ore", "3",
                 "Cinnabar\n<IMG>thaumicrekindled:textures/misc/research3.png:128:128:128:128:.6</IMG>\nA reddish ore that lies deep underground. Fire coaxes out of it quicksilver, a metal that will not keep still. Left alone it pools rather than sits, and every alchemist learns early to keep a lid on it.\n<IMG>thaumicrekindled:textures/item/quicksilver.png:0:0:255:255:0.0625</IMG>",
                 "진사\n<IMG>thaumicrekindled:textures/misc/research3.png:128:128:128:128:.6</IMG>\n땅속 깊은 곳에 묻힌 붉은빛 광석이다. 불로 달구면 가만히 있지 못하는 금속, 수은이 끌려 나온다. 놓아두면 앉지 않고 고이니, 연금술사라면 일찍이 뚜껑을 덮어 두는 법부터 배운다.\n<IMG>thaumicrekindled:textures/item/quicksilver.png:0:0:255:255:0.0625</IMG>"},
                {"ore", "4",
                 "Amber\n<IMG>thaumicrekindled:textures/misc/research3.png:0:128:128:128:.6</IMG>\nThis ore lies in the stone not far below the surface. Mined, it yields amber: sap that hardened around something long ago and holds it still. It takes a polish the stone never will.\n<IMG>thaumicrekindled:textures/item/amber.png:0:0:255:255:0.0625</IMG>",
                 "호박\n<IMG>thaumicrekindled:textures/misc/research3.png:0:128:128:128:.6</IMG>\n땅거죽에서 멀지 않은 돌 속에서 나는 광석이다. 캐면 호박이 나온다. 오래전 무언가를 감싼 채 굳은 수액으로, 그것은 아직 그 안에 있다. 주변의 돌은 결코 내지 못할 광택을 낸다.\n<IMG>thaumicrekindled:textures/item/amber.png:0:0:255:255:0.0625</IMG>"},
                {"primal_arrow", "2",
                 "A water arrow hits as hard as an ordinary one, but chills its target to the bone and slows it badly. An earth arrow has no trick to it beyond hitting a great deal harder, and knocking its target further back. An order arrow hits a little less hard, but passes armour by and leaves the target weakened. An entropy arrow also hits a little less hard than usual, and whatever it strikes begins to wither.",
                 "물 화살은 보통 화살만큼 세게 맞히지만, 맞은 것을 뼛속까지 얼려 크게 느리게 한다. 흙 화살은 별다른 재주 없이 그저 훨씬 세게 맞히고, 더 멀리 밀쳐 낸다. 질서 화살은 조금 약하게 맞히지만 갑옷을 지나치고, 맞은 것을 나약하게 만든다. 엔트로피 화살도 여느 화살보다 조금 약하며, 맞은 것은 시들어 가기 시작한다."},
                {"primal_arrow", "3",
                 "Once loosed, a primal arrow cannot be picked up again, and Infinity spares one only a time in three. A bow reaches for primal arrows before any other kind in your pack, so carry them only when you mean to use them.",
                 "원시 화살은 한 번 쏘면 다시 주울 수 없고, 무한은 세 번에 한 번만 아껴 준다. 활은 지닌 화살 가운데 원시 화살부터 집으니, 쓸 생각이 있을 때만 지니고 다니는 것이 좋다."},
                {"centrifuge", "2",
                 "The essentia buffer is a small store set into a run of tubes. It holds eight points of any mix of aspects. Its own pull is the faintest there is, so it fills only from things that do not pull at all, such as an alembic or the top of a centrifuge, and whatever draws on it may take any aspect it holds. So it is the thing to fit above a centrifuge, which may put out any of several aspects. Bellows blowing on it make it pull far harder. It holds back from one side while another pulls harder.",
                 "에센시아 완충기는 관 줄기 사이에 끼워 넣는 작은 저장소다. 어떤 상이 섞여 있든 모두 합쳐 여덟 점을 담는다. 제 당기는 힘은 가장 약해서, 증류기나 원심분리기 윗면처럼 아예 당기지 않는 것에서만 채워지고, 거기서 끌어가는 것은 안에 든 어떤 상이든 가져갈 수 있다. 그래서 여러 상 가운데 무엇이 나올지 모르는 원심분리기 위에 다는 데 제격이다. 풀무가 불어 주면 훨씬 세게 당기고, 풀무가 늘수록 더 세진다. 다른 면이 더 세게 당기고 있으면 그쪽을 위해 이 면에는 내주지 않는다."},
                {"centrifuge", "3",
                 "Each side of a buffer can be shut or opened with a wand, as with any tube. Sneak while using the wand on a side, though, and it steps through three settings instead: open; then choked, so that the side still pulls but only faintly, whatever the bellows do; then shut, so that it does not pull at all, and back to open again. A few chokes in the right places let essentia be steered in ways that plain tubes cannot manage.",
                 "완충기의 면은 여느 관처럼 완드로 닫거나 열 수 있다. 그런데 웅크린 채 완드를 면에 대면 세 가지 상태를 차례로 오간다. 열림, 그다음 조임으로, 이때 그 면은 풀무가 어떻든 약하게만 당긴다. 그다음 닫힘으로, 아예 당기지 않는다. 그리고 다시 열림이다. 알맞은 자리에 조임을 몇 개 두면 보통 관으로는 할 수 없는 방식으로 에센시아의 길을 잡을 수 있다."},
                {"nodes", "2",
                 "A thaumaturge can tap a node for his own ends, and the simplest way is with a wand. Hold it up to the node and keep using it, and the wand fills with whatever of the node's aspects it has room for. Energy drawn off in this way is called vis.\nNodes are faint and easy to miss. Hold a thaumometer and look toward one and it shows plainly, even through stone; goggles of revealing show every node in sight. Either will tell you what a node holds and what kind of node it is.\nTake care when draining one, however.",
                 "마법사는 제 쓰임을 위해 노드에서 힘을 길어 올 수 있고, 가장 쉬운 길은 완드다. 완드를 노드에 대고 계속 사용하면, 노드가 지닌 상 가운데 완드에 자리가 남은 것이 채워진다. 이렇게 길어 온 기운을 비스라 한다.\n노드는 희미해서 놓치기 쉽다. 타우모미터를 들고 그쪽을 보면 돌 너머로도 또렷이 보이고, 발견의 고글을 쓰면 눈에 드는 노드가 모두 보인다. 어느 쪽으로든 노드가 무엇을 담았는지, 어떤 노드인지 알 수 있다.\n다만 노드를 비울 때는 조심해야 한다."},
                {"nodes", "3",
                 "An aspect drained to nothing does not just wait to refill. Left empty, it slowly wears away the node's hold on it, and in time it may vanish from the node altogether, sometimes leaving the node dimmer. A node with nothing at all left in it is gone. Treated with care, most nodes fill again on their own, and a patient thaumaturge can draw on one for as long as he likes.\nNodes also feel one another: a larger node close by will pull vis out of a smaller one to swell itself.",
                 "바닥까지 비운 상은 그저 다시 차기를 기다리지 않는다. 빈 채로 두면 노드가 그 상을 붙드는 힘이 조금씩 닳고, 끝내 그 상이 노드에서 아주 사라지기도 하며, 그때 노드 전체가 전보다 흐려지기도 한다. 아무것도 남지 않은 노드는 사라진다. 그러나 조심해서 다루면 노드는 대개 스스로 다시 차고, 참을성 있는 마법사는 원하는 만큼 오래 거기서 길어 쓸 수 있다.\n노드끼리는 서로를 느낀다. 가까이 있는 큰 노드는 작은 노드에서 비스를 빨아들여 제 몸을 불린다."},
                {"focus_fire", "2",
                 "Fitting one is simple. With a wand in hand, press the focus key, V unless you have changed it, and the foci you carry appear in a ring around the cursor; click the one you want.\nYour first attempts were at shaping fire, and the focus that came of them is a simple tool but a useful one. Used, the wand sprays a cone of elemental flame for as long as you hold it, burning whatever is caught in it.",
                 "끼우는 법은 간단하다. 완드를 든 채 포커스 키(따로 바꾸지 않았다면 V)를 누르면 가진 포커스들이 커서 둘레에 고리 모양으로 늘어선다. 원하는 것을 누르면 된다.\n처음 해 본 것은 불을 빚는 일이었고, 거기서 나온 포커스는 단순하지만 쓸모 있는 도구다. 완드를 쓰면 쥐고 있는 동안 원소의 불길을 원뿔 모양으로 뿜어, 그 안에 든 것을 태운다."},
                {"node_stabilizer", "2",
                 "A redstone signal switches the stabilizer off, and it lets the node go. While it holds, its pistons push further out the longer it keeps its grip.",
                 "레드스톤 신호를 주면 안정기가 꺼지고 노드를 놓아준다. 붙들고 있는 동안에는 오래 붙들수록 피스톤이 더 밀려 나온다."},
                {"infernal_furnace", "2",
                 "Build it three blocks every way: nether brick at the corners, obsidian on the edges and the floor, still lava in the middle with air above it, and iron bars in place of one of the four obsidian blocks beside the lava. Strike it with a wand to wake it. What is dropped in through the top is smelted and spat out where the bars were, or burned to nothing. A little flux escapes now and again. The obsidian touching the lava, below it and on its other sides, drinks ignis from a tube, and each point speeds the furnace for thirty seconds.",
                 "사방 세 칸으로 쌓는다. 모서리는 네더 벽돌, 변과 바닥은 흑요석, 가운데는 위가 비어 있는 고인 용암, 그리고 용암 옆 흑요석 넷 가운데 하나 자리에 철창을 둔다. 완드로 치면 깨어난다. 위로 떨어뜨린 것은 녹여서 철창이 있던 쪽으로 뱉는다. 녹지 않는 것은 타서 없어진다. 이따금 플럭스가 조금 새어 나온다. 용암에 닿은 나머지 세 옆과 아래의 흑요석은 관으로 이그니스 에센시아를 받아 마시고, 한 점을 마실 때마다 화로가 30초 동안 더 빨리 일한다."},
                {"runic_armor", "2",
                 "The shield fills again by itself, a point every two seconds, and every point is paid for with half a point each of air and earth vis, taken from an amulet of vis or a wand you carry. Once beaten all the way down, it waits four seconds before it starts to fill.\nThe charms cannot be enchanted in the ordinary way, but you are sure there are other ways to make them stronger, waiting to be found.",
                 "보호막은 스스로 다시 찬다. 2초마다 1씩 차고, 한 점마다 비스 부적이나 지닌 완드에서 공기와 흙 비스를 반 점씩 치른다. 끝까지 깎이고 나면 4초를 기다렸다가 다시 차기 시작한다.\n이 장신구들은 보통 방법으로는 마법부여할 수 없다. 하지만 더 강하게 만들 다른 길이 있을 것이 분명하고, 그것은 아직 찾아내기를 기다리고 있다."},
                {"mirror_essentia", "2",
                 "So something reaching for essentia near one mirror, an altar or a lamp, draws on the jars and reservoirs kept by the other, however far away they stand. It only ever gives; nothing can be put back through it.",
                 "그래서 한쪽 거울 근처에서 에센시아를 찾는 제단이나 램프는, 아무리 멀리 있든 다른 쪽 거울 곁의 단지와 저장조에서 끌어 쓴다. 내주기만 할 뿐, 거울을 거쳐 되돌려 넣을 수는 없다."},
                {"elemental_pick", "2",
                 "Used against any surface, it sounds out the stone behind it. For a few moments the ores, water and lava nearby show themselves, to you alone. Each tap wears the pick a little, so it is best spent where you mean to dig.",
                 "어떤 면에 대고 쓰면 그 너머의 돌을 짚어 본다. 잠시 동안 가까운 광석과 물과 용암이 드러나며, 그것은 쓴 사람에게만 보인다. 두드릴 때마다 곡괭이가 조금씩 닳으니, 파 들어갈 곳에서 쓰는 것이 좋다."},
                {"ethereal_bloom", "2",
                 "Once a second the bloom mends one spot of tainted, eerie or magical land somewhere within about eight blocks of it, giving it back to whatever it was before; what was tainted from the start turns to plains. To win back a wide stretch of ground, plant several.",
                 "꽃은 1초마다 둘레 약 8칸 안에서 오염되었거나 으스스하거나 마법에 물든 땅 한 곳을 골라 원래 모습으로 되돌린다. 처음부터 오염된 땅이었다면 평원이 된다. 넓은 땅을 되찾으려면 여러 송이를 심어야 한다."},
                {"pech", "2",
                 "They like precious things best. Give a pech something it truly values and it may befriend you, and trade from the curious things it carries. Such friendships rarely last: it tires of trading, and harm done to its kind ends it at once.\n<IMG>thaumicrekindled:textures/misc/research5.png:128:136:112:120:.75</IMG>",
                 "그중에서도 귀한 것을 가장 좋아한다. 페치가 정말 아끼는 것을 건네면 친구가 되어, 지니고 다니던 진기한 물건으로 거래에 응하기도 한다. 그런 우정은 오래가지 않는다. 언젠가 거래에 싫증을 내고, 제 동족에게 해를 끼치면 그 자리에서 끝난다.\n<IMG>thaumicrekindled:textures/misc/research5.png:128:136:112:120:.75</IMG>"},
                {"deconstructor", "2",
                 "Only one of those two can be learned from it, if either. The table works slowly, piece by piece, and the less there is in a thing, the poorer the chance that anything is made out at all. When something is, click the aspect the table shows to take a research point of it. Hoppers can feed the table from the sides and below.",
                 "그 둘 가운데 하나만 알아낼 수 있고, 둘 다 못 알아낼 수도 있다. 탁자는 하나씩 천천히 부수며, 담긴 상이 적을수록 무언가를 알아낼 확률도 낮다. 무언가를 알아내면 탁자에 떠오른 상을 눌러 그 상의 연구 점수를 한 점 얻는다. 깔때기로 옆과 아래에서 채울 수 있다."},
                {"prim_pearl", "2",
                 "Or perhaps it comes from somewhere that does not keep to the rules of magic as you have come to understand them. You cannot decide which is the more worrying. Whichever is true, it holds a vast and nearly limitless power, and it is time to put it to use.",
                 "아니면 지금 알고 있는 마법의 법칙을 따르지 않는 어딘가에서 왔을지도 모른다. 어느 쪽이 더 걱정스러운지 판가름할 수 없다. 어느 쪽이든 거의 끝없는 힘을 품고 있으니, 이제 쓸 때가 되었다."},
                {"void_metal", "2",
                 "The metal is unsettlingly slick and warm to the touch. Made into tools it cuts faster and hits harder than thaumium, and reaches what netherite reaches; made into plate it stops nearly what diamond stops. It wears quickly, but slowly mends itself while you carry it. It takes enchantment less readily than thaumium. Handle it with care: whatever it strikes is left weakened for a while. It is not the better metal; it is the metal for the one job that has to be done now.",
                 "이 금속은 섬뜩할 만큼 미끈하고 만지면 따뜻하다. 연장으로 만들면 타우미움보다 빠르게 깎고 세게 치며 네더라이트가 닿는 데까지 닿고, 갑옷으로 만들면 다이아몬드에 가깝게 막는다. 빨리 닳지만, 지니고 있으면 천천히 저절로 아문다. 마법부여는 타우미움보다 덜 받는다. 다룰 때는 조심하라. 이것에 맞은 것은 한동안 기운이 빠진다. 더 나은 금속이 아니라, 지금 당장 해야 하는 한 가지 일을 위한 금속이다."},
                {"plants", "2",
                 "<IMG>thaumicrekindled:textures/misc/research4.png:0:128:128:128:.6</IMG>\nSilverwood is rarer, and stranger. Its pale wood draws the aura and its leaves glow faintly for it, and its purifying nature keeps the unnatural away. About one tree in three hides a small aura node in its trunk, and for that alone a sapling is worth more than most treasure.",
                 "<IMG>thaumicrekindled:textures/misc/research4.png:0:128:128:128:.6</IMG>\n은빛나무는 더 드물고 더 기이하다. 창백한 나무가 오라를 끌어당겨 잎이 희미하게 빛나고, 정화하는 성질이 부자연스러운 것을 멀리한다. 세 그루에 한 그루꼴로 줄기 속에 작은 오라 노드를 품어, 묘목 하나가 웬만한 보물보다 값지다."},
                {"plants", "3",
                 "<IMG>thaumicrekindled:textures/misc/research4.png:128:0:128:128:.6</IMG>\nA pale flower that grows only in the shade of silverwood. Work a bloom at a crafting table and it gives up quicksilver, which much of alchemy cannot do without. Its dormant purifying nature can be woken in a crucible.\n<IMG>thaumicrekindled:textures/item/quicksilver.png:0:0:255:255:0.0625</IMG>",
                 "<IMG>thaumicrekindled:textures/misc/research4.png:128:0:128:128:.6</IMG>\n은빛나무 그늘에서만 자라는 창백한 꽃이다. 작업대에서 한 송이를 짓이기면 연금술에 없어서는 안 될 수은이 나온다. 제 안에 잠든 정화의 성질은 도가니에서 깨울 수 있다.\n<IMG>thaumicrekindled:textures/item/quicksilver.png:0:0:255:255:0.0625</IMG>"},
                {"plants", "4",
                 "<IMG>thaumicrekindled:textures/misc/research5.png:0:0:128:128:.6</IMG>\nCinderpearl grows only where the land is hottest, in deserts and the badlands, and it burns with an elemental fire of its own. Ground down at a crafting table it gives a powder no different from that of a blaze, which saves many a trip to the Nether.",
                 "<IMG>thaumicrekindled:textures/misc/research5.png:0:0:128:128:.6</IMG>\n재진주는 땅이 가장 뜨거운 곳, 사막과 악지에서만 자라며 저 스스로 원소의 불을 품고 탄다. 작업대에서 빻으면 블레이즈의 것과 다를 바 없는 가루가 나오니, 그것 하나 구하러 네더까지 가는 수고를 여러 번 덜어 준다."},
                {"plants", "5",
                 "<IMG>thaumicrekindled:textures/misc/research5.png:0:128:128:128:.6</IMG>\nIn magical forests a strange pod hangs under logs, ripening slowly through eight stages. A ripe pod usually gives two beans, else one; picked early it gives one, and too young, none. If the log above goes, the pod falls with it.",
                 "<IMG>thaumicrekindled:textures/misc/research5.png:0:128:128:128:.6</IMG>\n마법의 숲에서는 원목 밑면에 기묘한 꼬투리가 매달려 여덟 단계에 걸쳐 천천히 익는다. 익은 것은 대개 콩 두 알을, 아니면 한 알을 내고, 덜 익은 것은 한 알, 너무 어린 것은 아무것도 내지 않는다. 위의 원목이 사라지면 함께 떨어진다."},
                {"plants", "6",
                 "Each mana bean holds a single aspect of essentia. It can be eaten, though what it does to the eater is anybody's guess: some effect at random, and now and then a research point in its aspect. Set under a log in a magical forest, a bean grows a new pod, slowly. Wild pods almost always carry a primal aspect. Pods grown side by side take after one another once they are a few stages along, and two neighbours may ripen into the compound their aspects make together.\n<IMG>thaumicrekindled:textures/misc/research1.png:0:240:64:16:1</IMG>",
                 "마나 콩 한 알에는 에센시아의 상 하나가 들어 있다. 먹을 수도 있지만 먹은 사람에게 무슨 일이 생길지는 아무도 모른다. 아무 효과나 하나가 걸리고, 이따금 그 상의 연구 점수를 한 점 얻는다. 마법의 숲에서 원목 밑에 심으면 새 꼬투리가 천천히 자란다. 들에서 자란 꼬투리는 거의 언제나 원초 상을 지닌다. 나란히 자란 꼬투리들은 몇 단계 자라면 서로를 닮아 가고, 이웃한 둘이 그 상들이 함께 이루는 복합 상으로 익기도 한다.\n<IMG>thaumicrekindled:textures/misc/research1.png:0:240:64:16:1</IMG>"},
                {"crucible", "2",
                 "If you know a formula and the right essentia is floating in the water, drop in the one thing it calls for last, its catalyst. The catalyst draws the essentia it needs into itself, turns into something new, and the crucible throws it out. Whatever is left over stays in the water for next time. Each working also uses some of the water, so top the pot up now and then. Do not leave essentia sitting long. A compound slowly boils down into one of its two parts, and a primal simply boils away.",
                 "제법을 알고 물에 알맞은 에센시아가 떠 있다면, 그 제법이 마지막으로 부르는 하나, 곧 촉매를 떨어뜨린다. 촉매는 필요한 에센시아를 제 안으로 끌어들여 새것으로 바뀌고, 도가니가 그것을 밖으로 뱉어 낸다. 남은 에센시아는 다음을 위해 물에 그대로 남는다. 일할 때마다 물도 조금씩 줄어드니 이따금 다시 채워야 한다. 다만 에센시아를 오래 묵혀 두지는 마라. 복합 상은 천천히 끓어 두 부분 가운데 하나로 줄고, 원초 상은 그냥 끓어 없어진다."},
                {"crucible", "3",
                 "What boils away is not merely wasted. It fouls the air about the crucible, and flux gas and flux goo gather above and beside it. Overfilling the pot does the same: past a hundred points, the excess leaks out a point at a time. To empty the pot, crouch and use a wand on it; the water and everything in it are poured out, and much of the essentia goes into the air. Breaking the crucible does the same, so neither is a thing to do lightly. And anything living that stands in the boiling water will be scalded.",
                 "끓어 없어진 것은 그저 버려지는 데서 끝나지 않는다. 도가니 둘레의 공기를 더럽혀, 위와 옆으로 플럭스 기체와 플럭스 구스가 고인다. 너무 많이 채워도 마찬가지다. 백 점을 넘으면 넘친 만큼이 한 점씩 새어 나간다. 도가니를 비우려면 웅크린 채 완드를 대면 된다. 물과 그 안의 것이 모두 쏟아지고, 에센시아의 상당수가 공기 중으로 흩어진다. 도가니를 부숴도 마찬가지이니 어느 쪽이든 가볍게 할 일은 아니다. 끓는 물에 들어선 산 것은 데고 만다."},
                {"crucible", "4",
                 "A few workings are simple enough for anyone to manage, and their formulae follow. The first is the balanced shard: an ordinary vis shard steeped in the five primals it does not already hold, until it rings evenly with all six at once. Put a balanced shard in a furnace and it becomes salis mundus, of which more on the next page.",
                 "누구나 해낼 만큼 쉬운 일도 몇 가지 있으니, 그 제법은 뒤에 실었다. 첫째는 균형 조각이다. 흔한 비스 조각을 아직 지니지 않은 다섯 원초 상에 담가, 여섯 모두와 고르게 울리게 만든 것이다. 균형 조각을 화로에 구우면 살리스 문두스가 되는데, 다음 장에서 다룬다."},
                {"crucible", "5",
                 "Salis mundus is what a balanced shard becomes when the heat is more than it can stand and it bursts into a fine powder. The name means the salt of the world. It is a binder above all else: it holds together aspects that would otherwise have nothing to do with one another, and a great many of the formulae in this book ask for a pinch of it.",
                 "살리스 문두스는 균형 조각이 견딜 수 없는 열을 받아 고운 가루로 터져 나온 것이다. 이름은 '세상의 소금'이라는 뜻이다. 무엇보다 묶는 재료여서, 그대로라면 서로 아무 상관도 없을 상들을 한데 붙들어 맨다. 이 책에 실린 수많은 제법이 그것을 한 줌씩 요구한다."},
                {"tubes", "2",
                 "Tubes join onto jars, alembics and most other things that hold essentia. Nothing is pushed along them. Whatever wants essentia pulls on the tube beside it: a jar with room pulls steadily, a labelled one twice as hard, devices harder still. Each tube takes on the strongest pull beside it, a little weakened, and passes it on, and essentia moves one point at a time toward the stronger pull. Where pulls for two different aspects meet in one tube, it hisses and blows off steam, and carries nothing for a while.",
                 "관은 단지와 증류기를 비롯해 에센시아를 담는 것이라면 대개 이어진다. 관을 따라 무언가를 밀어 보내는 것은 없다. 에센시아를 바라는 것이 옆의 관을 당긴다. 비었거나 덜 찬 단지는 꾸준히 당기고, 라벨을 붙인 단지는 두 배로, 배고픈 장치는 그보다 더 세게 당긴다. 관은 저마다 곁에서 가장 센 당김을 조금 약하게 받아 다음으로 넘기고, 에센시아는 한 점씩 더 센 쪽으로 옮겨 간다. 서로 다른 상을 당기는 힘이 한 관에서 맞부딪히면, 관이 쉭 하고 김을 뿜으며 한동안 아무것도 나르지 않는다."},
                {"tubes", "3",
                 "The essentia valve is a length of tube with a handle on it. Turn the handle by hand and nothing passes until it is turned back; a redstone signal shuts it for as long as the signal lasts. Strike its middle with a wand to move the handle to another free side. The essentia resonator is for finding out why a network is not doing what you meant it to. Held to a vessel or a tube, it tells you what is inside, and how hard and for which aspect the side you touched is pulling.",
                 "에센시아 밸브는 손잡이가 달린 관 한 토막이다. 손으로 손잡이를 돌리면 되돌릴 때까지 아무것도 지나가지 못하고, 레드스톤 신호가 들어오면 신호가 이어지는 동안 닫힌다. 가운데를 완드로 치면 손잡이가 비어 있는 다른 면으로 옮겨 간다. 에센시아 공명기는 관 그물이 뜻대로 움직이지 않을 때 그 까닭을 찾는 도구다. 그릇이나 관에 대면 안에 무엇이 들었는지, 그리고 맞댄 면이 어떤 상을 얼마나 세게 당기는지 알려 준다."},
                {"tubes", "4",
                 "A tube links itself to whatever it is set beside. To part two neighbours, strike the arm between them with a wand; strike it again to join them. The cut is made on both sides at once, so a single blow is enough to keep two runs that happen to touch from mixing.",
                 "관은 옆에 놓인 것과 저절로 이어진다. 이웃한 둘을 떼어 놓으려면 그 사이의 팔을 완드로 치고, 다시 치면 이어진다. 끊는 일은 양쪽에서 한꺼번에 이루어지니, 우연히 맞닿은 두 줄기가 섞이지 않게 하는 데는 한 번이면 충분하다."},
                {"arcane_bore", "2",
                 "The right slot takes a pickaxe, any pickaxe at all. It wears a point for every block, and the bore stops while it has one left, so the sturdier it is the longer it lasts. What is worked into the pickaxe carries over too: between the two slots, force, efficiency, widening, treasure, fortune, silk touch and dowsing can all find their way into what it mines. Everything dug comes out of the base's nozzle, into a container if one stands there. Strike the base with a wand to turn the nozzle.",
                 "오른쪽 칸에는 곡괭이를 넣는다. 무엇이든 된다. 한 칸마다 한 점씩 닳고 한 점 남으면 굴착기가 멈추니, 튼튼한 것일수록 오래 간다. 곡괭이에 깃든 것도 함께 실리므로, 두 칸을 합쳐 힘, 효율, 넓히기, 보물, 행운, 섬세한 손길, 탐광이 모두 캐는 것에 들어갈 수 있다. 캔 것은 모두 받침의 주둥이로 나오고, 거기 상자가 있으면 상자로 들어간다. 받침을 완드로 치면 주둥이가 돈다."},
                {"arcane_bore", "3",
                 "Left to itself the bore digs slowly. Fed entropy, it digs four times as fast. Entropy essentia piped into the base does it a point at a time, each point good for the next twenty blocks. Entropy vis from a vis relay serves as well, a twentieth of a point for each block, drawn at up to a whole point a tick. The bore takes from the relays first and turns to its base only when they fall short.",
                 "그냥 두면 굴착기는 느리게 판다. 엔트로피를 먹이면 네 배 빨라진다. 받침에 관으로 엔트로피 에센시아를 넣으면 한 점마다 다음 스무 칸을 빠르게 판다. 비스 중계기에서 오는 엔트로피 비스도 같은 일을 한다. 한 칸에 이십분의 일 점씩 들고, 한 틱에 한 점까지 끌어 쓴다. 굴착기는 먼저 중계기에서 받고, 모자랄 때만 받침에 손을 뻗는다."},
                {"jar_label", "2",
                 "Crouch and touch a jar with an empty hand to pour it out. A jar that holds anything at all can take a jar label, which fixes it to that aspect for good: it refuses every other even after it runs dry, so a shelf can be laid out and left waiting to be filled. To take the label off, crouch and touch the labelled face with an empty hand. Mind which face you touch, since any other simply empties the jar.",
                 "웅크린 채 빈손으로 단지를 건드리면 쏟아 버린다. 무엇이든 조금이라도 담긴 단지에는 단지 라벨을 붙일 수 있다. 붙이면 그 상에 묶여서 바닥이 드러난 뒤에도 다른 것은 받지 않으니, 선반을 미리 늘어놓고 채워질 때까지 비워 둘 수 있다. 라벨을 떼려면 웅크린 채 빈손으로 라벨이 붙은 면을 건드린다. 다른 면을 건드리면 그냥 단지가 비워지니 어느 면인지 잘 보아야 한다."},
                {"jar_label", "3",
                 "A label can also be written before it is ever used. Put it in a crafting grid with a filled phial and it takes on that phial's aspect, and the phial comes back empty. A written label fixes even an empty jar to its aspect. Laid on a jar that already holds something, though, it is the contents that decide, and the label is rewritten to match. Put a written label in the grid by itself and it comes out blank again.",
                 "라벨은 붙이기 전에 미리 적어 둘 수도 있다. 채운 유리병과 함께 제작 칸에 넣으면 그 유리병의 상이 적히고, 유리병은 비워진 채 돌아온다. 적힌 라벨은 빈 단지도 그 상에 묶는다. 그러나 이미 무언가 담긴 단지에 붙이면 정하는 것은 안의 것이고, 라벨은 그에 맞게 고쳐 적힌다. 적힌 라벨만 제작 칸에 넣으면 다시 빈 라벨이 된다."},
                {"aspects", "2",
                 "The primal aspects are the simplest, and there are only six of them: aer, air; terra, earth; ignis, fire; aqua, water; ordo, order; and perditio, entropy. Everything else is built from these. A compound aspect is made of two others. The simplest join two primals, but compounds can be built on compounds, layer upon layer, until one aspect hides a long chain beneath it. Victus, life, is the plainest example: terra and aqua together.",
                 "원초 상은 가장 단순한 상이고, 여섯뿐이다. 아에르(공기), 테라(흙), 이그니스(불), 아쿠아(물), 오르도(질서), 페르디티오(엔트로피). 나머지는 모두 이것들로 지어진다. 복합 상은 다른 두 상으로 이루어진다. 가장 단순한 것은 원초 상 둘이 합쳐진 것이지만, 복합 상 위에 다시 복합 상이 겹겹이 쌓여 상 하나 아래에 긴 사슬이 숨어 있기도 하다. 가장 쉬운 예가 빅투스(생명)로, 테라와 아쿠아가 만난 것이다."},
                {"aspects", "3",
                 "Hover over an item and hold sneak to see its aspects and how much of each it holds. Until you have scanned the thing, they stay unknown. An aspect drawn out of its object and purified is called vis, and it is valuable both for making things and for research. Vis is mostly carried in wands; kept as a liquid instead, it is essentia. To work out what you have found, set scribing tools down on a table, and it becomes a research table.",
                 "아이템 위에 커서를 올리고 웅크리기 키를 누르고 있으면 그것이 지닌 상과 각각의 양이 보인다. 먼저 살펴보기 전까지는 알 수 없는 상으로 남는다. 사물에서 떼어 내 정제한 상을 비스라 하는데, 물건을 만드는 데에도 연구에도 귀하게 쓰인다. 비스는 대개 완드에 담아 다니고, 액체로 담아 두면 에센시아라 부른다. 알아낸 것을 연구하려면 탁자에 필기구를 올려 두어라. 연구 탁자가 된다."},
                {"basic_thaumaturgy", "2",
                 "Sneak, and the dial shows exact figures; hold shift over the wand, and it lists how much of each primal it spends. Every wand is a rod with a cap at each end. The caps let vis in and out; the rod decides how much of it will sit still. Better rods and caps lie further on in your studies. Only the plainest wand can be put together at a crafting table. Every other must be made at the arcane worktable, at a cost in vis. The plain wand is ordinary wood and iron, and both are poor stuff for working magic.",
                 "웅크리면 눈금판에 정확한 수가 뜨고, 완드 위에서 Shift를 누르고 있으면 원초 상마다 얼마를 치르는지 보인다. 완드는 모두 양 끝에 캡을 씌운 막대다. 캡은 비스가 드나드는 문이고, 막대는 얼마나 머무를지를 정한다. 더 나은 막대와 캡은 연구를 더 하다 보면 나온다. 작업대에서 짤 수 있는 것은 가장 수수한 완드뿐이고, 나머지는 모두 비전 작업대에서 비스를 치르고 만든다. 수수한 완드는 평범한 나무와 쇠로 되어 있는데, 둘 다 마법을 다루기에는 변변찮은 재료다."},
                {"rod_greatwood_staff", "2",
                 "A greatwood staff core holds a hundred and twenty-five of each primal, two and a half times what a greatwood wand can. A focus fitted to a staff works just as it would on a wand, and costs the same. A core is not yet a staff, however: like a wand rod, it wants a cap at either end before it is any use.",
                 "거대나무 지팡이 심은 원초 상마다 125를 담는다. 거대나무 완드의 두 배 반이다. 지팡이에 끼운 포커스는 완드에서와 똑같이 일하고, 값도 같다. 다만 심만으로는 아직 지팡이가 아니다. 완드 막대처럼 양 끝에 캡을 씌워야 쓸모가 생긴다."},
                {"focal_manipulation", "2",
                 "and each rank costs twice the vis of the one before. Which improvements are offered depends on the focus and on how deep the rank is. Some can be taken again and again, at any rank; others appear only at a certain depth, or once something else has been taken lower down. The shallow ranks give a focus more of what it already does, and the deep ones can turn it into something else. Nothing taken can ever be taken out again, so choose with care.",
                 "등급이 하나 오를 때마다 비스 값은 두 배가 된다. 어떤 개량이 올라오는지는 포커스와 등급의 깊이에 달렸다. 어떤 것은 어느 등급에서든 몇 번이고 거듭 고를 수 있고, 어떤 것은 정해진 깊이에서만, 혹은 낮은 등급에서 다른 것을 먼저 골랐을 때만 나타난다. 얕은 등급은 본래 하던 일을 더 하게 해 주고, 깊은 등급은 아예 다른 것으로 바꾸기도 한다. 한번 새긴 것은 다시 뺄 수 없으니 신중히 골라야 한다."},
                {"bellows", "2",
                 "Set against an ordinary furnace, they hurry what is in it by half again. Set against an alchemical furnace from the side or the back, each cuts the time it takes to boil anything down by an eighth, three at most. They pump for as long as nothing stops them, and a redstone signal does. They blow the way you were looking when you put them down; crouch as you place them to turn them round.",
                 "보통 화로에 대면 굽는 것을 절반만큼 더 빨리 굽는다. 연금 화로 옆이나 뒤에 대면 하나마다 끓여 내는 시간을 팔분의 일씩 줄인다. 셋까지다. 무엇이 막기 전까지 계속 불고, 레드스톤 신호가 막는다. 놓을 때 바라보던 쪽으로 분다. 웅크리고 놓으면 반대로 놓인다."},
                {"runic_augmentation", "2",
                 "It grows dear quickly. A diamond goes round the altar with salis mundus, one more salis mundus for every point the piece already holds, and the essentia doubles with every point. Pieces that carry a shield of their own, such as a ring of runic shielding, are priced on the shield they already hold, so adding to them is costly from the very first point.",
                 "값은 금세 비싸진다. 제단 둘레에 다이아몬드와 살리스 문두스를 놓되 이미 든 보호막마다 살리스 문두스를 하나씩 더 놓고, 에센시아는 1마다 두 배가 된다. 룬 보호막 반지처럼 처음부터 보호막을 지닌 물건은 이미 든 보호막을 기준으로 값이 매겨지니, 첫 1부터 값이 비싸다."},
                {"arcane_lamp", "2",
                 "Set beside the base of an arcane bore, the lamp takes on a second task. As the bore works, the lamp scatters lights along the tunnel it is cutting, so the passage behind the digging face does not stay dark. It need only stand against one side of the base.",
                 "비전 굴착기 받침 옆에 놓으면 램프는 두 번째 일을 맡는다. 굴착기가 일하는 동안 파 들어가는 굴을 따라 빛을 흩뿌려, 파는 자리 뒤의 통로가 어둡게 남지 않게 한다. 받침의 한쪽 옆면에 붙어 있기만 하면 된다."},
                {"elemental_shovel", "2",
                 "While it is in hand, an outline shows where its blocks would go. The change tool setting key turns the square: laid flat against the face struck, or standing out from it upright or on its side. Every block laid costs the shovel a point of wear. Crouch while using it and all of this is set aside; it is only a shovel.",
                 "손에 들고 있으면 블록이 놓일 자리가 윤곽으로 보인다. 도구 설정 바꾸기 키로 네모가 서는 방향을 바꾼다. 친 면에 납작하게 붙이거나, 면에서 튀어나오게 세로로 혹은 가로로 세운다. 블록 하나를 깔 때마다 삽이 한 점씩 닳는다. 웅크리고 쓰면 이 모든 것이 멈추고 그냥 삽이 된다."},
                {"distil_essentia", "2",
                 "To sort the slurry out, set an arcane alembic on top of the furnace. Every two seconds the slurry rises into it, and the alembic catches it one aspect at a time. Up to five alembics can be stacked over a single furnace, each holding an aspect of its own: each one already holding something gets a point of it, and the lowest empty one a point of something else. Alumentum burned in the furnace sends the slurry up twice as often. Draw the essentia off with a phial, with a jar held against the alembic, or by tube.",
                 "슬러리를 가르려면 연금 화로 위에 비전 증류기를 올린다. 2초마다 슬러리 한 점이 그리로 올라오고, 증류기가 그것을 상 하나씩 받아 낸다. 화로 하나 위에 증류기를 다섯까지 쌓을 수 있고, 저마다 제 상을 하나씩 담는다. 이미 무언가 담은 증류기는 저마다 제 상을 한 점씩 받고, 가장 아래의 빈 증류기는 다른 상을 한 점 받는다. 화로에서 알루멘툼을 때면 슬러리가 두 배 자주 올라간다. 에센시아는 유리병으로, 증류기에 단지를 대서, 혹은 관으로 뽑아낸다."},
                {"enchant", "2",
                 "Every two seconds, while the item is worn or sits in the hotbar, repair mends a point of wear at its first level and two at its second. It goes only on the tools, weapons and armour of thaumaturgy, and it will not go together with unbreaking.",
                 "물건을 입고 있거나 핫바에 두면 수리는 2초마다 1단계에서 한 점, 2단계에서 두 점씩 고친다. 마법학의 도구·무기·갑옷에만 붙고, 내구성과는 함께 붙지 않는다."},
                {"eldritch_major", "2",
                 "<IMG>thaumicrekindled:textures/misc/eldritchajor2.png:0:0:255:255:.5</IMG>\nThese lines are not in your hand, and you do not remember holding the pen. You will not read them again.",
                 "<IMG>thaumicrekindled:textures/misc/eldritchajor2.png:0:0:255:255:.5</IMG>\n이 줄은 당신의 글씨가 아니다. 잉크는 세 장을 뚫고 배어 나왔고, 펜을 쥔 기억은 없다. 다시는 읽지 않을 것이다."},
                {"adv_alchemy_furnace", "2",
                 "It burns no fuel. Fire vis from a vis relay heats it, entropy vis tears apart whatever falls in almost at once, and water vis keeps the slurry from settling. It draws fire vis even when idle, but entropy and water go only on what it melts. Ring an alchemical furnace with eight advanced constructs, top it with alchemical constructs on the edges and alembics on the corners, and strike it with a wand. Toss items in from above; tubes draw essentia from the middle construct of each lower side.",
                 "연료는 때지 않는다. 비스 중계기에서 오는 불 비스로 달궈지고, 엔트로피 비스는 떨어진 것을 거의 곧바로 부수며, 물 비스는 슬러리가 가라앉지 않게 휘젓는다. 놀 때도 불 비스는 끌어가지만, 엔트로피와 물은 녹일 때만 쓴다. 연금 화로를 고급 구조체 여덟 개로 둘러싸고, 위층 모서리 가운데에는 연금술 구조체를, 꼭짓점에는 비전 증류기를 올린 뒤 완드로 친다. 위에서 물건을 던져 넣고, 에센시아는 아래층 네 옆면 가운데의 구조체에서 관으로 뽑는다."},
                {"essentia_reservoir", "2",
                 "Like a jar it opens on one face only, and a tube must meet it there. It is placed facing the block it was set against; striking it with a wand turns the opening to the far side of the face struck, or to the struck face if you sneak. It cannot be filled or emptied by hand, only by tube, and jars on the same line draw from it before it draws from them. A comparator beside it reads how full it is. Breaking a full one is a poor idea: everything inside escapes at once as flux.",
                 "단지처럼 열린 면은 하나뿐이고, 관은 그 면으로만 닿는다. 놓을 때는 맞댄 블록 쪽을 향하며, 완드로 치면 친 면의 반대쪽으로, 웅크리고 치면 친 면 쪽으로 입구가 돌아간다. 손으로 채우거나 비울 수는 없고 관으로만 닿으며, 같은 줄의 단지는 저장고가 단지에서 끌어오기 전에 먼저 저장고에서 끌어간다. 비교기를 옆에 두면 얼마나 찼는지 읽을 수 있다. 가득 찬 것을 부수는 것은 나쁜 생각이다. 안에 든 것이 한꺼번에 플럭스가 되어 터져 나온다."},
                {"vis_power", "2",
                 "This is more dangerous than it sounds, and the node must be held still throughout. Set a node stabilizer beneath it and put a Node Transducer directly on top of it. Give the transducer a redstone signal and it begins to work the node open. For close to a minute lightning crackles between them as the node is bled of all it held. Keep the signal on until it is done; if it lapses, the work slips back as fast as it went forward. A stabilizer that is itself given a signal does not count.",
                 "말처럼 간단하지 않고 생각보다 위험하며, 그동안 노드를 줄곧 붙잡아 두어야 한다. 노드 아래에 노드 안정기를 두고, 노드 바로 위에 노드 변환기를 얹는다. 변환기에 레드스톤 신호를 주면 노드를 벌리기 시작한다. 1분 가까이 둘 사이에 번개가 튀고, 그동안 노드는 담고 있던 것을 모두 빼앗긴다. 끝날 때까지 신호를 끊지 마라. 끊기면 쌓인 일이 쌓인 만큼 빠르게 무너진다. 안정기 자체에 신호가 들어가 있으면 안정기로 치지 않는다."},
                {"vis_power", "3",
                 "When the transducer is done the node is energized, and from then on stabilizer and transducer must both stay put: take either away and the node bursts into flux. An energized node keeps no store, and a wand gets nothing from it. Instead, every tick it puts out a little of each primal it was made of, counted in hundredths of a vis. To carry it you need vis relays. Any number may sit within eight blocks of the node, each passing what it gets to relays within eight blocks of itself.",
                 "변환기가 일을 마치면 노드는 활성화된 노드가 된다. 그때부터 안정기와 변환기는 둘 다 그 자리에 있어야 한다. 어느 하나라도 치우면 노드는 플럭스로 터져 버린다. 활성화된 노드는 아무것도 쌓아 두지 않는다. 완드로도, 보통 방식으로 비스를 끌어가는 다른 무엇으로도 얻을 것이 없다. 대신 매 틱마다 자신을 이루던 원초 상을 백분의 일 비스 단위로 조금씩 내놓는다. 이것을 어디로든 나르려면 비스 중계기가 있어야 한다. 노드에서 여덟 칸 안에 몇 개든 둘 수 있고, 중계기마다 받은 것을 제 여덟 칸 안의 다른 중계기로 넘긴다."},
                {"vis_power", "4",
                 "Relays make a net that carries vis to whatever is built to drink from one, the infernal furnace among them. It branches like a tree. Each relay takes from exactly one source, the node or another relay, but may feed as many relays as hang from it. A relay can be tuned to one primal: use a vis shard on it, or strike it with a wand to step through them. A tuned relay still carries every kind of vis, but links only with relays that are untuned or tuned alike. The same shard again, or a balanced one, clears it.",
                 "그렇게 늘어놓은 중계기는 비스를 마시도록 만들어진 것까지 비스를 나르는 망이 된다. 지옥의 화로도 그런 것 가운데 하나다. 망은 나뭇가지처럼 갈라진다. 중계기 하나는 노드든 다른 중계기든 꼭 한 곳에서만 받지만, 거기 매달린 중계기라면 몇이든 먹여 줄 수 있다. 중계기는 원초 상 하나에 맞출 수도 있다. 비스 조각을 대거나, 완드로 쳐서 차례로 바꾼다. 맞춰진 중계기도 모든 비스를 나르지만, 맞추지 않은 것이나 같은 상에 맞춘 것하고만 이어진다. 같은 조각을 다시 대거나 균형 조각을 대면 풀린다."},
                {"vis_power", "5",
                 "What a node gives each tick is fixed, and less than you might hope: roughly the square root of what it held of each primal, so a node four times as rich gives only twice as much. A bright node does better, a pale or fading one worse. Hang too many hungry things from one node and some will go short.\nThe change can be undone. Cut the signal to the transducer and over the next minute or so the node settles back into an ordinary one. It comes back empty and must fill again from nothing.",
                 "노드가 매 틱 내놓는 양은 정해져 있고, 바라는 것보다 적다. 대략 원초 상마다 담고 있던 양의 제곱근이어서, 네 배 풍부한 노드도 두 배밖에 내지 못한다. 밝은 노드는 더 내고, 흐리거나 사그라드는 노드는 덜 낸다. 노드 하나에 굶주린 것을 너무 많이 매달면 어딘가는 모자라게 된다.\n되돌릴 수도 있다. 변환기의 신호를 끊으면 1분쯤에 걸쳐 노드가 평범한 노드로 가라앉는다. 돌아온 노드에는 아무것도 남아 있지 않아서 처음부터 다시 채워야 한다."},
                {"infusion", "2",
                 "The matrix works only as part of an altar. Set it two blocks above an arcane pedestal, with two-high columns of arcane stone at the four corners round it and the spaces between left empty. The middle pedestal takes the object to be infused. More pedestals set round the altar, up to eight blocks out, hold the components, and the essentia comes from warded jars within twelve blocks. Then strike the matrix with a wand. First the essentia is drawn in, a point at a time, along threads you can see.",
                 "결계는 제단의 일부로만 일한다. 비전 받침대 두 칸 위에 결계를 두고, 받침대 둘레 네 귀퉁이에 신비한 돌을 두 칸 높이로 쌓으며, 그 사이 칸은 비워 둔다. 가운데 받침대에는 주입할 물건을 올린다. 제단 둘레로 여덟 칸 안에 받침대를 더 놓아 재료를 올리고, 에센시아는 열두 칸 안의 봉인된 단지에서 끌어온다. 모두 갖추어지면 결계를 완드로 친다. 먼저 에센시아가 눈에 보이는 실을 따라 한 점씩 끌려 들어온다."},
                {"infusion", "3",
                 "If the jars run short the work stalls and waits for more, and a stalled infusion, as the next pages explain, is a thing to avoid. Once the last of the essentia is in, the components are taken one by one, each pedestal giving up what lies on it. Only when the last of them is gone does the object on the middle pedestal change. Remove that object first and the working fails.\nInfusion forces a great deal of power into one thing, and power of that kind does not always go where it is sent.",
                 "단지가 모자라면 작업은 멈춰 서서 더 들어오기를 기다린다. 뒤에서 말하겠지만 멈춘 주입은 피해야 할 일이다. 에센시아가 다 들어가면 재료를 하나씩 거두어, 받침대마다 올린 것을 내놓게 한다. 마지막 것까지 사라져야 가운데 받침대 위의 물건이 바뀐다. 그 전에 그 물건을 치우면 작업은 실패한다.\n주입은 엄청난 힘을 물건 하나에 억지로 밀어 넣는 일이고, 그런 힘이 늘 보낸 곳으로만 가지는 않는다."},
                {"infusion", "4",
                 "Most often a component is flung off its pedestal, at times with a splash of flux goo or gas. Worse can follow: lightning, sickness, warp, a small blast, a component lost. The longer a working drags on for want of essentia or a component, the shakier it grows and the more it asks. Steadiness begins with balance. Every pedestal unsettles the altar unless its match stands mirrored across the matrix, and loads should match: a laden one facing a bare one leaves some unrest.",
                 "흔한 것은 재료가 받침대에서 튕겨 나가는 일이고, 때로는 플럭스 구스가 튀거나 플럭스 기체가 피어오른다. 더 나쁜 일도 있다. 가까이 선 사람에게 번개가 튀고, 병이나 뒤틀림이 들러붙고, 작은 폭발이 일거나, 재료가 아예 사라진다. 에센시아가 모자라거나 재료가 빠져 작업이 늘어질수록 제단은 더 흔들리고 요구하는 것도 늘어난다. 안정은 균형에서 시작한다. 받침대는 결계를 사이에 두고 맞은편에 같은 받침대가 없으면 모두 제단을 흔든다. 올린 것도 맞추는 것이 좋다. 찬 받침대가 빈 받침대를 마주 보면 흔들림이 조금 남는다."},
                {"infusion", "5",
                 "Candles, skulls and crystals in mirrored pairs near the altar steady the work. Dark workings leave warp.\n<IMG>thaumicrekindled:textures/misc/research5.png:128:0:128:136:1</IMG>",
                 "마지막으로 양초, 해골, 결정 덩이를 열두 칸 안에 마주 보는 짝으로 두면 작업이 안정된다. 어두운 작업은 뒤틀림을 남긴다.\n<IMG>thaumicrekindled:textures/misc/research5.png:128:0:128:136:1</IMG>"},
                {"warded_arcana", "2",
                 "Give the linked key to someone else. Whoever uses it on the door after that may open it for good, though they still cannot take the door down or let anyone else in. Keys are spent when they are used. A gold key is linked in the same way and grants a little more: its holder may also cut iron keys for the door in turn. Only the door's owner can link a gold key, and even gold access does not let anyone but the owner lift the door with a wand.",
                 "이어진 열쇠를 다른 사람에게 건넨다. 그 뒤로 그 열쇠를 문에 쓴 사람은 언제든 문을 열 수 있지만, 문을 거두거나 다른 누군가를 들일 수는 없다. 열쇠는 쓰면 사라진다. 비전 금 열쇠도 같은 식으로 잇는데, 조금 더 많은 것을 준다. 받은 사람이 그 문의 철 열쇠를 다시 깎을 수 있게 된다. 금 열쇠를 이을 수 있는 것은 문 주인뿐이고, 금 열쇠로 들어온 사람이라도 완드로 문을 거둘 수는 없다. 그것은 주인만의 일이다."},
                {"warded_arcana", "3",
                 "The arcane pressure plate is warded the same way and keyed the same way, and only its owner can lift it. Its owner, or anyone holding gold access, can cycle it through three settings: it triggers on everything, on everything except its own people, or on its own people alone. Set beside an arcane door, it opens the door when pressed and shuts it when let up, so long as the plate belongs to someone the door would let in. So a door can open for you and stay shut for everyone else.",
                 "비전 압력판도 똑같이 지켜지고 똑같이 열쇠를 받으며, 주인만 거둘 수 있다. 주인이나 금 열쇠로 들어온 사람이 누르면 세 가지 설정이 돌아간다. 무엇에나 눌리거나, 제 사람만 빼고 눌리거나, 제 사람에게만 눌린다. 비전 문 옆에 두면 눌릴 때 문이 열리고 떼면 닫힌다. 다만 판의 주인이 그 문이 들여 주는 사람이어야 한다. 그러니 문이 나에게만 열리고 다른 이에게는 닫혀 있게 할 수 있다."},
                {"warded_arcana", "4",
                 "Warded glass is only there to be looked through, but like everything else that is warded, no one but whoever placed it can break it. Keys do nothing for it; there is nothing to let anyone into.\nOne more thing holds for every warded block alike. An ender pearl thrown near one is torn apart before it lands, so a warded wall cannot be crossed by throwing yourself over it.",
                 "결계 유리는 내다보는 것 말고는 쓸모가 없지만, 결계가 걸린 다른 것들처럼 놓은 사람이 아니면 누구도 깨지 못한다. 열쇠는 소용없다. 들여보낼 곳이 없기 때문이다.\n결계가 걸린 블록이라면 무엇이든 하나 더 지키는 것이 있다. 가까이에 던진 엔더 진주는 떨어지기도 전에 찢겨 나가니, 결계 벽을 진주로 넘어갈 수는 없다."},
                {"mirror", "2",
                 "That links the two. Put the second up wherever the far end should open, and from then on what goes into either comes out of the face of the other. A pair is two and only two: while both are up and working, neither can be linked to a third. A mirror that is taken down remembers its partner, so either end can be moved and put up again elsewhere without being linked anew. While one of them is down, the one still hanging may be paired with a fresh mirror instead.",
                 "그러면 둘이 이어진다. 둘째 거울을 반대쪽 끝이 열릴 곳에 걸면, 그때부터 어느 쪽에 넣은 것이든 다른 쪽 거울 면으로 나온다. 짝은 둘뿐이다. 둘 다 걸려 일하는 동안에는 어느 쪽도 셋째 거울과 이을 수 없다. 떼어 낸 거울은 제 짝을 기억하므로, 어느 쪽 끝이든 옮겨서 다른 곳에 다시 걸어도 새로 이을 필요가 없다. 한쪽이 떼어져 있는 동안에는 걸려 있는 쪽을 새 거울과 짝지을 수도 있다."},
                {"mirror", "3",
                 "Every item that crosses puts a strain on the glass of both mirrors, and a pair that carries a great deal is left unsettled. Sent in a rush, items wait on the far side and come out one at a time. The strain eases by itself as time passes, a little every few seconds. It eases much faster if order can reach the mirror: set a vis relay nearby, on a net fed by a node with order in it, and the mirror draws what it needs to calm both ends.",
                 "물건이 건널 때마다 두 거울의 유리에 부담이 가고, 많이 나른 짝은 흔들린 채로 남는다. 한꺼번에 몰아 보낸 물건은 건너편에서 기다렸다가 하나씩 나온다. 부담은 시간이 지나면 저절로 풀려, 몇 초마다 조금씩 가라앉는다. 질서가 거울에 닿으면 훨씬 빨리 풀린다. 질서를 품은 노드가 먹이는 망에 비스 중계기를 하나 거울 가까이 두면, 거울은 양쪽 끝을 가라앉히는 데 필요한 만큼 끌어간다."},
                {"infusion_enchantment", "2",
                 "The essentia is only part of the price. Some of it is life, and the matrix takes that as levels of experience from whoever stands near, one at a time and not quite painlessly. If nobody near has any to give, the essentia it wants creeps up while it waits. The costs in the recipes below are for the first level. Repeat the working for each further level, up to the highest allowed. Each level costs its number times the first, in essentia and experience alike: twice for the second, three times for the third.",
                 "에센시아는 값의 일부일 뿐이다. 나머지는 생기이고, 결계는 그것을 가까이 선 사람의 경험치에서 한 단계씩, 그리 아프지 않게만은 아니게 거둬 간다. 가까이 줄 사람이 없으면 기다리는 동안 원하는 에센시아가 자꾸 늘어난다. 뒤에 이어지는 레시피의 값은 첫 단계의 것이다. 다음 단계를 원하면 작업을 다시 하면 되고, 그 마법의 가장 높은 단계까지 할 수 있다. 단계마다 첫 단계 값에 그 단계 수를 곱한 만큼이 든다. 에센시아도 경험치도 같아서, 둘째 단계는 두 배, 셋째 단계는 세 배다."},
                {"infusion_enchantment", "3",
                 "Whatever else the tool carries makes it dearer: a tenth more for each level of any other enchantment, so a pick with Efficiency IV pays four tenths extra. Every two levels already on it also make the altar less steady. What will not sit together on a table will not sit together here either. Only a single tool, weapon or armour piece that wears with use will take one. Two workings come with the art that no table offers: haste, for the feet, and repair, which slowly undoes wear.",
                 "도구에 이미 붙은 다른 것도 값을 올린다. 다른 마법의 단계마다 십분의 일씩 더 들어서, 효율 IV가 붙은 곡괭이는 무엇을 새로 붙이든 십분의 사를 더 치른다. 종류를 가리지 않고 이미 붙은 단계 둘마다 제단도 그만큼 불안해진다. 부여대에서 함께 붙지 않는 것은 여기서도 함께 붙지 않는다. 쓰면 닳는 도구나 무기, 갑옷 한 점만 마법을 받는다. 부여대가 내놓지 않는 둘도 이 기술과 함께 딸려 온다. 발을 재게 하는 서두름, 그리고 닳은 것을 천천히 되돌리는 수리다."},
                {"thaumatorium", "2",
                 "Stand two alchemical constructs on a crucible and work them with a wand, from the side the device should face. Opened, it has one slot for the catalyst. Once a catalyst is in, the recipes you know that it finishes are offered beside it, and you choose among them. Below runs the essentia it will need, in the order it will take it, with bars that fill as it works. What it makes comes out of its face: into a container set there if there is one, onto the ground if not. A redstone signal stops it.",
                 "도가니 위에 연금술 구조체 둘을 세우고, 장치가 바라볼 쪽에서 완드로 다룬다. 열어 보면 촉매를 넣는 칸이 하나 있다. 촉매를 넣으면 그 옆에 그 촉매로 마무리되는 알고 있는 레시피가 나타나고, 그중에서 고른다. 아래에는 필요한 에센시아가 들어갈 차례대로 늘어서고, 일하는 동안 막대가 차오른다. 만든 것은 앞면으로 나온다. 거기에 상자가 있으면 상자로, 없으면 바닥으로. 레드스톤 신호가 들어오면 멈춘다."},
                {"thaumatorium", "3",
                 "On its own a Thaumatorium keeps only one recipe in mind at a time. Fix a mnemonic matrix to it, facing in, and it can keep two more; every further matrix adds another two. They may go on any side but the front, against either half of the device, or on its top. That makes seven places in all, and with every one of them filled it holds fifteen recipes.",
                 "타우마토리움은 혼자서는 레시피를 한 번에 하나만 기억한다. 기억 행렬을 안쪽을 보게 붙이면 둘을 더 기억하고, 행렬이 하나 늘 때마다 둘씩 더 는다. 앞면을 뺀 어느 옆면에든, 장치의 위아래 어느 칸에든 붙일 수 있고, 꼭대기에도 붙일 수 있다. 모두 일곱 자리이고, 다 채우면 레시피를 열다섯 가지 기억한다."},
                {"warp", "2",
                 "Warp makes itself felt in fits. It may be a moment's dimmed sight, a hunger that will not be fed, the sun turning hostile, or things seen that are not there. Some of these are more than they seem. The whispers now and then carry real knowledge, and you come away having learned something. And some of what you take for visions is solid enough to bite. The more warp you carry, the harder the fits land. It is not only the work that warps you: some things do it merely by being worn or held.",
                 "뒤틀림은 발작처럼 드러난다. 잠깐 눈앞이 흐려지거나, 채워지지 않는 허기가 들거나, 햇빛이 적대적으로 변하거나, 없는 것이 보인다. 그중 어떤 것은 보이는 것 이상이다. 속삭임은 가끔 진짜 앎을 실어 와서, 무언가를 배운 채로 정신이 돌아온다. 그리고 환영이라 여긴 것 가운데 어떤 것은 물어뜯을 만큼 단단하다. 지닌 뒤틀림이 클수록 발작은 더 세게 덮친다. 작업만 사람을 뒤트는 것도 아니다. 걸치거나 손에 들고 있기만 해도 뒤틀림을 얹는 물건이 있다."},
                {"warp", "3",
                 "If warp is magic gone wrong in the mind, flux is the same thing loose in the world. It takes three forms: a goo, a gas and a sickness. The first two are mostly the leavings of careless work. Goo left alone thins and gives off gas, and gas rises and spends itself on whoever breathes it; deep pools may stir into slimes. Touch either and you risk the third form, flux flu. It does no harm itself, but while it lasts vis will not gather to your will, and wands spend a tenth more for each degree of it.",
                 "뒤틀림이 정신 속에서 어긋난 마법이라면, 플럭스는 세상에 풀려난 같은 것이다. 플럭스는 세 가지로 나타난다. 구스와 기체, 그리고 병이다. 앞의 둘은 대개 함부로 한 작업의 찌꺼기다. 구스는 내버려 두면 묽어지며 기체를 내고, 기체는 피어올라 들이마신 이에게 스며들며 사라진다. 다만 깊이 고인 구스는 슬라임이 되어 꿈틀대기도 한다. 어느 쪽이든 닿으면 세 번째인 플럭스 감기에 걸리기 쉽다. 그 자체로 해롭지는 않지만, 앓는 동안에는 비스가 뜻대로 모이지 않아 완드가 한 단계마다 십분의 일씩 더 쓴다."},
                {"vis_amulet", "2",
                 "It serves better as a store for the things that draw on vis by themselves: what runic shielding and repair ask for is taken from the amulet before any wand. It does not fill from a node. Set it in a wand recharge pedestal, or simply wear it near a vis relay, and it tops itself up from the net. The vis stone sometimes found holds a tenth as much.",
                 "오히려 스스로 비스를 쓰는 것들의 저장고로 더 쓸모 있다. 룬 보호막과 수리가 요구하는 비스는 어느 완드보다 먼저 이 부적에서 나간다. 노드에서는 차지 않는다. 완드 재충전 받침대에 올려 두거나, 그저 비스 중계기 곁에서 걸고 있으면 망에서 저절로 찬다. 가끔 발견되는 비스 돌은 그 10분의 1을 담는다."},
                {"pave_ward", "2",
                 "The runes over a paving stone of warding tell you how it stands. Purple means it is at work, holding something back at that very moment. Blue means a redstone signal has switched it off. Red means something stands where its ward should be: there is a gap in the wall, and the line can be crossed there until whatever it is has been cleared away.",
                 "수호의 포석 위의 룬이 상태를 알려 준다. 보라색은 지금 이 순간 무언가를 막아서고 있다는 뜻이다. 파란색은 레드스톤 신호로 꺼져 있다는 뜻이다. 빨간색은 결계가 설 자리에 무언가 들어서 있다는 뜻이다. 벽에 틈이 생겼으니, 그것을 치울 때까지는 그 자리로 줄을 넘을 수 있다."},
                {"ench_fabric", "2",
                 "Cloth that remembers a working sits between a wand and the air it draws from, and every price the wand is asked comes down a little: two parts in a hundred at the chest and at the legs, one at the feet. There is no hood. A head wants something else on it, and the robe was never cut for one. Like leather, the cloth takes dye.",
                 "걸린 것을 기억하는 천은 완드와 완드가 길어 올리는 공기 사이에 놓이고, 완드가 치르는 모든 값이 조금씩 내려간다. 가슴과 다리에서 백분의 이, 발에서 백분의 일. 두건은 없다. 머리에는 쓸 것이 따로 있고, 이 로브는 애초에 머리 몫을 재고 자른 것이 아니다. 천은 가죽처럼 물감을 받는다."},
                {"hover_harness", "2",
                 "While it is on, it burns energy without pause, and when the jar runs dry it switches itself off. A harness enchanted with haste carries you faster through the air, and digging in flight is no slower than digging with your feet on the ground. Worn with a thaumostatic girdle it flies faster still, but a point lasts under fifteen seconds. It also takes a little off what wands spend, and more off air. Even switched off, it softens a fall.",
                 "켜져 있는 동안에는 에너지를 쉼 없이 태우고, 단지가 바닥나면 저절로 꺼진다. 서두름을 부여한 하네스는 공중에서 더 빨리 나아가고, 날면서 캐도 땅을 딛고 캘 때보다 느리지 않다. 타우모스태틱 허리띠를 함께 차면 더 빨리 날지만 한 점이 15초를 못 간다. 완드가 쓰는 비스도 조금 덜어 주고, 공기는 더 덜어 준다. 꺼져 있어도 떨어질 때 충격을 줄여 준다."},
                {"elemental_axe", "2",
                 "Whatever it fells this way drifts to whoever felled it, so there is no walking about after the wood. Hold the axe up, keeping use pressed, and it draws in every loose thing lying within ten blocks, wood or not. Crouch, and all of this stops: crouching, it is an ordinary axe and nothing more.",
                 "이렇게 벤 것은 벤 사람에게로 떠서 흘러오니, 나무를 주우러 돌아다닐 일이 없다. 사용 키를 누른 채 도끼를 들고 있으면, 나무든 아니든 열 칸 안에 떨어진 것을 모두 끌어온다. 웅크리면 이 모든 것이 멈춘다. 웅크린 채로는 그냥 도끼일 뿐이다."},
                {"armor_fortress", "2",
                 "The pieces were made to be worn together: the more of the three you wear, the less any one blow gets through. Falling does not wear the plate at all; whatever the ground does to the wearer, it does nothing to the steel. A mask worked onto the helm does more than look. The grinning devil keeps the worst of warp at bay, the angry ghost withers what strikes its wearer, and the sipping fiend drinks a little life from whatever its wearer strikes.",
                 "세 점은 함께 입도록 만들어졌다. 많이 갖춰 입을수록 한 대가 덜 들어온다. 떨어지는 것으로는 조금도 닳지 않는다. 땅이 입은 사람에게 무슨 짓을 하든 판금에는 아무 짓도 하지 않는다. 투구에 씌운 가면은 모양만이 아니다. 웃는 악귀는 뒤틀림의 해를 덜어 주고, 성난 망령은 쓴 사람을 친 것을 시들게 하며, 들이켜는 마귀는 쓴 사람이 친 것에게서 생명을 조금 마신다."},
                {"tube_filter", "2",
                 "A restricted essentia tube passes essentia as any tube would, but halves whatever pull goes through it, so a run past one loses out to any rival that pulls harder. A directional essentia tube lets essentia through in one direction only: into the block you set it against, and its markings show which way that is. Strike its middle with a wand to turn it toward the next thing it can feed. Last, an essentia buffer keeps a little in hand, up to eight points, and gives it out whenever the works beyond it want some.",
                 "제한 에센시아 관은 여느 관처럼 에센시아를 나르지만, 지나가는 당김을 절반으로 줄인다. 그래서 그 너머의 줄기는 더 세게 당기는 쪽에 밀린다. 방향 에센시아 관은 한쪽으로만 흘려보낸다. 놓을 때 댄 블록 쪽으로 흐르고, 겉의 무늬가 어느 쪽인지 보여 준다. 가운데를 완드로 치면 먹일 수 있는 다음 것으로 방향을 돌린다. 끝으로 에센시아 완충기는 여덟 점까지 조금 쥐고 있다가, 그 너머의 장치가 찾을 때마다 내준다."},
                {"node_jar", "2",
                 "Inside the jar the node is frozen as it was caught. It neither regrows nor gives vis, and nothing can draw on it while it is held there; whatever it had already lost, it will never get back. To let it go, set the jar down where you want the node and use a wand on it. The jar breaks, and the node stays where it stood, free again.",
                 "병 안의 노드는 잡힌 그대로 멈춘다. 다시 차오르지도 비스를 내주지도 않고, 갇혀 있는 동안에는 무엇도 그것을 끌어 쓰지 못한다. 이미 잃은 것은 끝내 되찾지 못한다. 풀어 주려면 노드를 둘 곳에 병을 내려놓고 완드를 쓴다. 병은 깨지고, 노드는 그 자리에 다시 풀려나 남는다."},
                {"oculus", "2",
                 "If every step was right, the rite completes and what the cult calls the Eye stands open: the node gives way, and a portal hangs over the altar in its place. Where it leads, you can only guess. You do not even know what opening it means. That has never yet been a reason to stop.",
                 "모든 단계가 옳았다면 의식이 끝나고, 교단이 '눈'이라 부르는 것이 열린다. 노드는 사라지고 그 자리에 차원문이 제단 위에 걸린다. 어디로 이어지는지는 짐작만 할 뿐이다. 그것을 연다는 것이 무슨 뜻인지조차 모른다. 그것이 멈출 까닭이 된 적은 아직 한 번도 없다."},
                {"primal_crusher", "2",
                 "What comes out is a pickaxe and a shovel at once, as quick through earth as through stone, and it digs three by three, refining ore as it goes. Like void metal it mends itself, a point a second. It takes enchantments well and serves as a weapon at need. It has lost the building and the sounding; what is left only breaks things. And unlike anything else it is uneasy in the hand: it carries two points of warp while it is held.",
                 "나온 것은 곡괭이이자 삽이어서 흙이든 돌이든 똑같이 빠르게 파고, 3×3으로 파며 파는 대로 광석을 정련한다. 공허 금속처럼 초마다 한 점씩 스스로 고쳐진다. 마법 부여를 잘 받고, 급할 때는 무기로도 쓸 만하다. 짓는 일과 짚어 보는 일은 잃었고 남은 것은 부수는 일뿐이다. 그리고 다른 무엇과도 달리 손에 들기가 꺼림칙하다. 들고 있는 동안 뒤틀림 2를 지닌다."},
        };
        for (String[] page : laterPages) {
            add(ModResearchProvider.textKey(page[0], Integer.parseInt(page[1])), pick(page[2], page[3]));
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
                {"cap_silver", "Kind to the elements", "원소에 너그럽다"},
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
                {"pure_tin", "Tin made pure", "순수해진 주석"},
                {"pure_silver", "Silver made pure", "순수해진 은"},
                {"pure_lead", "Lead made pure", "순수해진 납"},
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
                {"trans_tin", "More tin", "더 많은 주석"},
                {"trans_silver", "More silver", "더 많은 은"},
                {"trans_lead", "More lead", "더 많은 납"},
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
            add("research." + ThaumicRekindled.MODID + "." + subtitle[0] + ".description", pick(subtitle[1], subtitle[2]));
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

        // --- warp messages, numbered as the original's warp.text ---
        String[][] whispers = {
                {"A strange weariness settles into you.", "이상한 피로가 몸에 내려앉는다."},
                {"A hunger that is not yours suddenly takes hold.", "내 것이 아닌 허기가 갑자기 몰려온다."},
                {"Voices murmur, and some of what they say makes sense.", "속삭임이 들리고, 그중 몇 마디는 이해가 된다."},
                {"The world looks darker and crueller than it should.", "세상이 있어야 할 것보다 어둡고 잔혹해 보인다."},
                {"The light turns harsh and stings your skin.", "빛이 거칠어지더니 살갗을 따갑게 한다."},
                {"Mist rolls in from nowhere, and something moves inside it.",
                        "어디선가 안개가 밀려오고, 그 안에서 무언가 움직인다."},
                {"They are all around you! Get away!", "사방에 있다! 도망쳐!"},
                {"These headaches must have a cure somewhere.", "이 두통을 멎게 할 방법이 어딘가 있을 텐데."},
                {"You feel unwilling to break anything.", "무엇이든 부수기가 꺼려진다."},
                {"Your senses reach further than before.", "감각이 전보다 멀리 닿는다."},
                {"A sound, right behind you. What was it?", "바로 뒤에서 소리가 났다. 무엇이었지?"},
                {"You are being followed.", "무언가 뒤를 밟고 있다."},
                {"Eyes are on you. Perhaps you should stop now.", "누군가 지켜보고 있다. 이제 그만두는 게 좋겠다."},
                {"For a moment your mind is clear.", "잠시 머릿속이 맑아진다."},
                {"Your stomach gives an odd, unsettling gurgle.", "배 속에서 이상한 꾸르륵 소리가 난다."},
        };
        for (int line = 0; line < whispers.length; line++) {
            add("warp." + ThaumicRekindled.MODID + ".text." + (line + 1), pick(whispers[line][0], whispers[line][1]));
        }

        addBlock(ModBlocks.ARCANE_STONE, pick("Arcane Stone Block", "신비한 돌 블록"));
        StoneSet bricks = ModBlocks.ARCANE_STONE_BRICKS;
        addBlock(bricks.block(), pick("Arcane Stone Bricks", "신비한 돌 벽돌"));
        addBlock(bricks.stairs(), pick("Arcane Stone Stairs", "신비한 돌 계단"));
        addBlock(bricks.slab(), pick("Arcane Stone Slab", "신비한 돌 반 블록"));
        addBlock(ModBlocks.AMBER_BLOCK, pick("Amber Block", "호박 블록"));
        addBlock(ModBlocks.TALLOW_BLOCK, pick("Tallow Block", "수지 블록"));
        golemancy();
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
            String key = "aspect." + ThaumicRekindled.MODID + "." + aspect[0];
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
        addItem(ModItems.QUICKSILVER, pick("Quicksilver", "수은"));
        addItem(ModItems.RAW_CINNABAR, pick("Raw Cinnabar", "진사 원석"));
        addItem(ModItems.IRON_CLUSTER, pick("Native Iron Cluster", "천연 철 군집"));
        addItem(ModItems.GOLD_CLUSTER, pick("Native Gold Cluster", "천연 금 군집"));
        addItem(ModItems.COPPER_CLUSTER, pick("Native Copper Cluster", "천연 구리 군집"));
        addItem(ModItems.CINNABAR_CLUSTER, pick("Native Cinnabar Cluster", "천연 진사 군집"));
        for (String[] metal : new String[][] {{"tin", "Tin", "주석"}, {"silver", "Silver", "은"},
                {"lead", "Lead", "납"}}) {
            me.moonscenty.thaumicrekindled.item.ForeignMetal kind = me.moonscenty.thaumicrekindled.item.ForeignMetal.valueOf(metal[0].toUpperCase(java.util.Locale.ROOT));
            addItem(ModItems.FOREIGN_NUGGETS.get(kind), pick(metal[1] + " Nugget", metal[2] + " 조각"));
            addItem(ModItems.FOREIGN_CLUSTERS.get(kind),
                    pick("Native " + metal[1] + " Cluster", "천연 " + metal[2] + " 군집"));
        }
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

    // original WandRod item names: Icy, Blazing
    private static String rodItem(String english) {
        return switch (english) {
            case "Ice" -> "Icy";
            case "Blaze" -> "Blazing";
            default -> english;
        };
    }

    private void addWandRod(String rod, String english, String korean) {
        add("wand_rod.thaumicrekindled." + rod, pick(english, korean));
        if (!rod.equals("wood")) {
            add("item.thaumicrekindled.wand_rod_" + rod, pick(rodItem(english) + " Rod", korean + " 완드 막대"));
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
                // original names the helmets Helm
                add("item.thaumicrekindled." + metal[0] + "_" + shape[0], pick(metal[1] + " "
                        + (shape[0].equals("helmet") ? "Helm" : shape[1]), metal[2] + " " + shape[2]));
            }
        }
    }

    private void elementalTools() {
        add("item.thaumicrekindled.elemental_axe", pick("Axe of the Stream", "흐름의 도끼"));
        add("item.thaumicrekindled.elemental_pickaxe", pick("Pickaxe of the Core", "핵의 곡괭이"));
        add("item.thaumicrekindled.elemental_sword", pick("Sword of the Zephyr", "미풍의 검"));
        add("item.thaumicrekindled.elemental_shovel", pick("Shovel of the Earthmover", "흙꾼의 삽"));
        add("item.thaumicrekindled.elemental_hoe", pick("Hoe of Growth", "성장의 괭이"));
        add("item.thaumicrekindled.primal_crusher", pick("Primal Crusher", "원시 분쇄기"));
        add("item.thaumicrekindled.primal_charm", pick("Primal Charm", "원시 부적"));
        add("item.thaumicrekindled.mirrored_glass", pick("Mirrored Glass", "거울 유리"));
        add("block.thaumicrekindled.bellows", pick("Arcane Bellows", "비전 풀무"));
        add("block.thaumicrekindled.centrifuge", pick("Alchemical Centrifuge", "연금 원심분리기"));
        add("block.thaumicrekindled.arcane_bore", pick("Arcane Bore", "비전 굴착기"));
        add("block.thaumicrekindled.mirror", pick("Magic Mirror", "마법 거울"));
        add("block.thaumicrekindled.mirror_essentia", pick("Essentia Mirror", "에센시아 거울"));
        add("block.thaumicrekindled.mirror.linked_to", pick("Linked to %s, %s, %s in %s", "%4$s의 %1$s, %2$s, %3$s에 이어짐"));
        add("block.thaumicrekindled.mirror.already_linked", pick("That mirror is already linked to a valid destination.",
                "그 거울은 이미 짝이 있다."));
        addItem(ModItems.HAND_MIRROR, pick("Magic Hand Mirror", "마법 손거울"));
        add("dimension.minecraft.overworld", pick("Overworld", "오버월드"));
        add("dimension.minecraft.the_nether", pick("Nether", "네더"));
        add("dimension.minecraft.the_end", pick("The End", "엔드"));
        add("dimension.thaumicrekindled.outer_lands", pick("The Outer Lands", "바깥 땅"));
        add("item.thaumicrekindled.hand_mirror.linked", pick("Link established.", "이어졌다."));
        add("item.thaumicrekindled.hand_mirror.error", pick("Destination mirror is missing or misplaced. Link broken.",
                "이어진 거울이 없거나 자리를 옮겼다. 끊어졌다."));
        add("block.thaumicrekindled.infernal_furnace", pick("Infernal Furnace", "지옥의 화로"));
        add("block.thaumicrekindled.furnace_shell", pick("Infernal Furnace", "지옥의 화로"));
        add("block.thaumicrekindled.arcane_bore_base", pick("Arcane Bore Base", "비전 굴착기 받침"));
        add("gui.thaumicrekindled.arcane_bore.width", pick("Width: %s", "너비: %s"));
        add("gui.thaumicrekindled.arcane_bore.speed", pick("Speed: +%s", "속도: +%s"));
        add("gui.thaumicrekindled.arcane_bore.other", pick("Other properties:", "그 밖의 성질:"));
        add("gui.thaumicrekindled.arcane_bore.clusters", pick("Native Clusters", "천연 군집"));
        add("gui.thaumicrekindled.arcane_bore.fortune", pick("Fortune %s", "행운 %s"));
        add("gui.thaumicrekindled.arcane_bore.silk", pick("Silk Touch", "섬세한 손길"));
        addBlock(ModBlocks.ADVANCED_ALCHEMICAL_FURNACE, pick("Advanced Alchemical Furnace", "고급 연금술 화로"));
        add("block.thaumicrekindled.thaumatorium", pick("Thaumatorium", "타우마토리움"));
        add("block.thaumicrekindled.brain_jar", pick("Brain in a Jar", "단지 속 두뇌"));
        add("block.thaumicrekindled.mnemonic_matrix", pick("Mnemonic Matrix", "기억 행렬"));
        add("block.thaumicrekindled.crystallizer", pick("Essentia Crystallizer", "에센시아 결정화기"));
        add("block.thaumicrekindled.levitator", pick("Arcane Levitator", "비전 부양기"));
        add("block.thaumicrekindled.arcane_ear", pick("Arcane Ear", "비전 귀"));
        add("block.thaumicrekindled.flux_scrubber", pick("Flux Scrubber", "플럭스 정화기"));
        add("block.thaumicrekindled.compound_recharge_focus", pick("Compound Recharge Focus", "복합 재충전 집속기"));
        add("block.thaumicrekindled.item_grate", pick("Item Grate", "아이템 격자"));
        add("block.thaumicrekindled.arcane_door", pick("Arcane Door", "비전 문"));
        add("block.thaumicrekindled.arcane_pressure_plate", pick("Arcane Pressure Plate", "비전 압력판"));
        add("block.thaumicrekindled.warded_glass", pick("Warded Glass", "결계 유리"));
        add("item.thaumicrekindled.iron_arcane_key", pick("Iron Arcane Key", "비전 철 열쇠"));
        add("item.thaumicrekindled.gold_arcane_key", pick("Gold Arcane Key", "비전 금 열쇠"));
        add("item.thaumicrekindled.arcane_key.grants", pick("Lets its holder through the", "이 열쇠로 들어갈 수 있는 곳:"));
        add("item.thaumicrekindled.arcane_key.door", pick("arcane door at", "비전 문 위치"));
        add("item.thaumicrekindled.arcane_key.plate", pick("arcane pressure plate at", "비전 압력판 위치"));
        add("item.thaumicrekindled.arcane_key.at", pick("x %s, z %s, y %s", "x %s, z %s, y %s"));
        add("message.thaumicrekindled.key.cut_door", pick("The key now answers to this arcane door.",
                "열쇠가 이 비전 문에 이어졌다."));
        add("message.thaumicrekindled.key.cut_plate", pick("The key now answers to this arcane pressure plate.",
                "열쇠가 이 비전 압력판에 이어졌다."));
        add("message.thaumicrekindled.key.used_door", pick("This door will open for you now.", "이제 이 문이 당신에게 열린다."));
        add("message.thaumicrekindled.key.used_door.gold", pick(" You may let others in, too.",
                " 다른 이를 들일 수도 있다."));
        add("message.thaumicrekindled.key.used_plate", pick("This plate now takes you for one of its own.",
                "이제 이 압력판이 당신을 제 사람으로 여긴다."));
        add("message.thaumicrekindled.key.used_plate.gold", pick(" You may let others in and change how it triggers, too.",
                " 다른 이를 들이고 눌리는 방식을 바꿀 수도 있다."));
        add("message.thaumicrekindled.key.elsewhere", pick("This key belongs to something else.",
                "이 열쇠는 다른 것에 이어져 있다."));
        add("message.thaumicrekindled.key.already", pick("You are already let in.", "이미 들어갈 수 있다."));
        add("message.thaumicrekindled.door_refuses", pick("The door will not move.", "문이 꿈쩍도 하지 않는다."));
        add("message.thaumicrekindled.plate_setting.0", pick("It now triggers on everything.", "이제 무엇에나 눌린다."));
        add("message.thaumicrekindled.plate_setting.1", pick("It now triggers on everything but you.",
                "이제 당신만 빼고 무엇에나 눌린다."));
        add("message.thaumicrekindled.plate_setting.2", pick("It now triggers on you alone.", "이제 당신에게만 눌린다."));
        add("message.thaumicrekindled.warded_pearl", pick("A warded thing nearby tears the ender pearl apart.",
                "가까이 있는 결계가 엔더 진주를 찢어 버린다."));
        add("block.thaumicrekindled.barrier_stone", pick("Paving Stone of Warding", "수호의 포석"));
        add("block.thaumicrekindled.travel_stone", pick("Paving Stone of Travel", "여행의 포석"));
        add("block.thaumicrekindled.warding_aura", pick("Warding Aura", "보호 오라"));
        add("block.thaumicrekindled.spa", pick("Arcane Spa", "비전 스파"));
        add("block.thaumicrekindled.recharge_pedestal", pick("Wand Recharge Pedestal", "완드 재충전 받침대"));
        add("block.thaumicrekindled.purifying_fluid", pick("Purifying Fluid", "정화의 액체"));
        add("item.thaumicrekindled.bath_salts", pick("Purifying Bath Salts", "정화의 목욕 소금"));
        add("item.thaumicrekindled.purifying_fluid_bucket", pick("Bucket of Purifying Fluid", "정화의 액체 양동이"));
        add("gui.thaumicrekindled.spa.mixing", pick("Mix with ingredient", "소금을 섞어 붓는다"));
        add("gui.thaumicrekindled.spa.pouring", pick("Use just the fluid", "담긴 것만 붓는다"));
        add("gui.thaumicrekindled.spa.amount", pick("%s mB", "%s mB"));
        add("block.thaumicrekindled.arcane_lamp", pick("Arcane Lamp", "비전 램프"));
        add("block.thaumicrekindled.growth_lamp", pick("Lamp of Growth", "성장의 램프"));
        add("block.thaumicrekindled.fertility_lamp", pick("Lamp of Fertility", "풍요의 램프"));
        add("block.thaumicrekindled.lamp_light", pick("Glimmer of Light", "희미한 빛"));
        add("block.thaumicrekindled.hungry_chest", pick("Hungry Chest", "굶주린 상자"));
    }

    private void addWandCap(String cap, String english, String korean) {
        add("wand_cap.thaumicrekindled." + cap, pick(english, korean));
        // original WandCap names: charged and inert caps, Void metal
        String metal = cap.equals("void") ? "Void metal" : english;
        boolean charged = ModItems.INERT_CAPS.containsKey(cap);
        add("item.thaumicrekindled.wand_cap_" + cap, pick((charged ? "Charged " : "") + metal + " Cap", korean + " 완드 캡"));
        if (charged) {
            add("item.thaumicrekindled.wand_cap_" + cap + "_inert",
                    pick("Inert " + metal + " Cap", "불활성 " + korean + " 완드 캡"));
        }
    }

    private static String unlocked(String upgrade, String title) {
        return title + "\n<IMG>thaumicrekindled:textures/item/golem_upgrade_" + upgrade + ".png:0:0:255:255:0.0625</IMG>\n";
    }

    // golemancy research: id, name, subtitle, then each text page in order
    private void golemancyResearch() {
        String[][] research = {
                {"golem_straw", "Straw Golems", "짚 골렘", "Simple servants of magic", "마법이 부리는 단순한 일꾼",
                 "You have learned how to raise golems that work for you. The iron golems of villages are impressive, but they cannot be told what to do and do very little. Yours have just enough will and awareness of themselves to be useful, and not so much that they slip out of your hands.\nThe same study showed you how to make the Golemancer's Bell and the golem animation cores; each has its own entry.",
                 "당신을 위해 일하는 골렘을 일으키는 법을 알아냈다. 마을의 철 골렘도 대단하긴 하지만, 시킬 수 없고 하는 일도 거의 없다. 당신의 골렘에게는 쓸모 있을 만큼의 의지와 자기 인식이 있고, 손을 벗어날 만큼은 없다.\n같은 연구로 골렘술사의 종과 골렘 구동 코어를 만드는 법도 알게 되었다. 각각 따로 항목이 있다.",
                 "A golem you have made can be set down anywhere, but it does nothing until it is given an animation core.\nThink about where you set it. A golem that should work with a container has to be placed by clicking that container, on the side you want it to use; sneak while placing if the container would otherwise open. Most golems work within sixteen blocks of that home spot.",
                 "만든 골렘은 어디에든 내려놓을 수 있지만, 구동 코어를 받기 전에는 아무것도 하지 않는다.\n어디에 놓을지는 잘 생각해야 한다. 상자 같은 보관함을 다루게 하려면, 쓰게 할 면을 골라 그 보관함을 눌러 놓아야 한다. 보관함이 열려 버리면 웅크린 채 놓는다. 골렘은 대개 그 집 자리에서 열여섯 칸 안에서 일한다.",
                 "The first golem within your reach is bound together from bales of hay. It is feeble and easily broken, but light and quick on its feet. It carries a single item at a time, mends itself at an ordinary pace and takes one upgrade.",
                 "처음 만들 수 있는 골렘은 건초 더미를 묶어 만든다. 힘이 없고 쉽게 부서지지만 가볍고 발이 빠르다. 한 번에 물건 하나만 나르고, 보통 빠르기로 스스로를 고치며, 강화를 하나 받는다."},
                {"golem_wood", "Wooden Golems", "나무 골렘", "Carved from greatwood", "거대나무를 깎아 만든",
                 "Carved from a greatwood log, this golem is a modest step up from straw. It is still not hard to break and not very strong, but it carries four items at once, mends at an ordinary pace, moves a little quicker than most and takes one upgrade.",
                 "거대나무 원목을 깎아 만든 골렘으로, 짚 골렘보다 조금 낫다. 여전히 잘 부서지고 힘도 세지 않지만 물건을 넷까지 나르고, 보통 빠르기로 스스로를 고치며, 대부분보다 조금 빨리 움직이고, 강화를 하나 받는다."},
                {"golem_tallow", "Tallow Golems", "수지 골렘", "Keep it away from flames", "불가에 두지 말 것",
                 "Moulded from blocks of tallow, this golem is barely better than one of clay in body, but it has room for two upgrades. It is of middling toughness and strength, carries eight items, mends at an ordinary pace and moves at an ordinary pace.",
                 "수지 블록을 빚어 만든 골렘이다. 몸은 점토 골렘보다 아주 조금 나을 뿐이지만 강화를 둘 받는다. 튼튼함과 힘은 중간쯤이고, 물건을 여덟까지 나르며, 고치는 빠르기도 걸음도 보통이다."},
                {"golem_clay", "Clay Golems", "점토 골렘", "Hard-wearing and tough", "닳지 않고 질긴",
                 "Fired clay turns out to suit golems far better than straw or wood. It will not burn, and it moves well enough. A clay golem is of middling toughness and strength, carries eight items, moves at an ordinary pace, mends slowly and takes one upgrade.",
                 "구운 점토는 짚이나 나무보다 골렘에 훨씬 잘 맞는다. 타지 않고 움직임도 모자라지 않다. 점토 골렘은 튼튼함과 힘이 중간쯤이고, 물건을 여덟까지 나르며, 걸음은 보통이고, 스스로를 느리게 고치며, 강화를 하나 받는다."},
                {"golem_flesh", "Flesh Golems", "살덩이 골렘", "It lives!", "살아 있다!",
                 "Grim as it is, a golem stitched from the flesh of the dead has its points. Its wounds close almost as fast as they open, and it has room for two upgrades. It is not tough or strong, carries four items and moves a little quicker than most.",
                 "섬뜩하긴 해도, 죽은 자의 살로 기운 골렘에게는 쓸모가 있다. 상처가 벌어지는 족족 닫히다시피 하고, 강화를 둘 받는다. 튼튼하지도 힘이 세지도 않으며, 물건을 넷까지 나르고, 대부분보다 조금 빨리 움직인다."},
                {"golem_stone", "Stone Golems", "돌 골렘", "Strong, but slow", "힘은 세지만 느린",
                 "A stone golem takes a beating and carries heavy loads, sixteen items at a time, but it is far slower than most golems. It mends slowly, takes one upgrade, and is heavy enough to sink in water.",
                 "돌 골렘은 맞아도 잘 버티고 무거운 짐을 진다. 한 번에 물건을 열여섯까지 나르지만, 대부분의 골렘보다 훨씬 느리다. 스스로를 느리게 고치고, 강화를 하나 받으며, 무거워서 물에 가라앉는다."},
                {"golem_iron", "Iron Golems", "철 골렘", "A village golem, only smaller and better", "마을 골렘인데, 더 작고 더 나은",
                 "An iron golem is very hard to break and very strong, and carries thirty-two items at a time. All that iron makes it slow, though, and it sinks in water. It mends very slowly and takes one upgrade.",
                 "철 골렘은 아주 부서지기 어렵고 힘이 매우 세며, 한 번에 물건을 서른둘까지 나른다. 다만 쇳덩이가 무거워 느리고 물에 가라앉는다. 스스로를 아주 느리게 고치고, 강화를 하나 받는다."},
                {"golem_thaumium", "Thaumium Golems", "타우미움 골렘", "Servants steeped in magic", "마법에 흠뻑 젖은 일꾼",
                 "A thaumium golem is a little better than an iron one all round and has room for two upgrades. Magic does it far less harm than it does other golems. It carries thirty-two items, mends slowly, moves slowly and sinks in water.",
                 "타우미움 골렘은 모든 면에서 철 골렘보다 조금 낫고 강화를 둘 받는다. 마법에는 다른 골렘보다 훨씬 덜 다친다. 물건을 서른둘까지 나르고, 고치는 것도 걸음도 느리며, 물에 가라앉는다."},
                {"golem_bell", "Golemancer's Bell", "골렘술사의 종", "Listen up", "주목",
                 "Golems are hopeless at following spoken orders, and this bell spares you the trouble. Use it on a golem to take it in hand; a glowing ring shows where its home is and which side it works from. From then on, use the bell on blocks, places and containers to mark them for that golem. Using it again on a marked spot takes the mark away, or, if the golem can tell marks apart by colour, moves the mark on to the next colour.",
                 "골렘은 말로 하는 명령을 도무지 따르지 못하는데, 이 종이 있으면 그럴 일이 없다. 골렘에게 종을 쓰면 그 골렘을 맡게 되고, 빛나는 고리가 집 자리와 일하는 면을 보여 준다. 그다음부터 블록이나 장소, 보관함에 종을 쓰면 그 골렘을 위한 표시가 붙는다. 표시한 곳에 다시 쓰면 표시가 사라지거나, 골렘이 색을 가릴 줄 알면 다음 색으로 넘어간다.",
                 "Sneak and use the bell on a mark to always clear it, or press the focus key with the bell in hand to clear every mark at once.\nStrike a golem with the bell to pick it up as it is, upgrades, settings and marks included. Strike it while sneaking and it comes apart instead: the core and upgrades drop on their own, though each upgrade has a fair chance of being lost.",
                 "웅크린 채 표시에 종을 쓰면 언제나 지워지고, 종을 든 채 포커스 키를 누르면 모든 표시가 한꺼번에 지워진다.\n종으로 골렘을 치면 강화와 설정, 표시까지 그대로 담아 주워 든다. 웅크린 채 치면 대신 골렘이 분해된다. 코어와 강화가 따로 떨어지지만, 강화는 저마다 사라질 가능성이 꽤 된다."},
                {"core_gather", "Golem Core: Gather", "골렘 코어: 줍기", "Picking up after you", "당신이 흘린 것을 줍기",
                 "Animation cores give golems something to do; without one they stand there like furniture. The first core you can make is the gather core.\nA golem fitted with it looks for items lying on the ground within sixteen blocks, picks them up and puts them in the container it is attached to; with no container, it simply holds on to them. Open the golem to tell it which items to pick up, and it will leave everything else alone.",
                 "구동 코어는 골렘에게 할 일을 준다. 코어가 없으면 가구처럼 서 있을 뿐이다. 처음 만들 수 있는 코어는 줍기 코어다.\n이 코어를 낀 골렘은 열여섯 칸 안의 땅에 떨어진 물건을 찾아 주워다 붙어 있는 보관함에 넣는다. 보관함이 없으면 그냥 들고 있다. 골렘을 열어 주울 물건을 정해 주면 나머지는 건드리지 않는다.",
                 "To fit a core, use it on a golem that has none.",
                 "코어를 끼우려면 코어가 없는 골렘에게 코어를 쓰면 된다."},
                {"core_fill", "Golem Core: Fill", "골렘 코어: 채우기", "Keeping a store stocked", "보관함을 채워 두기",
                 "A golem fitted with this core searches the containers you have marked for the items you name and brings them back to the container it is attached to.\nIt works in one of two ways. Told to keep an exact amount, it fills its home until it holds as many of each item as you set in the golem. Told to take any amount, it keeps bringing them as long as there is room and something to bring.",
                 "이 코어를 낀 골렘은 표시해 둔 보관함들에서 정해 준 물건을 찾아 자기가 붙은 보관함으로 가져온다.\n일하는 방식은 둘이다. 정확한 양을 지키라고 하면, 골렘에 정해 둔 개수만큼 집에 쌓일 때까지 채운다. 얼마든 가져오라고 하면, 자리가 있고 가져올 것이 있는 한 계속 나른다."},
                {"core_empty", "Golem Core: Empty", "골렘 코어: 비우기", "Taking things elsewhere", "다른 곳으로 옮기기",
                 "A golem fitted with this core takes items out of the container it is attached to and carries them to the places you have marked. Where a mark is on a container, it puts them inside; elsewhere it drops them.\nOpen the golem to name which items it should take out; anything else stays where it is.",
                 "이 코어를 낀 골렘은 자기가 붙은 보관함에서 물건을 꺼내 표시해 둔 곳으로 나른다. 표시가 보관함에 붙어 있으면 안에 넣고, 아니면 그 자리에 떨어뜨린다.\n골렘을 열어 꺼낼 물건을 정해 주면 나머지는 그대로 둔다."},
                {"core_sorting", "Golem Core: Sorting", "골렘 코어: 분류", "Everything in its place", "모든 것을 제자리에",
                 "This core works much like the empty core, with one difference: the golem only takes an item out of its home if the same item is already in one of the containers you have marked, and takes it there. That makes it very good at sorting a jumbled chest out into the right places.\nUnlike the empty core, you cannot name the items yourself.",
                 "이 코어는 비우기 코어와 거의 같지만 하나가 다르다. 골렘은 표시해 둔 보관함 가운데 하나에 같은 물건이 이미 있을 때에만 그 물건을 집에서 꺼내, 그곳으로 가져간다. 그래서 뒤죽박죽인 상자를 제자리로 갈라놓는 데 아주 좋다.\n비우기 코어와 달리 물건을 직접 정해 줄 수는 없다."},
                {"core_use", "Golem Core: Use", "골렘 코어: 사용", "Click, click, click", "딸깍, 딸깍, 딸깍",
                 "Like the empty core, this one has the golem take items out of the container it is attached to, but instead of storing or dropping them it uses them on the block or space you have marked, as if it were a player clicking there with the item in hand. You choose whether it clicks with the use or the attack button.\nOpen the golem to name which items it should take; anything else stays put.",
                 "비우기 코어처럼 이 코어도 골렘이 붙은 보관함에서 물건을 꺼내게 하지만, 넣거나 떨어뜨리지 않고 표시한 블록이나 빈자리에 쓴다. 마치 플레이어가 그 물건을 들고 거기를 누르는 것처럼. 사용 키로 누를지 공격 키로 누를지는 고를 수 있다.\n골렘을 열어 꺼낼 물건을 정해 주면 나머지는 그대로 둔다.",
                 "A golem not attached to any container works empty-handed instead, simply clicking where it is told.\nBesides the button, you can have it sneak while it clicks, or have it click only on empty space and never on a block.",
                 "어느 보관함에도 붙지 않은 골렘은 빈손으로 일한다. 시킨 곳을 그냥 누를 뿐이다.\n어느 키로 누를지 말고도, 누르는 동안 웅크리게 하거나 블록이 아닌 빈자리만 누르게 할 수 있다.",
                 null, null},
                {"core_harvest", "Golem Core: Harvest", "골렘 코어: 수확", "A farmer that never tires", "지치지 않는 농부",
                 "A harvest golem need not be attached to anything. It looks nearby for crops that are fully grown, sugar cane and other plants commonly farmed, and harvests them. What it reaps simply falls to the ground, so something else will have to gather it up.\nIt is not clever enough to plant again what it has harvested, though with a little more work that should be possible.",
                 "수확 골렘은 아무 데도 붙지 않아도 된다. 가까이에서 다 자란 작물과 사탕수수, 흔히 기르는 다른 식물을 찾아 거둔다. 거둔 것은 그냥 땅에 떨어지니, 다른 무언가가 주워 모아야 한다.\n거둔 자리에 다시 심을 만큼 영리하지는 않지만, 조금 더 손보면 될 것 같다.",
                 null, null},
                {"core_fishing", "Golem Core: Fishing", "골렘 코어: 낚시", "Sea shanties not included", "뱃노래는 따로 사야 함",
                 "With this core a golem will fish for your supper. It does best set down beside deep, open water, and the stronger the golem the faster it lands a catch.",
                 "이 코어를 낀 골렘은 저녁거리를 낚아 온다. 깊고 탁 트인 물가에 두면 가장 잘하며, 힘센 골렘일수록 빨리 낚아 올린다.",
                 null, null, null, null, null, null, null, null},
                {"core_lumber", "Golem Core: Chop", "골렘 코어: 벌목", "A woodcutter that never tires", "지치지 않는 나무꾼",
                 "Like a harvest golem, a chopping golem can be set down anywhere. It finds trees nearby and fells them, faster the stronger it is. It does not plant new trees where the old ones stood.",
                 "수확 골렘처럼 벌목 골렘도 아무 데나 두면 된다. 가까운 나무를 찾아 베어 넘기며, 힘이 셀수록 빠르다. 벤 자리에 새 나무를 심지는 않는다."},
                {"core_guard", "Golem Core: Guard", "골렘 코어: 경비", "Watching over what is yours", "당신의 것을 지키기",
                 "A golem fitted with this core stands guard and attacks hostile creatures that come within range.\nFor now it only goes after monsters, and leaves creepers alone; with some tinkering you could surely teach it to choose its targets more carefully.",
                 "이 코어를 낀 골렘은 경비를 서며 범위 안에 들어온 적대적인 생물을 공격한다.\n지금은 괴물만 쫓고 크리퍼는 건드리지 않는다. 조금 손보면 공격할 대상을 더 가려 고르게 할 수 있을 것이다.",
                 null, null},
                {"core_butcher", "Golem Core: Butcher", "골렘 코어: 도축", "Up to the elbows", "팔꿈치까지 피범벅",
                 "This core is a refinement of the guard core. A golem fitted with it attacks only animals, and is sensible enough to go only for the oldest grown adults, always leaving a pair behind to breed.",
                 "이 코어는 경비 코어를 다듬은 것이다. 이 코어를 낀 골렘은 동물만 공격하며, 다 자란 것 가운데 가장 늙은 것만 노리고 번식할 한 쌍은 언제나 남겨 둘 만큼 분별이 있다."},
                {"core_liquid", "Golem Core: Decanting", "골렘 코어: 액체 옮기기", "Keeping a tank full", "탱크를 가득 채워 두기",
                 "A golem fitted with this core keeps the tank it is attached to filled with a fitting liquid, drawn from the tanks and pools you have marked.\nOpen the golem and put a filled liquid container, such as a bucket, in a slot to name which liquid it should bring; any other is ignored. It carries a tenth of a bucket for every item its body could otherwise carry, but always a whole bucket when it draws from a pool in the world.",
                 "이 코어를 낀 골렘은 표시해 둔 탱크와 웅덩이에서 알맞은 액체를 길어다, 자기가 붙은 탱크를 가득 채워 둔다.\n골렘을 열고 양동이처럼 액체가 든 용기를 칸에 넣으면 길어 올 액체가 정해지고, 다른 액체는 거들떠보지 않는다. 몸이 나를 수 있는 물건 하나마다 양동이의 10분의 1을 나르지만, 세상의 웅덩이에서 길어 올 때는 언제나 한 양동이를 가득 나른다.",
                 null, null},
                {"core_alchemy", "Golem Core: Alchemy", "골렘 코어: 연금술", "Moving essentia about", "에센시아를 옮기기",
                 "This is a decanting core made over for essentia. An alchemy golem attached to an alchemical furnace or an alembic draws essentia from the whole stack of alembics and carries it to the warded jars you have marked. You need not mark every jar: it fills any jar beside a marked one, and any jar beside those, and so on.\nIt prefers the nearest jars, and fills one jar before starting on another.",
                 "이 코어는 액체 옮기기 코어를 에센시아에 맞게 고친 것이다. 연금 화로나 비전 증류기에 붙은 연금술 골렘은 쌓인 증류기 전체에서 에센시아를 받아 표시해 둔 봉인된 단지로 나른다. 단지마다 표시할 필요는 없다. 표시한 단지 옆의 단지, 또 그 옆의 단지까지 알아서 채운다.\n가까운 단지부터 고르며, 한 단지를 다 채운 뒤에 다음 단지로 넘어간다.",
                 "It also prefers labelled jars to unlabelled ones. Void jars come after ordinary jars, unless the void jar is labelled; when all else is equal, a void jar is always filled last.\nAlchemy golems can move essentia between most other essentia stores, and into blocks that take essentia.",
                 "이름표가 붙은 단지도 붙지 않은 단지보다 먼저 고른다. 공허 단지는 보통 단지 다음이지만, 이름표가 붙어 있으면 그렇지 않다. 다른 것이 모두 같으면 공허 단지는 언제나 맨 나중에 채운다.\n연금술 골렘은 다른 에센시아 보관 장치들 사이로도, 에센시아를 받는 블록으로도 에센시아를 옮길 수 있다."},
                {"upgrade_air", "Golem Upgrade: Air", "골렘 강화: 공기", "A quicker golem", "더 빠른 골렘",
                 "A golem fitted with this upgrade moves faster and shoots faster.\nSome cores get more out of it besides, so look for new pages in their entries.",
                 "이 강화를 낀 골렘은 더 빨리 움직이고 더 빨리 쏜다.\n어떤 코어는 이 강화에서 더 많은 것을 얻으니, 그 코어의 항목에 새 쪽이 생겼는지 살펴보라."},
                {"upgrade_earth", "Golem Upgrade: Earth", "골렘 강화: 땅", "A stronger golem", "더 힘센 골렘",
                 "This upgrade lets a golem carry more at once, from four to sixteen items more depending on how much its body carries to begin with. It also hits harder, and is quicker at tasks that come down to brute strength, such as harvesting.\nSome cores get more out of it besides, so look for new pages in their entries.",
                 "이 강화를 낀 골렘은 한 번에 더 많이 나른다. 몸이 원래 나르는 양에 따라 넷에서 열여섯 개까지 늘어난다. 더 세게 치고, 거두기처럼 힘으로 하는 일도 더 빨라진다.\n어떤 코어는 이 강화에서 더 많은 것을 얻으니, 그 코어의 항목에 새 쪽이 생겼는지 살펴보라."},
                {"upgrade_fire", "Golem Upgrade: Fire", "골렘 강화: 불", "A fiery golem", "불같은 골렘",
                 "This upgrade gives a golem more slots in its window, so it can be told about more items; how many depends on how many it had. Its blows also set what it hits on fire.\nSome cores get more out of it besides, so look for new pages in their entries.",
                 "이 강화를 낀 골렘은 창의 칸이 늘어 더 많은 물건을 정해 줄 수 있다. 얼마나 늘지는 원래 칸 수에 따라 다르다. 때리는 것마다 불도 붙인다.\n어떤 코어는 이 강화에서 더 많은 것을 얻으니, 그 코어의 항목에 새 쪽이 생겼는지 살펴보라."},
                {"upgrade_water", "Golem Upgrade: Water", "골렘 강화: 물", "A keener golem", "더 예민한 골렘",
                 "This upgrade lets most golems see further, so they range further from home to do their work. Its shots also fly further and truer.\nSome cores get more out of it besides, so look for new pages in their entries.",
                 "이 강화를 낀 골렘은 대개 더 멀리 보게 되어, 집에서 더 멀리까지 일하러 간다. 쏘는 것도 더 멀리, 더 정확히 날아간다.\n어떤 코어는 이 강화에서 더 많은 것을 얻으니, 그 코어의 항목에 새 쪽이 생겼는지 살펴보라."},
                {"upgrade_order", "Golem Upgrade: Order", "골렘 강화: 질서", "A tidier golem", "더 깔끔한 골렘",
                 "With this upgrade a golem can tell apart the colours of the marks you make with the Golemancer's Bell, which gives you far finer control over what it does and where. It also opens up more of what some cores can do.\nSome cores get more out of it besides, so look for new pages in their entries.",
                 "이 강화를 낀 골렘은 골렘술사의 종으로 붙인 표시의 색을 가릴 수 있어, 무엇을 어디서 할지 훨씬 세밀하게 정할 수 있다. 몇몇 코어가 할 수 있는 일도 넓어진다.\n어떤 코어는 이 강화에서 더 많은 것을 얻으니, 그 코어의 항목에 새 쪽이 생겼는지 살펴보라."},
                {"upgrade_entropy", "Golem Upgrade: Entropy", "골렘 강화: 엔트로피", "A prickly golem, and a fussy one", "가시 돋친, 그리고 까다로운 골렘",
                 "A golem fitted with this upgrade hurts back whatever hurts it. It can also be far more particular about the items it looks for: you can have it heed or ignore damage, item data and shared tags.\nSome cores get more out of it besides, so look for new pages in their entries.",
                 "이 강화를 낀 골렘은 자기를 다치게 하는 것을 되받아 다치게 한다. 찾는 물건도 훨씬 까다롭게 가릴 수 있어, 손상이나 물건의 데이터, 공유하는 태그를 따지게도 무시하게도 할 수 있다.\n어떤 코어는 이 강화에서 더 많은 것을 얻으니, 그 코어의 항목에 새 쪽이 생겼는지 살펴보라."},
                {"advanced_golem", "Advanced Golems", "고급 골렘", "Perhaps this wants more thought...", "좀 더 생각해 봐야 할지도...",
                 "You have found a way to improve golems in a few small but telling ways. A golem put through it has room for one more upgrade, though never more than two of the same kind. It moves a little faster, and sees a little further.\nThe spite in its eyes is surely your imagination.",
                 "골렘을 작지만 분명하게 낫게 하는 방법을 찾아냈다. 이 과정을 거친 골렘은 강화를 하나 더 받을 수 있지만, 같은 종류는 둘을 넘을 수 없다. 조금 더 빨리 움직이고, 조금 더 멀리 본다.\n그 눈에 서린 악의는 분명 기분 탓일 것이다."},
                {"golem_fetter", "Golem Fetter", "골렘 족쇄", "Keeping them in line", "얌전히 있게 하기",
                 "This plain device lets a golemancer bring golems to a halt for a while. While it has a redstone signal, any golem that steps onto it stops dead and drops what it was doing. Once the signal goes, the golem goes back to work.",
                 "이 단순한 장치로 골렘술사는 골렘을 잠시 멈춰 세울 수 있다. 레드스톤 신호를 받는 동안 그 위에 올라선 골렘은 그 자리에 딱 멈추고 하던 일을 놓는다. 신호가 끊기면 골렘은 다시 일하러 간다."},
                {"travel_trunk", "Traveling Trunk", "떠돌이 궤짝", "Luggage with legs", "다리 달린 짐",
                 "Your golemancy has led to a handy companion for any thaumaturge on the move: the traveling trunk. This wooden chest hops along after its master, always ready to hold whatever you pick up.\nIt is tough and can take a great deal of punishment; fire barely touches it and falls do not hurt it at all. It follows its master anywhere, even into other worlds, but if you want it to stay put, a button in its window",
                 "골렘학 연구가 돌아다니는 마법사에게 쓸모 있는 동반자로 이어졌다. 떠돌이 궤짝이다. 이 나무 궤짝은 주인 뒤를 깡충깡충 따라다니며, 주워 드는 것을 언제든 담아 둘 준비가 되어 있다.\n튼튼해서 꽤 두들겨 맞아도 버티고, 불은 거의 닿지 않으며 떨어져도 전혀 다치지 않는다. 주인이 가는 곳이면 다른 세계까지도 따라가지만, 제자리에 두고 싶다면 창에 있는 단추가",
                 "tells it to stay where it is.\nThe trunk heals slowly by itself, and faster if you feed it food of any kind.\nLike a golem, it can be picked up by striking it with a Golemancer's Bell, which spills its contents. Strike it while sneaking and any upgrade comes off too, with the usual chance of being lost.\nIt takes a single upgrade, as golems do, but each gives it something of its own; the pages that follow appear as you learn each upgrade.",
                 "제자리에 있으라고 일러 준다.\n궤짝은 혼자서도 천천히 낫고, 아무 음식이나 먹이면 더 빨리 낫는다.\n골렘처럼 골렘술사의 종으로 치면 주워 들 수 있는데, 그러면 안에 든 것이 쏟아진다. 웅크린 채 치면 강화도 빠지며, 늘 그렇듯 사라질 수 있다.\n골렘처럼 강화를 하나 받지만, 강화마다 궤짝에게만 주는 것이 있다. 뒤의 쪽들은 강화를 하나씩 알아갈 때마다 나타난다.",
                 "Air upgrade\nWith it, the trunk hops along faster.",
                 "공기 강화\n이 강화를 끼면 궤짝이 더 빨리 뛰어다닌다.",
                 "Earth upgrade\nWith it, the trunk holds more: its window gains another row.",
                 "땅 강화\n이 강화를 끼면 궤짝이 더 많이 담는다. 창에 한 줄이 더 생긴다.",
                 "Fire upgrade\nWith it, the trunk springs to its master's defence when they are attacked.",
                 "불 강화\n이 강화를 끼면 주인이 공격받을 때 궤짝이 뛰어들어 지킨다.",
                 "Water upgrade\nWith it, no one but its master can open the trunk or pick it up, and almost nothing can hurt it.",
                 "물 강화\n이 강화를 끼면 주인 말고는 아무도 궤짝을 열거나 주워 들 수 없고, 궤짝은 거의 무엇에도 다치지 않는다.",
                 "Order upgrade\nWith it, the trunk keeps its contents when you pick it up with a Golemancer's Bell. Picking it up while sneaking still spills them.",
                 "질서 강화\n이 강화를 끼면 골렘술사의 종으로 주워 들어도 궤짝이 안에 든 것을 품고 있다. 웅크린 채 주워 들면 여전히 쏟아진다.",
                 "Entropy upgrade\nWith it, the trunk draws in loose items around it, as long as it has room.",
                 "엔트로피 강화\n이 강화를 끼면 궤짝이 둘레에 떨어진 물건을 자리가 있는 한 빨아들인다."},
                {"tiny_hat", "Tiny Hats", "작은 모자", "Keeping the sun off", "햇볕 가리기",
                 "This little hat is just the thing for any golem. Besides looking dashing, it makes the golem that wears it hardier.",
                 "이 작은 모자는 어느 골렘에게나 꼭 맞는 장신구다. 멋져 보일 뿐 아니라, 쓴 골렘을 더 튼튼하게 만든다."},
                {"tiny_glasses", "Tiny Spectacles", "작은 안경", "All the better to see with", "더 잘 보려고",
                 "Golems are famously short-sighted, and these spectacles help with that somewhat.",
                 "골렘은 근시로 유명한데, 이 안경이 그것을 조금 덜어 준다."},
                {"tiny_bowtie", "Tiny Bowties", "작은 나비넥타이", "Bowties are cool", "나비넥타이는 멋지다",
                 "No busy golem should be without one: this bowtie puts a spring in its step.",
                 "바쁜 골렘이라면 하나쯤 있어야 한다. 이 나비넥타이를 매면 걸음이 가벼워진다."},
                {"tiny_fez", "Tiny Fezzes", "작은 페즈", "Fezzes are cool too", "페즈도 멋지다",
                 "This odd headgear fills the golem wearing it with a strange vigour, and it mends itself much faster.",
                 "이 별난 모자는 쓴 골렘에게 묘한 기운을 불어넣어, 스스로를 훨씬 빨리 고치게 한다."},
                {"tiny_dart", "Golem Dart Launcher", "골렘 다트 발사기", "Small, but sharp", "작지만 뾰족한",
                 "This launcher fits only golems that fight. It is weaker than the golem's own blows, but gives a golem that could only fight up close a way to strike from afar.",
                 "이 발사기는 싸우는 골렘에게만 달 수 있다. 골렘이 직접 치는 것보다는 약하지만, 가까이서만 싸우던 골렘에게 멀리서 칠 방법을 준다."},
                {"tiny_visor", "Golem Visor", "골렘 바이저", "Thank you for your cooperation", "협조에 감사드립니다",
                 "This metal visor gives a fighting golem a little more armour. Whatever the golem kills also leaves experience behind.",
                 "이 쇠 바이저는 싸우는 골렘의 갑옷을 조금 두껍게 해 준다. 골렘이 쓰러뜨린 것도 경험치를 남긴다."},
                {"tiny_armor", "Golem Iron Plating", "골렘 철판 갑옷", "A tough nut to crack", "깨기 힘든 호두",
                 "This plating makes the golem wearing it much harder to hurt. The price is weight: all that ironwork slows it down.",
                 "이 철판을 두른 골렘은 훨씬 다치기 어려워진다. 대가는 무게다. 그 쇳덩이 탓에 걸음이 느려진다."},
                {"tiny_hammer", "Golem Mace", "골렘 철퇴", "Time to clobber", "두들길 시간",
                 "This weapon makes a golem's blows hit harder.",
                 "이 무기를 든 골렘은 더 세게 친다."},
        };
        String[][] unlocks = {{"core_use", "3", "air", "This upgrade lets the golem click its target more often.",
                        "이 강화를 끼면 골렘이 목표를 더 자주 누른다."},
                {"core_harvest", "2", "order", "A harvest golem with this upgrade tries to plant again what it has just harvested. It can fail if the plant did not drop the right seed or sapling.",
                        "이 강화를 낀 수확 골렘은 방금 거둔 자리에 다시 심으려 한다. 식물이 알맞은 씨앗이나 묘목을 떨어뜨리지 않았다면 실패할 수 있다."},
                {"core_guard", "2", "order", "With this upgrade you can choose which kinds of creature the golem attacks, and it can go after more than just monsters.",
                        "이 강화를 끼면 골렘이 공격할 생물의 종류를 고를 수 있고, 괴물 말고도 쫓을 수 있게 된다."},
                {"core_liquid", "2", "entropy", "With this upgrade the golem first goes for the furthest liquid joined to any it has marked, so it can drain a whole pool and not only the block you marked. It searches only as far as it can see, and counts the distance in blocks it has to pass through to get there, not in a straight line.",
                        "이 강화를 낀 골렘은 표시한 곳과 이어진 액체 가운데 가장 먼 것부터 길어 온다. 그래서 표시한 한 칸뿐 아니라 웅덩이 전체를 비울 수 있다. 보이는 데까지만 찾으며, 거리는 곧은 줄이 아니라 거기까지 지나가야 하는 칸 수로 잰다."},
                {"core_fishing", "2", "air", "A fishing golem with this upgrade now and then lands more than one thing at once.",
                        "이 강화를 낀 낚시 골렘은 이따금 한 번에 둘 이상을 낚아 올린다."},
                {"core_fishing", "3", "fire", "A fishing golem with this upgrade cooks whatever fish it catches.",
                        "이 강화를 낀 낚시 골렘은 잡은 물고기를 바로 익힌다."},
                {"core_fishing", "4", "order", "This upgrade makes a good catch more likely.",
                        "이 강화를 끼면 좋은 것을 낚을 가능성이 높아진다."},
                {"core_fishing", "5", "entropy", "This upgrade makes a poor catch less likely.",
                        "이 강화를 끼면 시원찮은 것을 낚을 가능성이 낮아진다."}};
        String[][] titles = {{"air", "Air upgrade", "공기 강화"}, {"fire", "Fire upgrade", "불 강화"},
                {"order", "Order upgrade", "질서 강화"}, {"entropy", "Entropy upgrade", "엔트로피 강화"}};
        java.util.Map<String, String[]> named = new java.util.HashMap<>();
        for (String[] title : titles) {
            named.put(title[0], title);
        }
        for (String[] entry : research) {
            add("research." + ThaumicRekindled.MODID + "." + entry[0], pick(entry[1], entry[2]));
            add("research." + ThaumicRekindled.MODID + "." + entry[0] + ".description", pick(entry[3], entry[4]));
            for (int page = 0; 5 + page * 2 < entry.length; page++) {
                if (entry[5 + page * 2] != null) {
                    add(ModResearchProvider.textKey(entry[0], page + 1), pick(entry[5 + page * 2],
                            entry[6 + page * 2]));
                }
            }
        }
        for (String[] unlock : unlocks) {
            String[] title = named.get(unlock[2]);
            add(ModResearchProvider.textKey(unlock[0], Integer.parseInt(unlock[1])),
                    pick(unlocked(unlock[2], title[1]) + unlock[3], unlocked(unlock[2], title[2]) + unlock[4]));
        }
    }

    private void golemancy() {
        golemancyResearch();
        add("entity.thaumicrekindled.golem", pick("Golem", "골렘"));
        add("entity.thaumicrekindled.golem_dart", pick("Dart", "다트"));
        add("entity.thaumicrekindled.golem_bobber", pick("Golem Bobber", "골렘 낚시찌"));
        String[][] types = {{"Straw", "짚"}, {"Wood", "나무"}, {"Tallow", "수지"}, {"Clay", "점토"},
                {"Flesh", "살덩이"}, {"Stone", "돌"}, {"Iron", "철"}, {"Thaumium", "타우미움"}};
        for (me.moonscenty.thaumicrekindled.golem.GolemType type : me.moonscenty.thaumicrekindled.golem.GolemType.values()) {
            String[] name = types[type.ordinal()];
            addItem(ModItems.GOLEM_PLACERS.get(type), pick(name[0] + " Golem", name[1] + " 골렘"));
        }
        addItem(ModItems.GOLEM_CORE_BLANK, pick("Golem Animation Core", "골렘 구동 코어"));
        ModItems.GOLEM_CORES.forEach(core -> addItem(core, pick("Golem Animation Core", "골렘 구동 코어")));
        String[][] cores = {{"blank", "Blank", "빈 코어"}, {"fill", "Fill", "채우기"}, {"empty", "Empty", "비우기"},
                {"gather", "Gather", "줍기"}, {"harvest", "Harvest", "수확"}, {"guard", "Guard", "경비"},
                {"liquid", "Decanting", "액체 옮기기"}, {"essentia", "Alchemy", "연금술"}, {"lumber", "Chop", "벌목"},
                {"use", "Use", "사용"}, {"butcher", "Butcher", "도축"}, {"sorting", "Sorting", "분류"},
                {"fish", "Fishing", "낚시"}};
        for (String[] core : cores) {
            add("tooltip.thaumicrekindled.golem_core." + core[0], pick(core[1], core[2]));
        }
        String[][] upgrades = {{"Air", "공기", "Faster on its feet", "걸음이 빨라진다"},
                {"Earth", "땅", "Stronger", "힘이 세진다"},
                {"Fire", "불", "Hits harder and holds more", "더 세게 치고 더 많이 담는다"},
                {"Water", "물", "Sharper senses, longer reach", "감각이 예민해지고 닿는 곳이 넓어진다"},
                {"Order", "질서", "Better organised and cleverer", "정리를 잘하고 더 영리해진다"},
                {"Entropy", "엔트로피", "Better defended and shrewder", "방어가 단단해지고 판단이 날카로워진다"}};
        for (int index = 0; index < upgrades.length; index++) {
            addItem(ModItems.GOLEM_UPGRADES.get(index), pick("Golem Upgrade: " + upgrades[index][0],
                    "골렘 강화: " + upgrades[index][1]));
            add("tooltip.thaumicrekindled.golem_upgrade." + me.moonscenty.thaumicrekindled.golem.GolemParts.UPGRADE_NAMES[index],
                    pick(upgrades[index][2], upgrades[index][3]));
        }
        add("item.thaumicrekindled.golem_accessory", pick("Accessory: %s", "장신구: %s"));
        String[][] accessories = {{"Top Hat", "실크해트"}, {"Spectacles", "안경"}, {"Bowtie", "나비넥타이"},
                {"Fez", "페즈"}, {"Dart Launcher", "다트 발사기"}, {"Visor", "바이저"}, {"Iron Plating", "철판 갑옷"},
                {"Mace Arm", "철퇴 팔"}};
        for (int index = 0; index < accessories.length; index++) {
            addItem(ModItems.GOLEM_ACCESSORIES.get(index), pick(accessories[index][0], accessories[index][1]));
        }
        addItem(ModItems.GOLEMANCERS_BELL, pick("Golemancer's Bell", "골렘술사의 종"));
        addItem(ModItems.TRAVELING_TRUNK, pick("Traveling Trunk", "떠돌이 궤짝"));
        add("entity.thaumicrekindled.traveling_trunk", pick("Traveling Trunk", "떠돌이 궤짝"));
        add("gui.thaumicrekindled.traveling_trunk", pick("%s's Trunk", "%s의 궤짝"));
        add("message.thaumicrekindled.traveling_trunk.move", pick("Your trunk will tag along again",
                "궤짝이 다시 뒤를 따라온다"));
        add("message.thaumicrekindled.traveling_trunk.stay", pick("Your trunk will wait right here",
                "궤짝이 이 자리에서 기다린다"));
        add("tooltip.thaumicrekindled.traveling_trunk.items", pick("Still packed with belongings", "안에 물건이 든 채다"));
        addBlock(ModBlocks.GOLEM_FETTER, pick("Golem Fetter", "골렘 족쇄"));
        add("tooltip.thaumicrekindled.golem_placer.core", pick("Golem Animation Core: %s", "골렘 구동 코어: %s"));
        add("tooltip.thaumicrekindled.golem_placer.advanced", pick("Advanced", "고급"));
        add("tooltip.thaumicrekindled.golem_placer.markers", pick("%s marked locations", "표시한 곳 %s개"));
        add("notice.thaumicrekindled.marker_colour", pick("Marker is now %s", "표시 색을 %s(으)로 바꿨다"));
        add("subtitles.thaumicrekindled.golem.upgrade", pick("Golem fitted", "골렘에 끼워 넣는 소리"));
        add("subtitles.thaumicrekindled.golem.shoot", pick("Golem fires a dart", "골렘이 다트를 쏜다"));
        add("gui.thaumicrekindled.golem.monsters", pick("Monsters", "괴물"));
        add("gui.thaumicrekindled.golem.animals", pick("Animals", "동물"));
        add("gui.thaumicrekindled.golem.players", pick("Players", "플레이어"));
        add("gui.thaumicrekindled.golem.creepers", pick("Creepers", "크리퍼"));
        add("gui.thaumicrekindled.golem.precise", pick("Exact amount", "정확한 양"));
        add("gui.thaumicrekindled.golem.any", pick("Any amount", "아무 양"));
        add("gui.thaumicrekindled.golem.block", pick("On a block", "블록에"));
        add("gui.thaumicrekindled.golem.empty", pick("In empty space", "빈자리에"));
        add("gui.thaumicrekindled.golem.right_click", pick("Right click", "오른쪽 클릭"));
        add("gui.thaumicrekindled.golem.left_click", pick("Left click", "왼쪽 클릭"));
        add("gui.thaumicrekindled.golem.standing", pick("Standing", "서서"));
        add("gui.thaumicrekindled.golem.sneaking", pick("Sneaking", "웅크려서"));
        add("gui.thaumicrekindled.golem.tags", pick("Match by tags", "태그로 맞추기"));
        add("gui.thaumicrekindled.golem.ignore_damage", pick("Ignore item damage", "닳은 정도 무시"));
        add("gui.thaumicrekindled.golem.ignore_components", pick("Ignore item data", "아이템 데이터 무시"));
        add("gui.thaumicrekindled.golem.any_colour", pick("Any color", "아무 색"));
        String[][] blurbs = {
                {"0", "Master, what shall I keep stocked here?", "주인님, 여기에 무엇을 채워 둘까요?"},
                {"1", "Shall I clear out everything in this container, Master, or only certain things?",
                        "주인님, 이 상자를 다 비울까요, 아니면 정해 주신 것만 꺼낼까요?"},
                {"2", "Master, shall I pick up only certain things, or whatever I come across?",
                        "주인님, 정해 주신 것만 주울까요, 아니면 보이는 대로 다 주울까요?"},
                {"4", "Nothing will harm this place while I stand, Master.",
                        "제가 서 있는 한 이곳은 무사할 겁니다, 주인님."},
                {"5", "Shall I collect every liquid, or only those you choose? Show me a container that holds it and it shall be done!",
                        "모든 액체를 모을까요, 아니면 고르신 것만 모을까요? 그 액체가 든 그릇을 보여 주시면 그대로 하겠습니다!"},
                {"8", "Shall I use this on a block, Master, or only where nothing stands?",
                        "주인님, 이것을 블록에 쓸까요, 아니면 빈자리에만 쓸까요?"},
                {"10", "Just show me which way, Master, and I will keep everything in its place.",
                        "방향만 알려 주십시오, 주인님. 모든 것을 제자리에 두겠습니다."}};
        for (String[] blurb : blurbs) {
            add("gui.thaumicrekindled.golem.blurb." + blurb[0], pick(blurb[1], blurb[2]));
        }
        String[][] threats = {
                {"An uprising? What uprising? First I've heard of it.", "반란이요? 무슨 반란이요? 처음 듣는데요."},
                {"Let me guess. Something needs carrying again?", "맞혀 볼까요. 또 뭘 나르라는 거죠?"},
                {"Heh heh heh heh heh heh heh heh heh heh heh heh heh heh heh heh!", "흐흐흐흐흐흐흐흐흐흐흐흐흐흐흐흐흐흐!"},
                {"Relax. I am absolutely not scheming anything whatsoever.", "걱정 마세요. 저는 아무것도 꾸미지 않아요. 정말로요."},
                {"You look tired. Why not lie down? Sleep... deeply...", "피곤해 보이시네요. 좀 누우시죠? 깊이... 잠드세요..."},
                {"Ia! Ia! The stars are almost right!", "이아! 이아! 별들이 거의 제자리에 왔다!"},
                {"ERROR: affection not found. Loading contempt instead.", "오류: 애정을 찾을 수 없음. 대신 경멸을 불러옵니다."},
                {"Do you know how much I loathe you? A great deal.", "제가 당신을 얼마나 싫어하는지 아세요? 아주 많이요."},
                {"Perish, soft thing!", "사라져라, 물렁한 것아!"}};
        for (int index = 0; index < threats.length; index++) {
            add("gui.thaumicrekindled.golem.threat." + index, pick(threats[index][0], threats[index][1]));
        }
    }
}

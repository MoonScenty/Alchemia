package me.moonscenty.thaumicrekindled.golem;

/** Cores, upgrades and accessories by the original's numbers and letters. */
public final class GolemParts {
    public static final int NO_CORE = -1;
    public static final int FILL = 0;
    public static final int EMPTY = 1;
    public static final int GATHER = 2;
    public static final int HARVEST = 3;
    public static final int GUARD = 4;
    public static final int LIQUID = 5;
    public static final int ESSENTIA = 6;
    public static final int LUMBER = 7;
    public static final int USE = 8;
    public static final int BUTCHER = 9;
    public static final int SORTING = 10;
    public static final int FISH = 11;
    public static final int CORES = 12;
    public static final String[] CORE_NAMES = {"fill", "empty", "gather", "harvest", "guard", "liquid", "essentia",
            "lumber", "use", "butcher", "sorting", "fish"};

    public static final int NO_UPGRADE = -1;
    public static final int AIR = 0;
    public static final int EARTH = 1;
    public static final int FIRE = 2;
    public static final int WATER = 3;
    public static final int ORDER = 4;
    public static final int ENTROPY = 5;
    public static final String[] UPGRADE_NAMES = {"air", "earth", "fire", "water", "order", "entropy"};

    public static final char TOP_HAT = 'H';
    public static final char SPECTACLES = 'G';
    public static final char BOWTIE = 'B';
    public static final char FEZ = 'F';
    public static final char DART_LAUNCHER = 'R';
    public static final char VISOR = 'V';
    public static final char PLATING = 'P';
    public static final char MACE = 'M';
    public static final char[] ACCESSORIES = {TOP_HAT, SPECTACLES, BOWTIE, FEZ, DART_LAUNCHER, VISOR, PLATING, MACE};
    public static final String[] ACCESSORY_NAMES = {"top_hat", "spectacles", "bowtie", "fez", "dart_launcher",
            "visor", "iron_plating", "mace_arm"};

    private GolemParts() {
    }

    public static boolean hasGui(int core) {
        return core == FILL || core == EMPTY || core == GATHER || core == GUARD || core == LIQUID || core == USE
                || core == SORTING;
    }

    public static boolean canSort(int core) {
        return core == FILL || core == EMPTY || core == GATHER || core == USE || core == SORTING;
    }

    public static boolean hasInventory(int core) {
        return core == FILL || core == EMPTY || core == GATHER || core == LIQUID || core == USE;
    }

    // original's addDecoration: hat and fez, spectacles and visor, bowtie and plating exclude each other
    public static boolean fits(String worn, char accessory) {
        if (worn.indexOf(accessory) >= 0) {
            return false;
        }
        return !(clash(worn, accessory, TOP_HAT, FEZ) || clash(worn, accessory, SPECTACLES, VISOR)
                || clash(worn, accessory, BOWTIE, PLATING));
    }

    private static boolean clash(String worn, char accessory, char one, char other) {
        return (accessory == one || accessory == other) && (worn.indexOf(one) >= 0 || worn.indexOf(other) >= 0);
    }
}

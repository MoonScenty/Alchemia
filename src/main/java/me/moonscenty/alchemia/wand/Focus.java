package me.moonscenty.alchemia.wand;

import me.moonscenty.alchemia.aspect.AspectList;

// cooldown is in milliseconds, as the original counted it
public record Focus(int colour, AspectList cost, boolean perTick, int cooldown, Spell spell,
        double reach, boolean blocksOnly) {

    public static Focus of(int colour, AspectList cost) {
        return new Focus(colour, cost, false, 0, Spell.NOTHING, Casting.REACH, false);
    }

    public Focus casts(Spell spell) {
        return new Focus(colour, cost, perTick, cooldown, spell, reach, blocksOnly);
    }

    public Focus reaching(double reach, boolean blocksOnly) {
        return new Focus(colour, cost, perTick, cooldown, spell, reach, blocksOnly);
    }

    public Focus heldDown() {
        return new Focus(colour, cost, true, cooldown, spell, reach, blocksOnly);
    }

    public Focus costing(AspectList cost) {
        return new Focus(colour, cost, perTick, cooldown, spell, reach, blocksOnly);
    }

    public Focus letGo() {
        return new Focus(colour, cost, false, cooldown, spell, reach, blocksOnly);
    }

    public Focus cooldown(int milliseconds) {
        return new Focus(colour, cost, perTick, milliseconds, spell, reach, blocksOnly);
    }
}

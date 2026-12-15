package me.moonscenty.alchemia.wand;

import me.moonscenty.alchemia.aspect.AspectList;

// cooldown is in milliseconds, as the original counted it; cost is in hundredths of vis.
// paysItself: the spell takes the cost itself, as often as the original did
public record Focus(int colour, AspectList cost, boolean perTick, int cooldown, Spell spell,
        double reach, boolean blocksOnly, boolean paysItself) {

    public static Focus of(int colour, AspectList cost) {
        return new Focus(colour, cost, false, 0, Spell.NOTHING, Casting.REACH, false, false);
    }

    public Focus casts(Spell spell) {
        return new Focus(colour, cost, perTick, cooldown, spell, reach, blocksOnly, paysItself);
    }

    public Focus reaching(double reach, boolean blocksOnly) {
        return new Focus(colour, cost, perTick, cooldown, spell, reach, blocksOnly, paysItself);
    }

    public Focus heldDown() {
        return new Focus(colour, cost, true, cooldown, spell, reach, blocksOnly, paysItself);
    }

    public Focus costing(AspectList cost) {
        return new Focus(colour, cost, perTick, cooldown, spell, reach, blocksOnly, paysItself);
    }

    public Focus letGo() {
        return new Focus(colour, cost, false, cooldown, spell, reach, blocksOnly, paysItself);
    }

    public Focus paidBySpell() {
        return new Focus(colour, cost, perTick, cooldown, spell, reach, blocksOnly, true);
    }

    // original isVisCostPerTick: held foci that wait between casts are charged by the cast
    public boolean chargedByTheTick() {
        return perTick && cooldown <= 0;
    }

    public Focus cooldown(int milliseconds) {
        return new Focus(colour, cost, perTick, milliseconds, spell, reach, blocksOnly, paysItself);
    }
}

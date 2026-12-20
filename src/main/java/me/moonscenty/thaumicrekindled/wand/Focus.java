package me.moonscenty.thaumicrekindled.wand;

import me.moonscenty.thaumicrekindled.aspect.AspectList;

// cooldown is in milliseconds, as the original counted it; cost is in hundredths of vis.
// paysItself: the spell takes the cost itself, as often as the original did
public record Focus(int colour, AspectList cost, boolean perTick, int cooldown, Spell spell,
        double reach, boolean blocksOnly, boolean paysItself, boolean seesLiquids) {

    public static Focus of(int colour, AspectList cost) {
        return new Focus(colour, cost, false, 0, Spell.NOTHING, Casting.REACH, false, false, false);
    }

    public Focus casts(Spell spell) {
        return new Focus(colour, cost, perTick, cooldown, spell, reach, blocksOnly, paysItself, seesLiquids);
    }

    public Focus reaching(double reach, boolean blocksOnly) {
        return new Focus(colour, cost, perTick, cooldown, spell, reach, blocksOnly, paysItself, seesLiquids);
    }

    public Focus heldDown() {
        return new Focus(colour, cost, true, cooldown, spell, reach, blocksOnly, paysItself, seesLiquids);
    }

    public Focus costing(AspectList cost) {
        return new Focus(colour, cost, perTick, cooldown, spell, reach, blocksOnly, paysItself, seesLiquids);
    }

    public Focus letGo() {
        return new Focus(colour, cost, false, cooldown, spell, reach, blocksOnly, paysItself, seesLiquids);
    }

    // original: the wand's own ray, which stops at water and lava
    public Focus wet() {
        return new Focus(colour, cost, perTick, cooldown, spell, reach, blocksOnly, paysItself, true);
    }

    public Focus paidBySpell() {
        return new Focus(colour, cost, perTick, cooldown, spell, reach, blocksOnly, true, seesLiquids);
    }

    // original isVisCostPerTick: held foci that wait between casts are charged by the cast
    public boolean chargedByTheTick() {
        return perTick && cooldown <= 0;
    }

    public Focus cooldown(int milliseconds) {
        return new Focus(colour, cost, perTick, milliseconds, spell, reach, blocksOnly, paysItself, seesLiquids);
    }
}

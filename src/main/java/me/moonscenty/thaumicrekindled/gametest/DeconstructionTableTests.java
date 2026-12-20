package me.moonscenty.thaumicrekindled.gametest;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.block.entity.DeconstructionTableBlockEntity;
import me.moonscenty.thaumicrekindled.menu.DeconstructionTableMenu;
import me.moonscenty.thaumicrekindled.player.PlayerKnowledge;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ThaumicRekindled.MODID)
@PrefixGameTestTemplate(false)
public class DeconstructionTableTests {
    private static final String TEMPLATE = "empty_32x40x32";

    @GameTest(template = TEMPLATE, timeoutTicks = 3000)
    public static void theTableBreaksThingsDownToAPrimal(GameTestHelper helper) {
        BlockPos at = new BlockPos(1, 1, 1);
        helper.setBlock(at, ModBlocks.DECONSTRUCTION_TABLE.get());
        DeconstructionTableBlockEntity table = helper.getBlockEntity(at);
        helper.assertFalse(table.canPlaceItem(0, new ItemStack(Items.BARRIER)), "a thing of no aspects is refused");
        table.setItem(0, new ItemStack(Items.IRON_INGOT, 64));
        helper.succeedWhen(() -> {
            helper.assertTrue(table.aspect() != null, "nothing made out yet");
            helper.assertTrue(table.aspect().value().components().isEmpty(), "only a primal is left");
            var read = table.aspect();
            Player player = helper.makeMockPlayer(GameType.SURVIVAL);
            player.setPos(helper.absoluteVec(at.getCenter()));
            int before = PlayerKnowledge.of(player).points(read);
            DeconstructionTableMenu menu = new DeconstructionTableMenu(0, player.getInventory(), table, table.data(),
                    table.getBlockPos());
            helper.assertTrue(menu.clickMenuButton(player, DeconstructionTableMenu.TAKE_BUTTON), "it can be taken");
            helper.assertValueEqual(PlayerKnowledge.of(player).points(read), before + 1, "for one point");
            helper.assertTrue(table.aspect() == null, "and the table is clear again");
        });
    }
}

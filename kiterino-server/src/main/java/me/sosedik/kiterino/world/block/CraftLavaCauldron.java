package me.sosedik.kiterino.world.block;

import com.google.common.base.Preconditions;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.bukkit.block.data.Levelled;
import org.bukkit.craftbukkit.block.data.CraftBlockData;
import org.jspecify.annotations.NullMarked;

/**
 * Lava cauldron block data; levelled if lava cauldrons have levels,
 * otherwise always at its only (full) level
 */
@NullMarked
// Kiterino - Configurable cauldron levels
public class CraftLavaCauldron extends CraftBlockData implements Levelled {

    public CraftLavaCauldron(BlockState state) {
        super(state);
    }

    @Override
    public int getLevel() {
        return CauldronLevels.getLevel(this.getState());
    }

    @Override
    public void setLevel(int level) {
        Preconditions.checkArgument(level >= this.getMinimumLevel() && level <= this.getMaximumLevel(), "Level %s is out of the [%s, %s] range", level, this.getMinimumLevel(), this.getMaximumLevel());
        if (!CauldronLevels.lavaHasLevels()) return;

        this.set(LayeredCauldronBlock.LEVEL, level);
    }

    @Override
    public int getMinimumLevel() {
        return 1;
    }

    @Override
    public int getMaximumLevel() {
        return CauldronLevels.lava.maxLevel();
    }

}

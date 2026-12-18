package me.sosedik.kiterino.world.block;

import java.util.Iterator;
import net.minecraft.core.IdMap;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChorusFlowerBlock;
import net.minecraft.world.level.block.DaylightDetectorBlock;
import net.minecraft.world.level.block.FarmlandBlock;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.GrowingPlantHeadBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.NoteBlock;
import net.minecraft.world.level.block.SculkSensorBlock;
import net.minecraft.world.level.block.TripWireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.block.state.properties.SculkSensorPhase;
import org.bukkit.craftbukkit.block.CraftBlockState;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * Network-only view of {@link net.minecraft.world.level.block.Block#BLOCK_STATE_REGISTRY}.
 * <p>
 * Ids are disguised for clients only (custom blocks and some faked vanilla states);
 * the wrapped registry stays untouched, as chunk storage relies on its real ids.
 */
@NullMarked
// Kiterino - Data-driven blocks
public final class KiterinoBlockStateIdMapper implements IdMap<BlockState> {

    /**
     * Id of the last vanilla block state; custom block states are registered after it.
     */
    public static int lastVanillaBlockStateId = 0;

    private final IdMap<BlockState> registry;

    /**
     * Creates a client view over the given registry.
     *
     * @param registry server-side block state registry
     */
    public KiterinoBlockStateIdMapper(IdMap<BlockState> registry) {
        this.registry = registry;
    }

    /**
     * Gets the id the client should see for the given state.
     * Custom blocks are sent as their client-side disguise,
     * vanilla states go through {@link #replaceVanillaState(BlockState)}.
     *
     * @param value server-side block state
     * @return client-side block state id
     */
    @Override
    public int getId(BlockState value) {
        if (!(value.getBlock() instanceof KiterinoBlock kiterinoBlock)) {
            value = replaceVanillaState(value); // Kiterino - Fake some vanilla block states
            return this.registry.getId(value);
        }

        org.bukkit.block.BlockState bukkitState = kiterinoBlock.serializeBlockToClient(value);
        return bukkitState == null ? this.registry.getId(value) : this.registry.getId(((CraftBlockState) bukkitState).getHandle());
    }

    @Override
    public @Nullable BlockState byId(int id) {
        return this.registry.byId(id);
    }

    @Override
    public int size() {
        return this.registry.size();
    }

    @Override
    public Iterator<BlockState> iterator() {
        return this.registry.iterator();
    }

    /**
     * Gets the id map to use when sending values of the given registry to clients.
     *
     * @param registry server-side registry
     * @param <T> value type
     * @return client id map, or the registry itself if it needs no disguising
     */
    @SuppressWarnings("unchecked")
    public static <T> IdMap<T> networkView(IdMap<T> registry) {
        return registry == net.minecraft.world.level.block.Block.BLOCK_STATE_REGISTRY ? (IdMap<T>) net.minecraft.world.level.block.Block.CLIENT_BLOCK_STATE_REGISTRY : registry;
    }

    // Kiterino start - Fake some vanilla block states
    /**
     * Collapses vanilla block states whose variants are reserved for custom blocks
     * (e.g. note block notes, leaves distances, tripwire, infested blocks) into a single
     * client-visible state, so that the freed variants can be retextured by the resource pack.
     * <p>
     * Only affects what clients see; the server keeps the real state.
     *
     * @param value server-side vanilla block state
     * @return state to show to clients
     */
    public static BlockState replaceVanillaState(BlockState value) {
        if (value.is(Blocks.NOTE_BLOCK)) {
            return value.setValue(NoteBlock.INSTRUMENT, NoteBlockInstrument.BANJO)
                    .setValue(NoteBlock.NOTE, 0)
                    .setValue(NoteBlock.POWERED, true);
        }
        if (value.is(BlockTags.LEAVES)) {
            return value.setValue(LeavesBlock.DISTANCE, 7)
                    .setValue(LeavesBlock.PERSISTENT, false);
        }
        if (value.is(Blocks.TRIPWIRE)) {
            return value.setValue(TripWireBlock.ATTACHED, true)
                    .setValue(TripWireBlock.POWERED, false);
        }
        if (value.is(Blocks.SCULK_SENSOR)) {
            if (value.getValue(SculkSensorBlock.PHASE) != SculkSensorPhase.ACTIVE) {
                return value.setValue(SculkSensorBlock.POWER, 0);
            }
            return value;
        }
        if (value.is(Blocks.FIRE)) {
            return value.setValue(FireBlock.AGE, 0);
        }
        if (value.is(Blocks.DAYLIGHT_DETECTOR)) {
            return value.setValue(DaylightDetectorBlock.POWER, 0);
        }
        if (value.is(Blocks.TWISTING_VINES) || value.is(Blocks.WEEPING_VINES)) {
            return value.setValue(GrowingPlantHeadBlock.AGE, 0);
        }
        if (value.is(Blocks.FARMLAND)) {
            if (value.getValue(FarmlandBlock.MOISTURE) != FarmlandBlock.MAX_MOISTURE) {
                return value.setValue(FarmlandBlock.MOISTURE, 0);
            }
            return value;
        }
        if (value.is(Blocks.CHORUS_FLOWER)) {
            if (value.getValue(ChorusFlowerBlock.AGE) != ChorusFlowerBlock.DEAD_AGE) {
                return value.setValue(ChorusFlowerBlock.AGE, 0);
            }
            return value;
        }
        if (value.is(Blocks.INFESTED_CHISELED_STONE_BRICKS)) {
            return Blocks.CHISELED_STONE_BRICKS.defaultBlockState();
        }
        if (value.is(Blocks.INFESTED_COBBLESTONE)) {
            return Blocks.COBBLESTONE.defaultBlockState();
        }
        if (value.is(Blocks.INFESTED_CRACKED_STONE_BRICKS)) {
            return Blocks.CRACKED_STONE_BRICKS.defaultBlockState();
        }
        if (value.is(Blocks.INFESTED_DEEPSLATE)) {
            return Blocks.DEEPSLATE.defaultBlockState();
        }
        if (value.is(Blocks.INFESTED_STONE)) {
            return Blocks.STONE.defaultBlockState();
        }
        if (value.is(Blocks.INFESTED_STONE_BRICKS)) {
            return Blocks.STONE_BRICKS.defaultBlockState();
        }
        if (value.is(Blocks.INFESTED_MOSSY_STONE_BRICKS)) {
            return Blocks.MOSSY_STONE_BRICKS.defaultBlockState();
        }
        return value;
    }
    // Kiterino end - Fake some vanilla block states

}

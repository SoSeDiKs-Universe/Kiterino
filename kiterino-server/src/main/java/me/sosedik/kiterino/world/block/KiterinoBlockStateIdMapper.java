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
    // Kiterino start - Configurable cauldron levels
    private volatile int @Nullable [] clientIds;
    private volatile BlockState @Nullable [] clientStates;
    // Kiterino end - Configurable cauldron levels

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
            return toClientId(this.registry.getId(value)); // Kiterino - Configurable cauldron levels
        }

        org.bukkit.block.BlockState bukkitState = kiterinoBlock.serializeBlockToClient(value);
        // Kiterino start - Configurable cauldron levels
        if (bukkitState == null) return toClientId(this.registry.getId(value));

        BlockState clientState = ((CraftBlockState) bukkitState).getHandle();
        // Other vanilla states are kept as is, custom blocks disguise as the variants freed by replaceVanillaState
        if (CauldronLevels.of(clientState) != null) clientState = CauldronLevels.toClientState(clientState);
        return toClientId(this.registry.getId(clientState));
        // Kiterino end - Configurable cauldron levels
    }

    @Override
    public @Nullable BlockState byId(int id) {
        // Kiterino start - Configurable cauldron levels
        BlockState[] states = clientStates();
        if (states == null) return this.registry.byId(id);
        return id >= 0 && id < states.length ? states[id] : null;
        // Kiterino end - Configurable cauldron levels
    }

    @Override
    public int size() {
        // Kiterino start - Configurable cauldron levels
        BlockState[] states = clientStates();
        return states == null ? this.registry.size() : states.length;
        // Kiterino end - Configurable cauldron levels
    }

    // Kiterino start - Configurable cauldron levels
    /**
     * Converts a server-side id into the id the client knows.
     * Vanilla blocks may have server-only states (e.g., extra cauldron levels),
     * which shift the ids of all states registered after them;
     * clients only know the vanilla states, so these are numbered without the server-only ones.
     *
     * @param serverId server-side id of a client-known state
     * @return client-side id
     */
    private int toClientId(int serverId) {
        if (serverId < 0) return serverId;

        int[] ids = this.clientIds;
        if (ids == null) {
            if (clientStates() == null) return serverId;
            ids = this.clientIds;
            if (ids == null) return serverId;
        }
        if (serverId >= ids.length) return serverId; // Custom block states are always disguised; can't happen

        int clientId = ids[serverId];
        return clientId < 0 ? 0 : clientId;
    }

    /**
     * Builds the client ids once all vanilla states are registered
     *
     * @return states by client ids, or {@code null} if the vanilla states aren't registered yet
     */
    private BlockState @Nullable [] clientStates() {
        BlockState[] states = this.clientStates;
        if (states != null) return states;
        if (lastVanillaBlockStateId <= 0) return null;

        synchronized (this) {
            if (this.clientStates != null) return this.clientStates;

            int[] ids = new int[lastVanillaBlockStateId + 1];
            var known = new java.util.ArrayList<BlockState>(ids.length);
            for (int serverId = 0; serverId < ids.length; serverId++) {
                BlockState state = this.registry.byId(serverId);
                if (state == null || !CauldronLevels.isClientKnown(state)) {
                    ids[serverId] = -1;
                    continue;
                }

                ids[serverId] = known.size();
                known.add(state);
            }
            this.clientIds = ids;
            this.clientStates = states = known.toArray(BlockState[]::new);
            return states;
        }
    }
    // Kiterino end - Configurable cauldron levels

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
        if (CauldronLevels.of(value) != null) return CauldronLevels.toClientState(value); // Kiterino - Configurable cauldron levels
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

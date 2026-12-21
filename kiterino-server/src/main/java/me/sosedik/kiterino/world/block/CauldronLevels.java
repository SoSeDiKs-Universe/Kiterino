package me.sosedik.kiterino.world.block;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.bukkit.configuration.file.YamlConfiguration;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * Configurable amount of levels for water, lava and powder snow cauldrons.
 * <p>
 * All filled cauldrons share the {@code level} property ({@link LayeredCauldronBlock#LEVEL}),
 * which is sized for the biggest configured maximum; each cauldron then only uses levels up to its own maximum.
 * Lava cauldrons only get the property if they have more than one level.
 * <p>
 * Clients only know the vanilla levels, so extra levels are shown as the closest vanilla one
 * (see {@link #toClientState(BlockState)}).
 * Chunks remember the maximums they were saved with, so that cauldrons are rescaled
 * when the configuration changes (or when loading vanilla chunks).
 */
@NullMarked
// Kiterino - Configurable cauldron levels
public final class CauldronLevels {

    /**
     * Amount of levels used by the vanilla water and powder snow cauldrons
     */
    public static final int VANILLA_LAYERED_MAX = 3;
    /**
     * Amount of levels used by the vanilla lava cauldron
     */
    public static final int VANILLA_LAVA_MAX = 1;
    /**
     * Chunk tag holding the maximum levels the chunk was saved with
     */
    public static final String CHUNK_TAG = "kiterino:cauldron_levels";

    public static Settings water = Settings.of(VANILLA_LAYERED_MAX);
    public static Settings powderSnow = Settings.of(VANILLA_LAYERED_MAX);
    public static Settings lava = Settings.of(VANILLA_LAVA_MAX);

    private CauldronLevels() {
        throw new IllegalStateException("Utility class");
    }

    /**
     * Levels settings of a cauldron type
     *
     * @param maxLevel the amount of levels a full cauldron has
     * @param bucketLevels levels a bucket adds or takes
     * @param bottleLevels levels a bottle adds or takes
     * @param naturalFillLevels levels added by precipitation and dripstone
     * @param useLevels levels used up by washing items and extinguishing entities
     */
    public record Settings(int maxLevel, int bucketLevels, int bottleLevels, int naturalFillLevels, int useLevels) {

        /**
         * Creates settings that keep the vanilla proportions for the given amount of levels:
         * a bucket fills the whole cauldron, everything else uses a third of it
         *
         * @param maxLevel the amount of levels a full cauldron has
         * @return settings
         */
        public static Settings of(int maxLevel) {
            int third = Math.max(1, Math.round(maxLevel / 3F));
            return new Settings(maxLevel, maxLevel, third, third, third);
        }

    }

    /**
     * Reads the settings from the config.
     * Called early, before blocks are bootstrapped, as the block states depend on them.
     *
     * @param config kiterino config
     */
    public static void load(YamlConfiguration config) {
        water = read(config, "water", VANILLA_LAYERED_MAX);
        powderSnow = read(config, "powder-snow", VANILLA_LAYERED_MAX);
        lava = read(config, "lava", VANILLA_LAVA_MAX);
    }

    private static Settings read(YamlConfiguration config, String type, int vanillaMax) {
        String path = "blocks.cauldrons." + type + ".";
        int maxLevel = Math.clamp(config.getInt(path + "max-level", vanillaMax), 1, 1024);
        Settings defaults = Settings.of(maxLevel);
        return new Settings(
            maxLevel,
            Math.clamp(config.getInt(path + "bucket-levels", defaults.bucketLevels()), 1, maxLevel),
            Math.clamp(config.getInt(path + "bottle-levels", defaults.bottleLevels()), 1, maxLevel),
            Math.clamp(config.getInt(path + "natural-fill-levels", defaults.naturalFillLevels()), 1, maxLevel),
            Math.clamp(config.getInt(path + "use-levels", defaults.useLevels()), 1, maxLevel)
        );
    }

    /**
     * Gets the biggest level a cauldron can have, i.e., the {@code level} property's maximum.
     * Never below the vanilla maximum, as clients know these states.
     *
     * @return the biggest level
     */
    public static int maxPropertyLevel() {
        return Math.max(VANILLA_LAYERED_MAX, Math.max(water.maxLevel(), Math.max(powderSnow.maxLevel(), lava.maxLevel())));
    }

    /**
     * Checks whether lava cauldrons have levels (the {@code level} property)
     *
     * @return whether lava cauldrons have levels
     */
    public static boolean lavaHasLevels() {
        return lava.maxLevel() > 1;
    }

    /**
     * Gets the settings for the given cauldron block
     *
     * @param block block
     * @return settings, or {@code null} if the block is not a filled cauldron
     */
    public static @Nullable Settings of(Block block) {
        if (block == Blocks.WATER_CAULDRON) return water;
        if (block == Blocks.POWDER_SNOW_CAULDRON) return powderSnow;
        if (block == Blocks.LAVA_CAULDRON) return lava;
        return null;
    }

    /**
     * Gets the settings for the given cauldron state
     *
     * @param state block state
     * @return settings, or {@code null} if the state is not a filled cauldron
     */
    public static @Nullable Settings of(BlockState state) {
        return of(state.getBlock());
    }

    /**
     * Gets the level of a filled cauldron
     *
     * @param state cauldron state
     * @return the level, or {@code 0} if the state is not a filled cauldron
     */
    public static int getLevel(BlockState state) {
        Settings settings = of(state);
        if (settings == null) return 0;
        if (!state.hasProperty(LayeredCauldronBlock.LEVEL)) return settings.maxLevel();

        return Math.min(state.getValue(LayeredCauldronBlock.LEVEL), settings.maxLevel());
    }

    /**
     * Checks whether the cauldron is full
     *
     * @param state cauldron state
     * @return whether the cauldron is full
     */
    public static boolean isFull(BlockState state) {
        Settings settings = of(state);
        return settings != null && getLevel(state) >= settings.maxLevel();
    }

    /**
     * Gets the state of the given cauldron block with the given level
     *
     * @param block filled cauldron block
     * @param level level, an empty cauldron if {@code 0} or lower
     * @return cauldron state
     */
    public static BlockState withLevel(Block block, int level) {
        if (level <= 0) return Blocks.CAULDRON.defaultBlockState();

        BlockState state = block.defaultBlockState();
        Settings settings = of(block);
        if (settings == null) return state;
        if (!state.hasProperty(LayeredCauldronBlock.LEVEL)) return state;

        return state.setValue(LayeredCauldronBlock.LEVEL, Math.min(level, settings.maxLevel()));
    }

    /**
     * Gets the full state of the given cauldron block
     *
     * @param block filled cauldron block
     * @return full cauldron state
     */
    public static BlockState full(Block block) {
        Settings settings = of(block);
        return settings == null ? block.defaultBlockState() : withLevel(block, settings.maxLevel());
    }

    /**
     * Gets the cauldron's state with the given amount of levels added (or removed if negative)
     *
     * @param state cauldron state
     * @param levels levels to add
     * @return new cauldron state, an empty cauldron if no levels are left
     */
    public static BlockState addLevels(BlockState state, int levels) {
        return withLevel(state.getBlock(), getLevel(state) + levels);
    }

    /**
     * Rescales the level from one maximum to another, keeping the fullness
     *
     * @param level level
     * @param fromMax maximum the level is relative to
     * @param toMax new maximum
     * @return rescaled level, at least {@code 1}
     */
    public static int rescale(int level, int fromMax, int toMax) {
        if (fromMax == toMax) return level;

        return Math.clamp(Math.round((float) level * toMax / fromMax), 1, toMax);
    }

    /**
     * Gets the liquid's height in pixels, the same as vanilla for vanilla levels
     * (from 9 for the first of 3 levels up to 15 for a full cauldron)
     *
     * @param level level
     * @param maxLevel maximum level
     * @return content height in pixels
     */
    public static double getPixelContentHeight(int level, int maxLevel) {
        return 6.0 + 9.0 * level / maxLevel;
    }

    /**
     * Gets the liquid's height in blocks
     *
     * @param state cauldron state
     * @return content height, {@code 0} if the state is not a filled cauldron
     */
    public static double getContentHeight(BlockState state) {
        Settings settings = of(state);
        if (settings == null) return 0;

        return getPixelContentHeight(getLevel(state), settings.maxLevel()) / 16.0;
    }

    /**
     * Gets the comparator output: the level as is when it fits into a redstone signal (as in vanilla),
     * otherwise the fullness scaled to {@code 1-15}
     *
     * @param state cauldron state
     * @return comparator output
     */
    public static int getAnalogOutputSignal(BlockState state) {
        Settings settings = of(state);
        if (settings == null) return 0;

        int level = getLevel(state);
        if (settings.maxLevel() <= 15) return level;

        return Mth.ceil(level * 15F / settings.maxLevel());
    }

    // Client states

    /**
     * Checks whether the client knows the given state, i.e., whether it exists in vanilla
     *
     * @param state block state
     * @return whether vanilla has this state
     */
    public static boolean isClientKnown(BlockState state) {
        if (state.is(Blocks.LAVA_CAULDRON)) {
            return !state.hasProperty(LayeredCauldronBlock.LEVEL) || state.getValue(LayeredCauldronBlock.LEVEL) == lava.maxLevel();
        }
        if (state.is(Blocks.WATER_CAULDRON) || state.is(Blocks.POWDER_SNOW_CAULDRON)) {
            return state.getValue(LayeredCauldronBlock.LEVEL) <= VANILLA_LAYERED_MAX;
        }
        return true;
    }

    /**
     * Gets the vanilla state to show to clients
     *
     * @param state server-side state
     * @return client-side state
     */
    public static BlockState toClientState(BlockState state) {
        if (state.is(Blocks.LAVA_CAULDRON)) {
            return lavaHasLevels() ? state.setValue(LayeredCauldronBlock.LEVEL, lava.maxLevel()) : state;
        }

        Settings settings = of(state);
        if (settings == null) return state;
        if (settings.maxLevel() == VANILLA_LAYERED_MAX) return state;

        int level = Math.clamp(Mth.ceil((float) getLevel(state) * VANILLA_LAYERED_MAX / settings.maxLevel()), 1, VANILLA_LAYERED_MAX);
        return state.setValue(LayeredCauldronBlock.LEVEL, level);
    }

    // Chunk storage

    /**
     * Stores the current maximum levels in the chunk tag
     *
     * @param chunkTag chunk tag
     */
    public static void writeChunkTag(CompoundTag chunkTag) {
        if (water.maxLevel() == VANILLA_LAYERED_MAX && powderSnow.maxLevel() == VANILLA_LAYERED_MAX && lava.maxLevel() == VANILLA_LAVA_MAX) return;

        var tag = new CompoundTag();
        tag.putInt("water", water.maxLevel());
        tag.putInt("powder_snow", powderSnow.maxLevel());
        tag.putInt("lava", lava.maxLevel());
        chunkTag.put(CHUNK_TAG, tag);
    }

    /**
     * Rescales cauldron levels in the chunk's block palettes,
     * if the chunk was saved with other maximum levels (vanilla chunks use vanilla maximums)
     *
     * @param chunkTag chunk tag
     */
    public static void rescaleChunkTag(CompoundTag chunkTag) {
        CompoundTag tag = chunkTag.getCompoundOrEmpty(CHUNK_TAG);
        int oldWater = tag.getIntOr("water", VANILLA_LAYERED_MAX);
        int oldPowderSnow = tag.getIntOr("powder_snow", VANILLA_LAYERED_MAX);
        int oldLava = tag.getIntOr("lava", VANILLA_LAVA_MAX);
        if (oldWater == water.maxLevel() && oldPowderSnow == powderSnow.maxLevel() && oldLava == lava.maxLevel()) return;

        ListTag sections = chunkTag.getListOrEmpty("sections");
        for (int i = 0; i < sections.size(); i++) {
            CompoundTag section = sections.getCompound(i).orElse(null);
            if (section == null) continue;

            ListTag palette = section.getCompoundOrEmpty("block_states").getListOrEmpty("palette");
            for (int j = 0; j < palette.size(); j++) {
                CompoundTag entry = palette.getCompound(j).orElse(null);
                if (entry == null) continue;

                switch (entry.getStringOr("Name", "")) {
                    case "minecraft:water_cauldron" -> rescaleEntry(entry, oldWater, water.maxLevel());
                    case "minecraft:powder_snow_cauldron" -> rescaleEntry(entry, oldPowderSnow, powderSnow.maxLevel());
                    case "minecraft:lava_cauldron" -> rescaleEntry(entry, oldLava, lava.maxLevel());
                    default -> {}
                }
            }
        }
    }

    private static void rescaleEntry(CompoundTag entry, int fromMax, int toMax) {
        if (fromMax == toMax) return;

        CompoundTag properties = entry.getCompoundOrEmpty("Properties");
        if (toMax == 1) {
            // No level property (lava), always full
            properties.remove("level");
            return;
        }

        // A missing level means a cauldron without levels, i.e., a full one
        int level = properties.getString("level").map(CauldronLevels::parseLevel).orElse(fromMax);
        properties.putString("level", String.valueOf(rescale(level, fromMax, toMax)));
        entry.put("Properties", properties);
    }

    private static int parseLevel(String level) {
        try {
            return Integer.parseInt(level);
        } catch (NumberFormatException ignored) {
            return 1;
        }
    }

}

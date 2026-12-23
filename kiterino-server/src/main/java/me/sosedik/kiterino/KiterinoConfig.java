package me.sosedik.kiterino;
import com.google.common.base.Throwables;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.logging.Level;
import me.sosedik.kiterino.world.block.CauldronLevels;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.jspecify.annotations.Nullable;

// Options are kept next to the methods reading them
@SuppressWarnings({"unused", "checkstyle:DeclarationOrder", "checkstyle:EmptyLineSeparator"})
public final class KiterinoConfig {

    private KiterinoConfig() {
        throw new IllegalStateException("Utility class");
    }

    private static final String HEADER = """
            This is the main configuration file for Kiterino
            
            GitHub: https://github.com/SoSeDiKs-Universe/Kiterino
            """;

    private static File configFile;
    public static YamlConfiguration config;
    private static int version;
    static boolean verbose;

    public static void init(File configFile) {
        KiterinoConfig.configFile = configFile;
        config = new YamlConfiguration();
        try {
            config.load(configFile);
        } catch (IOException _) {
        } catch (InvalidConfigurationException ex) {
            Bukkit.getLogger().log(Level.SEVERE, "Could not load kiterino.yml, please correct your syntax errors", ex);
            throw Throwables.propagate(ex);
        }
        config.options().header(HEADER);
        config.options().copyDefaults(true);
        verbose = getBoolean(config, "verbose", false);

        version = getInt(config, "config-version", 1);
        set(config, "config-version", 1);

        readConfig(KiterinoConfig.class, null);
    }

    static void readConfig(Class<?> clazz, @Nullable Object instance) {
        readConfig(configFile, config, clazz, instance);
    }

    public static void readConfig(File configFile, YamlConfiguration config, Class<?> clazz, @Nullable Object instance) {
        for (Method method : clazz.getDeclaredMethods()) {
            if (!Modifier.isPrivate(method.getModifiers())) continue;
            if (method.getParameterTypes().length != 0) continue;
            if (method.getReturnType() != Void.TYPE) continue;

            try {
                method.setAccessible(true);
                method.invoke(instance);
            } catch (InvocationTargetException ex) {
                throw Throwables.propagate(ex.getCause());
            } catch (Exception ex) {
                Bukkit.getLogger().log(Level.SEVERE, "Error invoking " + method, ex);
            }
        }

        try {
            config.save(configFile);
        } catch (IOException ex) {
            Bukkit.getLogger().log(Level.SEVERE, "Could not save " + configFile, ex);
        }
    }

    public static void log(String s) {
        if (verbose) {
            log(Level.INFO, s);
        }
    }

    public static void log(Level level, String s) {
        Bukkit.getLogger().log(level, s);
    }

    public static void log(Level level, String s, Throwable throwable) {
        Bukkit.getLogger().log(level, s, throwable);
    }

    public static void set(YamlConfiguration config, String path, @Nullable Object val, String... comments) {
        config.addDefault(path, val);
        config.set(path, val);
        if (comments.length > 0) config.setComments(path, List.of(comments));
    }

    public static boolean getBoolean(YamlConfiguration config, String path, boolean def, String... comments) {
        config.addDefault(path, def);
        if (comments.length > 0) config.setComments(path, List.of(comments));
        return config.getBoolean(path, def);
    }

    public static int getInt(YamlConfiguration config, String path, int def, String... comments) {
        config.addDefault(path, def);
        if (comments.length > 0) config.setComments(path, List.of(comments));
        return config.getInt(path, def);
    }

    public static float getFloat(YamlConfiguration config, String path, float def, String... comments) {
        return (float) getDouble(config, path, def, comments);
    }

    public static double getDouble(YamlConfiguration config, String path, double def, String... comments) {
        config.addDefault(path, def);
        if (comments.length > 0) config.setComments(path, List.of(comments));
        return config.getDouble(path, def);
    }

    public static <T> List<T> getList(YamlConfiguration config, String path, @Nullable List<T> def, String... comments) {
        config.addDefault(path, def);
        if (comments.length > 0) config.setComments(path, List.of(comments));
        return (List<T>) config.getList(path, def);
    }

    public static int getVersion() {
        return version;
    }

    // Kiterino start - Item Modifiers API
    public static boolean itemModifiersLogMissingIds;
    public static boolean disableCraftableRecipes;
    public static volatile ItemModifiersOrder itemModifiersOrder = new ItemModifiersOrder(List.of(), Map.of());
    private static void itemModifiers() {
        itemModifiersLogMissingIds = getBoolean(config, "item-modifiers.log-missing-ids", true, "Whether to log the id if the item modifier's id is missing in modification order");
        disableCraftableRecipes = getBoolean(config, "item-modifiers.disable-craftable-recipes", false, "Disables the recipe book from showing craftable recipes");
        List<NamespacedKey> ids = new ArrayList<>();
        Map<NamespacedKey, ItemModifiersOrder.EmptyLine> emptyLines = new HashMap<>();
        for (Object entry : getList(config, "item-modifiers.modification-order", List.<String>of(), "List of item modifier ids, determines modification order")) {
            String id = String.valueOf(entry);
            if (id.startsWith("empty_line|")) {
                String[] parts = id.split("\\|");
                NamespacedKey after = parts.length == 3 ? NamespacedKey.fromString(parts[1]) : null;
                NamespacedKey before = parts.length == 3 ? NamespacedKey.fromString(parts[2]) : null;
                if (after == null || before == null) {
                    log(Level.SEVERE, "Invalid item modifier empty line entry, expected \"empty_line|<modifier id>|<modifier id>\": " + id);
                    continue;
                }

                NamespacedKey lineId = new NamespacedKey(ItemModifiersOrder.EMPTY_LINE_NAMESPACE, "line_" + emptyLines.size());
                emptyLines.put(lineId, new ItemModifiersOrder.EmptyLine(after, before));
                ids.add(lineId);
                continue;
            }

            NamespacedKey modifierId = NamespacedKey.fromString(id);
            if (modifierId == null) {
                log(Level.SEVERE, "Invalid item modifier id in modification order: " + id);
                continue;
            }

            ids.add(modifierId);
        }

        // Keep modifiers that were forced into the order at runtime (config reloads)
        ItemModifiersOrder previous = itemModifiersOrder;
        for (NamespacedKey forcedId : previous.forcedIds()) {
            if (!ids.contains(forcedId)) {
                ids.add(forcedId);
            }
        }
        itemModifiersOrder = new ItemModifiersOrder(List.copyOf(ids), Map.copyOf(emptyLines), previous.forcedIds());
    }

    /**
     * Appends the modifier to the end of the modification order, if it's missing there.
     *
     * @param modifierId modifier id
     * @return whether the modifier was missing and has been added
     */
    public static synchronized boolean forceItemModifier(NamespacedKey modifierId) {
        ItemModifiersOrder order = itemModifiersOrder;
        if (order.ids().contains(modifierId)) {
            return false;
        }

        List<NamespacedKey> ids = new ArrayList<>(order.ids());
        ids.add(modifierId);
        Set<NamespacedKey> forcedIds = new HashSet<>(order.forcedIds());
        forcedIds.add(modifierId);
        itemModifiersOrder = new ItemModifiersOrder(List.copyOf(ids), order.emptyLines(), Set.copyOf(forcedIds));
        return true;
    }

    /**
     * Immutable item modifiers order.
     *
     * @param ids        modifier ids in order, including synthetic {@link #EMPTY_LINE_NAMESPACE} ids
     * @param emptyLines empty lines mapped by their synthetic ids
     * @param forcedIds  ids that weren't present in config, but were forced in at runtime
     */
    public record ItemModifiersOrder(List<NamespacedKey> ids, Map<NamespacedKey, EmptyLine> emptyLines, Set<NamespacedKey> forcedIds) {

        public static final String EMPTY_LINE_NAMESPACE = "empty_line";

        public ItemModifiersOrder(List<NamespacedKey> ids, Map<NamespacedKey, EmptyLine> emptyLines) {
            this(ids, emptyLines, Set.of());
        }

        /**
         * Empty line between the lore added by two modifiers.
         *
         * @param after  modifier whose lore goes before the line
         * @param before modifier whose lore goes after the line
         */
        public record EmptyLine(NamespacedKey after, NamespacedKey before) { }

    }
    // Kiterino end - Item Modifiers API

    // Kiterino start - Parse hover events
    public static boolean parseItemHoversEverywhere;
    private static void parseItemHoversEverywhere() {
        parseItemHoversEverywhere = getBoolean(config, "item-modifiers.apply-modifiers-on-all-hover", false, "Apply item modifiers on all show_item hover events in text components.", "By default, they are applied only to system chat messages.", "Only enable if your client is getting kicked due to injected items.");
    }
    // Kiterino end - Parse hover events

    // Kiterino start - Prevent creative from overriding items
    public static boolean preventCreativeItemOverride;
    private static void preventCreativeItemsOverride() {
        preventCreativeItemOverride = getBoolean(config, "items.prevent-creative-override", true, "Prevent creative from overriding items");
    }
    // Kiterino end - Prevent creative from overriding items

    // Kiterino start - Allow server-side translatables on items
    public static boolean denyServerTranslatablesOnItems;
    private static void allowServerTranslatablesOnItems() {
        denyServerTranslatablesOnItems = !getBoolean(config, "items.allow-server-translatables", true, "Apply server-side translatables to items before sending to the client");
    }
    // Kiterino end - Allow server-side translatables on items

    // Kiterino start - Less limited recipe matcher
    public static boolean allowDamagedItemsInRecipeBook;
    public static boolean allowEnchantedItemsInRecipeBook;
    public static boolean allowRenamedItemsInRecipeBook;
    private static void lessLimitedCraftingBook() {
        allowDamagedItemsInRecipeBook = getBoolean(config, "recipe-matcher.allow-damaged-items", false, "Allow using damaged items when searching for items");
        allowEnchantedItemsInRecipeBook = getBoolean(config, "recipe-matcher.allow-enchanted-items", false, "Allow using items with enchantments when searching for items");
        allowRenamedItemsInRecipeBook = getBoolean(config, "recipe-matcher.allow-renamed-items", false, "Allow using items with custom names (i.e., renamed in anvil) when searching for items");
    }
    // Kiterino end - Less limited recipe matcher

    // Kiterino start - No collision for leaves
    public static boolean noCollisionForLeaves = false; // Read early in Main, as block properties are set during bootstrap
    private static void noCollisionForLeaves() {
        // Only writes the default; the value itself can't change after bootstrap
        getBoolean(config, "blocks.leaves.disable-collision", false, "Disable server-side collision for leaves (requires a restart)");
    }
    // Kiterino end - No collision for leaves

    // Kiterino start - Configurable cauldron levels
    private static void cauldronLevels() {
        // Only writes the defaults; the values are read early in Main, as block states depend on them
        getInt(config, "blocks.cauldrons.water.max-level", CauldronLevels.water.maxLevel());
        getInt(config, "blocks.cauldrons.powder-snow.max-level", CauldronLevels.powderSnow.maxLevel());
        getInt(config, "blocks.cauldrons.lava.max-level", CauldronLevels.lava.maxLevel());
        config.setComments("blocks.cauldrons", List.of(
            "Levels of filled cauldrons (requires a restart).",
            "Clients see the closest vanilla level; existing cauldrons are rescaled to keep their fullness.",
            "Besides max-level, each cauldron type accepts optional amounts (in levels):",
            "  bucket-levels: added or taken by a bucket (default: max-level)",
            "  bottle-levels: added or taken by a bottle (default: a third of max-level)",
            "  natural-fill-levels: added by precipitation and dripstone (default: a third of max-level)",
            "  use-levels: used up by washing items and extinguishing entities (default: a third of max-level)"
        ));
    }
    // Kiterino end - Configurable cauldron levels

    // Kiterino start - Stats options
    public static boolean aviateRequireItem;
    public static boolean vehicleIgnoreRider;
    public static boolean surviveIgnoreInvulnerability;
    public static boolean awardStatsToRider;
    private static void statsOptions() {
        aviateRequireItem = getBoolean(config, "stats.aviate-require-item", false, "Require a gliding item for aviate statistic"); // Kiterino - Require wearing an item for elytra distance statistics
        vehicleIgnoreRider = getBoolean(config, "stats.vehicle-ignore-rider", false, "Ignore Purpur's riders for vehicle statistics"); // Kiterino - Don't count Purpur's riding towards distance statistics
        surviveIgnoreInvulnerability = getBoolean(config, "stats.survive-ignore-vulnerability", false, "Ignore invulnerable players for time since death statistics"); // Kiterino - Ignore invulnerable player for time since death
        awardStatsToRider = getBoolean(config, "stats.award-stats-to-rider", false, "Award things like mob hits/kills to entity's rider"); // Kiterino - Award stats to rider
    }
    // Kiterino end - Stats options

    // Kiterino start - Global wolf options
    public static boolean spawnWildBabyWolves;
    public static float wildBabyWolvesSpawnChance;
    private static void wolfOptions() {
        spawnWildBabyWolves = getBoolean(config, "entity.wolf.spawn-wild-baby-wolves", false, "Whether wild baby wolves can spawn"); // Kiterino - Allow spawning wild baby wolves
        wildBabyWolvesSpawnChance = getFloat(config, "entity.wolf.wild-baby-wolves-spawn-chance", 0.1f, "Chance of a baby wolf if their spawning is allowed"); // Kiterino - Allow spawning wild baby wolves
    }
    // Kiterino end - Global wolf options

}

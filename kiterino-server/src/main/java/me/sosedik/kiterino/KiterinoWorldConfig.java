package me.sosedik.kiterino;
import java.util.List;
import net.kyori.adventure.key.Key;
import org.bukkit.World;
import org.bukkit.configuration.file.YamlConfiguration;
import org.jspecify.annotations.Nullable;

// Options are kept next to the methods reading them
@SuppressWarnings({"checkstyle:DeclarationOrder", "checkstyle:EmptyLineSeparator"})
public final class KiterinoWorldConfig {

    private final YamlConfiguration config;
    private final String worldName;
    private final World.Environment environment;

    public KiterinoWorldConfig(World.Environment environment, Key worldKey) {
        this.config = KiterinoConfig.config;
        this.worldName = worldKey.asString();
        this.environment = environment;

        this.init();
    }

    public void init() {
        this.log("-------- World Settings For [" + this.worldName + "] --------");
        KiterinoConfig.readConfig(KiterinoWorldConfig.class, this);
    }

    public void log(String s) {
        KiterinoConfig.log(s);
    }

    public @Nullable String getString(String path, String def, String... comments) {
        this.config.addDefault("world-settings.default." + path, def);
        if (comments.length > 0) this.config.setComments("world-settings.default." + path, List.of(comments));
        return this.config.getString("world-settings." + this.worldName + "." + path, this.config.getString("world-settings.default." + path));
    }

    public boolean getBoolean(String path, boolean def, String... comments) {
        this.config.addDefault("world-settings.default." + path, def);
        if (comments.length > 0) this.config.setComments("world-settings.default." + path, List.of(comments));
        return this.config.getBoolean("world-settings." + this.worldName + "." + path, this.config.getBoolean("world-settings.default." + path));
    }

    public double getDouble(String path, double def, String... comments) {
        this.config.addDefault("world-settings.default." + path, def);
        if (comments.length > 0) this.config.setComments("world-settings.default." + path, List.of(comments));
        return this.config.getDouble("world-settings." + this.worldName + "." + path, this.config.getDouble("world-settings.default." + path));
    }

    public int getInt(String path, int def, String... comments) {
        this.config.addDefault("world-settings.default." + path, def);
        if (comments.length > 0) this.config.setComments("world-settings.default." + path, List.of(comments));
        return this.config.getInt("world-settings." + this.worldName + "." + path, this.config.getInt("world-settings.default." + path));
    }

    // Kiterino start - Gameplay mechanics
    public boolean fireResistanceResetsFireTicks = false; // Kiterino - Reset fire ticks when having fire resistance
    public boolean doorOpenAIAffectsGates = false; // Kiterino - Allow AI opening fence gates
    public boolean explosionsInFluids = false; // Kiterino - Allow explosions in fluids
    public boolean observersDetectMovingEntities = false; // Kiterino - Observers detect moving entities
    public boolean renderNetherMapsAtDynamicHeight = false; // Kiterino - Render Nether (ceiling) maps at dynamic height
    private void gameplayMechanics() {
        this.fireResistanceResetsFireTicks = this.getBoolean("gameplay-mechanics.fire-resistance-resets-fire-ticks", this.fireResistanceResetsFireTicks, "Having fire resistance potion effect will reset fire ticks");
        this.doorOpenAIAffectsGates = this.getBoolean("gameplay-mechanics.door-open-ai-affects-gates", this.doorOpenAIAffectsGates, "AI for opening doors allows opening gates as well");
        this.explosionsInFluids = this.getBoolean("gameplay-mechanics.explosions-in-fluids", this.explosionsInFluids, "Allow explosions in fluids (e.g., underwater)");
        this.observersDetectMovingEntities = this.getBoolean("gameplay-mechanics.observers-detect-moving-entities", this.observersDetectMovingEntities, "Observers detect moving entities");
        this.renderNetherMapsAtDynamicHeight = this.getBoolean("gameplay-mechanics.render-nether-maps-at-dynamic-height", this.renderNetherMapsAtDynamicHeight, "Render maps created in Nether with Y level dependent on player's Y level upon map creation");
    }
    // Kiterino end - Gameplay mechanics

    // Kiterino start - Sleeping options
    public boolean dayDreaming = false;
    public boolean sleepWithNoBed = false;
    public boolean noAutoWakeUp = false;
    public boolean noWeatherSkip = false;
    private void sleepingOptions() {
        this.dayDreaming = this.getBoolean("gameplay-mechanics.sleep.daydreaming", this.dayDreaming, "Allow sleeping during day without weather");
        this.sleepWithNoBed = this.getBoolean("gameplay-mechanics.sleep.sleep-with-no-bed", this.sleepWithNoBed, "Don't wake up players automatically, even if the bed does not exist");
        this.noAutoWakeUp = this.getBoolean("gameplay-mechanics.sleep.no-auto-wake-up", this.noAutoWakeUp, "Disable automatic wake up after sleeping");
        this.noWeatherSkip = this.getBoolean("gameplay-mechanics.sleep.no-weather-skip", this.noWeatherSkip, "Disable weather skipping after sleeping");
    }
    // Kiterino end - Sleeping options

    // Kiterino start - Bat options
    public boolean batsIgnoreInvisiblePlayers = false; // Kiterino - Bats ignore invisible (by API) players
    public boolean extraBatsOnHalloween = false; // Kiterino - Extra bats on Halloween
    private void batsSettings() {
        this.batsIgnoreInvisiblePlayers = this.getBoolean("entity.bat.ignore-invisible-players", this.batsIgnoreInvisiblePlayers, "Make resting bats ignore players that are marked invisible by API");
        this.extraBatsOnHalloween = this.getBoolean("entity.bat.legacy-halloween-spawn-rules", this.extraBatsOnHalloween, "Restore legacy bat spawn rules during Halloween");
    }
    // Kiterino end - Bat options

    // Kiterino start - Silverfish options
    public boolean moreAnnoyingSilverfish = false;
    private void silverfishOptions() {
        this.moreAnnoyingSilverfish = this.getBoolean("entity.silverfish.more-annoying", this.moreAnnoyingSilverfish, "Makes silverfish produce sounds more often"); // Kiterino - Make silverfishes more annoying
    }
    // Kiterino end - Silverfish options

    // Kiterino start - Ghast options
    public boolean ghastsScreamOutsideNether = false;
    private void ghastOptions() {
        this.ghastsScreamOutsideNether = this.getBoolean("entity.ghast.scream-outside-nether", this.ghastsScreamOutsideNether, "Makes ghasts use scream sound when outside ultrawarm dimensions");
    }
    // Kiterino end - Ghast options

    // Kiterino start - Creeper options
    public boolean creepersStalkPlayers = false; // Kiterino - Creepers stalk players
    private void creeperOptions() {
        this.creepersStalkPlayers = this.getBoolean("entity.creeper.stalk-players", this.creepersStalkPlayers, "Creepers require the target to see them in order to explode");
    }
    // Kiterino end - Creeper options

    // Kiterino start - Projectile options
    public float arrowWaterInertia = 0.6f;
    public boolean applyImpalingOnWetMobs = false;
    private void projectileOptions() {
        this.arrowWaterInertia = (float) this.getDouble("entity.projectile.arrow-water-inertia", this.arrowWaterInertia, "The inertia applied to arrows in water");
        this.applyImpalingOnWetMobs = this.getBoolean("entity.projectile.apply-impaling-on-wet-mobs", this.applyImpalingOnWetMobs, "Trident's Impaling enchantment works on wet mobs");
    }
    // Kiterino end - Projectile options

    public boolean floatingPaintings = false; // Kiterino - Floating paintings
    public boolean accuratePaintingsPickup = false; // Kiterino - Accurate paintings pickup
    public boolean preservePaintingVariants = false; // Kiterino - Preserve variant paintings
    private void hangingOptions() {
        this.floatingPaintings = this.getBoolean("entity.hanging.floating-paintings", this.floatingPaintings, "Paintings can survive without a support block");
        this.accuratePaintingsPickup = this.getBoolean("entity.hanging.acurate-paintings-pickup", this.accuratePaintingsPickup, "Paintings will preserve the art when picked up in creative");
        this.preservePaintingVariants = this.getBoolean("entity.hanging.preserve-painting-variants", this.preservePaintingVariants, "If a painting with a variant was placed, preserve the variant when dropped");
    }

    public boolean boatsBreakOnFall = false; // Kiterino - Boats break on fall
    public boolean includePassengersForCollision = false; // Kiterino - Include vehicle's height in collision
    private void vehicleOptions() {
        this.boatsBreakOnFall = this.getBoolean("entity.vehicle.boats-break-on-fall", this.boatsBreakOnFall, "Boats will break on fall like in old Minecraft versions");
        this.includePassengersForCollision = this.getBoolean("entity.vehicle.include-passengers-for-collision", this.includePassengersForCollision, "Include height of passengers when checking for collision");
    }

    public boolean iceAlwaysMeltInNether = false; // Kiterino - Always melt ice in Nether
    public boolean meltPackedIceInNether = false; // Kiterino - Always melt ice in Nether
    public boolean grassSpreadOnCoarseDirt = false; // Kiterino - Allow grass spread upon coarse dirt
    public boolean campfireAffectedByGravity = false; // Kiterino - Campfire options
    public double campfireBurnOutInRainChance = 0; // Kiterino - Campfire options
    public boolean betterRailPlacement = false; // Kiterino - Allow placing rails on more surfaces
    public boolean noteBlockAirOnAnySide = false; // Kiterino - Note blocks require air on any side
    public boolean reverseNoteBlockPlaying = false; // Kiterino - Reverse note block playing
    public boolean directionalDetectorRails = false; // Kiterino - Directional detector rails
    private void blockOptions() {
        this.iceAlwaysMeltInNether = this.getBoolean("blocks.ice.always-melt-in-nether", this.iceAlwaysMeltInNether, "Make ice melt in ultrawarm dimensions (e.g. Nether) regardless of melting requirements");
        this.meltPackedIceInNether = this.getBoolean("blocks.packed_ice.melt-in-nether", this.meltPackedIceInNether, "Ticks packed ice in ultrawarm dimensions (e.g. Nether) to allow melting it");
        this.grassSpreadOnCoarseDirt = this.getBoolean("blocks.grass_block.spread-on-coarse-dirt", this.grassSpreadOnCoarseDirt, "Make grass block spread onto coarse dirt, turning it into dirt");
        this.campfireAffectedByGravity = this.getBoolean("blocks.campfire.affected-by-gravity", this.campfireAffectedByGravity, "Make campfires affected by gravity (like sand/gravel)");
        this.campfireBurnOutInRainChance = this.getDouble("blocks.campfire.burn-out-in-rain-chance", this.campfireBurnOutInRainChance, "Chance for lit campfires to burnout during rain");
        this.betterRailPlacement = this.getBoolean("blocks.rails.better-placement", this.betterRailPlacement, "Allow placing rails on more surfaces");
        this.noteBlockAirOnAnySide = this.getBoolean("blocks.note_block.allow-air-on-any-side", this.noteBlockAirOnAnySide, "Allow having air on any side to play the note block");
        this.reverseNoteBlockPlaying = this.getBoolean("blocks.note_block.reverse-playing", this.reverseNoteBlockPlaying, "Reverse note block playing when sneaking");
        this.directionalDetectorRails = this.getBoolean("blocks.rail.directional-detector-rails", this.directionalDetectorRails, "Placing magenta glazed terracotta under a detector rail makes it only detect minecarts moving in the direction of the arrow");
    }

}

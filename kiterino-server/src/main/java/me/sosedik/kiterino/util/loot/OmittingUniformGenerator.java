package me.sosedik.kiterino.util.loot;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import org.jspecify.annotations.NullMarked;

import java.util.Set;

// Kiterino - Prevent clashed stew effects
@NullMarked
public record OmittingUniformGenerator(UniformGenerator source, Set<Float> omitted) implements NumberProvider {

    public OmittingUniformGenerator(UniformGenerator source, Float... omitted) {
        this(source, Set.of(omitted));
    }

    private static final int MAX_ATTEMPTS = 32;

    @Override
    public float getFloat(LootContext lootContext) {
        float result = this.source.getFloat(lootContext);
        for (int i = 0; i < MAX_ATTEMPTS && this.omitted.contains(result); i++) { // Don't loop forever if everything is omitted
            result = this.source.getFloat(lootContext);
        }
        return result;
    }

    @Override
    public int getInt(LootContext lootContext) {
        int result = this.source.getInt(lootContext);
        for (int i = 0; i < MAX_ATTEMPTS && this.omitted.contains((float) result); i++) { // Don't loop forever if everything is omitted
            result = this.source.getInt(lootContext);
        }
        return result;
    }

    /**
     * {@inheritDoc}
     * <p>
     * Note: this provider isn't registered, so it can't be encoded
     * (the source's codec is only returned for type lookups).
     */
    @Override
    public MapCodec<? extends NumberProvider> codec() {
        return this.source().codec();
    }

}

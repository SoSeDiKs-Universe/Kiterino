package me.sosedik.kiterino.util;

import com.google.common.base.Suppliers;
import io.papermc.paper.adventure.PaperAdventure;
import me.sosedik.kiterino.KiterinoConfig;
import me.sosedik.kiterino.modifier.item.ItemModifiersHandlerImpl;
import me.sosedik.kiterino.modifier.item.KiterinoItemModifierImpl;
import me.sosedik.kiterino.world.block.KiterinoBlock;
import net.kyori.adventure.key.Key;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.craftbukkit.util.CraftMagicNumbers;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;

import static me.sosedik.kiterino.util.KiterinoUnsafeUtil.getField;

/**
 * Abomination to workaround Material enum
 * This accessibility hack should never be used, ever
 */
@NullMarked
// Kiterino - Injecting custom Materials
public class KiterinoBootstrapMaterialInjectorImpl extends KiterinoEnumExtender<Material> {

    private final List<KiterinoBlock> blocks = new ArrayList<>();
    private final Field materialItemField = getField(CraftMagicNumbers.class, "MATERIAL_ITEM");
    private final Field itemMaterialField = getField(CraftMagicNumbers.class, "ITEM_MATERIAL");
    private final Field materialBlockField = getField(CraftMagicNumbers.class, "MATERIAL_BLOCK");
    private final Field blockMaterialField = getField(CraftMagicNumbers.class, "BLOCK_MATERIAL");
    private final Field byNameField = getField(Material.class, "BY_NAME");
    private final Field idField = getField(Material.class, "id");
    private final Field ctorField = getField(Material.class, "ctor");
    private final Field dataField = getField(Material.class, "data");
    private final Field legacyField = getField(Material.class, "legacy");
    private final Field keyField = getField(Material.class, "key");
    private final Field itemTypeField = getField(Material.class, "itemType");
    private final Field blockTypeField = getField(Material.class, "blockType");
    private final Field materialRegistryMap = getField(Registry.SimpleRegistry.class, "map");

    @Override
    public void injectEnum(Material value) throws Exception {
        NamespacedKey materialKey = value.getKey();
        Identifier key = PaperAdventure.asVanilla(materialKey);
        @Nullable Item item = BuiltInRegistries.ITEM.getOptional(key).orElse(null);
        // Some blocks don't have an item, e.g. fire
        @Nullable Block block = item == null
            ? BuiltInRegistries.BLOCK.getValueOrThrow(ResourceKey.create(Registries.BLOCK, key))
            : (item instanceof BlockItem blockItem ? blockItem.getBlock() : null);

        int ord = value.ordinal();
        growEnumMap((EnumMap<?, ?>) this.materialItemField.get(null),  ord);
        growEnumMap((EnumMap<?, ?>) this.materialBlockField.get(null), ord);

        this.idField.set(value, 1);
        this.legacyField.set(value, false);
        this.ctorField.set(value, org.bukkit.material.MaterialData.class.getConstructor(Material.class, byte.class));
        if (block instanceof KiterinoBlock kiterinoBlock && kiterinoBlock.getBlockDataClasses() != null) {
            this.dataField.set(value, kiterinoBlock.getBlockDataClasses().first());
        } else {
            this.dataField.set(value, org.bukkit.material.MaterialData.class);
        }

        this.itemTypeField.set(value, Suppliers.memoize(() -> Registry.ITEM.get(materialKey)));
        this.blockTypeField.set(value, Suppliers.memoize(() -> Registry.BLOCK.get(materialKey)));

        if (item != null) {
            ((Map<Material, Item>) this.materialItemField.get(null)).put(value, item);
            ((Map<Item, Material>) this.itemMaterialField.get(null)).put(item, value);
        }
        if (block != null) {
            ((Map<Material, Block>) this.materialBlockField.get(null)).put(value, block);
            ((Map<Block, Material>) this.blockMaterialField.get(null)).put(block, value);

            if (block instanceof KiterinoBlock kiterinoBlock)
                this.blocks.add(kiterinoBlock);
        }

        ((Map<NamespacedKey, Material>) this.materialRegistryMap.get(Registry.MATERIAL)).put(materialKey, value);
    }

    @SuppressWarnings({"unchecked", "java:S3011"})
    @Override
    public Material allocateEnum(Key key) {
        try {
            Material material = super.allocateEnum(key);
            this.keyField.set(material, new NamespacedKey(key.namespace(), key.value()));

            String enumName = material.name();
            this.enumNameField.set(material, enumName);
            ((Map<String, Material>) this.byNameField.get(null)).put(enumName, material);

            return material;
        } catch (Exception e) {
            throw new KiterinoEnumExtenderRuntimeException("Couldn't extend Material: " + key, e);
        }
    }

    private void finalizeInject() {
        if (this.allocated.isEmpty()) return;

        injectAllocated();

        this.blocks.forEach(KiterinoBlock::postInit);

        // Kiterino start - Implement packet item faker for injected items
        var modifier = KiterinoItemModifierImpl.MODIFIER_IMPL;
        if (KiterinoConfig.forceItemModifier(modifier.getModifierId())) {
            ItemModifiersHandlerImpl.modifiers.put(modifier.getModifierId(), modifier);
            KiterinoConfig.log(Level.WARNING, "Item modifier with id " + modifier.getModifierId() + " is missing from \"item-modifiers.modification-order\" option, but custom item was injected. Forcing the modifier automatically.");
        } else {
            modifier.register();
        }
        // Kiterino end - Implement packet item faker for injected items
    }

    public static void init() {
        KiterinoBootstrapMaterialInjector.injector = new KiterinoBootstrapMaterialInjectorImpl();
    }

    public static void destruct() {
        ((KiterinoBootstrapMaterialInjectorImpl) KiterinoBootstrapMaterialInjector.injector).finalizeInject();
        KiterinoBootstrapMaterialInjector.injector = null;
    }

}

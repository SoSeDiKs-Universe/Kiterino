package me.sosedik.kiterino.modifier.item.context;

import me.sosedik.kiterino.inventory.InventorySlotHelper;

/**
 * Item modifier context that has a container slot.
 */
public interface SlottedItemModifierContext extends ItemModifierContext {

    /**
     * Gets the raw container slot the item's in.
     *
     * @return slot
     * @see InventorySlotHelper
     */
    int getSlot();

}

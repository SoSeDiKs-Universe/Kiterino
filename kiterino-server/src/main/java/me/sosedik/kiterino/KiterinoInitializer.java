package me.sosedik.kiterino;
import me.sosedik.kiterino.modifier.item.ItemModifiersHandlerImpl;

public final class KiterinoInitializer {

    private KiterinoInitializer() {
        throw new IllegalStateException("Utility class");
    }

    public static void initPostConfig() {
        ItemModifiersHandlerImpl.init();
    }

}

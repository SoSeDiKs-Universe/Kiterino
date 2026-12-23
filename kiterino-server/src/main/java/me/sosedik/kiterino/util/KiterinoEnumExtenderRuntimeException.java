package me.sosedik.kiterino.util;

import org.jspecify.annotations.Nullable;

// Kiterino - Injecting custom Materials
// Kiterino - Injecting custom entities
public class KiterinoEnumExtenderRuntimeException extends RuntimeException {

    public KiterinoEnumExtenderRuntimeException(String message, @Nullable Throwable cause) {
        super(message, cause);
    }

}

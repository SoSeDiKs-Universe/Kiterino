package me.sosedik.kiterino.util;
import java.lang.reflect.Field;
import org.jspecify.annotations.Nullable;
// CHECKSTYLE.OFF: IllegalImport
import sun.misc.Unsafe;
// CHECKSTYLE.ON: IllegalImport

public final class KiterinoUnsafeUtil {

    private static Unsafe unsafe;

    private KiterinoUnsafeUtil() {
        throw new IllegalStateException("Utility class");
    }

    static {
        try {
            Field unsafeField = Unsafe.class.getDeclaredField("theUnsafe");
            unsafeField.setAccessible(true);
            unsafe = (Unsafe) unsafeField.get(null);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static Field getField(Class<?> clazz, String fieldName) {
        try {
            Field field = clazz.getDeclaredField(fieldName);
            field.setAccessible(true);
            return field;
        } catch (NoSuchFieldException e) {
            throw new KiterinoDataInjectorRuntimeException("Couldn't get field", e);
        }
    }

    public static void setField(Field field, @Nullable Object value) {
        Object fieldBase = unsafe.staticFieldBase(field);
        long fieldOffset = unsafe.staticFieldOffset(field);

        unsafe.putObject(fieldBase, fieldOffset, value);
    }

    static <T> T allocateInstance(Class<T> tClass) {
        try {
            return (T) unsafe.allocateInstance(tClass);
        } catch (Exception e) {
            throw new KiterinoDataInjectorRuntimeException("Couldn't allocate new instance", e);
        }
    }

    public static long objectFieldOffset(Class<?> clazz, String name) {
        try {
            return unsafe.objectFieldOffset(clazz.getDeclaredField(name));
        } catch (NoSuchFieldException e) {
            throw new KiterinoDataInjectorRuntimeException("Couldn't get field offset", e);
        }
    }

    public static Object getObject(Object o, long offset) {
        return unsafe.getObject(o, offset);
    }

    public static void putObject(Object o, long offset, Object v) {
        unsafe.putObject(o, offset, v);
    }

}

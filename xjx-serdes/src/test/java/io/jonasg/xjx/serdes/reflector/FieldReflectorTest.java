package io.jonasg.xjx.serdes.reflector;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FieldReflectorTest {

    static class Bean {
        private String secret = "initial";
        public String open = "open";
    }

    @SuppressWarnings("deprecation")
    private static boolean accessible(Field field) {
        return field.isAccessible();
    }

    @Test
    void setResetsAccessibilityForPrivateField() throws Exception {
        Bean bean = new Bean();
        Field field = Bean.class.getDeclaredField("secret");
        FieldReflector reflector = new FieldReflector(field);

        reflector.set(bean, "changed");

        assertFalse(accessible(field));
        assertEquals("changed", reflector.get(bean));
        assertFalse(accessible(field));
    }

    @Test
    void getResetsAccessibilityForPrivateField() throws Exception {
        Bean bean = new Bean();
        Field field = Bean.class.getDeclaredField("secret");
        InstanceField instanceField = new InstanceField(new FieldReflector(field), bean);

        assertEquals("initial", instanceField.getValue());
        assertFalse(accessible(field));
    }

    @Test
    void accessibilityThatWasAlreadySetIsKept() throws Exception {
        Bean bean = new Bean();
        Field field = Bean.class.getDeclaredField("secret");
        field.setAccessible(true);
        FieldReflector reflector = new FieldReflector(field);

        reflector.set(bean, "changed");

        assertTrue(accessible(field));
        assertEquals("changed", new InstanceField(reflector, bean).getValue());
        assertTrue(accessible(field));
    }

    @Test
    void accessibilityIsResetWhenSettingFails() throws Exception {
        Bean bean = new Bean();
        Field field = Bean.class.getDeclaredField("secret");
        FieldReflector reflector = new FieldReflector(field);

        assertThrows(IllegalArgumentException.class, () -> reflector.set(bean, 42));
        assertFalse(accessible(field));
    }
}

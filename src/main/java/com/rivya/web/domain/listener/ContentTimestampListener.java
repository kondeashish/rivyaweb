package com.rivya.web.domain.listener;

import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import java.lang.reflect.Field;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Default JPA entity listener (registered in META-INF/orm.xml) that keeps timestamps current
 * without editing JHipster-generated entities:
 * <ul>
 *   <li>{@code updatedAt} is set on every insert and update, when the entity has that field;</li>
 *   <li>{@code createdAt} is set on insert when it is empty.</li>
 * </ul>
 * The "Last updated" dates on the public website come from these fields.
 */
public class ContentTimestampListener {

    private static final Map<String, Field> FIELDS = new ConcurrentHashMap<>();
    private static final Field NONE;

    static {
        try {
            NONE = ContentTimestampListener.class.getDeclaredField("NONE");
        } catch (NoSuchFieldException e) {
            throw new IllegalStateException(e);
        }
    }

    @PrePersist
    public void beforeInsert(Object entity) {
        Instant now = Instant.now();
        set(entity, "updatedAt", now, true);
        set(entity, "createdAt", now, false);
    }

    @PreUpdate
    public void beforeUpdate(Object entity) {
        set(entity, "updatedAt", Instant.now(), true);
    }

    private static void set(Object entity, String name, Instant value, boolean overwrite) {
        Field f = FIELDS.computeIfAbsent(entity.getClass().getName() + "#" + name, k -> find(entity.getClass(), name));
        if (f == NONE) {
            return;
        }
        try {
            if (overwrite || f.get(entity) == null) {
                f.set(entity, value);
            }
        } catch (IllegalAccessException ignored) {
            // Field not writable: leave it unchanged.
        }
    }

    private static Field find(Class<?> type, String name) {
        for (Class<?> c = type; c != null && c != Object.class; c = c.getSuperclass()) {
            try {
                Field f = c.getDeclaredField(name);
                if (f.getType() == Instant.class) {
                    f.setAccessible(true);
                    return f;
                }
                return NONE;
            } catch (NoSuchFieldException ignored) {
                // keep looking in the superclass
            }
        }
        return NONE;
    }
}

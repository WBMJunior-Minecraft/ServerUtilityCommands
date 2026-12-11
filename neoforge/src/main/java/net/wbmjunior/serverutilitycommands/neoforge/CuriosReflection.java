package net.wbmjunior.serverutilitycommands.neoforge;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.wbmjunior.serverutilitycommands.inventory.CuriosAccess;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Reads and writes Curios slots by name, so the mod neither needs Curios to build nor to run. It uses
 * Curios's public API: CuriosApi.getCuriosInventory(entity) gives a handler whose getCurios() maps each
 * slot type to a stacks handler, and getStacks() on that holds the items.
 */
final class CuriosReflection implements CuriosAccess.Provider {
    private final Method getCuriosInventory;

    private CuriosReflection(Method getCuriosInventory) {
        this.getCuriosInventory = getCuriosInventory;
    }

    static CuriosAccess.Provider create() throws ReflectiveOperationException {
        Class<?> api = Class.forName("top.theillusivec4.curios.api.CuriosApi");
        return new CuriosReflection(api.getMethod("getCuriosInventory", LivingEntity.class));
    }

    @Override
    public List<CuriosAccess.SlotRef> slots(ServerPlayer player) throws ReflectiveOperationException {
        Object result = getCuriosInventory.invoke(null, player);
        Object handler = result instanceof Optional<?> optional ? optional.orElse(null) : result;
        List<CuriosAccess.SlotRef> slots = new ArrayList<>();
        if (handler == null) return slots;
        Map<?, ?> curios = (Map<?, ?>) call(handler, "getCurios");
        for (Map.Entry<?, ?> entry : curios.entrySet()) {
            String type = String.valueOf(entry.getKey());
            Object stacks = call(entry.getValue(), "getStacks");
            int size = (Integer) call(stacks, "getSlots");
            Method get = method(stacks.getClass(), "getStackInSlot", int.class);
            Method set = method(stacks.getClass(), "setStackInSlot", int.class, ItemStack.class);
            for (int i = 0; i < size; i++) slots.add(new Slot(type, stacks, i, get, set));
        }
        return slots;
    }

    private record Slot(String type, Object stacks, int index, Method getter, Method setter) implements CuriosAccess.SlotRef {
        @Override
        public ItemStack get() {
            ItemStack stack = (ItemStack) invoke(getter, stacks, index);
            return stack == null ? ItemStack.EMPTY : stack;
        }

        @Override
        public void set(ItemStack stack) {
            invoke(setter, stacks, index, stack);
        }
    }

    private static Object call(Object target, String name) throws ReflectiveOperationException {
        return method(target.getClass(), name).invoke(target);
    }

    private static Object invoke(Method method, Object target, Object... args) {
        try {
            return method.invoke(target, args);
        } catch (InvocationTargetException e) {
            if (e.getCause() instanceof RuntimeException runtime) throw runtime;
            throw new IllegalStateException(e.getCause());
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    /**
     * A public method of a public class or interface that the object's class has, so it can be called even
     * when the class itself is private to Curios.
     */
    private static Method method(Class<?> type, String name, Class<?>... params) throws NoSuchMethodException {
        Deque<Class<?>> queue = new ArrayDeque<>();
        Set<Class<?>> seen = new HashSet<>();
        queue.add(type);
        while (!queue.isEmpty()) {
            Class<?> current = queue.poll();
            if (!seen.add(current)) continue;
            if (Modifier.isPublic(current.getModifiers())) {
                try {
                    Method method = current.getMethod(name, params);
                    if (Modifier.isPublic(method.getDeclaringClass().getModifiers())) return method;
                } catch (NoSuchMethodException ignored) {
                    // Keep looking in the supertypes.
                }
            }
            if (current.getSuperclass() != null) queue.add(current.getSuperclass());
            queue.addAll(List.of(current.getInterfaces()));
        }
        throw new NoSuchMethodException(type.getName() + "." + name);
    }
}

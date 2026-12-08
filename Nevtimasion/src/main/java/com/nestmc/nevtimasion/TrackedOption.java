package com.nestmc.nevtimasion;

import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;

import java.util.Objects;
import java.util.function.Function;

/**
 * Satu opsi video yang diturunkan sementara. Mengingat nilai asli dan hanya mengembalikannya
 * bila pemain tidak mengubah opsi itu sendiri selama tweak aktif.
 */
final class TrackedOption<T> {
    private final Function<Options, OptionInstance<T>> accessor;
    private T original;
    private T applied;
    private boolean active;

    TrackedOption(Function<Options, OptionInstance<T>> accessor) {
        this.accessor = accessor;
    }

    boolean isActive() {
        return active;
    }

    T original() {
        return original;
    }

    void apply(Options options, T target) {
        OptionInstance<T> option = accessor.apply(options);
        T current = option.get();
        if (!active) {
            if (Objects.equals(current, target)) {
                return;
            }
            original = current;
            active = true;
        } else if (!Objects.equals(current, applied)) {
            // pemain mengubahnya sendiri: serahkan kepada pemain
            active = false;
            return;
        }
        option.set(target);
        applied = option.get();
    }

    void restore(Options options) {
        if (!active) {
            return;
        }
        OptionInstance<T> option = accessor.apply(options);
        if (Objects.equals(option.get(), applied)) {
            option.set(original);
        }
        active = false;
    }
}

package com.nestmc.optiflow;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

/** Layar pengaturan OptiFlow: hanya tombol, tiap tombol langsung mengubah dan menyimpan nilainya. */
public class OptiFlowScreen extends Screen {
    private static final int[] FPS_STEPS = {30, 40, 50, 60, 75, 90, 120, 144};
    private static final int[] STAGE_STEPS = {1, 2, 3, 4, 5};
    private static final int[] RD_STEPS = {2, 4, 6, 8, 10, 12, 16};
    private static final int[] SAFE_STEPS = {0, 5, 10, 16, 24, 32};

    private final Screen parent;
    private int index;

    public OptiFlowScreen(Screen parent) {
        super(Component.literal("OptiFlow"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        index = 0;
        Config c = Config.get();
        int colW = 170;
        int gap = 10;
        int left = this.width / 2 - colW - gap / 2;
        int top = Math.max(30, this.height / 2 - 100);

        Button header = Button.builder(Component.literal("OptiFlow - Pengaturan"), b -> {})
                .bounds(this.width / 2 - colW - gap / 2, top - 28, colW * 2 + gap, 20).build();
        header.active = false;
        this.addRenderableWidget(header);

        toggle(left, top, colW, gap, "Aktif", () -> c.enabled, v -> c.enabled = v);
        cycle(left, top, colW, gap, "Target FPS", FPS_STEPS, () -> c.targetFps, v -> c.targetFps = v);
        cycle(left, top, colW, gap, "Tingkat maks", STAGE_STEPS, () -> c.maxStage, v -> c.maxStage = v);
        toggle(left, top, colW, gap, "Sembunyikan kerumunan", () -> c.hideCrowds, v -> c.hideCrowds = v);
        toggle(left, top, colW, gap, "Kurangi partikel", () -> c.thinParticles, v -> c.thinParticles = v);
        toggle(left, top, colW, gap, "Turunkan opsi video", () -> c.lowerOptions, v -> c.lowerOptions = v);
        toggle(left, top, colW, gap, "Turunkan jarak render", () -> c.lowerRenderDistance, v -> c.lowerRenderDistance = v);
        cycle(left, top, colW, gap, "Jarak render min", RD_STEPS, () -> c.minRenderDistance, v -> c.minRenderDistance = v);
        cycle(left, top, colW, gap, "Aman dalam (blok)", SAFE_STEPS, () -> c.neverHideWithin, v -> c.neverHideWithin = v);

        int rows = (index + 1) / 2;
        this.addRenderableWidget(Button.builder(Component.literal("Selesai"), b -> this.onClose())
                .bounds(this.width / 2 - 100, top + rows * 24 + 12, 200, 20).build());
    }

    private void place(Button button, int left, int top, int colW, int gap) {
        int col = index % 2;
        int row = index / 2;
        button.setX(left + col * (colW + gap));
        button.setY(top + row * 24);
        index++;
        this.addRenderableWidget(button);
    }

    private void toggle(int left, int top, int colW, int gap, String name, BooleanSupplier get, Consumer<Boolean> set) {
        Button[] ref = new Button[1];
        ref[0] = Button.builder(label(name, get.getAsBoolean() ? "Ya" : "Tidak"), b -> {
            set.accept(!get.getAsBoolean());
            Config.save();
            b.setMessage(label(name, get.getAsBoolean() ? "Ya" : "Tidak"));
        }).bounds(0, 0, colW, 20).build();
        place(ref[0], left, top, colW, gap);
    }

    private void cycle(int left, int top, int colW, int gap, String name, int[] steps, IntSupplier get, IntConsumer set) {
        Button button = Button.builder(label(name, String.valueOf(get.getAsInt())), b -> {
            int cur = get.getAsInt();
            int next = steps[0];
            for (int s : steps) {
                if (s > cur) {
                    next = s;
                    break;
                }
            }
            set.accept(next);
            Config.save();
            b.setMessage(label(name, String.valueOf(get.getAsInt())));
        }).bounds(0, 0, colW, 20).build();
        place(button, left, top, colW, gap);
    }

    private static Component label(String name, String value) {
        return Component.literal(name + ": " + value);
    }

    @Override
    public void onClose() {
        Config.save();
        if (this.minecraft != null) {
            this.minecraft.gui.setScreen(parent);
        }
    }
}

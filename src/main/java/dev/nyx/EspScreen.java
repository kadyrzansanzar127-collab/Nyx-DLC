package dev.nyx;

import java.util.function.Consumer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

public final class EspScreen extends Screen {
    private static final String[] MODES = {"Кометы", "Маркер", "Кольцо"};

    public EspScreen() {
        super(Text.literal("Nyx DLC: Target ESP"));
    }

    @Override
    protected void init() {
        Config c = NyxClient.config;
        int x = width / 2 - 100, y = height / 2 - 75;
        button(x, y, "Target ESP: " + (c.enabled ? "вкл" : "выкл"), () -> c.enabled = !c.enabled);
        button(x, y + 22, "Стиль: " + MODES[Math.floorMod(c.mode, 3)], () -> c.mode = Math.floorMod(c.mode + 1, 3));
        button(x, y + 44, "Радуга: " + (c.rainbow ? "вкл" : "выкл"), () -> c.rainbow = !c.rainbow);
        slider(x, y + 66, "Оттенок", c.hue, v -> c.hue = v);
        slider(x, y + 88, "Насыщенность", c.saturation, v -> c.saturation = v);
        slider(x, y + 110, "Яркость", c.value, v -> c.value = v);
    }

    private void button(int x, int y, String label, Runnable action) {
        addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> {
            action.run();
            clearAndInit();
        }).dimensions(x, y, 200, 20).build());
    }

    private void slider(int x, int y, String name, float start, Consumer<Float> setter) {
        addDrawableChild(new SliderWidget(x, y, 200, 20, Text.empty(), start) {
            { updateMessage(); }

            @Override
            protected void updateMessage() {
                setMessage(Text.literal(name + ": " + Math.round(value * 100) + "%"));
            }

            @Override
            protected void applyValue() {
                setter.accept((float) value);
            }
        });
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        int y = height / 2 + 62;
        ctx.fill(width / 2 - 100, y, width / 2 + 100, y + 14, 0xFF000000 | NyxClient.config.rgb());
    }

    @Override
    public void close() {
        NyxClient.config.save();
        super.close();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}

package net.veron.butvisual.settings;

import net.minecraft.client.gui.DrawContext;
import org.jetbrains.annotations.NotNull;

public abstract class Setting<T> {
    protected String name;
    protected T value;

    public Setting(String name, T defaultValue) {
        this.name = name;
        this.value = defaultValue;
    }

    public String getName() {
        return name;
    }

    public T getValue() {
        return value;
    }

    public void setValue(T value) {
        this.value = value;
    }

    // Method to render the setting in the GUI
    public abstract void render(@NotNull DrawContext context, int x, int y, int mouseX, int mouseY, float delta);

    // Method to handle mouse clicks
    public abstract void mouseClicked(double mouseX, double mouseY, int button);

    // Method to handle mouse releases
    public abstract void mouseReleased(double mouseX, double mouseY, int button);

    // Method to check if mouse is over the setting
    public abstract boolean isHovered(double mouseX, double mouseY);
}

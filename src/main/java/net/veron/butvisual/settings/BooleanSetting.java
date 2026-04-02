package net.veron.butvisual.settings;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import net.veron.butvisual.util.RenderUtils;
import org.jetbrains.annotations.NotNull;

public class BooleanSetting extends Setting<Boolean> {

    private int x, y, width, height;

    public BooleanSetting(String name, boolean defaultValue) {
        super(name, defaultValue);
    }

    public void toggle() {
        setValue(!getValue());
    }

    @Override
    public void render(@NotNull DrawContext context, int x, int y, int mouseX, int mouseY, float delta) {
        this.x = x;
        this.y = y;
        this.width = context.textRenderer.getWidth(name) + 20; // Example width
        this.height = 12; // Example height

        context.drawText(context.textRenderer, Text.of(name), x, y + (height - context.textRenderer.fontHeight) / 2, 0xFFFFFFFF, false);

        int checkboxX = x + width - 15;
        int checkboxY = y + (height - 10) / 2;
        int checkboxSize = 10;

        int bgColor = getValue() ? RenderUtils.GRADIENT_END_COLOR : RenderUtils.CARD_BACKGROUND_COLOR;
        RenderUtils.drawRoundedRect(context, checkboxX, checkboxY, checkboxSize, checkboxSize, RenderUtils.CORNER_RADIUS / 4, bgColor);
        RenderUtils.drawRoundedOutline(context, checkboxX, checkboxY, checkboxSize, checkboxSize, RenderUtils.CORNER_RADIUS / 4, 1.0f, RenderUtils.OUTLINE_COLOR);

        if (getValue()) {
            // Draw a checkmark or similar
            context.drawText(context.textRenderer, Text.of("\u2713"), checkboxX + 1, checkboxY + 1, 0xFFFFFFFF, false);
        }
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        if (isHovered(mouseX, mouseY) && button == 0) {
            toggle();
        }
    }

    @Override
    public void mouseReleased(double mouseX, double mouseY, int button) {
        // No specific release logic
    }

    @Override
    public boolean isHovered(double mouseX, double mouseY) {
        int checkboxX = x + width - 15;
        int checkboxY = y + (height - 10) / 2;
        int checkboxSize = 10;
        return mouseX >= checkboxX && mouseX <= checkboxX + checkboxSize && mouseY >= checkboxY && mouseY <= checkboxY + checkboxSize;
    }
}

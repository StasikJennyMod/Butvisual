package net.veron.butvisual.settings;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import net.veron.butvisual.util.RenderUtils;
import org.jetbrains.annotations.NotNull;

public class NumberSetting extends Setting<Double> {
    private double min;
    private double max;
    private double increment;
    private boolean dragging;

    private int x, y, width, height;

    public NumberSetting(String name, double defaultValue, double min, double max, double increment) {
        super(name, defaultValue);
        this.min = min;
        this.max = max;
        this.increment = increment;
        this.dragging = false;
    }

    public double getMin() {
        return min;
    }

    public double getMax() {
        return max;
    }

    public double getIncrement() {
        return increment;
    }

    public double getRoundedValue() {
        return Math.round(value / increment) * increment;
    }

    @Override
    public void render(@NotNull DrawContext context, int x, int y, int mouseX, int mouseY, float delta) {
        this.x = x;
        this.y = y;
        this.width = 120; // Example width
        this.height = 20; // Example height for label + slider

        // Render label and value
        context.drawText(context.textRenderer, Text.of(name), x, y, 0xFFFFFFFF, false);
        String valueText = String.format("%.1f", getRoundedValue());
        context.drawText(context.textRenderer, Text.of(valueText), x + width - context.textRenderer.getWidth(valueText), y, 0xFFFFFFFF, false);

        // Render slider bar
        int sliderX = x;
        int sliderY = y + context.textrenderer.fontHeight + 2;
        int sliderWidth = width;
        int sliderHeight = 4;

        RenderUtils.drawRoundedRect(context, sliderX, sliderY, sliderWidth, sliderHeight, sliderHeight / 2.0f, RenderUtils.CARD_BACKGROUND_COLOR);
        RenderUtils.drawRoundedOutline(context, sliderX, sliderY, sliderWidth, sliderHeight, sliderHeight / 2.0f, 1.0f, RenderUtils.OUTLINE_COLOR);

        // Calculate fill width
        double fillPercentage = (value - min) / (max - min);
        int fillWidth = (int) (sliderWidth * fillPercentage);
        RenderUtils.drawRoundedRect(context, sliderX, sliderY, fillWidth, sliderHeight, sliderHeight / 2.0f, RenderUtils.GRADIENT_END_COLOR);

        // Render slider handle
        float handleRadius = sliderHeight / 2.0f + 2; // Slightly larger than bar
        float handleX = sliderX + fillWidth;
        float handleY = sliderY + sliderHeight / 2.0f;
        RenderUtils.drawCircle(context, handleX, handleY, handleRadius, 0xFFFFFFFF);

        if (dragging) {
            double mouseProgress = MathHelper.clamp((mouseX - sliderX) / (double)sliderWidth, 0.0, 1.0);
            double newValue = min + (max - min) * mouseProgress;
            setValue(newValue);
        }
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        int sliderX = x;
        int sliderY = y + net.minecraft.client.MinecraftClient.getInstance().textRenderer.fontHeight + 2;
        int sliderWidth = width;
        int sliderHeight = 4;

        if (mouseX >= sliderX && mouseX <= sliderX + sliderWidth && mouseY >= sliderY && mouseY <= sliderY + sliderHeight) {
            dragging = true;
        }
    }

    @Override
    public void mouseReleased(double mouseX, double mouseY, int button) {
        dragging = false;
    }

    @Override
    public boolean isHovered(double mouseX, double mouseY) {
        int sliderX = x;
        int sliderY = y + net.minecraft.client.MinecraftClient.getInstance().textRenderer.fontHeight + 2;
        int sliderWidth = width;
        int sliderHeight = 4;
        return mouseX >= sliderX && mouseX <= sliderX + sliderWidth && mouseY >= sliderY - 2 && mouseY <= sliderY + sliderHeight + 2; // Increased hover area for handle
    }
}

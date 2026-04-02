package net.veron.butvisual.settings;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import net.veron.butvisual.util.RenderUtils;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class ModeSetting extends Setting<String> {
    private final List<String> modes;
    private int currentModeIndex;
    private boolean expanded;

    private int x, y, width, height;

    public ModeSetting(String name, String defaultValue, List<String> modes) {
        super(name, defaultValue);
        this.modes = modes;
        this.currentModeIndex = modes.indexOf(defaultValue);
        if (this.currentModeIndex == -1) {
            this.currentModeIndex = 0; // Default to first mode if default value not found
            this.value = modes.get(0);
        }
        this.expanded = false;
    }

    @Override
    public String getValue() {
        return modes.get(currentModeIndex);
    }

    @Override
    public void setValue(String value) {
        int index = modes.indexOf(value);
        if (index != -1) {
            this.currentModeIndex = index;
            this.value = value;
        }
    }

    public void cycleMode() {
        currentModeIndex = (currentModeIndex + 1) % modes.size();
        this.value = modes.get(currentModeIndex);
    }

    public boolean isExpanded() {
        return expanded;
    }

    public void toggleExpanded() {
        this.expanded = !this.expanded;
    }

    @Override
    public void render(@NotNull DrawContext context, int x, int y, int mouseX, int mouseY, float delta) {
        this.x = x;
        this.y = y;
        this.width = 120; // Example width
        this.height = 12; // Example height

        // Render label
        context.drawText(context.textRenderer, Text.of(name), x, y + (height - context.textrenderer.fontHeight) / 2, 0xFFFFFFFF, false);

        // Render current mode button
        int buttonX = x + context.textrenderer.getWidth(name) + 5;
        int buttonY = y;
        int buttonWidth = width - context.textrenderer.getWidth(name) - 5;
        int buttonHeight = height;

        boolean hovered = mouseX >= buttonX && mouseX <= buttonX + buttonWidth && mouseY >= buttonY && mouseY <= buttonY + buttonHeight;
        int buttonColor = hovered ? RenderUtils.CARD_BACKGROUND_COLOR : RenderUtils.BACKGROUND_COLOR; // Example colors

        RenderUtils.drawRoundedRect(context, buttonX, buttonY, buttonWidth, buttonHeight, RenderUtils.CORNER_RADIUS / 2, buttonColor);
        RenderUtils.drawRoundedOutline(context, buttonX, buttonY, buttonWidth, buttonHeight, RenderUtils.CORNER_RADIUS / 2, 1.0f, RenderUtils.OUTLINE_COLOR);
        context.drawText(context.textRenderer, Text.of(getValue()), buttonX + buttonWidth / 2 - context.textrenderer.getWidth(getValue()) / 2, buttonY + (buttonHeight - context.textrenderer.fontHeight) / 2, 0xFFFFFFFF, false);

        if (expanded) {
            // Render dropdown list
            int dropdownY = buttonY + buttonHeight + 2;
            for (int i = 0; i < modes.size(); i++) {
                String mode = modes.get(i);
                boolean modeHovered = mouseX >= buttonX && mouseX <= buttonX + buttonWidth && mouseY >= dropdownY + i * buttonHeight && mouseY <= dropdownY + (i + 1) * buttonHeight;
                int modeColor = modeHovered ? RenderUtils.GRADIENT_START_COLOR : RenderUtils.CARD_BACKGROUND_COLOR; // Example colors

                RenderUtils.drawRoundedRect(context, buttonX, dropdownY + i * buttonHeight, buttonWidth, buttonHeight, RenderUtils.CORNER_RADIUS / 2, modeColor);
                RenderUtils.drawRoundedOutline(context, buttonX, dropdownY + i * buttonHeight, buttonWidth, buttonHeight, RenderUtils.CORNER_RADIUS / 2, 1.0f, RenderUtils.OUTLINE_COLOR);
                context.drawText(context.textRenderer, Text.of(mode), buttonX + buttonWidth / 2 - context.textrenderer.getWidth(mode) / 2, dropdownY + i * buttonHeight + (buttonHeight - context.textrenderer.fontHeight) / 2, 0xFFFFFFFF, false);
            }
        }
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        int buttonX = x + net.minecraft.client.MinecraftClient.getInstance().textRenderer.getWidth(name) + 5;
        int buttonY = y;
        int buttonWidth = width - net.minecraft.client.MinecraftClient.getInstance().textRenderer.getWidth(name) - 5;
        int buttonHeight = height;

        if (mouseX >= buttonX && mouseX <= buttonX + buttonWidth && mouseY >= buttonY && mouseY <= buttonY + buttonHeight) {
            toggleExpanded();
        }

        if (expanded) {
            int dropdownY = buttonY + buttonHeight + 2;
            for (int i = 0; i < modes.size(); i++) {
                int modeX = buttonX;
                int modeY = dropdownY + i * buttonHeight;
                if (mouseX >= modeX && mouseX <= modeX + buttonWidth && mouseY >= modeY && mouseY <= modeY + buttonHeight) {
                    setValue(modes.get(i));
                    toggleExpanded(); // Collapse after selection
                    break;
                }
            }
        }
    }

    @Override
    public void mouseReleased(double mouseX, double mouseY, int button) {
        // No specific release logic for now
    }

    @Override
    public boolean isHovered(double mouseX, double mouseY) {
        int buttonX = x + net.minecraft.client.MinecraftClient.getInstance().textRenderer.getWidth(name) + 5;
        int buttonY = y;
        int buttonWidth = width - net.minecraft.client.MinecraftClient.getInstance().textRenderer.getWidth(name) - 5;
        int buttonHeight = height;

        // Check if hovering over the main button
        if (mouseX >= buttonX && mouseX <= buttonX + buttonWidth && mouseY >= buttonY && mouseY <= buttonY + buttonHeight) {
            return true;
        }

        // Check if hovering over the dropdown list when expanded
        if (expanded) {
            int dropdownY = buttonY + buttonHeight + 2;
            int dropdownHeight = modes.size() * buttonHeight;
            return mouseX >= buttonX && mouseX <= buttonX + buttonWidth && mouseY >= dropdownY && mouseY <= dropdownY + dropdownHeight;
        }
        return false;
    }
}

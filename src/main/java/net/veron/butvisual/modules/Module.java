package net.veron.butvisual.modules;

import net.minecraft.client.gui.DrawContext;
import net.veron.butvisual.settings.Setting;
import net.veron.butvisual.util.RenderUtils;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class Module {
    protected String name;
    protected String description;
    protected boolean enabled;
    protected List<Setting<?>> settings;

    private int x, y, width, height;
    private boolean expanded;

    public Module(String name, String description) {
        this.name = name;
        this.description = description;
        this.enabled = false;
        this.settings = new ArrayList<>();
        this.expanded = false;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void toggle() {
        this.enabled = !this.enabled;
    }

    public List<Setting<?>> getSettings() {
        return settings;
    }

    public void addSetting(Setting<?> setting) {
        this.settings.add(setting);
    }

    public boolean isExpanded() {
        return expanded;
    }

    public void toggleExpanded() {
        this.expanded = !this.expanded;
    }

    public void render(@NotNull DrawContext context, int x, int y, int mouseX, int mouseY, float delta) {
        this.x = x;
        this.y = y;
        this.width = 150; // Example width for module card
        this.height = 20; // Example height for module card header

        // Render module card background
        RenderUtils.drawRoundedRect(context, x, y, width, height, RenderUtils.CORNER_RADIUS, RenderUtils.CARD_BACKGROUND_COLOR);
        RenderUtils.drawRoundedOutline(context, x, y, width, height, RenderUtils.CORNER_RADIUS, 1.0f, RenderUtils.OUTLINE_COLOR);

        // Render module name
        context.drawText(context.textRenderer, name, x + 5, y + (height - context.textrenderer.fontHeight) / 2, 0xFFFFFFFF, false);

        // Render settings if expanded
        if (expanded) {
            int settingY = y + height + 2;
            for (Setting<?> setting : settings) {
                setting.render(context, x + 5, settingY, mouseX, mouseY, delta);
                settingY += 20; // Example spacing between settings
            }
        }
    }

    public void mouseClicked(double mouseX, double mouseY, int button) {
        if (mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height) {
            toggleExpanded();
        }

        if (expanded) {
            int settingY = y + height + 2;
            for (Setting<?> setting : settings) {
                // Adjust setting's internal coordinates based on module's position
                // This is a simplified approach, a more robust solution would pass an offset
                if (mouseX >= x + 5 && mouseX <= x + 5 + 120 && mouseY >= settingY && mouseY <= settingY + 12) { // Assuming setting takes 120 width and 12 height
                    setting.mouseClicked(mouseX, mouseY, button);
                }
                settingY += 20;
            }
        }
    }

    public void mouseReleased(double mouseX, double mouseY, int button) {
        if (expanded) {
            int settingY = y + height + 2;
            for (Setting<?> setting : settings) {
                setting.mouseReleased(mouseX, mouseY, button);
                settingY += 20;
            }
        }
    }

    public boolean isHovered(double mouseX, double mouseY) {
        return mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
    }
}

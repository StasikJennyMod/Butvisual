package net.veron.butvisual.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.veron.butvisual.modules.Module;
import net.veron.butvisual.settings.BooleanSetting;
import net.veron.butvisual.settings.ModeSetting;
import net.veron.butvisual.settings.NumberSetting;
import net.veron.butvisual.util.RenderUtils;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ClickGuiScreen extends Screen {

    private final List<Module> modules = new ArrayList<>();
    private final List<String> categories = Arrays.asList("Combat", "Movement", "Render", "Player", "Util", "Configs");
    private String activeCategory = "Combat";

    // Layout constants
    private final int SIDEBAR_WIDTH = 120;
    private final int TOP_PADDING = 10;
    private final int LEFT_PADDING = 10;
    private final int CATEGORY_HEIGHT = 20;
    private final int MODULE_CARD_WIDTH = 150;
    private final int MODULE_CARD_HEIGHT = 20;
    private final int MODULE_CARD_SPACING = 10;
    private final int SETTING_SPACING = 5;

    public ClickGuiScreen() {
        super(Text.of("ButVisual ClickGUI"));
        // Temporary modules for testing
        Module combatModule = new Module("Killaura", "Attacks entities around you");
        combatModule.addSetting(new BooleanSetting("Enabled", false));
        combatModule.addSetting(new NumberSetting("Range", 4.0, 1.0, 6.0, 0.1));
        combatModule.addSetting(new ModeSetting("Mode", "Legit", Arrays.asList("Legit", "Blatant")));
        modules.add(combatModule);

        Module renderModule = new Module("TargetESP", "Highlights targets");
        renderModule.addSetting(new BooleanSetting("Enabled", true));
        renderModule.addSetting(new NumberSetting("Width", 1.5, 0.5, 5.0, 0.1));
        renderModule.addSetting(new ModeSetting("Color", "Red", Arrays.asList("Red", "Green", "Blue")));
        modules.add(renderModule);

        Module movementModule = new Module("Speed", "Makes you faster");
        movementModule.addSetting(new BooleanSetting("Enabled", false));
        movementModule.addSetting(new NumberSetting("Multiplier", 1.5, 1.0, 3.0, 0.1));
        modules.add(movementModule);
    }

    @Override
    public void render(@NotNull DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        super.render(context, mouseX, mouseY, delta);

        // Render sidebar background
        RenderUtils.drawRoundedRect(context, LEFT_PADDING, TOP_PADDING, SIDEBAR_WIDTH, this.height - 2 * TOP_PADDING, RenderUtils.CORNER_RADIUS, RenderUtils.BACKGROUND_COLOR);

        // Render ButVisual logo and icon
        context.drawText(textRenderer, Text.of("\u2666 ButVisual"), LEFT_PADDING + 5, TOP_PADDING + 5, 0xFFFFFFFF, false);

        // Render categories
        int categoryY = TOP_PADDING + textRenderer.fontHeight + 15; // Space for logo and search bar (placeholder)
        for (String category : categories) {
            boolean hovered = mouseX >= LEFT_PADDING && mouseX <= LEFT_PADDING + SIDEBAR_WIDTH && mouseY >= categoryY && mouseY <= categoryY + CATEGORY_HEIGHT;
            int bgColor = RenderUtils.BACKGROUND_COLOR;
            if (category.equals(activeCategory)) {
                RenderUtils.drawGradientRect(context, LEFT_PADDING, categoryY, SIDEBAR_WIDTH, CATEGORY_HEIGHT, RenderUtils.GRADIENT_START_COLOR, RenderUtils.GRADIENT_END_COLOR);
            } else if (hovered) {
                bgColor = RenderUtils.CARD_BACKGROUND_COLOR; // Slightly lighter on hover
                RenderUtils.drawRoundedRect(context, LEFT_PADDING, categoryY, SIDEBAR_WIDTH, CATEGORY_HEIGHT, RenderUtils.CORNER_RADIUS, bgColor);
            } else {
                RenderUtils.drawRoundedRect(context, LEFT_PADDING, categoryY, SIDEBAR_WIDTH, CATEGORY_HEIGHT, RenderUtils.CORNER_RADIUS, bgColor);
            }

            context.drawText(textRenderer, Text.of(category), LEFT_PADDING + SIDEBAR_WIDTH / 2 - textRenderer.getWidth(category) / 2, categoryY + (CATEGORY_HEIGHT - textRenderer.fontHeight) / 2, 0xFFFFFFFF, false);
            categoryY += CATEGORY_HEIGHT + 2; // Spacing between categories
        }

        // Render content panel background
        int contentPanelX = LEFT_PADDING + SIDEBAR_WIDTH + LEFT_PADDING;
        int contentPanelY = TOP_PADDING;
        int contentPanelWidth = this.width - contentPanelX - LEFT_PADDING;
        int contentPanelHeight = this.height - 2 * TOP_PADDING;
        RenderUtils.drawRoundedRect(context, contentPanelX, contentPanelY, contentPanelWidth, contentPanelHeight, RenderUtils.CORNER_RADIUS, RenderUtils.CONTENT_BACKGROUND_COLOR);
        RenderUtils.drawRoundedOutline(context, contentPanelX, contentPanelY, contentPanelWidth, contentPanelHeight, RenderUtils.CORNER_RADIUS, 1.0f, RenderUtils.OUTLINE_COLOR);

        // Render modules in content panel
        int moduleX = contentPanelX + MODULE_CARD_SPACING;
        int moduleY = contentPanelY + MODULE_CARD_SPACING;

        for (Module module : modules) {
            // Only render modules for the active category (simplified, assumes module has a category property)
            // For now, render all modules as a grid for demonstration
            module.render(context, moduleX, moduleY, mouseX, mouseY, delta);

            // Calculate total height of module card including expanded settings
            int currentModuleHeight = MODULE_CARD_HEIGHT;
            if (module.isExpanded()) {
                currentModuleHeight += (MODULE_CARD_HEIGHT + SETTING_SPACING) * module.getSettings().size(); // Approximate height
            }

            moduleX += MODULE_CARD_WIDTH + MODULE_CARD_SPACING;
            if (moduleX + MODULE_CARD_WIDTH + MODULE_CARD_SPACING > contentPanelX + contentPanelWidth) {
                moduleX = contentPanelX + MODULE_CARD_SPACING;
                moduleY += currentModuleHeight + MODULE_CARD_SPACING; // Move to next row
            }
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        // Handle category clicks
        int categoryY = TOP_PADDING + textRenderer.fontHeight + 15;
        for (String category : categories) {
            if (mouseX >= LEFT_PADDING && mouseX <= LEFT_PADDING + SIDEBAR_WIDTH && mouseY >= categoryY && mouseY <= categoryY + CATEGORY_HEIGHT) {
                activeCategory = category;
                return true;
            }
            categoryY += CATEGORY_HEIGHT + 2;
        }

        // Handle module card clicks and setting clicks
        int contentPanelX = LEFT_PADDING + SIDEBAR_WIDTH + LEFT_PADDING;
        int contentPanelY = TOP_PADDING;
        int moduleX = contentPanelX + MODULE_CARD_SPACING;
        int moduleY = contentPanelY + MODULE_CARD_SPACING;

        for (Module module : modules) {
            // Check if module card clicked
            if (mouseX >= moduleX && mouseX <= moduleX + MODULE_CARD_WIDTH && mouseY >= moduleY && mouseY <= moduleY + MODULE_CARD_HEIGHT) {
                module.mouseClicked(mouseX, mouseY, button);
                return true;
            }

            // Check if settings clicked (if expanded)
            if (module.isExpanded()) {
                int settingY = moduleY + MODULE_CARD_HEIGHT + 2;
                for (Setting<?> setting : module.getSettings()) {
                    // Pass adjusted coordinates to setting mouseClicked
                    // This is a simplified approach, a more robust solution would pass an offset
                    if (mouseX >= moduleX + 5 && mouseX <= moduleX + 5 + 120 && mouseY >= settingY && mouseY <= settingY + 12) { // Assuming setting takes 120 width and 12 height
                        setting.mouseClicked(mouseX, mouseY, button);
                        return true;
                    }
                    settingY += 20;
                }
            }

            // Update moduleX and moduleY for next module in grid
            int currentModuleHeight = MODULE_CARD_HEIGHT;
            if (module.isExpanded()) {
                currentModuleHeight += (MODULE_CARD_HEIGHT + SETTING_SPACING) * module.getSettings().size();
            }

            moduleX += MODULE_CARD_WIDTH + MODULE_CARD_SPACING;
            if (moduleX + MODULE_CARD_WIDTH + MODULE_CARD_SPACING > contentPanelX + this.width - contentPanelX - LEFT_PADDING) {
                moduleX = contentPanelX + MODULE_CARD_SPACING;
                moduleY += currentModuleHeight + MODULE_CARD_SPACING;
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        // Handle mouse released for sliders
        int contentPanelX = LEFT_PADDING + SIDEBAR_WIDTH + LEFT_PADDING;
        int contentPanelY = TOP_PADDING;
        int moduleX = contentPanelX + MODULE_CARD_SPACING;
        int moduleY = contentPanelY + MODULE_CARD_SPACING;

        for (Module module : modules) {
            if (module.isExpanded()) {
                int settingY = moduleY + MODULE_CARD_HEIGHT + 2;
                for (Setting<?> setting : module.getSettings()) {
                    setting.mouseReleased(mouseX, mouseY, button);
                    settingY += 20;
                }
            }

            // Update moduleX and moduleY for next module in grid
            int currentModuleHeight = MODULE_CARD_HEIGHT;
            if (module.isExpanded()) {
                currentModuleHeight += (MODULE_CARD_HEIGHT + SETTING_SPACING) * module.getSettings().size();
            }

            moduleX += MODULE_CARD_WIDTH + MODULE_CARD_SPACING;
            if (moduleX + MODULE_CARD_WIDTH + MODULE_CARD_SPACING > contentPanelX + this.width - contentPanelX - LEFT_PADDING) {
                moduleX = contentPanelX + MODULE_CARD_SPACING;
                moduleY += currentModuleHeight + MODULE_CARD_SPACING;
            }
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        // Handle mouse dragged for sliders
        int contentPanelX = LEFT_PADDING + SIDEBAR_WIDTH + LEFT_PADDING;
        int contentPanelY = TOP_PADDING;
        int moduleX = contentPanelX + MODULE_CARD_SPACING;
        int moduleY = contentPanelY + MODULE_CARD_SPACING;

        for (Module module : modules) {
            if (module.isExpanded()) {
                int settingY = moduleY + MODULE_CARD_HEIGHT + 2;
                for (Setting<?> setting : module.getSettings()) {
                    // Only process dragging for NumberSetting (Sliders)
                    if (setting instanceof NumberSetting numberSetting) {
                        numberSetting.render(context, moduleX + 5, settingY, (int)mouseX, (int)mouseY, 0); // Re-render to update slider position
                    }
                    settingY += 20;
                }
            }

            // Update moduleX and moduleY for next module in grid
            int currentModuleHeight = MODULE_CARD_HEIGHT;
            if (module.isExpanded()) {
                currentModuleHeight += (MODULE_CARD_HEIGHT + SETTING_SPACING) * module.getSettings().size();
            }

            moduleX += MODULE_CARD_WIDTH + MODULE_CARD_SPACING;
            if (moduleX + MODULE_CARD_WIDTH + MODULE_CARD_SPACING > contentPanelX + this.width - contentPanelX - LEFT_PADDING) {
                moduleX = contentPanelX + MODULE_CARD_SPACING;
                moduleY += currentModuleHeight + MODULE_CARD_SPACING;
            }
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }
}

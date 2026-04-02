package net.veron.butvisual.gui.util;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.*;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix4f;

import com.mojang.blaze3d.systems.RenderSystem;

public class RenderUtils {

    public static void drawRoundedRect(DrawContext context, float x, float y, float width, float height, float radius, int color) {
        int i = (int) x;
        int j = (int) y;
        int k = (int) (x + width);
        int l = (int) (y + height);

        float f = (float)(color >> 24 & 0xFF) / 255.0F;
        float g = (float)(color >> 16 & 0xFF) / 255.0F;
        float h = (float)(color >> 8 & 0xFF) / 255.0F;
        float m = (float)(color & 0xFF) / 255.0F;

        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);

        BufferBuilder bufferBuilder = Tessellator.getInstance().getBuffer();
        bufferBuilder.begin(VertexFormat.DrawMode.TRIANGLES, VertexFormats.POSITION_COLOR);

        Matrix4f matrix = context.getMatrices().peek().getPositionMatrix();

        // Draw center rectangle
        bufferBuilder.vertex(matrix, x + radius, y, 0).color(g, h, m, f).next();
        bufferBuilder.vertex(matrix, x + radius, y + height, 0).color(g, h, m, f).next();
        bufferBuilder.vertex(matrix, x + width - radius, y + height, 0).color(g, h, m, f).next();
        bufferBuilder.vertex(matrix, x + radius, y, 0).color(g, h, m, f).next();
        bufferBuilder.vertex(matrix, x + width - radius, y + height, 0).color(g, h, m, f).next();
        bufferBuilder.vertex(matrix, x + width - radius, y, 0).color(g, h, m, f).next();

        // Draw top and bottom rectangles
        bufferBuilder.vertex(matrix, x, y + radius, 0).color(g, h, m, f).next();
        bufferBuilder.vertex(matrix, x, y + height - radius, 0).color(g, h, m, f).next();
        bufferBuilder.vertex(matrix, x + width, y + height - radius, 0).color(g, h, m, f).next();
        bufferBuilder.vertex(matrix, x, y + radius, 0).color(g, h, m, f).next();
        bufferBuilder.vertex(matrix, x + width, y + height - radius, 0).color(g, h, m, f).next();
        bufferBuilder.vertex(matrix, x + width, y + radius, 0).color(g, h, m, f).next();

        // Draw corners
        float segments = 16;
        for (int i1 = 0; i1 < segments; i1++) {
            double angle1 = Math.PI / 2 * (i1 / segments);
            double angle2 = Math.PI / 2 * ((i1 + 1) / segments);

            // Top-left
            bufferBuilder.vertex(matrix, x + radius, y + radius, 0).color(g, h, m, f).next();
            bufferBuilder.vertex(matrix, (float)(x + radius - Math.sin(angle1) * radius), (float)(y + radius - Math.cos(angle1) * radius), 0).color(g, h, m, f).next();
            bufferBuilder.vertex(matrix, (float)(x + radius - Math.sin(angle2) * radius), (float)(y + radius - Math.cos(angle2) * radius), 0).color(g, h, m, f).next();

            // Top-right
            bufferBuilder.vertex(matrix, x + width - radius, y + radius, 0).color(g, h, m, f).next();
            bufferBuilder.vertex(matrix, (float)(x + width - radius + Math.sin(angle1) * radius), (float)(y + radius - Math.cos(angle1) * radius), 0).color(g, h, m, f).next();
            bufferBuilder.vertex(matrix, (float)(x + width - radius + Math.sin(angle2) * radius), (float)(y + radius - Math.cos(angle2) * radius), 0).color(g, h, m, f).next();

            // Bottom-left
            bufferBuilder.vertex(matrix, x + radius, y + height - radius, 0).color(g, h, m, f).next();
            bufferBuilder.vertex(matrix, (float)(x + radius - Math.sin(angle1) * radius), (float)(y + height - radius + Math.cos(angle1) * radius), 0).color(g, h, m, f).next();
            bufferBuilder.vertex(matrix, (float)(x + radius - Math.sin(angle2) * radius), (float)(y + height - radius + Math.cos(angle2) * radius), 0).color(g, h, m, f).next();

            // Bottom-right
            bufferBuilder.vertex(matrix, x + width - radius, y + height - radius, 0).color(g, h, m, f).next();
            bufferBuilder.vertex(matrix, (float)(x + width - radius + Math.sin(angle1) * radius), (float)(y + height - radius + Math.cos(angle1) * radius), 0).color(g, h, m, f).next();
            bufferBuilder.vertex(matrix, (float)(x + width - radius + Math.sin(angle2) * radius), (float)(y + height - radius + Math.cos(angle2) * radius), 0).color(g, h, m, f).next();
        }

        Tessellator.getInstance().draw();
        RenderSystem.disableBlend();
    }

    public static void drawCircle(DrawContext context, float x, float y, float radius, int color) {
        float f = (float)(color >> 24 & 0xFF) / 255.0F;
        float g = (float)(color >> 16 & 0xFF) / 255.0F;
        float h = (float)(color >> 8 & 0xFF) / 255.0F;
        float m = (float)(color & 0xFF) / 255.0F;

        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);

        BufferBuilder bufferBuilder = Tessellator.getInstance().getBuffer();
        bufferBuilder.begin(VertexFormat.DrawMode.TRIANGLE_FAN, VertexFormats.POSITION_COLOR);

        Matrix4f matrix = context.getMatrices().peek().getPositionMatrix();

        bufferBuilder.vertex(matrix, x, y, 0).color(g, h, m, f).next();

        float segments = 32;
        for (int i = 0; i <= segments; i++) {
            double angle = Math.PI * 2 * (i / segments);
            bufferBuilder.vertex(matrix, (float)(x + Math.sin(angle) * radius), (float)(y + Math.cos(angle) * radius), 0).color(g, h, m, f).next();
        }

        Tessellator.getInstance().draw();
        RenderSystem.disableBlend();
    }
}

package net.veron.butvisual.util;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.*;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix4f;

public class RenderUtils {

    public static final float CORNER_RADIUS = 10.0f;
    public static final int BACKGROUND_COLOR = 0xFF101010; // #101010
    public static final int CONTENT_BACKGROUND_COLOR = 0xFF0D0D0D; // #0D0D0D
    public static final int CARD_BACKGROUND_COLOR = 0xFF1C1C1C; // #1C1C1C
    public static final int GRADIENT_START_COLOR = 0xFF8A2BE2; // Фиолетовый
    public static final int GRADIENT_END_COLOR = 0xFF4169E1;   // Синий
    public static final int OUTLINE_COLOR = 0xFFCCCCCC; // Светло-серый для обводки

    public static void drawRoundedRect(DrawContext context, float x, float y, float width, float height, float radius, int color) {
        float r = (float)(color >> 16 & 0xFF) / 255.0F;
        float g = (float)(color >> 8 & 0xFF) / 255.0F;
        float b = (float)(color & 0xFF) / 255.0F;
        float a = (float)(color >> 24 & 0xFF) / 255.0F;

        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);

        BufferBuilder bufferBuilder = Tessellator.getInstance().getBuffer();
        bufferBuilder.begin(VertexFormat.DrawMode.TRIANGLE_FAN, VertexFormats.POSITION_COLOR);

        Matrix4f matrix = context.getMatrices().peek().getPositionMatrix();

        // Center rectangle
        addRectVertices(bufferBuilder, matrix, x + radius, y, width - 2 * radius, height, r, g, b, a);
        // Left rectangle
        addRectVertices(bufferBuilder, matrix, x, y + radius, radius, height - 2 * radius, r, g, b, a);
        // Right rectangle
        addRectVertices(bufferBuilder, matrix, x + width - radius, y + radius, radius, height - 2 * radius, r, g, b, a);

        // Corners
        addCircleSegment(bufferBuilder, matrix, x + radius, y + radius, radius, 180, 270, r, g, b, a); // Top-left
        addCircleSegment(bufferBuilder, matrix, x + width - radius, y + radius, radius, 270, 360, r, g, b, a); // Top-right
        addCircleSegment(bufferBuilder, matrix, x + radius, y + height - radius, radius, 90, 180, r, g, b, a); // Bottom-left
        addCircleSegment(bufferBuilder, matrix, x + width - radius, y + height - radius, radius, 0, 90, r, g, b, a); // Bottom-right

        Tessellator.getInstance().draw();
        RenderSystem.disableBlend();
    }

    private static void addRectVertices(BufferBuilder bufferBuilder, Matrix4f matrix, float x, float y, float width, float height, float r, float g, float b, float a) {
        bufferBuilder.vertex(matrix, x, y, 0).color(r, g, b, a).next();
        bufferBuilder.vertex(matrix, x, y + height, 0).color(r, g, b, a).next();
        bufferBuilder.vertex(matrix, x + width, y + height, 0).color(r, g, b, a).next();
        bufferBuilder.vertex(matrix, x + width, y, 0).color(r, g, b, a).next();
    }

    private static void addCircleSegment(BufferBuilder bufferBuilder, Matrix4f matrix, float centerX, float centerY, float radius, float startAngle, float endAngle, float r, float g, float b, float a) {
        int segments = 16; // Number of segments to approximate the curve
        bufferBuilder.vertex(matrix, centerX, centerY, 0).color(r, g, b, a).next();
        for (int i = 0; i <= segments; i++) {
            double angle = Math.toRadians(startAngle + (endAngle - startAngle) * i / segments);
            bufferBuilder.vertex(matrix, (float) (centerX + Math.cos(angle) * radius), (float) (centerY + Math.sin(angle) * radius), 0).color(r, g, b, a).next();
        }
    }

    public static void drawRoundedOutline(DrawContext context, float x, float y, float width, float height, float radius, float lineWidth, int color) {
        float r = (float)(color >> 16 & 0xFF) / 255.0F;
        float g = (float)(color >> 8 & 0xFF) / 255.0F;
        float b = (float)(color & 0xFF) / 255.0F;
        float a = (float)(color >> 24 & 0xFF) / 255.0F;

        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);

        BufferBuilder bufferBuilder = Tessellator.getInstance().getBuffer();
        bufferBuilder.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);

        Matrix4f matrix = context.getMatrices().peek().getPositionMatrix();

        // Top line
        addRectVertices(bufferBuilder, matrix, x + radius, y, width - 2 * radius, lineWidth, r, g, b, a);
        // Bottom line
        addRectVertices(bufferBuilder, matrix, x + radius, y + height - lineWidth, width - 2 * radius, lineWidth, r, g, b, a);
        // Left line
        addRectVertices(bufferBuilder, matrix, x, y + radius, lineWidth, height - 2 * radius, r, g, b, a);
        // Right line
        addRectVertices(bufferBuilder, matrix, x + width - lineWidth, y + radius, lineWidth, height - 2 * radius, r, g, b, a);

        // Corners - approximation with segments
        int segments = 16;
        for (int i = 0; i < segments; i++) {
            double angle1 = Math.PI / 2 * (i / (float)segments);
            double angle2 = Math.PI / 2 * ((i + 1) / (float)segments);

            // Top-left
            addCornerOutline(bufferBuilder, matrix, x + radius, y + radius, radius, lineWidth, 180, 270, angle1, angle2, r, g, b, a);
            // Top-right
            addCornerOutline(bufferBuilder, matrix, x + width - radius, y + radius, radius, lineWidth, 270, 360, angle1, angle2, r, g, b, a);
            // Bottom-left
            addCornerOutline(bufferBuilder, matrix, x + radius, y + height - radius, radius, lineWidth, 90, 180, angle1, angle2, r, g, b, a);
            // Bottom-right
            addCornerOutline(bufferBuilder, matrix, x + width - radius, y + height - radius, radius, lineWidth, 0, 90, angle1, angle2, r, g, b, a);
        }

        Tessellator.getInstance().draw();
        RenderSystem.disableBlend();
    }

    private static void addCornerOutline(BufferBuilder bufferBuilder, Matrix4f matrix, float centerX, float centerY, float radius, float lineWidth, float startAngleDegrees, float endAngleDegrees, double angle1, double angle2, float r, float g, float b, float a) {
        // Inner and outer radii for the corner
        float outerRadius = radius;
        float innerRadius = radius - lineWidth;

        // Helper to calculate vertex positions for a given angle
        java.util.function.BiFunction<Double, Float, float[]> getVertex = (angleRad, currentRadius) -> {
            float vx = (float) (centerX + Math.cos(angleRad) * currentRadius);
            float vy = (float) (centerY + Math.sin(angleRad) * currentRadius);
            return new float[]{vx, vy};
        };

        // Convert angles to radians for calculation
        double startRad = Math.toRadians(startAngleDegrees);
        double endRad = Math.toRadians(endAngleDegrees);

        // Iterate in small steps to draw the arc segments
        int segments = 16;
        for (int i = 0; i < segments; i++) {
            double currentAngle = startRad + (endRad - startRad) * i / segments;
            double nextAngle = startRad + (endRad - startRad) * (i + 1) / segments;

            float[] p1 = getVertex.apply(currentAngle, outerRadius);
            float[] p2 = getVertex.apply(currentAngle, innerRadius);
            float[] p3 = getVertex.apply(nextAngle, innerRadius);
            float[] p4 = getVertex.apply(nextAngle, outerRadius);

            bufferBuilder.vertex(matrix, p1[0], p1[1], 0).color(r, g, b, a).next();
            bufferBuilder.vertex(matrix, p2[0], p2[1], 0).color(r, g, b, a).next();
            bufferBuilder.vertex(matrix, p3[0], p3[1], 0).color(r, g, b, a).next();
            bufferBuilder.vertex(matrix, p4[0], p4[1], 0).color(r, g, b, a).next();
        }
    }

    public static void drawGradientRect(DrawContext context, float x, float y, float width, float height, int startColor, int endColor) {
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);

        BufferBuilder bufferBuilder = Tessellator.getInstance().getBuffer();
        bufferBuilder.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);

        Matrix4f matrix = context.getMatrices().peek().getPositionMatrix();

        float startA = (float)(startColor >> 24 & 0xFF) / 255.0F;
        float startR = (float)(startColor >> 16 & 0xFF) / 255.0F;
        float startG = (float)(startColor >> 8 & 0xFF) / 255.0F;
        float startB = (float)(startColor & 0xFF) / 255.0F;

        float endA = (float)(endColor >> 24 & 0xFF) / 255.0F;
        float endR = (float)(endColor >> 16 & 0xFF) / 255.0F;
        float endG = (float)(endColor >> 8 & 0xFF) / 255.0F;
        float endB = (float)(endColor & 0xFF) / 255.0F;

        // Vertical gradient
        bufferBuilder.vertex(matrix, x, y, 0).color(startR, startG, startB, startA).next();
        bufferBuilder.vertex(matrix, x, y + height, 0).color(endR, endG, endB, endA).next();
        bufferBuilder.vertex(matrix, x + width, y + height, 0).color(endR, endG, endB, endA).next();
        bufferBuilder.vertex(matrix, x + width, y, 0).color(startR, startG, startB, startA).next();

        Tessellator.getInstance().draw();
        RenderSystem.disableBlend();
    }

    public static void drawCircle(DrawContext context, float x, float y, float radius, int color) {
        float r = (float)(color >> 16 & 0xFF) / 255.0F;
        float g = (float)(color >> 8 & 0xFF) / 255.0F;
        float b = (float)(color & 0xFF) / 255.0F;
        float a = (float)(color >> 24 & 0xFF) / 255.0F;

        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);

        BufferBuilder bufferBuilder = Tessellator.getInstance().getBuffer();
        bufferBuilder.begin(VertexFormat.DrawMode.TRIANGLE_FAN, VertexFormats.POSITION_COLOR);

        Matrix4f matrix = context.getMatrices().peek().getPositionMatrix();

        bufferBuilder.vertex(matrix, x, y, 0).color(r, g, b, a).next();

        float segments = 32;
        for (int i = 0; i <= segments; i++) {
            double angle = Math.PI * 2 * (i / segments);
            bufferBuilder.vertex(matrix, (float)(x + Math.sin(angle) * radius), (float)(y + Math.cos(angle) * radius), 0).color(r, g, b, a).next();
        }

        Tessellator.getInstance().draw();
        RenderSystem.disableBlend();
    }
}

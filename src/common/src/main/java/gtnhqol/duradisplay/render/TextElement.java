package gtnhqol.duradisplay.render;

//#if <=26.2
import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.renderer.RenderPipelines;
//#elif <=26.3
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.client.renderer.RenderPipelines;
//#else
import net.minecraft.client.gui.GuiPipeline;
//#endif
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3x2f;

/** The smoothed string's runs of pixels as one GUI element (26.x). */
record TextElement(Matrix3x2f pose, int[] runs, @Nullable ScreenRectangle scissorArea,
        @Nullable ScreenRectangle bounds) implements GuiElementRenderState {

    // GuiGraphicsExtractor offers no public way to add an element or to read its scissor. 26.x ships unobfuscated.
    private static final Field STATE = field("guiRenderState");
    private static final Field SCISSORS = field("scissorStack");
    private static final Method PEEK = peek();

    static void submit(GuiGraphicsExtractor graphics, int[] runs) {
        if (runs.length == 0) return;
        int left = Integer.MAX_VALUE;
        int top = Integer.MAX_VALUE;
        int right = Integer.MIN_VALUE;
        int bottom = Integer.MIN_VALUE;
        for (int i = 0; i < runs.length; i += 4) {
            left = Math.min(left, runs[i]);
            top = Math.min(top, runs[i + 1]);
            right = Math.max(right, runs[i] + runs[i + 2]);
            bottom = Math.max(bottom, runs[i + 1] + 1);
        }
        Matrix3x2f pose = new Matrix3x2f(graphics.pose());
        try {
            ScreenRectangle scissor = (ScreenRectangle) PEEK.invoke(SCISSORS.get(graphics));
            ScreenRectangle bounds = new ScreenRectangle(left, top, right - left, bottom - top).transformMaxBounds(pose);
            if (scissor != null) bounds = scissor.intersection(bounds);
            if (bounds == null) return;
            ((GuiRenderState) STATE.get(graphics)).addGuiElement(new TextElement(pose, runs, scissor, bounds));
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    private static Field field(String name) {
        try {
            Field field = GuiGraphicsExtractor.class.getDeclaredField(name);
            field.setAccessible(true);
            return field;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    private static Method peek() {
        try {
            Method method = SCISSORS.getType().getDeclaredMethod("peek");
            method.setAccessible(true);
            return method;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    @Override
    public void buildVertices(VertexConsumer vertices) {
        for (int i = 0; i < runs.length; i += 4) {
            float x0 = runs[i];
            float y0 = runs[i + 1];
            float x1 = x0 + runs[i + 2];
            float y1 = y0 + 1;
            int argb = runs[i + 3];
            vertices.addVertexWith2DPose(pose, x0, y0).setColor(argb);
            vertices.addVertexWith2DPose(pose, x0, y1).setColor(argb);
            vertices.addVertexWith2DPose(pose, x1, y1).setColor(argb);
            vertices.addVertexWith2DPose(pose, x1, y0).setColor(argb);
        }
    }

    //#if <=26.3
    @Override
    public RenderPipeline pipeline() {
        return RenderPipelines.GUI;
    }
    //#else
    @Override
    public GuiPipeline pipeline() {
        return GuiPipeline.DEFAULT;
    }
    //#endif

    @Override
    public TextureSetup textureSetup() {
        return TextureSetup.noTexture();
    }
}

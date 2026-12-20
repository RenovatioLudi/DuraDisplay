package gtnhqol.duradisplay.smoketest;

import com.mojang.blaze3d.platform.NativeImage;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
//#if 1.20.1
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameRules;
//#elif 1.21.1
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.Difficulty;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.Unbreakable;
import net.minecraft.world.level.GameRules;
//#else
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Unit;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.component.BundleContents;
//#endif
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;

final class SmokeVersion {

    private SmokeVersion() {
    }

    static Screen screen(Minecraft mc) {
        //#if <=26.1.2
        return mc.screen;
        //#else
        return mc.gui.screen();
        //#endif
    }

    static void setScreen(Minecraft mc, Screen screen) {
        //#if <=26.1.2
        mc.setScreen(screen);
        //#else
        mc.gui.setScreen(screen);
        //#endif
    }

    static boolean menuUp(Minecraft mc) {
        //#if <=1.21.1
        return mc.getOverlay() == null && mc.level == null && mc.screen != null;
        //#else
        return mc.isGameLoadFinished() && mc.level == null && screen(mc) != null;
        //#endif
    }

    static void resizeGui(Minecraft mc) {
        //#if <=1.21.1
        mc.resizeDisplay();
        //#else
        mc.resizeGui();
        //#endif
    }

    static void openWorld(Minecraft mc, String name) {
        if (mc.getLevelSource().levelExists(name)) {
            //#if 1.20.1
            mc.createWorldOpenFlows().loadLevel(new TitleScreen(), name);
            //#else
            mc.createWorldOpenFlows().openWorld(name, () -> setScreen(mc, new TitleScreen()));
            //#endif
            return;
        }
        //#if <=1.21.1
        LevelSettings settings = new LevelSettings(name, GameType.SURVIVAL, false, Difficulty.PEACEFUL, true,
                new GameRules(), WorldDataConfiguration.DEFAULT);
        //#else
        LevelSettings settings = new LevelSettings(name, GameType.SURVIVAL,
                new LevelSettings.DifficultySettings(net.minecraft.world.Difficulty.PEACEFUL, false, false),
                true, WorldDataConfiguration.DEFAULT);
        //#endif
        mc.createWorldOpenFlows().createFreshLevel(name, settings, new WorldOptions(12345L, false, false),
                //#if 1.20.1
                WorldPresets::createNormalWorldDimensions);
                //#else
                WorldPresets::createNormalWorldDimensions, new TitleScreen());
                //#endif
    }

    static void makeUnbreakable(ItemStack stack) {
        //#if 1.20.1
        stack.getOrCreateTag().putBoolean("Unbreakable", true);
        //#elif 1.21.1
        stack.set(DataComponents.UNBREAKABLE, new Unbreakable(true));
        //#else
        stack.set(DataComponents.UNBREAKABLE, Unit.INSTANCE);
        //#endif
    }

    static ItemStack makeBundleWithSticks(int count) {
        ItemStack bundle = new ItemStack(Items.BUNDLE);
        //#if 1.20.1
        ListTag items = new ListTag();
        CompoundTag entry = new CompoundTag();
        new ItemStack(Items.STICK, count).save(entry);
        items.add(entry);
        bundle.getOrCreateTag().put("Items", items);
        //#elif 1.21.1
        bundle.set(DataComponents.BUNDLE_CONTENTS, new BundleContents(List.of(new ItemStack(Items.STICK, count))));
        //#else
        bundle.set(DataComponents.BUNDLE_CONTENTS,
                new BundleContents(List.of(new ItemStackTemplate(Items.STICK, count))));
        //#endif
        return bundle;
    }

    static void screenshot(Minecraft mc, Consumer<NativeImage> then) {
        //#if <=1.21.1
        then.accept(Screenshot.takeScreenshot(mc.getMainRenderTarget()));
        //#elif 26.1.2
        Screenshot.takeScreenshot(mc.getMainRenderTarget(), then);
        //#else
        Screenshot.takeScreenshot(mc.gameRenderer.mainRenderTarget(), then);
        //#endif
    }

    static int argb(NativeImage image, int x, int y) {
        //#if <=1.21.1
        int p = image.getPixelRGBA(x, y);
        return (p & 0xFF00FF00) | ((p >> 16) & 255) | ((p & 255) << 16);
        //#else
        return image.getPixel(x, y);
        //#endif
    }
}

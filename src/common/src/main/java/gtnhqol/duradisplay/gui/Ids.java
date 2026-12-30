package gtnhqol.duradisplay.gui;

//#if <=1.21.1
import net.minecraft.resources.ResourceLocation;
//#else
import net.minecraft.resources.Identifier;
//#endif

/** Makes the game's resource ids, whose class is named differently from 26.1 on. */
public final class Ids {

    //#if 1.20.1
    public static ResourceLocation of(String namespace, String path) {
        return new ResourceLocation(namespace, path);
    }
    //#elif 1.21.1
    public static ResourceLocation of(String namespace, String path) {
        return ResourceLocation.fromNamespaceAndPath(namespace, path);
    }
    //#else
    public static Identifier of(String namespace, String path) {
        return Identifier.fromNamespaceAndPath(namespace, path);
    }
    //#endif

    //#if <=1.21.1
    public static ResourceLocation parse(String id) {
    //#else
    public static Identifier parse(String id) {
    //#endif
        int colon = id.indexOf(':');
        return colon < 0 ? of("minecraft", id) : of(id.substring(0, colon), id.substring(colon + 1));
    }

    private Ids() {
    }
}

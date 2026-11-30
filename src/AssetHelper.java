import javafx.scene.image.Image;

public class AssetHelper {
    public static Image getCraftImage(String name) {
        if (name == null) return AppContext.loadImage("crafts.png");
        String lower = name.toLowerCase();

        if (lower.contains("spider")) return firstAvailable("icon-spider.png", "crafts.png");
        if (lower.contains("hamster")) return firstAvailable("icon-hamster.png", "crafts.png");
        if (lower.contains("hello") || lower.contains("kitty")) return firstAvailable("icon-kitty.png", "crafts.png");
        if (lower.contains("bunny") || lower.contains("rabbit")) return firstAvailable("icon-bunny.png", "crafts.png");
        if (lower.contains("otter") && lower.contains("leaf")) return firstAvailable("icon-otterleaf.png", "crafts.png");
        if (lower.contains("otter")) return firstAvailable("icon-otter.png", "crafts.png");
        if (lower.contains("baby")) return firstAvailable("icon-babytulip.png", "crafts.png");
        if (lower.contains("smore")) return firstAvailable("icon-smore.png", "crafts.png");
        if (lower.contains("bald")) return firstAvailable("icon-bald.png", "crafts.png");
        if (lower.contains("bunni") || lower.contains("droolingcapy")) return firstAvailable("icon-bunnicapy.png", "crafts.png");
        if (lower.contains("marshmallow") || lower.contains("pair")) return firstAvailable("icon-mallowpair.png", "crafts.png");
        if (lower.contains("turtle")) return firstAvailable("icon-turtle.png", "crafts.png");
        if (lower.contains("blossom")) return firstAvailable("icon-blossoms.png", "crafts.png");
        if (lower.contains("flower") || lower.contains("tulip")) return firstAvailable("icon-tulip.png", "crafts.png");
        if (lower.contains("donut") && lower.contains("bag")) return firstAvailable("icon-donut.png", "crafts.png");
        if (lower.contains("balloon") || lower.contains("dog")) return firstAvailable("icon-balloon.png", "crafts.png");
        if (lower.contains("onigiri") || lower.contains("bag")) return firstAvailable("icon-onigiri.png", "crafts.png");
        if (lower.contains("collab") || lower.contains("bead")) return firstAvailable("icon-pixel.png", "crafts.png");
        if (lower.contains("cherry")) return firstAvailable("icon-cherry.png", "crafts.png");
        if (lower.contains("lemon") || lower.contains("lime")) return firstAvailable("icon-coaster.png", "crafts.png");
        if (lower.contains("blanket") || lower.contains("scarf") || lower.contains("hat")) {
            return firstAvailable("icon-yarn.png", "crafts.png");
        }
        return firstAvailable("icon-balloon.png", "crafts.png");
    }

    private static Image firstAvailable(String... filenames) {
        for (String f : filenames) {
            Image img = AppContext.loadImage(f);
            if (img != null) return img;
        }
        return null;
    }
}

import javafx.scene.image.Image;

public class AssetHelper {
    public static Image getCraftImage(String name) {
        if (name == null) return AppContext.loadImage("crafts.png");
        String lower = name.toLowerCase();

        if (lower.contains("spider")) return firstAvailable("Pixel Art (5).png", "crafts.png");
        if (lower.contains("hamster")) return firstAvailable("icon-hamster.png", "Pixel Art (9).png");
        if (lower.contains("cat") || lower.contains("kitty")) return firstAvailable("Pixel Art (19).png", "crafts.png");
        if (lower.contains("bunny") || lower.contains("rabbit")) return firstAvailable("Pixel Art (14).png", "crafts.png");
        if (lower.contains("otter")) return firstAvailable("Pixel Art (13).png", "crafts.png");
        if (lower.contains("turtle")) return firstAvailable("Pixel Art (15).png", "crafts.png");
        if (lower.contains("flower") || lower.contains("tulip")) return firstAvailable("Pixel Art (6).png", "crafts.png");
        if (lower.contains("bag") || lower.contains("tote")) return firstAvailable("Pixel Art (8).png", "Pixel Art (11).png");
        if (lower.contains("cherry")) return firstAvailable("Pixel Art (16).png", "crafts.png");
        if (lower.contains("lemon") || lower.contains("lime")) return firstAvailable("Pixel Art (17).png", "crafts.png");
        if (lower.contains("blanket") || lower.contains("scarf") || lower.contains("hat")) {
            return firstAvailable("icon-yarn.png", "crafts.png");
        }
        return firstAvailable("Pixel Art (10).png", "crafts.png");
    }

    private static Image firstAvailable(String... filenames) {
        for (String f : filenames) {
            Image img = AppContext.loadImage(f);
            if (img != null) return img;
        }
        return null;
    }
}

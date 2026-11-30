import java.io.File;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.text.Font;
import javafx.stage.Stage;

public class AppContext {
    private static final String DB_URL = "jdbc:sqlite:data/crafts.db";
    private static final String SCHEMA_PATH = "data/database.sql";

    private final Stage stage;
    private final Database db;
    private final UsersDAO usersDAO;
    private final UserCraftsDAO craftsDAO;
    private final UserInventoryDAO inventoryDAO;
    private final YarnProjectsDAO yarnProjectsDAO;
    private final BeadsProjectsDAO beadsProjectsDAO;
    private final Craft craftLogic;
    private final Pricing pricingLogic;

    private User currentUser;

    public AppContext(Stage stage) {
        this.stage = stage;
        this.db = new Database(DB_URL);
        if (!db.isInitialized()) {
            db.initialize(SCHEMA_PATH);
        }
        this.usersDAO = new UsersDAO(db);
        this.usersDAO.hashExistingPasswords();
        this.craftsDAO = new UserCraftsDAO(db);
        this.inventoryDAO = new UserInventoryDAO(db);
        this.yarnProjectsDAO = new YarnProjectsDAO(db);
        this.beadsProjectsDAO = new BeadsProjectsDAO(db);
        this.craftLogic = new Craft();
        this.pricingLogic = new Pricing();

        loadFont();
    }

    private void loadFont() {
        File fontFile = new File("assets/PixelifySans-Regular.ttf");
        if (fontFile.exists()) {
            Font.loadFont(fontFile.toURI().toString(), 16);
        }
    }

    public static Image loadImage(String filename) {
        File file = new File("assets/" + filename);
        if (file.exists()) {
            return new Image(file.toURI().toString());
        }
        return null;
    }

    public void showSignIn() {
        setScene(new SignInView(this).getView());
    }

    public void showSignUp() {
        setScene(new SignUpView(this).getView());
    }

    public void showDashboard() {
        setScene(new DashboardView(this).getView());
    }

    private void setScene(javafx.scene.Parent root) {
        javafx.geometry.Rectangle2D bounds = javafx.stage.Screen.getPrimary().getVisualBounds();
        double width = Math.min(1180, bounds.getWidth() - 40);
        Scene scene = new Scene(root, width, 820);
        File cssFile = new File("src/style.css");
        if (cssFile.exists()) {
            scene.getStylesheets().add(cssFile.toURI().toString());
        }
        stage.setScene(scene);
        resizeToContent();
        stage.centerOnScreen();
    }

    public void resizeToContent() {
        if (stage != null) {
            javafx.application.Platform.runLater(() -> {
                javafx.geometry.Rectangle2D bounds = javafx.stage.Screen.getPrimary().getVisualBounds();
                stage.sizeToScene();
                if (stage.getWidth() > bounds.getWidth() - 30) {
                    stage.setWidth(bounds.getWidth() - 30);
                }
                if (stage.getHeight() > bounds.getHeight() - 40) {
                    stage.setHeight(bounds.getHeight() - 40);
                }
                stage.centerOnScreen();
            });
        }
    }

    public void signOut() {
    currentUser = null;
    showSignIn();
}

    public User getCurrentUser() { return currentUser; }
    public void setCurrentUser(User currentUser) { this.currentUser = currentUser; }

    public UsersDAO getUsersDAO() { return usersDAO; }
    public UserCraftsDAO getCraftsDAO() { return craftsDAO; }
    public UserInventoryDAO getInventoryDAO() { return inventoryDAO; }
    public YarnProjectsDAO getYarnProjectsDAO() { return yarnProjectsDAO; }
    public BeadsProjectsDAO getBeadsProjectsDAO() { return beadsProjectsDAO; }
    public Craft getCraftLogic() { return craftLogic; }
    public Pricing getPricingLogic() { return pricingLogic; }
}
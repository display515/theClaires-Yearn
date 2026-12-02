import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;

public class SignInView {
    private final AppContext ctx;

    public SignInView(AppContext ctx) {
        this.ctx = ctx;
    }

    public Parent getView() {
        StackPane root = new StackPane();
        root.getStyleClass().add("auth-bg");

        VBox card = new VBox(14);
        card.getStyleClass().add("auth-card");
        card.setMaxWidth(440);
        card.setMaxHeight(450);
        card.setAlignment(Pos.CENTER);

        Image logoImg = AppContext.loadImage("logo-yarn.png");
        if (logoImg != null) {
            ImageView iv = new ImageView(logoImg);
            iv.setFitHeight(100);
            iv.setPreserveRatio(true);
            card.getChildren().add(iv);
        } else {
            Label brand = new Label("Yearn");
            brand.getStyleClass().add("brand-title");
            card.getChildren().add(brand);
        }

        Label heading = new Label("Sign In");
        heading.getStyleClass().add("page-title");

        VBox userBox = new VBox(5);
        Label userLbl = new Label("Username");
        userLbl.getStyleClass().add("field-label");
        TextField usernameField = new TextField();
        usernameField.setPromptText("Enter your username (e.g. kin_crochets)");
        usernameField.getStyleClass().add("yearn-input");
        userBox.getChildren().addAll(userLbl, usernameField);

        VBox passBox = new VBox(5);
        Label passLbl = new Label("Password");
        passLbl.getStyleClass().add("field-label");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Enter your password");
        passwordField.getStyleClass().add("yearn-input");
        passBox.getChildren().addAll(passLbl, passwordField);

        Label errorLabel = new Label();
        errorLabel.getStyleClass().add("error-label");
        errorLabel.setWrapText(true);

        Button signInBtn = new Button("Sign In");
        signInBtn.getStyleClass().add("primary-btn");
        signInBtn.setPrefWidth(220);

        Runnable handleLogin = () -> {
            String username = usernameField.getText().trim();
            String password = passwordField.getText().trim();
            if (username.isEmpty() || password.isEmpty()) {
                errorLabel.setText("Please enter both username and password.");
                return;
            }
            User user = ctx.getUsersDAO().login(username, password);
            if (user == null) {
                errorLabel.setText("Invalid username or password.");
                return;
            }
            ctx.setCurrentUser(user);
            ctx.showDashboard();
        };

        signInBtn.setOnAction(e -> handleLogin.run());
        passwordField.setOnAction(e -> handleLogin.run());

        HBox switchRow = new HBox(4);
        switchRow.setAlignment(Pos.CENTER);
        Label noAcc = new Label("Don't have an account?");
        noAcc.getStyleClass().add("hint-label");
        Button goSignUp = new Button("Sign Up");
        goSignUp.getStyleClass().add("link-btn");
        goSignUp.setOnAction(e -> ctx.showSignUp());
        switchRow.getChildren().addAll(noAcc, goSignUp);

        card.getChildren().addAll(heading, userBox, passBox, errorLabel, signInBtn, switchRow);
        VBox.setMargin(signInBtn, new Insets(6, 0, 0, 0));
        root.getChildren().add(card);
        return root;
    }
}

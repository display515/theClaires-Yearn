import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;

public class SignUpView {
    private final AppContext ctx;

    public SignUpView(AppContext ctx) {
        this.ctx = ctx;
    }

    public Parent getView() {
        StackPane root = new StackPane();
        root.getStyleClass().add("auth-bg");

        VBox card = new VBox(12);
        card.getStyleClass().add("auth-card");
        card.setMaxWidth(540);
        card.setAlignment(Pos.CENTER);

        HBox logoBox = new HBox(10);
        logoBox.setAlignment(Pos.CENTER);
        Image logoImg = AppContext.loadImage("logo-yarn.png");
        if (logoImg != null) {
            ImageView iv = new ImageView(logoImg);
            iv.setFitHeight(100);
            iv.setPreserveRatio(true);
            logoBox.getChildren().add(iv);
        } else {
            Label brand = new Label("Yearn");
            brand.getStyleClass().add("brand-title");
            logoBox.getChildren().add(brand);
        }

        Label heading = new Label("Create Account");
        heading.getStyleClass().add("page-title");

        // Username & Email row
        GridPane grid = new GridPane();
        grid.setHgap(14);
        grid.setVgap(10);

        TextField usernameField = new TextField();
        usernameField.setPromptText("Username (min 3 chars, no spaces)");
        usernameField.getStyleClass().add("yearn-input");

        TextField emailField = new TextField();
        emailField.setPromptText("you@example.com");
        emailField.getStyleClass().add("yearn-input");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password (min 6 chars)");
        passwordField.getStyleClass().add("yearn-input");

        PasswordField confirmField = new PasswordField();
        confirmField.setPromptText("Confirm password");
        confirmField.getStyleClass().add("yearn-input");

        grid.add(makeLabeledField("Username", usernameField), 0, 0);
        grid.add(makeLabeledField("Email", emailField), 1, 0);
        grid.add(makeLabeledField("Password", passwordField), 0, 1);
        grid.add(makeLabeledField("Confirm Password", confirmField), 1, 1);

        ColumnConstraints col = new ColumnConstraints();
        col.setPercentWidth(50);
        grid.getColumnConstraints().addAll(col, col);

        // Craft type toggles (Crochet / Beads)
        VBox craftBox = new VBox(6);
        Label craftLbl = new Label("What do you craft?");
        craftLbl.getStyleClass().add("field-label");

        ToggleButton crochetBtn = new ToggleButton("Crochet (Yarn)");
        crochetBtn.getStyleClass().add("craft-toggle");
        ToggleButton beadsBtn = new ToggleButton("Beads (Beading)");
        beadsBtn.getStyleClass().add("craft-toggle");

        HBox toggleRow = new HBox(12, crochetBtn, beadsBtn);
        craftBox.getChildren().addAll(craftLbl, toggleRow);

        // Optional starter inventory box matching your Figma design
        VBox invBox = new VBox(4);
        Label invLbl = new Label("Enter Starter Inventory (Optional)");
        invLbl.getStyleClass().add("field-label");
        Label invHint = new Label("One per line: Yarn, purple, 100  or  Bead, pink, 50");
        invHint.getStyleClass().add("hint-label");
        TextArea invArea = new TextArea();
        invArea.setPromptText("Yarn, purple, 100\nBead, white, 50");
        invArea.setPrefRowCount(3);
        invArea.getStyleClass().add("yearn-textarea");
        invBox.getChildren().addAll(invLbl, invHint, invArea);

        Label errorLabel = new Label();
        errorLabel.getStyleClass().add("error-label");
        errorLabel.setWrapText(true);

        Button signUpBtn = new Button("Sign Up");
        signUpBtn.getStyleClass().add("primary-btn");
        signUpBtn.setPrefWidth(220);

        signUpBtn.setOnAction(e -> {
            String username = usernameField.getText().trim();
            String email = emailField.getText().trim();
            String password = passwordField.getText().trim();
            String confirm = confirmField.getText().trim();

            if (username.length() < 3 || username.contains(" ")) {
                errorLabel.setText("Username must be at least 3 characters with no spaces.");
                return;
            }
            if (ctx.getUsersDAO().usernameExists(username)) {
                errorLabel.setText("That username is already taken.");
                return;
            }
            if (!email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
                errorLabel.setText("Please enter a valid email address.");
                return;
            }
            if (ctx.getUsersDAO().emailExists(email)) {
                errorLabel.setText("That email is already registered.");
                return;
            }
            if (password.length() < 6) {
                errorLabel.setText("Password must be at least 6 characters.");
                return;
            }
            if (!password.equals(confirm)) {
                errorLabel.setText("Passwords do not match.");
                return;
            }
            if (!crochetBtn.isSelected() && !beadsBtn.isSelected()) {
                errorLabel.setText("Please select at least one craft (Crochet or Beads).");
                return;
            }

            User created = ctx.getUsersDAO().register(username, email, password);
            if (created == null) {
                errorLabel.setText("Could not create account. Please try again.");
                return;
            }

            if (crochetBtn.isSelected()) {
                ctx.getCraftsDAO().insert(created.getId(), "crocheting");
            }
            if (beadsBtn.isSelected()) {
                ctx.getCraftsDAO().insert(created.getId(), "beading");
            }

            parseAndSaveInventory(created.getId(), invArea.getText());

            ctx.setCurrentUser(created);
            ctx.showDashboard();
        });

        HBox switchRow = new HBox(4);
        switchRow.setAlignment(Pos.CENTER);
        Label hasAcc = new Label("Already have an account?");
        hasAcc.getStyleClass().add("hint-label");
        Button goSignIn = new Button("Sign In");
        goSignIn.getStyleClass().add("link-btn");
        goSignIn.setOnAction(e -> ctx.showSignIn());
        switchRow.getChildren().addAll(hasAcc, goSignIn);

        card.getChildren().addAll(logoBox, heading, grid, craftBox, invBox, errorLabel, signUpBtn, switchRow);
        VBox.setMargin(signUpBtn, new Insets(4, 0, 0, 0));
        root.getChildren().add(card);
        return root;
    }

    private VBox makeLabeledField(String labelText, Control input) {
        VBox box = new VBox(4);
        Label lbl = new Label(labelText);
        lbl.getStyleClass().add("field-label");
        box.getChildren().addAll(lbl, input);
        return box;
    }

    private void parseAndSaveInventory(int userId, String rawText) {
        if (rawText == null || rawText.isBlank()) return;
        for (String line : rawText.split("\\R")) {
            String[] parts = line.split(",");
            if (parts.length < 3) continue;
            try {
                String typeOrName = parts[0].trim();
                String color = parts[1].trim();
                int grams = Integer.parseInt(parts[2].trim().replaceAll("[^0-9]", ""));
                if (grams <= 0 || color.isEmpty()) continue;

                boolean isBead = typeOrName.toLowerCase().contains("bead");
                Material mat = isBead
                    ? new Bead(0, typeOrName, color, grams, 1.0)
                    : new Yarn(0, typeOrName, color, grams, 0.5);
                ctx.getInventoryDAO().insert(userId, mat);
            } catch (Exception ignored) {
                // Skip malformed lines silently
            }
        }
    }
}
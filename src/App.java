import javafx.application.Application;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) {
        stage.setTitle("Yearn");
        AppContext context = new AppContext(stage);
        context.showSignIn();
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class ThreadCount {
    private static final String DB_URL = "jdbc:sqlite:data/crafts.db";
    private static final String SCHEMA_PATH = "data/database.sql";
    private static final int CURRENT_USER_ID = 4; // temporary until login exists

    private final Scanner scanner = new Scanner(System.in);
    private final Database db = new Database(DB_URL);
    private final UserInventoryDAO inventoryDAO = new UserInventoryDAO(db);
    private final UserCraftsDAO craftsDAO = new UserCraftsDAO(db);
    private final YarnProjectsDAO yarnProjectsDAO = new YarnProjectsDAO(db);
    private final BeadsProjectsDAO beadsProjectsDAO = new BeadsProjectsDAO(db);
    private final Pricing pricing = new Pricing();
    private final Craft craft = new Craft();

    private final List<Material> materials = new ArrayList<>();
    private final List<Project> projects = new ArrayList<>();
    private final List<String> crafts = new ArrayList<>();

    public static void main(String[] args) {
        new ThreadCount().run();
    }

    private void run() {
        setupDatabase();
        int choice;
        do {
            displayMenu();
            choice = readMenuChoice();
            handleChoice(choice);
        } while (choice != 4);
        scanner.close();
    }

    private void setupDatabase() {
        if (!db.isInitialized()) {
            System.out.println("Setting up database...");
            db.initialize(SCHEMA_PATH);
        }
        System.out.println("Welcome to Yearn Console!");
    }

    private void loadData() {
        materials.clear();
        projects.clear();
        crafts.clear();
        materials.addAll(inventoryDAO.getAllByUser(CURRENT_USER_ID));
        projects.addAll(yarnProjectsDAO.getAllByUser(CURRENT_USER_ID));
        projects.addAll(beadsProjectsDAO.getAllByUser(CURRENT_USER_ID));
        crafts.addAll(craftsDAO.getAllByUser(CURRENT_USER_ID));
    }

    public void displayMenu() {
        System.out.println("\n~~~~ Yearn Console ~~~~");
        System.out.println("1. Overview Materials");
        System.out.println("2. Available Crafts");
        System.out.println("3. Current Projects");
        System.out.println("4. Exit");
    }

    private int readMenuChoice() {
        while (true) {
            System.out.print("Choose Action: ");
            try {
                int choice = scanner.nextInt();
                scanner.nextLine();
                if (choice >= 1 && choice <= 4) {
                    return choice;
                }
                System.out.println("Invalid input. Please choose between 1-4 and try again.");
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please input only numbers between 1-4 and try again.");
                scanner.nextLine();
            } catch (NoSuchElementException e) {
                return 4;
            }
        }
    }

    private void handleChoice(int choice) {
        if (choice != 4) {
            loadData();
        }
        switch (choice) {
            case 1 -> showMaterials();
            case 2 -> showCrafts();
            case 3 -> showProjects();
            case 4 -> System.out.println("\nGoodbye!");
        }
    }

    private void showMaterials() {
        System.out.println("\n[Overview Materials]");
        if (materials.isEmpty()) {
            System.out.println("No materials yet.");
            return;
        }
        for (Material m : materials) {
            System.out.println(m.getType() + ": " + m);
        }
    }

    private void showCrafts() {
    System.out.println("\n[Available Crafts]");
    System.out.println("Your crafts: " + (crafts.isEmpty() ? "none yet" : String.join(", ", crafts)));

    List<Project> makeable = craft.recommendCraft(projects, materials);
    System.out.println("\nProjects you can make with your current materials:");
    if (makeable.isEmpty()) {
        System.out.println("None right now. Check Current Projects to see what is missing.");
        return;
    }
    for (Project p : makeable) {
        System.out.printf("- %s (%s) - suggested price PHP %.2f%n",
            p.getName(), p.getCraftType(), pricing.calculatePrice(p, materials));
    }
}

    private void showProjects() {
    System.out.println("\n[Current Projects]");
    if (projects.isEmpty()) {
        System.out.println("No projects yet.");
        return;
    }
    for (Project p : projects) {
        System.out.println("- " + p.getName() + " (" + p.getStatus() + "): " + p.getDescription());
        System.out.printf("    Material cost: PHP %.2f | Labor: PHP %.2f (%.1f hrs) | Price: PHP %.2f%n",
            pricing.calculateMaterialCost(p, materials),
            pricing.calculateLaborCost(p),
            pricing.estimateHours(p),
            pricing.calculatePrice(p, materials));

        Map<String, Integer> missing = craft.checkAvailability(p, materials);
        if (missing.isEmpty()) {
            System.out.println("    Materials: enough in stock");
        } else {
            missing.forEach((color, grams) ->
                System.out.println("    Missing: " + color + " " + grams + "g"));
        }
    }
}
}
import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class ThreadCount {
    private static final String DB_URL = "jdbc:sqlite:data/crafts.db";
    private static final String SCHEMA_PATH = "data/database.sql";
    private int currentUserId;

    private final Scanner scanner = new Scanner(System.in);
    private final Database db = new Database(DB_URL);
    private final UserInventoryDAO inventoryDAO = new UserInventoryDAO(db);
    private final UserCraftsDAO craftsDAO = new UserCraftsDAO(db);
    private final YarnProjectsDAO yarnProjectsDAO = new YarnProjectsDAO(db);
    private final BeadsProjectsDAO beadsProjectsDAO = new BeadsProjectsDAO(db);
    private final UsersDAO usersDAO = new UsersDAO(db);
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
        usersDAO.hashExistingPasswords();

        User user = authMenu();
        if (user == null) {
            System.out.println("\nGoodbye!");
            scanner.close();
            return;
        }
        currentUserId = user.getId();
        System.out.println("\nWelcome, " + user.getUsername() + "!");

        int choice;
        do {
            displayMenu();
            choice = readMenuChoice();
            handleChoice(choice);
        } while (choice != 4);
        scanner.close();
    }

    private void setupDatabase() {
        if (Boolean.getBoolean("resetdb")) {
            new java.io.File("data/crafts.db").delete();
        }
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
        materials.addAll(inventoryDAO.getAllByUser(currentUserId));
        projects.addAll(yarnProjectsDAO.getAllByUser(currentUserId));
        projects.addAll(beadsProjectsDAO.getAllByUser(currentUserId));
        crafts.addAll(craftsDAO.getAllByUser(currentUserId));
    }

    // ---------- main menu ----------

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
        switch (choice) {
            case 1 -> materialsMenu();
            case 2 -> { loadData(); showCrafts(); }
            case 3 -> projectsMenu();
            case 4 -> System.out.println("\nGoodbye!");
        }
    }

    // ---------- input helpers ----------

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter whole numbers only.");
            }
        }
    }

    private int readIntInRange(String prompt, int min, int max) {
        while (true) {
            int value = readInt(prompt);
            if (value >= min && value <= max) {
                return value;
            }
            System.out.println("Invalid input. Please choose between " + min + "-" + max + ".");
        }
    }

    private double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Double.parseDouble(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
            }
        }
    }

    private String readText(String prompt) {
        while (true) {
            System.out.print(prompt);
            String text = scanner.nextLine().trim();
            if (!text.isEmpty()) {
                return text;
            }
            System.out.println("This cannot be empty.");
        }
    }

    // ---------- login / register ----------

    private User authMenu() {
        while (true) {
            System.out.println("\n~~~~ Yearn Login ~~~~");
            System.out.println("1. Log in");
            System.out.println("2. Register");
            System.out.println("3. Exit");
            int choice = readIntInRange("Choose: ", 1, 3);

            User user = null;
            switch (choice) {
                case 1 -> user = login();
                case 2 -> user = register();
                case 3 -> { return null; }
            }
            if (user != null) {
                return user;
            }
        }
    }

    private User login() {
        System.out.println("\n[Log in]");
        for (int attempt = 1; attempt <= 3; attempt++) {
            String username = readText("Username: ");
            String password = readText("Password: ");
            User user = usersDAO.login(username, password);
            if (user != null) {
                return user;
            }
            System.out.println("Wrong username or password. (" + attempt + "/3)");
        }
        System.out.println("Too many failed attempts.");
        return null;
    }

    private User register() {
        System.out.println("\n[Register]");

        String username;
        while (true) {
            username = readText("Username: ");
            if (username.length() < 3 || username.contains(" ")) {
                System.out.println("Username must be at least 3 characters with no spaces.");
            } else if (usersDAO.usernameExists(username)) {
                System.out.println("That username is already taken.");
            } else {
                break;
            }
        }

        String email;
        while (true) {
            email = readText("Email: ");
            if (!email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
                System.out.println("Please enter a valid email.");
            } else if (usersDAO.emailExists(email)) {
                System.out.println("That email is already registered.");
            } else {
                break;
            }
        }

        String password;
        while (true) {
            password = readText("Password (at least 6 characters): ");
            if (password.length() < 6) {
                System.out.println("Password is too short.");
                continue;
            }
            if (!password.equals(readText("Confirm password: "))) {
                System.out.println("Passwords do not match.");
                continue;
            }
            break;
        }

        User user = usersDAO.register(username, email, password);
        if (user == null) {
            System.out.println("Could not create the account.");
            return null;
        }
        askCrafts(user.getId());
        System.out.println("Account created!");
        return user;
    }

    private void askCrafts(int userId) {
        System.out.println("\nWhat do you craft?");
        System.out.println("1. Crocheting (yarn)");
        System.out.println("2. Beading (beads)");
        System.out.println("3. Both");
        int choice = readIntInRange("Choose: ", 1, 3);
        if (choice == 1 || choice == 3) {
            craftsDAO.insert(userId, "crocheting");
        }
        if (choice == 2 || choice == 3) {
            craftsDAO.insert(userId, "beading");
        }
    }

    // ---------- materials ----------

    private void materialsMenu() {
        int choice;
        do {
            loadData();
            showMaterials();
            System.out.println("\n1. Add material");
            System.out.println("2. Use material");
            System.out.println("3. Update material");
            System.out.println("4. Back");
            choice = readIntInRange("Choose: ", 1, 4);
            switch (choice) {
                case 1 -> addMaterial();
                case 2 -> useMaterial();
                case 3 -> updateMaterial();
            }
        } while (choice != 4);
    }

    private void showMaterials() {
        System.out.println("\n[Overview Materials]");
        if (materials.isEmpty()) {
            System.out.println("No materials yet.");
            return;
        }
        for (int i = 0; i < materials.size(); i++) {
            Material m = materials.get(i);
            System.out.println((i + 1) + ". " + m.getType() + ": " + m);
        }
    }

    private Material pickMaterial() {
        if (materials.isEmpty()) {
            System.out.println("No materials yet.");
            return null;
        }
        int index = readIntInRange("Material number: ", 1, materials.size());
        return materials.get(index - 1);
    }

    private Material findMaterial(String name, String color, String craftType) {
        for (Material m : materials) {
            if (m.getCraftType().equals(craftType)
                    && m.getName().equalsIgnoreCase(name)
                    && m.getColor().equalsIgnoreCase(color)) {
                return m;
            }
        }
        return null;
    }

    private void addMaterial() {
        System.out.println("\n1. Yarn (crocheting)");
        System.out.println("2. Beads (beading)");
        int type = readIntInRange("Type: ", 1, 2);
        String craftType = (type == 1) ? "crocheting" : "beading";
        String name = readText("Name: ");
        String color = readText("Color: ");
        int grams = readInt("Grams to add: ");

        try {
            if (grams <= 0) {
                throw new IllegalArgumentException("Amount can't be less than or equal to 0.");
            }
            boolean saved;
            Material existing = findMaterial(name, color, craftType);
            if (existing != null) {
                existing.add(grams);
                saved = inventoryDAO.update(existing);
            } else {
                double price = readDouble("Price per gram (PHP): ");
                Material created = (type == 1)
                    ? new Yarn(0, name, color, grams, price)
                    : new Bead(0, name, color, grams, price);
                saved = inventoryDAO.insert(currentUserId, created);
            }
            System.out.println(saved ? "Saved." : "Could not save.");
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void useMaterial() {
        Material m = pickMaterial();
        if (m == null) {
            return;
        }
        int amount = readInt("Grams to use: ");
        try {
            m.use(amount);
            System.out.println(inventoryDAO.update(m) ? "Saved." : "Could not save.");
        } catch (InsufficientMaterialException | IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void updateMaterial() {
        Material m = pickMaterial();
        if (m == null) {
            return;
        }
        int grams = readInt("New total grams: ");
        double price = readDouble("New price per gram (PHP): ");
        try {
            m.setGrams(grams);
            m.setPricePerGram(price);
            System.out.println(inventoryDAO.update(m) ? "Saved." : "Could not save.");
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // ---------- crafts ----------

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

    // ---------- projects ----------

    private void projectsMenu() {
        int choice;
        do {
            loadData();
            showProjects();
            System.out.println("\n1. Add project");
            System.out.println("2. Update project status");
            System.out.println("3. Back");
            choice = readIntInRange("Choose: ", 1, 3);
            switch (choice) {
                case 1 -> addProject();
                case 2 -> updateProjectStatus();
            }
        } while (choice != 3);
    }

    private void showProjects() {
        System.out.println("\n[Current Projects]");
        if (projects.isEmpty()) {
            System.out.println("No projects yet.");
            return;
        }
        for (int i = 0; i < projects.size(); i++) {
    Project p = projects.get(i);
    System.out.println((i + 1) + ". " + p.getName() + " (" + p.getStatus() + "): " + p.getDescription());
    printProjectCosts(p);
}
    }

    private void updateProjectStatus() {
        if (projects.isEmpty()) {
            System.out.println("No projects yet.");
            return;
        }
        int index = readIntInRange("Project number: ", 1, projects.size());
        Project p = projects.get(index - 1);

        ProjectStatus[] statuses = ProjectStatus.values();
        for (int i = 0; i < statuses.length; i++) {
            System.out.println((i + 1) + ". " + statuses[i]);
        }
        ProjectStatus status = statuses[readIntInRange("New status: ", 1, statuses.length) - 1];

        p.updateStatus(status);
        boolean saved = p.getCraftType().equals("beading")
            ? beadsProjectsDAO.updateStatus(p.getId(), status)
            : yarnProjectsDAO.updateStatus(p.getId(), status);
        System.out.println(saved ? "Saved." : "Could not save.");
    }

    private void printProjectCosts(Project p) {
    System.out.printf("    Material cost: PHP %.2f | Labor: PHP %.2f (%.1f hrs) | Price: PHP %.2f%n",
        pricing.calculateMaterialCost(p, materials),
        pricing.calculateLaborCost(p),
        pricing.estimateHours(p),
        pricing.calculatePrice(p, materials));

    List<String> estimated = pricing.unpricedColors(p, materials);
    if (!estimated.isEmpty()) {
        System.out.println("    Note: no " + String.join(", ", estimated)
            + " in stock, so the average price of your " + p.getCraftType() + " stock was used.");
    }

    Map<String, Integer> missing = craft.checkAvailability(p, materials);
    if (missing.isEmpty()) {
        System.out.println("    Materials: enough in stock");
    } else {
        missing.forEach((color, grams) ->
            System.out.println("    Missing: " + color + " " + grams + "g"));
    }
}

private void addProject() {
        System.out.println("\n[Add Project]");
        System.out.println("1. Crocheting (yarn)");
        System.out.println("2. Beading (beads)");
        int type = readIntInRange("Craft: ", 1, 2);
        String craftType = (type == 1) ? "crocheting" : "beading";

        String name = readText("Project name: ");
        System.out.print("Description (optional): ");
        String description = scanner.nextLine().trim();

        ProjectStatus[] statuses = ProjectStatus.values();
        for (int i = 0; i < statuses.length; i++) {
            System.out.println((i + 1) + ". " + statuses[i]);
        }
        ProjectStatus status = statuses[readIntInRange("Status: ", 1, statuses.length) - 1];

        // color -> grams; entering the same color twice adds the grams together
        Map<String, Integer> needs = new LinkedHashMap<>();
        System.out.println("\nEnter the colors this project needs.");
        boolean adding = true;
        while (adding) {
            String color = readText("Color: ").toLowerCase();
            int grams = readInt("Grams needed: ");
            try {
                MaterialRequirement r = new MaterialRequirement(color, grams);
                needs.merge(r.getColor(), r.getGrams(), Integer::sum);
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
            if (!needs.isEmpty()) {
                adding = readIntInRange("Add another color? (1 = yes, 2 = no): ", 1, 2) == 1;
            }
        }

        List<MaterialRequirement> requirements = new ArrayList<>();
        needs.forEach((color, grams) -> requirements.add(new MaterialRequirement(color, grams)));

        Project draft = new Project(0, currentUserId, name, description, status, craftType);
        requirements.forEach(draft::addRequirement);

        System.out.println("\n--- Preview ---");
        System.out.println(name + " (" + status + ")");
        requirements.forEach(r ->
            System.out.println("    " + r.getColor() + ": " + r.getGrams() + "g"));
        printProjectCosts(draft);

        if (readIntInRange("\nSave this project? (1 = yes, 2 = no): ", 1, 2) == 2) {
            System.out.println("Cancelled.");
            return;
        }

        boolean saved = craftType.equals("beading")
            ? beadsProjectsDAO.insert(name, description, status, currentUserId, requirements)
            : yarnProjectsDAO.insert(name, description, status, currentUserId, requirements);
        System.out.println(saved ? "Saved." : "Could not save.");
    }
}
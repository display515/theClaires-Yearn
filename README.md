<p align="center">
  <img src="assets/yearn-cat.gif" alt="Yearn: a black pixel-art cat playing with a ball of yarn" width="760">
</p>

# 🧶 Yearn

**A pixel-art desktop app that helps yarn and bead crafters manage their materials, plan projects, and price their handmade work.**

Yearn is an offline Java desktop application built with JavaFX and SQLite. Crafters can keep track of the yarn and beads they own, see which crafts they can make with what is in stock, follow their projects from start to finish, and work out a fair selling price from materials and labor, all in one cozy pink-and-purple pixel interface.

## 💭 Overview

Crafting hobbies pile up quickly: half-used skeins, loose beads, unfinished projects, and no clear idea what a finished piece should cost. Notes apps and spreadsheets track a list, but they do not tell you whether you have enough material for a pattern or what to charge for it.

Yearn connects the three: **materials → crafts and projects → pricing.**

### Main Features

| Feature | Description |
| --- | --- |
| Account Registration and Authentication | Sign up and sign in with a username and password. Passwords are hashed, and each account only sees its own data. New users choose their craft (yarn, beads, or both). |
| Dashboard | A home screen with a pixel-art banner, a material overview (yarn and bead totals in grams), a list of crafts you can make right now, and your ongoing projects. |
| Materials Inventory | Add, edit, search, and delete the yarn and beads you own, with the amount remaining tracked in grams. |
| Crafts and Projects | Create yarn projects (with a list of required materials) and bead projects (with total grams needed). Each project has a status: **Pending**, **Currently Working On**, or **Done**, shown as a colored badge. |
| Craft Availability Check | Compares each craft's requirements against your inventory and marks it **You can make this** or **Not Enough**. |
| Pricing Calculator | Pick a project and get the material cost, estimated hours, labor cost, and a suggested final price. |
| Sign Out Confirmation | Click your avatar to sign out. A confirmation pop-up keeps you from leaving by accident. |

## 📦 OOP Concepts Applied

### 💊 Encapsulation

- `Material` and `Project` keep their fields **private**. Outside classes can only read them through getters and change them through validated methods.
- `Material` rejects bad data before it is stored: names and colors cannot be blank, and grams and price cannot be negative. Its setters are `final`, so no subclass can bypass these checks.
- `Material.use()` refuses to use more grams than are left and throws a custom `InsufficientMaterialException`.
- `Project.getRequirements()` returns an **unmodifiable** list, so other classes cannot change a project's requirements behind its back.

Example (`Material.java`):

```java
public abstract class Material {
    private final int id;
    private final String name;
    private final String color;
    private int grams;
    private double pricePerGram;

    public final void setGrams(int grams) {
        if (grams < 0) {
            throw new IllegalArgumentException("Grams cannot be negative");
        }
        this.grams = grams;
    }

    public void use(int amount) throws InsufficientMaterialException {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount can't be less than or equal to 0.");
        }
        if (amount > grams) {
            throw new InsufficientMaterialException(
                "Not enough " + color + " " + name + ": need " + amount + "g but only " + grams + "g left.");
        }
        grams -= amount;
    }
}
```

Example (`Project.java`):

```java
private final List<MaterialRequirement> requirements = new ArrayList<>();

public List<MaterialRequirement> getRequirements() {
    return Collections.unmodifiableList(requirements);
}
```

### 💖 Abstraction

- `Material` is an **abstract class** that holds everything yarn and beads have in common: name, color, grams, price per gram, and the `add()`, `use()`, and `calculateCost()` behavior.
- It declares two abstract methods, `getType()` and `getCraftType()`, which every kind of material must define for itself.
- The views also never see the database or the pricing formula. `DashboardView` just asks `ctx.getPricingLogic()` for the numbers it needs.

Example (`Material.java`):

```java
public abstract String getType();
public abstract String getCraftType();
```

Example (`DashboardView.java`, pricing pop-up):

```java
double matCost    = ctx.getPricingLogic().calculateMaterialCost(selected, mats);
double hours      = ctx.getPricingLogic().estimateHours(selected);
double labor      = ctx.getPricingLogic().calculateLaborCost(selected);
double finalPrice = ctx.getPricingLogic().calculatePrice(selected, mats);
```

### 🔗 Inheritance

- `Yarn` and `Bead` both **extend** `Material`. They reuse its validation, `add()`, `use()`, and `calculateCost()` without copying any code, and only supply their own type and craft name.

Example (`Yarn.java` and `Bead.java`):

```java
public class Yarn extends Material {
    public Yarn(int id, String name, String color, int grams, double pricePerGram) {
        super(id, name, color, grams, pricePerGram);
    }

    @Override
    public String getType() { return "Yarn"; }

    @Override
    public String getCraftType() { return "crocheting"; }
}

public class Bead extends Material {
    public Bead(int id, String name, String color, int grams, double pricePerGram) {
        super(id, name, color, grams, pricePerGram);
    }

    @Override
    public String getType() { return "Bead"; }

    @Override
    public String getCraftType() { return "beading"; }
}
```

### ✨ Polymorphism

- The inventory is stored as a single `List<Material>` that holds both `Yarn` and `Bead` objects. The dashboard loops over it and treats every item the same way.
- When a user adds a material, the app creates either a `Bead` or a `Yarn`, but stores it in a plain `Material` reference. Each object answers `getType()` and `getCraftType()` in its own way.

Example (`DashboardView.java`):

```java
// One Material variable holds either subclass
Material m = "Bead".equals(typeBox.getValue())
    ? new Bead(0, name, color, grams, price)
    : new Yarn(0, name, color, grams, price);
ctx.getInventoryDAO().insert(ctx.getCurrentUser().getId(), m);

// The dashboard handles all materials through the Material type
for (Material m : materials) {
    list.getChildren().add(makeMaterialRow(m));
}
```

## 🛠️ Program Structure

```
theClaires-Yearn/
├── .vscode/                 # Editor settings
├── assets/                  # Pixel art, icons, banner, README animation, PixelifySans-Regular.ttf
├── bin/                     # Compiled classes
├── data/
│   ├── database.sql         # Database schema
│   └── crafts.db            # SQLite database (created on first run)
├── lib/                     # External libraries (JavaFX, SQLite JDBC)
├── src/
│   ├── App.java             # Entry point
│   ├── AppContext.java      # Shared state: stage, DAOs, logic classes, scene switching
│   ├── SignInView.java      # Sign in screen
│   ├── SignUpView.java      # Sign up screen
│   ├── DashboardView.java   # Dashboard, folder pop-ups, material/project forms, pricing
│   ├── Database.java        # SQLite connection and schema setup
│   ├── *DAO.java            # Users, crafts, inventory, yarn projects, bead projects
│   ├── Material.java        # Abstract base class for materials
│   ├── Yarn.java            # Extends Material
│   ├── Bead.java            # Extends Material
│   ├── Project.java         # A craft project and its material requirements
│   ├── ProjectStatus.java   # PENDING, CURRENTLY_WORKING_ON, DONE
│   ├── MaterialRequirement.java
│   ├── InsufficientMaterialException.java
│   ├── Craft.java           # "Can I make this?" logic
│   ├── Pricing.java         # Material, labor, and price calculations
│   └── style.css            # Pink and purple JavaFX theme
├── temporary storage/
├── .gitignore
└── README.md
```

**Main roles**

- `App` and `AppContext`: launch the JavaFX window, load the pixel font and stylesheet, and switch between the sign in, sign up, and dashboard scenes.
- `SignInView`, `SignUpView`, `DashboardView`: the screens. The dashboard also builds the Materials, Crafts, and Projects folder pop-ups and the pricing calculator.
- `Database` and the `*DAO` classes: open the SQLite file and run all reads and writes for users, inventory, and projects.
- `Material`, `Yarn`, `Bead`, `Project`, `ProjectStatus`, and `MaterialRequirement`: the core domain classes.
- `Craft` and `Pricing`: the business logic for what you can make and what to charge.
## 🖥️ How to Run the Program

**Prerequisites**

- Java Development Kit (JDK) 17 or newer, added to your system PATH
- JavaFX SDK (matching your JDK)
- SQLite JDBC driver (in `lib/` if it is bundled with the repo)

**Step by step**

1. Clone the repository:

   ```bash
   git clone https://github.com/display515/theClaires-Yearn.git
   cd theClaires-Yearn
   ```

2. Compile the source files. Run from the project root so the relative paths (`data/`, `assets/`, `src/style.css`) work:

   ```bash
   javac --module-path <path-to-javafx>/lib --add-modules javafx.controls -cp "lib/*" -d bin src/*.java
   ```

3. Run the app (use `;` instead of `:` on Windows):

   ```bash
   java --module-path <path-to-javafx>/lib --add-modules javafx.controls -cp "bin:lib/*" App
   ```

4. Create an account:
   - Open the **Sign Up** screen, enter a username and password, and choose your craft.
   - Sign in, then use **Materials** to add the yarn and beads you own.
   - Add crafts and projects, update their status as you work, and open **Pricing** to get a suggested price.

**Notes**

- All data is stored offline in `data/crafts.db`, so no internet connection is needed.
- On the first launch the database is created from `data/database.sql`.
- If the pixel font does not show up, check that `assets/PixelifySans-Regular.ttf` exists. The app falls back to Consolas.

## 👾 Sample Output

| Sign In | Sign Up |
| --- | --- |
| ![Sign In](assets/screenshots/sign-in.png) | ![Sign Up](assets/screenshots/sign-up.png) |

| Dashboard | Sign Out Confirmation |
| --- | --- |
| ![Dashboard](assets/screenshots/dashboard.png) | ![Sign Out](assets/screenshots/sign-out.png) |

| Materials | Crafts |
| --- | --- |
| ![Materials](assets/screenshots/materials.png) | ![Crafts](assets/screenshots/crafts.png) |

| Projects | Add Crafts/Projects |
| --- | --- |
| ![Projects](assets/screenshots/projects.png) | ![Add Crafts/Projects](assets/screenshots/add-crafts-projects.png) |

| Add Material | Pricing Calculator |
| --- | --- |
| ![Add Material](assets/screenshots/add-material.png) | ![Pricing](assets/screenshots/pricing.png) |

## 📝 Other Sections

### Known Limitations

- **Offline and single device:** data lives in a local SQLite file, so it does not sync across computers or to the cloud.
- **No online selling or payments:** Yearn suggests a price, but it does not process orders or payments.
- **Two craft types:** only yarn and beads are supported for now.
- **Manual inventory:** material amounts are updated by hand and are not scanned or imported.
- **Fixed window:** the window size is set so the pixel layout stays consistent.

### Future Improvements

- Support more craft types, such as embroidery, crochet patterns, and resin.
- Automatically deduct materials from the inventory when a project is marked **Done**.
- Add a customizable hourly labor rate and profit margin in the pricing calculator.
- Export and import data, and print or share price quotes.
- Add charts for material usage and earnings over time.

## ✨ Authors & Credits

**Team theClaires**

| <img src="assets/glance.png" width="100" height="100" /> | <img src="assets/isha.png" width="100" height="100" /> | <img src="assets/edward.png" width="100" height="100" /> |
| :---: | :---: | :---: |
| **[Glance](https://github.com/display515)**<br>Backend, UI/UX Design | **[Isha](https://github.com/KishaAguanta)**<br>Program Flow, Backend | **[Edward](https://github.com/EdwardPagadora)**<br>UI/UX Design |

## 🙏 Acknowledgement

We would like to thank our Object-Oriented Programming professor, Ma'am Fatima Marie Agdon, for her guidance and feedback throughout the development of Yearn. We are also grateful to our families and everyone who supported Team theClaires in bringing this project to life. 💜

## 💖 Thank You for Reading!

Thank you for checking out Yearn. We hope it helps crafters keep their materials organized, finish more projects, and price their work with confidence.

---

**DISCLAIMER**
This project is created for educational purposes under the Object-Oriented Programming (OOP 101) course at Batangas State University.
© 2026 Team theClaires. All rights reserved.

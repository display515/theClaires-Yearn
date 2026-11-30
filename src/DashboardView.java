import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

public class DashboardView {
    private final AppContext ctx;
    private StackPane rootStack;
    private VBox dashboardContent;

    public DashboardView(AppContext ctx) {
        this.ctx = ctx;
    }

    public Parent getView() {   
        rootStack = new StackPane();
        rootStack.getStyleClass().add("dash-bg");
        rootStack.setPadding(new Insets(16, 16, 22, 16));

        dashboardContent = new VBox(10);
        dashboardContent.getStyleClass().add("dash-shell");
        dashboardContent.setPrefWidth(1040);
        dashboardContent.setMaxWidth(1040);
        dashboardContent.setMaxHeight(Region.USE_PREF_SIZE);

        refreshDashboard();
        rootStack.getChildren().add(dashboardContent);
        return rootStack;
    }

    private void refreshDashboard() {
        dashboardContent.getChildren().clear();

        User user = ctx.getCurrentUser();
        int userId = user.getId();

        List<Material> materials = ctx.getInventoryDAO().getAllByUser(userId);
        List<Project> projects = new ArrayList<>();
        projects.addAll(ctx.getYarnProjectsDAO().getAllByUser(userId));
        projects.addAll(ctx.getBeadsProjectsDAO().getAllByUser(userId));

        // 1. TOP NAVIGATION BAR
        HBox topBar = buildTopNavBar(user);

        // 2. PIXEL ART BANNER
        StackPane bannerPane = buildBanner();

        // 3. THREE OVERVIEW COLUMNS
        HBox columns = new HBox(16);
        columns.setAlignment(Pos.TOP_CENTER);

        VBox matCol = buildMaterialColumn(materials);
        VBox craftCol = buildCraftsColumn(projects, materials);
        VBox projCol = buildProjectsColumn(projects);

        matCol.setMinWidth(0);
        craftCol.setMinWidth(0);
        projCol.setMinWidth(0);
        HBox.setHgrow(matCol, Priority.ALWAYS);
        HBox.setHgrow(craftCol, Priority.ALWAYS);
        HBox.setHgrow(projCol, Priority.ALWAYS);
        matCol.setPrefWidth(340);
        craftCol.setPrefWidth(360);
        projCol.setPrefWidth(340);

        columns.getChildren().addAll(matCol, craftCol, projCol);
        dashboardContent.getChildren().addAll(topBar, bannerPane, columns);
        ctx.resizeToContent();
    }

    private HBox buildTopNavBar(User user) {
        HBox bar = new HBox(12);
        bar.setAlignment(Pos.CENTER);

        Image logo = AppContext.loadImage("logo-yarn.png");
        if (logo != null) {
            ImageView iv = new ImageView(logo);
            iv.setFitHeight(80);
            iv.setPreserveRatio(true);
            bar.getChildren().add(iv);
        }

        Region leftSpacer = new Region();
        HBox.setHgrow(leftSpacer, Priority.ALWAYS);

        // Centered Navigation Group
        HBox navGroup = new HBox(16);
        navGroup.setAlignment(Pos.CENTER);

        Button homeNav = makeNavButton("Home", "icon-home.png");
        homeNav.setOnAction(e -> refreshDashboard());

        Button matNav = makeNavButton("Materials", "icon-materials.png");
        matNav.setOnAction(e -> openFolderModal("MATERIALS"));

        Button craftNav = makeNavButton("Crafts", "icon-crafts.png");
        craftNav.setOnAction(e -> openFolderModal("CRAFTS"));

        Button priceNav = makeNavButton("Pricing", "icon-pricing.png");
        priceNav.setOnAction(e -> openPricingModal());

        navGroup.getChildren().addAll(homeNav, matNav, craftNav, priceNav);

        Region rightSpacer = new Region();
        HBox.setHgrow(rightSpacer, Priority.ALWAYS);

        HBox profileArea = new HBox(12);
        profileArea.setAlignment(Pos.CENTER);

        HBox welcomePill = new HBox();
        welcomePill.getStyleClass().add("welcome-pill");
        welcomePill.setAlignment(Pos.CENTER);
        welcomePill.setMaxHeight(Region.USE_PREF_SIZE);
        welcomePill.setStyle("-fx-padding: 6px 18px; -fx-border-radius: 16px; -fx-background-radius: 16px;");

        Label welcomeLbl = new Label("Welcome! " + user.getUsername());
        welcomeLbl.getStyleClass().add("field-label");
        welcomePill.getChildren().add(welcomeLbl);

        // Circular Purple Avatar Frame (Click to Sign Out)
        StackPane avatarCircle = new StackPane();
        avatarCircle.setPrefSize(60, 60);
        avatarCircle.setMinSize(60, 60);
        avatarCircle.setMaxSize(60, 60);
        avatarCircle.setStyle("-fx-background-color: #C79AD3; -fx-background-radius: 999px; -fx-cursor: hand;");

        Image avatar = AppContext.loadImage("avatar.png");
        if (avatar != null) {
            ImageView av = new ImageView(avatar);
            av.setFitHeight(54);
            av.setPreserveRatio(true);
            avatarCircle.getChildren().add(av);
        }

        Circle avatarClip = new Circle(30, 30, 30);
        avatarCircle.setClip(avatarClip);

        // Clicking the profile avatar opens a Sign Out menu
        Tooltip.install(avatarCircle, new Tooltip("Click to sign out"));
        avatarCircle.setOnMouseClicked(e -> openSignOutModal());
         avatarCircle.setOnMouseEntered(e -> avatarCircle.setOpacity(0.8));
        avatarCircle.setOnMouseExited(e -> avatarCircle.setOpacity(1.0));

        profileArea.getChildren().addAll(welcomePill, avatarCircle);

        bar.getChildren().addAll(leftSpacer, navGroup, rightSpacer, profileArea);
        return bar;
    }

    private Button makeNavButton(String text, String iconFile) {
        Button btn = new Button(text);
        btn.getStyleClass().add("nav-btn");
        btn.setMinWidth(Region.USE_PREF_SIZE);
        btn.setContentDisplay(ContentDisplay.TOP);
        btn.setGraphicTextGap(3);

        Image img = AppContext.loadImage(iconFile);
        if (img != null) {
            ImageView iv = new ImageView(img);
            // Make icon-home.png much larger to compensate for its wide transparent margins
            iv.setFitHeight("icon-home.png".equals(iconFile) ? 44 : 22);
            iv.setPreserveRatio(true);

            // Fixed-height wrapper keeps all nav labels aligned on the same baseline
            StackPane iconSlot = new StackPane(iv);
            iconSlot.setPrefSize(44, 28);
            iconSlot.setMinSize(44, 28);
            iconSlot.setMaxSize(44, 28);
            btn.setGraphic(iconSlot);
        }
        return btn;
    }

    private StackPane buildBanner() {
        StackPane banner = new StackPane();
        banner.setMinWidth(0);
        banner.setMaxWidth(Double.MAX_VALUE);
        banner.setAlignment(Pos.CENTER);
        banner.setStyle("-fx-border-color: #9A6CA8; -fx-border-width: 2.5px; -fx-border-radius: 22px; -fx-background-radius: 22px; -fx-background-color: #F6D8EB;");

        Image bg = AppContext.loadImage("banner-bg.png");
        if (bg != null) {
            ImageView bgView = new ImageView(bg);
            bgView.fitWidthProperty().bind(banner.widthProperty());
            bgView.fitHeightProperty().bind(banner.heightProperty());
            bgView.setPreserveRatio(false);
            bgView.setManaged(false);
            banner.getChildren().add(bgView);
        }

        Image fg = AppContext.loadImage("banner.png");
        if (fg != null) {
            // Calculate exact aspect ratio of banner.png so the container hugs it snugly
            double aspectRatio = fg.getHeight() / fg.getWidth();
            banner.prefHeightProperty().bind(banner.widthProperty().multiply(aspectRatio));
            banner.minHeightProperty().bind(banner.prefHeightProperty());
            banner.maxHeightProperty().bind(banner.prefHeightProperty());

            ImageView fgView = new ImageView(fg);
            fgView.fitWidthProperty().bind(banner.widthProperty().subtract(6));
            fgView.setPreserveRatio(true);
            fgView.setManaged(false);
            fgView.setLayoutX(3);
            fgView.setLayoutY(2);
            banner.getChildren().add(fgView);
        }

        javafx.scene.shape.Rectangle clip = new javafx.scene.shape.Rectangle();
        clip.setArcWidth(40);
        clip.setArcHeight(40);
        clip.widthProperty().bind(banner.widthProperty());
        clip.heightProperty().bind(banner.heightProperty());
        banner.setClip(clip);

        return banner;
    }

    private VBox buildMaterialColumn(List<Material> materials) {
        VBox col = new VBox(10);
        col.getStyleClass().add("section-card");

        HBox header = makeSectionHeader("Material Overview", () -> openFolderModal("MATERIALS"));

        long yarnTypes = materials.stream().filter(m -> m instanceof Yarn).count();
        long beadTypes = materials.stream().filter(m -> m instanceof Bead).count();
        int totalYarn = materials.stream().filter(m -> m instanceof Yarn).mapToInt(Material::getGrams).sum();
        int totalBead = materials.stream().filter(m -> m instanceof Bead).mapToInt(Material::getGrams).sum();

        HBox summaryRow = new HBox(10);
        summaryRow.getChildren().addAll(
            makeMiniStatCard("Yarn", yarnTypes + " types\n" + totalYarn + "g remaining", "icon-yarn.png"),
            makeMiniStatCard("Bead", beadTypes + " types\n" + totalBead + "g remaining", "icon-bead.png")
        );

        Label sub = new Label("Current Materials");
        sub.getStyleClass().add("field-label");

        VBox list = new VBox(8);
        if (materials.isEmpty()) {
            list.getChildren().add(makeEmptyState("No Materials Added", "icon-yarn.png", "icon-bead.png"));
        } else {
            for (Material m : materials.stream().limit(3).collect(Collectors.toList())) {
                list.getChildren().add(makeMaterialRow(m));
            }
        }

        col.getChildren().addAll(header, summaryRow, sub, list);
        return col;
    }

    private VBox buildCraftsColumn(List<Project> projects, List<Material> materials) {
        VBox col = new VBox(12);
        col.getStyleClass().add("section-card");

        HBox header = makeSectionHeader("Available Crafts to Create", () -> openFolderModal("CRAFTS"));

        if (projects.isEmpty()) {
            col.getChildren().addAll(header, makeEmptyState("No Crafts Available", "empty-crafts.png"));
            return col;
        }

        HBox cardsRow = new HBox(10);
        cardsRow.setAlignment(Pos.CENTER);
        for (Project p : projects.stream().limit(2).collect(Collectors.toList())) {
            cardsRow.getChildren().add(makeCraftCard(p, materials));
        }

        col.getChildren().addAll(header, cardsRow);
        return col;
    }

    private VBox buildProjectsColumn(List<Project> projects) {
        VBox col = new VBox(12);
        col.getStyleClass().add("section-card");

        HBox header = makeSectionHeader("Projects", () -> openFolderModal("PROJECTS"));

        if (projects.isEmpty()) {
            col.getChildren().addAll(header, makeEmptyState("No Ongoing Project", "empty-projects.png"));
            return col;
        }

        VBox list = new VBox(8);
        for (Project p : projects.stream().limit(3).collect(Collectors.toList())) {
            list.getChildren().add(makeProjectRow(p));
        }

        col.getChildren().addAll(header, list);
        return col;
    }

    private HBox makeSectionHeader(String title, Runnable onViewAll) {
        HBox row = new HBox(8);
        row.setAlignment(Pos.CENTER_LEFT);
        Label lbl = new Label(title);
        lbl.getStyleClass().add("section-title");
        lbl.setStyle("-fx-font-size: 15px;");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Button btn = new Button("View All");
        btn.getStyleClass().add("view-all-btn");
        btn.setMinWidth(Region.USE_PREF_SIZE);
        btn.setOnAction(e -> onViewAll.run());
        row.getChildren().addAll(lbl, spacer, btn);
        return row;
    }

    private VBox makeMiniStatCard(String name, String value, String iconFile) {
        VBox card = new VBox(5);
        card.getStyleClass().add("item-card");
        card.setAlignment(Pos.CENTER);
        HBox.setHgrow(card, Priority.ALWAYS);
        card.setPrefWidth(140);

        Image img = AppContext.loadImage(iconFile);
        if (img != null) {
            ImageView iv = new ImageView(img);
            iv.setFitHeight(44);
            iv.setPreserveRatio(true);
            card.getChildren().add(iv);
        }

        Label t = new Label(name);
        t.getStyleClass().add("card-title");
        t.setAlignment(Pos.CENTER);
        t.setStyle("-fx-text-alignment: center;");

        Label s = new Label(value);
        s.getStyleClass().add("card-sub");
        s.setAlignment(Pos.CENTER);
        s.setStyle("-fx-text-alignment: center;");

        card.getChildren().addAll(t, s);
        return card;
    }


    private HBox makeMaterialRow(Material m) {
        HBox row = new HBox(10);
        row.getStyleClass().add("item-card");
        row.setStyle("-fx-alignment: center-left; -fx-padding: 7px 14px; -fx-border-radius: 14px; -fx-background-radius: 14px;");

        String iconFile = (m instanceof Bead) ? "icon-bead.png" : "icon-yarn.png";
        Image img = AppContext.loadImage(iconFile);
        if (img != null) {
            ImageView iv = new ImageView(img);
            iv.setFitHeight(24);
            iv.setPreserveRatio(true);
            row.getChildren().add(iv);
        }

        Label title = new Label(m.getName() + " (" + m.getColor() + ")");
        title.getStyleClass().add("card-title");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label gramsLbl = new Label(m.getGrams() + "g");
        gramsLbl.getStyleClass().add("card-sub");

        row.getChildren().addAll(title, spacer, gramsLbl);
        return row;
    }
    
    private String formatStatus(ProjectStatus status) {
        if (status == null) return "Pending";
        switch (status) {
            case DONE:
                return "Done";
            case CURRENTLY_WORKING_ON:
                return "Currently Working On";
            default:
                return "Pending";
        }
    }    

    private VBox makeCraftCard(Project p, List<Material> materials) {
        VBox card = new VBox(6);
        card.getStyleClass().add("item-card");
        card.setPrefWidth(155);

        StackPane iconCircle = new StackPane();
        Circle bg = new Circle(28, Color.web("#EAD2F0"));
        iconCircle.getChildren().add(bg);

        Image img = AssetHelper.getCraftImage(p.getName());
        if (img != null) {
            ImageView iv = new ImageView(img);
            iv.setFitHeight(40);
            iv.setPreserveRatio(true);
            iconCircle.getChildren().add(iv);
        }

        Label title = new Label(p.getName());
        title.getStyleClass().add("card-title");
        title.setWrapText(true);

        int reqGrams = p.getRequirements().stream().mapToInt(MaterialRequirement::getGrams).sum();
        Label reqLbl = new Label("Uses " + reqGrams + "g");
        reqLbl.getStyleClass().add("card-sub");

        boolean canMake = ctx.getCraftLogic().canMake(p, materials);
        Label badge = new Label(canMake ? "You can make this" : "Not Enough");
        badge.getStyleClass().add(canMake ? "badge-green" : "badge-red");

        card.getChildren().addAll(iconCircle, title, reqLbl, badge);
        return card;
    }

    private VBox makeProjectRow(Project p) {
        VBox card = new VBox(4);
        card.getStyleClass().add("item-card");
        card.setAlignment(Pos.CENTER_LEFT);

        HBox top = new HBox();
        top.setAlignment(Pos.CENTER_LEFT);
        Label title = new Label(p.getName());
        title.getStyleClass().add("card-title");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label statusBadge = new Label(formatStatus(p.getStatus()));
        if (p.getStatus() == ProjectStatus.DONE) {
            statusBadge.getStyleClass().add("badge-green");
        } else if (p.getStatus() == ProjectStatus.CURRENTLY_WORKING_ON) {
            statusBadge.getStyleClass().add("badge-yellow");
        } else {
            statusBadge.getStyleClass().add("badge-red");
        }

        top.getChildren().addAll(title, spacer, statusBadge);
        Label sub = new Label(p.getRequirements().size() + " material requirement(s)");
        sub.getStyleClass().add("card-sub");

        card.getChildren().addAll(top, sub);
        return card;
    }

    private VBox makeEmptyState(String message, String... icons) {
        VBox box = new VBox(8);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(24, 10, 24, 10));

        HBox iconRow = new HBox(8);
        iconRow.setAlignment(Pos.CENTER);
        for (String icon : icons) {
            Image img = AppContext.loadImage(icon);
            if (img != null) {
                ImageView iv = new ImageView(img);
                iv.setFitHeight(icons.length == 1 ? 96 : 52);
                iv.setPreserveRatio(true);
                iconRow.getChildren().add(iv);
            }
        }
        Label lbl = new Label(message);
        lbl.getStyleClass().add("card-sub");
        box.getChildren().addAll(iconRow, lbl);
        return box;
    }

    private void openFolderModal(String activeTab) {
        StackPane backdrop = new StackPane();
        backdrop.getStyleClass().add("modal-backdrop");
        backdrop.setOnMouseClicked(e -> {
            if (e.getTarget() == backdrop) {
                rootStack.getChildren().remove(backdrop);
                refreshDashboard();
            }
        });

        HBox folderContainer = new HBox(0);
        folderContainer.setAlignment(Pos.CENTER);
        folderContainer.setMaxWidth(920);
        folderContainer.setMaxHeight(560);

        // Left folder spine tabs (Yarn = Materials, Lightbulb = Crafts, Book = Projects)
        VBox spine = new VBox(12);
        spine.setPadding(new Insets(42, 0, 0, 0));
        spine.setAlignment(Pos.TOP_RIGHT);
        spine.getChildren().addAll(
            makeSpineButton("icon-gift.png", "MATERIALS".equals(activeTab), () -> {
                rootStack.getChildren().remove(backdrop);
                openFolderModal("MATERIALS");
            }),
            makeSpineButton("icon-lightbulb.png", "CRAFTS".equals(activeTab), () -> {
                rootStack.getChildren().remove(backdrop);
                openFolderModal("CRAFTS");
            }),
            makeSpineButton("icon-book.png", "PROJECTS".equals(activeTab), () -> {
                rootStack.getChildren().remove(backdrop);
                openFolderModal("PROJECTS");
            })
        );

        VBox window = new VBox(16);
        window.getStyleClass().add("folder-window");
        window.setPrefWidth(840);
        window.setPrefHeight(540);

        // Header + Search Bar + Circular Close X
        HBox header = new HBox(12);
        header.setAlignment(Pos.CENTER_LEFT);
        String headingText = activeTab.equals("MATERIALS") ? "Materials"
                           : activeTab.equals("CRAFTS") ? "Crafts" : "Projects";
        Label title = new Label(headingText);
        title.getStyleClass().add("page-title");

        TextField searchField = new TextField();
        searchField.setPromptText("Search " + headingText.toLowerCase() + "...");
        searchField.getStyleClass().add("yearn-input");
        searchField.setPrefWidth(250);
        searchField.setStyle("-fx-padding: 6px 14px; -fx-border-radius: 16px; -fx-background-radius: 16px;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button closeBtn = new Button("X");
        closeBtn.getStyleClass().add("view-all-btn");
        closeBtn.setPrefSize(32, 32);
        closeBtn.setMinSize(32, 32);
        closeBtn.setMaxSize(32, 32);
        closeBtn.setStyle("-fx-border-radius: 999px; -fx-background-radius: 999px; -fx-padding: 0;");
        closeBtn.setOnAction(e -> {
            rootStack.getChildren().remove(backdrop);
            refreshDashboard();
        });

        header.getChildren().addAll(title, spacer, searchField, closeBtn);

        FlowPane grid = new FlowPane(16, 16);
        grid.setPadding(new Insets(8));

        ScrollPane scroll = new ScrollPane(grid);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("clean-scroll");
        VBox.setVgrow(scroll, Priority.ALWAYS);

        final Runnable[] populateGrid = new Runnable[1];
        populateGrid[0] = () -> {
            grid.getChildren().clear();
            String query = searchField.getText().trim().toLowerCase();
            int userId = ctx.getCurrentUser().getId();
            List<Material> mats = ctx.getInventoryDAO().getAllByUser(userId);

            if ("MATERIALS".equals(activeTab)) {
                VBox addCard = new VBox(10);
                addCard.getStyleClass().add("item-card");
                addCard.setPrefSize(175, 175);
                addCard.setAlignment(Pos.CENTER);
                addCard.setStyle("-fx-cursor: hand;");
                Label plus = new Label("+");
                plus.setStyle("-fx-font-size: 38px; -fx-font-weight: bold; -fx-text-fill: #6B3E78;");
                Label addLbl = new Label("Add Material");
                addLbl.getStyleClass().add("card-title");
                addCard.getChildren().addAll(plus, addLbl);
                addCard.setOnMouseClicked(e -> {
                    rootStack.getChildren().remove(backdrop);
                    openAddMaterialModal();
                });
                grid.getChildren().add(addCard);

                for (Material m : mats) {
                    if (!query.isEmpty() && !m.getName().toLowerCase().contains(query) && !m.getColor().toLowerCase().contains(query)) {
                        continue;
                    }
                    VBox card = new VBox(8);
                    card.getStyleClass().add("item-card");
                    card.setPrefSize(175, 175);
                    card.setAlignment(Pos.CENTER);

                    Image img = AppContext.loadImage(m instanceof Bead ? "icon-bead.png" : "icon-yarn.png");
                    if (img != null) {
                        ImageView iv = new ImageView(img);
                        iv.setFitHeight(48);
                        iv.setPreserveRatio(true);
                        card.getChildren().add(iv);
                    }
                    Label nameLbl = new Label(m.getName() + "\n(" + m.getColor() + ")");
                    nameLbl.getStyleClass().add("card-title");
                    nameLbl.setWrapText(true);
                    nameLbl.setStyle("-fx-text-alignment: center;");
                    nameLbl.setAlignment(Pos.CENTER);

                    Label gramLbl = new Label(m.getGrams() + "g remaining");
                    gramLbl.getStyleClass().add("card-sub");
                    card.getChildren().addAll(nameLbl, gramLbl);

                    // Click Material card to Edit or Delete
                    card.setStyle("-fx-cursor: hand;");
                    card.setOnMouseClicked(e -> {
                        rootStack.getChildren().remove(backdrop);
                        openEditMaterialModal(m);
                    });
                    Tooltip.install(card, new Tooltip("Click to edit or delete material"));

                    grid.getChildren().add(card);
                }
            } else {
                // "+ Add Craft / Add Project" card first
                VBox addCard = new VBox(10);
                addCard.getStyleClass().add("item-card");
                addCard.setPrefSize(175, 175);
                addCard.setAlignment(Pos.CENTER);
                addCard.setStyle("-fx-cursor: hand;");
                Label plus = new Label("+");
                plus.setStyle("-fx-font-size: 38px; -fx-font-weight: bold; -fx-text-fill: #6B3E78;");
                Label addLbl = new Label("CRAFTS".equals(activeTab) ? "Add Craft" : "Add Project");
                addLbl.getStyleClass().add("card-title");
                addCard.getChildren().addAll(plus, addLbl);
                addCard.setOnMouseClicked(e -> {
                    rootStack.getChildren().remove(backdrop);
                    openAddProjectModal(activeTab);
                });
                grid.getChildren().add(addCard);

                List<Project> yarnProjects = ctx.getYarnProjectsDAO().getAllByUser(userId);
                List<Project> beadProjects = ctx.getBeadsProjectsDAO().getAllByUser(userId);

                List<Project> allProjects = new ArrayList<>();
                allProjects.addAll(yarnProjects);
                allProjects.addAll(beadProjects);

                for (Project p : allProjects) {
                    if (!query.isEmpty() && !p.getName().toLowerCase().contains(query)) continue;
                    boolean isYarnProject = yarnProjects.contains(p);

                    if ("CRAFTS".equals(activeTab)) {
                        VBox card = makeCraftCard(p, mats);
                        card.setPrefSize(175, 185);
                        card.setStyle("-fx-cursor: hand;");
                        card.setOnMouseClicked(e -> {
                            rootStack.getChildren().remove(backdrop);
                            openEditProjectModal(p, isYarnProject, "CRAFTS");
                        });
                        Tooltip.install(card, new Tooltip("Click to edit or delete craft"));
                        grid.getChildren().add(card);
                    } else {
                        VBox card = new VBox(8);
                        card.getStyleClass().add("item-card");
                        card.setPrefSize(175, 175);
                        card.setAlignment(Pos.CENTER);
                        card.setStyle("-fx-cursor: hand;");

                        Image img = AssetHelper.getCraftImage(p.getName());
                        if (img != null) {
                            ImageView iv = new ImageView(img);
                            iv.setFitHeight(44);
                            iv.setPreserveRatio(true);
                            card.getChildren().add(iv);
                        }

                        Label t = new Label(p.getName());
                        t.getStyleClass().add("card-title");
                        t.setWrapText(true);
                        t.setStyle("-fx-text-alignment: center;");

                        Label s = new Label(p.getRequirements().size() + " material(s)");
                        s.getStyleClass().add("card-sub");

                        Label badge = new Label(formatStatus(p.getStatus()));
                        badge.getStyleClass().add(
                            p.getStatus() == ProjectStatus.DONE ? "badge-green" :
                            p.getStatus() == ProjectStatus.CURRENTLY_WORKING_ON ? "badge-yellow" : "badge-red"
                        );

                        card.setOnMouseClicked(e -> {
                            rootStack.getChildren().remove(backdrop);
                            openEditProjectModal(p, isYarnProject, "PROJECTS");
                        });
                        Tooltip.install(card, new Tooltip("Click to edit status or delete project"));

                        card.getChildren().addAll(t, s, badge);
                        grid.getChildren().add(card);
                    }
                }
            }
        };

        searchField.textProperty().addListener((obs, o, n) -> populateGrid[0].run());
        populateGrid[0].run();

        window.getChildren().addAll(header, scroll);
        folderContainer.getChildren().addAll(spine, window);
        backdrop.getChildren().add(folderContainer);
        rootStack.getChildren().add(backdrop);
    }

    private Button makeSpineButton(String iconFile, boolean active, Runnable onClick) {
        Button btn = new Button();
        btn.getStyleClass().add(active ? "spine-tab-active" : "spine-tab");
        btn.setPrefSize(56, 56);
        btn.setMinSize(56, 56);
        btn.setMaxSize(56, 56);
        btn.setStyle("-fx-padding: 0;");

        Image img = AppContext.loadImage(iconFile);
        if (img != null) {
            ImageView iv = new ImageView(img);
            double size = "icon-book.png".equals(iconFile) ? 28
                        : "icon-lightbulb.png".equals(iconFile) ? 44
                        : 38;
            iv.setFitHeight(size);
            iv.setPreserveRatio(true);
            btn.setGraphic(iv);
        }
        btn.setOnAction(e -> onClick.run());
        return btn;
    }

    private void openAddMaterialModal() {
        StackPane backdrop = new StackPane();
        backdrop.getStyleClass().add("modal-backdrop");

        VBox box = new VBox(12);
        box.getStyleClass().add("folder-window");
        box.setMaxWidth(400);
        box.setMaxHeight(410);

        Label title = new Label("Add Material");
        title.getStyleClass().add("page-title");

        ComboBox<String> typeBox = new ComboBox<>();
        typeBox.getItems().addAll("Yarn", "Bead");
        typeBox.setValue("Yarn");
        typeBox.getStyleClass().add("yearn-input");

        TextField nameField = new TextField();
        nameField.setPromptText("Material name (e.g. chunky yarn, Beads)");
        nameField.getStyleClass().add("yearn-input");

        TextField colorField = new TextField();
        colorField.setPromptText("Color (e.g. purple, white)");
        colorField.getStyleClass().add("yearn-input");

        TextField gramsField = new TextField();
        gramsField.setPromptText("Amount in grams (e.g. 100)");
        gramsField.getStyleClass().add("yearn-input");

        TextField priceField = new TextField();
        priceField.setPromptText("Price per gram in PHP (e.g. 0.50)");
        priceField.getStyleClass().add("yearn-input");

        Label err = new Label();
        err.getStyleClass().add("error-label");

        HBox btns = new HBox(10);
        btns.setAlignment(Pos.CENTER_RIGHT);
        Button cancel = new Button("Cancel");
        cancel.getStyleClass().add("view-all-btn");
        cancel.setOnAction(e -> {
            rootStack.getChildren().remove(backdrop);
            openFolderModal("MATERIALS");
        });

        Button save = new Button("Save");
        save.getStyleClass().add("primary-btn");
        save.setOnAction(e -> {
            try {
                String name = nameField.getText().trim();
                String color = colorField.getText().trim();
                int grams = Integer.parseInt(gramsField.getText().trim());
                double price = Double.parseDouble(priceField.getText().trim());
                if (name.isEmpty() || color.isEmpty() || grams <= 0 || price < 0) {
                    err.setText("Please fill all fields with valid values.");
                    return;
                }
                Material m = "Bead".equals(typeBox.getValue())
                    ? new Bead(0, name, color, grams, price)
                    : new Yarn(0, name, color, grams, price);
                ctx.getInventoryDAO().insert(ctx.getCurrentUser().getId(), m);
                rootStack.getChildren().remove(backdrop);
                refreshDashboard();
                openFolderModal("MATERIALS");
            } catch (Exception ex) {
                err.setText("Please enter valid numbers for grams and price.");
            }
        });

        btns.getChildren().addAll(cancel, save);
        box.getChildren().addAll(title, typeBox, nameField, colorField, gramsField, priceField, err, btns);
        backdrop.getChildren().add(box);
        rootStack.getChildren().add(backdrop);
    }

    private void openAddProjectModal(String returnTab) {
        StackPane backdrop = new StackPane();
        backdrop.getStyleClass().add("modal-backdrop");

        VBox box = new VBox(10);
        box.getStyleClass().add("folder-window");
        box.setMaxWidth(450);
        box.setMaxHeight(520);

        Label title = new Label("CRAFTS".equals(returnTab) ? "Add New Craft" : "Add New Project");
        title.getStyleClass().add("page-title");

        ComboBox<String> craftTypeBox = new ComboBox<>();
        craftTypeBox.getItems().addAll("Crochet (Yarn Project)", "Beading (Beads Project)");
        craftTypeBox.setValue("Crochet (Yarn Project)");
        craftTypeBox.getStyleClass().add("yearn-input");

        TextField nameField = new TextField();
        nameField.setPromptText("Project / Craft name (e.g. Bunny Keychain)");
        nameField.getStyleClass().add("yearn-input");

        TextField descField = new TextField();
        descField.setPromptText("Short description (optional)");
        descField.getStyleClass().add("yearn-input");

        ComboBox<String> statusBox = new ComboBox<>();
        statusBox.getItems().addAll("Pending", "Currently Working On", "Done");
        statusBox.setValue("Pending");
        statusBox.getStyleClass().add("yearn-input");

        Label reqLbl = new Label("Material Requirements (one per line):");
        reqLbl.getStyleClass().add("field-label");
        Label reqHint = new Label("Format: Color, Grams  (e.g. green, 50)");
        reqHint.getStyleClass().add("hint-label");

        TextArea reqArea = new TextArea();
        reqArea.setPromptText("green, 50\ncream, 20");
        reqArea.setPrefRowCount(3);
        reqArea.getStyleClass().add("yearn-textarea");

        Label err = new Label();
        err.getStyleClass().add("error-label");
        err.setWrapText(true);

        HBox btns = new HBox(10);
        btns.setAlignment(Pos.CENTER_RIGHT);
        Button cancel = new Button("Cancel");
        cancel.getStyleClass().add("view-all-btn");
        cancel.setOnAction(e -> {
            rootStack.getChildren().remove(backdrop);
            openFolderModal(returnTab);
        });

        Button save = new Button("Save");
        save.getStyleClass().add("primary-btn");
        save.setOnAction(e -> {
            String name = nameField.getText().trim();
            String desc = descField.getText().trim();
            if (name.isEmpty()) {
                err.setText("Please enter a project or craft name.");
                return;
            }

            List<MaterialRequirement> reqs = new ArrayList<>();
            int totalGrams = 0;

            for (String line : reqArea.getText().split("\\R")) {
                if (line.isBlank()) continue;
                String[] parts = line.split(",");
                if (parts.length < 2) {
                    err.setText("Each requirement must be: Color, Grams (e.g. green, 50)");
                    return;
                }
                try {
                    String color = parts[0].trim();
                    int grams = Integer.parseInt(parts[1].trim().replaceAll("[^0-9]", ""));
                    if (color.isEmpty() || grams <= 0) {
                        err.setText("Please enter a valid color and grams > 0.");
                        return;
                    }
                    reqs.add(new MaterialRequirement(color, grams));
                    totalGrams += grams;
                } catch (Exception ex) {
                    err.setText("Grams must be a valid number.");
                    return;
                }
            }

            if (reqs.isEmpty()) {
                err.setText("Please enter at least one material requirement.");
                return;
            }

            ProjectStatus status =
                "Done".equals(statusBox.getValue()) ? ProjectStatus.DONE :
                "Currently Working On".equals(statusBox.getValue()) ? ProjectStatus.CURRENTLY_WORKING_ON :
                ProjectStatus.PENDING;

            int userId = ctx.getCurrentUser().getId();

            if (craftTypeBox.getValue().startsWith("Crochet")) {
                ctx.getYarnProjectsDAO().insert(name, desc, status, userId, reqs);
            } else {
                ctx.getBeadsProjectsDAO().insert(name, desc, totalGrams, status, userId);
            }

            rootStack.getChildren().remove(backdrop);
            refreshDashboard();
            openFolderModal(returnTab);
        });

        btns.getChildren().addAll(cancel, save);
        box.getChildren().addAll(title, craftTypeBox, nameField, descField, statusBox, reqLbl, reqHint, reqArea, err, btns);
        backdrop.getChildren().add(box);
        rootStack.getChildren().add(backdrop);
    }

    private void openEditMaterialModal(Material m) {
        StackPane backdrop = new StackPane();
        backdrop.getStyleClass().add("modal-backdrop");

        VBox box = new VBox(12);
        box.getStyleClass().add("folder-window");
        box.setMaxWidth(410);
        box.setMaxHeight(430);

        Label title = new Label("Edit Material");
        title.getStyleClass().add("page-title");

        TextField nameField = new TextField(m.getName());
        nameField.setPromptText("Material name");
        nameField.getStyleClass().add("yearn-input");

        TextField colorField = new TextField(m.getColor());
        colorField.setPromptText("Color");
        colorField.getStyleClass().add("yearn-input");

        TextField gramsField = new TextField(String.valueOf(m.getGrams()));
        gramsField.setPromptText("Remaining grams");
        gramsField.getStyleClass().add("yearn-input");

        TextField priceField = new TextField(String.valueOf(m.getPricePerGram()));
        priceField.setPromptText("Price per gram (PHP)");
        priceField.getStyleClass().add("yearn-input");

        Label err = new Label();
        err.getStyleClass().add("error-label");

        HBox btns = new HBox(10);
        btns.setAlignment(Pos.CENTER_RIGHT);

        Button deleteBtn = new Button("Delete");
        deleteBtn.setStyle("-fx-background-color: #FADADD; -fx-border-color: #C75469; -fx-border-width: 1.5px; -fx-border-radius: 12px; -fx-background-radius: 12px; -fx-text-fill: #8E293D; -fx-font-weight: bold; -fx-padding: 6px 14px; -fx-cursor: hand;");
        deleteBtn.setOnAction(e -> {
            ctx.getInventoryDAO().delete(m.getId());
            rootStack.getChildren().remove(backdrop);
            refreshDashboard();
            openFolderModal("MATERIALS");
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button cancel = new Button("Cancel");
        cancel.getStyleClass().add("view-all-btn");
        cancel.setOnAction(e -> {
            rootStack.getChildren().remove(backdrop);
            openFolderModal("MATERIALS");
        });

        Button save = new Button("Save");
        save.getStyleClass().add("primary-btn");
        save.setOnAction(e -> {
            try {
                String name = nameField.getText().trim();
                String color = colorField.getText().trim();
                int grams = Integer.parseInt(gramsField.getText().trim());
                double price = Double.parseDouble(priceField.getText().trim());
                if (name.isEmpty() || color.isEmpty() || grams < 0 || price < 0) {
                    err.setText("Please enter valid non-negative values.");
                    return;
                }
                Material updated = (m instanceof Bead)
                    ? new Bead(m.getId(), name, color, grams, price)
                    : new Yarn(m.getId(), name, color, grams, price);
                ctx.getInventoryDAO().update(updated);
                rootStack.getChildren().remove(backdrop);
                refreshDashboard();
                openFolderModal("MATERIALS");
            } catch (Exception ex) {
                err.setText("Grams and price must be valid numbers.");
            }
        });

        btns.getChildren().addAll(deleteBtn, spacer, cancel, save);
        box.getChildren().addAll(title, nameField, colorField, gramsField, priceField, err, btns);
        backdrop.getChildren().add(box);
        rootStack.getChildren().add(backdrop);
    }

    private void openEditProjectModal(Project p, boolean isYarnProject, String returnTab) {
        StackPane backdrop = new StackPane();
        backdrop.getStyleClass().add("modal-backdrop");

        VBox box = new VBox(12);
        box.getStyleClass().add("folder-window");
        box.setMaxWidth(420);
        box.setMaxHeight(340);

        Label title = new Label("CRAFTS".equals(returnTab) ? "Edit Craft" : "Edit Project");
        title.getStyleClass().add("page-title");

        Label nameLbl = new Label("Project: " + p.getName());
        nameLbl.getStyleClass().add("field-label");

        ComboBox<String> statusBox = new ComboBox<>();
        statusBox.getItems().addAll("Pending", "Currently Working On", "Done");
        statusBox.setValue(formatStatus(p.getStatus()));
        statusBox.getStyleClass().add("yearn-input");

        Label reqSummary = new Label("Materials required: " + p.getRequirements().size() + " item(s)");
        reqSummary.getStyleClass().add("card-sub");

        HBox btns = new HBox(10);
        btns.setAlignment(Pos.CENTER_RIGHT);

        Button deleteBtn = new Button("Delete");
        deleteBtn.setStyle("-fx-background-color: #FADADD; -fx-border-color: #C75469; -fx-border-width: 1.5px; -fx-border-radius: 12px; -fx-background-radius: 12px; -fx-text-fill: #8E293D; -fx-font-weight: bold; -fx-padding: 6px 14px; -fx-cursor: hand;");
        deleteBtn.setOnAction(e -> {
            if (isYarnProject) {
                ctx.getYarnProjectsDAO().delete(p.getId());
            } else {
                ctx.getBeadsProjectsDAO().delete(p.getId());
            }
            rootStack.getChildren().remove(backdrop);
            refreshDashboard();
            openFolderModal(returnTab);
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button cancel = new Button("Cancel");
        cancel.getStyleClass().add("view-all-btn");
        cancel.setOnAction(e -> {
            rootStack.getChildren().remove(backdrop);
            openFolderModal(returnTab);
        });

        Button save = new Button("Update");
        save.getStyleClass().add("primary-btn");
        save.setOnAction(e -> {
            ProjectStatus next =
                "Done".equals(statusBox.getValue()) ? ProjectStatus.DONE :
                "Currently Working On".equals(statusBox.getValue()) ? ProjectStatus.CURRENTLY_WORKING_ON :
                ProjectStatus.PENDING;

            if (isYarnProject) {
                ctx.getYarnProjectsDAO().updateStatus(p.getId(), next);
            } else {
                ctx.getBeadsProjectsDAO().updateStatus(p.getId(), next);
            }
            rootStack.getChildren().remove(backdrop);
            refreshDashboard();
            openFolderModal(returnTab);
        });

        btns.getChildren().addAll(deleteBtn, spacer, cancel, save);
        box.getChildren().addAll(title, nameLbl, statusBox, reqSummary, btns);
        backdrop.getChildren().add(box);
        rootStack.getChildren().add(backdrop);
    }

     private void openSignOutModal() {
        StackPane backdrop = new StackPane();
        backdrop.getStyleClass().add("modal-backdrop");
        backdrop.setOnMouseClicked(e -> {
            if (e.getTarget() == backdrop) rootStack.getChildren().remove(backdrop);
        });

        VBox box = new VBox(14);
        box.getStyleClass().add("folder-window");
        box.setMaxWidth(380);
        box.setMaxHeight(Region.USE_PREF_SIZE);

        Label title = new Label("Sign out?");
        title.getStyleClass().add("page-title");

        Label message = new Label("You're signed in as " + ctx.getCurrentUser().getUsername()
                + ".\nYour materials and projects stay saved.");
        message.getStyleClass().add("card-sub");
        message.setWrapText(true);

        HBox btns = new HBox(10);
        btns.setAlignment(Pos.CENTER_RIGHT);

        Button cancel = new Button("Stay");
        cancel.getStyleClass().add("dialog-cancel-btn");
        cancel.setMinWidth(150);
        cancel.setPrefWidth(150);
        cancel.setCancelButton(true);
        cancel.setOnAction(e -> rootStack.getChildren().remove(backdrop));

        Button confirm = new Button("Sign Out");
        confirm.getStyleClass().add("danger-btn");
        confirm.setMinWidth(150);
        confirm.setPrefWidth(150);
        confirm.setDefaultButton(true);
        confirm.setOnAction(e -> {
            ctx.setCurrentUser(null);
            ctx.showSignIn();
        });

        btns.getChildren().addAll(cancel, confirm);
        box.getChildren().addAll(title, message, btns);
        backdrop.getChildren().add(box);
        rootStack.getChildren().add(backdrop);
    }

    // =========================================================================
    // PRICING CALCULATOR MODAL (CONNECTED TO Pricing.java)
    // =========================================================================
    private void openPricingModal() {
        StackPane backdrop = new StackPane();
        backdrop.getStyleClass().add("modal-backdrop");
        backdrop.setOnMouseClicked(e -> {
            if (e.getTarget() == backdrop) rootStack.getChildren().remove(backdrop);
        });

        VBox box = new VBox(12);
        box.getStyleClass().add("folder-window");
        box.setMaxWidth(460);
        box.setMaxHeight(450);

        HBox header = new HBox();
        Label title = new Label("Craft Pricing Calculator");
        title.getStyleClass().add("page-title");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Button close = new Button("X");
        close.getStyleClass().add("view-all-btn");
        close.setOnAction(e -> rootStack.getChildren().remove(backdrop));
        header.getChildren().addAll(title, spacer, close);

        int userId = ctx.getCurrentUser().getId();
        List<Material> mats = ctx.getInventoryDAO().getAllByUser(userId);
        List<Project> allProjects = new ArrayList<>();
        allProjects.addAll(ctx.getYarnProjectsDAO().getAllByUser(userId));
        allProjects.addAll(ctx.getBeadsProjectsDAO().getAllByUser(userId));

        ComboBox<String> projectPicker = new ComboBox<>();
        for (Project p : allProjects) {
            projectPicker.getItems().add(p.getName());
        }
        if (!allProjects.isEmpty()) projectPicker.getSelectionModel().selectFirst();
        projectPicker.getStyleClass().add("yearn-input");

        TextField rateField = new TextField("100");
        rateField.setPromptText("Hourly labor rate (PHP)");
        rateField.getStyleClass().add("yearn-input");

        TextField markupField = new TextField("1.5");
        markupField.setPromptText("Markup multiplier (e.g. 1.5)");
        markupField.getStyleClass().add("yearn-input");

        Label resultLbl = new Label("Select a project and click Calculate.");
        resultLbl.getStyleClass().add("card-title");
        resultLbl.setWrapText(true);

        Button calcBtn = new Button("Calculate Price");
        calcBtn.getStyleClass().add("primary-btn");
        calcBtn.setOnAction(e -> {
            int idx = projectPicker.getSelectionModel().getSelectedIndex();
            if (idx < 0) {
                resultLbl.setText("No projects found to price.");
                return;
            }
            try {
                Project selected = allProjects.get(idx);
                double matCost = ctx.getPricingLogic().calculateMaterialCost(selected, mats);
                double hours = ctx.getPricingLogic().estimateHours(selected);
                double labor = ctx.getPricingLogic().calculateLaborCost(selected);
                double finalPrice = ctx.getPricingLogic().calculatePrice(selected, mats);

                resultLbl.setText(String.format(
                    "Material Cost: PHP %.2f\nEst. Hours: %.1f hrs | Labor: PHP %.2f\nSuggested Selling Price: PHP %.2f",
                    matCost, hours, labor, finalPrice
                ));
            } catch (Exception ex) {
                resultLbl.setText("Unable to calculate price for this project.");
            }
        });

        box.getChildren().addAll(
            header,
            new Label("Choose Project:"), projectPicker,
            calcBtn, resultLbl
        );
        backdrop.getChildren().add(box);
        rootStack.getChildren().add(backdrop);
    }
}
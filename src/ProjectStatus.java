public enum ProjectStatus {
    CURRENTLY_WORKING_ON("Currently Working On"),
    PENDING("Pending"),
    DONE("Done");

    private final String label;

    ProjectStatus(String label) { this.label = label;}

    public static ProjectStatus fromDb(String value) {
        if (value == null) return PENDING;
        try {
            return ProjectStatus.valueOf(value);
        } catch (IllegalArgumentException e) {
            return PENDING;
        }
    }

    @Override
    public String toString() { return label; }
}
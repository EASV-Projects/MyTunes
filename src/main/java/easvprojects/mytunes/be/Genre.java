package easvprojects.mytunes.be;

/**
 * Represents a genre and stores its id and name.
 */
public class Genre {
    private final String name;
    private int id;

    /**
     * Creates a genre without an id, e.g. before it is saved to the database.
     *
     * @param name the genre name
     */
    public Genre(String name) {
        this.name = name;
    }

    /**
     * Creates a genre with all its information.
     *
     * @param id   the genre id
     * @param name the genre name
     */
    public Genre(int id, String name) {
        this.id = id;
        this.name = name;
    }

    /**
     * Returns the genre's ID.
     */
    public int getId() {
        return id;
    }

    /**
     * Returns the genre's name.
     */
    public String getName() {
        return name;
    }

}

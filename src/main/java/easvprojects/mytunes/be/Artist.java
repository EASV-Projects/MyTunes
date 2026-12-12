package easvprojects.mytunes.be;

/**
 * Represents an artist and stores its id and name.
 */
public class Artist {
    private int id;
    private String name;

    /**
     * Creates an artist without an id, e.g. before it is saved to the database.
     *
     * @param name the artist name
     */
    public Artist(String name) {

        this.name = name;
    }

    /**
     * Creates an artist with all its information.
     *
     * @param id   the artist id
     * @param name the artist name
     */
    public Artist(int id, String name) {
        this.id = id;
        this.name = name;
    }

    /**
     * Returns the artist's ID.
     */
    public int getId() {
        return id;
    }

    /**
     * Returns the artist's name.
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the artist's name.
     *
     * @param name the new artist name
     */
    public void setName(String name) {
        this.name = name;
    }


}

package easvprojects.mytunes.be;

/**
 * The parts of a song that the search can be limited to.
 */
public enum SongFilter {
    /** Search in song titles. */
    TITLE,
    /** Search in artist names. */
    ARTIST,
    /** Search in genre names. */
    GENRE,
    /** Search in album names. */
    ALBUM
}

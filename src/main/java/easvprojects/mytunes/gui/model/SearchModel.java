package easvprojects.mytunes.gui.model;

import easvprojects.mytunes.be.*;
import easvprojects.mytunes.bll.AlbumManager;
import easvprojects.mytunes.bll.ArtistManager;
import easvprojects.mytunes.bll.PlaylistManager;
import easvprojects.mytunes.bll.SongManager;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * GUI model behind the search popup: searches songs, artists, albums and
 * playlists at once, using the BLL managers' own search methods.
 */
public class SearchModel {

    private static final SongFilter[] SONG_FIELDS = {SongFilter.TITLE, SongFilter.ARTIST, SongFilter.ALBUM};
    private static final int MAX_RECENT = 5;
    private final SongManager songManager;
    private final ArtistManager artistManager;
    private final AlbumManager albumManager;
    private final PlaylistManager playlistManager;
    private final List<String> recentSearches = new ArrayList<>();

    /**
     * Creates the model with the managers it searches through.
     *
     * @param songManager     the manager for songs
     * @param artistManager   the manager for artists
     * @param albumManager    the manager for albums
     * @param playlistManager the manager for playlists
     */
    public SearchModel(SongManager songManager, ArtistManager artistManager,
                       AlbumManager albumManager, PlaylistManager playlistManager) {
        this.songManager = songManager;
        this.artistManager = artistManager;
        this.albumManager = albumManager;
        this.playlistManager = playlistManager;
    }

    /**
     * Searches for {@code query} in the given category.
     * A blank query returns no results.
     *
     * @param query    the text to search for
     * @param category the kinds of results to include
     * @return the matching songs, artists, albums and playlists
     * @throws Exception if a search failed
     */
    public Results search(String query, Category category) throws Exception {
        if (query == null || query.isBlank()) {
            return Results.empty();
        }
        String text = query.trim();
        boolean all = category == Category.ALL;

        List<Song> songs = all || category == Category.SONGS ? searchSongs(text) : List.of();
        List<Artist> artists = all || category == Category.ARTISTS ? artistManager.searchArtists(text) : List.of();
        List<Album> albums = all || category == Category.ALBUMS ? albumManager.searchAlbum(text) : List.of();
        List<Playlist> playlists = all || category == Category.PLAYLISTS ? playlistManager.searchPlaylists(text) : List.of();
        return new Results(songs, artists, albums, playlists);
    }

    /**
     * Remembers a query the user found something with.
     *
     * @param query the text the user searched for
     */
    public void rememberSearch(String query) {
        if (query == null || query.isBlank()) {
            return;
        }
        String text = query.trim();
        recentSearches.removeIf(previous -> previous.equalsIgnoreCase(text));
        recentSearches.addFirst(text);
        if (recentSearches.size() > MAX_RECENT) {
            recentSearches.removeLast();
        }
    }

    /**
     * Returns the remembered searches, most recent first.
     */
    public List<String> getRecentSearches() {
        return List.copyOf(recentSearches);
    }

    /**
     * Songs whose title, artist or album matches, each song once, title matches first.
     */
    private List<Song> searchSongs(String text) throws Exception {
        Map<Integer, Song> byId = new LinkedHashMap<>();
        for (SongFilter field : SONG_FIELDS) {
            for (Song song : songManager.searchSongs(text, field)) {
                byId.putIfAbsent(song.getId(), song);
            }
        }
        return new ArrayList<>(byId.values());
    }

    /**
     * The kinds of results the search can be limited to.
     */
    public enum Category {ALL, SONGS, ARTISTS, ALBUMS, PLAYLISTS}

    /**
     * The matching songs, artists, albums and playlists of one search.
     *
     * @param songs     the matching songs
     * @param artists   the matching artists
     * @param albums    the matching albums
     * @param playlists the matching playlists
     */
    public record Results(List<Song> songs, List<Artist> artists, List<Album> albums, List<Playlist> playlists) {

        /**
         * Returns a result without anything in it.
         */
        public static Results empty() {
            return new Results(List.of(), List.of(), List.of(), List.of());
        }

        /**
         * True when nothing matched.
         */
        public boolean isEmpty() {
            return songs.isEmpty() && artists.isEmpty() && albums.isEmpty() && playlists.isEmpty();
        }
    }
}

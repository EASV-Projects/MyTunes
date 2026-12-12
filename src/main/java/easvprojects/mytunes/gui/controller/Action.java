package easvprojects.mytunes.gui.controller;

/**
 * Something to run that may throw, e.g. a call to a model.
 */
@FunctionalInterface
interface Action {
    /**
     * Runs the action.
     *
     * @throws Exception if the action fails
     */
    void run() throws Exception;
}
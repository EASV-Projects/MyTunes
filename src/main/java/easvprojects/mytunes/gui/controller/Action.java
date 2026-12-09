package easvprojects.mytunes.gui.controller;

/**
 * Something to run that may throw, e.g. a call to a model.
 */
@FunctionalInterface
interface Action {
    void run() throws Exception;
}
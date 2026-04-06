package ua.in.beroal.academy.prog.pro.jpabank;

/**
 * The user terminates this program.
 */
public class UiExit extends Exception {

    public UiExit() {
    }

    public UiExit(String message) {
        super(message);
    }

    public UiExit(String message, Throwable cause) {
        super(message, cause);
    }

    public UiExit(Throwable cause) {
        super(cause);
    }
}

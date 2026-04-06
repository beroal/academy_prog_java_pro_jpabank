package ua.in.beroal.academy.prog.pro.jpabank;

/**
 * The user cancels an operation.
 */
public class UiCancel extends Exception {

    public UiCancel() {
    }

    public UiCancel(String message) {
        super(message);
    }

    public UiCancel(String message, Throwable cause) {
        super(message, cause);
    }

    public UiCancel(Throwable cause) {
        super(cause);
    }
}

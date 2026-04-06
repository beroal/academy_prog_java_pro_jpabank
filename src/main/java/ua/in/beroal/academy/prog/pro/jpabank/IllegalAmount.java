package ua.in.beroal.academy.prog.pro.jpabank;

public class IllegalAmount extends RuntimeException {

    public IllegalAmount() {
    }

    public IllegalAmount(String message) {
        super(message);
    }

    public IllegalAmount(String message, Throwable cause) {
        super(message, cause);
    }

    public IllegalAmount(Throwable cause) {
        super(cause);
    }
}

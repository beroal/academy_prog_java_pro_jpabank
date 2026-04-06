package ua.in.beroal.academy.prog.pro.jpabank;

import java.util.function.Function;

public final class Box<T> {

    private final T value;

    private Box(T value) {
        this.value = value;
    }

    public static <T> Box<T> of(T value) {
        return new Box(value);
    }

    public T get() {
        return value;
    }

    public <S> Box<S> map(Function<T, S> f) {
        return Box.of(f.apply(get()));
    }
}

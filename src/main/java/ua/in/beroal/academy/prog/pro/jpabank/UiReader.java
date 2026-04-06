package ua.in.beroal.academy.prog.pro.jpabank;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.Optional;

/**
 * Reads text entered by the user.
 */
public class UiReader implements AutoCloseable {

    public static final String CANCEL = "`";

    public static boolean isCancel(String a) {
        return a.equals(CANCEL);
    }

    private final BufferedReader reader;

    public UiReader(InputStream in) {
        this.reader = new BufferedReader(new InputStreamReader(in));
    }

    @Override
    public void close() throws IOException {
        reader.close();
    }

    public String readExit() throws IOException, UiExit {
        String a = reader.readLine();
        if (a == null) {
            throw new UiExit();
        }
        return a;
    }

    public Optional<String> read() throws IOException, UiExit {
        String a = readExit();
        if (isCancel(a)) {
            return Optional.empty();
        }
        return Optional.of(a);
    }

    public Optional<Box<String>> readNullable() throws IOException, UiExit {
        return read().map(a -> Box.of(a.isEmpty() ? null : a));
    }

    public Optional<String> readNonempty() throws IOException, UiExit {
        Optional<Box<String>> aO = readNullable();
        if (aO.isPresent()) {
            String a = aO.get().get();
            return a == null ? Optional.empty() : Optional.of(a);
        }
        return Optional.empty();
    }

    public static <T> T cancelIfEmpty(Optional<T> a) throws UiCancel {
        if (a.isEmpty()) {
            throw new UiCancel();
        }
        return a.get();
    }

    public String readNonemptyThrow() throws IOException, UiExit, UiCancel {
        return cancelIfEmpty(readNonempty());
    }

    public String readThrow() throws IOException, UiExit, UiCancel {
        return cancelIfEmpty(read());
    }

    public String readNullableThrow() throws IOException, UiExit, UiCancel {
        return cancelIfEmpty(readNullable()).get();
    }
}

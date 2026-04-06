package ua.in.beroal.academy.prog.pro.jpabank;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import java.io.IOException;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Function;
import ua.in.beroal.academy.prog.pro.jpabank.model.Account;
import ua.in.beroal.academy.prog.pro.jpabank.model.CeRate;
import ua.in.beroal.academy.prog.pro.jpabank.model.CeTransaction;
import ua.in.beroal.academy.prog.pro.jpabank.model.Client;
import ua.in.beroal.academy.prog.pro.jpabank.model.Currency;
import ua.in.beroal.academy.prog.pro.jpabank.model.DepositTransaction;
import ua.in.beroal.academy.prog.pro.jpabank.model.TransferTransaction;
import ua.in.beroal.academy.prog.pro.jpabank.model.UiModel;

/* TODO: total in UAH balance */
public class Ui implements AutoCloseable {

    public static final int SEARCH_RESULT_N = 3;

    private static final ContainingIgnoreCaseCond COND = new ContainingIgnoreCaseCond("needle");

    private final EntityManager em;
    private final UiReader uiReader;
    private final Currency clientTotalCurrency;

    public Ui(EntityManager em, Currency uah) {
        this.em = em;
        uiReader = new UiReader(System.in);
        this.clientTotalCurrency = uah;
    }

    @Override
    public void close() throws Exception {
        uiReader.close();
    }

    private static void warnInvalid(String name) {
        System.out.format("Invalid %s.", name);
        System.out.println();
    }

    private static void warnInvalidWithReason(String name, String reason) {
        System.out.format("Invalid %s: %s.", name, reason);
        System.out.println();
    }

    private void printIndexedList(Iterator<String> iter) {
        int i = 0;
        while (iter.hasNext()) {
            System.out.format("%d. %s", i, iter.next());
            System.out.println();
            i++;
        }
    }

    private long askForLong(String name, Function<String, Long> parse) throws IOException, UiExit, UiCancel {
        for (;;) {
            System.out.format("%s (empty to cancel): ", name);
            String s = uiReader.readNonemptyThrow();
            try {
                return parse.apply(s);
            } catch (RuntimeException ex) {
                warnInvalidWithReason(
                        name,
                        String.format("%s: %s", ex.getClass().getName(), ex.getMessage())
                );
            }
        }
    }

    private <Record extends UiModel> Record findRecordByText(
            String itemType,
            Class<Record> recordClass,
            BiFunction<String, Integer, List<Record>> backend
    ) throws IOException, UiExit, UiCancel {
        for (;;) {
            System.out.print("Text to search for (empty to cancel): ");
            String needle = uiReader.readNonemptyThrow();
            List<Record> items = backend.apply(needle, SEARCH_RESULT_N + 1);

            int displayedItemN = Math.min(items.size(), SEARCH_RESULT_N);
            printIndexedList(items.subList(0, displayedItemN).stream().map(UiModel::toUiString).iterator());
            if (items.size() > SEARCH_RESULT_N) {
                System.out.println("…");
            }

            try {
                int i = (int) askForLong(
                        itemType + " index",
                        s -> Long.valueOf(Util.parseI(displayedItemN).apply(s))
                );
                return items.get(i);
            } catch (UiCancel ex) {
            }
        }
    }

    private <Record extends UiModel> Record askForRecordFromList(String recordType, List<Record> records)
            throws UiCancel, UiExit, IOException {
        printIndexedList(records.stream().map(UiModel::toUiString).iterator());
        int i = (int) askForLong(
                recordType + " index",
                s -> Long.valueOf(Util.parseI(records.size()).apply(s))
        );
        return records.get(i);
    }

    private <Record extends UiModel> Record askForRecordFromQuery(String recordType, TypedQuery<Record> query)
            throws UiCancel, IOException, UiExit {
        List<Record> records = Main.inTransaction(em, query::getResultList);
        return askForRecordFromList(recordType, records);
    }

    private Currency askForCurrency() throws IOException, UiExit, UiCancel {
        return askForRecordFromQuery(
                "currency",
                em.createNamedQuery("findCurrency", Currency.class)
        );
    }

    private void addClient() throws IOException, UiExit {
        try {
            System.out.print("Name (empty to cancel): ");
            String name = uiReader.readNonemptyThrow();
            Main.inTransaction(em, () -> {
                em.persist(new Client(name));
                return null;
            });
            System.out.println("Done.");
        } catch (UiCancel ex) {
        }
    }

    private Client askForClient() throws IOException, UiExit, UiCancel {
        System.out.println("Choose a client.");
        return findRecordByText("client", Client.class,
                (needle, recordN) -> Main.inTransaction(em, () -> {
                    String jpql = String.format(
                            "select a from Client a where %s order by a.id asc",
                            COND.get("name")
                    );
                    TypedQuery<Client> query = em.createQuery(jpql, Client.class).setMaxResults(recordN);
                    return COND.setParameter(query, needle).getResultList();
                })
        );
    }

    private void updateClient() throws IOException, UiExit {
        try {
            Client client = askForClient();

            System.out.print("Name (empty to cancel): ");
            String name = uiReader.readNonemptyThrow();

            Main.inTransaction(em, () -> {
                client.setName(name);
                return null;
            });
            System.out.println("Done.");
        } catch (UiCancel ex) {
        }
    }

    private void addAccount() throws IOException, UiExit {
        try {
            Client client = askForClient();

            Currency currency = askForCurrency();

            Main.inTransaction(em, () -> {
                em.persist(new Account(client, currency));
                return null;
            });
            System.out.println("Done.");
        } catch (UiCancel ex) {
        }
    }

    private Account askForAccountOfClient(Client client) throws IOException, UiCancel, UiExit {
        /* TODO: check that the client exists. */
        return askForRecordFromQuery(
                "account",
                em.createNamedQuery("findAccountByClient", Account.class).setParameter(1, client)
        );
    }

    private Account askForAccount() throws IOException, UiExit, UiCancel {
        Client client = askForClient();
        return askForAccountOfClient(client);
    }

    private void showClient() throws IOException, UiExit {
        try {
            Client client = askForClient();

            System.out.format("Name: %s", client.getName());
            System.out.println();

            List<Account> accounts = Main.inTransaction(em, ()
                    -> em.createNamedQuery("findAccountByClient", Account.class)
                            .setParameter(1, client)
                            .getResultList()
            );
            for (Account account : accounts) {
                System.out.println(account.toUiString());
            }
        } catch (UiCancel ex) {
        }
    }

    private void showClientTotal(Currency currency) throws IOException, UiExit {
        try {
            Client client = askForClient();

            Long amountTimesFactor = Main.inTransaction(em, ()
                    -> em.createNamedQuery("clientTotal", Long.class)
                            .setParameter("client", client)
                            .setParameter("to_currency", currency)
                            .getSingleResultOrNull()
            );
            long amount = Util.roundRationalN(amountTimesFactor, CeRate.RATE_FACTOR);

            System.out.format(
                    "The client's savings in %s: %s",
                    currency.getCode(),
                    Util.formatAmount(amount, currency.getBaseDigitN())
            );
            System.out.println();

        } catch (UiCancel ex) {
        }
    }

    private void addDepositTransaction() throws IOException, UiExit {
        try {
            Account account = askForAccount();

            long amount = askForLong("amount", s -> Util.parseAmount(s, account.getCurrency().getBaseDigitN()));

            Main.inTransaction(em, () -> {
                account.setBalance(account.getBalance() + amount);
                em.persist(new DepositTransaction(account, amount));
                return null;
            });
            System.out.println("Done.");
        } catch (UiCancel ex) {
        }
    }

    private void addTransferTransaction() throws IOException, UiExit {
        try {
            System.out.println("Choose a sender.");
            Account fromAccount = askForAccount();
            Currency fromCurrency = fromAccount.getCurrency();

            System.out.println("Choose a recipient.");
            Account toAccount = askForAccount();

            if (fromCurrency != toAccount.getCurrency()) {
                System.out.println("Both accounts must be in the same currency.");
                return;
            }

            long amount = askForLong("amount", s -> Util.parseAmount(s, fromCurrency.getBaseDigitN()));
            if (amount > fromAccount.getBalance()) {
                System.out.println("Insufficient funds.");
                return;
            }

            Main.inTransaction(em, () -> {
                fromAccount.setBalance(fromAccount.getBalance() - amount);
                toAccount.setBalance(toAccount.getBalance() + amount);
                em.persist(new TransferTransaction(fromAccount, toAccount, fromCurrency, amount));
                return null;
            });
            System.out.println("Done.");
        } catch (UiCancel ex) {
        }
    }

    private void addCeTransaction() throws IOException, UiExit {
        try {
            Client client = askForClient();

            System.out.println("Choose a sender.");
            Account fromAccount = askForAccountOfClient(client);
            Currency fromCurrency = fromAccount.getCurrency();

            System.out.println("Choose a recipient.");
            Account toAccount = askForAccountOfClient(client);
            Currency toCurrency = toAccount.getCurrency();

            CeRate ceRate = em.createNamedQuery("findCeRate", CeRate.class)
                    .setParameter(1, fromCurrency)
                    .setParameter(2, toCurrency)
                    .getSingleResultOrNull();

            if (ceRate == null) {
                System.out.format(
                        "Sorry, exchanging %s for %s is not offered.",
                        fromCurrency.getCode(),
                        toCurrency.getCode()
                );
                System.out.println();
                return;
            }

            long fromAmount = askForLong("amount", s -> Util.parseAmount(s, fromCurrency.getBaseDigitN()));
            if (fromAmount > fromAccount.getBalance()) {
                System.out.println("Insufficient funds.");
                return;
            }

            long toAmount = Util.roundRationalN(fromAmount * ceRate.getRate(), CeRate.RATE_FACTOR);
            System.out.format(
                    "The client is going to recieve %s %s.",
                    Util.formatAmount(toAmount, toCurrency.getBaseDigitN()),
                    toCurrency.getCode()
            );
            System.out.println();

            Main.inTransaction(em, () -> {
                fromAccount.setBalance(fromAccount.getBalance() - fromAmount);
                toAccount.setBalance(toAccount.getBalance() + toAmount);
                em.persist(new CeTransaction(fromAccount, fromAmount, toAccount, toAmount, client));
                return null;
            });
            System.out.println("Done.");
        } catch (UiCancel ex) {
        }
    }

    public static void printMenu() {
        System.out.println("Commands:");
        System.out.println("1. Add client.");
        System.out.println("2. Add account.");
        System.out.println("3. Update client.");
        System.out.println("4. Show client and their accounts.");
        System.out.println("5. Show client's savings in UAH.");
        System.out.println("6. Deposit money.");
        System.out.println("7. Transfer money.");
        System.out.println("8. Currency exchange.");
    }

    private static void warnInvalidCmd() {
        warnInvalid("command");
    }

    public void main() throws IOException {
        System.out.println("Welcome to the Bank Manager.");
        System.out.format("Enter \"%s\" to cancel any operation.", UiReader.CANCEL);
        System.out.println();
        try {
            for (;;) {
                printMenu();
                System.out.print("Command (empty to exit): ");
                String cmd;
                {
                    Optional<String> cmdO = uiReader.readNonempty();
                    if (cmdO.isEmpty()) {
                        break;
                    }
                    cmd = cmdO.get();
                }

                try {
                    int cmdI = Integer.parseInt(cmd);
                    switch (cmdI) {
                        case 1 ->
                            addClient();
                        case 2 ->
                            addAccount();
                        case 3 ->
                            updateClient();
                        case 4 ->
                            showClient();
                        case 5 ->
                            showClientTotal(clientTotalCurrency);
                        case 6 ->
                            addDepositTransaction();
                        case 7 ->
                            addTransferTransaction();
                        case 8 ->
                            addCeTransaction();
                        default ->
                            warnInvalidCmd();
                    }
                } catch (NumberFormatException ex) {
                    warnInvalidCmd();
                }
                System.out.println();
            }
        } catch (UiExit ex) {
        }
    }
}

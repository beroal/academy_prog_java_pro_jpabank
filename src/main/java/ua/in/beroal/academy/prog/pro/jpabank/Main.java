package ua.in.beroal.academy.prog.pro.jpabank;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Persistence;
import java.util.function.Supplier;
import ua.in.beroal.academy.prog.pro.jpabank.model.Account;
import ua.in.beroal.academy.prog.pro.jpabank.model.CeRate;
import ua.in.beroal.academy.prog.pro.jpabank.model.Client;
import ua.in.beroal.academy.prog.pro.jpabank.model.Currency;

/**
 * Glossary:
 *
 * <ul><li>ce ~ currency exchange</li></ul>
 */
public class Main {

    public static <R> R inTransaction(EntityManager em, Supplier<R> work) {
        EntityTransaction transaction = em.getTransaction();
        try {
            transaction.begin();
            R r = work.get();
            transaction.commit();
            return r;
        } catch (RuntimeException ex) {
            if (transaction.isActive()) {
                transaction.rollback();
            }
            throw ex;
        }
    }

    private static boolean existsMissedCeRate(EntityManager em, Currency currency) {
        long n = Main.inTransaction(em, ()
                -> em.createNamedQuery("countMissedCeRates", Long.class)
                        .setParameter("currency", currency)
                        .getSingleResultOrNull()
        );
        return n != 0;
    }

    public static void main(String[] args) throws Exception {
        try (EntityManagerFactory emf = Persistence.createEntityManagerFactory("store");
             EntityManager em = emf.createEntityManager()) {
            Currency uah1 = inTransaction(em, () -> {
                Currency usd = new Currency("USD", "US Dollar", 2);
                Currency eur = new Currency("EUR", "Euro", 2);
                Currency uah = new Currency("UAH", "Hryvnia", 2);

                em.persist(usd);
                em.persist(eur);
                em.persist(uah);

                Client john = new Client("John");
                Client george = new Client("George");
                Client edward = new Client("Edward");
                Client mary = new Client("Mary");
                Client susan = new Client("Susan");
                Client hanna = new Client("Hanna");

                em.persist(john);
                em.persist(george);
                em.persist(edward);
                em.persist(mary);
                em.persist(susan);
                em.persist(hanna);

                em.flush();

                em.persist(new Account(john, usd, 2000));
                em.persist(new Account(john, eur, 5500));
                em.persist(new Account(john, eur, 123));
                em.persist(new Account(mary, usd, 1));
                em.persist(new Account(mary, uah, 60000));
                em.persist(new Account(susan, usd, 10));

                em.persist(new CeRate(usd, usd, CeRate.RATE_FACTOR));
                em.persist(new CeRate(eur, eur, CeRate.RATE_FACTOR));
                em.persist(new CeRate(uah, uah, CeRate.RATE_FACTOR));
                em.persist(new CeRate(uah, usd, (int) Math.round(CeRate.RATE_FACTOR / 45.0)));
                em.persist(new CeRate(usd, uah, (int) Math.round(43.05 * CeRate.RATE_FACTOR)));
                em.persist(new CeRate(uah, eur, (int) Math.round(CeRate.RATE_FACTOR / 52.0)));
                em.persist(new CeRate(eur, uah, 50 * CeRate.RATE_FACTOR));

                return uah;
            });

            if (existsMissedCeRate(em, uah1)) {
                System.out.println("Internal error: some currency can't be converted to UAH.");
            } else {
                try (Ui ui = new Ui(em, uah1)) {
                    ui.main();
                }
            }
        }
    }
}

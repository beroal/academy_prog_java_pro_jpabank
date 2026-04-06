package ua.in.beroal.academy.prog.pro.jpabank.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.NamedQuery;

@Entity
@NamedQuery(name = "findCurrency", query = "select a from Currency a order by a.id asc")
public class Currency implements UiModel {

    @Id
    @GeneratedValue
    private int id;

    /**
     * According to ISO 4217. For example, "USD".
     */
    private String code;

    /**
     * The name of the base currency unit. For example, "US Dollar".
     */
    @Column(nullable = false)
    private String name;

    /**
     * The decimal logarithm of the number of smallest currency units in the {@link #name} currency unit. For example,
     * if {@link #code} is {@code "USD"}, then this field should be {@code 2}.
     */
    @Column(nullable = false)
    private int baseDigitN;

    public Currency() {
    }

    public Currency(String code, String name, int baseDigitN) {
        this.code = code;
        this.name = name;
        this.baseDigitN = baseDigitN;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getBaseDigitN() {
        return baseDigitN;
    }

    public void setBaseDigitN(int baseDigitN) {
        this.baseDigitN = baseDigitN;
    }

    @Override
    public String toUiString() {
        return String.format(
                "%s; %s; %d",
                code,
                name,
                baseDigitN
        );
    }
}

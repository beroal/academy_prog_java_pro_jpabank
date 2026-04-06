package ua.in.beroal.academy.prog.pro.jpabank.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;

@Entity
public class Client implements UiModel {

    @Id
    @GeneratedValue
    private int id;

    @Column(nullable = false)
    private String name;

    public Client() {
    }

    public Client(String name) {
        this.name = name;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public String toUiString() {
        return name;
    }
}

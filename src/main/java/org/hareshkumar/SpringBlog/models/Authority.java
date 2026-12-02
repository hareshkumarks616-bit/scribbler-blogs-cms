package org.hareshkumar.SpringBlog.models;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class Authority {

    @Id // FIXED: Removed @GeneratedValue so SeedData can provide custom IDs
    private Long id;

    private String name;

    public Authority() {
    }

    public Authority(String name) {
        this.name = name;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return "Authority{" +
                "id=" + id +
                ", name='" + name + '\'' +
                '}';
    }
}
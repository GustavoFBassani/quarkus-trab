package org.acme.Models;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Entity;
import org.acme.DTOs.ProductDTO;

@Entity
public class Product extends PanacheEntity {
    public Long externalId;
    public String title;
    public String description;
    public Double price;
    public String category;
    public String thumbnail;
    public int stock;

    public Product(ProductDTO dto) {
        this.externalId = dto.id;
        this.title = dto.title;
        this.description = dto.description;
        this.price = dto.price;
        this.category = dto.category;
        this.thumbnail = dto.thumbnail;
        this.stock = dto.stock;
    }

    public Product() {}
}
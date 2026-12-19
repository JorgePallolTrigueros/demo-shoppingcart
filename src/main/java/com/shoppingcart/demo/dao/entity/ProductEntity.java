package com.shoppingcart.demo.dao.entity;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Getter
@Setter
@Entity(name = "product")
public class ProductEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String description;

    @NotEmpty
    private String name;

    @NotNull
    @PositiveOrZero
    @JdbcTypeCode(SqlTypes.DOUBLE) // Tipo de la tabla compartida con demo-product.
    private BigDecimal price;

    @NotEmpty
    @Column(name = "category_id")
    private String category;

    @NotNull
    @PositiveOrZero
    private BigDecimal quantity;

    @OneToMany(cascade = CascadeType.ALL, mappedBy = "productEntity")
    private List<GalleryEntity> galleriesEntity = new ArrayList<>();

    public List<String> getGalleries() {
        return galleriesEntity.stream().map(GalleryEntity::getUrl)
                .filter(url -> url != null && !url.isBlank()).distinct().toList();
    }
}

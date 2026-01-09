package com.dscommerce.dscommerce.dto;

import com.dscommerce.dscommerce.entities.Category;
import com.dscommerce.dscommerce.entities.Product;
import jakarta.validation.constraints.*;

import java.util.ArrayList;
import java.util.List;


/*Esse DTO é para quando nós clicarmos no produto, onde aparece o produto individualmente com a descrção*/
public class ProductDTO {
    private Long id;

    @Size(min = 3, max = 80, message = "Nome precisa ter de 3 a 80 caracteres")
    @NotBlank(message = "Campo requerido")
    private String name;

    @Size(min = 3, max = 350, message = "Nome precisa ter de 3 a 80 caracteres")
    @NotBlank(message = "Campo requerido")
    private String description;

    @NotNull(message = "Campo deve ser preenchido")
    @Positive(message = "Preço deve ser positivo")
    private Double price;
    private String imgUrl;

    @NotEmpty(message = "Deve ter pelo menos uma categoria")
    private List<CategoryDTO> categories = new ArrayList<>();

    public ProductDTO(){

    }

    public ProductDTO(Long id, String name, String description, Double price, String imgUrl) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.imgUrl = imgUrl;
    }

    public ProductDTO(Product entity) {
        id = entity.getId();
        name = entity.getName();
        description = entity.getDescription();
        price = entity.getPrice();
        imgUrl = entity.getImgUrl();

        // Lambda. Mais moderno e menos verboso. Converte Set<Category> em List<CategoryDTO> usando streams
        // Coleta em uma List (A partir do Java 16)
        categories = entity.getCategories().stream().map(cat -> new CategoryDTO(cat)).toList();


        /* Metodo antigo (mais verboso)
        for (Category cat: entity.getCategories()){
            categories.add(new CategoryDTO(cat));
        }
        * */
    }

    public String getName() {
        return name;
    }

    public Long getId() {
        return id;
    }

    public String getDescription() {
        return description;
    }

    public Double getPrice() {
        return price;
    }

    public String getImgUrl() {
        return imgUrl;
    }

    public List<CategoryDTO> getCategories() {
        return categories;
    }
}

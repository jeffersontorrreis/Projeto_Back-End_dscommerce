package com.dscommerce.dscommerce.controllers;
import com.dscommerce.dscommerce.dto.ProductDTO;
import com.dscommerce.dscommerce.dto.ProductMinDTO;
import com.dscommerce.dscommerce.services.ProductService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(value = "/products")
public class ProductController{

    @Autowired
    private ProductService service;

    /*Não adicionamos nenhuma notação porque queremos que essa rota seja publica.*/
    @GetMapping
    public Page<ProductMinDTO> findAll(
            @RequestParam(name = "name", defaultValue = "") String name,
            @RequestParam(name = "categoryName", defaultValue = "") String categoryName,
            Pageable pageable)
    {
        return service.findAll(name, categoryName, pageable);
    }


    @GetMapping(value = "/{id}")
    public ProductDTO findById(@PathVariable Long id){
        return service.findById(id);
    }

    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PostMapping
    public ProductDTO insert(@Valid @RequestBody ProductDTO dto) {
        dto = service.insert(dto);
        return dto;
    }

    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PutMapping(value = "/{id}")
    public ProductDTO update(@PathVariable Long id, @Valid @RequestBody ProductDTO dto) {
        dto = service.update(id, dto);
        return dto;
    }

    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @DeleteMapping(value = "/{id}")
    public void delete(@PathVariable Long id){
        service.delete(id);
    }
}


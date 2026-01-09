package com.dscommerce.dscommerce.services;
import com.dscommerce.dscommerce.dto.CategoryDTO;
import com.dscommerce.dscommerce.dto.ProductDTO;
import com.dscommerce.dscommerce.dto.ProductMinDTO;
import com.dscommerce.dscommerce.entities.Category;
import com.dscommerce.dscommerce.entities.Product;
import com.dscommerce.dscommerce.repositories.ProductRepository;
import com.dscommerce.dscommerce.services.exceptions.DatabaseException;
import com.dscommerce.dscommerce.services.exceptions.ResourceNotFoundException;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class ProductService {
    @Autowired
    private ProductRepository repository;

    @Transactional(readOnly = true)
    public Page<ProductMinDTO> findAll(String name, String categoryName, Pageable pageable) {
        Page<Product> result = repository.searchByNameAndCategory(name, categoryName, pageable);
        return result.map(x -> new ProductMinDTO(x));
    } /*Pode apagar o findAll antigo que não tem parâmetro, porque nesse mesmo se não passarmos nenhum parâmetro na url, vai vir automaticamente todos os produtos.*/


    /*Aqui é como se clicassemos em um produto, onde podemos visualizar de forma individual. Esse precisa de descrição do produto*/
    @Transactional(readOnly = true)
    public ProductDTO findById(Long id) {
        try {
            Product product = repository.findById(id).get();
            return new ProductDTO(product);
        }
        catch (NoSuchElementException e) {
            throw new ResourceNotFoundException("Recurso não encontrado!");
        }
    }


    @Transactional
    public ProductDTO insert(ProductDTO dto) {
        Product entity = new Product();
        entity.setName(dto.getName());
        entity.setDescription(dto.getDescription ());
        entity.setImgUrl(dto.getImgUrl ());
        entity.setPrice(dto.getPrice ());

        entity.getCategories().clear();

        for (CategoryDTO catDto : dto.getCategories()){
            Category cat = new Category(); // Cria category vazia.
            cat.setId(catDto.getId()); // Lembre-se que nesse caso estamos criando um produto novo, mas com categories que ja existem. Por isso que precisamos usar dessa forma para não sobrepor uma nova categoria na que ja existe.
            entity.getCategories().add(cat);
        }

        entity = repository.save(entity);
        return new ProductDTO(entity);
    }

    /*Recuperando id passado como parâmetro e atualizando dados desse id (metodo PUT)*/
    @Transactional
    public ProductDTO update(Long id, ProductDTO dto) {
        try {
            Product entity = repository.getReferenceById(id);
            entity.setName(dto.getName());
            entity.setDescription(dto.getDescription ());
            entity.setPrice(dto.getPrice ());
            entity.setImgUrl(dto.getImgUrl ());


            entity.getCategories().clear(); /*Apaga as categorias antigas*/
            for (CategoryDTO catDto : dto.getCategories()){
                Category cat = new Category();
                cat.setId(catDto.getId()); /*Veja que antes de setar, buscamos primeiro com o get o id para saber se existe. O id da categoria ja tras o nome da categoria ?*/
                entity.getCategories().add(cat); /*Veja que estamos adicionando tanto o valores do "entity" estamos adicionando também as categorias ".add(cat)*/
            } /*na realidade no front vamos precisar selecionar apenas o nome.*/

            entity = repository.save(entity);
            return new ProductDTO(entity);
        } catch (EntityNotFoundException e) {
            throw new ResourceNotFoundException("Recurso não encontrado!");
        }
    }

    /*Recuperando product por id e deletando o mesmo product (metodo delete)*/
    @Transactional(propagation = Propagation.SUPPORTS)
    public void delete(Long id) {
        if(!repository.existsById(id)){
            throw new ResourceNotFoundException("Recurso não encontrado!");
        }

        try {
            repository.deleteById(id);
        }
        catch (DataIntegrityViolationException e) {
            throw new DatabaseException("Falha na Integridade Referencial");
        }
    }
}


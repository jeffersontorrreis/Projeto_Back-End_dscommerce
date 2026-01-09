package com.dscommerce.dscommerce.repositories;
import com.dscommerce.dscommerce.entities.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ProductRepository extends JpaRepository<Product, Long> {

    @Query(nativeQuery = true,
            value = "SELECT DISTINCT obj.* FROM tb_product obj " +
                    "INNER JOIN tb_product_category pc ON obj.id = pc.product_id " +
                    "INNER JOIN tb_category cat ON pc.category_id = cat.id " +
                    "WHERE (:name IS NULL OR :name = '' OR UPPER(obj.name) LIKE UPPER(CONCAT('%', :name, '%'))) " +
                    "AND (:categoryName IS NULL OR :categoryName = '' OR UPPER(cat.name) LIKE UPPER(CONCAT('%', :categoryName, '%')))",
            countQuery = "SELECT COUNT(DISTINCT obj.id) FROM tb_product obj " +
                    "INNER JOIN tb_product_category pc ON obj.id = pc.product_id " +
                    "INNER JOIN tb_category cat ON pc.category_id = cat.id " +
                    "WHERE (:name IS NULL OR :name = '' OR UPPER(obj.name) LIKE UPPER(CONCAT('%', :name, '%'))) " +
                    "AND (:categoryName IS NULL OR :categoryName = '' OR UPPER(cat.name) LIKE UPPER(CONCAT('%', :categoryName, '%')))")
    Page<Product> searchByNameAndCategory(String name, String categoryName, Pageable pageable);

}

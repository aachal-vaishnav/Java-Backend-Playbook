package project.Ecommerce.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import project.Ecommerce.model.Product;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Integer> {

    @Query("SELECt p FROM Product p WHERE " +
            "LOWER(p.name) LIKE LOWER(CONCAT('%' ,:keys, '%')) OR " +
            "LOWER(p.description) LIKE LOWER(CONCAT('%' ,:keys, '%')) OR " +
            "LOWER(p.brand) LIKE LOWER(CONCAT('%' ,:keys, '%')) OR " +
            "LOWER(p.category) LIKE LOWER(CONCAT('%' ,:keys, '%'))"
    )
    List<Product> searchProducts(@Param("keys") String keys);
}

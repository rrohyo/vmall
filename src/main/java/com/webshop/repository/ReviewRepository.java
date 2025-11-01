package com.webshop.repository;
import com.webshop.domain.board.Review;
import com.webshop.domain.product.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByProductOrderByIdDesc(Product product);
}
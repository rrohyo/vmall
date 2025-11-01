package com.webshop.repository;
import com.webshop.domain.board.Qna;
import com.webshop.domain.product.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface QnaRepository extends JpaRepository<Qna, Long> {
    List<Qna> findByProductOrderByIdDesc(Product product);
}
package in.mergeerp.library.repository;

import in.mergeerp.library.entity.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface CategoryRepository extends JpaRepository<Category, UUID> {

    Optional<Category> findByName(String name);

    Optional<Category> findByIdAndStatus(UUID id, Category.CategoryStatus status);

    Page<Category> findByStatus(Category.CategoryStatus status, Pageable pageable);
}

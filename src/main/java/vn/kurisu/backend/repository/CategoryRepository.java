package vn.kurisu.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.kurisu.backend.entity.Category;

public interface CategoryRepository extends JpaRepository<Category, Long> {
}
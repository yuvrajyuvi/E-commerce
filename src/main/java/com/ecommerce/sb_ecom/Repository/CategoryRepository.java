package com.ecommerce.sb_ecom.Repository;

import com.ecommerce.sb_ecom.module.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category,Long> {
    Category findByCategoryName(String categoryName);
}

package com.ecommerce.sb_ecom.Service;

import com.ecommerce.sb_ecom.Payload.CategoryDTO;
import com.ecommerce.sb_ecom.Payload.CategoryResponse;
import com.ecommerce.sb_ecom.module.Category;

import java.util.List;

public interface CategoryService {
    CategoryResponse categories(int pageNumber,int pageSize,String sortBy,String sortOrder);
    CategoryDTO create(CategoryDTO categoryDTO);

   CategoryDTO deletingCategory(Long categoryid);

    CategoryDTO updateCategory(CategoryDTO categoryDTO, Long categoryId);
}

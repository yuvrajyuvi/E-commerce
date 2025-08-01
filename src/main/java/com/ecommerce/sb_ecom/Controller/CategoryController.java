package com.ecommerce.sb_ecom.Controller;

import com.ecommerce.sb_ecom.Congifuration.AppConstants;
import com.ecommerce.sb_ecom.Payload.CategoryDTO;
import com.ecommerce.sb_ecom.Payload.CategoryResponse;
import com.ecommerce.sb_ecom.Service.CategoryService;
import com.ecommerce.sb_ecom.module.Category;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
@RestController
@RequestMapping("/api")
public class CategoryController {
    @Autowired
   private CategoryService categoryService;

    @GetMapping("/public/categories")
    public ResponseEntity<CategoryResponse> categories(@RequestParam (name = "PageNumber",defaultValue = AppConstants.PAGE_NUMBER,required = false) int pageNumber,
                                                       @RequestParam (name = "PageSize",defaultValue = AppConstants.PAGE_SIZE,required = false) int pageSize ,
                                                       @RequestParam(name = "sortBy",defaultValue = AppConstants.SORT_CATEGORIES_BY,required = false)String sortBy,
                                                       @RequestParam(name = "sortOrder",defaultValue = AppConstants.SORT_DIRECTION,required = false)String sortOrder){
        CategoryResponse categoryResponse =categoryService.categories(pageNumber,pageSize,sortBy,sortOrder);
        return new ResponseEntity<>(categoryResponse,HttpStatus.OK);
    }
    @PostMapping("/public/categories")
    public ResponseEntity<CategoryDTO> create( @Valid @RequestBody CategoryDTO categoryDTO){
        CategoryDTO categoryDTOSaved =categoryService.create(categoryDTO);
        return new ResponseEntity<>(categoryDTOSaved,HttpStatus.CREATED);
    }

    @DeleteMapping("/admin/categories/{categoryId}")
    public ResponseEntity<CategoryDTO> deleting(@PathVariable Long categoryId){

            CategoryDTO status=  categoryService.deletingCategory(categoryId);
            return new ResponseEntity<>(status,HttpStatus.OK);

    }
    @PutMapping("/admin/categories/{categoryId}")
    public ResponseEntity<CategoryDTO> updating(@RequestBody CategoryDTO categoryDTO,@PathVariable Long categoryId){
            CategoryDTO categoryUpdate = categoryService.updateCategory(categoryDTO,categoryId);
            return new ResponseEntity<>(categoryUpdate,HttpStatus.OK);
    }
}

package com.ecommerce.sb_ecom.Service;

import com.ecommerce.sb_ecom.Payload.CategoryDTO;
import com.ecommerce.sb_ecom.Payload.CategoryResponse;
import com.ecommerce.sb_ecom.Repository.CategoryRepository;
import com.ecommerce.sb_ecom.exceptions.ApiException;
import com.ecommerce.sb_ecom.exceptions.EmptyResourceException;
import com.ecommerce.sb_ecom.exceptions.ResourceNotFoundException;
import com.ecommerce.sb_ecom.module.Category;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class CategoryServiceImp implements CategoryService{
   // List<Category> categories = new ArrayList<>();

    @Autowired
    private CategoryRepository categoryRepository;
    @Autowired
    private ModelMapper modelMapper;
    //private Long id=1L;
    @Override
    public CategoryResponse categories(int pageNumber,int pageSize ,String sortBy,String sortOrder) {

        Sort sortByAndOrder = sortOrder.equalsIgnoreCase("asc")?
                Sort.by(sortBy).ascending():Sort.by(sortBy).descending();
        Pageable pageDetails = PageRequest.of(pageNumber,pageSize,sortByAndOrder);
        Page<Category> categoryPage = categoryRepository.findAll(pageDetails);
        List<Category> categoryList= categoryPage.getContent();
        if(categoryList.isEmpty()){
            throw new EmptyResourceException("no data found or exists in the list : ");
        }
        List<CategoryDTO> categoryDTOS = categoryList.stream().map(category -> modelMapper.map(category,CategoryDTO.class))
                .toList();
        CategoryResponse categoryResponse = new CategoryResponse();
        categoryResponse.setContent(categoryDTOS);
        categoryResponse.setPageNumber(categoryPage.getNumber());
        categoryResponse.setPageSize(categoryPage.getSize());
        categoryResponse.setTotalElements(categoryPage.getTotalElements());
        categoryResponse.setTotalPages(categoryPage.getTotalPages());
        categoryResponse.setLastPage(categoryPage.isLast());
        return categoryResponse;
    }

    @Override
    public CategoryDTO create(CategoryDTO categoryDTO) {
        Category category = modelMapper.map(categoryDTO,Category.class);
        Category savedCategory = categoryRepository.findByCategoryName(category.getCategoryName());
        if(savedCategory!=null){
            throw new ApiException("categoryName already exists with name :"+categoryDTO.getCategoryName()+"!!!!");
        }
        Category categoryToDb = categoryRepository.save(category);
        CategoryDTO categoryDTO1= modelMapper.map(categoryToDb,CategoryDTO.class);
       return categoryDTO1;
    }

    @Override
    public CategoryDTO deletingCategory(Long categoryid) {
//        List<Category> categories = categoryRepository.findAll();
//        Category category = categories.stream().
//                filter(m->m.getId().equals(categoryid)).findFirst().
//                orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"user not found"));
        Category category = categoryRepository.findById(categoryid).
                orElseThrow(()->  new ResourceNotFoundException("Category","Category ID",categoryid));
        CategoryDTO categoryDTO = modelMapper.map(category,CategoryDTO.class);
        categoryRepository.delete(category);
        return categoryDTO;
    }

    @Override
    public CategoryDTO updateCategory(CategoryDTO categoryDTO, Long categoryid) {

         Category savedCategory = categoryRepository.findById(categoryid)
                .orElseThrow(()-> new ResourceNotFoundException("Category","Category ID",categoryid));
         Category category = modelMapper.map(categoryDTO,Category.class);
         savedCategory.setCategoryId(categoryid);
         savedCategory = categoryRepository.save(category);
         CategoryDTO categoryDTOToSend = modelMapper.map(savedCategory,CategoryDTO.class);
         return categoryDTOToSend;

//        Optional<Category> category1 = categories.stream()
//                .filter(m->m.getId().equals(categoryId))
//                .findFirst();
//        if(category1.isPresent()){
//            Category existingCategory = category1.get();
//            existingCategory.setCategoryName(category.getCategoryName());
//            Category savedCategory = categoryRepository.save(existingCategory);
//            return savedCategory;
//        }
//        else{
//            throw  new ResponseStatusException(HttpStatus.NOT_FOUND,"user not found to update");
//        }
    }
}

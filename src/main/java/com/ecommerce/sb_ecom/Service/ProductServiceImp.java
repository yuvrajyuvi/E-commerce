package com.ecommerce.sb_ecom.Service;

import com.ecommerce.sb_ecom.Payload.ProductDTO;
import com.ecommerce.sb_ecom.Payload.ProductResponse;
import com.ecommerce.sb_ecom.Repository.CategoryRepository;
import com.ecommerce.sb_ecom.Repository.ProductRepository;
import com.ecommerce.sb_ecom.exceptions.ApiException;
import com.ecommerce.sb_ecom.exceptions.ResourceNotFoundException;
import com.ecommerce.sb_ecom.module.Category;
import com.ecommerce.sb_ecom.module.Product;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

@Service
public class ProductServiceImp implements  ProductService {
    @Autowired
    private CategoryRepository categoryRepository;
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private ModelMapper modelMapper;
    @Override
    public ProductDTO addProducts(ProductDTO productDTO, Long categoryId) {
        Category category = categoryRepository.findById(categoryId).
                orElseThrow(()->new ResourceNotFoundException("Category","CategoryId",categoryId));

        Boolean isProductEmpty = true;
        List<Product> productList = productRepository.findAll();
        for(Product value:productList){
            if(value.getProductName().equals(productDTO.getProductName())){
                isProductEmpty =false;
                break;
            }
        }
        if(isProductEmpty) {
            Product product = modelMapper.map(productDTO, Product.class);
            product.setCategory(category);
            double discount = product.getPrice() - (product.getDiscount() * 0.01) * product.getPrice();
            product.setSpecialPrice(discount);
            product.setImage("default.png");
            Product saved = productRepository.save(product);
            ProductDTO savedProductDTO = modelMapper.map(saved, ProductDTO.class);
            return savedProductDTO;
        }
        else{
            throw new ApiException("product already exists");
        }
    }

    @Override
    public ProductResponse getProducts(int pageNumber, int pageSize, String sortBy, String sortOrder) {
        Sort sortByAndOrder = sortOrder.equalsIgnoreCase("asc")?Sort.by(sortBy).ascending():Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(pageNumber,pageSize,sortByAndOrder);
        Page<Product> productPage = productRepository.findAll(pageable);
        List<Product> productList = productPage.getContent();
        List<ProductDTO> productDTOList = productList.stream().
                map(product -> modelMapper.map(product,ProductDTO.class)).toList();
        ProductResponse productResponse = new ProductResponse();
        productResponse.setContent(productDTOList);
        productResponse.setPageNumber(productPage.getNumber());
        productResponse.setPageSize(productPage.getSize());
        productResponse.setTotalElements(productPage.getTotalElements());
        productResponse.setTotalPages(productPage.getTotalPages());
        productResponse.setLastPage(productPage.isLast());
        return productResponse;
    }

    @Override
    public ProductResponse getProductsByCategory(Long categoryId, int pageNumber, int pageSize, String sortBy, String sortOrder) {
        Category category = categoryRepository.findById(categoryId).
               orElseThrow(()->new ResourceNotFoundException("Category","CategoryId",categoryId));
        Sort sortByAndOrder = sortOrder.equalsIgnoreCase("asc")?
                Sort.by(sortBy).ascending():Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(pageNumber,pageSize,sortByAndOrder);
        Page<Product> productPage = productRepository.findByCategoryOrderByPriceAsc(category,pageable);
        List<Product> productList = productPage.getContent();
        List<ProductDTO> productDTOList = productList.stream().
                map(product -> modelMapper.map(product,ProductDTO.class)).toList();
        ProductResponse productResponse =new ProductResponse();
        productResponse.setContent(productDTOList);
        productResponse.setPageNumber(productPage.getNumber());
        productResponse.setPageSize(productPage.getSize());
        productResponse.setTotalElements(productPage.getTotalElements());
        productResponse.setTotalPages(productPage.getTotalPages());
        productResponse.setLastPage(productPage.isLast());
        return productResponse;
    }

    @Override
    public ProductResponse getProductByKeyword(String keyword, int pageNumber, int pageSize, String sortBy, String sortOrder) {
        Sort sortByAndOrder = sortOrder.equalsIgnoreCase("asc")?
                Sort.by(sortBy).ascending():Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(pageNumber,pageSize,sortByAndOrder);
        Page<Product> productPage = productRepository.findByProductNameLikeIgnoreCase("%"+keyword+"%",pageable);
        List<Product> productList = productPage.getContent();
        List<ProductDTO> productDTOList =productList.stream().
                map(product -> modelMapper.map(product,ProductDTO.class)).toList();
        ProductResponse productResponse = new ProductResponse();
        productResponse.setContent(productDTOList);
        productResponse.setPageNumber(productPage.getNumber());
        productResponse.setPageSize(productPage.getSize());
        productResponse.setTotalElements(productPage.getTotalElements());
        productResponse.setTotalPages(productPage.getTotalPages());
        productResponse.setLastPage(productPage.isLast());
        return productResponse;
    }

    @Override
    public ProductDTO updateProduct(Long productId, ProductDTO productDTO) {
        Product foundProduct = productRepository.findById(productId).
                orElseThrow(()->new ResourceNotFoundException("Product","productId",productId));
        Product product = modelMapper.map(productDTO,Product.class);
        foundProduct.setProductName(product.getProductName());
        foundProduct.setDescription(product.getDescription());
        foundProduct.setPrice(product.getPrice());
        double newDiscount = product.getPrice()-(product.getDiscount()*0.01)*product.getPrice();
        foundProduct.setDiscount(product.getDiscount());
        foundProduct.setSpecialPrice(newDiscount);
        Product savedProduct = productRepository.save(foundProduct);
        return modelMapper.map(foundProduct,ProductDTO.class);
    }

    @Override
    public ProductDTO deleteProduct(Long productId) {
        Product product = productRepository.findById(productId).
                orElseThrow(()->new ResourceNotFoundException("Product","productId",productId));
        productRepository.deleteById(product.getId());
        return modelMapper.map(product,ProductDTO.class);

    }

    @Override
    public ProductDTO uploadImage(Long productId, MultipartFile image) throws IOException {
        Product product = productRepository.findById(productId).
                orElseThrow(()->new ResourceNotFoundException("Product","productId",productId));

        String path ="images/";
        String fileName = uploadMethod(path,image);
        product.setImage(fileName);
        Product savedProduct = productRepository.save(product);
        return modelMapper.map(savedProduct,ProductDTO.class);
    }


    private String uploadMethod(String path, MultipartFile image) throws IOException {
        String imageFile = image.getOriginalFilename();
        String randomId = UUID.randomUUID().toString();
        String fileName = randomId.concat(imageFile.substring(imageFile.lastIndexOf(".")));
        String filePath = path+ File.separator+fileName;

        File folder = new File(path);
        if(!folder.exists()){
            folder.mkdirs();
        }
        Files.copy(image.getInputStream(), Paths.get(filePath));

        return fileName;
    }


}

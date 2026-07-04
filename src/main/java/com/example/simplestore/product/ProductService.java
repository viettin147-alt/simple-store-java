package com.example.simplestore.product;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.simplestore.category.Category;
import com.example.simplestore.category.CategoryRepository;
import com.example.simplestore.category.dto.CategoryView;
import com.example.simplestore.category.mapper.CategoryMapper;
import com.example.simplestore.common.text.TextNormalizer;
import com.example.simplestore.product.dto.ProductForm;
import com.example.simplestore.product.dto.ProductSearchCriteria;
import com.example.simplestore.product.dto.ProductView;
import com.example.simplestore.product.mapper.ProductMapper;

@Service
public class ProductService {

    private static final String DEFAULT_IMAGE_URL = "/images/products/placeholder.jpg";

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductMapper productMapper;
    private final CategoryMapper categoryMapper;

    public ProductService(
            ProductRepository productRepository,
            CategoryRepository categoryRepository,
            ProductMapper productMapper,
            CategoryMapper categoryMapper) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.productMapper = productMapper;
        this.categoryMapper = categoryMapper;
    }

    @Transactional(readOnly = true)
    public Page<ProductView> search(ProductSearchCriteria criteria) {
        Pageable pageable = PageRequest.of(
                criteria.page(),
                criteria.size(),
                Sort.by(criteria.direction(), criteria.sort()));

        String search = TextNormalizer.trimToNull(criteria.search());
        Long categoryId = criteria.categoryId();

        return searchProducts(search, categoryId, pageable)
                .map(productMapper::toView);
    }

    @Transactional(readOnly = true)
    public ProductForm getForm(Long id) {
        Product product = getProductWithCategory(id);
        return productMapper.toForm(product);
    }

    @Transactional(readOnly = true)
    public ProductView getDetails(Long id) {
        Product product = getProductWithCategory(id);
        return productMapper.toView(product);
    }

    @Transactional(readOnly = true)
    public List<CategoryView> getCategoryOptions() {
        return categoryRepository.findAll(Sort.by(Sort.Direction.ASC, "name")).stream()
                .map(categoryMapper::toView)
                .toList();
    }

    @Transactional
    public void create(ProductForm form) {
        Category category = getCategory(form.getCategoryId());

        Product product = productMapper.toEntity(form);
        product.setName(TextNormalizer.trimToEmpty(form.getName()));
        product.setDescription(TextNormalizer.trimToEmpty(form.getDescription()));
        product.setImageUrl(resolveImageUrl(form.getImageUrl()));
        product.setCategory(category);

        productRepository.save(product);
    }

    @Transactional
    public void update(Long id, ProductForm form) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product not found."));
        Category category = getCategory(form.getCategoryId());

        productMapper.updateEntity(form, product);
        product.setName(TextNormalizer.trimToEmpty(form.getName()));
        product.setDescription(TextNormalizer.trimToEmpty(form.getDescription()));
        product.setImageUrl(resolveImageUrl(form.getImageUrl()));
        product.setCategory(category);
    }

    @Transactional
    public void delete(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product not found."));
        productRepository.delete(product);
    }

    private Product getProductWithCategory(Long id) {
        return productRepository.findWithCategoryById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product not found."));
    }

    private Page<Product> searchProducts(String search, Long categoryId, Pageable pageable) {
        if (search == null && categoryId == null) {
            return productRepository.findAll(pageable);
        }
        if (search == null) {
            return productRepository.findByCategoryId(categoryId, pageable);
        }
        if (categoryId == null) {
            return productRepository.searchByKeyword(search, pageable);
        }
        return productRepository.searchByKeywordAndCategory(search, categoryId, pageable);
    }

    private Category getCategory(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ProductValidationException("Selected category does not exist."));
    }

    private String resolveImageUrl(String imageUrl) {
        String normalized = TextNormalizer.trimToEmpty(imageUrl);
        return normalized.isEmpty() ? DEFAULT_IMAGE_URL : normalized;
    }
}

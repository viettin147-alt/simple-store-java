package com.example.simplestore.category;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.simplestore.category.dto.CategoryForm;
import com.example.simplestore.category.dto.CategoryView;
import com.example.simplestore.category.mapper.CategoryMapper;
import com.example.simplestore.common.text.TextNormalizer;
import com.example.simplestore.product.ProductRepository;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;
    private final ProductRepository productRepository;

    public CategoryService(
            CategoryRepository categoryRepository,
            CategoryMapper categoryMapper,
            ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.categoryMapper = categoryMapper;
        this.productRepository = productRepository;
    }

    @Transactional(readOnly = true)
    public List<CategoryView> findAll() {
        return categoryRepository.findAll(Sort.by(Sort.Direction.ASC, "name")).stream()
                .map(this::toViewWithProductCount)
                .toList();
    }

    @Transactional(readOnly = true)
    public CategoryForm getForm(Long id) {
        Category category = getCategory(id);
        return categoryMapper.toForm(category);
    }

    @Transactional
    public void create(CategoryForm form) {
        String name = TextNormalizer.trimToEmpty(form.getName());
        if (categoryRepository.existsByNameIgnoreCase(name)) {
            throw new CategoryValidationException("Category name already exists.");
        }

        Category category = categoryMapper.toEntity(form);
        category.setName(name);
        category.setDescription(TextNormalizer.trimToEmpty(form.getDescription()));
        categoryRepository.save(category);
    }

    @Transactional
    public void update(Long id, CategoryForm form) {
        Category category = getCategory(id);
        String name = TextNormalizer.trimToEmpty(form.getName());

        if (categoryRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new CategoryValidationException("Category name already exists.");
        }

        categoryMapper.updateEntity(form, category);
        category.setName(name);
        category.setDescription(TextNormalizer.trimToEmpty(form.getDescription()));
    }

    @Transactional
    public void delete(Long id) {
        Category category = getCategory(id);
        if (productRepository.countByCategoryId(id) > 0) {
            throw new CategoryValidationException("Delete is disabled when the category still has products.");
        }
        categoryRepository.delete(category);
    }

    private CategoryView toViewWithProductCount(Category category) {
        CategoryView view = categoryMapper.toView(category);
        view.setProductCount(productRepository.countByCategoryId(category.getId()));
        return view;
    }

    private Category getCategory(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new CategoryNotFoundException("Category not found."));
    }
}

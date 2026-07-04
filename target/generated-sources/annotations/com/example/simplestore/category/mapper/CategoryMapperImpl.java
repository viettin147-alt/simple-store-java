package com.example.simplestore.category.mapper;

import com.example.simplestore.category.Category;
import com.example.simplestore.category.dto.CategoryForm;
import com.example.simplestore.category.dto.CategoryView;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-07-04T22:06:46+0700",
    comments = "version: 1.6.3, compiler: javac, environment: Java 25.0.2 (Eclipse Adoptium)"
)
@Component
public class CategoryMapperImpl implements CategoryMapper {

    @Override
    public CategoryView toView(Category category) {
        if ( category == null ) {
            return null;
        }

        CategoryView categoryView = new CategoryView();

        categoryView.setId( category.getId() );
        categoryView.setName( category.getName() );
        categoryView.setDescription( category.getDescription() );
        categoryView.setCreatedAt( category.getCreatedAt() );
        categoryView.setUpdatedAt( category.getUpdatedAt() );

        return categoryView;
    }

    @Override
    public CategoryForm toForm(Category category) {
        if ( category == null ) {
            return null;
        }

        CategoryForm categoryForm = new CategoryForm();

        categoryForm.setName( category.getName() );
        categoryForm.setDescription( category.getDescription() );

        return categoryForm;
    }

    @Override
    public Category toEntity(CategoryForm form) {
        if ( form == null ) {
            return null;
        }

        Category category = new Category();

        category.setName( form.getName() );
        category.setDescription( form.getDescription() );

        return category;
    }

    @Override
    public void updateEntity(CategoryForm form, Category category) {
        if ( form == null ) {
            return;
        }

        category.setName( form.getName() );
        category.setDescription( form.getDescription() );
    }
}

package com.example.simplestore.product.mapper;

import com.example.simplestore.category.Category;
import com.example.simplestore.product.Product;
import com.example.simplestore.product.dto.ProductForm;
import com.example.simplestore.product.dto.ProductView;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-07-04T22:06:46+0700",
    comments = "version: 1.6.3, compiler: javac, environment: Java 25.0.2 (Eclipse Adoptium)"
)
@Component
public class ProductMapperImpl implements ProductMapper {

    @Override
    public ProductView toView(Product product) {
        if ( product == null ) {
            return null;
        }

        ProductView productView = new ProductView();

        productView.setCategoryId( productCategoryId( product ) );
        productView.setCategoryName( productCategoryName( product ) );
        productView.setId( product.getId() );
        productView.setName( product.getName() );
        productView.setDescription( product.getDescription() );
        productView.setPrice( product.getPrice() );
        productView.setImageUrl( product.getImageUrl() );
        productView.setStock( product.getStock() );
        productView.setCreatedAt( product.getCreatedAt() );
        productView.setUpdatedAt( product.getUpdatedAt() );

        return productView;
    }

    @Override
    public ProductForm toForm(Product product) {
        if ( product == null ) {
            return null;
        }

        ProductForm productForm = new ProductForm();

        productForm.setCategoryId( productCategoryId( product ) );
        productForm.setName( product.getName() );
        productForm.setDescription( product.getDescription() );
        productForm.setPrice( product.getPrice() );
        productForm.setImageUrl( product.getImageUrl() );
        productForm.setStock( product.getStock() );

        return productForm;
    }

    @Override
    public Product toEntity(ProductForm form) {
        if ( form == null ) {
            return null;
        }

        Product product = new Product();

        product.setName( form.getName() );
        product.setDescription( form.getDescription() );
        product.setPrice( form.getPrice() );
        product.setImageUrl( form.getImageUrl() );
        product.setStock( form.getStock() );

        return product;
    }

    @Override
    public void updateEntity(ProductForm form, Product product) {
        if ( form == null ) {
            return;
        }

        product.setName( form.getName() );
        product.setDescription( form.getDescription() );
        product.setPrice( form.getPrice() );
        product.setImageUrl( form.getImageUrl() );
        product.setStock( form.getStock() );
    }

    private Long productCategoryId(Product product) {
        Category category = product.getCategory();
        if ( category == null ) {
            return null;
        }
        return category.getId();
    }

    private String productCategoryName(Product product) {
        Category category = product.getCategory();
        if ( category == null ) {
            return null;
        }
        return category.getName();
    }
}

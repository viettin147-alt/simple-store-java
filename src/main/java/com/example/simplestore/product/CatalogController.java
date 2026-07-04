package com.example.simplestore.product;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.simplestore.product.dto.ProductSearchCriteria;

@Controller
public class CatalogController {

    private final ProductService productService;

    public CatalogController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping({"/", "/catalog"})
    public String index(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            Model model) {
        ProductSearchCriteria criteria = ProductSearchCriteria.of(
                search,
                categoryId,
                page,
                9,
                "name",
                Sort.Direction.ASC.name());
        model.addAttribute("products", productService.search(criteria));
        model.addAttribute("categories", productService.getCategoryOptions());
        model.addAttribute("criteria", criteria);
        model.addAttribute("selectedCategoryId", categoryId);
        model.addAttribute("pageTitle", "Product Catalog");
        return "catalog/index";
    }

    @GetMapping("/catalog/{id}")
    public String details(@PathVariable Long id, Model model) {
        model.addAttribute("product", productService.getDetails(id));
        model.addAttribute("pageTitle", "Product Details");
        return "catalog/details";
    }
}

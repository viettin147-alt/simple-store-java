package com.example.simplestore.product;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.simplestore.product.dto.ProductForm;
import com.example.simplestore.product.dto.ProductSearchCriteria;

@Controller
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping("/admin/products")
    public String index(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long editId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sort,
            @RequestParam(defaultValue = "ASC") String direction,
            Model model,
            RedirectAttributes redirectAttributes) {
        ProductSearchCriteria criteria = ProductSearchCriteria.of(search, categoryId, page, size, sort, direction);
        if (editId != null) {
            try {
                model.addAttribute("productForm", productService.getForm(editId));
                prepareEditForm(model, editId);
            } catch (ProductNotFoundException ex) {
                redirectAttributes.addFlashAttribute("message", ex.getMessage());
                return "redirect:/admin/products";
            }
        } else if (!model.containsAttribute("productForm")) {
            model.addAttribute("productForm", new ProductForm());
            prepareCreateForm(model);
        }

        prepareIndex(model, criteria);
        return "admin/products/index";
    }

    @GetMapping("/admin/products/new")
    public String createForm() {
        return "redirect:/admin/products";
    }

    @PostMapping("/admin/products")
    public String create(
            @Valid @ModelAttribute ProductForm productForm,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            prepareCreateForm(model);
            prepareIndex(model, ProductSearchCriteria.of(null, null, 0, 10, "name", "ASC"));
            return "admin/products/index";
        }

        try {
            productService.create(productForm);
        } catch (ProductValidationException ex) {
            bindingResult.rejectValue("categoryId", "product.category.invalid", ex.getMessage());
            prepareCreateForm(model);
            prepareIndex(model, ProductSearchCriteria.of(null, null, 0, 10, "name", "ASC"));
            return "admin/products/index";
        }

        redirectAttributes.addFlashAttribute("message", "Product created.");
        return "redirect:/admin/products";
    }

    @GetMapping("/admin/products/{id}/edit")
    public String editForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("productForm", productService.getForm(id));
        } catch (ProductNotFoundException ex) {
            redirectAttributes.addFlashAttribute("message", ex.getMessage());
            return "redirect:/admin/products";
        }

        prepareEditForm(model, id);
        prepareIndex(model, ProductSearchCriteria.of(null, null, 0, 10, "name", "ASC"));
        return "admin/products/index";
    }

    @PostMapping("/admin/products/{id}")
    public String update(
            @PathVariable Long id,
            @Valid @ModelAttribute ProductForm productForm,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            prepareEditForm(model, id);
            prepareIndex(model, ProductSearchCriteria.of(null, null, 0, 10, "name", "ASC"));
            return "admin/products/index";
        }

        try {
            productService.update(id, productForm);
        } catch (ProductValidationException ex) {
            bindingResult.rejectValue("categoryId", "product.category.invalid", ex.getMessage());
            prepareEditForm(model, id);
            prepareIndex(model, ProductSearchCriteria.of(null, null, 0, 10, "name", "ASC"));
            return "admin/products/index";
        } catch (ProductNotFoundException ex) {
            redirectAttributes.addFlashAttribute("message", ex.getMessage());
            return "redirect:/admin/products";
        }

        redirectAttributes.addFlashAttribute("message", "Product updated.");
        return "redirect:/admin/products";
    }

    @PostMapping("/admin/products/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            productService.delete(id);
            redirectAttributes.addFlashAttribute("message", "Product deleted.");
        } catch (ProductNotFoundException ex) {
            redirectAttributes.addFlashAttribute("message", ex.getMessage());
        }

        return "redirect:/admin/products";
    }

    private void prepareCreateForm(Model model) {
        model.addAttribute("formAction", "/admin/products");
        model.addAttribute("formTitle", "Create Product");
        model.addAttribute("editingId", null);
    }

    private void prepareEditForm(Model model, Long id) {
        model.addAttribute("formAction", "/admin/products/" + id);
        model.addAttribute("formTitle", "Edit Product");
        model.addAttribute("editingId", id);
    }

    private void prepareIndex(Model model, ProductSearchCriteria criteria) {
        model.addAttribute("products", productService.search(criteria));
        model.addAttribute("categories", productService.getCategoryOptions());
        model.addAttribute("criteria", criteria);
        model.addAttribute("sortOptions", ProductSearchCriteria.allowedSorts());
    }
}

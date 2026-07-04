package com.example.simplestore.category;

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

import com.example.simplestore.category.dto.CategoryForm;

@Controller
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping("/admin/categories")
    public String index(@RequestParam(required = false) Long editId, Model model, RedirectAttributes redirectAttributes) {
        if (editId != null) {
            try {
                model.addAttribute("categoryForm", categoryService.getForm(editId));
                prepareEditForm(model, editId);
            } catch (CategoryNotFoundException ex) {
                redirectAttributes.addFlashAttribute("message", ex.getMessage());
                return "redirect:/admin/categories";
            }
        } else if (!model.containsAttribute("categoryForm")) {
            model.addAttribute("categoryForm", new CategoryForm());
            prepareCreateForm(model);
        }

        prepareIndex(model);
        return "admin/categories/index";
    }

    @GetMapping("/admin/categories/new")
    public String createForm() {
        return "redirect:/admin/categories";
    }

    @PostMapping("/admin/categories")
    public String create(
            @Valid @ModelAttribute CategoryForm categoryForm,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            prepareCreateForm(model);
            prepareIndex(model);
            return "admin/categories/index";
        }

        try {
            categoryService.create(categoryForm);
        } catch (CategoryValidationException ex) {
            bindingResult.rejectValue("name", "category.name.duplicate", ex.getMessage());
            prepareCreateForm(model);
            prepareIndex(model);
            return "admin/categories/index";
        }

        redirectAttributes.addFlashAttribute("message", "Category created.");
        return "redirect:/admin/categories";
    }

    @GetMapping("/admin/categories/{id}/edit")
    public String editForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("categoryForm", categoryService.getForm(id));
        } catch (CategoryNotFoundException ex) {
            redirectAttributes.addFlashAttribute("message", ex.getMessage());
            return "redirect:/admin/categories";
        }

        prepareEditForm(model, id);
        prepareIndex(model);
        return "admin/categories/index";
    }

    @PostMapping("/admin/categories/{id}")
    public String update(
            @PathVariable Long id,
            @Valid @ModelAttribute CategoryForm categoryForm,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            prepareEditForm(model, id);
            prepareIndex(model);
            return "admin/categories/index";
        }

        try {
            categoryService.update(id, categoryForm);
        } catch (CategoryValidationException ex) {
            bindingResult.rejectValue("name", "category.name.duplicate", ex.getMessage());
            prepareEditForm(model, id);
            prepareIndex(model);
            return "admin/categories/index";
        } catch (CategoryNotFoundException ex) {
            redirectAttributes.addFlashAttribute("message", ex.getMessage());
            return "redirect:/admin/categories";
        }

        redirectAttributes.addFlashAttribute("message", "Category updated.");
        return "redirect:/admin/categories";
    }

    @PostMapping("/admin/categories/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            categoryService.delete(id);
            redirectAttributes.addFlashAttribute("message", "Category deleted.");
        } catch (CategoryNotFoundException | CategoryValidationException ex) {
            redirectAttributes.addFlashAttribute("message", ex.getMessage());
        }

        return "redirect:/admin/categories";
    }

    private void prepareCreateForm(Model model) {
        model.addAttribute("formAction", "/admin/categories");
        model.addAttribute("formTitle", "Create Category");
        model.addAttribute("editingId", null);
    }

    private void prepareEditForm(Model model, Long id) {
        model.addAttribute("formAction", "/admin/categories/" + id);
        model.addAttribute("formTitle", "Edit Category");
        model.addAttribute("editingId", id);
    }

    private void prepareIndex(Model model) {
        model.addAttribute("categories", categoryService.findAll());
    }
}

package com.example.simplestore.admin;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.simplestore.admin.dto.AdminCustomerForm;

@Controller
public class AdminCustomerController {

    private final AdminCustomerService customerService;

    public AdminCustomerController(AdminCustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping("/admin/customers")
    public String index(Model model) {
        model.addAttribute("customers", customerService.findAll());
        return "admin/customers/index";
    }

    @GetMapping("/admin/customers/{id}/edit")
    public String editForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("customerForm", customerService.getForm(id));
            model.addAttribute("formAction", "/admin/customers/" + id);
        } catch (AdminCustomerNotFoundException ex) {
            redirectAttributes.addFlashAttribute("message", ex.getMessage());
            return "redirect:/admin/customers";
        }

        return "admin/customers/form";
    }

    @PostMapping("/admin/customers/{id}")
    public String update(
            @PathVariable Long id,
            @Valid @ModelAttribute AdminCustomerForm customerForm,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("formAction", "/admin/customers/" + id);
            return "admin/customers/form";
        }

        try {
            customerService.update(id, customerForm);
            redirectAttributes.addFlashAttribute("message", "Customer updated.");
        } catch (AdminCustomerNotFoundException ex) {
            redirectAttributes.addFlashAttribute("message", ex.getMessage());
        }

        return "redirect:/admin/customers";
    }

    @PostMapping("/admin/customers/{id}/toggle-lock")
    public String toggleLock(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            customerService.toggleLock(id);
            redirectAttributes.addFlashAttribute("message", "Customer access updated.");
        } catch (AdminCustomerNotFoundException ex) {
            redirectAttributes.addFlashAttribute("message", ex.getMessage());
        }

        return "redirect:/admin/customers";
    }
}

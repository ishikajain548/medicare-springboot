package com.medicare.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.medicare.entity.ContactMessage;
import com.medicare.service.ContactMessageService;

@Controller
public class ContactController {

    @Autowired
    private ContactMessageService contactService;

    @GetMapping("/contact")
    public String contactForm(Model model) {
        model.addAttribute("contactMessage", new ContactMessage());
        return "contact";
    }

    @PostMapping("/contact")
    public String submitContact(@ModelAttribute ContactMessage contactMessage, RedirectAttributes redirectAttributes) {
        contactService.saveMessage(contactMessage);
        redirectAttributes.addFlashAttribute("success", "Message sent successfully!");
        return "redirect:/contact";
    }

    // Admin only
    @GetMapping("/admin/messages")
    public String viewMessages(Model model) {
        model.addAttribute("messages", contactService.getAllMessages());
        return "admin/messages";
    }

    @PostMapping("/admin/messages/{id}/read")
    public String markAsRead(@PathVariable Long id) {
        contactService.markAsRead(id);
        return "redirect:/admin/messages";
    }

    @PostMapping("/admin/messages/{id}/delete")
    public String deleteMessage(@PathVariable Long id) {
        contactService.deleteMessage(id);
        return "redirect:/admin/messages";
    }
}


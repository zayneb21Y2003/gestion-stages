package com.iit.gestion_stages.web.controller.admin;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.iit.gestion_stages.exception.BusinessException;
import com.iit.gestion_stages.service.IEntrepriseService;
import com.iit.gestion_stages.web.form.EntrepriseForm;

import jakarta.validation.Valid;

/**
 * CRUD des entreprises d'accueil (administrateur).
 */
@Controller
@RequestMapping("/admin/entreprises")
public class AdminEntrepriseWebController {

    private static final String VUE_LISTE = "admin/entreprises/liste";
    private static final String VUE_FORM = "admin/entreprises/form";
    private static final String REDIRECT_LISTE = "redirect:/admin/entreprises";

    private final IEntrepriseService entrepriseService;

    public AdminEntrepriseWebController(IEntrepriseService entrepriseService) {
        this.entrepriseService = entrepriseService;
    }

    @GetMapping
    public String liste(Model model) {
        model.addAttribute("entreprises", entrepriseService.findAll());
        return VUE_LISTE;
    }

    @GetMapping("/nouveau")
    public String nouveau(Model model) {
        model.addAttribute("entrepriseForm", new EntrepriseForm());
        return VUE_FORM;
    }

    @PostMapping
    public String creer(
            @Valid @ModelAttribute("entrepriseForm") EntrepriseForm form,
            BindingResult result,
            Model model,
            RedirectAttributes redirect) {

        form.setId(null);

        if (result.hasErrors()) {
            return VUE_FORM;
        }

        try {
            entrepriseService.create(form.versEntite());
        } catch (BusinessException e) {
            model.addAttribute("erreurFormulaire", e.getMessage());
            return VUE_FORM;
        }

        redirect.addFlashAttribute("succes", "L'entreprise a été créée avec succès.");
        return REDIRECT_LISTE;
    }

    @GetMapping("/{id}/modifier")
    public String modifier(@PathVariable Long id, Model model) {
        model.addAttribute("entrepriseForm",
                EntrepriseForm.depuis(entrepriseService.findById(id)));
        return VUE_FORM;
    }

    @PostMapping("/{id}")
    public String mettreAJour(
            @PathVariable Long id,
            @Valid @ModelAttribute("entrepriseForm") EntrepriseForm form,
            BindingResult result,
            Model model,
            RedirectAttributes redirect) {

        form.setId(id);

        if (result.hasErrors()) {
            return VUE_FORM;
        }

        try {
            entrepriseService.update(id, form.versEntite());
        } catch (BusinessException e) {
            model.addAttribute("erreurFormulaire", e.getMessage());
            return VUE_FORM;
        }

        redirect.addFlashAttribute("succes", "L'entreprise a été modifiée avec succès.");
        return REDIRECT_LISTE;
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id,
                            RedirectAttributes redirect) {

        try {
            entrepriseService.delete(id);
            redirect.addFlashAttribute("succes", "L'entreprise a été supprimée.");
        } catch (BusinessException e) {
            redirect.addFlashAttribute("erreur", e.getMessage());
        }
        return REDIRECT_LISTE;
    }
}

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
import com.iit.gestion_stages.service.IEnseignantService;
import com.iit.gestion_stages.web.form.EnseignantForm;

import jakarta.validation.Valid;

/**
 * CRUD des enseignants (administrateur).
 */
@Controller
@RequestMapping("/admin/enseignants")
public class AdminEnseignantWebController {

    private static final String VUE_LISTE = "admin/enseignants/liste";
    private static final String VUE_FORM = "admin/enseignants/form";
    private static final String REDIRECT_LISTE = "redirect:/admin/enseignants";

    private final IEnseignantService enseignantService;

    public AdminEnseignantWebController(IEnseignantService enseignantService) {
        this.enseignantService = enseignantService;
    }

    @GetMapping
    public String liste(Model model) {
        model.addAttribute("enseignants", enseignantService.findAll());
        return VUE_LISTE;
    }

    @GetMapping("/nouveau")
    public String nouveau(Model model) {
        model.addAttribute("enseignantForm", new EnseignantForm());
        return VUE_FORM;
    }

    @PostMapping
    public String creer(
            @Valid @ModelAttribute("enseignantForm") EnseignantForm form,
            BindingResult result,
            Model model,
            RedirectAttributes redirect) {

        form.setId(null);

        if (result.hasErrors()) {
            return VUE_FORM;
        }

        try {
            enseignantService.create(form.versEntite());
        } catch (BusinessException e) {
            model.addAttribute("erreurFormulaire", e.getMessage());
            return VUE_FORM;
        }

        redirect.addFlashAttribute("succes", "L'enseignant a été créé avec succès.");
        return REDIRECT_LISTE;
    }

    @GetMapping("/{id}/modifier")
    public String modifier(@PathVariable Long id, Model model) {
        model.addAttribute("enseignantForm",
                EnseignantForm.depuis(enseignantService.findById(id)));
        return VUE_FORM;
    }

    @PostMapping("/{id}")
    public String mettreAJour(
            @PathVariable Long id,
            @Valid @ModelAttribute("enseignantForm") EnseignantForm form,
            BindingResult result,
            Model model,
            RedirectAttributes redirect) {

        form.setId(id);

        if (result.hasErrors()) {
            return VUE_FORM;
        }

        try {
            enseignantService.update(id, form.versEntite());
        } catch (BusinessException e) {
            model.addAttribute("erreurFormulaire", e.getMessage());
            return VUE_FORM;
        }

        redirect.addFlashAttribute("succes", "L'enseignant a été modifié avec succès.");
        return REDIRECT_LISTE;
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id,
                            RedirectAttributes redirect) {

        try {
            enseignantService.delete(id);
            redirect.addFlashAttribute("succes", "L'enseignant a été supprimé.");
        } catch (BusinessException e) {
            redirect.addFlashAttribute("erreur", e.getMessage());
        }
        return REDIRECT_LISTE;
    }
}

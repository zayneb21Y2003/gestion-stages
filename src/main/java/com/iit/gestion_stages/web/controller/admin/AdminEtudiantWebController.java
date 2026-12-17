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
import com.iit.gestion_stages.service.IEtudiantService;
import com.iit.gestion_stages.web.form.EtudiantForm;

import jakarta.validation.Valid;

/**
 * CRUD des etudiants (administrateur).
 */
@Controller
@RequestMapping("/admin/etudiants")
public class AdminEtudiantWebController {

    private static final String VUE_LISTE = "admin/etudiants/liste";
    private static final String VUE_FORM = "admin/etudiants/form";
    private static final String REDIRECT_LISTE = "redirect:/admin/etudiants";

    private final IEtudiantService etudiantService;

    public AdminEtudiantWebController(IEtudiantService etudiantService) {
        this.etudiantService = etudiantService;
    }

    @GetMapping
    public String liste(Model model) {
        model.addAttribute("etudiants", etudiantService.findAll());
        return VUE_LISTE;
    }

    @GetMapping("/nouveau")
    public String nouveau(Model model) {
        model.addAttribute("etudiantForm", new EtudiantForm());
        return VUE_FORM;
    }

    @PostMapping
    public String creer(
            @Valid @ModelAttribute("etudiantForm") EtudiantForm form,
            BindingResult result,
            Model model,
            RedirectAttributes redirect) {

        form.setId(null);

        if (result.hasErrors()) {
            return VUE_FORM;
        }

        try {
            etudiantService.create(form.versEntite());
        } catch (BusinessException e) {
            model.addAttribute("erreurFormulaire", e.getMessage());
            return VUE_FORM;
        }

        redirect.addFlashAttribute("succes", "L'étudiant a été créé avec succès.");
        return REDIRECT_LISTE;
    }

    @GetMapping("/{id}/modifier")
    public String modifier(@PathVariable Long id, Model model) {
        model.addAttribute("etudiantForm",
                EtudiantForm.depuis(etudiantService.findById(id)));
        return VUE_FORM;
    }

    @PostMapping("/{id}")
    public String mettreAJour(
            @PathVariable Long id,
            @Valid @ModelAttribute("etudiantForm") EtudiantForm form,
            BindingResult result,
            Model model,
            RedirectAttributes redirect) {

        form.setId(id);

        if (result.hasErrors()) {
            return VUE_FORM;
        }

        try {
            etudiantService.update(id, form.versEntite());
        } catch (BusinessException e) {
            model.addAttribute("erreurFormulaire", e.getMessage());
            return VUE_FORM;
        }

        redirect.addFlashAttribute("succes", "L'étudiant a été modifié avec succès.");
        return REDIRECT_LISTE;
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id,
                            RedirectAttributes redirect) {

        try {
            etudiantService.delete(id);
            redirect.addFlashAttribute("succes", "L'étudiant a été supprimé.");
        } catch (BusinessException e) {
            redirect.addFlashAttribute("erreur", e.getMessage());
        }
        return REDIRECT_LISTE;
    }
}

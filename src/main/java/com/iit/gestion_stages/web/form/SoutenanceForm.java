package com.iit.gestion_stages.web.form;

import java.time.LocalDateTime;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;

public class SoutenanceForm {

    @NotNull(message = "La date de soutenance est obligatoire.")
    @Future(message = "La date de soutenance doit etre future.")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime dateSoutenance;

    // Constructeur vide
    public SoutenanceForm() {
    }

    // Constructeur avec date
    public SoutenanceForm(LocalDateTime dateSoutenance) {
        this.dateSoutenance = dateSoutenance;
    }

    // Getter
    public LocalDateTime getDateSoutenance() {
        return dateSoutenance;
    }

    // Setter
    public void setDateSoutenance(
            LocalDateTime dateSoutenance) {

        this.dateSoutenance = dateSoutenance;
    }
}
package com.congeplus.congesplus.dto;
import java.time.LocalDate;

import lombok.Data;

@Data
public class DemandeCongeRequest {
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private int id_type;
}

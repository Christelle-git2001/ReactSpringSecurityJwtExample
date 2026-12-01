package com.lacouf.rsbjwt.service.dto.utilisateur;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.lacouf.rsbjwt.model.Professeur;

import java.time.LocalDateTime;

public record ProfesseurDTO(
        long id,
        String firstName,
        String lastName,
        String email,
        String matricule,
        String phoneNumber,
        String department,
        int nombreEleveACharge,
        LocalDateTime previousLoginAt)
    implements UserDTO {

    public  static ProfesseurDTO of(Professeur professeur){
        return new ProfesseurDTO(
                professeur.getId(),
                professeur.getFirstName(),
                professeur.getLastName(),
                professeur.getEmail(),
                professeur.getMatricule(),
                professeur.getPhoneNumber(),
                professeur.getDepartment().getLabel(),
                professeur.getEtudiants().size(),
                professeur.getPreviousLoginAt()
        );
    }

    public static ProfesseurDTO of(Professeur professeur, int nombreEleveAChargeSessionActuelle) {
        return new ProfesseurDTO(
                professeur.getId(),
                professeur.getFirstName(),
                professeur.getLastName(),
                professeur.getEmail(),
                professeur.getMatricule(),
                professeur.getPhoneNumber(),
                professeur.getDepartment().getLabel(),
                nombreEleveAChargeSessionActuelle,
                professeur.getPreviousLoginAt()
        );
    }

    @Override
    @JsonProperty("role")
    public RoleDTO role() {
        return RoleDTO.PROFESSEUR;
    }

    public static ProfesseurDTO empty() {
        return new ProfesseurDTO(-1,null,null,null,
                null, null,null,0, null);
    }
}
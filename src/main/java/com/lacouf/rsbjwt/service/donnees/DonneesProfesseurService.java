package com.lacouf.rsbjwt.service.donnees;

import com.lacouf.rsbjwt.model.Etudiant;
import com.lacouf.rsbjwt.model.Professeur;
import com.lacouf.rsbjwt.service.SessionService;
import com.lacouf.rsbjwt.service.dto.session.SessionDTO;
import com.lacouf.rsbjwt.service.dto.utilisateur.EtudiantDTO;
import com.lacouf.rsbjwt.service.dto.utilisateur.ProfesseurDTO;
import com.lacouf.rsbjwt.repository.ProfesseurRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class DonneesProfesseurService {
    private final ProfesseurRepository professeurRepository;
    private final SessionService sessionService;
    private final DonneesEtudiantService donneesEtudiantService;

    public DonneesProfesseurService(ProfesseurRepository professeurRepository, SessionService sessionService, DonneesEtudiantService donneesEtudiantService) {
        this.professeurRepository = professeurRepository;
        this.sessionService = sessionService;
        this.donneesEtudiantService = donneesEtudiantService;
    }

    public List<ProfesseurDTO> obtenirProfesseurs() {
        return professeurRepository.findAll().stream()
                .map(this::getProfesseurAvecNombreEleveAChargeCetteSession)
                .toList();
    }

    public List<ProfesseurDTO> obtenirProfesseursSansEtudiants() {
        return professeurRepository.findByEtudiantsIsEmpty().stream().map(ProfesseurDTO::of).toList();
    }


    public Long compterMoyenneEtudiantParProfesseur() {
        List<Professeur> professeurs = professeurRepository.findAll();

        List<Professeur> professeursFiltre = filtrerListeParSessionActuelle(professeurs);
        if (professeursFiltre.isEmpty())
            return 0L;

        long nombreEleveTotal = professeursFiltre.stream()
                .mapToLong(p -> p.getEtudiants() != null ? getProfesseurAvecNombreEleveAChargeCetteSession(p).nombreEleveACharge() : 0L)
                .sum();

        return Math.round((double) nombreEleveTotal / professeursFiltre.size());
    }

    public Long countProfesseurInscritSessionActuelle() {
        List<Professeur> professeurs = professeurRepository.findAll();
        return (long) filtrerListeParSessionActuelle(professeurs).size();
    }

    public List<ProfesseurDTO> obtenirProfesseursAvecEtudiantsSessionActuelle() {
        List<Professeur> profsSessionActuelle = filtrerListeParSessionActuelle(professeurRepository.findAll());

        return profsSessionActuelle.stream()
                .map(this::getProfesseurAvecNombreEleveAChargeCetteSession)
                .filter(dto -> dto.nombreEleveACharge() > 0)
                .toList();
    }

    public List<ProfesseurDTO> obtenirProfesseursSansEtudiantsSessionActuelle() {
        List<Professeur> profsSessionActuelle = filtrerListeParSessionActuelle(professeurRepository.findAll());

        return profsSessionActuelle.stream()
                .map(this::getProfesseurAvecNombreEleveAChargeCetteSession)
                .filter(dto -> dto.nombreEleveACharge() <= 0)
                .toList();
    }

    public Long countProfesseurAvecEtudiantSessionActuelle() {
        return (long) obtenirProfesseursAvecEtudiantsSessionActuelle().size();
    }

    public Long countProfesseurSansEtudiantSessionActuelle() {
      return (long) obtenirProfesseursSansEtudiantsSessionActuelle().size();
    }

    private List<Professeur> filtrerListeParSessionActuelle(List<Professeur> professeurs){
        SessionDTO sessionDTO = sessionService.getSessionActuelle();
      return sessionService.filtrerUtilisateursParSession(professeurs,sessionDTO.saison(),sessionDTO.annee());
    }

    private ProfesseurDTO getProfesseurAvecNombreEleveAChargeCetteSession(Professeur professeur) {
        List<Etudiant> etudiants = professeur.getEtudiants() != null ? professeur.getEtudiants() : List.of();
        int nbEtudiantsSession = donneesEtudiantService.filtrerUtilisateurParSessionActuelle(etudiants).size();
        return ProfesseurDTO.of(professeur, nbEtudiantsSession);
    }
}
package com.lacouf.rsbjwt.presentation;

import com.lacouf.rsbjwt.exception.utilisateur.AucunGestionnaireTrouver;
import com.lacouf.rsbjwt.exception.utilisateur.EmployeurIntrouvable;
import com.lacouf.rsbjwt.exception.utilisateur.EtudiantIntrouvableException;
import com.lacouf.rsbjwt.model.*;
import com.lacouf.rsbjwt.model.Enum.Departement;
import com.lacouf.rsbjwt.model.Enum.Statut;
import com.lacouf.rsbjwt.repository.*;
import com.lacouf.rsbjwt.security.JwtTokenProvider;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.time.LocalDate;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:5173")
@Profile({"dev","test"})
public class DevAuthController {
    private final JwtTokenProvider jwtTokenProvider;
    private final GestionnaireRepository gestionnaireRepository;
    private final EtudiantRepository etudiantRepository;
    private final EmployeurRepository employeurRepository;
    private final OffreDeStageRepository offreDeStageRepository;
    private final ProfesseurRepository professeurRepository;

    public DevAuthController(JwtTokenProvider jwtTokenProvider, GestionnaireRepository gestionnaireRepository, EtudiantRepository etudiantRepository, EmployeurRepository employeurRepository, OffreDeStageRepository offreDeStageRepository, ProfesseurRepository professeurRepository){
        this.jwtTokenProvider = jwtTokenProvider;
        this.gestionnaireRepository = gestionnaireRepository;
        this.etudiantRepository = etudiantRepository;
        this.employeurRepository = employeurRepository;
        this.offreDeStageRepository = offreDeStageRepository;
        this.professeurRepository = professeurRepository;
    }

    @PostMapping("/login/gestionnaire")
    public ResponseEntity<String> devLoginGestionnaire() throws Exception {
        Gestionnaire gestionnaire = gestionnaireRepository.findAll()
                .stream()
                .findFirst()
                .orElseThrow(AucunGestionnaireTrouver::new);

        gestionnaire.setPreviousLoginAt(gestionnaire.getLastLoginAt());
        gestionnaire.setLastLoginAt(LocalDateTime.now());
        gestionnaireRepository.save(gestionnaire);

        Authentication auth = new UsernamePasswordAuthenticationToken(
                gestionnaire.getEmail(),
                null,
                gestionnaire.getAuthorities()
        );

        String token = jwtTokenProvider.generateToken(auth);

        return ResponseEntity.ok(token);
    }

    @PostMapping("/login/etudiant")
    public ResponseEntity<String> devLoginEtudiant() throws Exception {
        Etudiant etudiant = etudiantRepository.findByMatricule("6565656")
                .stream()
                .findFirst()
                .orElseThrow(EtudiantIntrouvableException::new);

        etudiant.setPreviousLoginAt(etudiant.getLastLoginAt());
        etudiant.setLastLoginAt(LocalDateTime.now());
        etudiantRepository.save(etudiant);

        Authentication auth = new UsernamePasswordAuthenticationToken(
                etudiant.getEmail(),
                null,
                etudiant.getAuthorities()
        );

        String token = jwtTokenProvider.generateToken(auth);

        return ResponseEntity.ok(token);
    }

    @PostMapping("/login/etudiant2")
    public ResponseEntity<String> devLoginEtudiant2() throws Exception {
        Etudiant etudiant = etudiantRepository.findByMatricule("1111111")
                .stream()
                .findFirst()
                .orElseThrow(EtudiantIntrouvableException::new);

        etudiant.setPreviousLoginAt(etudiant.getLastLoginAt());
        etudiant.setLastLoginAt(LocalDateTime.now());
        etudiantRepository.save(etudiant);

        Authentication auth = new UsernamePasswordAuthenticationToken(
                etudiant.getEmail(),
                null,
                etudiant.getAuthorities()
        );

        String token = jwtTokenProvider.generateToken(auth);

        return ResponseEntity.ok(token);
    }

    @PostMapping("/login/etudiant3")
    public ResponseEntity<String> devLoginEtudiant3() throws Exception {
        Etudiant etudiant = etudiantRepository.findByMatricule("2222222")
                .stream()
                .findFirst()
                .orElseThrow(EtudiantIntrouvableException::new);

        etudiant.setPreviousLoginAt(etudiant.getLastLoginAt());
        etudiant.setLastLoginAt(LocalDateTime.now());
        etudiantRepository.save(etudiant);

        Authentication auth = new UsernamePasswordAuthenticationToken(
                etudiant.getEmail(),
                null,
                etudiant.getAuthorities()
        );

        String token = jwtTokenProvider.generateToken(auth);

        return ResponseEntity.ok(token);
    }

    @PostMapping("/login/etudiant4")
    public ResponseEntity<String> devLoginEtudiant4() throws Exception {
        Etudiant etudiant = etudiantRepository.findByMatricule("4444444")
                .stream()
                .findFirst()
                .orElseThrow(EtudiantIntrouvableException::new);

        etudiant.setPreviousLoginAt(etudiant.getLastLoginAt());
        etudiant.setLastLoginAt(LocalDateTime.now());
        etudiantRepository.save(etudiant);

        Authentication auth = new UsernamePasswordAuthenticationToken(
                etudiant.getEmail(),
                null,
                etudiant.getAuthorities()
        );

        String token = jwtTokenProvider.generateToken(auth);

        return ResponseEntity.ok(token);
    }

    @PostMapping("/login/etudiant5")
    public ResponseEntity<String> devLoginEtudiant5() throws Exception {
        Etudiant etudiant = etudiantRepository.findByMatricule("1010101")
                .stream()
                .findFirst()
                .orElseThrow(EtudiantIntrouvableException::new);

        etudiant.setPreviousLoginAt(etudiant.getLastLoginAt());
        etudiant.setLastLoginAt(LocalDateTime.now());
        etudiantRepository.save(etudiant);

        Authentication auth = new UsernamePasswordAuthenticationToken(
                etudiant.getEmail(),
                null,
                etudiant.getAuthorities()
        );

        String token = jwtTokenProvider.generateToken(auth);

        return ResponseEntity.ok(token);
    }

    @PostMapping("/login/employeur")
    public ResponseEntity<String> devLoginEmployeur() throws Exception {
        Employeur employeur = employeurRepository.findAll()
                .stream()
                .findFirst()
                .orElseThrow(EmployeurIntrouvable::new);

        employeur.setPreviousLoginAt(employeur.getLastLoginAt());
        employeur.setLastLoginAt(LocalDateTime.now());
        employeurRepository.save(employeur);

        Authentication auth = new UsernamePasswordAuthenticationToken(
                employeur.getEmail(),
                null,
                employeur.getAuthorities()
        );

        String token = jwtTokenProvider.generateToken(auth);

        return ResponseEntity.ok(token);
    }

    @PostMapping("/login/professeur")
    public ResponseEntity<String> devLoginProfesseur() throws Exception {
        Professeur professeur = professeurRepository.findAll()
                .stream()
                .findFirst()
                .orElseThrow(EmployeurIntrouvable::new);

        professeur.setPreviousLoginAt(professeur.getLastLoginAt());
        professeur.setLastLoginAt(LocalDateTime.now());
        professeurRepository.save(professeur);

        Authentication auth = new UsernamePasswordAuthenticationToken(
                professeur.getEmail(),
                null,
                professeur.getAuthorities()
        );

        String token = jwtTokenProvider.generateToken(auth);

        return ResponseEntity.ok(token);
    }

    @PostMapping("/create/offre")
    public ResponseEntity<HttpStatus> devCreeOffre() throws EmployeurIntrouvable {
        Employeur employeur = employeurRepository.findAll()
                .stream()
                .findFirst()
                .orElseThrow(EmployeurIntrouvable::new);
        OffreDeStage offreDeStage = OffreDeStage.builder()
                .title("OffreDeStageGenerer")
                .description("Ce document est généré automatiquement")
                .salary(8.5)
                .domain(Departement.INFORMATIQUE)
                .startDate(LocalDate.now())
                .endDate(LocalDate.of(2026,12,25))
                .displayEndDate(LocalDate.now().plusDays(30))
                .statut(Statut.EN_ATTENTE)
                .employeur(employeur)
                .storagePath("uploads/offres/bff2f672-69d6-4959-8356-6babf160a15f.pdf")
                .fileName("Malinois_Inc_offer.pdf")
                .build();
        offreDeStageRepository.save(offreDeStage);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @PostMapping("/login/marc-disparu")
    public ResponseEntity<String> devLoginMarcDisparu() throws Exception {
        Etudiant etudiant = etudiantRepository.findByMatricule("9999999")
                .orElseThrow(EtudiantIntrouvableException::new);

        etudiant.setPreviousLoginAt(etudiant.getLastLoginAt());
        etudiant.setLastLoginAt(LocalDateTime.now());
        etudiantRepository.save(etudiant);

        Authentication auth = new UsernamePasswordAuthenticationToken(
                etudiant.getEmail(), null, etudiant.getAuthorities()
        );
        return ResponseEntity.ok(jwtTokenProvider.generateToken(auth));
    }

    @PostMapping("/login/charles-ancien")
    public ResponseEntity<String> devLoginCharlesAncien() throws Exception {
        Etudiant etudiant = etudiantRepository.findByMatricule("7777777")
                .orElseThrow(EtudiantIntrouvableException::new);

        etudiant.setPreviousLoginAt(etudiant.getLastLoginAt());
        etudiant.setLastLoginAt(LocalDateTime.now());
        etudiantRepository.save(etudiant);

        Authentication auth = new UsernamePasswordAuthenticationToken(
                etudiant.getEmail(), null, etudiant.getAuthorities()
        );
        return ResponseEntity.ok(jwtTokenProvider.generateToken(auth));
    }
}
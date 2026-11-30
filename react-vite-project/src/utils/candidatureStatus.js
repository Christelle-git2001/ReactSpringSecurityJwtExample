export const OPTIONS_STATUT_CANDIDATURE = [
    "SOUMISE",
    "RETENUE_POUR_ENTREVUE",
    "ENTREVUE_PLANIFIEE",
    "A_CONFIRMER",
    "ENTREVUE_CONFIRMEE",
    "EN_ATTENTE_REPONSE",
    "ENTREVUE_REFUSEE",
    "ACCEPTEE",
    "REFUSEE",
    "OFFRE_DECLINEE",
    "STAGE_TROUVE",
    "CONTRAT_CREE",
    "CONTRAT_SIGNE",
    "EVALUATION",
];

export function getCandidatureStatus(candidature, convocation) {
    if (candidature?.motifRefus === "stage.refused_by_student") return "OFFRE_DECLINEE";
    if (candidature?.statut === "CONTRAT_CREE" && candidature.contratSigne) return "CONTRAT_SIGNE";
    if (candidature?.statut === "ENTREVUE_PLANIFIEE") {
        if (convocation?.statut === "A_CONFIRMER") return "A_CONFIRMER";
        if (convocation?.statut === "CONFIRMEE") return "ENTREVUE_CONFIRMEE";
        if (convocation?.statut === "TERMINEE") return "EN_ATTENTE_REPONSE";
    }
    return candidature?.statut === "RETENUE_POUR_ENTREVUE" ? "SOUMISE" : candidature?.statut;
}
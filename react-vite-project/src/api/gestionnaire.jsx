import {fetchApi, fetchJson} from "./http.jsx";
import {json} from "../../.vite/deps/react-router-dom.js";


export async function getDepartements() {
    return await fetchJson("/gestionnaire/departement");
}

export async function getSecteursEmployeur() {
    return fetchJson("/gestionnaire/secteurEmployeur");
}

export async function getOffresEnAttente() {
    return fetchJson("/gestionnaire/offres", {
        method: "GET",
    });
}

export async function getToutesLesOffres() {
    return fetchJson("/gestionnaire/offres/toutes", {
        method: "GET",
    });
}

export async function approuverOffre(id) {
    return fetchJson(`/gestionnaire/offres/${id}/approuver`, {
        method: "PUT",
    });
}

export async function refuserOffre(id, commentText) {
    return fetchJson(`/gestionnaire/offres/${id}/refuser`, {
        method: "PUT",
        headers: {
            "Content-Type": "application/json",
        },
        body: JSON.stringify({
            rejectionComment: commentText
        }),
    });
}


export async function getCvsEnAttente() {
    return fetchJson("/gestionnaire/cvs/attente");
}

export async function getTousLesCvs() {
    return fetchJson("/gestionnaire/cvs");
}

export function obtenirCvGestionnaire(apiPath) {
    return fetchJson(apiPath);
}

export function obtenirOffreGestionnaire(apiPath) {
    return fetchJson(apiPath,
        {method: "GET"});
}

export async function approuverCv(id) {
    return fetchJson(`/gestionnaire/cv/${id}/approuver`, {
        method: "PUT",
    });
}

export async function refuserCv(id, commentText) {
    return fetchJson(`/gestionnaire/cv/${id}/refuser`, {
        method: "PUT",
        headers: {
            "Content-Type": "application/json",
        },
        body: JSON.stringify({
            rejectionComment : commentText
        }),
    });
}

export async function obtenirCvPDFGestionnaire(id) {
    return fetchApi(`/gestionnaire/cv/${id}/download`, {
        method: "GET",
    });
}

export async function creerOffreCibleeGestionnaire(dto, file) {
    const formData = new FormData();

    formData.append(
        "offre",
        new Blob([JSON.stringify(dto)], { type: "application/json" })
    );

    if (file) {
        formData.append("file", file);
    }

    return fetchJson("/gestionnaire/offres", {
        method: "POST",
        body: formData,
    });
}

export async function getEmployeurs() {
    return fetchJson("/gestionnaire/employeurs", {
        method: "GET",
    });
}

export async function getEtudiants() {
    return fetchJson("/gestionnaire/etudiants", {
        method: "GET",
    });
}

export async function getProfesseurs(){
    return fetchJson("/gestionnaire/professeurs",
        {method : "GET"
        });
}

export async function assignStudentToTeacher(etudiantIds,teacherId){
    if (!teacherId || !etudiantIds || etudiantIds.length === 0) {
        return;
    }
    return fetchJson("/gestionnaire/etudiant/" + teacherId,
        {
            method : "PUT",
            body: JSON.stringify({ etudiantIds })
        })
}

export async function demarrerProcessusDeSignatureDeContrat(candidatureId) {
    return fetchJson(`/gestionnaire/candidatures/${candidatureId}/contrat`, {
        method: "POST",
    });
}

export async function getCandidaturesByStatus(status) {
    return fetchJson(`/gestionnaire/candidatures/${status}`, {
        method: "GET",
    });
}

export async function getContratByCandidatureId(candidatureId) {
    return fetchJson(`/gestionnaire/candidatures/${candidatureId}/contrat`, {
        method: "GET",
    });
}

export async function getEntrevueByCandidatureId(candidatureId) {
    return fetchJson(`/gestionnaire/candidatures/${candidatureId}/entrevue`, {
        method: "GET",
    });
}

export async function signerContratGestionnaire(contratId, motDePasse) {
    return fetchJson(`/gestionnaire/contrats/${contratId}/signature`, {
        method: "PUT",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify({ motDePasse })
    });
}
export async function rappelerSignatureContrat(contratId) {
    return fetchJson(`/gestionnaire/contrats/${contratId}/rappel-signature`, { method: "POST" });
}

export async function getMetric(){
    return fetchJson('/gestionnaire/metric', {
        method : "GET"
    })
}

export async function obtenirDonneesMetrique(endpoint) {
    return fetchJson(endpoint, {
        method: "GET"
    });
}

import { fetchJson } from "./http.jsx";

export function inscrireProfesseur(professeur) {
    return fetchJson("/professeur/inscription", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(professeur)
    });
}

export function getEtudiants(){
    return fetchJson("/professeur/etudiants", {
        method : "GET"
    })
}

export function getCandidatureParEtudidant(etudiantId){
    return fetchJson("/professeur/etudiants/" + etudiantId + "/candidatures", {
        method : "GET"
    }
    )
}

export function getResumeOffre(offreId){
    return fetchJson("/professeur/offre/" + offreId,
        {
            method:"GET"
        })
}

export async function soumettreEvaluationMilieuStage(evaluation) {
    return fetchJson("/professeur/evaluation/stage", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(evaluation),
    });
}

export async function obtenirEvaluationMilieuStagePDF(candidatureId, langue = "fr") {
    const token = localStorage.getItem("token");
    const headers = {};

    if (token) {
        headers["Authorization"] = `Bearer ${token}`;
    }

    const reponse = await fetch(
        `http://localhost:8080/professeur/evaluation/stage/${candidatureId}/download?langue=${langue}`,
        {
            method: "GET",
            headers: headers,
        }
    );

    if (!reponse.ok) throw new Error("error.generic");
    return URL.createObjectURL(await reponse.blob());
}

export async function evaluationMilieuStageExiste(candidatureId) {
    return fetchJson(`/professeur/evaluation/stage/${candidatureId}/existe`, { method: "GET" });
}

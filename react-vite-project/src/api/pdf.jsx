import { fetchApi } from "./http.jsx";

export async function obtenirContratPDF(contratId, langue = "fr") {
    return fetchApi(`/pdf/contrat/${contratId}?langue=${langue}`, {
        method: "GET",
    });
}

export async function obtenirEvaluationStagiairePDF(candidatureId, langue = "fr") {
    return fetchApi(`/pdf/evaluation/etudiant/${candidatureId}?langue=${langue}`, {
        method: "GET",
    });
}

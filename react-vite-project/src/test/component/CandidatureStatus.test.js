import { getCandidatureStatus, OPTIONS_STATUT_CANDIDATURE } from "../../utils/candidatureStatus.js";
import { getStatusConfig, STATUTS_CANDIDATURE } from "../../utils/getStatusConfig.jsx";

describe("statuts de candidature", () => {
    it.each(OPTIONS_STATUT_CANDIDATURE)("fournit un libellé et un style pour %s", (status) => {
        const config = getStatusConfig(status, (key) => key, "candidature");

        expect(config.label).toBeTruthy();
        expect(config.className).not.toBe("badge-neutral");
    });

    it("inclut les statuts utilisés par les filtres", () => {
        expect(STATUTS_CANDIDATURE.every((status) => OPTIONS_STATUT_CANDIDATURE.includes(status))).toBe(true);
    });

    it("normalise les décisions d'entrevue, de stage et de contrat", () => {
        expect(getCandidatureStatus(
            { statut: "ENTREVUE_PLANIFIEE" },
            { statut: "CONFIRMEE" }
        )).toBe("ENTREVUE_CONFIRMEE");
        expect(getCandidatureStatus(
            { statut: "ENTREVUE_PLANIFIEE" },
            { statut: "TERMINEE" }
        )).toBe("EN_ATTENTE_REPONSE");
        expect(getCandidatureStatus(
            { statut: "CONTRAT_CREE", contratSigne: true }
        )).toBe("CONTRAT_SIGNE");
        expect(getCandidatureStatus(
            { statut: "REFUSEE", motifRefus: "stage.refused_by_student" }
        )).toBe("OFFRE_DECLINEE");
    });
});

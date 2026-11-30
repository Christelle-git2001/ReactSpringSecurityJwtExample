import React, { useState, useEffect } from "react";
import { useLocation } from "react-router-dom";
import { useTranslation } from "react-i18next";
import AddEntrevue from "./AddEntrevue.jsx";
import Agenda from "./Agenda";
import {
    getCandidaturesEmployeur,
    PlanifierEntrevue,
    getEntrevuesEmployeur
} from "../../api/employeur.jsx";

function GestionEntrevue() {
    const { t } = useTranslation();
    const location = useLocation();
    const preselectedCandidatureId = location.state?.selectedCandidatureId;
    const [selectedDate, setSelectedDate] = useState("");

    const [candidaturesList, setCandidaturesList] = useState([]);
    const [entrevuesList, setEntrevuesList] = useState([]);
    const [loading, setLoading] = useState(true);

    const mapEntrevueDtoToUi = (dto, candidatureAssociee = null) => {
        const [datePart, timePart] = (dto.dateHeureEntrevue || "").split("T");
        const candidatureCompleteFinal = candidatureAssociee || {
            id: dto.candidatureId,
            etudiantFirstName: dto.etudiantFirstName,
            etudiantLastName: dto.etudiantLastName,
            offreTitle: dto.offreTitle,
            employeurBusinessName: dto.employeur?.businessName || null,
            statut: dto.statutCandidature || "RETENUE_POUR_ENTREVUE",
            offreId: null,
            cvId: null
        };

        return {
            id: dto.id,
            statut: dto.statut,
            candidatureId: dto.candidatureId,
            candidatNom: dto.etudiantFirstName || dto.etudiantLastName
                ? `${dto.etudiantFirstName || ""} ${dto.etudiantLastName || ""}`.trim()
                : t("candidature.student_unknown"),
            posteTitre: dto.offreTitle || t("candidature.offer_unknown"),
            date: datePart || "",
            heure: timePart ? timePart.substring(0, 5) : "00:00",
            duree: dto.duree || 30,
            mode: dto.format || "EN_LIGNE",
            decision: dto.statutCandidature ?? null,
            candidatureComplete: candidatureCompleteFinal
        };
    };

    useEffect(() => {
        setLoading(true);
        Promise.all([
            getCandidaturesEmployeur(),
            getEntrevuesEmployeur()
        ])
            .then(([candidaturesData, entrevuesData]) => {
                const candidatures = candidaturesData || [];
                setCandidaturesList(candidatures.filter(c => c.statut === "RETENUE_POUR_ENTREVUE"));

                const maintenant = Date.now();
                const formattedEntrevues = (entrevuesData || [])
                    .filter((dto) => {
                        if (!["A_CONFIRMER", "CONFIRMEE"].includes(dto.statut)) return false;
                        const dateEntrevue = new Date(dto.dateHeureEntrevue).getTime();
                        return !Number.isNaN(dateEntrevue) && dateEntrevue >= maintenant;
                    })
                    .map((dto) => {
                        const candidatureAssociee = candidatures.find(
                            (c) => String(c.id) === String(dto.candidatureId)
                        );
                        return mapEntrevueDtoToUi(dto, candidatureAssociee);
                    });

                setEntrevuesList(formattedEntrevues);
            })
            .catch((err) => {
                console.error("Erreur lors du chargement des entrevues et candidatures:", err);
            })
            .finally(() => {
                setLoading(false);
            });
    }, []);

    const handleAddEntrevue = async (entrevueDTO) => {
        try {
            const nouvelleEntrevueCreee = await PlanifierEntrevue(entrevueDTO);
            const candidatureInfo = candidaturesList.find(
                (c) => String(c.id) === String(entrevueDTO.candidatureId)
            );

            const entrevuePourAgenda = mapEntrevueDtoToUi(
                {
                    ...nouvelleEntrevueCreee,
                    etudiantFirstName: candidatureInfo?.etudiantFirstName,
                    etudiantLastName: candidatureInfo?.etudiantLastName,
                    offreTitle: candidatureInfo?.offreTitle,
                },
                candidatureInfo
            );

            setEntrevuesList((prev) => [...prev, entrevuePourAgenda]);
            setCandidaturesList((prev) =>
                prev.filter((c) => String(c.id) !== String(entrevueDTO.candidatureId))
            );
        } catch (error) {
            console.error("Erreur lors de la création de l'entrevue:", error);
            throw error;
        }
    };

    const handleDecision = (entrevueId, decision) => {
        setEntrevuesList((prev) =>
            prev.map((e) => (e.id === entrevueId ? { ...e, decision } : e))
        );
    };

    return (
        <div>
            <div className="flex flex-col gap-1 text-start p-4">
                <h1 className="text-2xl font-bold text-[#043462] flex items-start gap-2">
                    {t("gestion_entrevue.title")}
                </h1>
                <p className="text-sm text-gray-500">
                    {t("gestion_entrevue.subtitle")}
                </p>
            </div>

            <div className="w-full min-h-full p-4 md:p-8 flex flex-col gap-10 items-center">
                <div className="flex flex-col lg:flex-row gap-10 xl:gap-14 w-full max-w-[1400px] justify-center lg:items-start">
                    <div className="w-full lg:w-[600px] lg:h-fit lg:sticky lg:top-6 shrink-0">
                        <AddEntrevue
                            candidatures={candidaturesList}
                            initialCandidatureId={preselectedCandidatureId}
                            onSave={handleAddEntrevue}
                        />
                    </div>
                    <div className="w-full lg:w-[650px]">
                        {loading ? (
                            <div className="flex items-center justify-center p-12 bg-white rounded-2xl border border-gray-200">
                                <span className="loading loading-spinner loading-md text-[#043462]" />
                            </div>
                        ) : (
                            <Agenda
                                entrevuesList={entrevuesList}
                                candidaturesList={candidaturesList}
                                selectedDate={selectedDate}
                                onDateSelect={setSelectedDate}
                                onDecision={handleDecision}
                            />
                        )}
                    </div>

                </div>
            </div>
        </div>
    );
}

export default GestionEntrevue;

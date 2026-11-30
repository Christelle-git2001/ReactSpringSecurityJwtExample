import { Suspense, useCallback, useEffect, useRef, useState } from "react";
import ListItem from "../../component/Design/Lists/ListItem.jsx";
import ExpandableList from "../../component/Design/Lists/ExpandableList.jsx";
import { getStatusConfig } from "../../utils/getStatusConfig.jsx";
import {
    getResumeOffre,
    soumettreEvaluationMilieuStage,
    obtenirEvaluationMilieuStagePDF,
    evaluationMilieuStageExiste,
} from "../../api/professeur.jsx";
import { versDto } from "../../utils/evaluationMilieuMapper.js";
import { useTranslation } from "react-i18next";
import { useNavigate } from "react-router-dom";
import { formaterDate } from "../../utils/cvFormatters.jsx";
import EvaluationMilieuStage from "../../component/Evaluation/EvaluationMilieuStage.jsx";
import { PDFContent } from "../../component/PDF/PDFVisioneuse.jsx";
import { HiEye } from "react-icons/hi";
import { MdRateReview } from "react-icons/md";

const STATUTS_EVALUABLES = ["CONTRAT_CREE"];

const ShowEtudiantEntrevue = ({ etudiant, candidatures, filtreText, filtreButton }) => {
    const navigate = useNavigate();
    const { t, i18n } = useTranslation();

    const [evaluationOuverte, setEvaluationOuverte] = useState(null);
    const [evaluees, setEvaluees] = useState(() => new Set());
    const [chargementId, setChargementId] = useState(null);
    const [erreur, setErreur] = useState(false);

    const [evaluationPdf, setEvaluationPdf] = useState(null);
    const [isEvaluationLoading, setIsEvaluationLoading] = useState(false);
    const [evaluationError, setEvaluationError] = useState(false);
    const [scrollVersEvaluation, setScrollVersEvaluation] = useState(false);
    const evaluationRef = useRef(null);

    useEffect(() => () => { if (evaluationPdf?.url) URL.revokeObjectURL(evaluationPdf.url); }, [evaluationPdf?.url]);

    useEffect(() => {
        if (!scrollVersEvaluation || isEvaluationLoading) return;
        evaluationRef.current?.scrollIntoView?.({ behavior: "smooth", block: "start" });
        setScrollVersEvaluation(false);
    }, [scrollVersEvaluation, isEvaluationLoading]);

    const chargerEvaluationPdf = useCallback(async (candidature, defiler = false) => {
        setIsEvaluationLoading(true);
        setEvaluationError(false);
        if (defiler) setScrollVersEvaluation(true);
        try {
            const langue = (i18n.language || "fr").slice(0, 2);
            const url = await obtenirEvaluationMilieuStagePDF(candidature.id, langue);
            setEvaluationPdf({ url, candidature });
        } catch (e) {
            console.error("Erreur lors du chargement du PDF de l'évaluation :", e);
            setEvaluationPdf(null);
            setEvaluationError(true);
        } finally {
            setIsEvaluationLoading(false);
        }
    }, [i18n.language]);

    useEffect(() => {
        let actif = true;
        const aVerifier = (candidatures ?? []).filter(c => STATUTS_EVALUABLES.includes(c.statut));
        if (aVerifier.length === 0) return;

        Promise.all(aVerifier.map(c =>
            evaluationMilieuStageExiste(c.id).then(existe => (existe ? c : null)).catch(() => null)
        )).then(resultats => {
            if (!actif) return;
            const dejaEvaluees = resultats.filter(Boolean);
            setEvaluees(new Set(dejaEvaluees.map(c => c.id)));
            if (dejaEvaluees.length > 0) chargerEvaluationPdf(dejaEvaluees[0]);
        });

        return () => { actif = false; };
    }, [candidatures, chargerEvaluationPdf]);

    const voirResumeOffre = async (offreID) => {
        if (!offreID) return;
        try {
            const resumeOffre = await getResumeOffre(offreID);
            navigate("/professeur/resumeOffre", { state: { resumeOffre, etudiant, candidatures } });
        } catch (e) {
            console.error(t("error.generic"));
        }
    };

    const ouvrirEvaluation = async (candidature) => {
        setErreur(false);
        setChargementId(candidature.id);
        try {
            const resumeOffre = await getResumeOffre(candidature.offreId);
            setEvaluationOuverte({ candidature, resumeOffre });
        } catch (e) {
            setErreur(true);
        } finally {
            setChargementId(null);
        }
    };

    const filteredCandidature = filtreButton.itemsFiltres.filter((c) => {
        if (!filtreButton.selectedStatus || filtreButton.selectedStatus === "TOUS") return true;
        return c.statut === filtreButton.selectedStatus;
    });

    const getSortedAndFilteredCandidatures = (candidatures, filtreText) => {
        const STATUTS_PRIORITAIRES = ["EN_ATTENTE_DE_SIGNATURE", "CONTRAT_CREE"];

        return candidatures
            .filter((c) =>
                Object.values(c).some((valeur) =>
                    String(valeur).toLowerCase().includes(String(filtreText).toLowerCase())
                )
            )
            .sort((a, b) => {
                const aPrioritaire = STATUTS_PRIORITAIRES.includes(a.statut);
                const bPrioritaire = STATUTS_PRIORITAIRES.includes(b.statut);
                if (aPrioritaire && !bPrioritaire) return -1;
                if (!aPrioritaire && bPrioritaire) return 1;
                return 0;
            });
    };

    return (
        <>
            <h2 className="text-center text-xl font-semibold mb-5">
                {t("etudiant.card_professeur.candidatures_etudiant_titre", {
                    prenom: etudiant?.firstName,
                    nom: etudiant?.lastName
                })}
            </h2>

            {erreur && (
                <p role="alert" className="mb-3 rounded-xl border border-red-300 bg-red-100 px-4 py-3 text-sm text-red-700">
                    {t("error.generic")}
                </p>
            )}

            <ExpandableList
                items={getSortedAndFilteredCandidatures(filteredCandidature, filtreText)}
                limit={candidatures.length}
                renderItem={(candidature) => {
                    const statutCandidature = getStatusConfig(candidature.statut, t, "candidature");
                    const peutEvaluer = STATUTS_EVALUABLES.includes(candidature.statut) && !evaluees.has(candidature.id);

                    return (
                        <ListItem
                            onClick={() => voirResumeOffre(candidature.offreId)}
                            actionClassName="bg-[#043462] text-white hover:bg-[#03284d]"
                            actionLabel={t("etudiant.card_professeur.voir_detail")}
                            actionIcon={<HiEye className="size-4 shrink-0" aria-hidden="true" />}
                            secondaryAction={peutEvaluer ? {
                                label: t("actions.evaluate_site"),
                                icon: <MdRateReview className="size-4 shrink-0" aria-hidden="true" />,
                                onClick: () => ouvrirEvaluation(candidature),
                                disabled: chargementId === candidature.id,
                                className: "bg-[#00CCCB] text-[#043462] hover:bg-[#00b3b2]",
                            } : null}
                            badge={statutCandidature.label}
                            badgeClassName={statutCandidature.className + " text-sm"}
                            detailRows={[
                                { label: t("etudiant.card_professeur.employeur"), value: candidature.employeurBusinessName },
                                { label: t("etudiant.card_professeur.poste"), value: candidature.offreTitle },
                                { label: t("etudiant.card_professeur.date_application"), value: formaterDate(candidature.dateCandidature) }
                            ]}
                        />
                    );
                }}
            />

            {(evaluationPdf || isEvaluationLoading || evaluationError) && (
                <div className="w-full mt-6" ref={evaluationRef}>
                    <div className="collapse collapse-arrow bg-transparent">
                        <input type="checkbox" className="peer" defaultChecked />

                        <div className="collapse-title text-xl font-bold text-[#043462] px-0">
                            <span>{t("evaluation_milieu.title")}</span>
                            {evaluationPdf?.candidature && (
                                <span className="block text-sm font-medium text-gray-600">
                                    {evaluationPdf.candidature.employeurBusinessName} — {evaluationPdf.candidature.offreTitle}
                                </span>
                            )}
                        </div>

                        <div className="collapse-content transition-all duration-300 ease-in-out px-0">
                            <div className="w-full bg-white p-4 rounded-xl shadow-md border border-gray-100">
                                {isEvaluationLoading ? (
                                    <div className="flex items-center justify-center p-12 bg-gray-50 rounded-xl">
                                        <span className="loading loading-spinner loading-md text-[#043462]" />
                                    </div>
                                ) : evaluationPdf?.url ? (
                                    <Suspense fallback={<div className="p-4 text-center">...</div>}>
                                        <PDFContent cvUrlAAffiche={evaluationPdf.url} enablePageScroll={true} />
                                    </Suspense>
                                ) : evaluationError ? (
                                    <p role="alert" className="text-xs text-red-700 p-6 bg-red-50 rounded-xl text-center">
                                        {t("error.generic")}
                                    </p>
                                ) : null}
                            </div>
                        </div>
                    </div>
                </div>
            )}

            {evaluationOuverte && (
                <EvaluationMilieuStage
                    etudiant={etudiant}
                    employeur={evaluationOuverte.resumeOffre?.employeurDTO}
                    offre={evaluationOuverte.resumeOffre}
                    onSubmit={(form) => soumettreEvaluationMilieuStage(versDto(form, evaluationOuverte.candidature.id))}
                    onClose={() => setEvaluationOuverte(null)}
                    onSuccess={() => {
                        const candidature = evaluationOuverte.candidature;
                        setEvaluees(prev => new Set(prev).add(candidature.id));
                        setEvaluationOuverte(null);
                        chargerEvaluationPdf(candidature, true);
                    }}
                />
            )}
        </>
    );
};

export default ShowEtudiantEntrevue;
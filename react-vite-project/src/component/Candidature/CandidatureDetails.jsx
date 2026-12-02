import React, { useState, useEffect, useRef, useCallback, Suspense } from "react";
import { useTranslation } from "react-i18next";
import { useLocation } from "react-router-dom";
import { obtenirCvPDFGestionnaire } from "../../api/gestionnaire.jsx";
import { obtenirConvocationEmployeur } from "../../api/employeur.jsx";
import { obtenirEvaluationStagiairePDF } from "../../api/pdf.jsx";
import { PDFContent } from "../PDF/PDFVisioneuse.jsx";
import PdfActionButtons from "../PDF/PdfActionButtons.jsx";
import { declencherTelechargement } from "../../utils/filesUtils.jsx";
import { statutCandidatureEmployeur } from "../../utils/candidatureActions.js";
import CandidatureTimeline from "./CandidatureTimeline.jsx";
import NextAction from "./NextAction.jsx";
import {useContrat} from "../hook/useContrat.jsx";
import {Role} from "../../enum/Role.jsx"
import { verifierDisponibiliteEvaluation } from "../../utils/evaluationStagiaire.jsx";
import { marquerNotificationsContratCommeLues } from "../../api/notification.jsx";
import { useNotificationTrigger } from "../Notification/UtilNotification.jsx";

function CandidatureDetails({ candidature: candidatureProp, offer: offerProp, user }) {
    const triggerNotifications = useNotificationTrigger(state => state.triggerRefresh);
    const location = useLocation();
    const { t, i18n } = useTranslation();

    const candidatureSource = candidatureProp || location.state?.candidature;
    const [decision, setDecision] = useState(null);
    useEffect(() => { setDecision(null); }, [candidatureSource?.id]);
    const decisionActuelle = decision?.id === candidatureSource?.id ? decision : null;
    const candidature = decisionActuelle ? { ...candidatureSource, ...decisionActuelle } : candidatureSource;
    const offer = offerProp || location.state?.offer || candidature?.offre;
    const retour = location.state?.from || "/employeur";

    const [pdfBlobUrl, setPdfBlobUrl] = useState(null);
    const [isPdfLoading, setIsPdfLoading] = useState(true);
    const [evaluationPdfBlobUrl, setEvaluationPdfBlobUrl] = useState(null);
    const [isEvaluationLoading, setIsEvaluationLoading] = useState(false);
    const [evaluationError, setEvaluationError] = useState(false);
    const [evaluationSoumise, setEvaluationSoumise] = useState(false);
    const [scrollVersEvaluation, setScrollVersEvaluation] = useState(false);
    const [scrollVersContrat, setScrollVersContrat] = useState(false);
    const [evaluationDisponiblePourTest, setEvaluationDisponiblePourTest] = useState(false);
    const evaluationRef = useRef(null);
    const contratRef = useRef(null);


    const cvId = candidature?.cvId;
    const candidatureId = candidature?.id;
    const [statutEntrevue, setStatutEntrevue] = useState(null);
    const [erreurEntrevue, setErreurEntrevue] = useState(false);

    useEffect(() => {
        if (!candidatureId || candidature?.statut !== "ENTREVUE_PLANIFIEE") return;
        let actif = true;
        setStatutEntrevue(null);
        setErreurEntrevue(false);
        obtenirConvocationEmployeur(candidatureId)
            .then(entrevue => { if (actif) setStatutEntrevue(entrevue.statut); })
            .catch(() => { if (actif) setErreurEntrevue(true); });
        return () => { actif = false; };
    }, [candidatureId, candidature?.statut]);

    const {
        contrat,
        contratPdfBlobUrl,
        hasContrat,
        isContratLoading,
        error,
        rechargerContrat
    } = useContrat(candidatureId,candidature.statut);

    const chargerEvaluationPdf = useCallback(async (defilerVersEvaluation = false) => {
        if (!candidatureId) return;

        setIsEvaluationLoading(true);
        setEvaluationError(false);
        try {
            const response = await obtenirEvaluationStagiairePDF(candidatureId, i18n.language || "fr");
            const blob = await response.blob();
            setEvaluationPdfBlobUrl(URL.createObjectURL(blob));
            setEvaluationSoumise(true);
            if (defilerVersEvaluation) setScrollVersEvaluation(true);
        } catch (err) {
            if (err?.status !== 404) {
                console.error("Erreur lors du chargement du PDF de l'évaluation:", err);
                setEvaluationError(true);
            } else {
                setEvaluationPdfBlobUrl(null);
            }
        } finally {
            setIsEvaluationLoading(false);
        }
    }, [candidatureId, i18n.language]);

    const evaluationEstDisponible = evaluationDisponiblePourTest || verifierDisponibiliteEvaluation(offer?.endDate);

    useEffect(() => {
        setEvaluationDisponiblePourTest(false);
        setEvaluationSoumise(false);
    }, [candidatureId]);

    useEffect(() => {
        if (candidature?.statut === "CONTRAT_CREE" && evaluationEstDisponible) {
            chargerEvaluationPdf();
        }
    }, [candidature?.statut, evaluationEstDisponible, chargerEvaluationPdf]);

    useEffect(() => {
        if (!scrollVersEvaluation || !evaluationPdfBlobUrl) return;
        evaluationRef.current?.scrollIntoView?.({ behavior: "smooth", block: "start" });
        setScrollVersEvaluation(false);
    }, [scrollVersEvaluation, evaluationPdfBlobUrl]);

    useEffect(() => {
        if (!scrollVersContrat || !contrat?.dateSignatureEmployeur) return;
        contratRef.current?.scrollIntoView?.({ behavior: "smooth", block: "start" });
        setScrollVersContrat(false);
    }, [scrollVersContrat, contrat?.dateSignatureEmployeur]);

    useEffect(() => () => {
        if (evaluationPdfBlobUrl) URL.revokeObjectURL(evaluationPdfBlobUrl);
    }, [evaluationPdfBlobUrl]);

    useEffect(() => {
        if (!contrat?.dateSignatureEmployeur || !user?.id || !candidatureId) return;
        marquerNotificationsContratCommeLues(user.id, candidatureId)
            .then(nombre => { if (nombre > 0) triggerNotifications(); })
            .catch(console.error);
    }, [contrat?.dateSignatureEmployeur, user?.id, candidatureId, triggerNotifications]);

    useEffect(() => {
        let isMounted = true;

        if (cvId) {
            setIsPdfLoading(true);
            obtenirCvPDFGestionnaire(cvId)
                .then(async (res) => {
                    if (!isMounted) return;

                    if (res && res.ok) {
                        const blob = await res.blob();
                        if (isMounted) {
                            setPdfBlobUrl(URL.createObjectURL(blob));
                        }
                    } else {
                        console.error("Erreur lors de la récupération du PDF de la candidature");
                    }
                })
                .catch((err) => {
                    console.error("Erreur lors du chargement du CV:", err);
                })
                .finally(() => {
                    if (isMounted) setIsPdfLoading(false);
                });
        }

        return () => {
            isMounted = false;
            if (pdfBlobUrl) {
                URL.revokeObjectURL(pdfBlobUrl);
            }
        };
    }, [cvId]);



    const getStudentName = () => {
        if (candidature?.etudiantFirstName || candidature?.etudiantLastName) {
            return `${candidature.etudiantFirstName || ""} ${candidature.etudiantLastName || ""}`.trim();
        }
        return t("candidature.student_unknown");
    };

    return (
        <>
            {error && (
                <div className="bg-red-500 p-5 font-bold text-center">
                    {error}
                </div>
            )}
            <div className="flex flex-col gap-1 mx-6 mt-3">
                <h2 className="text-2xl font-bold text-[#043462]">
                    {t("candidature.details_title")}
                </h2>
                {candidature && (
                    <div className="flex flex-wrap items-center gap-1.5 text-sm text-gray-600 font-medium">
                        <span>{getStudentName()}</span>
                        <span>—</span>
                        <span>{candidature?.offreTitle || offer?.title || t("candidature.offer_unknown")}</span>
                    </div>
                )}
            </div>
            {candidature && (
                <CandidatureTimeline
                    fitContainer
                    statut={statutCandidatureEmployeur(candidature)}
                    statutReel={candidature.statut}
                    libelleStageDecline={t("employeur.candidatureStatus.OFFRE_DECLINEE")}
                    statutEntrevue={decisionActuelle?.statutEntrevue ?? statutEntrevue}
                    motifRefus={candidature.motifRefus}
                    regrouperEntrevue
                    afficherEvaluation
                    evaluationSoumise={evaluationSoumise}
                    evaluationDisponible={candidature.statut === "CONTRAT_CREE" && evaluationEstDisponible}
                />
            )}
            {erreurEntrevue && <p role="alert" className="mx-6 text-sm text-red-700">{t("error.generic")}</p>}

            <div className="px-6 pb-6 pt-2 flex flex-col gap-6 max-w-5xl mx-auto w-full">
                <NextAction
                    key={candidatureSource?.id}
                    role={Role.EMPLOYEUR}
                    candidature={candidature}
                    statutEntrevue={decisionActuelle?.statutEntrevue ?? statutEntrevue}
                    contrat={contrat}
                    offer={offer}
                    retourPath={retour}
                    onProcessChange={resultat => setDecision({ ...resultat, id: candidatureSource.id })}
                    onEvaluationSubmitted={() => {
                        setEvaluationSoumise(true);
                        chargerEvaluationPdf(true);
                    }}
                    evaluationDejaSoumise={evaluationSoumise}
                    evaluationEnChargement={isEvaluationLoading}
                    evaluationDisponible={evaluationEstDisponible}
                    evaluationDisponiblePourTest={evaluationDisponiblePourTest}
                    onActiverDisponibiliteEvaluationPourTest={() => setEvaluationDisponiblePourTest(true)}
                    onSignatureSuccess={async () => {
                        await rechargerContrat();
                        setScrollVersContrat(true);
                    }}
                />

                <div className="w-full mt-2">
                    <div className="collapse collapse-arrow bg-transparent">
                        <input type="checkbox" className="peer" defaultChecked />

                        <div className="collapse-title flex flex-wrap items-center justify-between gap-3 text-xl font-bold text-[#043462] pl-0 pr-10">
                            <span>{t("process.cv_view_title")}</span>
                            <PdfActionButtons showView={false} variant="card" ghost className="relative z-20"
                                disabled={isPdfLoading || !pdfBlobUrl}
                                onDownload={() => declencherTelechargement(pdfBlobUrl, `cv-${candidatureId}.pdf`)} />
                        </div>

                        <div className="collapse-content transition-all duration-300 ease-in-out px-0">
                            <div className="w-full bg-white p-4 rounded-xl shadow-md border border-gray-100">
                                {isPdfLoading ? (
                                    <div className="flex items-center justify-center p-12 bg-gray-50 rounded-xl">
                                        <span className="loading loading-spinner loading-md text-[#043462]" />
                                    </div>
                                ) : pdfBlobUrl ? (
                                    <Suspense fallback={<div className="p-4 text-center">...</div>}>
                                        <PDFContent cvUrlAAffiche={pdfBlobUrl} enablePageScroll={true} />
                                    </Suspense>
                                ) : (
                                    <p className="text-xs text-gray-500 italic p-6 bg-gray-50 rounded-xl text-center">
                                        {t("offre.document_error")}
                                    </p>
                                )}
                            </div>
                        </div>
                    </div>
                </div>

                {hasContrat && (
                    <div className="w-full" ref={contratRef}>
                        <div className="collapse collapse-arrow bg-transparent">
                            <input type="checkbox" className="peer" defaultChecked />

                            <div className="collapse-title flex flex-wrap items-center justify-between gap-3 text-xl font-bold text-[#043462] pl-0 pr-10">
                                <span>{t("process.contract_view_title")}</span>
                                <PdfActionButtons showView={false} variant="card" ghost className="relative z-20"
                                    disabled={isContratLoading || !contratPdfBlobUrl}
                                    onDownload={() => declencherTelechargement(contratPdfBlobUrl, `contrat-${contrat?.id}.pdf`)} />
                            </div>

                            <div className="collapse-content transition-all duration-300 ease-in-out px-0">
                                <div className="w-full bg-white p-4 rounded-xl shadow-md border border-gray-100">
                                    {isContratLoading ? (
                                        <div className="flex items-center justify-center p-12 bg-gray-50 rounded-xl">
                                            <span className="loading loading-spinner loading-md text-[#043462]" />
                                        </div>
                                    ) : contratPdfBlobUrl ? (
                                        <Suspense fallback={<div className="p-4 text-center">...</div>}>
                                            <PDFContent cvUrlAAffiche={contratPdfBlobUrl} enablePageScroll={true} />
                                        </Suspense>
                                    ) : (
                                        <p className="text-xs text-gray-500 italic p-6 bg-gray-50 rounded-xl text-center">
                                            {t("offre.document_error")}
                                        </p>
                                    )}

                                </div>
                            </div>
                        </div>
                    </div>
                )}

                {(evaluationPdfBlobUrl || isEvaluationLoading || evaluationError) && (
                    <div className="w-full" ref={evaluationRef}>
                        <div className="collapse collapse-arrow bg-transparent">
                            <input type="checkbox" className="peer" defaultChecked />

                            <div className="collapse-title flex flex-wrap items-center justify-between gap-3 text-xl font-bold text-[#043462] pl-0 pr-10">
                                <span>{t("process.evaluation_view_title")}</span>
                                <PdfActionButtons showView={false} variant="card" ghost className="relative z-20"
                                    disabled={isEvaluationLoading || !evaluationPdfBlobUrl}
                                    onDownload={() => declencherTelechargement(evaluationPdfBlobUrl, `evaluation-${candidatureId}.pdf`)} />
                            </div>

                            <div className="collapse-content transition-all duration-300 ease-in-out px-0">
                                <div className="w-full bg-white p-4 rounded-xl shadow-md border border-gray-100">
                                    {isEvaluationLoading ? (
                                        <div className="flex items-center justify-center p-12 bg-gray-50 rounded-xl">
                                            <span className="loading loading-spinner loading-md text-[#043462]" />
                                        </div>
                                    ) : evaluationPdfBlobUrl ? (
                                        <Suspense fallback={<div className="p-4 text-center">...</div>}>
                                            <PDFContent cvUrlAAffiche={evaluationPdfBlobUrl} enablePageScroll={true} />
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
            </div>
        </>
    );
}

export default CandidatureDetails;
import React from "react";
import { useTranslation } from "react-i18next";
import { FaCheck, FaTimesCircle } from "react-icons/fa";

function CandidatureTimeline({ statut, statutReel, libelleStageDecline, statutEntrevue, motifRefus, afficherRetenue = true, regrouperEntrevue = false, afficherSignature = false, contratSigne = false, afficherEvaluation = false, evaluationSoumise = false, evaluationDisponible = false, fitContainer = false }) {
    const { t } = useTranslation();
    const offreAcceptee = ["STAGE_TROUVE", "CONTRAT_CREE", "CONTRAT_SIGNE"].includes(statutReel ?? statut);
    const offreDeclinee = !offreAcceptee && (statut === "OFFRE_DECLINEE" || motifRefus === "stage.refused_by_student");
    const statutProgression = offreDeclinee && statutReel && (statutReel === "OFFRE_DECLINEE" || motifRefus === "stage.refused_by_student")
        ? "ACCEPTEE" : statutReel ?? statut;
    const estRefusee = statutProgression === "ENTREVUE_REFUSEE";
    const candidatureRefusee = statutProgression === "REFUSEE" && motifRefus !== "stage.refused_by_student";

    const steps = [
        { key: "SOUMISE", label: t("candidature.status.soumise") },
        { key: "RETENUE_POUR_ENTREVUE", label: t("candidature.status.retenue") },
        { key: "ENTREVUE_PLANIFIEE", label: t(estRefusee ? "candidature.status.entrevue_refusee" : regrouperEntrevue ? "candidature.interview_step" : "candidature.status.planifiee") },
        { key: "CONFIRMEE", label: t("candidature.status.confirmee") },
        { key: "ACCEPTEE", label: t(candidatureRefusee ? "candidature.status.refusee" : "candidature.status.acceptee") },
        { key: "OFFRE_DECISION", label: offreDeclinee
            ? libelleStageDecline || t("candidature.status.offre_declinee")
            : t("candidature.status.offre_acceptee") },
        ...(afficherSignature ? [{ key: "SIGNATURE_DEMARREE", label: t("candidature.status.signature_started") }] : []),
        { key: "CONTRAT_CREE", label: t(afficherSignature ? "candidature.status.contrat_signe" : "candidature.status.contrat") },
        ...(afficherEvaluation ? [{ key: "EVALUATION", label: t(evaluationSoumise
            ? "candidature.status.evaluation_soumise" : evaluationDisponible
                ? "candidature.status.evaluation_a_remplir" : "candidature.status.evaluation") }] : [])
    ];

    const order = steps.map(s => s.key);
    const etapesVisibles = steps.filter(step => (afficherRetenue || step.key !== "RETENUE_POUR_ENTREVUE")
        && (!regrouperEntrevue || step.key !== "CONFIRMEE"));
    const statutTimeline = afficherEvaluation && evaluationSoumise ? "EVALUATION" : afficherSignature && statutProgression === "CONTRAT_CREE" && !contratSigne ? "SIGNATURE_DEMARREE" : offreDeclinee ? "OFFRE_DECISION" : candidatureRefusee ? "ACCEPTEE" : estRefusee ? "ENTREVUE_PLANIFIEE"
        : statutProgression === "ENTREVUE_PLANIFIEE" && ["CONFIRMEE", "TERMINEE"].includes(statutEntrevue)
            ? "CONFIRMEE" : statutProgression === "STAGE_TROUVE" ? "OFFRE_DECISION" : statutProgression;

    const isCompleted = (stepKey) => {
        if (offreDeclinee && stepKey === "OFFRE_DECISION") return true;
        const currentIndex = order.indexOf(statutTimeline);
        const stepIndex = order.indexOf(stepKey);
        return stepIndex >= 0 && stepIndex <= currentIndex;
    };

    const etatEntrevue = statutEntrevue === "TERMINEE" || ["ACCEPTEE", "OFFRE_DECLINEE", "REFUSEE", "STAGE_TROUVE", "CONTRAT_CREE"].includes(statutProgression) ? "TERMINEE"
        : statutEntrevue === "CONFIRMEE" ? "CONFIRMEE" : "ENTREVUE_PLANIFIEE";
    const contenuEtape = (step) => (
        <>
            {regrouperEntrevue && step.key === "ENTREVUE_PLANIFIEE"
                ? <span className="block text-center">{step.label}</span>
                : step.label}
            {regrouperEntrevue && step.key === "ENTREVUE_PLANIFIEE" && !estRefusee && (
                <span className="mt-2 grid grid-cols-3 text-[10px] font-medium">
                    {["ENTREVUE_PLANIFIEE", "CONFIRMEE", "TERMINEE"].map((etat, index) => {
                        const atteint = isCompleted(step.key) && index <= ["ENTREVUE_PLANIFIEE", "CONFIRMEE", "TERMINEE"].indexOf(etatEntrevue);
                        return (
                            <span key={etat} className="relative flex min-w-0 flex-col items-center gap-1">
                                {index < 2 && <span aria-hidden="true" className="absolute left-1/2 top-2 h-px w-full bg-[#043462]/30" />}
                                <span aria-hidden="true" className={`relative flex size-4 items-center justify-center rounded-full border ${atteint ? "border-[#043462] bg-[#043462] text-white" : "border-[#043462]/30 bg-white"}`}>
                                    {atteint && <FaCheck className="size-2.5" />}
                                </span>
                                <span className={`max-w-full rounded-full px-2 py-0.5 ${isCompleted(step.key) && etat === etatEntrevue ? "bg-[#043462] text-white" : atteint ? "text-[#043462]" : "text-gray-400"}`}>
                                    {t(`candidature.interview_states.${etat}`)}
                                </span>
                            </span>
                        );
                    })}
                </span>
            )}
        </>
    );

    return (
        <div className="w-full min-w-0 bg-transparent px-4 pt-4 rounded-xl flex justify-center">
            <ul className={fitContainer
                ? "timeline timeline-horizontal w-full min-w-0 [&_.timeline-box]:w-max [&_.timeline-box]:max-w-none [&_.timeline-box]:whitespace-nowrap [&>li:first-child>.timeline-box]:justify-self-start [&>li:last-child>.timeline-box]:justify-self-end"
                : "timeline timeline-horizontal inline-flex justify-center max-w-3xl"}>

                {etapesVisibles.map((step, index) => {
                    const completed = isCompleted(step.key);
                    const avantComplete = completed && (!offreDeclinee || !statutReel || isCompleted(etapesVisibles[index - 1]?.key));
                    const apresComplete = completed && (!offreDeclinee || !statutReel || isCompleted(etapesVisibles[index + 1]?.key));
                    const refus = (estRefusee && step.key === "ENTREVUE_PLANIFIEE")
                        || (candidatureRefusee && step.key === "ACCEPTEE")
                        || (offreDeclinee && step.key === "OFFRE_DECISION");
                    const completedClass = refus ? "text-red-800 bg-red-100 font-bold" : "text-[#043462] bg-[#99F0EF] font-bold";

                    return (
                        <li key={step.key} className={fitContainer ? "min-w-0 flex-1 basis-0" : undefined}>
                            {index !== 0 && (
                                <hr
                                    style={{ backgroundColor: avantComplete ? "var(--app-timeline-completed)" : undefined }}
                                    className={avantComplete ? "bg-[#99F0EF]" : "bg-gray-200"}
                                />
                            )}

                            {index % 2 === 0 ? (
                                <div className={`timeline-start timeline-box text-[15px] md:text-[16px] px-2 py-1.5 ${completed ? completedClass : "text-gray-400"}`}>
                                    {contenuEtape(step)}
                                </div>
                            ) : (
                                <div className={`timeline-end timeline-box text-[15px] md:text-[16px] px-2 py-1.5 ${completed ? completedClass : "text-gray-400"}`}>
                                    {contenuEtape(step)}
                                </div>
                            )}

                            <div className={`timeline-middle ${refus ? "text-red-600" : completed ? "text-[#043462]" : "text-gray-300"}`}>
                                {refus ? <FaTimesCircle className="h-5 w-5" aria-hidden="true" /> : <svg
                                    xmlns="http://www.w3.org/2000/svg"
                                    viewBox="0 0 20 20"
                                    fill="currentColor"
                                    className="h-5 w-5"
                                >
                                    <path
                                        fillRule="evenodd"
                                        d="M10 18a8 8 0 100-16 8 8 0 000 16zm3.857-9.809a.75.75 0 00-1.214-.882l-3.483 4.79-1.88-1.88a.75.75 0 10-1.06 1.061l2.5 2.5a.75.75 0 001.137-.089l4-5.5z"
                                        clipRule="evenodd"
                                    />
                                </svg>}
                            </div>

                            {index < etapesVisibles.length - 1 && (
                                <hr
                                    style={{ backgroundColor: apresComplete ? "var(--app-timeline-completed)" : undefined }}
                                    className={apresComplete ? "bg-[#99F0EF]" : "bg-gray-200"}
                                />
                            )}
                        </li>
                    );
                })}

            </ul>
        </div>
    );
}

export default CandidatureTimeline;

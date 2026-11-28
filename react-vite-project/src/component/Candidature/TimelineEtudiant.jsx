import React from "react";
import { useTranslation } from "react-i18next";
import { FaCheck, FaClock, FaTimesCircle } from "react-icons/fa";

function TimelineEtudiant({ candidatures = [], convocations = [], cvInfo, loading = false, cvLoading = false, error }) {
    const { t, i18n } = useTranslation();
    const cvStatusLabels = {
        EN_ATTENTE: "cvPending",
        ACCEPTEE: "cvApproved",
        REFUSEE: "cvRefused",
    };
    const cvStatus = cvInfo?.statut;
    const cvLabel = cvLoading
        ? t("etudiant.timeline.cvLoading")
        : cvInfo
            ? t(`etudiant.timeline.${cvStatusLabels[cvStatus] || "cvUnavailable"}`)
            : t(`etudiant.timeline.${error ? "cvUnavailable" : "cvMissing"}`);
    const interviewStates = [
        { key: "ENTREVUE_PLANIFIEE", count: convocations.filter((convocation) => convocation.statut !== "REFUSEE").length },
        { key: "CONFIRMEE", count: convocations.filter((convocation) => ["CONFIRMEE", "TERMINEE"].includes(convocation.statut)).length },
        { key: "TERMINEE", count: convocations.filter((convocation) => convocation.statut === "TERMINEE").length },
    ];
    const candidaturesAcceptees = candidatures.filter((candidature) =>
        ["ACCEPTEE", "OFFRE_DECLINEE", "STAGE_TROUVE", "CONTRAT_CREE", "CONTRAT_SIGNE"].includes(candidature.statut)
        || candidature.motifRefus === "stage.refused_by_student"
    ).length;
    const candidaturesRefusees = candidatures.filter((candidature) =>
        candidature.statut === "REFUSEE" && candidature.motifRefus !== "stage.refused_by_student"
    ).length;
    const offresDeclinees = candidatures.filter((candidature) =>
        candidature.statut === "OFFRE_DECLINEE" || candidature.motifRefus === "stage.refused_by_student"
    ).length;
    const offresAcceptees = candidatures.filter((candidature) =>
        ["STAGE_TROUVE", "CONTRAT_CREE", "CONTRAT_SIGNE"].includes(candidature.statut)
    ).length;
    const hasContract = candidatures.some((candidature) =>
        ["CONTRAT_CREE", "CONTRAT_SIGNE"].includes(candidature.statut)
    );
    const steps = [
        {
            key: "cv",
            column: 1,
            row: 2,
            label: cvLabel,
            count: cvInfo ? 1 : 0,
            loading: cvLoading,
            completed: cvStatus === "ACCEPTEE",
            active: cvStatus === "EN_ATTENTE",
            progressed: ["ACCEPTEE", "REFUSEE", "EN_ATTENTE"].includes(cvStatus),
            refused: cvStatus === "REFUSEE",
            showCount: false,
        },
        { key: "submitted", column: 2, row: 2, label: t("etudiant.timeline.submitted"), count: candidatures.length },
        {
            key: "interviews",
            column: 3,
            row: 2,
            label: t("etudiant.timeline.interviews"),
            count: convocations.filter((convocation) => convocation.statut !== "REFUSEE").length,
            substeps: interviewStates,
        },
        {
            key: "applicationsAccepted",
            column: 4,
            row: 1,
            label: t("etudiant.timeline.applicationsAccepted"),
            count: candidaturesAcceptees,
        },
        {
            key: "applicationsRefused",
            column: 4,
            row: 3,
            label: t("etudiant.timeline.applicationsRefused"),
            count: candidaturesRefusees,
            refused: true,
        },
        {
            key: "offersAccepted",
            column: 5,
            row: 1,
            label: t("etudiant.timeline.offersAccepted"),
            count: offresAcceptees,
        },
        {
            key: "offersDeclined",
            column: 5,
            row: 2,
            label: t("etudiant.timeline.offersDeclined"),
            count: offresDeclinees,
            refused: true,
        },
        {
            key: "contracts",
            column: 6,
            row: 1,
            label: t("etudiant.timeline.contracts"),
            count: hasContract ? 1 : 0,
            completed: hasContract,
            showCount: false,
        },
    ];

    const formatNumber = (value, isLoading = loading) => isLoading
        ? "—"
        : new Intl.NumberFormat(i18n.language || "fr").format(value);
    const latestProgressIndex = steps.slice(0, 3).reduce((latest, step, index) => {
        const progressed = !loading && !step.loading && (step.progressed ?? step.count > 0);
        return progressed ? index : latest;
    }, -1);

    const renderSubsteps = (substeps) => {
        const latestSubstepIndex = loading
            ? -1
            : substeps.reduce((latest, substep, index) => substep.count > 0 ? index : latest, -1);

        return (
            <span className="mt-2 grid w-full min-w-0 grid-cols-3 text-[9px] font-medium leading-tight">
                {substeps.map((substep, index) => {
                    const label = t(`candidature.interview_states.${substep.key}`);
                    const completed = index <= latestSubstepIndex;
                    return (
                        <span key={substep.key} className="relative flex min-w-0 flex-col items-center gap-1">
                            {index < substeps.length - 1 && <span aria-hidden="true" className="absolute left-1/2 top-2 h-px w-full bg-[#043462]/30" />}
                            <span
                                aria-hidden="true"
                                className={`relative flex size-4 items-center justify-center rounded-full border ${completed ? "border-[#043462] bg-[#043462] text-white" : "border-[#043462]/30 bg-white"}`}
                            >
                                {completed && <FaCheck className="size-2.5" />}
                            </span>
                            <span className={`max-w-full break-words rounded-full px-0.5 py-0.5 text-center ${completed && index === latestSubstepIndex ? "bg-[#043462] text-white" : "text-[#043462]"}`}>
                                {label}
                            </span>
                        </span>
                    );
                })}
            </span>
        );
    };

    const hasApplicationOutcome = !loading && candidaturesAcceptees + candidaturesRefusees > 0;
    const hasOfferOutcome = !loading && offresAcceptees + offresDeclinees > 0;
    const branchLines = [
        { path: "M 83.3 210 H 250", active: latestProgressIndex > 0 },
        { path: "M 250 210 H 416.7", active: latestProgressIndex > 1 },
        { path: "M 416.7 210 H 500", active: hasApplicationOutcome },
        { path: "M 500 210 V 70", active: !loading && candidaturesAcceptees > 0 },
        { path: "M 500 70 H 583.3", active: !loading && candidaturesAcceptees > 0 },
        { path: "M 500 210 V 350", active: !loading && candidaturesRefusees > 0 },
        { path: "M 500 350 H 583.3", active: !loading && candidaturesRefusees > 0 },
        { path: "M 583.3 70 H 666.7", active: !loading && candidaturesAcceptees > 0 },
        { path: "M 666.7 70 V 210", active: hasOfferOutcome },
        { path: "M 666.7 70 H 750", active: !loading && offresAcceptees > 0 },
        { path: "M 666.7 210 H 750", active: !loading && offresDeclinees > 0 },
        { path: "M 750 70 H 916.7", active: !loading && hasContract },
    ];

    const renderNode = (step) => {
        const isLoading = loading || step.loading;
        const completed = !isLoading && (step.completed ?? step.count > 0);
        const active = !isLoading && step.active;
        const refused = !isLoading && step.refused && step.count > 0;
        const value = formatNumber(step.count, isLoading);
        const markerLabel = isLoading
            ? t("etudiant.timeline.loading")
            : step.showCount === false
                ? refused
                    ? t("etudiant.timeline.refusedState")
                    : t(completed ? "etudiant.timeline.completed" : active ? "etudiant.timeline.pending" : "etudiant.timeline.notStarted")
                : value;
        const nodeClass = refused
            ? "text-red-800 bg-red-100 font-bold"
            : completed || active
                ? "text-[#043462] bg-[#99F0EF] font-bold"
                : "text-gray-400";
        const markerClass = refused
            ? "text-red-600"
            : active
                ? "text-amber-600"
                : completed
                    ? "text-[#043462]"
                    : "text-gray-300";
        const content = step.key === "interviews"
            ? <span className="block text-center">{step.label}</span>
            : step.label;

        return (
            <li
                key={step.key}
                style={{ gridColumn: step.column, gridRow: step.row }}
                className="relative min-w-0"
            >
                <div className="absolute left-1/2 top-1/2 z-10 -translate-x-1/2 -translate-y-1/2">
                    <span aria-label={`${step.label}: ${markerLabel}`} className={`timeline-middle rounded-full bg-white p-1 ${markerClass}`}>
                        {step.showCount === false ? (
                            refused ? (
                                <FaTimesCircle className="h-5 w-5" aria-hidden="true" />
                            ) : completed ? (
                                <svg
                                    xmlns="http://www.w3.org/2000/svg"
                                    viewBox="0 0 20 20"
                                    fill="currentColor"
                                    className="h-5 w-5"
                                    aria-hidden="true"
                                >
                                    <path
                                        fillRule="evenodd"
                                        d="M10 18a8 8 0 100-16 8 8 0 000 16zm3.857-9.809a.75.75 0 00-1.214-.882l-3.483 4.79-1.88-1.88a.75.75 0 10-1.06 1.061l2.5 2.5a.75.75 0 001.137-.089l4-5.5z"
                                        clipRule="evenodd"
                                    />
                                </svg>
                            ) : active ? (
                                <FaClock className="h-4 w-4" aria-hidden="true" />
                            ) : (
                                <span aria-hidden="true" className="block size-3 rounded-full border-2 border-current" />
                            )
                        ) : (
                            <span className={`flex h-5 min-w-5 items-center justify-center rounded-full px-1 text-[10px] font-bold text-white ${refused ? "bg-red-600" : completed ? "bg-[#043462]" : "bg-gray-300"}`}>
                                {value}
                            </span>
                        )}
                    </span>
                </div>
                <div
                    style={{ bottom: "calc(50% + 18px)" }}
                    className="absolute left-1/2 z-20 w-[152px] max-w-[calc(100%-8px)] -translate-x-1/2"
                >
                    <div className={`timeline-box box-border w-full min-w-0 break-words rounded-lg px-2 py-1.5 text-center text-[12px] leading-tight ${nodeClass}`}>
                        {content}
                    </div>
                </div>
                {step.substeps && (
                    <div
                        style={{ top: "calc(50% + 14px)" }}
                        className="absolute left-1/2 z-20 w-[154px] max-w-[calc(100%-6px)] -translate-x-1/2"
                    >
                        {renderSubsteps(step.substeps)}
                    </div>
                )}
            </li>
        );
    };

    return (
        <div
            role="group"
            aria-label={t("etudiant.timeline.title")}
            className="w-full bg-transparent px-4 pt-4 rounded-xl flex justify-center"
        >
            <div className="w-full max-w-5xl overflow-x-auto">
                <div className="relative mx-auto h-[420px] min-w-[960px] w-full">
                    <svg
                        aria-hidden="true"
                        className="timeline-branch-lines pointer-events-none absolute inset-0 h-full w-full"
                        viewBox="0 0 1000 420"
                        preserveAspectRatio="none"
                    >
                        {branchLines.map((line, index) => (
                            <path
                                key={index}
                                d={line.path}
                                fill="none"
                                stroke={line.active ? "#99F0EF" : "#D1D5DB"}
                                strokeWidth="2"
                                strokeLinecap="round"
                            />
                        ))}
                    </svg>
                    <ol className="absolute inset-0 m-0 grid list-none grid-cols-6 grid-rows-3 p-0">
                        {steps.map(renderNode)}
                    </ol>
                </div>
            </div>
        </div>
    );
}

export default TimelineEtudiant;

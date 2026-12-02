import React, { useLayoutEffect, useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';
import { FiArrowDown, FiArrowUp, FiEdit, FiStar, FiUser } from 'react-icons/fi';
import { getDepartmentKey } from "../../../utils/departementConverter.js";
import { obtenirOffrePDF } from "../../../api/employeur.jsx";
import { usePdfDocument } from "../../../utils/filesUtils.jsx";
import { formaterDate } from "../../../utils/cvFormatters.jsx";
import PdfActionButtons from "../../PDF/PdfActionButtons.jsx";
import PdfPreviewDialog from "../../PDF/PdfPreviewDialog.jsx";
import { getStatusConfig } from "../../../utils/getStatusConfig.jsx";
import { statutCandidatureEmployeur } from "../../../utils/candidatureActions.js";

function OffreStageCard({ offer, candidatures = [], entrevues = [], contrats = {}, statutsEvaluation = {}, onViewCandidature, onEdit = false, showPdfActions = true, onRead, className = "", highlightedCandidatureId = null, highlightedCandidatureIds = [highlightedCandidatureId], highlightedCandidatureRef, highlightRequest = 0 }) {
    const { t } = useTranslation();
    const [sortCandidaturesOrder, setSortCandidaturesOrder] = useState("desc");
    const candidaturesRef = useRef(null);
    useLayoutEffect(() => {
        const cible = candidaturesRef.current?.querySelector(".employeur-result-highlight");
        if ((highlightedCandidatureId !== null || cible) && candidaturesRef.current) {
            candidaturesRef.current.open = true;
        }
        const liste = cible?.closest("ul");
        if (liste) liste.scrollTop += cible.getBoundingClientRect().top - liste.getBoundingClientRect().top - 16;
    }, [highlightedCandidatureId, highlightedCandidatureIds, highlightRequest, sortCandidaturesOrder]);
    const {
        pdfUrl,
        dialogRef,
        viewPDF,
        fermerModal,
        gererTelechargement,
    } = usePdfDocument({
        loadPdfResponse: () => obtenirOffrePDF(offer?.id),
        fileNameFallback: offer?.fileName || `offre_${offer?.id}.pdf`,
    });

    const currentStatusKey = offer?.statut || offer?.status;
    const status = getStatusConfig(currentStatusKey, t);
    const canEdit = Boolean(onEdit) && currentStatusKey === "EN_ATTENTE";

    const departmentKey = getDepartmentKey(offer?.domain);
    const translatedDepartment = departmentKey
        ? t(`departement.${departmentKey}`, offer?.domain)
        : offer?.domain;

    const candidaturesOffre = candidatures
        .filter(c => c.offreId === offer?.id)
        .sort((a, b) => {
            const dateA = new Date(a.dateCandidature ?? "").getTime();
            const dateB = new Date(b.dateCandidature ?? "").getTime();
            const dateAValide = Number.isFinite(dateA);
            const dateBValide = Number.isFinite(dateB);

            if (dateAValide !== dateBValide) return dateAValide ? -1 : 1;
            if (!dateAValide) return 0;

            const comparaison = dateA - dateB;
            return sortCandidaturesOrder === "asc" ? comparaison : -comparaison;
        });

    const offre = [
        { label: t("offre.domaine"), value: translatedDepartment },
        { label: t("offre.date_debut"), value: offer?.startDate },
        { label: t("offre.date_fin"), value: offer?.endDate },
        { label: t("offre.date_fin_affichage"), value: offer?.displayEndDate },
    ];

    return (
        <>
            <div className={`card relative w-full max-w-sm bg-base-100 gap-6 shadow-sm bg-[radial-gradient(circle_at_top_left,_#00CCCB33,_transparent_70%)] ${className}`}>

                {offer?.isTarget && (
                    <span className="absolute top-3 right-3 badge badge-xs bg-amber-200 text-amber-800 border border-amber-300 flex items-center gap-1">
                        <FiStar className="size-3 text-amber-600" />
                                        {t("offre.targeted")}
                    </span>
                )}

                <div className="card-body">
                    <div className="flex justify-between items-center">
                        <div className="flex flex-col gap-2">
                            <span className={`badge badge-xs ${status.className}`}>
                                {status.label}
                            </span>
                            {showPdfActions && (
                                <PdfActionButtons variant="card" ghost
                                    onView={async () => {
                                        if (await viewPDF()) onRead?.(offer?.id);
                                    }}
                                    onDownload={async () => {
                                        if (await gererTelechargement(offer?.fileName)) onRead?.(offer?.id);
                                    }}
                                />
                            )}
                        </div>

                        {canEdit && (
                            <button
                                type="button"
                                onClick={() => onEdit?.(offer)}
                                className="btn btn-ghost btn-xs btn-circle text-base-content/70 hover:text-primary"
                            >
                                <FiEdit className="size-4" />
                            </button>
                        )}
                    </div>

                    <div className="flex justify-between items-baseline mt-2">
                        <h2 className="text-2l font-bold text-[#043462]">{offer?.title}</h2>
                        <span className="text-2l font-bold">{offer?.salary} $ / h</span>
                    </div>

                    <ul className="mt-6 flex flex-col gap-2 text-xs">
                        {offre.map((item, index) => (
                            <li key={index}>
                                <span>
                                    <strong className="text-[#043462]">{item.label}</strong> : {item.value}
                                </span>
                            </li>
                        ))}
                    </ul>

                    {offer?.description && (
                        <details className="collapse collapse-arrow mt-2 rounded-none text-xs">
                            <summary onClick={() => onRead?.(offer?.id)} className="collapse-title min-h-0 py-1 pl-0 text-xs font-bold text-[#043462]">
                                {t("offre.description")}
                            </summary>
                            <div className="collapse-content p-0">
                                <div className="mt-1 rounded-r-md border-l-[3px] border-[#00CCCB] bg-[#00CCCB]/5 px-3 py-2">
                                    <p className="leading-relaxed whitespace-pre-line break-words text-gray-700">
                                        {offer.description}
                                    </p>
                                </div>
                            </div>
                        </details>
                    )}

                    {currentStatusKey === "REFUSEE" && offer?.rejectionComment && (
                        <details className="collapse collapse-arrow mt-2 rounded-none text-xs">
                            <summary onClick={() => onRead?.(offer?.id)} className="collapse-title min-h-0 py-1 pl-0 text-xs font-bold text-red-700">
                                {t("offre.rejection_comment")}
                            </summary>
                            <div className="collapse-content p-0">
                                <div className="mt-1 bg-red-50 border border-red-200 p-3 rounded-lg">
                                    <p className="text-red-600 break-words">
                                        {offer.rejectionComment}
                                    </p>
                                </div>
                            </div>
                        </details>
                    )}

                    <details ref={candidaturesRef} open className="collapse collapse-arrow mt-4 rounded-none border-t border-gray-200">
                        <summary onClick={() => onRead?.(offer?.id)} className="collapse-title min-h-0 py-3 pl-0 text-xs font-bold text-[#043462]">
                            {t("candidature.list_title")} ({candidaturesOffre.length})
                        </summary>
                        <div className="collapse-content px-0">
                            {candidaturesOffre.length === 0 ? (
                                <p className="text-xs text-gray-500 italic">{t("candidature.no_candidatures")}</p>
                            ) : (
                                <>
                                {candidaturesOffre.length > 1 && (
                                    <div className="flex justify-end">
                                        <button
                                            type="button"
                                            onClick={() => setSortCandidaturesOrder(order => order === "desc" ? "asc" : "desc")}
                                            className="inline-flex items-center gap-2 rounded-lg px-3 py-2 text-xs font-medium text-gray-500 hover:bg-blue-50 hover:text-[#043462] focus-visible:outline-2 focus-visible:outline-blue-600"
                                            title={t("sort.by_date")}
                                            aria-label={t(sortCandidaturesOrder === "desc" ? "sort.oldest_first" : "sort.newest_first")}
                                        >
                                            {sortCandidaturesOrder === "desc"
                                                ? <FiArrowDown className="size-4" aria-hidden="true" />
                                                : <FiArrowUp className="size-4" aria-hidden="true" />}
                                            {t(sortCandidaturesOrder === "desc" ? "sort.newest_first" : "sort.oldest_first")}
                                        </button>
                                    </div>
                                )}
                                <ul className="max-h-48 space-y-2 overflow-y-auto p-4">
                                    {candidaturesOffre.map(candidature => {
                                        let statutCandidature = getStatusConfig(
                                            statutCandidatureEmployeur(candidature),
                                            t, "candidatureEmployeur"
                                        );
                                        const contrat = contrats[candidature.id];
                                        if (contrat && ["CONTRAT_CREE", "CONTRAT_SIGNE"].includes(candidature.statut)) {
                                            if (contrat.dateSignatureEmployeur && contrat.dateSignatureEtudiant && contrat.dateSignatureGestionnaire) {
                                                statutCandidature = {
                                                    label: t("employeur.dashboard.contractStatusSigned"),
                                                    className: "bg-emerald-100 text-emerald-800 border-emerald-200",
                                                };
                                            } else if (!contrat.dateSignatureEmployeur) {
                                                statutCandidature = {
                                                    label: t("employeur.dashboard.contractStatusToSign"),
                                                    className: "bg-amber-100 text-amber-800 border-amber-200",
                                                };
                                            } else {
                                                statutCandidature = {
                                                    label: t("employeur.dashboard.contractStatusInProgress"),
                                                    className: "bg-cyan-100 text-cyan-800 border-cyan-200",
                                                };
                                            }
                                        }
                                        const entrevue = entrevues.find(e => e.candidatureId === candidature.id);
                                        if (statutCandidatureEmployeur(candidature) === "ENTREVUE_PLANIFIEE") {
                                            if (entrevue?.statut === "CONFIRMEE") {
                                                statutCandidature = {
                                                    label: t("employeur.candidatureStatus.ENTREVUE_CONFIRMEE"),
                                                    className: "bg-emerald-100 text-emerald-800 border-emerald-200",
                                                };
                                            } else if (entrevue?.statut === "TERMINEE") {
                                                statutCandidature = {
                                                    label: t("employeur.candidatureStatus.EN_ATTENTE_REPONSE"),
                                                    className: "bg-blue-100 text-blue-800 border-blue-200",
                                                };
                                            }
                                        }
                                        const statutEvaluation = statutsEvaluation[candidature.id];
                                        if (statutEvaluation) {
                                            statutCandidature = {
                                                label: t(`employeur.dashboard.${statutEvaluation}`),
                                                className: statutEvaluation === "evaluationStatusCompleted"
                                                    ? "bg-emerald-100 text-emerald-800 border-emerald-200"
                                                    : "bg-amber-100 text-amber-800 border-amber-200",
                                            };
                                        }
                                        if (statutCandidatureEmployeur(candidature) === "OFFRE_DECLINEE") {
                                            statutCandidature = {
                                                label: t("employeur.candidatureStatus.OFFRE_DECLINEE"),
                                                className: "bg-slate-200 text-slate-700 border-slate-300",
                                            };
                                        }
                                        const dateCandidature = candidature.dateCandidature
                                            ? new Date(candidature.dateCandidature)
                                            : null;
                                        const dateCandidatureFormatee = dateCandidature && !Number.isNaN(dateCandidature.getTime())
                                            ? formaterDate(candidature.dateCandidature)
                                            : null;
                                        const dateCandidatureAffichee = dateCandidatureFormatee
                                            ? dateCandidature.toDateString() === new Date().toDateString()
                                                ? `${t("agenda.today")} ${dateCandidatureFormatee.slice(11)}`
                                                : dateCandidatureFormatee
                                            : null;
                                        return (
                                        <li key={candidature.id} id={`employeur-candidature-${candidature.id}`}
                                            ref={highlightedCandidatureId !== null && String(highlightedCandidatureId) === String(candidature.id) ? highlightedCandidatureRef : undefined}
                                            className="scroll-mt-24">
                                            <button
                                                type="button"
                                                onClick={() => onViewCandidature?.(candidature)}
                                                className={`flex w-full items-center gap-3 rounded p-2 text-left text-sm text-[#043462] hover:bg-blue-50 ${highlightedCandidatureIds.some(id => id !== null && String(id) === String(candidature.id)) ? "employeur-result-highlight" : ""}`}
                                            >
                                                <FiUser className="size-4 shrink-0" aria-hidden="true" />
                                                <span className="min-w-0 flex-1 break-words">
                                                    <span className="block employeur-candidature-name">{candidature.etudiantFirstName} {candidature.etudiantLastName}</span>
                                                    {dateCandidatureAffichee && <span className="mt-1 block text-xs text-gray-500">{dateCandidatureAffichee}</span>}
                                                </span>
                                                <span className="ml-auto flex max-w-[55%] shrink-0 flex-col items-end gap-1 text-right">
                                                    {candidature.statut && (
                                                        <span className={`badge badge-xs h-auto max-w-full whitespace-normal rounded-full px-2 py-1 text-center ${statutCandidature.className}`}>
                                                            {statutCandidature.label}
                                                        </span>
                                                    )}
                                                </span>
                                            </button>
                                        </li>
                                        );
                                    })}
                                </ul>
                                </>
                            )}
                        </div>
                    </details>
                </div>

                {showPdfActions && (
                    <PdfPreviewDialog
                        dialogRef={dialogRef}
                        pdfUrl={pdfUrl}
                        onClose={fermerModal}
                    />
                )}
            </div>
        </>
    );
}

export default React.memo(OffreStageCard);

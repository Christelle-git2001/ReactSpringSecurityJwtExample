import React, { useState } from "react";
import { useTranslation } from "react-i18next";
import Button from "../Design/Buttons/Button.jsx";
import MotifRefus from "../Design/MotifRefus.jsx";
import Modal from "../Modal/Modal.jsx";

export default function ReponseConvocationModal({ decision, entrevue, submitting, error, onClose, onConfirm, onSelectDecision }) {
    const { t, i18n } = useTranslation();
    const [motifRefus, setMotifRefus] = useState("");
    const [motifError, setMotifError] = useState(false);
    const choisirUneReponse = decision === "CHOISIR";
    const estUnRefus = decision === "REFUSER";
    const dateEntrevue = entrevue?.date
        ? formaterDate(entrevue.date, i18n?.resolvedLanguage || i18n?.language || "fr")
        : null;
    const dateTimeValue = entrevue?.date && entrevue?.heure
        ? `${entrevue.date}T${entrevue.heure}`
        : undefined;
    const details = [
        [t("convocation.offer"), entrevue?.posteTitre],
        [t("convocation.employer"), entrevue?.employeurNom],
        [t("convocation.date"), dateEntrevue && (
            <time dateTime={dateTimeValue}>{dateEntrevue}</time>
        )],
        [t("convocation.time"), entrevue?.heure],
        [t("convocation.format"), t(entrevue?.mode === "EN_LIGNE" ? "entrevue.mode_online" : "entrevue.mode_onsite")],
        [t("entrevue.duration"), entrevue?.duree != null
            ? t("convocation.duration_value", { minutes: entrevue.duree })
            : null],
    ].filter(([, value]) => value !== null && value !== undefined && value !== "");

    const confirmer = () => {
        const motif = motifRefus.trim();
        if (estUnRefus && !motif) {
            setMotifError(true);
            return;
        }
        onConfirm(motif);
    };

    return (
        <Modal
            boxClassName="bg-white text-[#043462]"
            title={t("convocation.response.title")}
            description={t(choisirUneReponse
                ? "convocation.response.student_choose_instruction"
                : estUnRefus
                    ? "convocation.response.student_decline_instruction"
                    : "convocation.response.student_accept_instruction")}
            onClickCross={onClose}
            submitting={submitting}
            error={error}
            button={
                <div className="flex w-full flex-col-reverse gap-2 sm:flex-row sm:justify-end">
                    <Button role="annulation" disabled={submitting} onClick={onClose} className="w-full sm:w-auto sm:min-w-[100px]">
                        {t("convocation.response.cancel")}
                    </Button>
                    {choisirUneReponse ? (
                        <div className="flex flex-col gap-2 sm:flex-row sm:w-auto">
                            <Button variant="danger" disabled={submitting} onClick={() => onSelectDecision("REFUSER")} className="w-full sm:w-auto sm:min-w-[110px]">
                                {t("convocation.response.reject")}
                            </Button>
                            <Button variant="success" disabled={submitting} loading={submitting} onClick={() => onSelectDecision("ACCEPTER")} className="w-full sm:w-auto sm:min-w-[110px]">
                                {t("convocation.response.accept")}
                            </Button>
                        </div>
                    ) : (
                        <Button
                            variant={estUnRefus ? "danger" : "success"}
                            disabled={submitting}
                            loading={submitting}
                            onClick={confirmer}
                            className="w-full sm:w-auto sm:min-w-[140px]"
                        >
                            {t(estUnRefus ? "convocation.response.reject" : "convocation.response.accept")}
                        </Button>
                    )}
                </div>
            }
        >
            {details.length > 0 && (
                <dl className="mt-5 grid grid-cols-1 gap-3 rounded-xl border border-slate-200 bg-slate-50 p-4 sm:grid-cols-2">
                    {details.map(([label, value]) => (
                        <div key={label}>
                            <dt className="text-xs font-semibold uppercase tracking-wide text-slate-500">{label}</dt>
                            <dd className="mt-1 text-sm font-medium text-[#043462]">{value}</dd>
                        </div>
                    ))}
                </dl>
            )}
            {estUnRefus && (
                <MotifRefus
                    value={motifRefus}
                    onChange={(value) => { setMotifRefus(value); setMotifError(false); }}
                    error={motifError}
                    errorMessage={t("convocation.refusal_reason_required")}
                />
            )}
        </Modal>
    );
}

function formaterDate(date, locale) {
    const dateLocale = new Date(`${date}T12:00:00`);
    if (Number.isNaN(dateLocale.getTime())) return date;
    return new Intl.DateTimeFormat(locale, { dateStyle: "long" }).format(dateLocale);
}
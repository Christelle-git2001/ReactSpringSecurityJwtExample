import React, { useEffect, useState } from "react";
import { useTranslation } from "react-i18next";
import { obtenirContratPDF } from "../../api/pdf.jsx";
import { PDFContent } from "../PDF/PDFVisioneuse.jsx";
import PdfActionButtons from "../PDF/PdfActionButtons.jsx";
import { declencherTelechargement } from "../../utils/filesUtils.jsx";

export default function SignedContractDocument({ contrat, candidature }) {
    const { t, i18n } = useTranslation();
    const langue = i18n.resolvedLanguage || i18n.language || "fr";
    const [document, setDocument] = useState({ url: null, loading: true, error: false });

    useEffect(() => {
        let actif = true;
        let objectUrl;
        setDocument({ url: null, loading: true, error: false });
        const charger = async () => {
            try {
                const response = await obtenirContratPDF(contrat.id, langue);
                if (!response.ok) throw new Error("PDF indisponible");
                const blob = await response.blob();
                if (!actif) return;
                objectUrl = URL.createObjectURL(blob);
                setDocument({ url: objectUrl, loading: false, error: false });
            } catch {
                if (actif) setDocument({ url: null, loading: false, error: true });
            }
        };
        charger();
        return () => {
            actif = false;
            if (objectUrl) URL.revokeObjectURL(objectUrl);
        };
    }, [contrat.id, langue]);

    return (
        <article aria-labelledby={`signed-contract-${contrat.id}-title`} className="rounded-xl bg-white p-4">
            <div className="mb-4 flex flex-wrap items-center justify-between gap-3">
                <div>
                    <h3 id={`signed-contract-${contrat.id}-title`} className="font-bold text-[#043462]">
                        {candidature.etudiantFirstName} {candidature.etudiantLastName}
                    </h3>
                    <p className="text-sm text-gray-600">{candidature.offreTitle}</p>
                </div>
                <div className="flex flex-wrap items-center gap-3">
                    <span className="rounded-full bg-emerald-100 px-3 py-1 text-xs font-semibold text-emerald-800">
                        {t("employeur.dashboard.contractStatusSigned")}
                    </span>
                    <PdfActionButtons showView={false} variant="card" ghost
                        disabled={document.loading || !document.url}
                        onDownload={() => declencherTelechargement(document.url, `contrat-signe-${contrat.id}.pdf`)} />
                </div>
            </div>
            {document.loading ? (
                <div role="status" className="p-8 text-center">
                    <span className="loading loading-spinner" />{t("employeur.dashboard.loading")}
                </div>
            ) : document.error ? (
                <p role="alert" className="p-4 text-red-700">{t("offre.document_error")}</p>
            ) : (
                <PDFContent cvUrlAAffiche={document.url} enablePageScroll />
            )}
        </article>
    );
}
import React from "react";
import { useTranslation } from "react-i18next";
import DashboardSummaryCard from "./DashboardSummaryCard.jsx";
import { FaBriefcase, FaBell, FaPaperPlane, FaCalendarAlt, FaCheckCircle, FaFileSignature } from "react-icons/fa";

const DashboardEtudiant = ({ metriques, filtreActif, onFiltreChange }) => {
    const { t } = useTranslation();

    const {
        nombreOffresDisponibles = 0,
        nombreNouvellesOffres = 0,
        nombreOffresPostulees = 0,
        nombreConvocations = 0,
        stageTrouve = false,
        nombreContratsASigner = 0,
    } = metriques;

    return (
        <div className="w-full max-w-7xl grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-6 gap-4 my-6">
            <DashboardSummaryCard
                icon={<FaBriefcase className="size-5" />}
                value={nombreOffresDisponibles}
                label={t("etudiant.metrics.total_offers", "Offres disponibles")}
                tone={filtreActif === "TOUS" ? "blue" : "default"}
                onClick={() => onFiltreChange("TOUS")}
                actionLabel={t("dashboard.view", "Voir")}
                ariaLabel={t("etudiant.metrics.total_offers", "Offres disponibles")}
                className="w-full transition-transform hover:scale-[1.02] cursor-pointer"
            />

            <DashboardSummaryCard
                icon={<FaBell className="size-5" />}
                value={nombreNouvellesOffres}
                label={t("etudiant.metrics.new_offers", "Nouvelles offres")}
                tone={filtreActif === "NOUVELLES" ? "green" : "default"}
                onClick={() => onFiltreChange("NOUVELLES")}
                actionLabel={t("dashboard.view", "Voir")}
                ariaLabel={t("etudiant.metrics.new_offers", "Nouvelles offres")}
                className="w-full transition-transform hover:scale-[1.02] cursor-pointer"
            />

            <DashboardSummaryCard
                icon={<FaPaperPlane className="size-5" />}
                value={nombreOffresPostulees}
                label={t("etudiant.metrics.applied_offers", "Offres postulées")}
                tone={filtreActif === "POSTULEES" ? "purple" : "default"}
                onClick={() => onFiltreChange("POSTULEES")}
                actionLabel={t("dashboard.view", "Voir")}
                ariaLabel={t("etudiant.metrics.applied_offers", "Offres postulées")}
                className="w-full transition-transform hover:scale-[1.02] cursor-pointer"
            />

            <DashboardSummaryCard
                icon={<FaCalendarAlt className="size-5" />}
                value={nombreConvocations}
                label={t("etudiant.metrics.interviews", "Mes convocations")}
                tone={filtreActif === "CONVOCATIONS" ? "blue" : "default"}
                onClick={() => onFiltreChange("CONVOCATIONS")}
                actionLabel={t("dashboard.view", "Voir")}
                ariaLabel={t("etudiant.metrics.interviews", "Mes convocations")}
                className="w-full transition-transform hover:scale-[1.02] cursor-pointer"
            />

            <DashboardSummaryCard
                icon={<FaCheckCircle className="size-5" />}
                value={stageTrouve ? 1 : 0}
                label={t("etudiant.metrics.stage_found", "Stage accepté")}
                tone={stageTrouve ? "green" : "default"}
                onClick={() => onFiltreChange("STAGE_TROUVE")}
                actionLabel={t("dashboard.view", "Voir")}
                ariaLabel={t("etudiant.metrics.stage_found", "Stage accepté")}
                className="w-full transition-transform hover:scale-[1.02] cursor-pointer"
            />

            <DashboardSummaryCard
                icon={<FaFileSignature className="size-5" />}
                value={nombreContratsASigner}
                label={t("etudiant.metrics.contracts_to_sign", "Contrats à signer")}
                tone={nombreContratsASigner > 0 ? "purple" : "default"}
                onClick={() => onFiltreChange("CONTRATS")}
                actionLabel={t("dashboard.view", "Voir")}
                ariaLabel={t("etudiant.metrics.contracts_to_sign", "Contrats à signer")}
                className="w-full transition-transform hover:scale-[1.02] cursor-pointer"
            />
        </div>
    );
};

export default DashboardEtudiant;
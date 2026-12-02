import React from "react";
import { useTranslation } from "react-i18next";
import { FiFilter } from "react-icons/fi";
import { getDepartmentKey } from "../../../utils/departementConverter.js";

export default function FilterBar({
                                      selectedStatus,
                                      onStatusChange,
                                      selectedDomain,
                                      onDomainChange,
                                      availableDomains = [],
                                      selectedTown,
                                      onTownChange,
                                      availableTowns = [],
                                      selectedOfferId,
                                      onOfferChange,
                                      availableOffers = [],
                                      onlyNew = false,
                                      onOnlyNewChange,
                                      selectedActions = "TOUS",
                                      onActionsChange,
                                      actionsLabels = {},
                                      actionsOptions = ["TOUS", "ACTIVES", "DESACTIVEES"],
                                      className = "",
                                      statusLabels = {},
                                      statusOptions = ["TOUS", "EN_ATTENTE", "ACCEPTEE", "REFUSEE"],
                                      showTownFilter = (selectedTown !== undefined && onTownChange && availableTowns.length > 0)
                                  }) {
    const { t } = useTranslation();

    const showStatusFilter = selectedStatus !== undefined && onStatusChange;
    const showDomainFilter = availableDomains.length > 0 && onDomainChange;
    const effectiveTownFilter = Boolean(showTownFilter && selectedTown !== undefined && onTownChange && availableTowns.length > 0);
    const showOfferFilter = availableOffers.length > 0 && onOfferChange;
    const showNewFilter = onOnlyNewChange !== undefined;

    const isFilterActive =
        (onActionsChange && selectedActions !== "TOUS") ||
        onlyNew ||
        (showStatusFilter && selectedStatus !== "TOUS") ||
        (showDomainFilter && selectedDomain !== "TOUS") ||
        (effectiveTownFilter && selectedTown !== "TOUS") ||
        (showOfferFilter && selectedOfferId !== null && selectedOfferId !== "TOUS");

    return (
        <details className={`w-full collapse collapse-arrow bg-base-100 border border-base-300 rounded-xl shadow-sm ${className}`}>
            <summary className="collapse-title flex items-center gap-2 font-medium text-sm text-gray-600">
                <FiFilter className="text-primary" />
                {t("actions.filter_by")}
                {isFilterActive && (
                    <span className="badge badge-primary badge-xs ml-2">
                        {t("actions.active")}
                    </span>
                )}
            </summary>

            <div className="collapse-content space-y-4 text-sm">
                {onActionsChange && (
                    <div className="space-y-2">
                        <span className="text-xs font-bold text-gray-500 uppercase tracking-wider block">
                            {t(actionsLabels.title || "candidature.actions_filter")}
                        </span>
                        <div className="filter flex flex-wrap gap-2">
                            {actionsOptions.map(value => (
                                <label key={value}>
                                    <input type="checkbox" className="btn btn-sm"
                                           checked={selectedActions === value}
                                           onChange={() => onActionsChange(value)}
                                           aria-label={t(actionsLabels[value] || (value === "TOUS" ? "candidature.actions_all" : value === "ACTIVES" ? "candidature.actions_enabled" : "candidature.actions_disabled"))} />
                                </label>
                            ))}
                            <button type="button" className="btn btn-square btn-sm"
                                    aria-label={t("candidature.actions_all")} onClick={() => onActionsChange("TOUS")}>×</button>
                        </div>
                    </div>
                )}
                {showStatusFilter && (
                    <div className="space-y-2">
                        <span className="text-xs font-bold text-gray-500 uppercase tracking-wider block">
                            {t("offre.statut")}
                        </span>

                        <form className="filter flex flex-wrap gap-2">
                            {statusOptions.map((key) => (
                                <label key={key}>
                                    <input
                                        type="checkbox"
                                        className="btn btn-sm"
                                        checked={selectedStatus === key}
                                        onChange={() => onStatusChange(key)}
                                        aria-label={statusLabels[key] ?? t(`status.${key.toLowerCase()}`)}
                                    />
                                </label>
                            ))}

                            <input
                                className="btn btn-square btn-sm"
                                type="reset"
                                value="×"
                                onClick={() => onStatusChange("TOUS")}
                            />
                        </form>
                    </div>
                )}
                {showNewFilter && (
                    <div className="space-y-2 pt-2 border-t border-base-200">
        <span className="text-xs font-bold text-gray-500 uppercase tracking-wider block">
            {t("professeur.etudiant_section_title")}
        </span>

                        <form className="filter flex flex-wrap gap-2">
                            <label>
                                <input
                                    type="checkbox"
                                    className="btn btn-xs"
                                    checked={!onlyNew}
                                    onChange={() => onOnlyNewChange(false)}
                                    aria-label={t("status.tous") ?? "Tous"}
                                />
                            </label>

                            <label>
                                <input
                                    type="checkbox"
                                    className="btn btn-xs"
                                    checked={onlyNew}
                                    onChange={() => onOnlyNewChange(true)}
                                    aria-label={t("actions.only_news") ?? "Nouveaux uniquement"}

                                />

                            </label>

                            <input
                                className="btn btn-square btn-xs"
                                type="reset"
                                value="×"
                                onClick={() => onOnlyNewChange(false)}
                            />
                        </form>
                    </div>
                )}
                {showDomainFilter && (
                    <div className="space-y-2 pt-2 border-t border-base-200">
                        <span className="text-xs font-bold text-gray-500 uppercase tracking-wider block">
                            {t("offre.domaine")}
                        </span>

                        <form className="filter flex flex-wrap gap-2">
                            <label>
                                <input
                                    type="checkbox"
                                    className="btn btn-xs"
                                    checked={selectedDomain === "TOUS"}
                                    onChange={() => onDomainChange("TOUS")}
                                    aria-label={t("status.tous") ?? "Tous"}
                                />
                            </label>

                            {availableDomains.map((domain) => {
                                const key = getDepartmentKey(domain);
                                const translated = key ? t(`departement.${key}`, domain) : domain;

                                return (
                                    <label key={domain}>
                                        <input
                                            type="checkbox"
                                            className="btn btn-xs"
                                            checked={selectedDomain === domain}
                                            onChange={() => onDomainChange(domain)}
                                            aria-label={translated}
                                        />
                                    </label>
                                );
                            })}

                            <input
                                className="btn btn-square btn-xs"
                                type="reset"
                                value="×"
                                onClick={() => onDomainChange("TOUS")}
                            />
                        </form>
                    </div>
                )}

                {effectiveTownFilter && (
                    <div className="space-y-2 pt-2 border-t border-base-200">
                        <span className="text-xs font-bold text-gray-500 uppercase tracking-wider block">
                            {t("offre.lieu")}
                        </span>

                        <form className="filter flex flex-wrap gap-2">
                            <label>
                                <input
                                    type="checkbox"
                                    className="btn btn-xs"
                                    checked={selectedTown === "TOUS"}
                                    onChange={() => onTownChange("TOUS")}
                                    aria-label={t("status.tous") ?? "Tous"}
                                />
                            </label>

                            {availableTowns.map((town) => (
                                <label key={town}>
                                    <input
                                        type="checkbox"
                                        className="btn btn-xs"
                                        checked={selectedTown === town}
                                        onChange={() => onTownChange(town)}
                                        aria-label={town}
                                    />
                                </label>
                            ))}

                            <input
                                className="btn btn-square btn-xs"
                                type="reset"
                                value="×"
                                onClick={() => onTownChange("TOUS")}
                            />
                        </form>
                    </div>
                )}

                {showOfferFilter && (
                    <div className="space-y-2 pt-2 border-t border-base-200">
                        <span className="text-xs font-bold text-gray-500 uppercase tracking-wider block">
                            {t("candidature.position")}
                        </span>

                        <form className="filter flex flex-wrap gap-2">
                            <label>
                                <input
                                    type="checkbox"
                                    className="btn btn-xs"
                                    checked={selectedOfferId === null || selectedOfferId === "TOUS"}
                                    onChange={() => onOfferChange(null)}
                                    aria-label={t("status.tous") ?? "Tous"}
                                />
                            </label>

                            {availableOffers.map((offer) => (
                                <label key={offer.id}>
                                    <input
                                        type="checkbox"
                                        className="btn btn-xs"
                                        checked={selectedOfferId === offer.id}
                                        onChange={() => onOfferChange(offer.id)}
                                        aria-label={offer.title}
                                    />
                                </label>
                            ))}

                            <input
                                className="btn btn-square btn-xs"
                                type="reset"
                                value="×"
                                onClick={() => onOfferChange(null)}
                            />
                        </form>
                    </div>
                )}

            </div>
        </details>
    );
}
import { useTranslation } from "react-i18next";
import { useCallback, useEffect, useMemo, useState } from "react";
import DashboardSummaryCard from "../../component/Design/Dashboard/DashboardSummaryCard.jsx";
import DashboardSection from "../../component/Design/Dashboard/DashboardSection.jsx";
import CvListItem from "../../component/Design/Lists/CvListItem.jsx";
import OfferListItem from "../../component/Design/Lists/OfferListItem.jsx";
import CandidatureListItem from "../../component/Design/Lists/CandidatureListItem.jsx";
import ExpandableList from "../../component/Design/Lists/ExpandableList.jsx";
import SearchBar from "../../component/Design/Bars/SearchBar.jsx";
import FilterBar from "../../component/Design/Bars/FilterBar.jsx";
import {
    getOffresEnAttente, getCvsEnAttente, getCandidaturesByStatus, getContratByCandidatureId, rappelerSignatureContrat,
    getMetric, obtenirDonneesMetrique
} from "../../api/gestionnaire.jsx";
import { getNotifications, marquerNotificationLue } from "../../api/notification.jsx";
import { useNavigate } from "react-router-dom";
import EmptyContentMessage from "../../component/Design/EmptyContentMessage.jsx";
import { useFilters } from "../../utils/useFilters.jsx";
import WelcomeMessage from "../../component/Design/WelcomeMessage.jsx";
import Sort from "../../component/Design/Sort.jsx";
import toast from "react-hot-toast";
import DashboardMetricSection from "../../component/Design/Dashboard/DashboardMetricSection.jsx";
import {formatCardValue, metricConfig} from "../../config/MetricConfig.jsx";
import {removeSuffixRole} from "../../enum/Role.jsx";
import ListItem from "../../component/Design/Lists/ListItem.jsx";
import EtudiantListItem from "../../component/Design/Lists/EtudiantListItem.jsx";
import ProfesseurListItem from "../../component/Design/Lists/ProfesseurListItem.jsx";
import EmployeurListItem from "../../component/Design/Lists/EmployeurListItem.jsx";

const trierParDate = (items, getDate, ordre) => {
    return [...items].sort((itemA, itemB) => {
        const dateA = new Date(getDate(itemA) || 0).getTime();
        const dateB = new Date(getDate(itemB) || 0).getTime();

        return ordre === "asc" ? dateA - dateB : dateB - dateA;
    });
};

const GestionnaireHome = ({ user }) => {
    const { t, i18n } = useTranslation();
    const navigate = useNavigate();
    const [cvs, setCvs] = useState([]);
    const [offres, setOffres] = useState([]);
    const [candidaturesContratCree, setCandidaturesContratCree] = useState([]);
    const [error, setError] = useState(null);
    const [sortContratsOrder, setSortContratsOrder] = useState("desc");
    const [sortCvsOrder, setSortCvsOrder] = useState("desc");
    const [sortOffresOrder, setSortOffresOrder] = useState("desc");
    const [isInitialLoading, setIsInitialLoading] = useState(true);
    const [activeMetrique, setActiveMetrique] = useState(null);
    const [donneesMetrique, setDonneesMetrique] = useState([]);
    const [chargementMetrique, setChargementMetrique] = useState(false)
    const [statsMetrique, setStatsMetrique] = useState({
        "etudiants": {
            "etudiantInscrits": '-',
            "aucunStageTrouve": '-',
            "stageTrouve": '-',
            "tauxPlacement": '-',
            "cvVerification": '-'
        },
        "professeurs": {
            "professeurInscrit" : '-',
            "professeurEleve": '-',
            "professeurSansEleve": '-',
            "moyenneEleve": '-'
        },
        "employeurs": {
            "employeursInscrits": '-',
            "offresActives": '-',
            "offreVerification": '-',
            "offreSansStagiaire" : '-',
            "tauxOffres" : "-"
        },
        "contrats": {
            "nombreContratASigner" : '-',
            "contratSigne" : '-',
            "nombreContratGenerer" : '-',
            "contratBloque" : '-',
            "tauxFinalisation" : "-"
        }
    })

    const allowedSections = metricConfig.filter((section) => {
        const allowed = section.roles ?? section.role;
        return !allowed || (Array.isArray(allowed) && allowed.includes(removeSuffixRole(user?.role)));
    });
    const [activeTabId, setActiveTabId] = useState(allowedSections[0]?.id ?? "");
    const activeCategory =
        allowedSections.find((cat) => cat.id === activeTabId) ?? allowedSections[0];
    const sectionTabs = allowedSections.map((category) => ({
        id: category.id,
        label: t(category.title),
    }));

    const contratsTries = useMemo(() => [...candidaturesContratCree].sort((a, b) => {
        const dateA = Date.parse(a.dateCreationContrat || "");
        const dateB = Date.parse(b.dateCreationContrat || "");
        if (Number.isNaN(dateA) !== Number.isNaN(dateB)) return Number.isNaN(dateA) ? 1 : -1;
        const comparaison = (Number.isNaN(dateA) ? 0 : dateA - dateB) || (a.contratId || 0) - (b.contratId || 0);
        return sortContratsOrder === "asc" ? comparaison : -comparaison;
    }), [candidaturesContratCree, sortContratsOrder]);

    const cvFilters = useFilters(cvs, {
        getDomain: (cv) => cv.etudiant?.department,
        getSearchableText: (cv) => `${cv.etudiant?.firstName || ""} ${cv.etudiant?.lastName || ""} ${cv.fileName || ""}`,
    });

    const offreFilters = useFilters(offres, {
        getDomain: (o) => o.domain,
        getStatus: (o) => o.statut,
        getSearchableText: (o) => `${o.title || ""} ${o.description || ""}`,
    });

    const handleSearchChange = (term) => {
        cvFilters.setSearchTerm(term);
        offreFilters.setSearchTerm(term);
    };

    const handleDomainChange = (domain) => {
        cvFilters.setSelectedDomain(domain);
        offreFilters.setSelectedDomain(domain);
    };

    const combinedDomains = useMemo(() => {
        return Array.from(
            new Set([...cvFilters.availableDomains, ...offreFilters.availableDomains])
        );
    }, [cvFilters.availableDomains, offreFilters.availableDomains]);

    const cvsFiltresRecents = useMemo(
        () => trierParDate(cvFilters.itemsFiltres, (cv) => cv.uploadDate, sortCvsOrder),
        [cvFilters.itemsFiltres, sortCvsOrder]
    );

    const offresFiltreesRecentes = useMemo(
        () => trierParDate(offreFilters.itemsFiltres, (offer) => offer.createdAt, sortOffresOrder),
        [offreFilters.itemsFiltres, sortOffresOrder]
    );


    const hasActiveFilters = cvFilters.searchTerm.trim() !== "" || cvFilters.selectedDomain !== "TOUS";

    const getSectionCountLabel = (filteredCount, totalCount, singularKey, pluralKey = singularKey) => {
        if (hasActiveFilters) {
            return t(filteredCount > 1 ? "dashboard.results_count" : "dashboard.result_count", {
                count: filteredCount
            });
        }

        return t(totalCount > 1 ? pluralKey : singularKey, { count: totalCount });
    };

    const sectionCountClassName = "rounded-full bg-slate-100 px-3 py-1 text-xs font-semibold text-[#043462]";

    const marquerNotificationLueSiExiste = async (type, id) => {
        try {
            const notifications = await getNotifications(user.id);
            const notification = notifications.find(
                (n) =>
                    n.notificationType === type &&
                    !n.estLu &&
                    String(n.urlCible).endsWith(`/${id}`)
            );

            if (notification) {
                await marquerNotificationLue(notification.id);
            }
        } catch (err) {
            console.error("Erreur lors du marquage de la notification :", err);
        }
    };

    const handleViewCv = async (cv) => {
        await marquerNotificationLueSiExiste("CV_ATTENTE_VALIDATION", cv.id);
        navigate("/gestionnaire/cvs/details", {
            state: {cv, from: "/gestionnaire"}
        });
    };

    const handleViewOffer = async (offer) => {
        await marquerNotificationLueSiExiste("OFFRE_ATTENTE_VALIDATION", offer.id);
        navigate("/gestionnaire/offres/details", {
            state: {offer, from: "/gestionnaire"}
        });
    };

    const handleViewCandidature = (candidature) => {
        console.log(candidature)
        navigate(`/gestionnaire/candidatures/${candidature.id}/contrat`, {
            state: { candidature, from: "/gestionnaire" }
        });
    };

    const chargerCvs = useCallback(async () => {
        try {
            const data = await getCvsEnAttente();
            setCvs(data || []);
            setError(null);
        } catch (err) {
            setError("error.generic");
        }
    }, []);

    const chargerOffres = useCallback(async () => {
        try {
            const data = await getOffresEnAttente();
            setOffres(data || []);
        } catch (err) {
            console.log(err);
        }
    }, []);

    const chargerCandidaturesContrat = useCallback(async () => {
        try {
            const contratCreeData = await getCandidaturesByStatus("CONTRAT_CREE");
            const candidaturesAvecContrat = await Promise.all((contratCreeData || []).map(async candidature => {
                try {
                    const contrat = await getContratByCandidatureId(candidature.id);
                    if (!contrat) return null;
                    const premieresSignaturesCompletes = Boolean(contrat.dateSignatureEtudiant && contrat.dateSignatureEmployeur);
                    return {
                        ...candidature,
                        contratId: contrat.id,
                        dateCreationContrat: contrat.createdAt,
                        contratASigner: premieresSignaturesCompletes && !contrat.dateSignatureGestionnaire,
                        contratSigne: premieresSignaturesCompletes && Boolean(contrat.dateSignatureGestionnaire),
                    };
                } catch (err) {
                    console.error(err);
                    return null;
                }
            }));
            setCandidaturesContratCree(candidaturesAvecContrat.filter(Boolean));
        } catch (err) {
            console.log(err);
        }
    }, []);

    const chargerDonnees = useCallback(async () => {
        await Promise.all([
            chargerCvs(),
            chargerOffres(),
            chargerCandidaturesContrat(),
        ]);
    }, [chargerCvs, chargerOffres, chargerCandidaturesContrat]);

    const chargementMetriqueApi = useCallback(async (card) => {
        if (activeMetrique === card.id) return;

        setActiveMetrique(card.id);

        if (!card.endpoint) {
            setActiveMetrique(null);
            setDonneesMetrique([]);
            return;
        }

        setChargementMetrique(true);
        try {
            const data = await obtenirDonneesMetrique(card.endpoint);
            setDonneesMetrique(Array.isArray(data) ? data : []);
        } catch (err) {
            console.error("Erreur lors du chargement de la métrique :", err);
            setDonneesMetrique([]);
        } finally {
            setChargementMetrique(false);
        }
    }, [activeMetrique]);

    const rendreLigneGenerique = (item, section) => {
        const titre =
            item.fullName ||
            [item.firstName, item.lastName].filter(Boolean).join(" ") ||
            item.title ||
            item.name ||
            `#${item.id}`;

        const sousTitre = item.email || item.department || item.domain || null;
        const metaInfo = item.statut || item.status || null;

        return (
            <ListItem
                key={item.id}
                variant="row"
                tone={section?.tone || "blue"}
                icon={section?.icon ? <section.icon className="size-4" /> : null}
                title={titre}
                subtitle={sousTitre}
                meta={metaInfo}
                onClick={() => console.log("Item sélectionné :", item)}
            />
        );
    };

    useEffect(() => {
        chargerDonnees().finally(() => setIsInitialLoading(false));
    }, [chargerDonnees]);



    const handleRappelerSignature = async (candidature) => {
        try {
            const nombre = await rappelerSignatureContrat(candidature.contratId);
            toast.success(t(nombre > 0 ? "dashboard.reminder_sent" : "dashboard.no_signature_to_remind"));
        } catch {
            toast.error(t("error.generic"));
        }
    };

    const formaterDateFooter = (value, labelKey) => {
        const date = value ? new Date(value) : null;
        if (!date || Number.isNaN(date.getTime())) return null;
        return (
            <span>{t(labelKey)} <time dateTime={value}>
                {date.toLocaleString(i18n.language || "fr", { dateStyle: "short", timeStyle: "short" })}
            </time></span>
        );
    };

    const adapterResumeContrat = (item) => {
        const contrat = item?.contrat || {};
        const cand = item?.candidature || {};
        const signaturesEtudiantEmployeurOk = Boolean(
            contrat.dateSignatureEtudiant && contrat.dateSignatureEmployeur
        );

        return {
            ...cand,
            id: cand.id ?? contrat.candidatureId,
            contratId: contrat.id,
            dateCreationContrat: contrat.createdAt,
            contratASigner: signaturesEtudiantEmployeurOk && !contrat.dateSignatureGestionnaire,
            contratSigne:
                Boolean(cand.contratSigne) ||
                (signaturesEtudiantEmployeurOk && Boolean(contrat.dateSignatureGestionnaire)),
        };
    };

    const contratsMetriqueAdaptes = useMemo(
        () => donneesMetrique.map(adapterResumeContrat),
        [donneesMetrique]
    );

    const vueCandidature = {
        items: contratsMetriqueAdaptes,
        totalCount: contratsMetriqueAdaptes.length,
        singularKey: "dashboard.contrat_generated",
        pluralKey: "dashboard.contrat_generated_plural",
        emptyMessage: contratsMetriqueAdaptes.length === 0 ? t("dashboard.no_contracts_to_sign") : "",
        sortOrder: sortContratsOrder,
        onSortChange: setSortContratsOrder,
        renderItem: (candidature) => (
            <CandidatureListItem
                key={candidature.id}
                candidature={candidature}
                onClick={() => handleViewCandidature(candidature)}
                actionLabel={t("dashboard.view_contract")}
                onRappel={handleRappelerSignature}
            />
        ),
    };

    const vueEtudiants = {
        items: donneesMetrique,
        totalCount: donneesMetrique.length,
        singularKey: "dashboard.etudiant",
        pluralKey: "dashboard.etudiant_plural",
        emptyMessage: donneesMetrique.length === 0 ? t("dashboard.no_student") : "",
        renderItem: (etudiant) => (
            <EtudiantListItem
                key={etudiant.id}
                etudiant={etudiant}
                showDemandeStage={false}
            />
        ),
    };

    const vueProfesseur = {
        items: donneesMetrique,
        totalCount: donneesMetrique.length,
        singularKey: "dashboard.professeur",
        pluralKey: "dashboard.professeur_plural",
        emptyMessage: donneesMetrique.length === 0 ? t("dashboard.no_teacher") : "",
        renderItem: (professeur) => (
            <ProfesseurListItem
                key={professeur.id}
                professeur={professeur}
                nbStudent={professeur.nombreEleveACharge}
            />
        ),
    };

    const vueOffre= {
        items: donneesMetrique,
        totalCount: donneesMetrique.length,
        singularKey: "dashboard.offer_count",
        pluralKey: "dashboard.offer_count_plural",
        emptyMessage: donneesMetrique.length === 0 ? t("offre.no_offers") : t("offre.no_matching_offers"),
        renderItem: (offer) => (
            <OfferListItem
                key={offer.id}
                offer={offer}
                footer={formaterDateFooter(offer.createdAt, "dashboard.offer_created_on")}
                onClick={() => handleViewOffer(offer)}
                actionLabel={t("dashboard.view_offer")}
                actionClassName="bg-[#043462] text-white hover:bg-[#03284d]"
            />
        )
    }

    const vuesParMetrique = {
        cvVerification: {
            title: t("cv.pending_cvs_title"),
            items: cvsFiltresRecents,
            totalCount: cvs.length,
            singularKey: "dashboard.cv_count",
            pluralKey: "dashboard.cv_count_plural",
            emptyMessage: cvs.length === 0 ? t("cv.none_pending") : t("offre.no_matching_offers"),
            sortOrder: sortCvsOrder,
            onSortChange: setSortCvsOrder,
            renderItem: (cv) => (
                <CvListItem
                    key={cv.id}
                    cv={cv}
                    footer={formaterDateFooter(cv.uploadDate, "dashboard.cv_uploaded_on")}
                    onClick={() => handleViewCv(cv)}
                    actionLabel={t("dashboard.view_cv")}
                    actionClassName="bg-[#043462] text-white hover:bg-[#03284d]"
                />
            ),
        },
        offreVerification: {
            ...vueOffre,
            title: t("offre.pending_offers")
        },
        nombreContratGenerer: {
            title: t("dashboard.contrat_generated"),
            items: candidaturesContratCree,
            totalCount: candidaturesContratCree.length,
            singularKey: t("dashboard.contrat_generated"),
            pluralKey: t("dashboard.contrat_generated_plural"),
            emptyMessage: candidaturesContratCree.length === 0 ? t("dashboard.no_contracts_to_sign") : t(""),
            sortOrder: sortOffresOrder,
            onSortChange: setSortOffresOrder,
            renderItem: (candidature) => (
                <CandidatureListItem
                    key={candidature.id}
                    candidature={candidature}
                    onClick={() => handleViewCandidature(candidature)}
                    actionLabel={t("dashboard.view_contract")}
                    onRappel={handleRappelerSignature}
                />
            ),
        },
        etudiantInscrits: {
            ...vueEtudiants,
            title: t("dashboard.gestionnaire.etudiants_inscrits"),
        },
        aucunStageTrouve: {
            ...vueEtudiants,
            title: t("dashboard.gestionnaire.aucun_stage_trouve"),
        },
        stageTrouve: {
            ...vueEtudiants,
            title: t("dashboard.gestionnaire.stage_trouve"),
        },
        professeurInscrit: {
            ...vueProfesseur,
            title: t("dashboard.gestionnaire.professeur_inscrit")
        },
        professeurEleve: {
            ...vueProfesseur,
            title: t("dashboard.gestionnaire.professeur_eleves")
        },
        professeurSansEleve: {
            ...vueProfesseur,
            title: t("dashboard.gestionnaire.professeur_sans_eleves")
        },
        employeursInscrits: {
            title: t("dashboard.gestionnaire.employeur_inscrit"),
            items: donneesMetrique,
            totalCount: donneesMetrique.length,
            singularKey: "dashboard.professeur",
            pluralKey: "dashboard.professeur_plural",
            emptyMessage: donneesMetrique.length === 0 ? t("dashboard.no_teacher") : "",
            renderItem: (employeur) => (
                <EmployeurListItem
                    key={employeur.id}
                    employeur={employeur}
                />
            ),
        },
        offresActives : {
            ...vueOffre,
            title: t("dashboard.gestionnaire.offre_active")
        },
        offreSansStagiaire : {
            ...vueOffre,
            title: t("dashboard.gestionnaire.offre_sans_stagiaire")
        },
        nombreContratASigner:{
            ...vueCandidature,
            title: t("dashboard.gestionnaire.nombre_contrat_a_signer"),
        },
        template: {
            title: t(""),
            items: [],
            totalCount: [].length,
            singularKey: "",
            pluralKey: "",
            emptyMessage: [].length === 0 ? t("") : t(""),
            sortOrder: sortOffresOrder,
            onSortChange: setSortOffresOrder,
            renderItem: (offer) => (
                <OfferListItem
                    key={offer.id}
                    offer={offer}
                    footer={formaterDateFooter(offer.createdAt, "")}
                    onClick={() => handleViewOffer(offer)}
                    actionLabel={t("")}
                />
            ),
        }
    };


    const activeCard = activeCategory?.cards.find((c) => c.id === activeMetrique);

    const vueActive = activeMetrique
        ? vuesParMetrique[activeMetrique] ?? {
        title: activeCard ? t(activeCard.label) : "",
        items: donneesMetrique,
        totalCount: donneesMetrique.length,
        singularKey: "dashboard.result_count",
        pluralKey: "dashboard.results_count",
        emptyMessage: t("dashboard.no_results", ""),
        renderItem: (item) =>
            rendreLigneGenerique(item, {
                tone: activeCategory?.tone,
                icon: activeCard?.icon,
            }),
    }
        : null;

    useEffect(() => {
        if (!allowedSections.some((cat) => cat.id === activeTabId)) {
            setActiveTabId(allowedSections[0]?.id ?? "");
        }
    }, [allowedSections, activeTabId]);

    useEffect(() => {
        const getMetrique = async () => {
            setStatsMetrique(await getMetric());
        };

        getMetrique();
    }, []);


    return (
        <div className="pt-5 h-full">
                <div className="mx-auto flex w-full max-w-7xl flex-col gap-5 px-4">
                <WelcomeMessage user={user}/>
                    {!vueActive && (
                        <>
                            <SearchBar
                            value={cvFilters.searchTerm}
                            onChange={handleSearchChange}
                            onClear={() => handleSearchChange("")}
                            placeholder={t("dashboard.search_placeholder")}
                            className="mx-auto max-w-4xl"
                            />

                            <FilterBar
                            selectedDomain={cvFilters.selectedDomain}
                            onDomainChange={handleDomainChange}
                            availableDomains={combinedDomains}
                            className="mx-auto max-w-4xl"
                            />
                        </>
                        )}

                {activeCategory && (
                    <DashboardMetricSection
                        tabs={sectionTabs}
                        activeTabId={activeTabId}
                        tone={activeCategory.tone}
                        onTabChange={setActiveTabId}
                    >
                        {activeCategory.cards.map((card) => (
                            <DashboardSummaryCard
                                key={card.id}
                                icon={card.icon}
                                tone={activeCategory.tone}
                                label={t(card.label)}
                                value={formatCardValue(
                                    statsMetrique?.[activeCategory.dataKey]?.[card.key],
                                    card.suffix)}
                                onClick={() => chargementMetriqueApi(card)}
                                onClickIsGlobal={true}
                            />
                        ))}
                    </DashboardMetricSection>
                )}
                {!vueActive && (
                <div className="flex flex-col gap-5 pb-4">
                    <DashboardSection
                        title={t("cv.pending_cvs_title")}
                        collapsible
                        headerAction={
                            <span className={sectionCountClassName}>
                                {getSectionCountLabel(cvsFiltresRecents.length, cvs.length, "dashboard.cv_count", "dashboard.cv_count_plural")}
                            </span>
                        }
                    >
                        {!isInitialLoading && cvsFiltresRecents.length === 0 && !error ? (
                            <EmptyContentMessage
                                message={cvs.length === 0 ? t("cv.none_pending") : t("offre.no_matching_offers")}
                            />
                        ) : (
                            <div className="space-y-3">
                                <div className="flex justify-end">
                                    <Sort sortOrder={sortCvsOrder} onSortChange={setSortCvsOrder} />
                                </div>
                                {cvsFiltresRecents.map((cv) => (
                                    <CvListItem
                                        key={cv.id}
                                        cv={cv}
                                        footer={formaterDateFooter(cv.uploadDate, "dashboard.cv_uploaded_on")}
                                        onClick={() => handleViewCv(cv)}
                                        actionLabel={t("dashboard.view_cv")}
                                        actionClassName="bg-[#043462] text-white hover:bg-[#03284d]"
                                    />
                                ))}
                            </div>
                        )}
                    </DashboardSection>

                    <DashboardSection
                        title={t("offre.pending_offers")}
                        collapsible
                        headerAction={
                            <span className={sectionCountClassName}>
                                {getSectionCountLabel(offresFiltreesRecentes.length, offres.length, "dashboard.offer_count", "dashboard.offer_count_plural")}
                            </span>
                        }
                    >
                        {!isInitialLoading && offresFiltreesRecentes.length === 0 ? (
                            <EmptyContentMessage
                                message={offres.length === 0 ? t("offre.no_offers") : t("offre.no_matching_offers")}
                            />
                        ) : (
                            <div className="space-y-3">
                                <div className="flex justify-end">
                                    <Sort sortOrder={sortOffresOrder} onSortChange={setSortOffresOrder} />
                                </div>
                                {offresFiltreesRecentes.map((offer) => (
                                    <OfferListItem
                                        key={offer.id}
                                        offer={offer}
                                        footer={formaterDateFooter(offer.createdAt, "dashboard.offer_created_on")}
                                        onClick={() => handleViewOffer(offer)}
                                        actionLabel={t("dashboard.view_offer")}
                                        actionClassName="bg-[#043462] text-white hover:bg-[#03284d]"
                                    />
                                ))}
                            </div>
                        )}
                    </DashboardSection>
                    <DashboardSection
                        title={t("dashboard.contracts_title")}
                        headerAction={
                            <span className={sectionCountClassName}>
                                {t(candidaturesContratCree.length > 1 ? "dashboard.application_count_plural" : "dashboard.application_count", { count: candidaturesContratCree.length })}
                            </span>
                        }
                    >
                        {!isInitialLoading && candidaturesContratCree.length === 0 ? (
                            <EmptyContentMessage
                                message={t("dashboard.no_contracts_to_sign")}
                            />
                        ) : (
                            <div>
                                <div className="mb-3 flex justify-end">
                                    <Sort sortOrder={sortContratsOrder} onSortChange={setSortContratsOrder}
                                          title={t("dashboard.sort_contract_creation")} />
                                </div>
                            <ExpandableList
                                items={contratsTries}
                                limit={3}
                                expandLabel={t("dashboard.view_more", "Voir plus")}
                                collapseLabel={t("dashboard.view_less", "Voir moins")}
                                renderItem={(candidature) => (
                                    <CandidatureListItem
                                        key={candidature.id}
                                        candidature={candidature}
                                        onClick={() => handleViewCandidature(candidature)}
                                        actionLabel={t("dashboard.view_contract")}
                                        onRappel={handleRappelerSignature}
                                    />
                                )}
                            />
                            </div>
                        )}
                    </DashboardSection>
                </div>
                )}
            </div>
            {vueActive && (
                <div className="mt-5 pe-25 ps-25">
                    <DashboardSection
                        title={vueActive.title}
                        headerAction={
                            <span className={sectionCountClassName}>
                    {getSectionCountLabel(
                        vueActive.items.length,
                        vueActive.totalCount,
                        vueActive.singularKey,
                        vueActive.pluralKey
                    )}
                </span>
                        }
                    >
                        {!isInitialLoading && vueActive.items.length === 0 ? (
                            <EmptyContentMessage message={vueActive.emptyMessage} />
                        ) : (
                            <div className="space-y-3">
                                {vueActive.onSortChange && (
                                    <div className="flex justify-end">
                                        <Sort sortOrder={vueActive.sortOrder} onSortChange={vueActive.onSortChange} />
                                    </div>
                                )}
                                {vueActive.items.map(vueActive.renderItem)}
                            </div>
                        )}
                    </DashboardSection>
                </div>
                )}
            </div>
    );
};

export default GestionnaireHome;
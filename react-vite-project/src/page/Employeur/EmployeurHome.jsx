import React, { useEffect, useRef, useState } from "react";
import { useNavigate } from "react-router-dom";
import OffreStageCard from "../../component/Design/Cards/OffreStageCard.jsx";
import { getOffresEmployeur, getCandidaturesEmployeur, getEntrevuesEmployeur } from "../../api/employeur.jsx";
import { useTranslation } from "react-i18next";
import SearchBar from "../../component/Design/Bars/SearchBar.jsx";
import FilterBar from "../../component/Design/Bars/FilterBar.jsx";
import { useFilters } from "../../utils/useFilters.jsx";
import EmptyContentMessage from "../../component/Design/EmptyContentMessage.jsx";
import { getNotifications, marquerNotificationLue } from "../../api/notification.jsx";
import { useNotificationTrigger } from "../../component/Notification/UtilNotification.jsx";
import WelcomeMessage from "../../component/Design/WelcomeMessage.jsx";
import LoadingSpinner from "../../component/Design/LoadingSpinner.jsx";
import useSessionPrete from "../../utils/useSessionPrete.js";
import Sort from "../../component/Design/Bars/Sort.jsx";
import { statutCandidatureEmployeur } from "../../utils/candidatureActions.js";
import DashboardSummaryCard from "../../component/Design/Dashboard/DashboardSummaryCard.jsx";
import DashboardMetricSection from "../../component/Design/Dashboard/DashboardMetricSection.jsx";
import Agenda from "../../component/Entrevue/Agenda.jsx";
import SignedContractDocument from "../../component/Contrat/SignedContractDocument.jsx";
import CompletedEvaluationDocument from "../../component/Evaluation/CompletedEvaluationDocument.jsx";
import "../../css/EmployeurHome.css";
import { getContratByCandidatureId } from "../../api/gestionnaire.jsx";
import { obtenirEvaluationStagiairePDF } from "../../api/pdf.jsx";
import { verifierDisponibiliteEvaluation } from "../../utils/evaluationStagiaire.jsx";
import { FaBell, FaBriefcase, FaCalendarAlt, FaCheckCircle, FaClipboardCheck, FaClock, FaFileAlt, FaPenNib, FaTimesCircle } from "react-icons/fa";

const contratEstSigne = contrat => Boolean(contrat?.dateSignatureEmployeur
    && contrat?.dateSignatureEtudiant && contrat?.dateSignatureGestionnaire);

const contractMetrics = ["contractsToSign", "contractsInProgress", "contractsSigned"];
const evaluationMetrics = ["evaluationsToComplete", "evaluationsCompleted"];

const EmployeurHome = ({ user }) => {
    const { t } = useTranslation();
    const navigate = useNavigate();
    const triggerNotifications = useNotificationTrigger(state => state.triggerRefresh);
    const sessionPrete = useSessionPrete();

    const [offres, setOffres] = useState([]);
    const [candidatures, setCandidatures] = useState([]);
    const [entrevues, setEntrevues] = useState([]);
    const [selectedOfferId, setSelectedOfferId] = useState(null);
    const [sortOrder, setSortOrder] = useState("desc");
    const [selectedActions, setSelectedActions] = useState("TOUS");
    const [activeMetric, setActiveMetric] = useState(null);
    const [activeCategoryId, setActiveCategoryId] = useState("applications");
    const initialMetricSelected = useRef(false);
    const [loadingOffres, setLoadingOffres] = useState(true);
    const [loadingCandidatures, setLoadingCandidatures] = useState(true);
    const [loadingEntrevues, setLoadingEntrevues] = useState(true);
    const [loadingContrats, setLoadingContrats] = useState(true);
    const [entrevuesError, setEntrevuesError] = useState(false);
    const [contrats, setContrats] = useState({});
    const [contratsError, setContratsError] = useState(false);
    const [evaluationsRemises, setEvaluationsRemises] = useState({});
    const [loadingEvaluations, setLoadingEvaluations] = useState(true);
    const [evaluationsError, setEvaluationsError] = useState(false);
    const [scrollRequest, setScrollRequest] = useState(0);
    const [focusedCandidatureId, setFocusedCandidatureId] = useState(null);
    const [selectedDate, setSelectedDate] = useState("");
    const firstResultRef = useRef(null);
    const lastScrollRequest = useRef(0);
    const resultsRef = useRef(null);

    const offreFilters = useFilters(offres, {
        getDomain: (o) => o.domain,
        getStatus: (o) => o.statut,
        getSearchableText: (o) => [
            o.title,
            o.description,
            ...candidatures
                .filter((c) => c.offreId === o.id)
                .map((c) => `${c.etudiantFirstName || ""} ${c.etudiantLastName || ""}`),
        ].join(" "),
    });

    const nouvellesCandidatures = candidatures.filter(c => statutCandidatureEmployeur(c) === "SOUMISE");
    const candidaturesAcceptees = candidatures.filter(c => ["ACCEPTEE", "STAGE_TROUVE", "CONTRAT_CREE", "CONTRAT_SIGNE"].includes(c.statut)
        && statutCandidatureEmployeur(c) !== "OFFRE_DECLINEE");
    const stagesDeclines = candidatures.filter(c => statutCandidatureEmployeur(c) === "OFFRE_DECLINEE");
    const candidaturesAAccepter = candidatures.filter(c => statutCandidatureEmployeur(c) === "ENTREVUE_PLANIFIEE"
        && !c.actionsDesactivees && entrevues.some(e => String(e.candidatureId) === String(c.id) && e.statut === "TERMINEE"));
    const candidaturesAPlanifier = candidatures.filter(c => statutCandidatureEmployeur(c) === "RETENUE_POUR_ENTREVUE"
        && !c.actionsDesactivees && !entrevues.some(e => String(e.candidatureId) === String(c.id)));
    const entrevuesPlanifiees = entrevues.filter(e => ["A_CONFIRMER", "CONFIRMEE"].includes(e.statut));
    const entrevuesEnAttente = entrevues.filter(e => e.statut === "A_CONFIRMER");
    const candidaturesAvecContrat = candidatures.filter(c => ["CONTRAT_CREE", "CONTRAT_SIGNE"].includes(c.statut));
    const contratsASigner = candidaturesAvecContrat.filter(c => contrats[c.id] && !contrats[c.id].dateSignatureEmployeur);
    const signaturesEnCours = candidaturesAvecContrat.filter(c => contrats[c.id]?.dateSignatureEmployeur
        && !contratEstSigne(contrats[c.id]));
    const contratsSignes = candidaturesAvecContrat.filter(c => contratEstSigne(contrats[c.id]));
    const evaluationsACompleter = contratsSignes.filter(c => evaluationsRemises[c.id] === false
        && verifierDisponibiliteEvaluation(offres.find(o => o.id === c.offreId)?.endDate));
    const evaluationsCompletees = contratsSignes.filter(c => evaluationsRemises[c.id] === true);
    const statutsEvaluation = Object.fromEntries([
        ...evaluationsACompleter.map(c => [c.id, "evaluationStatusToComplete"]),
        ...evaluationsCompletees.map(c => [c.id, "evaluationStatusCompleted"]),
    ]);
    const metricCandidatures = activeMetric === "newApplications" ? nouvellesCandidatures
        : activeMetric === "applicationsToAccept" ? candidaturesAAccepter
        : activeMetric === "applicationsAccepted" ? candidaturesAcceptees
        : activeMetric === "internshipsDeclined" ? stagesDeclines
        : activeMetric === "interviewsToPlan" ? candidaturesAPlanifier
        : activeMetric === "contractsToSign" ? contratsASigner
        : activeMetric === "contractsInProgress" ? signaturesEnCours
        : activeMetric === "contractsSigned" ? contratsSignes
        : activeMetric === "evaluationsToComplete" ? evaluationsACompleter
        : activeMetric === "evaluationsCompleted" ? evaluationsCompletees : candidatures;
    const statutFiltre = { DESACTIVEES: "OFFRE_DECLINEE", REFUSEES: "REFUSEE", CONVOCATIONS_REFUSEES: "ENTREVUE_REFUSEE" }[selectedActions];
    const filtrerCandidature = candidature => selectedActions === "TOUS"
        || (selectedActions === "ACTIVES" ? statutCandidatureEmployeur(candidature) !== "OFFRE_DECLINEE"
            : statutCandidatureEmployeur(candidature) === statutFiltre);
    const candidaturesFiltrees = metricCandidatures.filter(filtrerCandidature);
    const isOfferMetric = ["offers", "pendingOffers"].includes(activeMetric);

    const filteredOffres = offreFilters.itemsFiltres.filter((o) => {
        if (activeMetric === "pendingOffers" && o.statut !== "EN_ATTENTE") return false;
        if (selectedOfferId && selectedOfferId !== "TOUS" && o.id !== selectedOfferId) return false;
        return (isOfferMetric && selectedActions === "TOUS") || candidaturesFiltrees.some(c => c.offreId === o.id);
    }).sort((a, b) => {
        const comparaison = (a.createdAt ?? "").localeCompare(b.createdAt ?? "") || Number(a.id) - Number(b.id);
        return sortOrder === "asc" ? comparaison : -comparaison;
    });

    const isAgendaMetric = ["interviews", "interviewsAwaitingConfirmation"].includes(activeMetric);
    const entrevuesAffichees = (activeMetric === "interviewsAwaitingConfirmation" ? entrevuesEnAttente : entrevuesPlanifiees).filter(e => candidaturesFiltrees.some(c =>
        String(c.id) === String(e.candidatureId) && filteredOffres.some(o => o.id === c.offreId)))
        .sort((a, b) => sortOrder === "asc"
            ? (a.dateHeureEntrevue || "").localeCompare(b.dateHeureEntrevue || "")
            : (b.dateHeureEntrevue || "").localeCompare(a.dateHeureEntrevue || ""));
    const candidaturesAffichees = candidaturesFiltrees.filter(c => filteredOffres.some(o => o.id === c.offreId))
        .sort((a, b) => {
            const comparaison = (a.dateCandidature || "").localeCompare(b.dateCandidature || "") || Number(a.id) - Number(b.id);
            return sortOrder === "asc" ? comparaison : -comparaison;
        });
    const targetCandidatureId = focusedCandidatureId ?? candidaturesAffichees[0]?.id;
    const interviewMetrics = ["interviews", "interviewsAwaitingConfirmation", "interviewsToPlan", "applicationsToAccept"];
    const isLoading = !sessionPrete || !activeMetric || loadingOffres || loadingCandidatures
        || loadingEntrevues || loadingContrats || loadingEvaluations;
    const resultCount = isAgendaMetric ? entrevuesAffichees.length
        : isOfferMetric ? filteredOffres.length
        : candidaturesAffichees.length;

    useEffect(() => {
        if (!scrollRequest || isLoading || lastScrollRequest.current === scrollRequest) return;
        const frame = requestAnimationFrame(() => {
            firstResultRef.current?.scrollIntoView?.({ behavior: "smooth", block: "start" });
            lastScrollRequest.current = scrollRequest;
        });
        return () => cancelAnimationFrame(frame);
    }, [scrollRequest, isLoading, activeMetric, resultCount]);

    const metricLabel = metric => t(metric ? `employeur.dashboard.${metric}` : "employeur.dashboard.loading");
    const categoriesDashboard = [
        { key: "offers", tone: "green", wrapperClass: "border-green-200 bg-green-50/70", titleClass: "text-green-900", metrics: [
            ["pendingOffers", <FaClock className="size-5" />, loadingOffres ? "—" : offres.filter(o => o.statut === "EN_ATTENTE").length],
            ["offers", <FaBriefcase className="size-5" />, loadingOffres ? "—" : offres.length],
        ] },
        { key: "applications", tone: "blue", wrapperClass: "border-blue-200 bg-blue-50/70", titleClass: "text-blue-900", metrics: [
            ["newApplications", <FaBell className="size-5" />, loadingCandidatures ? "—" : nouvellesCandidatures.length],
            ["applicationsToAccept", <FaCheckCircle className="size-5" />, loadingCandidatures || loadingEntrevues || entrevuesError ? "—" : candidaturesAAccepter.length],
            ["applicationsAccepted", <FaCheckCircle className="size-5" />, loadingCandidatures ? "—" : candidaturesAcceptees.length],
            ["internshipsDeclined", <FaTimesCircle className="size-5" />, loadingCandidatures ? "—" : stagesDeclines.length],
            ["applications", <FaFileAlt className="size-5" />, loadingCandidatures ? "—" : candidatures.length],
        ] },
        { key: "interviews", tone: "purple", wrapperClass: "border-purple-200 bg-purple-50/70", titleClass: "text-purple-900", metrics: [
            ["interviewsToPlan", <FaClock className="size-5" />, loadingCandidatures || loadingEntrevues || entrevuesError ? "—" : candidaturesAPlanifier.length],
            ["interviewsAwaitingConfirmation", <FaClock className="size-5" />, loadingEntrevues || entrevuesError ? "—" : entrevuesEnAttente.length],
            ["interviews", <FaCalendarAlt className="size-5" />, loadingEntrevues || entrevuesError ? "—" : entrevuesPlanifiees.length],
        ] },
        { key: "contracts", tone: "cyan", wrapperClass: "border-cyan-200 bg-cyan-50/70", titleClass: "text-cyan-900", metrics: [
            ["contractsToSign", <FaPenNib className="size-5" />, loadingCandidatures || loadingContrats || contratsError ? "—" : contratsASigner.length],
            ["contractsInProgress", <FaClock className="size-5" />, loadingCandidatures || loadingContrats || contratsError ? "—" : signaturesEnCours.length],
            ["contractsSigned", <FaCheckCircle className="size-5" />, loadingCandidatures || loadingContrats || contratsError ? "—" : contratsSignes.length],
        ] },
        { key: "evaluations", tone: "green", wrapperClass: "evaluation-dashboard-section", titleClass: "evaluation-dashboard-title", metrics: [
            ["evaluationsToComplete", <FaClipboardCheck className="size-5" />, loadingOffres || loadingCandidatures || loadingContrats || loadingEvaluations || contratsError || evaluationsError ? "—" : evaluationsACompleter.length],
            ["evaluationsCompleted", <FaCheckCircle className="size-5" />, loadingCandidatures || loadingContrats || loadingEvaluations || contratsError || evaluationsError ? "—" : evaluationsCompletees.length],
        ] },
    ];

    const categoryForMetric = metric => categoriesDashboard.find(category =>
        category.metrics.some(([key]) => key === metric)
    );
    const activeCategory = categoriesDashboard.find(category => category.key === activeCategoryId)
        || categoriesDashboard[0];

    const handleMetricClick = (metric, candidatureId = null) => {
        initialMetricSelected.current = true;
        setActiveMetric(metric);
        const category = categoryForMetric(metric);
        if (category) setActiveCategoryId(category.key);
        setFocusedCandidatureId(candidatureId);
        setSelectedDate("");
        offreFilters.resetFilters();
        setSelectedOfferId(null);
        setSelectedActions("TOUS");
        setScrollRequest(request => request + 1);
        if (resultsRef.current) resultsRef.current.open = true;
    };

    const handleFilterChange = (setValue, value, metric = "offers") => {
        initialMetricSelected.current = true;
        setActiveMetric(metric);
        const category = categoryForMetric(metric);
        if (category) setActiveCategoryId(category.key);
        setFocusedCandidatureId(null);
        setValue(value);
    };

    const marquerNotificationOffreCommeLue = async (offreId) => {
        if (!user?.id) return;
        const offer = offres.find(offre => String(offre.id) === String(offreId));
        if (!offer) return;
        try {
            const notifications = await getNotifications(user.id);
            const titreUnique = offres.filter(o => o.title === offer.title).length === 1;
            const notificationsOffre = notifications.filter(notification =>
                notification.notificationType === "OFFRE_STATUT_CHANGE" && !notification.estLu && (
                    String(notification.variables?.OFFRE_ID) === String(offer.id)
                    || (!notification.variables?.OFFRE_ID && titreUnique
                        && notification.variables?.OFFRE_TITRE === offer.title)
                ));
            await Promise.all(notificationsOffre.map(notification => marquerNotificationLue(notification.id)));
            if (notificationsOffre.length > 0) triggerNotifications();
        } catch (error) {
            console.error("Erreur lors du marquage de la notification de l'offre :", error);
        }
    };

    const handleEdit = (offer) => {
        navigate("/employeur/offres/modifier", {
            state: { offer }
        });
    };

    const marquerNotificationCandidatureCommeLue = async (candidatureId) => {
        if (!user?.id) return;
        try {
            const notifications = await getNotifications(user.id);
            const notification = notifications.find(
                (item) =>
                    item.notificationType === "NOUVELLE_CANDIDATURE" &&
                    String(item.variables?.CANDIDATURE_ID) === String(candidatureId) &&
                    !item.estLu
            );

            if (notification) {
                await marquerNotificationLue(notification.id);
            }
        } catch (error) {
            console.error("Erreur lors du marquage de la notification :", error);
        }
    };

    const handleViewCandidature = async (candidature) => {
        await marquerNotificationCandidatureCommeLue(candidature.id);

        const matchedOffer = offres.find((o) => o.id === candidature.offreId);
        navigate(`/employeur/candidatures/details`, {
            state: {
                candidature,
                offer: matchedOffer,
                from: "/employeur"
            }
        });
    };

    useEffect(() => {
        if (!sessionPrete) return;
        let actif = true;
        getOffresEmployeur()
            .then((res) => { if (actif) setOffres(res || []); })
            .catch((err) => {
                if (!actif) return;
                console.error("Erreur lors du chargement des offres:", err);
                if (err?.message === "UNAUTHORIZED" || err?.status === 401) {
                    navigate("/login");
                }
            })
            .finally(() => { if (actif) setLoadingOffres(false); });
        return () => { actif = false; };
    }, [navigate, sessionPrete]);

    useEffect(() => {
        if (!sessionPrete) return;
        let actif = true;
        getCandidaturesEmployeur()
            .then((res) => {
                if (!actif) return;
                const liste = res || [];
                setCandidatures(liste);
                if (!initialMetricSelected.current) {
                    const metric = liste.some(c => statutCandidatureEmployeur(c) === "SOUMISE")
                        ? "newApplications" : "offers";
                    setActiveMetric(metric);
                    setActiveCategoryId(metric === "newApplications" ? "applications" : "offers");
                    initialMetricSelected.current = true;
                }
            })
            .catch((err) => {
                if (!actif) return;
                console.error("Erreur lors du chargement des candidatures:", err);
                if (!initialMetricSelected.current) {
                    setActiveMetric("offers");
                    setActiveCategoryId("offers");
                }
                if (err?.message === "UNAUTHORIZED" || err?.status === 401) {
                    navigate("/login");
                }
            })
            .finally(() => { if (actif) setLoadingCandidatures(false); });
        return () => { actif = false; };
    }, [navigate, sessionPrete]);

    useEffect(() => {
        if (!sessionPrete) return;
        let actif = true;
        getEntrevuesEmployeur()
            .then(res => { if (actif) setEntrevues(res || []); })
            .catch(error => {
                if (!actif) return;
                console.error("Erreur lors du chargement des entrevues:", error);
                setEntrevuesError(true);
            })
            .finally(() => { if (actif) setLoadingEntrevues(false); });
        return () => { actif = false; };
    }, [sessionPrete]);

    useEffect(() => {
        if (loadingCandidatures) return;
        let actif = true;
        setLoadingContrats(true);
        setContratsError(false);
        Promise.all(candidatures.filter(c => ["CONTRAT_CREE", "CONTRAT_SIGNE"].includes(c.statut))
            .map(async c => [c.id, await getContratByCandidatureId(c.id)]))
            .then(entries => { if (actif) setContrats(Object.fromEntries(entries)); })
            .catch(error => {
                console.error("Erreur lors du chargement des contrats:", error);
                if (actif) setContratsError(true);
            })
            .finally(() => { if (actif) setLoadingContrats(false); });
        return () => { actif = false; };
    }, [candidatures, loadingCandidatures]);

    useEffect(() => {
        if (loadingOffres || loadingCandidatures || loadingContrats) return;
        let actif = true;
        setLoadingEvaluations(true);
        setEvaluationsError(false);
        const eligibles = candidatures.filter(c => contratEstSigne(contrats[c.id]));
        if (eligibles.length === 0) {
            setEvaluationsRemises({});
            setLoadingEvaluations(false);
            return () => { actif = false; };
        }
        Promise.all(eligibles.map(async candidature => {
            try {
                await obtenirEvaluationStagiairePDF(candidature.id);
                return [candidature.id, true];
            } catch (error) {
                if (error?.status === 404) return [candidature.id, false];
                throw error;
            }
        }))
            .then(entries => { if (actif) setEvaluationsRemises(Object.fromEntries(entries)); })
            .catch(error => {
                console.error("Erreur lors de la vérification des évaluations:", error);
                if (actif) setEvaluationsError(true);
            })
            .finally(() => { if (actif) setLoadingEvaluations(false); });
        return () => { actif = false; };
    }, [candidatures, offres, contrats, loadingOffres, loadingCandidatures, loadingContrats]);

    if (isLoading) return <LoadingSpinner />;

    return (
        <div className="w-full mx-auto px-6 sm:px-8 lg:px-10 py-6 flex flex-col items-center">
          <WelcomeMessage user={user}/>
            <div className="w-full max-w-7xl space-y-4 mb-6 mt-6">
                <DashboardMetricSection
                    tabs={categoriesDashboard.map(category => ({
                        id: category.key,
                        label: t(`employeur.dashboard.groups.${category.key}`),
                    }))}
                    activeTabId={activeCategory.key}
                    onTabChange={setActiveCategoryId}
                    tone={activeCategory.tone}
                    sectionClassName={activeCategory.wrapperClass}
                    activeTabClassName={activeCategory.titleClass}
                    activeMetrique={null}
                    className="w-full"
                >
                    {activeCategory.metrics.map(([metric, icon, value]) => (
                        <button
                            key={metric}
                            type="button"
                            aria-label={metricLabel(metric)}
                            aria-pressed={activeMetric === metric}
                            aria-controls="employeur-results"
                            onClick={() => handleMetricClick(metric)}
                            className={`min-w-0 rounded-xl text-left focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-cyan-500 ${activeMetric === metric ? "ring-2 ring-cyan-500 shadow-[0_0_14px_rgba(6,182,212,0.25)]" : ""}`}
                        >
                            <DashboardSummaryCard
                                icon={icon}
                                value={value}
                                label={metricLabel(metric)}
                                compact={activeCategory.key === "applications"}
                                tone={activeCategory.tone}
                                className="h-full w-full"
                            />
                        </button>
                    ))}
                </DashboardMetricSection>
                <SearchBar
                    value={offreFilters.searchTerm}
                    onChange={value => handleFilterChange(offreFilters.setSearchTerm, value)}
                    onClear={() => handleFilterChange(offreFilters.setSearchTerm, "")}
                />

                <FilterBar
                    selectedActions={selectedActions}
                    onActionsChange={value => handleFilterChange(setSelectedActions, value, "applications")}
                    actionsOptions={["TOUS", "ACTIVES", "DESACTIVEES", "REFUSEES", "CONVOCATIONS_REFUSEES"]}
                    actionsLabels={{ title: "candidature.application_status", ACTIVES: "candidature.active_applications", DESACTIVEES: "employeur.candidatureStatus.OFFRE_DECLINEE",
                        REFUSEES: "employeur.dashboard.applicationsRefused", CONVOCATIONS_REFUSEES: "employeur.dashboard.invitationsRefused" }}
                    selectedStatus={offreFilters.selectedStatus}
                    onStatusChange={value => handleFilterChange(offreFilters.setSelectedStatus, value)}
                    selectedDomain={offreFilters.selectedDomain}
                    onDomainChange={value => handleFilterChange(offreFilters.setSelectedDomain, value)}
                    availableDomains={offreFilters.availableDomains}
                    selectedOfferId={selectedOfferId}
                    onOfferChange={value => handleFilterChange(setSelectedOfferId, value)}
                    availableOffers={offres}
                />
            </div>
            <div className="w-full max-w-7xl">
                <details ref={resultsRef} id="employeur-results" open className="collapse collapse-arrow bg-transparent">

                    <summary className="collapse-title text-xl font-bold text-[#043462] px-0">
                        <span> {metricLabel(activeMetric)} </span>
                        {activeMetric && <span> ({resultCount}) </span>}
                    </summary>

                    <div className="collapse-content transition-all duration-300 ease-in-out px-0">
                        <div className="my-4 h-px w-full bg-[#043462]" aria-hidden="true" />
                        <div className="flex justify-end">
                            <Sort sortOrder={sortOrder} onSortChange={setSortOrder}
                                  newestLabel={t("sort.newest_first", { context: "feminine" })}
                                  oldestLabel={t("sort.oldest_first", { context: "feminine" })} />
                        </div>
                        <div className="w-full px-2 sm:px-4 pb-8">
                            {isLoading ? (
                                <LoadingSpinner />
                            ) : contractMetrics.includes(activeMetric) && contratsError ? (
                                <p role="alert" className="p-4 text-red-700">{t("error.generic")}</p>
                            ) : evaluationMetrics.includes(activeMetric) && (evaluationsError || contratsError) ? (
                                <p role="alert" className="p-4 text-red-700">{t("error.generic")}</p>
                            ) : interviewMetrics.includes(activeMetric) && entrevuesError ? (
                                <p role="alert" className="p-4 text-red-700">{t("error.generic")}</p>
                            ) : isAgendaMetric ? (
                                <div ref={firstResultRef} className="scroll-mt-24 mt-4">
                                    <Agenda compact title={metricLabel(activeMetric)}
                                        entrevuesList={entrevuesAffichees.map(entrevue => {
                                            const candidature = candidatures.find(c => String(c.id) === String(entrevue.candidatureId));
                                            return { ...entrevue,
                                                date: entrevue.dateHeureEntrevue?.split("T")[0],
                                                heure: entrevue.dateHeureEntrevue?.split("T")[1]?.slice(0, 5),
                                                candidatNom: `${entrevue.etudiantFirstName || candidature?.etudiantFirstName || ""} ${entrevue.etudiantLastName || candidature?.etudiantLastName || ""}`.trim(),
                                                posteTitre: entrevue.offreTitle || candidature?.offreTitle,
                                                mode: entrevue.format, candidatureComplete: candidature,
                                            };
                                        })}
                                        candidaturesList={candidatures}
                                        selectedDate={selectedDate} onDateSelect={setSelectedDate}
                                        onViewCandidature={entrevue => handleViewCandidature(entrevue.candidatureComplete)} />
                                </div>
                            ) : resultCount === 0 ? (
                                <EmptyContentMessage
                                    message={
                                        !isOfferMetric ? t("employeur.dashboard.empty") : offres.length === 0
                                            ? t("offre.no_offers")
                                            : t("offre.no_matching_offers")
                                    }
                                />
                            ) : ["contractsSigned", "evaluationsCompleted"].includes(activeMetric) ? (
                                <div className="mt-4 space-y-8">
                                    {candidaturesAffichees.map((candidature, index) => (
                                        <div key={candidature.id} ref={index === 0 ? firstResultRef : undefined}
                                             className="scroll-mt-24 rounded-xl">
                                            {activeMetric === "contractsSigned" ? (
                                                <SignedContractDocument contrat={contrats[candidature.id]} candidature={candidature} />
                                            ) : (
                                                <CompletedEvaluationDocument candidature={candidature} />
                                            )}
                                        </div>
                                    ))}
                                </div>
                            ) : (
                                <div className="grid grid-cols-[repeat(auto-fit,minmax(min(100%,20rem),1fr))] items-start gap-4 w-full mt-4">
                                    {filteredOffres.map((offer, index) => (
                                        <div key={offer.id} ref={isOfferMetric && index === 0 ? firstResultRef : undefined}
                                             className="w-full max-w-sm scroll-mt-24 rounded-xl">
                                            <OffreStageCard
                                                offer={offer}
                                                candidatures={["interviewsToPlan", "applicationsAccepted"].includes(activeMetric) ? candidaturesFiltrees : candidatures.filter(filtrerCandidature)}
                                                highlightedCandidatureId={!isOfferMetric && (scrollRequest || activeMetric === "newApplications") ? targetCandidatureId : null}
                                                highlightedCandidatureIds={["newApplications", "applicationsToAccept", "applicationsAccepted", "internshipsDeclined", "interviewsToPlan", "contractsToSign", "contractsInProgress", "evaluationsToComplete"].includes(activeMetric)
                                                    ? candidaturesAffichees.map(c => c.id) : []}
                                                highlightedCandidatureRef={firstResultRef}
                                                highlightRequest={scrollRequest}
                                                entrevues={entrevues}
                                                contrats={contrats}
                                                statutsEvaluation={statutsEvaluation}
                                                onViewCandidature={handleViewCandidature}
                                                onEdit={handleEdit}
                                                onRead={marquerNotificationOffreCommeLue}
                                            />
                                        </div>
                                    ))}
                                </div>
                            )}
                        </div>
                    </div>
                </details>
            </div>
        </div>
    );
};

export default EmployeurHome;
import React, { useCallback, useEffect, useState, useMemo, useRef } from "react";
import { useTranslation } from "react-i18next";
import { useLocation, useNavigate } from "react-router-dom";
import CvOnLandingPage from "../../component/CV/CvOnLandingPage.jsx";
import OffreEtudiantCard from "../../component/Design/Cards/OffreEtudiantCard.jsx";
import EmptyContentMessage from "../../component/Design/EmptyContentMessage.jsx";
import PageSeparator from "../../component/Design/PageSeparator.jsx";
import TimelineEtudiant from "../../component/Candidature/TimelineEtudiant.jsx";
import PdfPreviewDialog from "../../component/PDF/PdfPreviewDialog.jsx";
import { accepterConvocation, obtenirCandidaturesEtudiant, obtenirCvInfo, obtenirOffres, obtenirToutesConvocations, refuserConvocation } from "../../api/etudiant.jsx";
import { getDepartmentKey } from "../../utils/departementConverter.js";
import { getNotifications, marquerNotificationLue } from "../../api/notification.jsx";
import MesCandidatures from "../../component/Candidature/MesCandidatures.jsx";
import Agenda from "../../component/Entrevue/Agenda.jsx";
import { useNotificationTrigger } from "../../component/Notification/UtilNotification.jsx";
import Sort from "../../component/Design/Bars/Sort.jsx";
import { actionsCandidatureDesactivees } from "../../utils/candidatureActions.js";
import WelcomeMessage from "../../component/Design/WelcomeMessage.jsx";
import StatutEtudiant from "../../component/Candidature/StatutEtudiant.jsx";
import DashboardSummaryCard from "../../component/Design/Dashboard/DashboardSummaryCard.jsx";
import DashboardSection from "../../component/Design/Dashboard/DashboardSection.jsx";
import LoadingSpinner from "../../component/Design/LoadingSpinner.jsx";
import useSessionPrete from "../../utils/useSessionPrete.js";
import { HiAcademicCap } from "react-icons/hi";
import { FaBell, FaBriefcase, FaCalendarAlt, FaCheckCircle, FaClock, FaFileAlt, FaPenNib } from "react-icons/fa";


const EtudiantHome = ({ user }) => {
    const { t } = useTranslation();

    const location = useLocation();
    const navigate = useNavigate();
    const triggerNotifications = useNotificationTrigger(state => state.triggerRefresh);

    const [offres, setOffres] = useState([]);
    const [sortOrder, setSortOrder] = useState("desc");
    const [unreadOfferIds, setUnreadOfferIds] = useState([]);
    const [isUnreadOffersLoading, setIsUnreadOffersLoading] = useState(true);
    const [activeMetric, setActiveMetric] = useState("offers");
    const [isInitialLoading, setIsInitialLoading] = useState(true);
    const sessionPrete = useSessionPrete();
    const [error, setError] = useState(null);
    const hasDepartment = Boolean(user?.department);
    const [idsPostules, setIdsPostules] = useState([]);
    const [candidatures, setCandidatures] = useState([]);
    const [convocations, setConvocations] = useState([]);
    const [entrevueIdARepondre, setEntrevueIdARepondre] = useState(null);
    const [selectedDate, setSelectedDate] = useState("");
    const [chargementCandidatures, setChargementCandidatures] = useState(true);
    const [cvInfo, setCvInfo] = useState(null);
    const [chargementCv, setChargementCv] = useState(true);
    const [erreurCv, setErreurCv] = useState(null);
    const [previewUrl, setPreviewUrl] = useState(null);
    const previewDialogRef = useRef(null);

    useEffect(() => {
        if (previewUrl && !previewDialogRef.current?.open) {
            previewDialogRef.current?.showModal();
        }
    }, [previewUrl]);

    const fermerApercu = () => {
        previewDialogRef.current?.close();
        setPreviewUrl(null);
    };

    useEffect(() => {
        if (!sessionPrete) return;
        Promise.all([obtenirCandidaturesEtudiant(), obtenirToutesConvocations()])
            .then(([liste, entrevues]) => {
                setConvocations(entrevues ?? []);
                setIdsPostules(liste.map((c) => c.offreId));
                setCandidatures(liste);
            })
            .catch(console.error)
            .finally(() => setChargementCandidatures(false));
    }, [sessionPrete]);

    useEffect(() => {
        if (!sessionPrete || activeMetric !== "applications") return undefined;

        let actif = true;
        setChargementCv(true);
        setErreurCv(null);
        setCvInfo(null);
        obtenirCvInfo()
            .then((cv) => {
                if (actif) setCvInfo(cv);
            })
            .catch((error) => {
                if (!actif) return;
                if (error?.status === 404) {
                    setCvInfo(null);
                    return;
                }
                if (error?.message === "UNAUTHORIZED" || error?.status === 401) {
                    navigate("/login");
                    return;
                }
                console.error("Erreur lors du chargement du CV étudiant:", error);
                setErreurCv("error.generic");
            })
            .finally(() => {
                if (actif) setChargementCv(false);
            });

        return () => {
            actif = false;
        };
    }, [activeMetric, navigate, sessionPrete]);

    useEffect(() => {
        if (location.state?.offreId) setActiveMetric("offers");
        else if (location.state?.entrevueId) setActiveMetric("interviews");
        else if (location.state?.candidatureId) setActiveMetric("applications");
    }, [location.key]);

    const actualiserCandidatures = useCallback((liste) => {
        setCandidatures(liste);
        setIdsPostules(liste.map(c => c.offreId));
    }, []);

    const repondreAConvocation = useCallback(async (entrevue, decision, motifRefus) => {
        if (decision === "ACCEPTER") {
            await accepterConvocation(entrevue.id);
        } else {
            await refuserConvocation(entrevue.id, motifRefus);
        }
        triggerNotifications();
        const [liste, entrevues] = await Promise.all([
            obtenirCandidaturesEtudiant(),
            obtenirToutesConvocations(),
        ]);
        actualiserCandidatures(liste ?? []);
        setConvocations(entrevues ?? []);
    }, [actualiserCandidatures, triggerNotifications]);

    const chargerNotificationsOffres = useCallback(async () => {
        if (!user?.id) {
            setIsUnreadOffersLoading(false);
            return;
        }
        try {
            const notifications = await getNotifications(user.id);
            const ids = notifications
                .filter(
                    (n) =>
                        !n.estLu &&
                        n.notificationType === "NOUVELLE_OFFRE_STAGE"
                )
                .map((n) => String(n.variables?.OFFRE_ID));
            setUnreadOfferIds(ids);
        } catch (err) {
            console.error("Erreur lors de la récupération des notifications:", err);
        } finally {
            setIsUnreadOffersLoading(false);
        }
    }, [user?.id]);

    useEffect(() => {
        if (!sessionPrete) return;
        chargerNotificationsOffres();
    }, [chargerNotificationsOffres, sessionPrete]);

    const marquerNotificationOffreCommeLue = useCallback(async (offreId) => {
        if (!user?.id) return;
        try {
            const notifications = await getNotifications(user.id);
            const notification = notifications.find(
                (item) =>
                    item.notificationType === "NOUVELLE_OFFRE_STAGE" &&
                    String(item.variables?.OFFRE_ID) === String(offreId) &&
                    !item.estLu
            );

            if (notification) {
                await marquerNotificationLue(notification.id);
                triggerNotifications();
            }
            setUnreadOfferIds((prev) =>
                prev.filter((id) => id !== String(offreId))
            );
        } catch (error) {
            console.error("Erreur lors du marquage :", error);
        }
    }, [user?.id, triggerNotifications]);

    const ouvrirOffreParId = useCallback((offreId) => {
        const offre = offres.find(
            (item) => String(item.id) === String(offreId)
        );

        if (offre) {
            document.getElementById(`offre-${offre.id}`)?.scrollIntoView({ behavior: "smooth", block: "nearest" });
            marquerNotificationOffreCommeLue(offre.id);
        }
    }, [offres, marquerNotificationOffreCommeLue]);

    useEffect(() => {
        const offreId = location.state?.offreId;

        if (!offreId || isInitialLoading || activeMetric !== "offers") return;

        ouvrirOffreParId(offreId);

        navigate(location.pathname, {
            replace: true,
            state: null,
        });
    }, [location.state, location.pathname, isInitialLoading, activeMetric, offres, navigate, ouvrirOffreParId]);

    useEffect(() => {
        const entrevueId = location.state?.entrevueId;
        if (!entrevueId || chargementCandidatures || activeMetric !== "interviews") return undefined;

        const convocation = convocations.find((item) => String(item.id) === String(entrevueId));
        if (convocation?.statut === "A_CONFIRMER") {
            setEntrevueIdARepondre(entrevueId);
        }

        const frame = requestAnimationFrame(() => {
            document.getElementById(`entrevue-${entrevueId}`)?.scrollIntoView?.({ behavior: "smooth", block: "nearest" });
            navigate(location.pathname, { replace: true, state: null });
        });
        return () => cancelAnimationFrame(frame);
    }, [location.state, location.pathname, chargementCandidatures, activeMetric, convocations, navigate]);

    const fermerModalConvocation = useCallback(() => setEntrevueIdARepondre(null), []);

    const chargerOffres = useCallback(async () => {
        if (!user?.department) return;

        try {
            const data = await obtenirOffres(getDepartmentKey(user.department));
            setOffres(data || []);
            setError(null);
        } catch (error) {
            console.error("Erreur lors du chargement des offres:", error);
            setError("etudiant.offers.error");
        }
    }, [user?.department]);

    useEffect(() => {
        if (!sessionPrete) return;
        if (!hasDepartment) {
            setIsInitialLoading(true);
            return;
        }

        chargerOffres().finally(() => setIsInitialLoading(false));
    }, [chargerOffres, hasDepartment, sessionPrete]);

    const offresTriees = useMemo(() => [...offres].sort((a, b) => {
        const comparaison = (a.createdAt ?? "").localeCompare(b.createdAt ?? "") || Number(a.id) - Number(b.id);
        return sortOrder === "asc" ? comparaison : -comparaison;
    }), [offres, sortOrder]);
    const nouvellesOffresNonFiltrees = useMemo(
        () => offresTriees.filter((offer) =>
            unreadOfferIds.includes(String(offer.id)) &&
            !idsPostules.some((id) => String(id) === String(offer.id))
        ),
        [offresTriees, unreadOfferIds, idsPostules]
    );
    const nombreNouvellesOffres = nouvellesOffresNonFiltrees.length;
    const autresOffresAffichees = offresTriees.filter(
        (offer) => !nouvellesOffresNonFiltrees.some((nouvelle) => String(nouvelle.id) === String(offer.id))
    );
    const nombreStagesAAccepter = candidatures.filter(
        (candidature) => candidature.statut === "ACCEPTEE" && !actionsCandidatureDesactivees(candidature)
    ).length;
    const nombreEntrevuesAConfirmer = convocations.filter(
        (convocation) => convocation.statut === "A_CONFIRMER"
    ).length;
    const contratsAAfficher = candidatures.filter(
        (candidature) => ["CONTRAT_CREE", "CONTRAT_SIGNE"].includes(candidature.statut)
    );
    const nombreContratsASigner = candidatures.filter(
        (candidature) => candidature.statut === "CONTRAT_CREE" && candidature.contratSigneParEtudiant !== true
    ).length;
    const toutesNouvellesOffres = nouvellesOffresNonFiltrees;
    const offresAffichees = activeMetric === "newOffers"
        ? nouvellesOffresNonFiltrees
        : [...nouvellesOffresNonFiltrees, ...autresOffresAffichees];
    const candidaturesAffichees = activeMetric === "stagesToAccept"
        ? candidatures.filter((candidature) => candidature.statut === "ACCEPTEE" && !actionsCandidatureDesactivees(candidature))
        : activeMetric === "contractsToSign"
            ? candidatures.filter((candidature) => candidature.statut === "CONTRAT_CREE" && candidature.contratSigneParEtudiant !== true)
            : activeMetric === "contracts"
                ? contratsAAfficher
            : candidatures;

    const handleMetricClick = (metric) => {
        setActiveMetric(metric);
        setSelectedDate("");
    };

    const renderMetric = (metric, icon, value, tone) => {
        const label = t(`etudiant.dashboard.${metric}`);
        return (
            <button
                key={metric}
                type="button"
                aria-label={label}
                aria-pressed={activeMetric === metric}
                onClick={() => handleMetricClick(metric)}
                className={`rounded-xl text-left focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-[#043462] ${activeMetric === metric ? "ring-2 ring-[#043462]" : ""}`}
            >
                <DashboardSummaryCard
                    icon={icon}
                    value={value}
                    label={label}
                    tone={tone}
                    className="w-full"
                />
            </button>
        );
    };

    const categoriesDashboard = [
        {
            key: "offers",
            title: t("etudiant.dashboard.groups.offers"),
            wrapperClass: "border-green-200 bg-green-50/70",
            titleClass: "text-green-900",
            metrics: [
                ["newOffers", <FaBell className="size-5" />, isInitialLoading || isUnreadOffersLoading ? "—" : nombreNouvellesOffres, "green"],
                ["offers", <FaBriefcase className="size-5" />, isInitialLoading && hasDepartment ? "—" : offres.length, "green"],
            ],
        },
        {
            key: "applications",
            title: t("etudiant.dashboard.groups.applications"),
            wrapperClass: "border-blue-200 bg-blue-50/70",
            titleClass: "text-blue-900",
            metrics: [
                ["applications", <FaFileAlt className="size-5" />, chargementCandidatures ? "—" : candidatures.length, "blue"],
                ["stagesToAccept", <FaCheckCircle className="size-5" />, chargementCandidatures ? "—" : nombreStagesAAccepter, "blue"],
            ],
        },
        {
            key: "interviews",
            title: t("etudiant.dashboard.groups.interviews"),
            wrapperClass: "border-purple-200 bg-purple-50/70",
            titleClass: "text-purple-900",
            metrics: [
                ["interviewsToConfirm", <FaClock className="size-5" />, chargementCandidatures ? "—" : nombreEntrevuesAConfirmer, "purple"],
                ["interviews", <FaCalendarAlt className="size-5" />, chargementCandidatures ? "—" : convocations.filter((convocation) => convocation.statut !== "REFUSEE").length, "purple"],
            ],
        },
        {
            key: "contracts",
            title: t("etudiant.dashboard.groups.contracts"),
            wrapperClass: "border-cyan-200 bg-cyan-50/70",
            titleClass: "text-cyan-900",
            metrics: [
                ["contractsToSign", <FaPenNib className="size-5" />, chargementCandidatures ? "—" : nombreContratsASigner, "cyan"],
                ["contracts", <FaFileAlt className="size-5" />, chargementCandidatures ? "—" : contratsAAfficher.length, "cyan"],
            ],
        },
    ];

    const entrevuesPourAgenda = convocations.filter((convocation) => convocation.statut !== "REFUSEE").map((convocation) => ({
        id: convocation.id,
        candidatureId: convocation.candidatureId,
        statut: convocation.statut,
        candidatureComplete: candidatures.find((candidature) => String(candidature.id) === String(convocation.candidatureId)),
        posteTitre: convocation.offreTitle,
        candidatNom: convocation.employeur?.businessName,
        employeurNom: convocation.employeur?.businessName,
        date: convocation.dateHeureEntrevue?.split("T")[0],
        heure: convocation.dateHeureEntrevue?.split("T")[1]?.slice(0, 5),
        duree: convocation.duree,
        mode: convocation.format,
    }));
    const entrevuesAAConfirmerPourAgenda = entrevuesPourAgenda.filter((entrevue) => entrevue.statut === "A_CONFIRMER");

    const contenuOffres = (
        <>
            <div className="flex justify-end mb-4">
                <Sort sortOrder={sortOrder} onSortChange={setSortOrder}
                      newestLabel={t("sort.newest_first", { context: "feminine" })}
                      oldestLabel={t("sort.oldest_first", { context: "feminine" })}
                      className="border border-[#043462]/20 bg-white text-[#043462] shadow-sm" />
            </div>
            <div className="w-full px-2 sm:px-4 pb-8 space-y-8">
                {!isInitialLoading && hasDepartment && error && (
                    <EmptyContentMessage
                        message={t("etudiant.offers.cv_approval_required")}
                        textClassName="text-gray-500 font-medium"
                    />
                )}

                {!isInitialLoading && hasDepartment && !error && (
                    offresAffichees.length === 0 ? (
                        <EmptyContentMessage
                            message={activeMetric === "newOffers"
                                ? t("etudiant.dashboard.noNewOffers")
                                : t("offre.no_offers")}
                        />
                    ) : (
                        <>
                            {toutesNouvellesOffres.length > 0 && (
                                <div className="mb-4 flex items-center gap-4">
                                    <div className="h-px flex-1 bg-green-400/50" aria-hidden="true" />
                                    <h3 className="text-base font-bold text-green-800 uppercase">
                                        {t("offre.new")}
                                    </h3>
                                    <div className="h-px flex-1 bg-green-400/50" aria-hidden="true" />
                                </div>
                            )}
                            <div className="grid grid-cols-[repeat(auto-fit,minmax(min(100%,22rem),1fr))] items-start gap-4 w-full">
                                {offresAffichees.map((offer, index) => (
                                    <div key={offer.id} className="contents">
                                        {index === toutesNouvellesOffres.length && index > 0 && (
                                            <PageSeparator />
                                        )}
                                        <OffreEtudiantCard
                                            user={{ ...user, statut: candidatures.some(c => c.statutEtudiant === "STAGE_TROUVE") ? "STAGE_TROUVE" : user?.statut }}
                                            offer={offer}
                                            onPreview={setPreviewUrl}
                                            onRead={unreadOfferIds.includes(String(offer.id)) ? marquerNotificationOffreCommeLue : undefined}
                                            hasApplied={idsPostules.includes(offer.id)}
                                            onApplied={(id) => {
                                                setIdsPostules((prev) =>
                                                    prev.includes(id) ? prev : [...prev, id]
                                                );
                                                obtenirCandidaturesEtudiant().then(actualiserCandidatures).catch(console.error);
                                            }}
                                        />
                                    </div>
                                ))}
                            </div>
                        </>
                    )
                )}
            </div>
        </>
    );

    if (!sessionPrete || isInitialLoading || chargementCandidatures || isUnreadOffersLoading) {
        return <LoadingSpinner />;
    }

    return (
        <div className="w-full mx-auto px-6 sm:px-8 lg:px-10 py-6 flex flex-col items-center">
            <PdfPreviewDialog
                dialogRef={previewDialogRef}
                pdfUrl={previewUrl}
                onClose={fermerApercu}
            />
            <CvOnLandingPage />

            <WelcomeMessage user={user}/>

            <div className="w-full max-w-7xl mt-6 space-y-4">
                <StatutEtudiant
                    user={user}
                    candidatures={candidatures}
                    loading={chargementCandidatures}
                />
                {user?.professeurNom && (
                    <section aria-label={t("etudiant.assigned_professor")} className="flex items-center gap-3 rounded-2xl border border-indigo-200/80 bg-gradient-to-r from-indigo-50 via-white to-violet-50 px-4 py-3 text-[#043462] shadow-sm">
                        <div className="flex size-10 shrink-0 items-center justify-center rounded-xl bg-indigo-100">
                            <HiAcademicCap className="size-5" aria-hidden="true" />
                        </div>
                        <div className="min-w-0">
                            <h2 className="font-bold">{t("etudiant.assigned_professor")}</h2>
                            <p className="text-sm text-gray-600 break-words">{user.professeurNom}</p>
                        </div>
                    </section>
                )}
            </div>

            <div className="w-full max-w-7xl space-y-4 mb-6 mt-6">
                <div className="grid w-full grid-cols-1 gap-4 lg:grid-cols-2">
                    {categoriesDashboard.map((category) => (
                        <section key={category.key} className={`min-w-0 rounded-2xl border p-4 ${category.wrapperClass}`}>
                            <h2 className={`mb-3 text-sm font-bold uppercase tracking-wide ${category.titleClass}`}>
                                {category.title}
                            </h2>
                            <div className="grid grid-cols-1 gap-3 sm:grid-cols-2">
                                {category.metrics.map(([metric, icon, value, tone]) => renderMetric(metric, icon, value, tone))}
                            </div>
                        </section>
                    ))}
                </div>

            </div>

            {(activeMetric === "newOffers" || activeMetric === "offers") && (
                <div className="w-full max-w-7xl">
                    <DashboardSection
                        title={t(`etudiant.dashboard.${activeMetric}`)}
                        titleClassName="text-xl"
                        headerAction={
                            <span className="rounded-full bg-slate-100 px-3 py-1 text-xs font-semibold text-[#043462]">
                                {activeMetric === "newOffers" ? nombreNouvellesOffres : offres.length}
                            </span>
                        }
                    >
                        {contenuOffres}
                    </DashboardSection>
                </div>
            )}

            {["interviewsToConfirm", "interviews"].includes(activeMetric) && (
                <div className="w-full max-w-7xl">
                    <Agenda
                        compact
                        title={t(`etudiant.dashboard.${activeMetric}`)}
                        entrevuesList={activeMetric === "interviewsToConfirm" ? entrevuesAAConfirmerPourAgenda : entrevuesPourAgenda}
                        candidaturesList={candidatures}
                        selectedDate={selectedDate}
                        onDateSelect={setSelectedDate}
                        onViewCandidature={() => handleMetricClick("applications")}
                        onRespondToInvitation={repondreAConvocation}
                        ouvrirConvocationId={entrevueIdARepondre}
                        onCloseResponseModal={fermerModalConvocation}
                    />
                </div>
            )}

            {["applications", "contracts", "contractsToSign", "stagesToAccept"].includes(activeMetric) && (
                <div className="w-full max-w-7xl">
                    {activeMetric === "applications" && (
                        <>
                            {erreurCv && <p role="alert" className="mb-3 rounded-lg bg-red-50 px-3 py-2 text-sm text-red-700">{t(erreurCv)}</p>}
                            <TimelineEtudiant
                                candidatures={candidatures}
                                convocations={convocations}
                                cvInfo={cvInfo}
                                loading={chargementCandidatures}
                                cvLoading={chargementCv}
                                error={erreurCv}
                            />
                        </>
                    )}
                    <MesCandidatures title={t(`etudiant.dashboard.${activeMetric}`)}
                                     candidatures={candidaturesAffichees} onCandidaturesChange={actualiserCandidatures}
                                     convocations={convocations} onConvocationsChange={setConvocations}
                                     offres={offres} loading={chargementCandidatures} />
                </div>
            )}
        </div>
    );
};

export default EtudiantHome;

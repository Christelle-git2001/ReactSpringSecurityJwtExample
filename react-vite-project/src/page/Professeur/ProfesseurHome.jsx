import React, {useCallback, useEffect, useRef, useState} from "react";
import {useTranslation} from "react-i18next";
import {useLocation, useNavigate, useSearchParams} from "react-router-dom";
import {getEtudiants} from "../../api/professeur.jsx";
import WelcomeMessage from "../../component/Design/WelcomeMessage.jsx";
import EtudiantListItem from "../../component/Design/Lists/EtudiantListItem.jsx";
import SearchBar from "../../component/Design/Bars/SearchBar.jsx";
import {getNotifications, marquerNotificationLue} from "../../api/notification.jsx";
import FilterBar from "../../component/Design/Bars/FilterBar.jsx";
import {useNotificationTrigger} from "../../component/Notification/UtilNotification.jsx";
import ShowEtudiantEntrevue from "./ShowEtudiantEntrevue.jsx";
import {useFilters} from "../../utils/useFilters.jsx";
import {getStatusConfig, STATUTS_CANDIDATURE} from "../../utils/getStatusConfig.jsx";
import Button from "../../component/Design/Button.jsx";

const ProfesseurHome = ({user}) => {
    const location = useLocation();
    const [error, setError] = useState("");
    const navigate = useNavigate();
    const triggerRefresh = useNotificationTrigger((state) => state.triggerRefresh);
    const { t, i18n } = useTranslation();
    const [isInitialLoading,setIsInitialLoading] = useState(true);
    const [sessionPrete, setSessionPrete] = useState(() => Boolean(localStorage.getItem("sessionCible")));
    const [listeEtudiantACharge, setListeEtudiantACharge] = useState([]);
    const [nouveauEtudiantACharge, setNouveauxEtudiantACharge] = useState([]);
    const [filtreValue, setFiltreValue] = useState("");
    const [onlyNew, setOnlyNew] = useState(false);
    const [searchParams] = useSearchParams();
    const [notificationProfesseurEtudiant, setNotificationProfesseurEtudiant] = useState([])
    const notifsRef = useRef(notificationProfesseurEtudiant);
    const [entrevueEtudiantSelectionee, setEntrevueEtudiantSelectionee] = useState({
        etudiant: location.state?.etudiant ?? null,
        candidatures: location.state?.candidatures ?? []
    });

    useEffect(() => {
        const sessionInitialisee = () => setSessionPrete(Boolean(localStorage.getItem("sessionCible")));
        window.addEventListener("sessionChanged", sessionInitialisee);
        return () => window.removeEventListener("sessionChanged", sessionInitialisee);
    }, []);

    const initListeEtudiant = useCallback(async () => {
        if (!sessionPrete) return;
        if (!user?.id) {
            navigate("/login");
            return;
        }
        try {
            setIsInitialLoading(true);
            const etudiants = await getEtudiants();
            setListeEtudiantACharge(etudiants || []);
        } catch (e) {
            setError(t("generic.error"));
        } finally {
            setIsInitialLoading(false);
        }
    }, [user?.id, navigate, t, sessionPrete]);

    const extraireEtudiantIds = (notifications) => {
        const allIds = notifications.flatMap((n) => {
            const rawIds = n.variables?.ETUDIANT_IDS;
            if (!rawIds) return [];
            return rawIds.split(',').map((id) => Number(id.trim()));
        });
        return [...new Set(allIds)];
    };

    const etudiantEstSelectionee = () => {
        return entrevueEtudiantSelectionee.etudiant && entrevueEtudiantSelectionee.candidatures.length > 0;
    }


    const fetchNouveauxEtudiants = useCallback(async (etudiants) => {
        if (!user?.id || !etudiants || etudiants.length === 0) return;
        try {
            const notification = await getNotifications(user.id);
            if (!Array.isArray(notification)) return;
            const notificationsFiltree = notification.filter((n) => n.notificationType === "PROFESSEUR_ASSIGNE_ETUDIANT" && !n.estLu)
            if (notificationsFiltree.length === 0) return;
            setNotificationProfesseurEtudiant(notificationsFiltree);
            const uniqueIds = extraireEtudiantIds(notificationsFiltree);
            const nouveaux = etudiants.filter((e) => {
                if (!uniqueIds.includes(Number(e.id))) return false;
                if (!user.previousLoginAt) return true;
                 const dateAssignation = new Date(e.professorAssignedAt).getTime();
                 const dateConnexion = new Date(user.previousLoginAt).getTime();
                 return dateAssignation > dateConnexion;
            });

            if (!nouveaux || nouveaux.length === 0) {
                try {
                    await Promise.all(
                        notificationsFiltree.map((n) => marquerNotificationLue(n.id))
                    );
                    setNotificationProfesseurEtudiant([]);
                    triggerRefresh();
                } catch (err) {
                    setError(t("generic.error"));
                }
            }else{
                setNouveauxEtudiantACharge(nouveaux);
            }
        } catch (e) {
            setError(t("generic.error"));
        }
    }, [user?.id, t]);

    const filtreActif = (event) => {
        setFiltreValue(event)
    }

    const trierEtudiantsNouveauxEnPremier = (a, b, nouveauxIds) => {
        const isANew = nouveauxIds.some((n) => Number(n.id) === Number(a.id));
        const isBNew = nouveauxIds.some((n) => Number(n.id) === Number(b.id));

        if (isANew && !isBNew) return -1;
        if (!isANew && isBNew) return 1;
        return 0;
    };

    const candidatureFilters = useFilters(entrevueEtudiantSelectionee.candidatures, {
        getStatus: (c) => c.statut
    });

    useEffect(() => {
        initListeEtudiant();
    }, [initListeEtudiant]);

    useEffect(() => {
        if (listeEtudiantACharge.length > 0) {
            fetchNouveauxEtudiants(listeEtudiantACharge);
        }
    }, [listeEtudiantACharge, fetchNouveauxEtudiants]);

    useEffect(() => {
        notifsRef.current = notificationProfesseurEtudiant;
    }, [notificationProfesseurEtudiant]);


    useEffect(() => {
        const filterParam = searchParams.get("filter");
        if (filterParam === "new") {
            setOnlyNew(true);
        }
    }, [searchParams]);

    useEffect(() => {
        const supprimeNotification = async () => {

            try {
                await Promise.all(
                    notificationProfesseurEtudiant.map(n => marquerNotificationLue(n.id))
                );
                setNotificationProfesseurEtudiant([]);
                if (!onlyNew) {
                    setNouveauxEtudiantACharge([])
                    triggerRefresh();
                }
            } catch (e) {
                console.error("Erreur lors du marquage via filtre", e);
            }
        };
        supprimeNotification();
    }, [onlyNew]);

    useEffect(() => {
        setFiltreValue("");
    }, [etudiantEstSelectionee()]);

    return(
        <>
            <WelcomeMessage user={user}/>
            {error && (
                <div className="bg-red-500">
                    <p>{error}</p>
                </div>
            )}
            <div className="w-full mt-5">
                <div className="flex items-center gap-3 mb-3">
                    <div className={etudiantEstSelectionee() ? "w-3/4" : "w-full"}>
                        <SearchBar onChange={filtreActif} value={filtreValue} />
                    </div>

                    {etudiantEstSelectionee() && (
                        <div className="w-1/4">
                            <Button
                                role="retour"
                                onClick={() => {
                                    setEntrevueEtudiantSelectionee({
                                        etudiant: null,
                                        candidatures: []
                                    })
                                    setFiltreValue("");
                                }}
                                className="w-full btn-sm flex items-center justify-center gap-2"
                            >
                                {t("etudiant.card_professeur.voir_etudiants")}
                            </Button>
                        </div>
                    )}
                </div>
                <FilterBar
                    onlyNew={etudiantEstSelectionee() ? undefined : onlyNew}
                    onOnlyNewChange={etudiantEstSelectionee() ? undefined : setOnlyNew}
                    selectedStatus={etudiantEstSelectionee() ? candidatureFilters.selectedStatus : undefined}
                    onStatusChange={etudiantEstSelectionee() ? candidatureFilters.setSelectedStatus : undefined}
                    statusOptions={["TOUS", ...STATUTS_CANDIDATURE, "A_CONFIRMER"]}
                    statusLabels={{ TOUS: t("status.tous"), A_CONFIRMER: t("convocation.interview_to_confirm"),
                        ...Object.fromEntries(STATUTS_CANDIDATURE.map((statut) => [statut, getStatusConfig(statut, t, "candidature").label])) }}
                    className="mb-5"
                />
                {etudiantEstSelectionee() ? (
                    <ShowEtudiantEntrevue etudiant={entrevueEtudiantSelectionee.etudiant} candidatures={entrevueEtudiantSelectionee.candidatures} filtreText={filtreValue} filtreButton={candidatureFilters}/>
                ):(
                    <>
                        {isInitialLoading ? (
                            <div className="flex items-center justify-center p-12 border rounded-xl bg-gray-50 mt-5">
                                <span className="loading loading-spinner loading-md text-[#043462]" />
                            </div>
                        ) : (
                            <details open className="collapse collapse-arrow bg-transparent mt-5">

                                <summary className="collapse-title text-xl font-bold text-[#043462] px-0">
                                    {t("professeur.etudiant_section_title")} ({listeEtudiantACharge.length})
                                </summary>

                                <div className="collapse-content transition-all duration-300 ease-in-out px-0">
                                    <div className="my-4 h-px w-full bg-[#043462]" aria-hidden="true" />
                                    <div className="w-full px-2 sm:px-4 pb-8 space-y-8">
                                        <div className="grid grid-cols-12 gap-4 w-full">
                                            {listeEtudiantACharge
                                                .filter((etudiant) => {
                                                    return Object.values(etudiant).some((valeur) =>
                                                        String(valeur).toLowerCase().includes(String(filtreValue).toLowerCase())
                                                    );
                                                })
                                                .filter((etudiant) => {
                                                    if (!onlyNew) return true;
                                                    return nouveauEtudiantACharge.some((n) => Number(n.id) === Number(etudiant.id));
                                                })
                                                .sort((a, b) => trierEtudiantsNouveauxEnPremier(a, b, nouveauEtudiantACharge))
                                                .map((etudiant) => {
                                                    const isNew = nouveauEtudiantACharge.some((n) => Number(n.id) === Number(etudiant.id));

                                                    return (
                                                        <div key={etudiant.id} className="col-span-6">
                                                            <EtudiantListItem etudiant={etudiant} isNew={isNew} entrevueEtudiantSelectedSetter={setEntrevueEtudiantSelectionee} />
                                                        </div>
                                                    );
                                                })}
                                        </div>
                                    </div>
                                </div>
                            </details>
                        )}
                    </>
                )}
            </div>
        </>
    );
}
export default ProfesseurHome;
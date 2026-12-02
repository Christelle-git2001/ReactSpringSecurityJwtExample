import { Routes, Route, Navigate } from "react-router-dom";
import PublicLayout from "../Design/Layouts/PublicLayout.jsx";
import LoginForm from "../auth/LoginForm";
import InscriptionHome from "../../page/InscriptionHome.jsx";
import Logout from "../auth/Logout";
import ErrorPage from "../../page/ErrorPage.jsx";
import EmployeurHome from "../../page/Employeur/EmployeurHome";
import GestionnaireHome from "../../page/Gestionnaire/GestionnaireHome.jsx";
import EtudiantHome from "../../page/Etudiant/EtudiantHome.jsx";
import ProfesseurHome from "../../page/Professeur/ProfesseurHome.jsx";
import AddOffer from "../Offer/AddOffer.jsx";
import SideBarLayout from "../Design/Layouts/SideBarLayout.jsx";
import AccountEtudiant from "../../page/Etudiant/AccountEtudiant.jsx";
import AccountEmployeur from "../../page/Employeur/AccountEmployeur.jsx";
import AccountGestionnaire from "../../page/Gestionnaire/AccountGestionnaire.jsx";
import EditOffer from "../Offer/EditOffer.jsx";
import OfferDetails from "../Offer/OfferDetails.jsx";
import GestionnaireCvs from "../../page/Gestionnaire/GestionnaireCvs.jsx";
import CVDetails from "../CV/CVDetails.jsx";
import CandidatureDetails from "../Candidature/CandidatureDetails.jsx";
import AddTargetedOffer from "../Offer/AddTargetedOffer.jsx";
import GestionEntrevue from "../Entrevue/GestionEntrevue.jsx";
import GestionnaireAttribution from "../../page/Gestionnaire/GestionnaireAttribution.jsx";
import ViewProcess from "../Contrat/ViewProcess.jsx";
import OffreResumePage from "../../page/Offre/OffreResumePage.jsx";
import ContratEtudiant from "../../page/Etudiant/ContratEtudiant.jsx";
import Rapport from "../../component/Rapport/Rapport.jsx";
import ConsultationRapport from "../../page/Gestionnaire/ConsultationRapport.jsx";

export default function AppRoutes({
                                      user,
                                      error,
                                      message,
                                      setError,
                                      setUser,
                                      addEtudiant,
                                      addProfesseur,
                                      addEmployeur,
                                      setMessage,
                                      openDrawer
                                  }) {
    return (
        <Routes>

            <Route element={<PublicLayout />}>
                <Route path="/login" element={<LoginForm user={user} setUser={setUser} setError={setError} />} />

                <Route
                    path="/inscription"
                    element={
                        <InscriptionHome
                            addEtudiant={addEtudiant}
                            addProfesseur={addProfesseur}
                            addEmployeur={addEmployeur}
                            error={error}
                            message={message}
                            setError={setError}
                            setMessage={setMessage}
                        />
                    }
                />

                <Route path="/" element={<Navigate to="/login" />} />
            </Route>

            <Route element={<SideBarLayout user={user} openDrawer={openDrawer} />}>
                <Route path="/logout" element={<Logout setUser={setUser} />} />
                <Route path="/etudiant" element={<EtudiantHome user={user} />} />
                <Route path="/etudiant/cv" element={<AccountEtudiant user={user}/>}/>
                <Route path="/etudiant/contrat" element={<ContratEtudiant user={user}/>}/>

                <Route path="/employeur" element={<EmployeurHome user={user}/>} />
                <Route path="/employeur/account" element={<AccountEmployeur/>}/>
                <Route path="/employeur/offres/nouvelle" element={<AddOffer />} />
                <Route path="/employeur/offres/modifier" element={<EditOffer />} />
                <Route path="/employeur/candidatures/details" element={<CandidatureDetails user={user} />} />
                <Route path="/employeur/entrevues" element={<GestionEntrevue />} />
                <Route path="/etudiant/candidatures" element={<EtudiantHome user={user} />} />
                <Route path="/etudiant/entrevues" element={<EtudiantHome user={user} />} />

                <Route path="/professeur" element={<ProfesseurHome user={user} />} />
                <Route path="/professeur/resumeOffre" element={<OffreResumePage/>}/>

                <Route path="/gestionnaire" element={<GestionnaireHome user={user}/>} />
                <Route path="/gestionnaire/account" element={<AccountGestionnaire />}/>
                <Route path="/gestionnaire/cvs" element={<GestionnaireCvs user={user} />} />
                <Route path="/gestionnaire/offres/details" element={<OfferDetails/>} />
                <Route path="/gestionnaire/cvs/details" element={<CVDetails/>} />
                <Route path="/gestionnaire/offres/nouvelle-ciblee" element={<AddTargetedOffer />} />
                <Route path="/gestionnaire/attribution" element={<GestionnaireAttribution/>} />
                <Route path="/gestionnaire/candidatures/:candidatureId/contrat" element={<ViewProcess user={user} />} />
                <Route path="/gestionnaire/rapports" element={<Rapport />}/>
                <Route path="/gestionnaire/rapports/:id" element={<ConsultationRapport />}/>

                <Route path="/error" element={<ErrorPage error={error} />} />
            </Route>
        </Routes>
    );
}
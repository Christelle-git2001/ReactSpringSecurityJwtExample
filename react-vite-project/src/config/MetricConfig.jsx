import {Role} from "../enum/Role.jsx";
import {FiFileText, FiTrendingUp, FiUser, FiUserCheck, FiUsers, FiUserX} from "react-icons/fi";
import {
    FaBriefcase,
    FaChalkboardTeacher,
    FaFileContract,
    FaPercent,
    FaRegFilePdf,
    FaUsers,
    FaUsersSlash
} from "react-icons/fa";
import {IoIdCard} from "react-icons/io5";
import {MdFactCheck} from "react-icons/md";
import {TbContract} from "react-icons/tb";
import {FaFileCircleCheck, FaFileCircleQuestion} from "react-icons/fa6";

export const metricConfig = [
    {
        id: "etudiants_gestionnaire",
        dataKey : "etudiants",
        title: "inscription.etudiant",
        role: [Role.GESTIONNAIRE],
        tone: "blue",
        cards: [
            { id: "cvVerification", label: "dashboard.pending_cvs_count", key: "cvVerification", icon: FiFileText, endpoint : "gestionnaire/rapports/cvs/en-attente" },
            { id: "etudiantInscrits", label: "dashboard.gestionnaire.etudiants_inscrits", key: "etudiantInscrits", icon: FiUser, endpoint : "gestionnaire/rapports/etudiants" },
            { id: "aucunStageTrouve", label: "dashboard.gestionnaire.aucun_stage_trouve", key: "aucunStageTrouve", icon: FiUserX, endpoint : "gestionnaire/rapports/etudiants/stage-non-trouve" },
            { id: "stageTrouve", label: "dashboard.gestionnaire.stage_trouve", key: "stageTrouve", icon: FiUserCheck, endpoint : "gestionnaire/rapports/etudiants/stage-trouve" },
            { id: "tauxPlacement", label: "dashboard.gestionnaire.taux_placement", key: "tauxPlacement", icon: FiTrendingUp, suffix: "%",clickOff : true},
        ]

    },
    {
        id: "professeur_gestionnaire",
        dataKey : "professeurs",
        title: "inscription.professeur",
        role: [Role.GESTIONNAIRE],
        tone: "purple",
        cards: [
            { id: "professeurInscrit", label : "dashboard.gestionnaire.professeur_inscrit", key:"professeurInscrit", icon: FaChalkboardTeacher, endpoint : "gestionnaire/rapports/professeurs" },
            { id: "professeurEleve", label: "dashboard.gestionnaire.professeur_eleves", key: "professeurEleve", icon: FaUsers, endpoint : "gestionnaire/rapports/professeurs/etudiant-a-charge" },
            { id: "professeurSansEleve", label: "dashboard.gestionnaire.professeur_sans_eleves", key: "professeurSansEleve", icon: FaUsersSlash, endpoint : "gestionnaire/rapports/professeurs/sans-etudiant-a-charge" },
            { id: "moyenneEleve", label: "dashboard.gestionnaire.professeur_moyenne", key: "moyenneEleve", icon: FiUsers, clickOff : true },
        ]

    },
    {
        id: "employeur_gestionnaire",
        dataKey: "employeurs",
        title: "inscription.employeur",
        role: [Role.GESTIONNAIRE],
        tone: "green_background",
        cards: [
            { id: "offreVerification", label: "dashboard.gestionnaire.offreVerification", key: "offreVerification", icon: FaBriefcase, endpoint : "gestionnaire/rapports/offres/en-attente" },
            { id: "employeursInscrits", label: "dashboard.gestionnaire.employeur_inscrit", key: "employeursInscrits", icon: IoIdCard, endpoint : "gestionnaire/rapports/employeurs" },
            { id: "offresActives", label: "dashboard.gestionnaire.offre_active", key: "offresActives", icon: MdFactCheck, endpoint : "gestionnaire/rapports/offres/actives"  },
            { id: "offreSansStagiaire", label: "dashboard.gestionnaire.offre_sans_stagiaire", key: "offreSansStagiaire", icon: FaUsersSlash, endpoint : "gestionnaire/rapports/offres/sans-candidature" },
            { id: "tauxOffres", label: "dashboard.gestionnaire.taux_offres", key: "tauxOffres", icon: FaPercent, suffix: "%",clickOff : true},
        ]
    },
    {
        id: "contrat_gestionnaire",
        dataKey: "contrats",
        title: "dashboard.contracts_title",
        role: [Role.GESTIONNAIRE],
        tone: "cyan_background",
        cards: [
            { id: "nombreContratASigner", label: "dashboard.gestionnaire.nombre_contrat_a_signer", key: "nombreContratASigner", icon: TbContract, endpoint : "gestionnaire/contrat/attente-signature"  },
            { id: "contratSigne", label: "dashboard.gestionnaire.contrat_signe", key: "contratSigne", icon: FaFileContract, endpoint : "gestionnaire/contrat/contrat-signee"  },
            { id: "nombreContratGenerer", label: "dashboard.gestionnaire.nombre_contrat_generer", key: "nombreContratGenerer", icon: FaRegFilePdf  },
            { id: "contratBloque", label: "dashboard.gestionnaire.contrat_bloque", key: "contratBloque", icon: FaFileCircleQuestion, endpoint : "gestionnaire/rapports/contrat-bloquee"  },
            { id: "tauxFinalisation", label: "dashboard.gestionnaire.taux_finalisation", key: "tauxFinalisation", icon: FaFileCircleCheck, suffix: "%",clickOff : true },
        ]
    }
]


export const formatCardValue = (value, suffix) => {
    if (value === null || value === undefined || value === "-") return "-";
    if (!suffix) return value;

    const text = String(value).trim();
    return text.endsWith(suffix) ? text : `${text}${suffix}`;
};
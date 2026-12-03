import { useNavigate } from "react-router-dom";
import fetcher from "../utils/fetcher.js";

const couleurs = {
    gestionnaire: "bg-yellow-500",
    etudiant: "bg-pink-500",
    professeur: "bg-green-500",
    employeur: "bg-purple-500",
};

export default function ConnexionRapide({ role = "etudiant", compte = role, setUser, children }) {
    const navigate = useNavigate();

    const connexion = async () => {
        try {
            const response = await fetcher(`/api/auth/login/${compte}`, { method: "POST" });
            if (!response.ok) throw new Error("Erreur lors de la connexion rapide");
            const token = await response.text();
            localStorage.setItem("token", token);
            const profilResponse = await fetcher("/user/me", {});
            if (!profilResponse.ok) throw new Error("Impossible de charger le profil");
            const profil = await profilResponse.json();
            setUser({ ...profil, isLoggedIn: true });
            navigate(`/${role}`);
        } catch (error) {
            console.error(error);
        }
    };

    return (
        <div className="mt-4 text-center">
            <button type="button" onClick={connexion}
                    className={`${couleurs[role]} p-5 rounded-3xl underline font-bold text-black transition-colors hover:text-blue-600 cursor-pointer`}>
                {children}
            </button>
        </div>
    );
}
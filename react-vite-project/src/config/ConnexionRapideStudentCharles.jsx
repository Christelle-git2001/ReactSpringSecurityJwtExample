import { useNavigate } from "react-router-dom";
import fetcher from "../utils/fetcher.js";

const ConnexionRapideStudentCharles = () => {
    const navigate = useNavigate();
    const connexion = async () => {
        try {
            const response = await fetcher('/api/auth/login/charles-ancien', { method: 'POST' });
            if (!response.ok) {
                throw new Error('Erreur lors de la connexion rapide');
            }
            const token = await response.text();
            localStorage.setItem('token', token);
            navigate('/etudiant');
        } catch (error) {
            console.error(error);
        }
    };

    return (
        <div className="mt-4 text-center">
            <button type="button" onClick={connexion}
                    className="bg-pink-500 p-5 rounded-3xl underline font-bold text-black transition-colors hover:text-blue-600 cursor-pointer">
                Étudiant - Charles Ancien
            </button>
        </div>
    );
};

export default ConnexionRapideStudentCharles;
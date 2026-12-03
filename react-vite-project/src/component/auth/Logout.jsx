import { useEffect, useRef } from "react";
import { useNavigate } from "react-router-dom";
import { getNotifications, marquerNotificationLue } from "../../api/notification.jsx";

const Logout = ({ user, setUser }) => {
  const navigate = useNavigate();
  const deconnexionEnCours = useRef(false);
  const role = (user?.role?.name ?? user?.role)?.replace("ROLE_", "");

  useEffect(() => {
    if (deconnexionEnCours.current) return;
    deconnexionEnCours.current = true;

    const deconnecter = async () => {
      try {
        if (role === "ETUDIANT" && user?.id) {
          const notifications = await getNotifications(user.id, { ignoreSession: true });
          await Promise.all(notifications.filter(n => !n.estLu && n.notificationType === "NOUVELLE_OFFRE_STAGE")
            .map(n => marquerNotificationLue(n.id)));
        }
      } catch (error) {
        console.error("Impossible de marquer les nouvelles offres comme lues :", error);
      } finally {
        localStorage.removeItem("token");
        localStorage.removeItem("sessionCible");
        setUser(null);
        window.dispatchEvent(new CustomEvent("sessionChanged", { detail: "" }));
        navigate('/');
      }
    };

    deconnecter();
  }, [setUser, navigate, user?.id, role]);

  return null;
};

export default Logout;
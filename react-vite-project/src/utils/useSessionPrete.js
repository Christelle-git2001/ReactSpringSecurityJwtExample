import { useEffect, useState } from "react";

export default function useSessionPrete() {
    const [sessionPrete, setSessionPrete] = useState(() => Boolean(localStorage.getItem("sessionCible")));

    useEffect(() => {
        const actualiser = () => setSessionPrete(Boolean(localStorage.getItem("sessionCible")));
        window.addEventListener("sessionChanged", actualiser);
        actualiser();
        return () => window.removeEventListener("sessionChanged", actualiser);
    }, []);

    return sessionPrete;
}
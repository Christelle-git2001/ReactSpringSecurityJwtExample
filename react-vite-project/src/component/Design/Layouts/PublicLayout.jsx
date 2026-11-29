import { Outlet } from "react-router-dom";
import ThemeToggle from "../ThemeToggle.jsx";
import LanguageSwitch from "../../../locales/LanguageSwitch.jsx";

export default function PublicLayout() {
    return (
        <>
            <div className="fixed right-4 top-4 z-50 flex items-center gap-3">
                <ThemeToggle />
                <LanguageSwitch />
            </div>
            <div className="pageLayout">
                <Outlet />
            </div>
        </>
    );
}

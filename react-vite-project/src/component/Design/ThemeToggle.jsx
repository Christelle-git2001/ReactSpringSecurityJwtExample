import { useEffect, useState } from "react";
import { useTranslation } from "react-i18next";
import { FiMoon, FiSun } from "react-icons/fi";
import { applyTheme, getSavedTheme, saveTheme } from "../../utils/theme.js";

export default function ThemeToggle() {
    const { t } = useTranslation();
    const [theme, setTheme] = useState(getSavedTheme);

    useEffect(() => {
        const syncTheme = () => {
            const savedTheme = getSavedTheme();
            applyTheme(savedTheme);
            setTheme(savedTheme);
        };

        window.addEventListener("theme-change", syncTheme);
        window.addEventListener("storage", syncTheme);
        return () => {
            window.removeEventListener("theme-change", syncTheme);
            window.removeEventListener("storage", syncTheme);
        };
    }, []);

    const handleThemeChange = (event) => {
        const nextTheme = event.currentTarget.checked ? "dark" : "light";
        setTheme(nextTheme);
        saveTheme(nextTheme);
    };

    return (
        <label className="swap swap-rotate text-white cursor-pointer">
            <input
                type="checkbox"
                role="switch"
                className="cursor-pointer"
                aria-label={t("header.theme", { defaultValue: "Theme" })}
                checked={theme === "dark"}
                onChange={handleThemeChange}
            />
            <FiSun className="swap-off size-6 pointer-events-none" aria-hidden="true" />
            <FiMoon className="swap-on size-6 pointer-events-none" aria-hidden="true" />
        </label>
    );
}

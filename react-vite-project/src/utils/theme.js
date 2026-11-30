export const THEME_STORAGE_KEY = "ik-theme";

export function getSavedTheme() {
    return localStorage.getItem(THEME_STORAGE_KEY) === "dark" ? "dark" : "light";
}

export function applyTheme(theme) {
    const activeTheme = theme === "dark" ? "dark" : "light";
    document.documentElement.dataset.theme = activeTheme;
    document.documentElement.style.colorScheme = activeTheme;
}

export function saveTheme(theme) {
    const activeTheme = theme === "dark" ? "dark" : "light";
    localStorage.setItem(THEME_STORAGE_KEY, activeTheme);
    applyTheme(activeTheme);
    window.dispatchEvent(new Event("theme-change"));
}

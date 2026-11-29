import { StrictMode } from "react";
import { createRoot } from 'react-dom/client';
import { BrowserRouter } from "react-router-dom";
import "./i18n.jsx"
import App from "./App.jsx";
import "./index.css";
import { applyTheme, getSavedTheme } from "./utils/theme.js";

applyTheme(getSavedTheme());

createRoot(document.getElementById('root')).render(
    <StrictMode>
        <BrowserRouter>
            <App />
        </BrowserRouter>
    </StrictMode>,
)

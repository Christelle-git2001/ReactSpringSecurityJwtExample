import { render, screen } from "@testing-library/react";
import { MemoryRouter } from "react-router-dom";
import GestionEntrevue from "../../component/Entrevue/GestionEntrevue.jsx";
import { getCandidaturesEmployeur, getEntrevuesEmployeur } from "../../api/employeur.jsx";

jest.mock("react-i18next", () => ({ useTranslation: () => ({ t: (key) => key }) }));
jest.mock("../../component/Entrevue/AddEntrevue.jsx", () => () => null);
jest.mock("../../component/Entrevue/Agenda", () => ({ entrevuesList = [] }) => (
    <div data-testid="agenda">{entrevuesList.map((entrevue) => entrevue.id).join(",")}</div>
));
jest.mock("../../api/employeur.jsx", () => ({
    getCandidaturesEmployeur: jest.fn(),
    getEntrevuesEmployeur: jest.fn(),
    PlanifierEntrevue: jest.fn(),
}));

describe("Gestion des entrevues employeur", () => {
    beforeEach(() => {
        getCandidaturesEmployeur.mockResolvedValue([]);
    });

    it("affiche seulement les entrevues actives dont la date est à venir", async () => {
        const maintenant = Date.now();
        const dateFuture = new Date(maintenant + 24 * 60 * 60 * 1000).toISOString();
        const datePassee = new Date(maintenant - 24 * 60 * 60 * 1000).toISOString();
        getEntrevuesEmployeur.mockResolvedValue([
            { id: 1, statut: "A_CONFIRMER", dateHeureEntrevue: dateFuture },
            { id: 2, statut: "CONFIRMEE", dateHeureEntrevue: dateFuture },
            { id: 3, statut: "TERMINEE", dateHeureEntrevue: dateFuture },
            { id: 4, statut: "REFUSEE", dateHeureEntrevue: dateFuture },
            { id: 5, statut: "CONFIRMEE", dateHeureEntrevue: datePassee },
            { id: 6, statut: "CONFIRMEE", dateHeureEntrevue: "date invalide" },
        ]);

        render(
            <MemoryRouter>
                <GestionEntrevue />
            </MemoryRouter>
        );

        expect(await screen.findByTestId("agenda")).toHaveTextContent("1,2");
    });
});

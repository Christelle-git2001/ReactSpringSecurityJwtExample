import { fireEvent, render, screen, waitFor, within } from "@testing-library/react";
import Entrevue from "../../component/Entrevue/Entrevue.jsx";

jest.mock("react-i18next", () => ({ useTranslation: () => ({ t: (key) => key }) }));

const entrevue = {
    id: 20,
    statut: "A_CONFIRMER",
    heure: "10:00",
    duree: 30,
    mode: "EN_LIGNE",
    posteTitre: "Stage développeur",
};

describe("Réponse à une convocation depuis l'agenda", () => {
    it("demande confirmation avant d'accepter une convocation", async () => {
        const onRespondToInvitation = jest.fn().mockResolvedValue(undefined);
        const onClick = jest.fn();
        render(<Entrevue entrevue={entrevue} onClick={onClick} onRespondToInvitation={onRespondToInvitation} />);

        fireEvent.click(screen.getByRole("button", { name: "convocation.accept" }));
        fireEvent.click(screen.getByRole("button", { name: "convocation.response.accept" }));

        await waitFor(() => expect(onRespondToInvitation).toHaveBeenCalledWith(entrevue, "ACCEPTER", ""));
        expect(onClick).not.toHaveBeenCalled();
        expect(screen.queryByRole("dialog")).not.toBeInTheDocument();
    });

    it("exige un motif avant de confirmer le refus d'une convocation", async () => {
        const onRespondToInvitation = jest.fn().mockResolvedValue(undefined);
        render(<Entrevue entrevue={entrevue} onRespondToInvitation={onRespondToInvitation} />);

        fireEvent.click(screen.getByRole("button", { name: "convocation.reject" }));
        fireEvent.click(screen.getByRole("button", { name: "convocation.response.reject" }));
        expect(screen.getByRole("alert")).toHaveTextContent("convocation.refusal_reason_required");
        expect(onRespondToInvitation).not.toHaveBeenCalled();

        fireEvent.change(screen.getByRole("textbox"), { target: { value: "Conflit d'horaire" } });
        fireEvent.click(screen.getByRole("button", { name: "convocation.response.reject" }));

        await waitFor(() => expect(onRespondToInvitation).toHaveBeenCalledWith(
            entrevue,
            "REFUSER",
            "Conflit d'horaire"
        ));
    });

    it("n'affiche pas les actions pour une entrevue déjà confirmée", () => {
        render(<Entrevue entrevue={{ ...entrevue, statut: "CONFIRMEE" }} onRespondToInvitation={jest.fn()} />);

        expect(screen.queryByRole("button", { name: "convocation.accept" })).not.toBeInTheDocument();
        expect(screen.queryByRole("button", { name: "convocation.reject" })).not.toBeInTheDocument();
    });

    it("ouvre la réponse depuis une notification avec les détails et permet d'accepter", async () => {
        const onRespondToInvitation = jest.fn().mockResolvedValue(undefined);
        const convocation = {
            ...entrevue,
            date: "2026-11-29",
            heure: "13:45",
            duree: 45,
            employeurNom: "Atelier Exemple",
        };
        render(
            <Entrevue
                entrevue={convocation}
                onRespondToInvitation={onRespondToInvitation}
                ouvrirModalReponse
            />
        );

        expect(await screen.findByRole("dialog")).toBeInTheDocument();
        const dialog = screen.getByRole("dialog");
        expect(within(dialog).getByText("Stage développeur")).toBeInTheDocument();
        expect(within(dialog).getByText("Atelier Exemple")).toBeInTheDocument();
        expect(document.querySelector('time[datetime="2026-11-29T13:45"]')).toBeInTheDocument();
        expect(within(dialog).getByText("entrevue.mode_online")).toBeInTheDocument();

        fireEvent.click(screen.getByRole("button", { name: "convocation.response.accept" }));

        await waitFor(() => expect(onRespondToInvitation).toHaveBeenCalledWith(
            convocation,
            "ACCEPTER",
            ""
        ));
        expect(screen.queryByRole("dialog")).not.toBeInTheDocument();
    });

    it("demande un motif si l'étudiant refuse depuis la notification", async () => {
        const onRespondToInvitation = jest.fn().mockResolvedValue(undefined);
        render(
            <Entrevue
                entrevue={entrevue}
                onRespondToInvitation={onRespondToInvitation}
                ouvrirModalReponse
            />
        );

        fireEvent.click(await screen.findByRole("button", { name: "convocation.response.reject" }));
        fireEvent.change(screen.getByRole("textbox"), { target: { value: "Conflit d'horaire" } });
        fireEvent.click(screen.getByRole("button", { name: "convocation.response.reject" }));

        await waitFor(() => expect(onRespondToInvitation).toHaveBeenCalledWith(
            entrevue,
            "REFUSER",
            "Conflit d'horaire"
        ));
    });
});

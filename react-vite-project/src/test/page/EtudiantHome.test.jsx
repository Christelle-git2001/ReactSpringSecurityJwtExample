import { act, fireEvent, render, screen, waitFor, within } from "@testing-library/react";
import { MemoryRouter } from "react-router-dom";
import EtudiantHome from "../../page/Etudiant/EtudiantHome.jsx";
import { accepterConvocation, obtenirCandidaturesEtudiant, obtenirCvInfo, obtenirOffres, obtenirToutesConvocations, postulerOffre, refuserConvocation } from "../../api/etudiant.jsx";
import { obtenirOffrePDF } from "../../api/employeur.jsx";
import { getNotifications, marquerNotificationLue } from "../../api/notification.jsx";

jest.mock("react-i18next", () => ({ useTranslation: () => ({ t: (key) => key, i18n: { language: "fr" } }) }));
jest.mock("../../component/CV/CvOnLandingPage.jsx", () => () => <div data-testid="cv-upload-prompt" />);
jest.mock("../../component/Entrevue/Agenda.jsx", () => ({ title, entrevuesList = [], onRespondToInvitation, ouvrirConvocationId }) => (
    <div data-testid="interview-agenda">
        {title && <h2>{title}</h2>}
        {entrevuesList.map(interview => (
            <span
                key={interview.id}
                id={`entrevue-${interview.id}`}
                data-response-modal-open={String(interview.id) === String(ouvrirConvocationId)}
            >
                {interview.id}
                {onRespondToInvitation && (
                    <>
                        <button aria-label={`accept interview ${interview.id}`} onClick={() => onRespondToInvitation(interview, "ACCEPTER", "")} />
                        <button aria-label={`decline interview ${interview.id}`} onClick={() => onRespondToInvitation(interview, "REFUSER", "Conflit d'horaire")} />
                    </>
                )}
            </span>
        ))}
    </div>
));
jest.mock("../../api/etudiant.jsx", () => ({
    accepterConvocation: jest.fn(), obtenirCandidaturesEtudiant: jest.fn(), obtenirCvInfo: jest.fn(), obtenirOffres: jest.fn(),
    obtenirToutesConvocations: jest.fn(), postulerOffre: jest.fn(), refuserConvocation: jest.fn(),
}));
jest.mock("../../api/employeur.jsx", () => ({ obtenirOffrePDF: jest.fn() }));
jest.mock("../../api/notification.jsx", () => ({
    getNotifications: jest.fn(), marquerNotificationLue: jest.fn(),
}));
jest.mock("../../component/PDF/PDFVisioneuse.jsx", () => ({
    PDFVisioneuse: ({ cvUrlAAffiche, onClose }) => (
        <div>
            {cvUrlAAffiche ? <span data-testid="preview-url">{cvUrlAAffiche}</span> : <span>Aucun fichier a lire</span>}
            <button onClick={onClose}>Fermer le PDF</button>
        </div>
    ),
}));

const user = { id: 10, department: "INFORMATIQUE" };
const offers = [
    { id: 2, title: "Ancienne offre", description: "Autre stage", salary: 20 },
    { id: 1, title: "Nouvelle offre", description: "Description du stage", salary: 20 },
];
const afficherAccueil = (entry = "/") => render(
    <MemoryRouter initialEntries={[entry]} future={{ v7_startTransition: true, v7_relativeSplatPath: true }}>
        <EtudiantHome user={user} />
    </MemoryRouter>
);

describe("Consultation des nouvelles offres", () => {
    let notifications;

    beforeEach(() => {
        jest.clearAllMocks();
        notifications = [{
            id: 100, notificationType: "NOUVELLE_OFFRE_STAGE",
            variables: { OFFRE_ID: "1" }, estLu: false,
        }];
        obtenirOffres.mockResolvedValue(offers);
        obtenirCandidaturesEtudiant.mockResolvedValue([]);
        obtenirCvInfo.mockResolvedValue({ statut: "ACCEPTEE" });
        obtenirToutesConvocations.mockResolvedValue([]);
        accepterConvocation.mockResolvedValue({});
        refuserConvocation.mockResolvedValue({});
        getNotifications.mockImplementation(async () => notifications.map(n => ({ ...n })));
        marquerNotificationLue.mockImplementation(async (id) => {
            notifications.find(n => n.id === id).estLu = true;
        });
        obtenirOffrePDF.mockResolvedValue({ ok: true, blob: async () => new Blob(["PDF"]) });
        URL.createObjectURL = jest.fn(() => "blob:offre");
        URL.revokeObjectURL = jest.fn();
        jest.spyOn(HTMLAnchorElement.prototype, "click").mockImplementation(() => {});
        HTMLDialogElement.prototype.showModal = jest.fn(function () {
            expect(within(this).getByTestId("preview-url")).toHaveTextContent("blob:offre");
            this.open = true;
        });
        HTMLDialogElement.prototype.close = jest.fn(function () { this.open = false; });
    });

    afterEach(() => jest.restoreAllMocks());

    it("affiche le composant de téléversement du CV sur l'accueil étudiant", async () => {
        afficherAccueil();

        expect(await screen.findByTestId("cv-upload-prompt")).toBeInTheDocument();
    });

    it("utilise le même style de titre pour la section des offres", async () => {
        afficherAccueil();

        expect(await screen.findByRole("heading", { name: "etudiant.dashboard.offers" }))
            .toHaveClass("text-xl", "font-bold", "text-[#043462]");
    });

    it.each(["actions.view", "actions.download"])(
        "enregistre la consultation via %s et la conserve à la reconnexion",
        async (action) => {
            const accueil = afficherAccueil();
            await screen.findByText("offre.new");
            const card = screen.getByText("Nouvelle offre").closest(".card");
            await act(async () => {
                fireEvent.click(within(card).getByRole("button", { name: action }));
            });

            await waitFor(() => expect(screen.queryByText("offre.new")).not.toBeInTheDocument());
            expect(marquerNotificationLue).toHaveBeenCalledWith(100);
            expect(screen.getByText("Nouvelle offre").closest(".card")).toBe(card);
            if (action === "actions.view") {
                await waitFor(() => expect(document.querySelector("dialog[open]")).toHaveAttribute("open"));
                const dialog = document.querySelector("dialog[open]");
                expect(card.contains(dialog)).toBe(false);
                expect(within(dialog).queryByText("Aucun fichier a lire")).not.toBeInTheDocument();
                await act(async () => {
                    fireEvent.click(within(dialog).getByText("Fermer le PDF"));
                });
                expect(document.querySelector("dialog[open]")).toBeNull();
            } else {
                await waitFor(() => expect(HTMLAnchorElement.prototype.click).toHaveBeenCalled());
            }

            accueil.unmount();
            afficherAccueil();
            await screen.findByText("Nouvelle offre");
            await waitFor(() => expect(getNotifications).toHaveBeenCalledTimes(3));
            expect(screen.queryByText("offre.new")).not.toBeInTheDocument();
            expect(screen.getByText("Ancienne offre")).toBeInTheDocument();
        }
    );

    it("conserve les offres non consultées comme nouvelles à la reconnexion", async () => {
        const accueil = afficherAccueil();
        await screen.findByText("offre.new");
        accueil.unmount();
        afficherAccueil();
        expect(await screen.findByText("offre.new")).toBeInTheDocument();
        expect(marquerNotificationLue).not.toHaveBeenCalled();
    });
    it("ne marque pas une offre comme lue si le PDF ne peut pas etre charge", async () => {
        obtenirOffrePDF.mockResolvedValue({ ok: false, status: 500 });
        afficherAccueil();
        await screen.findByText("offre.new");
        const card = screen.getByText("Nouvelle offre").closest(".card");
        await act(async () => fireEvent.click(within(card).getByRole("button", { name: "actions.view" })));
        expect(obtenirOffrePDF).toHaveBeenCalledWith(1);
        expect(marquerNotificationLue).not.toHaveBeenCalled();
        expect(screen.getByText("offre.new")).toBeInTheDocument();
    });

    it("marque l'offre comme lue au clic sur la description", async () => {
        afficherAccueil();
        await screen.findByText("offre.new");
        const card = screen.getByText("Nouvelle offre").closest(".card");
        await act(async () => {
            fireEvent.click(within(card).getByText("offre.description"));
        });
        expect(marquerNotificationLue).toHaveBeenCalledWith(100);
        expect(screen.queryByText("offre.new")).not.toBeInTheDocument();
    });

    it("marque l'offre comme lue au clic sur Postuler avant la fin de la candidature", async () => {
        let terminerCandidature;
        postulerOffre.mockImplementation(() => new Promise(resolve => { terminerCandidature = resolve; }));
        afficherAccueil();
        await screen.findByText("offre.new");
        const card = screen.getByText("Nouvelle offre").closest(".card");
        await act(async () => {
            fireEvent.click(within(card).getByRole("button", { name: "offre.apply" }));
        });

        await waitFor(() => expect(screen.queryByText("offre.new")).not.toBeInTheDocument());
        expect(postulerOffre).toHaveBeenCalledWith(1);
        expect(marquerNotificationLue).toHaveBeenCalledWith(100);
        expect(within(card).queryByText("offre.application_received")).not.toBeInTheDocument();

        await act(async () => terminerCandidature({}));
        expect(within(card).getByText("offre.application_received")).toBeInTheDocument();
        expect(marquerNotificationLue).toHaveBeenCalledTimes(1);
    });

    it("ne classe pas une offre deja postulee parmi les nouvelles offres", async () => {
        obtenirCandidaturesEtudiant.mockResolvedValue([{ id: 101, offreId: 1, statut: "SOUMISE" }]);
        afficherAccueil();
        await screen.findByText("offre.application_received");
        await waitFor(() => expect(getNotifications).toHaveBeenCalled());
        expect(screen.queryByText("offre.new")).not.toBeInTheDocument();
        expect(marquerNotificationLue).not.toHaveBeenCalled();
    });

    it("affiche les indicateurs des offres, candidatures, entrevues et contrats", async () => {
        obtenirOffres.mockResolvedValue([...offers, { id: 3, title: "Offre récente", description: "Nouveau stage" }]);
        notifications = [{
            id: 101, notificationType: "NOUVELLE_OFFRE_STAGE",
            variables: { OFFRE_ID: "3" }, estLu: false,
        }];
        obtenirCandidaturesEtudiant.mockResolvedValue([
            { id: 101, offreId: 1, statut: "ACCEPTEE" },
            { id: 102, offreId: 2, statut: "CONTRAT_CREE" },
        ]);
        obtenirToutesConvocations.mockResolvedValue([
            { id: 201, candidatureId: 102, statut: "A_CONFIRMER" },
            { id: 202, candidatureId: 103, statut: "REFUSEE" },
        ]);

        afficherAccueil();

        await waitFor(() => {
            ["newOffers", "offers", "applications", "interviewsToConfirm", "interviews", "contractsToSign", "contracts", "stagesToAccept"].forEach((metric) => {
                expect(screen.getByRole("button", { name: `etudiant.dashboard.${metric}` })).toBeInTheDocument();
            });
            expect(screen.getByRole("heading", { name: "etudiant.dashboard.groups.offers" })).toBeInTheDocument();
            expect(screen.getByRole("heading", { name: "etudiant.dashboard.groups.applications" })).toBeInTheDocument();
            expect(screen.getByRole("heading", { name: "etudiant.dashboard.groups.interviews" })).toBeInTheDocument();
            expect(screen.getByRole("heading", { name: "etudiant.dashboard.groups.contracts" })).toBeInTheDocument();
            expect(within(screen.getByRole("button", { name: "etudiant.dashboard.newOffers" })).getByText("1")).toBeInTheDocument();
            expect(within(screen.getByRole("button", { name: "etudiant.dashboard.offers" })).getByText("3")).toBeInTheDocument();
            expect(within(screen.getByRole("button", { name: "etudiant.dashboard.applications" })).getByText("2")).toBeInTheDocument();
            expect(within(screen.getByRole("button", { name: "etudiant.dashboard.interviewsToConfirm" })).getByText("1")).toBeInTheDocument();
            expect(within(screen.getByRole("button", { name: "etudiant.dashboard.interviews" })).getByText("1")).toBeInTheDocument();
            expect(within(screen.getByRole("button", { name: "etudiant.dashboard.contractsToSign" })).getByText("1")).toBeInTheDocument();
            expect(within(screen.getByRole("button", { name: "etudiant.dashboard.contracts" })).getByText("1")).toBeInTheDocument();
            expect(within(screen.getByRole("button", { name: "etudiant.dashboard.stagesToAccept" })).getByText("1")).toBeInTheDocument();
        });
    });

    it("garde le statut accepté visible lorsque les actions sont verrouillées", async () => {
        obtenirCandidaturesEtudiant.mockResolvedValue([{
            id: 101,
            offreId: 1,
            offreTitle: "Stage accepté",
            statut: "ACCEPTEE",
            statutEtudiant: "STAGE_TROUVE",
            actionsDesactivees: true,
        }]);

        afficherAccueil();
        await screen.findByText("Ancienne offre");
        fireEvent.click(screen.getByRole("button", { name: "etudiant.dashboard.applications" }));

        const status = (await screen.findAllByText("candidature.status.acceptee"))
            .find((element) => element.tagName === "SPAN");
        expect(status).toBeDefined();
        expect(status).toHaveClass("bg-emerald-100");
        expect(screen.getByRole("button", { name: "stage.accept" })).toBeDisabled();
    });

    it("filtre les entrevues à confirmer et les contrats à signer", async () => {
        obtenirCandidaturesEtudiant.mockResolvedValue([
            { id: 101, offreId: 1, offreTitle: "Contrat à signer", statut: "CONTRAT_CREE" },
            { id: 102, offreId: 2, offreTitle: "Contrat déjà signé", statut: "CONTRAT_CREE", contratSigneParEtudiant: true },
        ]);
        obtenirToutesConvocations.mockResolvedValue([
            { id: 201, candidatureId: 101, statut: "A_CONFIRMER" },
            { id: 202, candidatureId: 102, statut: "CONFIRMEE" },
            { id: 203, candidatureId: 103, statut: "REFUSEE" },
        ]);

        afficherAccueil();
        await screen.findByText("Ancienne offre");
        fireEvent.click(screen.getByRole("button", { name: "etudiant.dashboard.interviewsToConfirm" }));
        expect(screen.getByRole("heading", { name: "etudiant.dashboard.interviewsToConfirm" })).toBeInTheDocument();
        expect(screen.getByTestId("interview-agenda")).toHaveTextContent("201");
        expect(screen.getByTestId("interview-agenda")).not.toHaveTextContent("202");
        expect(screen.queryByText("Ancienne offre")).not.toBeInTheDocument();

        fireEvent.click(screen.getByRole("button", { name: "etudiant.dashboard.contractsToSign" }));
        expect(await screen.findByText("Contrat à signer")).toBeInTheDocument();
        expect(screen.getByText("etudiant.dashboard.contractsToSign (1)")).toBeInTheDocument();
        expect(screen.queryByText("Contrat déjà signé")).not.toBeInTheDocument();

        fireEvent.click(screen.getByRole("button", { name: "etudiant.dashboard.stagesToAccept" }));
        expect(await screen.findByText("etudiant.dashboard.stagesToAccept (0)")).toBeInTheDocument();

        fireEvent.click(screen.getByRole("button", { name: "etudiant.dashboard.contracts" }));
        expect(await screen.findByText("etudiant.dashboard.contracts (2)")).toBeInTheDocument();
    });

    it("répond à une convocation depuis l'agenda et actualise les ressources", async () => {
        obtenirToutesConvocations.mockResolvedValue([
            { id: 201, candidatureId: 101, statut: "A_CONFIRMER" },
        ]);
        afficherAccueil();
        await screen.findByText("Ancienne offre");
        fireEvent.click(screen.getByRole("button", { name: "etudiant.dashboard.interviews" }));

        fireEvent.click(screen.getByRole("button", { name: "accept interview 201" }));

        await waitFor(() => {
            expect(accepterConvocation).toHaveBeenCalledWith(201);
            expect(obtenirToutesConvocations).toHaveBeenCalledTimes(2);
            expect(obtenirCandidaturesEtudiant).toHaveBeenCalledTimes(2);
        });
    });

    it("ouvre l'agenda sur l'entrevue pointée par la notification", async () => {
        obtenirToutesConvocations.mockResolvedValue([
            { id: 201, candidatureId: 101, statut: "A_CONFIRMER" },
        ]);
        afficherAccueil({
            pathname: "/etudiant/entrevues",
            state: { entrevueId: 201, from: "/etudiant/entrevues" },
        });

        expect(await screen.findByRole("button", { name: "etudiant.dashboard.interviews" }))
            .toHaveAttribute("aria-pressed", "true");
        expect(await screen.findByText("201")).toBeInTheDocument();
        await waitFor(() => {
            expect(document.getElementById("entrevue-201")).toHaveAttribute("data-response-modal-open", "true");
        });
    });

    it("sélectionne par défaut les offres et affiche uniquement la métrique choisie", async () => {
        obtenirOffres.mockResolvedValue([...offers, { id: 3, title: "Offre récente", description: "Nouveau stage" }]);
        notifications = [{
            id: 101, notificationType: "NOUVELLE_OFFRE_STAGE",
            variables: { OFFRE_ID: "3" }, estLu: false,
        }];
        obtenirCandidaturesEtudiant.mockResolvedValue([
            { id: 101, offreId: 1, offreTitle: "Candidature existante", statut: "SOUMISE" },
        ]);

        afficherAccueil();
        expect(screen.getByRole("button", { name: "etudiant.dashboard.offers" })).toHaveAttribute("aria-pressed", "true");
        expect(await screen.findByText("Ancienne offre")).toBeInTheDocument();
        expect(screen.queryByText("Candidature existante")).not.toBeInTheDocument();

        fireEvent.click(screen.getByRole("button", { name: "etudiant.dashboard.applications" }));
        expect(await screen.findByText("Candidature existante")).toBeInTheDocument();
        expect(screen.getByText("etudiant.dashboard.applications (1)")).toBeInTheDocument();
        fireEvent.click(screen.getByRole("button", { name: "etudiant.dashboard.newOffers" }));

        expect(await screen.findByText("Offre récente")).toBeInTheDocument();
        expect(screen.queryByText("Ancienne offre")).not.toBeInTheDocument();
        expect(screen.queryByText("Candidature existante")).not.toBeInTheDocument();
        fireEvent.click(screen.getByRole("button", { name: "etudiant.dashboard.offers" }));
        expect(screen.getByText("Ancienne offre")).toBeInTheDocument();
        expect(screen.queryByText("Candidature existante")).not.toBeInTheDocument();
    });

    it("affiche l'agenda seul lorsque la métrique des entrevues est sélectionnée", async () => {
        obtenirToutesConvocations.mockResolvedValue([
            { id: 201, candidatureId: 101, statut: "CONFIRMEE", dateHeureEntrevue: "2026-12-01T10:00:00", format: "EN_LIGNE" },
        ]);
        afficherAccueil();
        await screen.findByText("Ancienne offre");
        fireEvent.click(screen.getByRole("button", { name: "etudiant.dashboard.interviews" }));

        expect(screen.getByTestId("interview-agenda")).toHaveTextContent("201");
        expect(screen.getByRole("heading", { name: "etudiant.dashboard.interviews" })).toBeInTheDocument();
        expect(screen.queryByText("Ancienne offre")).not.toBeInTheDocument();
        expect(screen.queryByText("candidature.my_applications")).not.toBeInTheDocument();
    });

    it("regroupe les compteurs d'applications, d'entrevues et de contrats dans la timeline", async () => {
        obtenirCandidaturesEtudiant.mockResolvedValue([
            { id: 101, offreId: 1, offreTitle: "Candidature soumise", statut: "SOUMISE" },
            { id: 102, offreId: 2, offreTitle: "Candidature avec entrevue", statut: "ENTREVUE_PLANIFIEE" },
            { id: 103, offreId: 3, offreTitle: "Candidature avec contrat", statut: "CONTRAT_CREE" },
            { id: 104, offreId: 4, offreTitle: "Candidature acceptée", statut: "ACCEPTEE" },
            { id: 105, offreId: 5, offreTitle: "Offre acceptée", statut: "STAGE_TROUVE" },
            { id: 106, offreId: 6, offreTitle: "Offre refusée par l'étudiant", statut: "REFUSEE", motifRefus: "stage.refused_by_student" },
            { id: 107, offreId: 7, offreTitle: "Candidature refusée", statut: "REFUSEE", motifRefus: "Refus de l'employeur" },
        ]);
        obtenirToutesConvocations.mockResolvedValue([
            { id: 201, candidatureId: 102, statut: "TERMINEE" },
            { id: 202, candidatureId: 103, statut: "REFUSEE" },
        ]);
        obtenirCvInfo.mockResolvedValue({ statut: "EN_ATTENTE" });

        afficherAccueil();
        fireEvent.click(screen.getByRole("button", { name: "etudiant.dashboard.applications" }));

        expect(await screen.findByLabelText("etudiant.timeline.cvPending: etudiant.timeline.pending")).toBeInTheDocument();
        expect(screen.getByLabelText("etudiant.timeline.submitted: 7")).toBeInTheDocument();
        expect(screen.getByLabelText("etudiant.timeline.interviews: 1")).toBeInTheDocument();
        const timelineGroup = screen.getByRole("group", { name: "etudiant.timeline.title" });
        const acceptedApplications = within(timelineGroup).getByLabelText("etudiant.timeline.applicationsAccepted: 4");
        expect(acceptedApplications).toBeInTheDocument();
        expect(acceptedApplications.querySelector("svg")).not.toBeInTheDocument();
        expect(within(timelineGroup).getByLabelText("etudiant.timeline.applicationsRefused: 1")).toBeInTheDocument();
        expect(within(timelineGroup).getByLabelText("etudiant.timeline.offersDeclined: 1")).toBeInTheDocument();
        expect(screen.queryByText("candidature.actions_disabled")).not.toBeInTheDocument();
        expect(within(timelineGroup).getByLabelText("etudiant.timeline.offersAccepted: 2")).toBeInTheDocument();
        expect(within(timelineGroup).getByLabelText("etudiant.timeline.contracts: etudiant.timeline.completed")).toBeInTheDocument();

        ["ENTREVUE_PLANIFIEE", "CONFIRMEE", "TERMINEE"].forEach((status) => {
            const interviewStepLabel = within(timelineGroup).getByText(`candidature.interview_states.${status}`);
            expect(interviewStepLabel.closest("span.relative").querySelector("svg")).toBeInTheDocument();
        });

        const timelineLines = Array.from(timelineGroup.querySelector(".timeline-branch-lines").querySelectorAll("path"));
        expect(timelineLines.length).toBeGreaterThan(0);
        expect(timelineLines.every((line) => line.getAttribute("stroke") === "var(--app-timeline-completed)")).toBe(true);
    });

    it.each([
        ["ACCEPTEE", "cvApproved"],
        ["REFUSEE", "cvRefused"],
    ])("affiche le statut CV %s dans la timeline", async (statut, label) => {
        obtenirCvInfo.mockResolvedValue({ statut });
        afficherAccueil();
        fireEvent.click(screen.getByRole("button", { name: "etudiant.dashboard.applications" }));

        const state = statut === "REFUSEE" ? "refusedState" : "completed";
        expect(await screen.findByLabelText(`etudiant.timeline.${label}: etudiant.timeline.${state}`)).toBeInTheDocument();
    });

    it("reouvre le meme PDF apres fermeture par le fond du modal", async () => {
        afficherAccueil();
        await screen.findByText("offre.new");
        const card = screen.getByText("Nouvelle offre").closest(".card");
        await act(async () => {
            fireEvent.click(within(card).getByRole("button", { name: "actions.view" }));
        });
        await waitFor(() => expect(document.querySelector("dialog[open]")).not.toBeNull());
        const dialog = document.querySelector("dialog");
        await act(async () => {
            dialog.close();
            fireEvent(dialog, new Event("close"));
        });
        await act(async () => {
            fireEvent.click(within(card).getByRole("button", { name: "actions.view" }));
        });
        await waitFor(() => expect(dialog).toHaveAttribute("open"));
        expect(HTMLDialogElement.prototype.showModal).toHaveBeenCalledTimes(2);
        expect(obtenirOffrePDF).toHaveBeenCalledTimes(1);
    });

});
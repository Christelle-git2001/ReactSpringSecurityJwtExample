import React from 'react';
import { fireEvent, render, screen, waitFor } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import EmployeurHome from '../../page/Employeur/EmployeurHome.jsx';
import OffreStageCard from '../../component/Design/Cards/OffreStageCard.jsx';
import { getOffresEmployeur } from '../../api/employeur.jsx';
import { getNotifications, marquerNotificationLue } from '../../api/notification.jsx';

jest.mock('react-pdf', () => ({
    Document: () => <div>Document PDF Mock</div>,
    Page: () => <div>Page PDF Mock</div>,
    pdfjs: { GlobalWorkerOptions: { workerSrc: '' } }
}));

jest.mock('cally', () => ({}), { virtual: true });
jest.mock('../../api/gestionnaire.jsx', () => ({ getContratByCandidatureId: jest.fn() }));
jest.mock('../../api/pdf.jsx', () => ({ obtenirContratPDF: jest.fn(), obtenirEvaluationStagiairePDF: jest.fn() }));

const mockOpenDrawer = jest.fn();
const mockNavigate = jest.fn();

jest.mock('react-router-dom', () => ({
    ...jest.requireActual('react-router-dom'),
    useOutletContext: () => ({ openDrawer: mockOpenDrawer }),
    useNavigate: () => mockNavigate,
}));

jest.mock('../../api/employeur.jsx', () => ({
    getEntrevuesEmployeur: jest.fn(() => Promise.resolve([])),
    getOffresEmployeur: jest.fn(() => Promise.resolve([
        { id: 1, title: 'Développeur Web Junior', statut: 'ACCEPTEE', domain: 'INFORMATIQUE', description: 'Stage dev web' }
    ])),
    getCandidaturesEmployeur: jest.fn(() => Promise.resolve([
        {
            id: 101,
            offreId: 1,
            etudiantFirstName: 'Sébastien',
            etudiantLastName: 'Castonguay',
            offreTitle: 'Développeur Web Junior',
            etudiantDepartment: 'INFORMATIQUE'
        }
    ]))
}));

jest.mock('react-i18next', () => ({
    useTranslation: () => ({
        t: (key, options) => typeof options === "string" ? options : options?.defaultValue || key,
        i18n: { changeLanguage: () => new Promise(() => {}) },
    }),
}));

jest.mock('../../api/notification.jsx', () => ({
    getNotifications: jest.fn(() => Promise.resolve([])),
    marquerNotificationLue: jest.fn(() => Promise.resolve({})),
}));

beforeEach(() => {
    jest.clearAllMocks();
    localStorage.setItem("sessionCible", "AUTOMNE-2026");
});

describe('EmployeurHome - Gestion des candidatures et offres', () => {

    it("regroupe les métriques par onglet", async () => {
        render(
            <MemoryRouter>
                <EmployeurHome user={{ firstName: 'Roger' }} />
            </MemoryRouter>
        );

        const offresTab = await screen.findByRole('tab', { name: 'employeur.dashboard.groups.offers' });
        expect(offresTab).toHaveClass("tab-active");
        expect(offresTab.closest("section")).toHaveClass("border-green-200", "bg-green-50/70");
        expect(screen.getByText("employeur.dashboard.pendingOffers")).toBeInTheDocument();
        expect(screen.queryByText("employeur.dashboard.newApplications")).not.toBeInTheDocument();

        fireEvent.click(screen.getByRole('tab', { name: 'employeur.dashboard.groups.applications' }));

        expect(screen.getByText("employeur.dashboard.newApplications")).toBeInTheDocument();
        expect(screen.getByRole('tab', { name: 'employeur.dashboard.groups.applications' }).closest("section"))
            .toHaveClass("border-blue-200", "bg-blue-50/70");
        expect(screen.queryByText("employeur.dashboard.pendingOffers")).not.toBeInTheDocument();
    });

    it('devrait afficher correctement le message de bienvenue et les données chargées', async () => {
        render(
            <MemoryRouter>
                <EmployeurHome user={{ firstName: 'Roger', lastName: 'Malinois' }} />
            </MemoryRouter>
        );

        await waitFor(() => {
            expect(screen.getByText(/Roger Malinois/i)).toBeInTheDocument();
        });

        const offerElements = await screen.findAllByText(/Développeur Web Junior/i);
        expect(offerElements.length).toBeGreaterThan(0);

        expect(document.getElementById("candidatures-section")).toBeNull();
        fireEvent.click(await screen.findByText("candidature.list_title (1)"));
        const studentElement = await screen.findByText(/Sébastien Castonguay/i);
        expect(studentElement).toBeInTheDocument();
    });

    it('filtre les cartes selon le poste selectionne', async () => {
        getOffresEmployeur.mockResolvedValueOnce([
            { id: 1, title: 'Offre informatique', statut: 'ACCEPTEE', domain: 'INFORMATIQUE' },
            { id: 2, title: 'Offre architecture', statut: 'ACCEPTEE', domain: 'ARCHITECTURE' },
        ]);
        render(
            <MemoryRouter>
                <EmployeurHome user={{ firstName: 'Roger' }} />
            </MemoryRouter>
        );

        await screen.findByText('Offre informatique');
        await screen.findByText('candidature.list_title (1)');
        fireEvent.click(screen.getByText('actions.filter_by'));
        fireEvent.click(screen.getByRole('checkbox', { name: 'Offre architecture' }));

        expect(screen.getByText('Offre architecture')).toBeVisible();
        expect(screen.queryByText('Offre informatique')).not.toBeInTheDocument();
        expect(screen.getByText('candidature.list_title (0)')).toBeInTheDocument();

        fireEvent.click(screen.getByRole('checkbox', { name: 'Offre informatique' }));
        expect(screen.getByText('Offre informatique')).toBeVisible();
        expect(screen.getByText('candidature.list_title (1)')).toBeInTheDocument();
    });
});

describe('Offres directement dans les cartes employeur', () => {
    it('affiche seulement les candidatures associées à l’offre', () => {
        render(
            <MemoryRouter>
                <OffreStageCard
                    offer={{ id: 1 }}
                    candidatures={[
                        { id: 101, offreId: 1, etudiantFirstName: 'Sébastien', etudiantLastName: 'Castonguay' },
                        { id: 102, offreId: 2, etudiantFirstName: 'Autre', etudiantLastName: 'Étudiant' },
                    ]}
                />
            </MemoryRouter>
        );
        expect(screen.getByRole('button', { name: 'Sébastien Castonguay' })).toBeVisible();
        expect(screen.queryByText('Autre Étudiant')).not.toBeInTheDocument();
    });

    it('ouvre une candidature et marque sa notification comme lue', async () => {
        getNotifications.mockResolvedValueOnce([
            { id: 17, notificationType: 'NOUVELLE_CANDIDATURE', variables: { CANDIDATURE_ID: '101' }, estLu: false },
        ]);
        render(
            <MemoryRouter>
                <EmployeurHome user={{ id: 5, firstName: 'Roger' }} />
            </MemoryRouter>
        );
        await screen.findByText('candidature.list_title (1)');
        fireEvent.click(screen.getByRole('button', { name: 'Sébastien Castonguay' }));
        await waitFor(() => expect(mockNavigate).toHaveBeenCalledWith('/employeur/candidatures/details', {
            state: {
                candidature: expect.objectContaining({ id: 101 }),
                offer: expect.objectContaining({ id: 1 }),
                from: '/employeur',
            },
        }));
        expect(marquerNotificationLue).toHaveBeenCalledWith(17);
    });

    it('affiche un message si aucune candidature n’est reçue', () => {
        render(<MemoryRouter><OffreStageCard offer={{ id: 1 }} /></MemoryRouter>);
        expect(screen.getByText('candidature.no_candidatures')).toBeVisible();
    });

    it('affiche le commentaire de refus après ouverture du volet', () => {
        render(
            <MemoryRouter>
                <OffreStageCard offer={{ id: 1, statut: 'REFUSEE', rejectionComment: 'Précisez les tâches.' }} />
            </MemoryRouter>
        );
        expect(screen.getByText('Précisez les tâches.')).not.toBeVisible();
        fireEvent.click(screen.getByText('offre.rejection_comment'));
        expect(screen.getByText('Précisez les tâches.')).toBeVisible();
    });

    it('n’affiche pas le commentaire de refus d’une offre acceptée', () => {
        render(
            <MemoryRouter>
                <OffreStageCard offer={{ id: 1, statut: 'ACCEPTEE', rejectionComment: 'Précisez les tâches.' }} />
            </MemoryRouter>
        );
        expect(screen.queryByText('Précisez les tâches.')).not.toBeInTheDocument();
    });

    it('filtre les offres selon le statut choisi', async () => {
        getOffresEmployeur.mockResolvedValueOnce([
            { id: 1, title: 'Offre acceptée', statut: 'ACCEPTEE', domain: 'INFORMATIQUE' },
            { id: 2, title: 'Offre refusée', statut: 'REFUSEE', domain: 'INFORMATIQUE' },
        ]);
        render(
            <MemoryRouter>
                <EmployeurHome user={{ firstName: 'Roger' }} />
            </MemoryRouter>
        );
        await screen.findByText('Offre acceptée');
        expect(screen.getByText('Offre refusée')).toBeVisible();
        fireEvent.click(screen.getByText('actions.filter_by'));
        fireEvent.click(screen.getByRole('checkbox', { name: 'status.refusee' }));
        expect(screen.getByText('Offre refusée')).toBeVisible();
        expect(screen.queryByText('Offre acceptée')).not.toBeInTheDocument();
    });
});
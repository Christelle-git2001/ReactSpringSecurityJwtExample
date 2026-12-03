import React, { useRef, useState } from "react";
import { useTranslation } from "react-i18next";
import { FaCheckCircle, FaPlus, FaTimes, FaTrash } from "react-icons/fa";
import Button from "../Design/Button.jsx";
import { COMMON_USER_FIELDS } from "../registration/formFields.jsx";
import {
    CRITERES, CHAMPS_SUPERVISEUR, HEURES, MAX_HEURES_SEMAINE, MAX_QUARTS, formulaireVide, quartVide,
} from "../../utils/evaluationMilieuMapper.js";

const NIVEAUX = ["TOTALEMENT_EN_DESACCORD", "PLUTOT_EN_DESACCORD", "PLUTOT_EN_ACCORD", "TOTALEMENT_EN_ACCORD", "IMPOSSIBLE_DE_SE_PRONONCER"];
const DESACCORDS = ["PLUTOT_EN_DESACCORD", "TOTALEMENT_EN_DESACCORD"];
const SUPERVISEUR_REQUIS = ["firstName", "lastName", "fonction", "phone"];
const CHAMP_TELEPHONE = COMMON_USER_FIELDS.find(champ => champ.name === "phone");

const COULEUR_ACTIVE = "border-[#043462] bg-[#043462] text-white";
const COULEUR_INACTIVE = "border-[#043462]/25 bg-white text-[#043462] hover:border-[#043462]";

const CHAMP = "w-full rounded-lg border bg-white px-3 py-2 text-sm font-normal text-gray-800 focus:outline-none focus:border-[#043462] disabled:bg-gray-50 disabled:text-gray-700";

function Etoile() {
    return <span className="text-red-600" aria-hidden="true">*</span>;
}

function MessageErreur({ message, visible }) {
    if (!message) return null;
    return <span className="mt-1 block min-h-4 text-xs font-normal text-red-700">{visible ? message : ""}</span>;
}

function Champ({ label, erreur, message, requis = true, zoneTexte = false, ...props }) {
    const Balise = zoneTexte ? "textarea" : "input";
    return (
        <label className={`flex h-full flex-col text-sm font-semibold ${erreur ? "text-red-700" : "text-[#043462]"}`}>
            <span className="mb-1">{label} {requis && <Etoile />}</span>
            <Balise {...props} rows={zoneTexte ? 4 : undefined} aria-invalid={Boolean(erreur)}
                    className={`${CHAMP} mt-auto ${erreur ? "border-red-400" : "border-gray-200"}`} />
            <MessageErreur message={message} visible={Boolean(erreur)} />
        </label>
    );
}

function Info({ label, value }) {
    return (
        <div className="min-w-0">
            <p className="text-xs font-semibold uppercase tracking-wide text-gray-400">{label}</p>
            <p className="mt-0.5 break-words text-sm font-medium text-gray-800">{value || "—"}</p>
        </div>
    );
}

function Section({ titre, children }) {
    return (
        <section className="rounded-xl border border-gray-200 p-4 bg-[radial-gradient(circle_at_top_left,_#00CCCB33,_transparent_70%)]">
            <h3 className="mb-3 text-base font-bold text-[#043462]">{titre}</h3>
            {children}
        </section>
    );
}

const COLONNES = { 2: "sm:grid-cols-2", 3: "sm:grid-cols-3", 4: "sm:grid-cols-4", 5: "sm:grid-cols-5" };

function Choix({ name, legende, options, value, onChange, erreur, disabled, colonnes = options.length }) {
    return (
        <fieldset className={`grid grid-cols-1 gap-2 ${COLONNES[colonnes] ?? "sm:grid-cols-5"}`} aria-invalid={Boolean(erreur)}>
            <legend className="sr-only">{legende}</legend>
            {options.map(o => {
                const choisi = value === o.value;
                return (
                    <label key={o.value}
                           className={`flex h-full min-h-10 items-center justify-center rounded-lg border px-2 py-2 text-center text-xs font-semibold leading-tight transition-colors
                               focus-within:ring-2 focus-within:ring-success/50
                               ${disabled ? "cursor-default" : "cursor-pointer"}
                               ${choisi ?  COULEUR_ACTIVE: `${erreur ? "border-red-400 bg-white text-[#043462]" : COULEUR_INACTIVE}`}
                               ${disabled && !choisi ? "opacity-60" : ""}`}>
                        <input type="radio" className="sr-only" name={name} value={o.value}
                               checked={choisi} disabled={disabled} onChange={() => onChange(o.value)} />
                        {o.label}
                    </label>
                );
            })}
        </fieldset>
    );
}

function Question({ libelle, erreur, requis = true, children }) {
    return (
        <div className="flex flex-col gap-2 py-3">
            <p className={`text-sm font-medium ${erreur ? "text-red-700" : "text-gray-800"}`}>
                {libelle} {requis && <Etoile />}
            </p>
            {children}
        </div>
    );
}

function messageErreurApi(err) {
    return err?.response?.data?.message || err?.response?.data?.error || err?.message || null;
}

function EvaluationMilieuStage({ etudiant, employeur, offre, evaluationExistante, onSubmit, onClose, onSuccess }) {
    const { t } = useTranslation();
    const lectureSeule = Boolean(evaluationExistante);

    const [form, setForm] = useState(() => evaluationExistante ?? formulaireVide());
    const [erreurs, setErreurs] = useState({});
    const [envoi, setEnvoi] = useState(false);
    const [erreurApi, setErreurApi] = useState(null);
    const formulaireRef = useRef(null);
    const desactive = envoi || lectureSeule;

    const modifier = (nom, valeur) => {
        setForm(f => ({ ...f, [nom]: valeur }));
        setErreurs(e => ({ ...e, [nom]: false }));
    };

    const champ = (nom) => ({
        label: t(`evaluation_milieu.fields.${nom}`),
        value: form[nom] ?? "",
        erreur: Boolean(erreurs[nom]),
        disabled: desactive,
        onChange: (e) => modifier(nom, e.target.value),
    });

    const champSuperviseur = (nom) => ({
        label: t(`evaluation_milieu.supervisor.${nom}`),
        requis: SUPERVISEUR_REQUIS.includes(nom),
        value: form.superviseur[nom] ?? "",
        erreur: Boolean(erreurs[`superviseur.${nom}`]),
        disabled: desactive,
        ...(nom === "phone" && {
            placeholder: t("register.phone_placeholder"),
            pattern: CHAMP_TELEPHONE.pattern,
            maxLength: CHAMP_TELEPHONE.maxLength,
        }),
        onChange: (e) => {
            const valeur = e.target.value;
            setForm(f => ({ ...f, superviseur: { ...f.superviseur, [nom]: valeur } }));
            setErreurs(er => ({ ...er, [`superviseur.${nom}`]: false }));
        },
    });

    const repondre = (critere, valeur) => {
        setForm(f => ({ ...f, reponses: { ...f.reponses, [critere]: valeur } }));
        setErreurs(e => ({ ...e, [critere]: false }));
    };

    // --- Quarts de travail ---
    const modifierQuart = (index, cle, valeur) => {
        setForm(f => ({ ...f, quarts: f.quarts.map((q, i) => (i === index ? { ...q, [cle]: valeur } : q)) }));
        setErreurs(e => ({ ...e, [`quart.${index}.${cle}`]: false }));
    };
    const ajouterQuart = () => setForm(f => ({ ...f, quarts: [...f.quarts, quartVide()] }));
    const retirerQuart = (index) => {
        setForm(f => ({ ...f, quarts: f.quarts.filter((_, i) => i !== index) }));
        setErreurs(e => Object.fromEntries(Object.entries(e).filter(([cle]) => !cle.startsWith("quart."))));
    };

    const options = (paires) => paires.map(([value, cle]) => ({ value, label: t(`evaluation_milieu.options.${cle}`) }));
    const niveaux = NIVEAUX.map(n => ({ value: n, label: t(`evaluation_milieu.levels.${n}`) }));
    const ouiNon = options([["OUI", "OUI"], ["NON", "NON"]]);
    const aDesaccord = CRITERES.some(c => DESACCORDS.includes(form.reponses[c.id]));

    const valider = () => {
        const e = {};
        SUPERVISEUR_REQUIS.forEach(n => { if (!String(form.superviseur[n] ?? "").trim()) e[`superviseur.${n}`] = true; });
        const telephone = String(form.superviseur.phone ?? "").trim();
        if (telephone && !new RegExp(CHAMP_TELEPHONE.pattern).test(telephone)) e["superviseur.phone"] = true;
        CRITERES.forEach(c => { if (!form.reponses[c.id]) e[c.id] = true; });
        HEURES.forEach(n => {
            const heures = Number(form[n]);
            if (form[n] === "" || Number.isNaN(heures) || heures < 0 || heures > MAX_HEURES_SEMAINE) e[n] = true;
        });
        if (aDesaccord && !form.commentaires.trim()) e.commentaires = true;
        ["noStagePrivilegier", "nbStagiaireAccueil", "engagerMemeStagiaire", "quartsVariables"].forEach(n => { if (!form[n]) e[n] = true; });
        if (form.quartsVariables === "OUI") {
            form.quarts.forEach((q, i) => {
                if (!q.de) e[`quart.${i}.de`] = true;
                if (!q.a) e[`quart.${i}.a`] = true;
            });
        }
        setErreurs(e);
        return Object.keys(e).length === 0;
    };

    const allerPremiereErreur = () => {
        requestAnimationFrame(() => {
            const invalide = formulaireRef.current?.querySelector('[aria-invalid="true"]');
            if (!invalide) return;
            const estChoix = invalide.matches("fieldset");
            (estChoix ? invalide.querySelector("input") : invalide)?.focus({ preventScroll: true });
            (invalide.closest("li") ?? invalide.closest("label") ?? invalide)
                .scrollIntoView?.({ behavior: "smooth", block: "center" });
        });
    };

    const soumettre = async (event) => {
        event.preventDefault();
        if (lectureSeule) return;
        if (!valider()) {
            allerPremiereErreur();
            return;
        }

        setEnvoi(true);
        setErreurApi(null);
        try {
            await onSubmit({ ...form, superviseur: { ...form.superviseur, phone: String(form.superviseur.phone ?? "").trim() } });
            onSuccess?.(form);
        } catch (err) {
            console.error("Évaluation du milieu de stage : échec de l'envoi", err);
            setErreurApi(messageErreurApi(err) || t("error.generic"));
        } finally {
            setEnvoi(false);
        }
    };

    const aDesErreurs = Object.values(erreurs).some(Boolean);
    const nomStagiaire = `${etudiant?.firstName ?? ""} ${etudiant?.lastName ?? ""}`.trim();
    const contact = employeur ? `${employeur.firstName ?? ""} ${employeur.lastName ?? ""}`.trim() : "";
    const erreurQuarts = form.quartsVariables === "OUI" && Object.keys(erreurs).some(cle => cle.startsWith("quart.") && erreurs[cle]);

    return (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/50 p-4"
             role="dialog" aria-modal="true" aria-labelledby="titre-evaluation-milieu">
            <form ref={formulaireRef} onSubmit={soumettre} noValidate
                  className="flex max-h-[90vh] w-full max-w-4xl flex-col overflow-hidden rounded-2xl bg-white shadow-xl">

                {/* En-tête */}
                <div className="flex items-start gap-3 border-b border-gray-200 px-6 py-4">
                    <div className="min-w-0">
                        <h2 id="titre-evaluation-milieu" className="text-xl font-bold text-[#043462]">{t("evaluation_milieu.title")}</h2>
                        <p className="text-sm text-gray-600">{nomStagiaire} — {employeur?.businessName}</p>
                    </div>
                    <button type="button" onClick={onClose} disabled={envoi} aria-label={t("evaluation_milieu.close")}
                            className="ml-auto text-gray-400 hover:text-gray-700">
                        <FaTimes size={16} />
                    </button>
                </div>

                {/* Contenu défilant */}
                <div className="flex flex-1 flex-col gap-4 overflow-y-auto px-6 py-4">

                    {lectureSeule && (
                        <p className="flex items-center gap-2 rounded-xl border border-green-200 bg-green-100 px-4 py-3 text-sm font-semibold text-blue-800">
                            <FaCheckCircle aria-hidden="true" />
                            {t("evaluation_milieu.success")}
                        </p>
                    )}

                    {/* 1. Entreprise et stage */}
                    <Section titre={t("evaluation_milieu.sections.internship_info")}>
                        <div className="grid grid-cols-1 gap-3 sm:grid-cols-2">
                            <Info label={t("evaluation_milieu.fields.nomEntreprise")} value={employeur?.businessName} />
                            <Info label={t("evaluation_milieu.fields.personneContact")} value={contact} />
                            <Info label={t("evaluation_milieu.fields.telephone")} value={employeur?.phone} />
                            <Info label={t("evaluation_milieu.fields.ville")} value={employeur?.town} />
                            <Info label={t("evaluation_milieu.fields.nomStagiaire")} value={nomStagiaire} />
                            <Info label={t("evaluation_milieu.fields.salaireHoraire")} value={offre?.salary} />
                            <Info label={t("evaluation_milieu.fields.dateDebut")} value={offre?.startDate} />
                            <Info label={t("evaluation_milieu.fields.dateFin")} value={offre?.endDate} />
                        </div>
                    </Section>

                    {/* 2. Superviseur en entreprise */}
                    <Section titre={t("evaluation_milieu.sections.supervisor")}>
                        <div className="grid grid-cols-1 gap-3 sm:grid-cols-2">
                            {CHAMPS_SUPERVISEUR.map(n => (
                                <Champ key={n} type={n === "phone" ? "tel" : "text"} {...champSuperviseur(n)} />                            ))}
                        </div>
                    </Section>

                    {/* 3. Évaluation */}
                    <Section titre={t("evaluation_milieu.sections.evaluation")}>
                        <ul className="divide-y divide-[#043462]/10">
                            {CRITERES.map(c => (
                                <li key={c.id}>
                                    <Question libelle={t(`evaluation_milieu.criteres.${c.id}`)} erreur={erreurs[c.id]}>
                                        <Choix name={c.id} legende={t(`evaluation_milieu.criteres.${c.id}`)} options={niveaux}
                                               value={form.reponses[c.id]} onChange={v => repondre(c.id, v)}
                                               erreur={erreurs[c.id]} disabled={desactive} />
                                        {c.id === "tempsEncadrement" && (
                                            <div className="mt-2 grid grid-cols-1 gap-3 sm:grid-cols-3">
                                                {HEURES.map(n => (
                                                    <Champ key={n} type="number" min="0" max={MAX_HEURES_SEMAINE} step="0.5"
                                                           message={t("evaluation_milieu.errors.heures_max", { max: MAX_HEURES_SEMAINE })}
                                                           {...champ(n)} />
                                                ))}
                                            </div>
                                        )}
                                    </Question>
                                </li>
                            ))}
                        </ul    >
                        <p className="mt-2 text-xs text-gray-500">{t("evaluation_milieu.disagree_hint")}</p>
                    </Section>

                    {/* 4. Commentaires */}
                    <Section titre={t("evaluation_milieu.sections.comments")}>
                        <Champ zoneTexte requis={aDesaccord} {...champ("commentaires")} />
                    </Section>

                    {/* 5. Observations générales */}
                    <Section titre={t("evaluation_milieu.sections.observations")}>
                        <div className="divide-y divide-[#043462]/10">
                            <Question libelle={t("evaluation_milieu.questions.milieuPrivilegie")} erreur={erreurs.noStagePrivilegier}>
                                <Choix name="noStagePrivilegier" legende={t("evaluation_milieu.questions.milieuPrivilegie")}
                                       options={options([["1", "PREMIER_STAGE"], ["2", "DEUXIEME_STAGE"]])}
                                       value={form.noStagePrivilegier} onChange={v => modifier("noStagePrivilegier", v)}
                                       erreur={erreurs.noStagePrivilegier} disabled={desactive} colonnes={4} />
                            </Question>

                            <Question libelle={t("evaluation_milieu.questions.nombreStagiaires")} erreur={erreurs.nbStagiaireAccueil}>
                                <Choix name="nbStagiaireAccueil" legende={t("evaluation_milieu.questions.nombreStagiaires")}
                                       options={options([["1", "UN"], ["2", "DEUX"], ["3", "TROIS"], ["4", "PLUS_DE_TROIS"]])}
                                       value={form.nbStagiaireAccueil} onChange={v => modifier("nbStagiaireAccueil", v)}
                                       erreur={erreurs.nbStagiaireAccueil} disabled={desactive} colonnes={4} />
                            </Question>

                            <Question libelle={t("evaluation_milieu.questions.memeStagiaire")} erreur={erreurs.engagerMemeStagiaire}>
                                <Choix name="engagerMemeStagiaire" legende={t("evaluation_milieu.questions.memeStagiaire")}
                                       options={ouiNon} value={form.engagerMemeStagiaire}
                                       onChange={v => modifier("engagerMemeStagiaire", v)}
                                       erreur={erreurs.engagerMemeStagiaire} disabled={desactive} colonnes={4} />
                            </Question>

                            <Question libelle={t("evaluation_milieu.questions.quartsVariables")} erreur={erreurs.quartsVariables || erreurQuarts}>
                                <Choix name="quartsVariables" legende={t("evaluation_milieu.questions.quartsVariables")}
                                       options={ouiNon} value={form.quartsVariables}
                                       onChange={v => modifier("quartsVariables", v)}
                                       erreur={erreurs.quartsVariables} disabled={desactive} colonnes={4} />

                                {form.quartsVariables === "OUI" && (
                                    <div className="mt-2 flex flex-col gap-3">
                                        {form.quarts.map((q, i) => {
                                            const erreurDe = erreurs[`quart.${i}.de`];
                                            const erreurA = erreurs[`quart.${i}.a`];
                                            return (
                                                <div key={i} className="grid grid-cols-[1fr_1fr_2.5rem] items-start gap-3">
                                                    <Champ type="time" label={t("evaluation_milieu.fields.de")}
                                                           value={q.de} disabled={desactive}
                                                           erreur={erreurDe} message={t("evaluation_milieu.errors.debut_quart")}
                                                           onChange={e => modifierQuart(i, "de", e.target.value)} />
                                                    <Champ type="time" label={t("evaluation_milieu.fields.a")}
                                                           value={q.a} disabled={desactive}
                                                           erreur={erreurA} message={t("evaluation_milieu.errors.fin_quart")}
                                                           onChange={e => modifierQuart(i, "a", e.target.value)} />
                                                    {i > 0 && !desactive ? (
                                                        <button type="button" onClick={() => retirerQuart(i)}
                                                                aria-label={t("evaluation_milieu.remove_shift", { numero: i + 1 })}
                                                                className="mt-7 flex h-9 w-9 items-center justify-center rounded-lg text-gray-400 hover:bg-red-50 hover:text-red-600">
                                                            <FaTrash size={13} />
                                                        </button>
                                                    ) : <span aria-hidden="true" />}
                                                </div>
                                            );
                                        })}

                                        {!desactive && form.quarts.length < MAX_QUARTS && (
                                            <button type="button" onClick={ajouterQuart}
                                                    className="inline-flex w-fit items-center gap-2 rounded-lg border border-dashed border-success px-3 py-2 text-sm font-semibold text-[#043462] hover:bg-success/10">
                                                <FaPlus size={11} aria-hidden="true" />
                                                {t("evaluation_milieu.add_shift")}
                                            </button>
                                        )}
                                    </div>
                                )}
                            </Question>
                        </div>
                    </Section>
                </div>

                {/* Pied */}
                <div className="border-t border-gray-200 px-6 py-4">
                    {aDesErreurs && <p role="alert" className="mb-2 text-sm text-red-700">{t("evaluation_milieu.required")}</p>}
                    {erreurApi && <p role="alert" className="mb-2 text-sm text-red-700">{erreurApi}</p>}
                    <div className="flex flex-wrap items-center justify-between gap-3">
                        {!lectureSeule && <p className="text-xs text-gray-500">{t("evaluation_milieu.confirm_description")}</p>}
                        <div className="ml-auto flex gap-3">
                            <Button variant="secondary" type="button" onClick={onClose} disabled={envoi}>
                                {lectureSeule ? t("evaluation_milieu.close") : t("actions.cancel")}
                            </Button>
                            {!lectureSeule && (
                                <Button variant="success" type="submit" disabled={envoi}>
                                    {t("evaluation_milieu.submit")}
                                </Button>
                            )}
                        </div>
                    </div>
                </div>
            </form>
        </div>
    );
}

export default EvaluationMilieuStage;
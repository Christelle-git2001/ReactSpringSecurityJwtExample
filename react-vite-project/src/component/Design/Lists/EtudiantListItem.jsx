import EtudiantInfoCard from "../Cards/EtudiantInfoCard.jsx";

const EtudiantListItem = ({etudiant, isNew,entrevueEtudiantSelectedSetter, showDemandeStage}) => {
    return (
          <EtudiantInfoCard etudiant={etudiant} isNew={isNew} entrevueEtudiantSelectedSetter={entrevueEtudiantSelectedSetter} showDemandeStage={showDemandeStage}/>
    )
};export default EtudiantListItem;
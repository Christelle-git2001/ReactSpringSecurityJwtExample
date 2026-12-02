import ListItem from "./ListItem.jsx";
import { useTranslation } from "react-i18next";
import { FaBuilding } from "react-icons/fa";
import {getDepartmentKey} from "../../../utils/departementConverter.js";

const EmployeurListItem = ({
                               employeur,
                           }) => {
    const { t } = useTranslation();

    const fullName = [employeur?.firstName, employeur?.lastName]
        .filter(Boolean)
        .join(" ");

    const detailsRows = [
        employeur?.businessName && {
            label: t("add_employeur.business_name"),
            value: employeur.businessName,
        },
        employeur?.businessSector && {
            label: t("add_employeur.business_sector"),
            value: t("departement." + getDepartmentKey(employeur.businessSector)),
        },
        employeur?.town && {
            label: t("general.town"),
            value: employeur.town,
        },
        employeur?.phone && {
            label: t("general.phone"),
            value: employeur.phone,
        },
    ].filter(Boolean);

    const classNameBadge = "bg-blue-200 border-5 rounded-2xl border-blue-200";

    return (
            <ListItem
                icon={<FaBuilding className="size-5" />}
                title={
                    fullName ||
                    employeur?.businessName ||
                    t("gestionnaire.employeur.employeur_without_name")
                }
                subtitle={employeur?.email || ""}
                detailRows={detailsRows}
                badgeClassName={classNameBadge}
                tone="green_background"
            />
    );
};

export default EmployeurListItem;
import { useTranslation } from "react-i18next";

export default function LoadingSpinner({ className = "flex justify-center p-12" }) {
    const { t } = useTranslation();

    return (
        <div className={className} role="status" aria-label={t("actions.loading")}>
            <span className="loading loading-spinner loading-md text-[#043462]" />
        </div>
    );
}
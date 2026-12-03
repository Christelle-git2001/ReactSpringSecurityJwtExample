import {toneClasses} from "../../../utils/tones.jsx";
import Button from "../Buttons/Button.jsx";
import {t} from "i18next";

const DashboardMetricSection = ({title,tabs = [], activeTabId, onTabChange,children, className= "", sectionClassName = "", activeTabClassName = "", tone, onClick, activeMetrique}) => {
    const styles = toneClasses[tone] || toneClasses.purple;

    const hasTabs = Boolean(onTabChange) && tabs.length > 0;
    const sectionStyles = sectionClassName || `${styles.border} ${styles.gradient}`;

    return (
        <section className={`flex flex-col gap-4 rounded-xl border p-4 ${sectionStyles} ${className}`}>
            {hasTabs ? (
                <div className="flex">
                    <div role="tablist" className="tabs tabs-lift">
                        {tabs.map((tab) => {
                            const isActive = tab.id === activeTabId;
                            return (
                                <a
                                    key={tab.id}
                                    role="tab"
                                    onClick={() => onTabChange(tab.id)}
                                    className={`tab cursor-pointer ${isActive ? `tab-active ${activeTabClassName}` : ""} font-bold`}
                                >
                                    {tab.label}
                                </a>
                            );
                        })}
                    </div>
                    {activeMetrique !== null && (
                        <div className="flex flex-1 justify-end w-full">
                            <Button role="retour" onClick={onClick}>{t("dashboard.delete_selection")}</Button>
                        </div>
                    )}
                </div>
            ) : (
                title && <h2 className="text-lg font-bold">{title}</h2>
            )}

            <div className="grid grid-cols-1 gap-3 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-5">
                {children}
            </div>
        </section>
    );
};export default DashboardMetricSection;
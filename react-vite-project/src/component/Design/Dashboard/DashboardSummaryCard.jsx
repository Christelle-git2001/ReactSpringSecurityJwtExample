import React from "react";
import {toneClasses} from "../../../utils/tones.jsx";


function DashboardSummaryCard({ icon, value, label, tone = "blue", onClick, ariaLabel, actionLabel, className = "", onClickIsGlobal = false, isSelected = false, isClickable = true, compact = false }) {
    const styles = toneClasses[tone] || toneClasses.blue;

    return (
        <div
            className={`rounded-xl border ${styles.border} ${isSelected ? "border-4 border-black" : ""} bg-white shadow-sm ${compact ? "p-3" : "p-4"} flex items-center justify-between ${className} ${isClickable && onClickIsGlobal ? "cursor-pointer hover:bg-gray-100 transition-colors" : ""}`}
            onClick={onClickIsGlobal ? onClick : undefined}
        >
            <div className={compact ? "grid w-full min-w-0 grid-cols-[auto_minmax(0,1fr)] items-center gap-2" : "flex items-center gap-3"}>
                <div className={`shrink-0 ${compact ? "size-8" : "size-11"} rounded-xl flex items-center justify-center ${styles.icon}`}>
                    {typeof icon === "function" ? icon({ className: "size-5" }) : icon}
                </div>

                <div className={compact ? "contents" : undefined}>
                    <p className={`${compact ? "text-xl" : "text-2xl"} font-bold leading-tight text-[#043462]`}>{value}</p>
                    <p className={`text-xs font-semibold text-gray-600 ${compact ? "col-span-2 break-words" : ""}`}>{label}</p>
                </div>
            </div>

            {onClick && !onClickIsGlobal && (
                <button
                    type="button"
                    onClick={onClick}
                    className={`btn btn-sm shrink-0 rounded-lg border-none px-4 ${styles.action}`}
                    aria-label={ariaLabel}
                >
                    {actionLabel}
                </button>
            )}
        </div>
    );
}

export default DashboardSummaryCard;

import React, { useState, useEffect, useRef } from 'react';
import { Document, Page, pdfjs } from 'react-pdf';
import { useTranslation } from "react-i18next";
import { FiX } from "react-icons/fi";

pdfjs.GlobalWorkerOptions.workerSrc = `//unpkg.com/pdfjs-dist@${pdfjs.version}/build/pdf.worker.min.mjs`;

export const PDFContent = ({ cvUrlAAffiche, enablePageScroll = false }) => {
    const { t } = useTranslation();
    const [numPages, setNumPages] = useState(null);
    const [pageNumber, setPageNumber] = useState(1);

    const containerRef = useRef(null);
    const [containerWidth, setContainerWidth] = useState(null);

    useEffect(() => {
        const updateWidth = () => {
            if (containerRef.current) {
                setContainerWidth(Math.max(containerRef.current.clientWidth - 32, 1));
            }
        };

        updateWidth();
        if (typeof ResizeObserver !== "undefined" && containerRef.current) {
            const observer = new ResizeObserver(updateWidth);
            observer.observe(containerRef.current);
            return () => observer.disconnect();
        }

        window.addEventListener("resize", updateWidth);
        return () => window.removeEventListener("resize", updateWidth);
    }, []);

    const onDocumentLoadSuccess = ({ numPages }) => {
        setNumPages(numPages);
    };

    if (!cvUrlAAffiche) {
        return (
            <div className="p-4 text-center">
                <p className="text-gray-500 text-sm">{t("pdfVisio.noFileDetected")}</p>
            </div>
        );
    }

    return (
        <div ref={containerRef} className="app-pdf-content flex flex-col items-center border p-4 rounded-xl shadow-xs bg-base-100 w-full overflow-hidden">
            <div className={`w-full flex justify-center max-w-full ${enablePageScroll ? 'overflow-hidden' : 'overflow-auto max-h-[70vh]'}`}>
                <Document file={cvUrlAAffiche} onLoadSuccess={onDocumentLoadSuccess}>
                    <Page
                        pageNumber={pageNumber}
                        renderTextLayer={false}
                        renderAnnotationLayer={false}
                        width={containerWidth ?? 800}
                    />
                </Document>
            </div>
            {numPages && (
                <div className="flex items-center gap-4 mt-4 shrink-0">
                    <button
                        type="button"
                        className="btn btn-sm"
                        disabled={pageNumber <= 1}
                        onClick={() => setPageNumber((prev) => prev - 1)}
                    >
                        {t("button.previous", "Précédent")}
                    </button>
                    <span className="text-sm">{pageNumber}/{numPages}</span>
                    <button
                        type="button"
                        className="btn btn-sm"
                        disabled={pageNumber >= numPages}
                        onClick={() => setPageNumber((prev) => prev + 1)}
                    >
                        {t("button.next", "Suivant")}
                    </button>
                </div>
            )}
        </div>
    );
};

export const PDFVisioneuse = ({ cvUrlAAffiche, onClose }) => {
    const { t } = useTranslation();
    return (
        <div className="app-pdf-viewer modal-box w-11/12 max-w-6xl max-h-[90vh] flex flex-col bg-[radial-gradient(circle_at_top_left,#000CCB33,#00CCCFFF,#000CCB33)]">
            <button
                className="close-button absolute right-2 top-2 z-10"
                type="button"
                onClick={onClose}
                aria-label={t("drawer.close")}
            >
                <FiX className="size-5" aria-hidden="true" />
            </button>

            <PDFContent cvUrlAAffiche={cvUrlAAffiche} />
        </div>
    );
};
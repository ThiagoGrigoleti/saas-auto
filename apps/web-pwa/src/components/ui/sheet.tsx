"use client";

import * as React from "react";
import { X } from "lucide-react";
import { cn } from "@/lib/cn";

interface SheetProps {
    open: boolean;
    onClose: () => void;
    children: React.ReactNode;
    className?: string;
    title?: string;
}

function Sheet({ open, onClose, children, className, title }: SheetProps) {
    React.useEffect(() => {
        if (!open) return;

        const handleEscape = (e: KeyboardEvent) => {
            if (e.key === "Escape") onClose();
        };

        document.addEventListener("keydown", handleEscape);
        document.body.style.overflow = "hidden";

        return () => {
            document.removeEventListener("keydown", handleEscape);
            document.body.style.overflow = "";
        };
    }, [open, onClose]);

    if (!open) return null;

    return (
        <div className="fixed inset-0 z-50">
            <div
                className="fixed inset-0 bg-foreground/20 backdrop-blur-sm"
                onClick={onClose}
            />
            <div
                className={cn(
                    "fixed right-0 top-0 z-50 flex h-full w-full max-w-sm flex-col border-l border-border bg-card shadow-lg",
                    "animate-in slide-in-from-right duration-200",
                    className
                )}
            >
                <div className="flex items-center justify-between border-b border-border px-6 py-4">
                    {title && (
                        <h2 className="text-base font-semibold text-foreground">{title}</h2>
                    )}
                    <button
                        onClick={onClose}
                        className="ml-auto flex h-12 w-12 items-center justify-center rounded-lg text-muted hover:bg-background hover:text-foreground transition-colors"
                    >
                        <X size={18} />
                    </button>
                </div>
                <div className="flex-1 overflow-y-auto px-6 py-4">{children}</div>
            </div>
        </div>
    );
}

export { Sheet };

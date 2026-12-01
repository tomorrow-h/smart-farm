import { useEffect, useRef, type ReactNode, type RefObject } from "react";

type Props = {
	children: ReactNode;
	className: string;
	busy?: boolean;
	initialFocusRef?: RefObject<HTMLElement | null>;
	onClose: () => void;
};

export function DialogOverlay({
	children,
	className,
	busy = false,
	initialFocusRef,
	onClose,
}: Props) {
	const backdropRef = useRef<HTMLDivElement>(null);

	useEffect(() => {
		const previousFocus = document.activeElement;
		const firstControl = backdropRef.current?.querySelector<HTMLElement>(
			"input:not(:disabled), select:not(:disabled), textarea:not(:disabled), button:not(:disabled)"
		);

		(initialFocusRef?.current ?? firstControl)?.focus();

		return () => {
			if (previousFocus instanceof HTMLElement && previousFocus.isConnected) {
				previousFocus.focus();
			}
		};
	}, [initialFocusRef]);

	useEffect(() => {
		function handleEscape(event: KeyboardEvent) {
			if (event.key === "Escape" && !busy) {
				onClose();
			}
		}

		document.addEventListener("keydown", handleEscape);
		return () => document.removeEventListener("keydown", handleEscape);
	}, [busy, onClose]);

	return (
		<div
			ref={backdropRef}
			className={className}
			role="presentation"
			onMouseDown={(event) => {
				if (event.target === event.currentTarget && !busy) {
					onClose();
				}
			}}
		>
			{children}
		</div>
	);
}

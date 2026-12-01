import { useId, type ReactNode, type RefObject } from "react";
import { DialogOverlay } from "./dialog-overlay";
import "./dialog.css";

type Props = {
	title: string;
	description?: ReactNode;
	children: ReactNode;
	busy?: boolean;
	wide?: boolean;
	role?: "dialog" | "alertdialog";
	showCloseButton?: boolean;
	initialFocusRef?: RefObject<HTMLElement | null>;
	onClose: () => void;
};

export function Dialog({
	title,
	description,
	children,
	busy = false,
	wide = false,
	role = "dialog",
	showCloseButton = false,
	initialFocusRef,
	onClose,
}: Props) {
	const titleId = useId();
	const descriptionId = useId();

	return (
		<DialogOverlay
			className="c-dialog__backdrop"
			busy={busy}
			initialFocusRef={initialFocusRef}
			onClose={onClose}
		>
			<section
				className={`c-dialog${wide ? " c-dialog--wide" : ""}`}
				role={role}
				aria-modal="true"
				aria-labelledby={titleId}
				aria-describedby={description ? descriptionId : undefined}
			>
				<header className="c-dialog__header">
					<h2 id={titleId}>{title}</h2>
					{showCloseButton && (
						<button
							type="button"
							className="c-dialog__close"
							aria-label="Đóng"
							disabled={busy}
							onClick={onClose}
						>
							×
						</button>
					)}
				</header>
				{description && (
					<p id={descriptionId} className="c-dialog__description">
						{description}
					</p>
				)}
				{children}
			</section>
		</DialogOverlay>
	);
}

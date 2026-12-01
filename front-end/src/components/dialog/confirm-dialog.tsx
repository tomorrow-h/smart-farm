import { useRef, type ReactNode } from "react";
import { Dialog } from "./dialog";

type Props = {
	title: string;
	description: ReactNode;
	confirmLabel: string;
	busyLabel?: string;
	cancelLabel?: string;
	busy?: boolean;
	confirmDisabled?: boolean;
	showConfirm?: boolean;
	tone?: "danger" | "success" | "primary";
	onCancel: () => void;
	onConfirm: () => void;
};

export function ConfirmDialog({
	title,
	description,
	confirmLabel,
	busyLabel,
	cancelLabel = "Hủy",
	busy = false,
	confirmDisabled = false,
	showConfirm = true,
	tone = "primary",
	onCancel,
	onConfirm,
}: Props) {
	const cancelRef = useRef<HTMLButtonElement>(null);

	return (
		<Dialog
			title={title}
			description={description}
			role="alertdialog"
			busy={busy}
			initialFocusRef={cancelRef}
			onClose={onCancel}
		>
			<div className="c-dialog__actions">
				<button
					ref={cancelRef}
					type="button"
					className="c-dialog__button c-dialog__button--neutral"
					disabled={busy}
					onClick={onCancel}
				>
					{cancelLabel}
				</button>
				{showConfirm && (
					<button
						type="button"
						className={`c-dialog__button c-dialog__button--${tone}`}
						disabled={busy || confirmDisabled}
						onClick={onConfirm}
					>
						{busy ? (busyLabel ?? confirmLabel) : confirmLabel}
					</button>
				)}
			</div>
		</Dialog>
	);
}

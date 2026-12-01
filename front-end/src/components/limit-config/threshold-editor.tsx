import { useEffect, useState, type FormEvent } from "react";
import {
	services,
	type Threshold,
} from "@/api/client";
import { useNotice } from "@/hook/use-notice";

export const thresholdParameters: {
	key: Threshold["parameter"];
	label: string;
	unit: string;
}[] = [
	{ key: "TEMPERATURE", label: "Nhiệt độ", unit: "°C" },
	{ key: "HUMIDITY", label: "Độ ẩm không khí", unit: "%" },
	{ key: "SOIL_MOISTURE", label: "Độ ẩm đất", unit: "%" },
	{ key: "LIGHT", label: "Ánh sáng", unit: "lux" },
];

type Props = {
	threshold: Threshold;
	deviceName: string;
	readOnly?: boolean;
	onSaved: () => Promise<void>;
};

export function ThresholdEditor({
	threshold,
	deviceName,
	readOnly = false,
	onSaved,
}: Props) {
	async function save(action: () => Promise<unknown>) {
		if (readOnly) return;
		setBusy(true);
		try {
			await action();
			await onSaved();
			notice.success("Đã lưu thay đổi.");
		} catch (error) {
			notice.error(`Không thể lưu: ${String(error)}`);
		} finally {
			setBusy(false);
		}
	}

	function saveRange(event: FormEvent<HTMLFormElement>) {
		event.preventDefault();
		if (readOnly) return;
		const lower = Number(min);
		const upper = Number(max);

		if (!min.trim() || !max.trim() || !Number.isFinite(lower) ||
			!Number.isFinite(upper) || lower >= upper) {
			notice.error("Giá trị tối thiểu phải nhỏ hơn tối đa.");
			return;
		}
		void save(() => services.thresholds.update(threshold.id, lower, upper));
	}

	const notice = useNotice();
	const [min, setMin] = useState(String(threshold.minValue));
	const [max, setMax] = useState(String(threshold.maxValue));
	const [busy, setBusy] = useState(false);
	const info = thresholdParameters.find(parameter => parameter.key === threshold.parameter);

	useEffect(() => {
		setMin(String(threshold.minValue));
		setMax(String(threshold.maxValue));
	}, [threshold.id, threshold.minValue, threshold.maxValue]);

	return (
		<article className="limit-config__rule">
			<div className="limit-config__rule-heading">
				<div>
					<strong>{deviceName}</strong>
					<span className="limit-config__secondary">{info?.label ?? threshold.parameter}</span>
				</div>
				<label className="limit-config__switch-label">
					<input
						type="checkbox"
						checked={Boolean(threshold.active)}
						disabled={busy || readOnly}
						onChange={event => void save(() =>
							services.thresholds.status(threshold.id, event.target.checked))}
					/>
					{threshold.active ? "Đang áp dụng" : "Tạm dừng"}
				</label>
			</div>
			<form className="limit-config__range" onSubmit={saveRange}>
				<label>
					Tối thiểu ({info?.unit})
					<input
						type="number"
						step="any"
						required
						value={min}
						disabled={readOnly}
						onChange={event => setMin(event.target.value)}
					/>
				</label>
				<label>
					Tối đa ({info?.unit})
					<input
						type="number"
						step="any"
						required
						value={max}
						disabled={readOnly}
						onChange={event => setMax(event.target.value)}
					/>
				</label>
				{!readOnly && <button type="submit" disabled={busy}>Lưu ngưỡng</button>}
			</form>
		</article>
	);
}

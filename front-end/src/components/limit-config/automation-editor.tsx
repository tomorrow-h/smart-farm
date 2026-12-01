import { useEffect, useState, type FormEvent } from "react";
import {
	services,
	type AutomationRule,
	type AutomationRuleInput,
	type Device,
	type Threshold,
} from "@/api/client";
import { useNotice } from "@/hook/use-notice";
import { ConfirmDialog } from "@/components/dialog/confirm-dialog";

type Props = {
	value?: AutomationRule;
	readOnly?: boolean;
	thresholds: Threshold[];
	automations: AutomationRule[];
	actuators: Device[];
	devicesById: Map<string, Device>;
	onSaved: () => Promise<void>;
};

export function AutomationEditor({
	value,
	readOnly = false,
	thresholds,
	automations,
	actuators,
	devicesById,
	onSaved,
}: Props) {
	function canPair(threshold: Threshold, actuator: Device) {
		const sensor = devicesById.get(threshold.deviceId);
		if (sensor?.gardenId && actuator.gardenId && sensor.gardenId !== actuator.gardenId) {
			return false;
		}

		return !automations.some(rule =>
			rule.id !== value?.id &&
			rule.actuatorDeviceId === actuator.id &&
			thresholds.some(item =>
				item.id === rule.thresholdId && item.deviceId === threshold.deviceId));
	}

	async function saveAutomation(event: FormEvent<HTMLFormElement>) {
		event.preventDefault();
		if (readOnly) return;
		if (!selectedActuator || !selectedThresholdId) {
			notice.error("Chọn cặp cảm biến và thiết bị điều khiển chưa được sử dụng.");
			return;
		}

		const body: AutomationRuleInput = {
			thresholdId: selectedThresholdId,
			actuatorDeviceId: selectedActuator.id,
			aboveMaxOn,
			belowMinOn,
			enabled: value ? enabled : true,
			...(value?.recoveryValue != null ? { recoveryValue: value.recoveryValue } : {}),
			...(value?.recoveryCondition ? { recoveryCondition: value.recoveryCondition } : {}),
		};

		setBusy(true);
		try {
			if (value) {
				await services.automationRules.update(value.id, body);
			} else {
				await services.automationRules.create(body);
			}
			await onSaved();
			if (!value) {
				setActuatorId("");
				setThresholdId("");
			}
			notice.success("Đã lưu tự động hóa.");
		} catch (error) {
			notice.error(`Không thể lưu tự động hóa: ${String(error)}`);
		} finally {
			setBusy(false);
		}
	}

	async function deleteAutomation() {
		if (!value || readOnly) return;

		setBusy(true);
		try {
			await services.automationRules.remove(value.id);
			setConfirmDelete(false);
			await onSaved();
			notice.success("Đã xóa tự động hóa.");
		} catch (error) {
			notice.error(`Không thể xóa tự động hóa: ${String(error)}`);
		} finally {
			setBusy(false);
		}
	}

	const notice = useNotice();
	const [actuatorId, setActuatorId] = useState(value?.actuatorDeviceId ?? "");
	const [thresholdId, setThresholdId] = useState(value?.thresholdId ?? "");
	const [enabled, setEnabled] = useState(value?.enabled ?? true);
	const [aboveMaxOn, setAboveMaxOn] = useState(value?.aboveMaxOn ?? false);
	const [belowMinOn, setBelowMinOn] = useState(value?.belowMinOn ?? true);
	const [busy, setBusy] = useState(false);
	const [confirmDelete, setConfirmDelete] = useState(false);

	const availableActuators = actuators.filter(actuator =>
		thresholds.some(threshold => canPair(threshold, actuator)));
	const selectedActuator = availableActuators.find(actuator => actuator.id === actuatorId);
	const availableThresholds = selectedActuator
		? thresholds.filter(threshold => canPair(threshold, selectedActuator))
		: [];
	const selectedThresholdId = availableThresholds.some(threshold => threshold.id === thresholdId)
		? thresholdId
		: "";

	useEffect(() => {
		setActuatorId(value?.actuatorDeviceId ?? "");
		setThresholdId(value?.thresholdId ?? "");
		setEnabled(value?.enabled ?? true);
		setAboveMaxOn(value?.aboveMaxOn ?? false);
		setBelowMinOn(value?.belowMinOn ?? true);
		setConfirmDelete(false);
	}, [value?.id, value?.actuatorDeviceId, value?.thresholdId, value?.enabled, value?.aboveMaxOn, value?.belowMinOn]);

	return (
		<form className="limit-config__automation" onSubmit={saveAutomation}>
			{value && (
				<strong className="limit-config__automation-heading">{readOnly ? "Tự động hóa" : "Chỉnh sửa tự động hóa"}</strong>
			)}
			<label>
				Thiết bị điều khiển
				<select
					value={selectedActuator?.id ?? ""}
					disabled={busy || readOnly}
					required
					onChange={event => {
						setActuatorId(event.target.value);
						setThresholdId("");
					}}
				>
					<option value="">Chọn thiết bị điều khiển</option>
					{availableActuators.map(device => (
						<option key={device.id} value={device.id}>
							{device.name}
						</option>
					))}
				</select>
			</label>
			<label>
				Ngưỡng cảm biến
				<select
					value={selectedThresholdId}
					disabled={busy || readOnly || !selectedActuator}
					required
					onChange={event => setThresholdId(event.target.value)}
				>
					<option value="">Chọn ngưỡng cảm biến</option>
					{availableThresholds.map(threshold => {
						const sensorName = devicesById.get(threshold.deviceId)?.name ?? threshold.deviceId;

						return (
							<option key={threshold.id} value={threshold.id}>
								{sensorName} · {threshold.parameter.replaceAll("_", " ")} ({threshold.minValue}–{threshold.maxValue})
							</option>
						);
					})}
				</select>
			</label>
			<label>
				Khi vượt ngưỡng tối đa
				<select
					value={String(aboveMaxOn)}
					disabled={busy || readOnly}
					onChange={event => setAboveMaxOn(event.target.value === "true")}
				>
					<option value="false">Gửi lệnh TẮT</option>
					<option value="true">Gửi lệnh BẬT</option>
				</select>
			</label>
			<label>
				Khi dưới ngưỡng tối thiểu
				<select
					value={String(belowMinOn)}
					disabled={busy || readOnly}
					onChange={event => setBelowMinOn(event.target.value === "true")}
				>
					<option value="false">Gửi lệnh TẮT</option>
					<option value="true">Gửi lệnh BẬT</option>
				</select>
			</label>
			{!readOnly && (
				<div className="limit-config__automation-footer">
					{value && (
						<label className="limit-config__check">
							<input
								type="checkbox"
								checked={enabled}
								disabled={busy}
								onChange={event => setEnabled(event.target.checked)}
							/>
							Đang bật
						</label>
					)}
					<button type="submit" disabled={busy || !selectedActuator || !selectedThresholdId}>
						{busy ? "Đang lưu…" : value ? "Lưu thay đổi" : "Thêm quy tắc"}
					</button>
					{value && (
						<button
							type="button"
							className="limit-config__delete-button"
							disabled={busy}
							onClick={() => setConfirmDelete(true)}
						>
							Xóa
						</button>
					)}
				</div>
			)}
			{confirmDelete && value && !readOnly && (
				<ConfirmDialog
					title="Xóa tự động hóa?"
					description="Quy tắc này sẽ bị xóa."
					confirmLabel="Xóa"
					busyLabel="Đang xóa..."
					busy={busy}
					tone="danger"
					onCancel={() => setConfirmDelete(false)}
					onConfirm={() => void deleteAutomation()}
				/>
			)}
		</form>
	);
}

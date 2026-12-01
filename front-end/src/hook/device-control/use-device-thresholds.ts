import { useEffect, useState, type FormEvent } from "react";
import { services, type Threshold } from "@/api/client";
import { useNotice } from "@/hook/use-notice";

export function useDeviceThresholds(deviceId: string | undefined, parameter: string) {
	async function saveThreshold(event: FormEvent<HTMLFormElement>) {
		event.preventDefault();
		if (!selectedThreshold) return;

		const maxValue = Number(setpointInput);
		if (!setpointInput.trim() || !Number.isFinite(maxValue) || maxValue < selectedThreshold.minValue) {
			notice.error("Ngưỡng tối đa không hợp lệ.");
			return;
		}

		try {
			const updated = await services.thresholds.update(
				selectedThreshold.id,
				selectedThreshold.minValue,
				maxValue,
			);
			setThresholds(previous => previous.map(item =>
				item.id === selectedThreshold.id ? { ...item, ...updated, maxValue } : item));
		} catch (error) {
			notice.error(String(error));
		}
	}

	const notice = useNotice();
	const [thresholds, setThresholds] = useState<Threshold[]>([]);
	const [loadedDeviceId, setLoadedDeviceId] = useState<string | null>(null);
	const [setpointInput, setSetpointInput] = useState("");

	const current = loadedDeviceId === deviceId ? thresholds : [];
	const selectedThreshold = parameter
		? current.find(item => item.active && item.parameter.toUpperCase() === parameter)
			?? current.find(item => item.parameter.toUpperCase() === parameter)
		: current.find(item => item.active) ?? current[0];

	useEffect(() => {
		if (!deviceId) return;
		let active = true;
		setThresholds([]);
		setLoadedDeviceId(null);
		setSetpointInput("");

		services.thresholds.list(deviceId)
			.then(items => {
				if (!active) return;
				setThresholds(items.filter(item => item.deviceId === deviceId));
				setLoadedDeviceId(deviceId);
			})
			.catch(error => {
				if (active) notice.error(`Không tải được ngưỡng: ${String(error)}`);
			});

		return () => { active = false; };
	}, [deviceId, notice]);

	useEffect(() => {
		setSetpointInput(selectedThreshold ? String(selectedThreshold.maxValue) : "");
	}, [deviceId, selectedThreshold?.id, selectedThreshold?.maxValue]);

	return { selectedThreshold, setpointInput, setSetpointInput, saveThreshold };
}

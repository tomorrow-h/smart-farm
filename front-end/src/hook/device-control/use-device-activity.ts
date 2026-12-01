import { useEffect, useState, type Dispatch, type RefObject, type SetStateAction } from "react";
import { asList, services, type ActivityLog } from "@/api/client";
import type { DeviceRecord } from "@/components/device-control/types";

export function useDeviceActivity(
	deviceId: string | undefined,
	refreshKey: number,
	locallyCommandedIds: RefObject<Set<string>>,
	setRequestedPower: Dispatch<SetStateAction<Record<string, boolean>>>,
) {
	const [history, setHistory] = useState<DeviceRecord[]>([]);
	const [historyError, setHistoryError] = useState("");

	useEffect(() => {
		if (!deviceId) return;
		const id = deviceId;
		let active = true;
		setHistory([]);
		setHistoryError("");

		async function refreshRecords() {
			const [readingsResult, logsResult] = await Promise.allSettled([
				services.readings.search(0, 50, id),
				services.history.search(0, 50, id),
			]);
			if (!active) return;

			const entries: DeviceRecord[] = [];
			const errors: string[] = [];
			if (readingsResult.status === "fulfilled") {
				for (const reading of asList(readingsResult.value)) {
					if (reading.deviceId !== id) continue;
					entries.push({
						id: `sensor-${reading.id}`,
						time: reading.recordedAt,
						actor: "Device (MQTT)",
						action: "Sensor reading",
						value: `${reading.parameter.replaceAll("_", " ")}: ${reading.value} ${reading.unit ?? ""}`.trim(),
						status: "Recorded",
					});
				}
			} else {
				errors.push(`Sensor history: ${String(readingsResult.reason)}`);
			}

			if (logsResult.status === "fulfilled") {
				const logs = asList(logsResult.value);
				for (const log of logs) {
					if ((log.deviceId ?? log.device?.id) !== id) continue;
					entries.push({
						id: `activity-${log.id}`,
						time: log.createdAt ?? log.timestamp ?? "",
						actor: log.user?.fullName ?? log.user?.username ?? "Unknown user",
						action: log.action ?? log.activityType ?? "User action",
						value: log.description ?? "—",
						status: "Recorded",
					});
				}

				const lastCommand = [...logs]
					.filter((log: ActivityLog) =>
						(log.deviceId ?? log.device?.id) === id &&
						log.activityType === "DEVICE_CONTROL" &&
						(log.action === "POWER_ON" || log.action === "POWER_OFF"))
					.sort((a, b) =>
						(b.createdAt ?? b.timestamp ?? "").localeCompare(a.createdAt ?? a.timestamp ?? ""))[0];
				// A delayed history refresh must not undo a newer local command.
				if (lastCommand && !locallyCommandedIds.current.has(id)) {
					setRequestedPower(previous => ({ ...previous, [id]: lastCommand.action === "POWER_ON" }));
				}
			} else {
				errors.push(`User actions: ${String(logsResult.reason)}`);
			}

			entries.sort((a, b) => b.time.localeCompare(a.time) || a.id.localeCompare(b.id));
			setHistory(entries);
			setHistoryError(errors.join(" · "));
		}

		void refreshRecords();
		const timer = window.setInterval(() => void refreshRecords(), 15000);
		return () => {
			active = false;
			window.clearInterval(timer);
		};
	}, [deviceId, refreshKey, locallyCommandedIds, setRequestedPower]);

	return { history, historyError };
}

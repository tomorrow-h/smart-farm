import { useRef, useState } from "react";
import { ApiError, services } from "@/api/client";
import { useNotice } from "@/hook/use-notice";
import { useDeviceActivity } from "./use-device-activity";

function powerErrorMessage(error: unknown): string {
	if (error instanceof ApiError) {
		switch (error.statusCode) {
			case 401:
				return "Authentication failed (401). Please sign in again.";
			case 403:
				return "Forbidden (403). Device power requires an ADMIN or IOT account.";
			case 409:
				return "Power feed missing or ambiguous. Register exactly one OUTPUT feed for this device.";
			case 502:
				return "Adafruit MQTT is unavailable. Check that the backend subscriber is connected.";
		}
	}
	return `Power command failed: ${String(error)}`;
}

export function useDevicePower(deviceId: string | undefined, canControlPower: boolean) {
	async function toggleDevicePower() {
		if (!deviceId || !canControlPower || powerBusy) return;
		const next = !isDeviceOn;
		setPowerBusy(true);
		setPendingPower({ deviceId, on: next });
		try {
			const result = await services.devices.power(deviceId, next);
			if (result?.command !== (next ? "ON" : "OFF")) {
				throw new Error("Server did not confirm the requested MQTT command");
			}
			locallyCommandedIds.current.add(deviceId);
			setRequestedPower(prev => ({ ...prev, [deviceId]: next }));
			notice.success(`Đã gửi lệnh ${next ? "ON" : "OFF"}. Chưa xác nhận trạng thái thiết bị.`);
			if (result.auditRecorded === false) {
				notice.error("Không lưu được lịch sử điều khiển.");
			}
			setRecordsRefresh(current => current + 1);
		} catch (error) {
			notice.error(powerErrorMessage(error));
		} finally {
			setPendingPower(null);
			setPowerBusy(false);
		}
	}
	function forgetDevice(id: string) {
		setRequestedPower(previous => {
			const next = { ...previous };
			delete next[id];
			return next;
		});
		locallyCommandedIds.current.delete(id);
	}

	const notice = useNotice();
	const [requestedPower, setRequestedPower] = useState<Record<string, boolean>>({});
	const locallyCommandedIds = useRef(new Set<string>());
	const [powerBusy, setPowerBusy] = useState(false);
	const [recordsRefresh, setRecordsRefresh] = useState(0);
	const [pendingPower, setPendingPower] = useState<{ deviceId: string; on: boolean; } | null>(null);
	const { history, historyError } = useDeviceActivity(
		deviceId,
		recordsRefresh,
		locallyCommandedIds,
		setRequestedPower,
	);
	const isDeviceOn = deviceId
		? pendingPower?.deviceId === deviceId
			? pendingPower.on
			: requestedPower[deviceId] ?? false
		: false;

	return {
		isDeviceOn,
		powerBusy,
		requestedPower,
		history,
		historyError,
		toggleDevicePower,
		forgetDevice,
	};
}

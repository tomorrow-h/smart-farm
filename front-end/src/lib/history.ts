import { asList, services, type ActivityLog, type SensorReading } from "@/api/client";

export type HistoryActivity = {
	id: string;
	time: string;
	device: string;
	deviceId: string;
	actor: string;
	activity: "Power" | "Setpoint" | "Sensor" | "Alert";
	content: string;
	status: "Recorded";
};

function mapActivity(log: ActivityLog, names: Map<string, string>): HistoryActivity {
	const type = log.activityType ?? "";
	const deviceId = log.device?.id ?? log.deviceId ?? "";
	let activity: HistoryActivity["activity"] = "Setpoint";
	if (type === "ALERT_CREATED" || type === "THRESHOLD_EXCEEDED") {
		activity = "Alert";
	} else if (type === "DATA_RECEIVED") {
		activity = "Sensor";
	} else if (type === "DEVICE_CONTROL") {
		activity = "Power";
	}

	return {
		id: `activity-${log.id}`,
		time: log.createdAt ?? log.timestamp ?? "",
		device: log.device?.name ?? names.get(deviceId) ?? log.device?.code ?? log.deviceCode ?? deviceId ?? "—",
		deviceId,
		actor: log.user?.fullName ?? log.user?.username ?? "Unknown user",
		activity,
		content: log.description ?? log.action ?? type,
		status: "Recorded",
	};
}

function mapReading(reading: SensorReading, names: Map<string, string>): HistoryActivity {
	return {
		id: `reading-${reading.id}`,
		time: reading.recordedAt,
		device: reading.deviceName ?? names.get(reading.deviceId) ?? reading.deviceId,
		deviceId: reading.deviceId,
		actor: "Device (MQTT)",
		activity: "Sensor",
		content: `${reading.parameter.replaceAll("_", " ")}: ${reading.value} ${reading.unit ?? ""}`.trim(),
		status: "Recorded",
	};
}

export async function fetchHistory(): Promise<HistoryActivity[]> {
	const [readings, actions, devices] = await Promise.all([
		services.readings.search(0, 100),
		services.history.search(0, 100),
		services.devices.list(),
	]);
	const names = new Map(asList(devices).map(device => [device.id, device.name]));
	const activities = [
		...asList(readings).map(reading => mapReading(reading, names)),
		...asList(actions).map(log => mapActivity(log, names)),
	];

	activities.sort((a, b) => b.time.localeCompare(a.time) || a.id.localeCompare(b.id));
	return activities;
}

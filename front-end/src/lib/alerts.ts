import type { Alert } from "../api/types";

export const alertStatusLabels: Record<string, string> = {
	ACTIVE: "Đang cảnh báo", ACKNOWLEDGED: "Đã tiếp nhận", RESOLVED: "Đã xử lý",
};
export const parameterLabels: Record<string, string> = {
	TEMPERATURE: "Nhiệt độ", HUMIDITY: "Độ ẩm không khí", SOIL_MOISTURE: "Độ ẩm đất", LIGHT: "Ánh sáng",
};
export function alertUnit(parameter?: string) {
	return parameter === "TEMPERATURE" ? "°C" : parameter === "LIGHT" ? "lux" : parameter === "HUMIDITY" || parameter === "SOIL_MOISTURE" ? "%" : "";
}
export function alertTitle(alert: Alert) {
	const parameter = parameterLabels[alert.parameter ?? ""] ?? "Chỉ số cảm biến";
	return alert.alertType === "BELOW_MIN" ? `${parameter} dưới ngưỡng tối thiểu`
		: alert.alertType === "ABOVE_MAX" ? `${parameter} vượt ngưỡng tối đa` : alert.message || "Cảnh báo thiết bị";
}
export function alertTime(value?: string) {
	if (!value) return "Chưa ghi nhận";
	// Backend LocalDateTime values use Vietnam time, independently of browser timezone.
	const normalized = value.replace(" ", "T");
	const date = new Date(/(?:Z|[+-]\d{2}:?\d{2})$/.test(normalized) ? normalized : `${normalized}+07:00`);
	return Number.isNaN(date.getTime()) ? value : date.toLocaleString("vi-VN", { timeZone: "Asia/Ho_Chi_Minh" });
}

export function findNewAlerts(batch: Alert[], known: ReadonlySet<string>) {
	return [...new Map(batch.filter(alert => !known.has(alert.id)).map(alert => [alert.id, alert])).values()];
}

export function groupAlertFeed(alerts: Alert[]) {
	const grouped = new Map<string, Alert[]>();
	for (const alert of alerts) {
		const group = grouped.get(alert.deviceId) ?? [];
		group.push(alert); grouped.set(alert.deviceId, group);
	}
	return [...grouped].map(([deviceId, items]) => ({ deviceId, latest: items[0], items }));
}

export function alertInstant(value: string) {
	const normalized = value.replace(" ", "T");
	return new Date(/(?:Z|[+-]\d{2}:?\d{2})$/.test(normalized) ? normalized : `${normalized}+07:00`).getTime();
}

export function reducePlotSamples<T extends { x: number; y: number }>(points: T[], limit = 600): T[] {
	if (points.length <= limit) return points;
	const buckets = Math.max(1, Math.floor((Math.max(4, limit) - 2) / 2));
	const size = Math.ceil((points.length - 2) / buckets);
	const kept = [points[0]];
	for (let start = 1; start < points.length - 1; start += size) {
		let min = start, max = start;
		for (let index = start; index < Math.min(start + size, points.length - 1); index++) {
			if (points[index].y < points[min].y) min = index;
			if (points[index].y > points[max].y) max = index;
		}
		for (const index of [...new Set([min, max])].sort((a, b) => a - b)) kept.push(points[index]);
	}
	return [...kept, points[points.length - 1]];
}

export function vietnamDateTime(timestamp: number) {
	return new Date(timestamp + 7 * 3600000).toISOString().slice(0, 19);
}

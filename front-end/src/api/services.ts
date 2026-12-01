import { api, request } from "./http";
import { session, type AuthTokens } from "./session";
import type {
	DeviceAlertGroup,
	DeviceSchedule,
	DeviceScheduleInput,
	ActivityLog,
	Alert,
	Device,
	DeviceFeed,
	Garden,
	Page,
	AutomationRule,
	AutomationRuleInput,
	SensorReading,
	Threshold,
	User,
} from "./types";

function qs(values: Record<string, string | number | undefined>): string {
	const params = new URLSearchParams();
	Object.entries(values).forEach(([key, value]) => {
		if (value !== undefined && value !== "") params.set(key, String(value));
	});
	return params.toString();
}

export const services = {
	deviceSchedules: {
		list: (deviceId?: string) => api.get<DeviceSchedule[]>(`/api/device-schedules${deviceId ? `?${qs({ deviceId })}` : ""}`),
		create: (body: DeviceScheduleInput) => api.post<DeviceSchedule>("/api/device-schedules", body),
		update: (id: string, body: DeviceScheduleInput) => api.put<DeviceSchedule>(`/api/device-schedules/${encodeURIComponent(id)}`, body),
		status: (id: string, enabled: boolean) => api.patch<DeviceSchedule>(`/api/device-schedules/${encodeURIComponent(id)}/status`, { enabled }),
		remove: (id: string) => api.delete<void>(`/api/device-schedules/${encodeURIComponent(id)}`),
	},
	auth: {
		register: (body: { username: string; password: string; fullName: string; email: string; phone?: string }) =>
			api.post<void>("/api/auth/register", body),
		login: (username: string, password: string) =>
			api.post<AuthTokens>("/api/auth/login", { username, password }),
		logout: async () => {
			const refresh = session.refreshToken;
			try {
				if (refresh) {
					await request<unknown>("/api/auth/logout", {
						method: "POST",
						headers: { "Refresh-Token": refresh },
					}, false);
				}
			} finally {
				session.clear();
			}
		},
	},
	users: {
		list: (page = 0, pageSize = 100) =>
			api.get<User[] | Page<User>>(`/api/api/users?${qs({ page, pageSize })}`),
		create: (body: { username: string; password: string; email: string; fullName: string; phone?: string; role: string }) =>
			api.post<User>("/api/api/users", body),
		update: (id: string, body: { fullName: string; email: string; phone?: string }) =>
			api.put<User>(`/api/api/users/${encodeURIComponent(id)}`, body),
		status: (id: string, active: boolean) =>
			api.patch<User>(`/api/api/users/${encodeURIComponent(id)}/status`, { active }),
		role: (id: string, role: string) =>
			api.patch<User>(`/api/api/users/${encodeURIComponent(id)}/role`, { role }),
	},
	devices: {
		listAll: async (): Promise<Device[]> => {
			const devices: Device[] = [];
			for (let page = 0; ; page++) {
				const result = await services.devices.list(page, 100);
				const batch = Array.isArray(result) ? result : result.content ?? result.items ?? result.data ?? [];
				devices.push(...batch);
				if (Array.isArray(result) || batch.length === 0 ||
					(result.totalElements !== undefined ? devices.length >= result.totalElements : batch.length < 100)) return devices;
			}
		},
		list: (page = 0, size = 100) =>
			api.get<Device[] | Page<Device>>(`/api/devices?${qs({ page, size })}`),
		create: (body: {
			name: string;
			deviceCode: string;
			deviceType: "SENSOR" | "ACTUATOR";
			gardenId: string;
			description?: string;
		}) => api.post<Device>("/api/devices", body),
		findByCode: (code: string) =>
			api.get<Device[] | Page<Device>>(`/api/devices?${qs({ keyword: code, page: 0, size: 100 })}`),
		remove: (id: string) => api.delete<void>(`/api/devices/${encodeURIComponent(id)}`),
		feedAdd: (id: string, body: {
			groupKey: string;
			feedKey: string;
			direction: "INPUT" | "OUTPUT";
			parameter?: string;
			commandType?: string;
		}) => api.post<DeviceFeed>(`/api/devices/${encodeURIComponent(id)}/feeds`, body),
		feedRemove: (deviceId: string, feedId: string) =>
			api.delete<void>(`/api/devices/${encodeURIComponent(deviceId)}/feeds/${encodeURIComponent(feedId)}`),
		update: (id: string, body: { name: string }) =>
			api.put<Device>(`/api/devices/${encodeURIComponent(id)}`, body),
		assignGarden: (id: string, gardenId: string) =>
			api.patch<Device>(`/api/devices/${encodeURIComponent(id)}/garden`, { gardenId }),
		status: (id: string, status: Device["status"]) =>
			api.patch<Device>(`/api/devices/${encodeURIComponent(id)}/status`, { status }),
		feeds: (id: string) =>
			api.get<DeviceFeed[]>(`/api/devices/${encodeURIComponent(id)}/feeds`),
		power: (id: string, on: boolean) =>
			api.post<{ feedKey: string; command: "ON" | "OFF"; auditRecorded?: boolean }>(
				`/api/devices/${encodeURIComponent(id)}/power`, { on }),
	},
	gardens: {
		list: () => api.get<Garden[] | Page<Garden>>("/api/api/gardens"),
		create: (body: { name: string; code: string }) =>
			api.post<Garden>("/api/api/gardens", body),
	},
	alerts: {
		list: (page = 0, size = 20, status?: string, deviceId?: string) =>
			api.get<Alert[] | Page<Alert>>(`/api/api/alerts?${qs({ page, size, status, deviceId })}`),
		groups: (page = 0, size = 10, status?: string) =>
			api.get<Page<DeviceAlertGroup>>(`/api/api/alerts/groups?${qs({ page, size, status })}`),
		get: (id: string) => api.get<Alert>(`/api/api/alerts/${encodeURIComponent(id)}`),
		summary: () => api.get<{ active: number; acknowledged: number; resolved: number; devices: number; openEpisodes: number }>("/api/api/alerts/summary"),
	},
	automationRules: {
		list: () => api.get<AutomationRule[] | Page<AutomationRule>>("/api/api/automation-rules"),
		create: (body: AutomationRuleInput) =>
			api.post<AutomationRule>("/api/api/automation-rules", body),
		update: (id: string, body: AutomationRuleInput) =>
			api.put<AutomationRule>(`/api/api/automation-rules/${encodeURIComponent(id)}`, body),
		remove: (id: string) =>
			api.delete<void>(`/api/api/automation-rules/${encodeURIComponent(id)}`),
	},
	thresholds: {
		create: (body: {
			deviceId: string;
			parameter: Threshold["parameter"];
			minValue: number;
			maxValue: number;
		}) => api.post<Threshold>("/api/api/thresholds", body),
		list: (deviceId?: string) =>
			api.get<Threshold[]>(`/api/api/thresholds${deviceId ? `?${qs({ deviceId })}` : ""}`),
		update: (id: string, minValue: number, maxValue: number) =>
			api.put<Threshold>(`/api/api/thresholds/${encodeURIComponent(id)}`, { minValue, maxValue }),
		status: (id: string, active: boolean) =>
			api.patch<Threshold>(`/api/api/thresholds/${encodeURIComponent(id)}/status`, { active }),
	},
	history: {
		search: (page = 0, pageSize = 100, deviceId?: string) =>
			api.post<ActivityLog[] | Page<ActivityLog>>("/api/activity-logs/search", {
				pagination: { page, pageSize },
				sortedBy: [],
				filter: { ...(deviceId ? { deviceId } : {}) },
			}),
	},
	readings: {
		search: (page = 0, pageSize = 100, deviceId?: string) =>
			api.post<SensorReading[] | Page<SensorReading>>("/api/sensor-reading/search", {
				pagination: { page, pageSize },
				sortedBy: [],
				filter: { ...(deviceId ? { deviceId } : {}) },
			}),
		chart: (deviceId: string, parameter: Threshold["parameter"], startDate: string, endDate: string) =>
			api.get<SensorReading[]>(`/api/sensor-reading/chart?${qs({ deviceId, parameter, startDate, endDate })}`),
		latest: (deviceId: string) =>
			api.get<SensorReading | null>(`/api/sensor-reading/devices/${encodeURIComponent(deviceId)}/latest`),
	},
};

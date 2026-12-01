import type { Device as ApiDevice } from "@/api/client";

export type Device = {
	id: string;
	name: string;
	type: string;
	location: string;
	description: string;
	lastUpdated: string;
};

export type DeviceCategory = ApiDevice["deviceType"];
export type DeviceGroup = { label: string; devices: Device[] };
export type DeviceRecord = {
	id: string;
	time: string;
	actor: string;
	action: string;
	value: string;
	status: string;
};

export const categoryLabels: Record<DeviceCategory, string> = {
	SENSOR: "Cảm biến",
	ACTUATOR: "Thiết bị điều khiển",
};

export const statusLabel: Record<ApiDevice["status"], string> = {
	ONLINE: "Đang kết nối",
	OFFLINE: "Mất kết nối",
	INACTIVE: "Ngừng hoạt động",
	ERROR: "Lỗi thiết bị",
};

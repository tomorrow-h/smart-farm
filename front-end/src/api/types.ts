export interface ApiResponse<T> {
	code?: number;
	status?: string;
	message?: string;
	data: T;
}

export interface DeviceScheduleInput {
	name: string;
	deviceId: string;
	startTime: string;
	endTime: string;
	daysOfWeek: number[];
	enabled: boolean;
}

export interface DeviceSchedule extends DeviceScheduleInput {
	id: string;
	deviceName: string;
	timezone: string;
	activeNow: boolean;
	lastCommandOn: boolean | null;
	lastCommandAt: string | null;
	lastError: string | null;
	createdAt: string;
	updatedAt: string;
}

export interface Page<T> {
	content?: T[];
	items?: T[];
	data?: T[];
	totalElements?: number;
}

export interface User {
	id: string;
	fullName?: string;
	username: string;
	email: string;
	phone?: string;
	role?: string | { name: string };
	active: boolean;
	lastActive?: string;
}

export interface Device {
	id: string;
	deviceId?: string;
	deviceCode: string;
	name: string;
	deviceType: "SENSOR" | "ACTUATOR";
	status: "ONLINE" | "OFFLINE" | "ERROR" | "INACTIVE";
	gardenId?: string;
	gardenName?: string;
	description?: string;
	updatedAt?: string;
	lastSeenAt?: string | null;
}

export interface DeviceFeed {
	id: string;
	deviceId?: string;
	groupKey: string;
	feedKey: string;
	parameter: string | null;
	commandType: string | null;
	direction: "INPUT" | "OUTPUT";
}

export interface Garden {
	id: string;
	name: string;
	code: string;
}

export interface AutomationRule {
	id: string;
	thresholdId: string;
	actuatorDeviceId: string;
	belowMinOn: boolean;
	aboveMaxOn: boolean;
	recoveryValue?: number | null;
	recoveryCondition?: "ABOVE_OR_EQUAL" | "BELOW_OR_EQUAL" | null;
	enabled: boolean;
}

export type AutomationRuleInput = Omit<AutomationRule, "id">;

export interface Threshold {
	id: string;
	deviceId: string;
	parameter: "TEMPERATURE" | "HUMIDITY" | "SOIL_MOISTURE" | "LIGHT";
	minValue: number;
	maxValue: number;
	active?: boolean;
}

export interface SensorReading {
	id: string;
	deviceId: string;
	deviceName?: string;
	parameter: Threshold["parameter"];
	value: number;
	unit: string;
	recordedAt: string;
}

export interface Alert {
	id: string;
	deviceId: string;
	deviceCode?: string;
	deviceName?: string;
	message?: string;
	status?: string;
	triggeredAt?: string;
	gardenId?: string;
	gardenName?: string;
	thresholdId?: string;
	parameter?: Threshold["parameter"];
	value?: number;
	thresholdValue?: number;
	alertType?: "BELOW_MIN" | "ABOVE_MAX";
	acknowledgedAt?: string;
	resolvedAt?: string;
	lastViolatedAt?: string;
	minValue?: number | null;
	maxValue?: number | null;
	thresholdSnapshot?: boolean;
	violationCount?: number;
	episodeManaged?: boolean;
	endedAt?: string;
	endReason?: string;
}

export interface DeviceAlertGroup {
	deviceId: string;
	deviceName: string;
	deviceCode: string;
	gardenName: string;
	alertCount: number;
	activeCount: number;
	openCount: number;
	latestAt: string;
	latestAlert: Alert | null;
}

export interface ActivityLog {
	id: string;
	deviceId?: string;
	deviceCode?: string;
	device?: {
		id: string;
		name?: string;
		code?: string;
	};
	user?: {
		id: string;
		username?: string;
		fullName?: string;
	};
	activityType?: string;
	action?: string;
	description?: string;
	createdAt?: string;
	timestamp?: string;
}

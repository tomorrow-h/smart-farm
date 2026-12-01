export const PENDING_FEED_KEY = "smartfarm.pendingDeviceFeed";
export const PENDING_GARDEN_KEY = "smartfarm.pendingGardenRegistration";

export type PendingGarden = {
	name: string;
	code: string;
	postStarted: boolean;
};

export function readPendingGarden(): PendingGarden | null {
	try {
		const saved = JSON.parse(sessionStorage.getItem(PENDING_GARDEN_KEY) ?? "null");
		return saved && typeof saved.name === "string" && typeof saved.code === "string" &&
			saved.code.length <= 10 ? saved as PendingGarden : null;
	} catch { return null; }
}

export type PendingFeed = {
	deviceId: string | null;
	deviceCode: string;
	deviceName: string;
	selectedGarden: string;
	deviceType: "SENSOR" | "ACTUATOR";
	configureFeed: boolean;
	groupKey: string;
	feedKey: string;
	parameter: string;
	direction: "INPUT" | "OUTPUT";
	deviceDetailsEdited?: boolean;
	gardenEdited?: boolean;
	creationPostStarted?: boolean;
};

export function readPendingFeed(): PendingFeed | null {
	try {
		const value = sessionStorage.getItem(PENDING_FEED_KEY);
		if (!value) return null;

		const saved: PendingFeed = JSON.parse(value);
		return saved && (saved.deviceId === null || typeof saved.deviceId === "string") ? saved : null;
	} catch {
		return null;
	}
}

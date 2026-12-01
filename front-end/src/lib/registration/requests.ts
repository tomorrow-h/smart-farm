import { asList, services, type Device } from "@/api/client";
import type { PendingFeed } from "./pending";

export async function findDeviceByCode(code: string): Promise<Device | undefined> {
	const devices = asList(await services.devices.findByCode(code));
	return devices.find(device => device.deviceCode?.toLowerCase() === code.toLowerCase());
}

export async function ensureFeedMapping(
	deviceId: string,
	draft: PendingFeed,
	setStage: (stage: string) => void,
) {
	setStage(`checking feeds (GET /api/devices/${deviceId}/feeds)`);
	const feeds = asList(await services.devices.feeds(deviceId));
	const key = draft.feedKey.trim();
	const matching = feeds.find(feed => feed.feedKey.toLowerCase() === key.toLowerCase());

	if (draft.direction === "OUTPUT" && feeds.some(feed =>
		feed.direction === "OUTPUT" && feed.feedKey.toLowerCase() !== key.toLowerCase())) {
		throw new Error("This actuator already has an OUTPUT command feed. Configure only one power command feed.");
	}

	const feedType = draft.parameter.trim().toUpperCase();
	const registeredType = draft.deviceType === "ACTUATOR"
		? matching?.commandType
		: matching?.parameter;

	if (matching) {
		if (matching.groupKey !== draft.groupKey.trim() ||
			registeredType !== feedType || matching.direction !== draft.direction) {
			throw new Error("This feed key is already registered with different settings. Change the key or edit the mapping in the backend.");
		}
		return;
	}

	setStage(`registering feed (POST /api/devices/${deviceId}/feeds)`);
	await services.devices.feedAdd(deviceId, {
		groupKey: draft.groupKey.trim(),
		feedKey: key,
		direction: draft.direction,
		...(draft.deviceType === "ACTUATOR"
			? { commandType: feedType }
			: { parameter: feedType }),
	});
}

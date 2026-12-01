import { useEffect, useMemo, useRef, useState } from "react";
import { asList, services, type Device as ApiDevice } from "@/api/client";
import {
	categoryLabels,
	type DeviceCategory,
	type DeviceGroup,
} from "@/components/device-control/types";

export function useDeviceCatalog() {
	function removeFromList(id: string) {
		removedIds.current.add(id);
		setRemoteDevices(previous => previous.filter(device =>
			(device.id || device.deviceId || device.deviceCode) !== id));
	}

	const [remoteDevices, setRemoteDevices] = useState<ApiDevice[]>([]);
	const removedIds = useRef(new Set<string>());
	const [loading, setLoading] = useState(true);
	const [loadError, setLoadError] = useState<unknown>(null);
	const categories = useMemo(() => {
		const result: Record<DeviceCategory, DeviceGroup> = {
			SENSOR: { label: categoryLabels.SENSOR, devices: [] },
			ACTUATOR: { label: categoryLabels.ACTUATOR, devices: [] },
		};
		for (const device of remoteDevices) {
			result[device.deviceType].devices.push({
				id: device.id || device.deviceId || device.deviceCode,
				name: device.name,
				type: device.deviceType,
				location: device.gardenName ?? device.gardenId ?? "",
				description: device.description ?? "",
				lastUpdated: device.updatedAt ?? "",
			});
		}
		return result;
	}, [remoteDevices]);
	const statuses = useMemo(
		() => new Map(remoteDevices.map(device => [
			device.id || device.deviceId || device.deviceCode,
			device.status,
		])),
		[remoteDevices],
	);
	const allDevices = useMemo(
		() => Object.values(categories).flatMap(category => category.devices),
		[categories],
	);

	useEffect(() => {
		let active = true;
		let fetching = false;
		let hasLoaded = false;
		async function refreshDevices() {
			if (fetching) return;
			fetching = true;
			try {
				const result = await services.devices.list();
				if (!active) return;
				setRemoteDevices(asList(result).filter(device =>
					!removedIds.current.has(device.id || device.deviceId || device.deviceCode)));
				hasLoaded = true;
				setLoadError(null);
			} catch (reason) {
				if (active && !hasLoaded) setLoadError(reason);
			} finally {
				fetching = false;
				if (active) setLoading(false);
			}
		}
		void refreshDevices();
		const timer = window.setInterval(() => void refreshDevices(), 15000);
		return () => {
			active = false;
			window.clearInterval(timer);
		};
	}, []);

	return { remoteDevices, categories, statuses, allDevices, loading, loadError, removeFromList };
}

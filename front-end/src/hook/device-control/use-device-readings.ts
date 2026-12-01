import { useEffect, useState } from "react";
import { asList, services, type SensorReading } from "@/api/client";

export function useDeviceReadings(deviceId: string | undefined) {
	const [latestReading, setLatestReading] = useState<SensorReading | null>(null);
	const [readingsForId, setReadingsForId] = useState<string | null>(null);
	const [savedReadings, setSavedReadings] = useState<SensorReading[]>([]);
	const [readingByParameter, setReadingByParameter] = useState<Record<string, SensorReading>>({});
	const [selectedParameter, setSelectedParameter] = useState("");
	const [readingError, setReadingError] = useState("");

	useEffect(() => {
		const id = deviceId;
		if (!id) return;

		let active = true;
		let busy = false;
		setReadingsForId(null);
		setLatestReading(null);
		setSavedReadings([]);
		setReadingByParameter({});
		setSelectedParameter("");
		setReadingError("");

		async function refresh() {
			if (busy) return;
			busy = true;
			try {
				// An empty list is valid for devices that have no telemetry yet.
				const result = await services.readings.search(0, 100, id);
				if (!active) return;

				const saved = asList(result).filter(reading => reading.deviceId === deviceId);
				const byParameter: Record<string, SensorReading> = {};
				for (const reading of saved) {
					const key = reading.parameter.toUpperCase();
					if (!byParameter[key] || reading.recordedAt > byParameter[key].recordedAt) {
						byParameter[key] = reading;
					}
				}
				const newest = Object.values(byParameter)
					.sort((a, b) => b.recordedAt.localeCompare(a.recordedAt))[0] ?? null;
				setLatestReading(newest);
				setSavedReadings(saved);
				setReadingByParameter(byParameter);
				setReadingError("");
				setReadingsForId(id ?? null);
			} catch (reason) {
				if (active) {
					setReadingError(`Reading history: ${String(reason)}`);
					setReadingsForId(id ?? null);
				}
			} finally {
				busy = false;
			}
		}

		void refresh();
		const timer = window.setInterval(() => void refresh(), 5000);
		return () => {
			active = false;
			window.clearInterval(timer);
		};
	}, [deviceId]);

	return {
		latestReading,
		readingsForId,
		savedReadings,
		readingByParameter,
		selectedParameter,
		setSelectedParameter,
		readingError,
	};
}

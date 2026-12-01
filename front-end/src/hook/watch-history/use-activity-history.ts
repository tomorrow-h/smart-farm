import { useCallback, useEffect, useRef, useState } from "react";
import { fetchHistory, type HistoryActivity } from "@/lib/history";

const REFRESH_INTERVAL = 15000;

export function useActivityHistory() {
	const [activities, setActivities] = useState<HistoryActivity[]>([]);
	const [loading, setLoading] = useState(true);
	const [error, setError] = useState<unknown>(null);
	const [lastUpdated, setLastUpdated] = useState("");
	const requestId = useRef(0);

	const refresh = useCallback(async () => {
		const current = ++requestId.current;
		const result = await fetchHistory();

		if (current !== requestId.current) return;
		setActivities(result);
		setLastUpdated(new Date().toLocaleTimeString());
		setError(null);
	}, []);

	useEffect(() => {
		let active = true;
		let polling = false;

		async function poll() {
			if (polling) return;
			polling = true;

			try {
				await refresh();
			} catch (reason) {
				if (active) setError(reason);
			} finally {
				polling = false;
				if (active) setLoading(false);
			}
		}

		void poll();
		const timer = window.setInterval(() => void poll(), REFRESH_INTERVAL);

		return () => {
			active = false;
			requestId.current++;
			window.clearInterval(timer);
		};
	}, [refresh]);

	return { activities, loading, error, lastUpdated, refresh };
}

import { useCallback, useEffect, useMemo, useState, type ReactNode } from "react";
import { Link } from "react-router-dom";
import { asList, services, type Alert } from "@/api/client";
import { useAuth } from "@/hook/auth-context";
import { alertTitle, findNewAlerts, groupAlertFeed } from "@/lib/alerts";
import { AlertContext } from "./alert-context";
import "./alerts.css";

function AuthenticatedAlerts({ username, children }: { username: string; children: ReactNode }) {
	const storageKey = `agripulse.alerts.read.${encodeURIComponent(username)}`;
	const [readIds, setReadIds] = useState<Set<string>>(() => {
		try { const stored: unknown = JSON.parse(localStorage.getItem(storageKey) ?? "[]"); return new Set(Array.isArray(stored) ? stored.filter((id): id is string => typeof id === "string") : []); }
		catch { return new Set(); }
	});
	const [alerts, setAlerts] = useState<Alert[]>([]);
	const [loading, setLoading] = useState(true);
	const [error, setError] = useState("");
	const [banner, setBanner] = useState<{ alert: Alert; count: number } | null>(null);
	const markRead = useCallback((id: string) => setReadIds(previous => previous.has(id) ? previous : new Set([...previous, id].slice(-2000))), []);
	useEffect(() => {
		try { localStorage.setItem(storageKey, JSON.stringify([...readIds])); } catch { /* Browsing works when storage is unavailable. */ }
	}, [readIds, storageKey]);
	useEffect(() => {
		let alive = true, busy = false, initialized = false;
		const known = new Set<string>();
		async function refresh() {
			if (busy || document.visibilityState === "hidden") return;
			busy = true;
			try {
				const first = await services.alerts.list(0, 100);
				const latest = asList(first);
				const collected = [...latest];
				// Catch bursts larger than one page, stopping when we reach a known alert.
				if (initialized && !Array.isArray(first)) {
					let batch = latest, page = 0;
					while (batch.length === 100 && !batch.some(item => known.has(item.id)) &&
						(first.totalElements === undefined || collected.length < first.totalElements)) {
						if (!alive) return;
						batch = asList(await services.alerts.list(++page, 100));
						collected.push(...batch);
					}
				}
				if (!alive) return;
				const fresh = findNewAlerts(collected, known);
				if (initialized && fresh.length) setBanner({ alert: fresh[0], count: new Set(fresh.map(item => item.deviceId)).size });
				collected.forEach(item => known.add(item.id));
				initialized = true;
				setAlerts(latest); setError("");
			} catch { if (alive) setError("Chưa cập nhật được thông báo. Hệ thống sẽ tự thử lại."); }
			finally { busy = false; if (alive) setLoading(false); }
		}
		void refresh();
		const timer = window.setInterval(() => void refresh(), 5000);
		const onVisible = () => { if (document.visibilityState === "visible") void refresh(); };
		document.addEventListener("visibilitychange", onVisible);
		return () => { alive = false; window.clearInterval(timer); document.removeEventListener("visibilitychange", onVisible); };
	}, []);
	useEffect(() => {
		if (!banner) return;
		const timer = window.setTimeout(() => setBanner(null), 12000);
		return () => window.clearTimeout(timer);
	}, [banner]);
	const feed = useMemo(() => ({
		alerts, loading, error, revision: alerts.map(item => `${item.id}:${item.status}:${item.lastViolatedAt}:${item.value}:${item.violationCount}:${item.endedAt}`).join("|"),
		unreadCount: groupAlertFeed(alerts).filter(group => group.items.some(item => !readIds.has(item.id))).length,
		isRead: (id: string) => readIds.has(id), markRead,
		markAllRead: () => setReadIds(previous => new Set([...previous, ...alerts.map(item => item.id)].slice(-2000))),
	}), [alerts, loading, error, readIds, markRead]);
	return <AlertContext.Provider value={feed}>
		{children}
		{banner && <aside className="alert-banner" aria-label="Cảnh báo mới">
			<div role="status" aria-live="polite"><strong>{banner.count > 1 ? `${banner.count} thiết bị có cảnh báo mới` : "Thiết bị có đợt cảnh báo mới"}</strong><span>{banner.alert.deviceName ?? banner.alert.deviceCode ?? "Thiết bị"} · {alertTitle(banner.alert)}</span></div>
			<Link to={`/alerts/${encodeURIComponent(banner.alert.id)}`} onClick={() => { markRead(banner.alert.id); setBanner(null); }}>Xem chi tiết →</Link>
			<button type="button" aria-label="Đóng cảnh báo mới" onClick={() => setBanner(null)}>×</button>
		</aside>}
	</AlertContext.Provider>;
}

export function AlertProvider({ children }: { children: ReactNode }) {
	const { user } = useAuth();
	return user ? <AuthenticatedAlerts key={user.username} username={user.username}>{children}</AuthenticatedAlerts> : children;
}

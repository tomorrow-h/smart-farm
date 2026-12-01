import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { asList, services, type Alert } from "@/api/client";
import { useAlerts } from "./alert-context";
import { alertStatusLabels, alertTime, alertTitle } from "@/lib/alerts";

export function DeviceAlertEpisodes({ deviceId, status }: { deviceId: string; status: string }) {
	const { revision, markRead } = useAlerts();
	const [page, setPage] = useState(0);
	const [items, setItems] = useState<Alert[]>([]);
	const [total, setTotal] = useState(0);
	const [error, setError] = useState(false);
	const [loading, setLoading] = useState(true);
	const [retry, setRetry] = useState(0);
	useEffect(() => {
		let active = true; setLoading(true); setError(false);
		void services.alerts.list(page, 5, status, deviceId).then(result => {
			if (!active) return;
			const list = asList(result); setItems(list);
			setTotal(Array.isArray(result) ? list.length : result.totalElements ?? list.length);
		}).catch(() => { if (active) setError(true); }).finally(() => { if (active) setLoading(false); });
		return () => { active = false; };
	}, [deviceId, status, page, revision, retry]);
	return <div className="device-alert-episodes" aria-busy={loading}>
		{error ? <p role="status">Không tải được các đợt cảnh báo. <button type="button" onClick={() => setRetry(value => value + 1)}>Thử lại</button></p> : <>
			{loading && !items.length && <p>Đang tải…</p>}
			{items.map(alert => <Link key={alert.id} to={`/alerts/${encodeURIComponent(alert.id)}`} onClick={() => markRead(alert.id)}><div><strong>{alertTitle(alert)}</strong><span>Giá trị vi phạm cuối: {alert.value ?? "—"} · {alertTime(alert.lastViolatedAt ?? alert.triggeredAt)}</span></div><span className={`alert-status alert-status--${alert.status}`}>{alertStatusLabels[alert.status ?? ""] ?? alert.status}</span></Link>)}
			<div className="device-alert-episodes__paging"><span>{total} đợt / bản ghi</span><button type="button" disabled={loading || page === 0} onClick={() => setPage(value => value - 1)}>Trước</button><button type="button" disabled={loading || (page + 1) * 5 >= total} onClick={() => setPage(value => value + 1)}>Sau</button></div>
		</>}
	</div>;
}

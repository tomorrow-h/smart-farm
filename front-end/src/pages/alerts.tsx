import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { asList, services, type DeviceAlertGroup } from "@/api/client";
import { DeviceAlertEpisodes } from "@/components/alerts/device-alert-episodes";
import { useAlerts } from "@/components/alerts/alert-context";
import ServiceState from "@/components/feedback/service-state";
import { Pagination } from "@/components/pagination/pagination";
import { alertStatusLabels, alertTime, alertTitle, alertUnit, parameterLabels } from "@/lib/alerts";

export default function Alerts() {
	const { revision, isRead, markRead } = useAlerts();
	const [items, setItems] = useState<DeviceAlertGroup[]>([]);
	const [summary, setSummary] = useState<{ devices: number; openEpisodes: number; resolved: number } | null>(null);
	const [expanded, setExpanded] = useState<string | null>(null);
	const [total, setTotal] = useState(0);
	const [page, setPage] = useState(1);
	const [pageSize, setPageSize] = useState(10);
	const [status, setStatus] = useState("");
	const [loading, setLoading] = useState(true);
	const [error, setError] = useState<unknown>(null);
	const [refresh, setRefresh] = useState(0);
	useEffect(() => {
		let alive = true;
		setLoading(true); setError(null);
		void Promise.allSettled([services.alerts.groups(page - 1, pageSize, status), services.alerts.summary()]).then(([result, counts]) => {
			if (!alive) return;
			if (result.status === "fulfilled") {
				const list = asList(result.value);
				const count = Array.isArray(result.value) ? list.length : result.value.totalElements ?? list.length;
				const lastPage = Math.max(1, Math.ceil(count / pageSize));
				if (page > lastPage) setPage(lastPage);
				setItems(list); setTotal(count);
			} else setError(result.reason);
			setSummary(counts.status === "fulfilled" ? counts.value : null);
			setLoading(false);
		});
		return () => { alive = false; };
	}, [page, pageSize, status, revision, refresh]);
	return <section className="alerts-page">
		<header className="alerts-page__heading"><div><p className="dashboard-eyebrow">THEO DÕI AN TOÀN KHU VƯỜN</p><h1>Cảnh báo theo thiết bị</h1><p>Mỗi thiết bị một cụm. Các mẫu vượt ngưỡng liên tiếp được gom thành một đợt cảnh báo.</p></div><button className="alert-action" type="button" disabled={loading} onClick={() => setRefresh(value => value + 1)}>{loading ? "Đang cập nhật…" : "↻ Làm mới"}</button></header>
		<div className="alerts-summary">
			<article><span>Thiết bị có cảnh báo</span><strong>{summary?.devices ?? "—"}</strong><small>Nhóm theo thiết bị và khu vườn</small></article>
			<article><span>Đợt đang vượt ngưỡng</span><strong>{summary?.openEpisodes ?? "—"}</strong><small>Chưa trở về vùng an toàn</small></article>
			<article><span>Đã xử lý</span><strong>{summary?.resolved ?? "—"}</strong><small>Bao gồm bản ghi lịch sử cũ</small></article>
		</div>
		<section className="alerts-list" aria-labelledby="alerts-list-title">
			<div className="alerts-list__toolbar"><div><h2 id="alerts-list-title">Các cụm thiết bị</h2><p>Giá trị vi phạm cuối cùng · Mới cập nhật trước · UTC+7</p></div><label><span className="dashboard-sr-only">Trạng thái cảnh báo</span><select value={status} onChange={event => { setStatus(event.target.value); setPage(1); setExpanded(null); }}><option value="">Tất cả trạng thái</option>{Object.entries(alertStatusLabels).map(([key, label]) => <option key={key} value={key}>{label}</option>)}</select></label></div>
			{error != null ? <ServiceState error={error} onRetry={() => setRefresh(value => value + 1)} /> : loading && !items.length ? <p className="alerts-empty" role="status">Đang tải cảnh báo…</p> : <>
				<div className="alerts-list__rows" aria-busy={loading}>{items.map(group => {
					const alert = group.latestAlert;
					return <article className="device-alert-group" key={group.deviceId}>
						<div className="device-alert-group__heading"><span className="alert-row__icon alert-status--ACTIVE" aria-hidden="true">◉</span><div><h3>{group.deviceName}</h3><p>{group.deviceCode} · {group.gardenName}</p></div><span className={`alert-status ${group.openCount ? "alert-status--ACTIVE" : "alert-status--RESOLVED"}`}>{group.openCount ? `${group.openCount} đợt đang vi phạm` : "Lịch sử cảnh báo"}</span></div>
						{alert && <Link className={`device-alert-group__latest${isRead(alert.id) ? "" : " is-unread"}`} to={`/alerts/${encodeURIComponent(alert.id)}`} onClick={() => markRead(alert.id)}><div><strong>{alertTitle(alert)}</strong><span>{parameterLabels[alert.parameter ?? ""] ?? alert.parameter} · Vi phạm cuối: {alertTime(alert.lastViolatedAt ?? alert.triggeredAt)}</span></div><div><strong>{alert.value ?? "—"} {alertUnit(alert.parameter)}</strong><small>Giá trị vi phạm cuối</small></div><span aria-hidden="true">↗</span></Link>}
						<footer><span>{group.alertCount} đợt / bản ghi</span><button type="button" aria-expanded={expanded === group.deviceId} aria-controls={`episodes-${group.deviceId}`} onClick={() => setExpanded(value => value === group.deviceId ? null : group.deviceId)}>{expanded === group.deviceId ? "Thu gọn" : "Xem các đợt cảnh báo"} ↓</button></footer>
						{expanded === group.deviceId && <div id={`episodes-${group.deviceId}`}><DeviceAlertEpisodes key={`${group.deviceId}:${status}`} deviceId={group.deviceId} status={status} /></div>}
					</article>;
				})}</div>
				{!items.length && <div className="alerts-empty"><span aria-hidden="true">✓</span><h3>Không có cảnh báo{status ? " ở trạng thái này" : ""}</h3><p>Khi có cảnh báo từ thiết bị, bạn sẽ thấy thông tin tại đây.</p></div>}
				<Pagination page={page} pageSize={pageSize} total={total} disabled={loading} onPageChange={setPage} onPageSizeChange={size => { setPageSize(size); setPage(1); }} />
			</>}
		</section>
	</section>;
}

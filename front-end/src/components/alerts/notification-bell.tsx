import { useEffect, useId, useRef, useState } from "react";
import { Link } from "react-router-dom";
import { NotifyIcon } from "@/assets/icon";
import { alertTime, alertTitle, alertUnit, groupAlertFeed } from "@/lib/alerts";
import { useAlerts } from "./alert-context";

export function NotificationBell() {
	const { alerts, loading, error, unreadCount, isRead, markRead, markAllRead } = useAlerts();
	const [open, setOpen] = useState(false);
	const ref = useRef<HTMLDivElement>(null);
	const trigger = useRef<HTMLButtonElement>(null);
	const panelId = useId();
	useEffect(() => {
		if (!open) return;
		const closeOutside = (event: PointerEvent) => { if (event.target instanceof Node && !ref.current?.contains(event.target)) setOpen(false); };
		const escape = (event: KeyboardEvent) => { if (event.key === "Escape") { setOpen(false); trigger.current?.focus(); } };
		document.addEventListener("pointerdown", closeOutside); document.addEventListener("keydown", escape);
		return () => { document.removeEventListener("pointerdown", closeOutside); document.removeEventListener("keydown", escape); };
	}, [open]);
	return <div className="notification-bell" ref={ref}>
		<button ref={trigger} className="notification-bell__trigger" type="button" aria-label={`Thông báo, ${unreadCount} chưa đọc`} aria-expanded={open} aria-controls={panelId} onClick={() => setOpen(value => !value)}>
			<NotifyIcon className="notification-bell__icon" />
			{unreadCount > 0 && <span className="notification-bell__badge" aria-hidden="true">{unreadCount >= 100 ? "99+" : unreadCount}</span>}
		</button>
		{open && <section className="notification-panel" id={panelId} aria-label="Thông báo cảnh báo">
			<header><div><h2>Thông báo theo thiết bị</h2><p>{unreadCount} thiết bị có cảnh báo chưa đọc</p></div><button type="button" aria-label="Đóng bảng thông báo" onClick={() => setOpen(false)}>×</button></header>
			{unreadCount > 0 && <button type="button" className="notification-panel__read" onClick={markAllRead}>Đánh dấu tất cả đã đọc</button>}
			{error && <p className="notification-panel__error" role="status">{error}</p>}
			<div className="notification-panel__items">
				{loading && <p className="notification-panel__empty">Đang tải thông báo…</p>}
				{!loading && !error && !alerts.length && <p className="notification-panel__empty">Chưa có cảnh báo nào.</p>}
				{groupAlertFeed(alerts).slice(0, 20).map(group => {
					const alert = group.latest;
					const unread = group.items.filter(item => !isRead(item.id)).length;
					return <Link key={group.deviceId} to={`/alerts/${encodeURIComponent(alert.id)}`} className={`notification-item${unread ? " is-unread" : ""}`} onClick={() => { markRead(alert.id); setOpen(false); }}>
						<span className="notification-item__dot" aria-hidden="true" /><div><strong>{alert.deviceName ?? alert.deviceCode ?? alert.deviceId}</strong><span>{alertTitle(alert)} · {alert.value ?? "—"} {alertUnit(alert.parameter)}</span><small>{group.items.length} đợt / bản ghi · {unread} chưa đọc</small><small>{alertTime(alert.lastViolatedAt ?? alert.triggeredAt)}</small></div>
					</Link>;
				})}
			</div>
			<footer><Link to="/alerts" onClick={() => setOpen(false)}>Xem tất cả cảnh báo →</Link></footer>
		</section>}
	</div>;
}

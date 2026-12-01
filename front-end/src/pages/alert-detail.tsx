import { useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";
import { services, type Alert } from "@/api/client";
import { useAlerts } from "@/components/alerts/alert-context";
import ServiceState from "@/components/feedback/service-state";
import { useAuth } from "@/hook/auth-context";
import { alertStatusLabels, alertTime, alertTitle, parameterLabels } from "@/lib/alerts";
import { hasPermission } from "@/lib/permissions";
import { AlertComparisonChart } from "@/components/alerts/alert-comparison-chart";

export default function AlertDetail() {
	const { alertId } = useParams();
	const { revision, markRead } = useAlerts();
	const { user } = useAuth();
	const [alert, setAlert] = useState<Alert | null>(null);
	const [error, setError] = useState<unknown>(null);
	const [refresh, setRefresh] = useState(0);
	useEffect(() => {
		if (!alertId) return;
		let alive = true;
		setAlert(current => current?.id === alertId ? current : null); setError(null);
		void services.alerts.get(alertId).then(result => { if (alive) { setAlert(result); markRead(result.id); } }).catch(reason => { if (alive) setError(reason); });
		return () => { alive = false; };
	}, [alertId, revision, refresh, markRead]);
	if (error != null) return <section className="alerts-page"><Link className="alerts-back" to="/alerts">← Danh sách cảnh báo</Link><ServiceState error={error} onRetry={() => setRefresh(value => value + 1)} /></section>;
	if (!alert) return <ServiceState loading />;
	const unit = alert.parameter === "TEMPERATURE" ? "°C" : alert.parameter === "LIGHT" ? "lux" : alert.parameter ? "%" : "";
	return <section className="alerts-page">
		<Link className="alerts-back" to="/alerts">← Danh sách cảnh báo</Link>
		<header className="alerts-page__heading"><div><p className="dashboard-eyebrow">CHI TIẾT CẢNH BÁO</p><h1>{alertTitle(alert)}</h1><p>{alert.deviceName ?? alert.deviceCode ?? alert.deviceId}</p></div><span className={`alert-status alert-status--${alert.status ?? "ACTIVE"}`}>{alertStatusLabels[alert.status ?? ""] ?? "Chưa xác định"}</span></header>
		<div className="alert-detail-grid">
			<article className="alert-detail-card"><h2>Đợt cảnh báo</h2><p className="alert-detail-message">{alertTitle(alert)}</p><div className="alert-detail-values"><div><span>Giá trị vi phạm cuối</span><strong>{alert.value ?? "—"} <small>{unit}</small></strong></div><div><span>Số mẫu đã gom</span><strong>{alert.violationCount ?? 1}</strong></div></div><dl><div><dt>Thông số</dt><dd>{parameterLabels[alert.parameter ?? ""] ?? alert.parameter ?? "—"}</dd></div><div><dt>Vi phạm gần nhất</dt><dd>{alertTime(alert.lastViolatedAt ?? alert.triggeredAt)}</dd></div><div><dt>Đợt dữ liệu</dt><dd>{!alert.episodeManaged ? "Bản ghi lịch sử" : alert.endedAt ? "Đã kết thúc" : "Đang vượt ngưỡng"}</dd></div><div><dt>Mã cảnh báo</dt><dd>{alert.id}</dd></div></dl><p className="alert-detail-note">Giá trị được cập nhật trên cùng một đợt khi dữ liệu tiếp tục vượt ngưỡng. Mẫu trở về bình thường không ghi đè giá trị vi phạm cuối.</p></article>
			<article className="alert-detail-card"><h2>Thiết bị liên quan</h2><dl><div><dt>Thiết bị</dt><dd>{alert.deviceName ?? "—"}</dd></div><div><dt>Mã thiết bị</dt><dd>{alert.deviceCode ?? alert.deviceId}</dd></div><div><dt>Khu vườn</dt><dd>{alert.gardenName ?? "—"}</dd></div></dl><div className="alert-detail-links"><Link className="alert-action" to={`/device-control?device=${encodeURIComponent(alert.deviceId)}`}>Xem thiết bị ↗</Link>{hasPermission(user?.role ?? null, "editRules") && <Link className="alert-action" to="/limit-config">Cấu hình ngưỡng ↗</Link>}</div></article>
			<AlertComparisonChart alert={alert} />
			<article className="alert-detail-card alert-detail-timeline"><h2>Diễn biến đợt cảnh báo</h2><ol><li><span className="is-complete" /><div><strong>Bắt đầu vi phạm</strong><time>{alertTime(alert.triggeredAt)}</time></div></li><li><span className="is-complete" /><div><strong>Vi phạm cuối cùng</strong><time>{alertTime(alert.lastViolatedAt ?? alert.triggeredAt)}</time></div></li><li><span className={alert.endedAt ? "is-complete" : ""} /><div><strong>{alert.endReason === "NORMAL" ? "Trở về ngưỡng an toàn" : alert.endReason === "THRESHOLD_CHANGED" ? "Thay đổi cấu hình ngưỡng" : alert.endReason === "THRESHOLD_DISABLED" ? "Ngưỡng đã tạm dừng" : "Kết thúc đợt"}</strong><time>{alert.endedAt ? alertTime(alert.endedAt) : alert.episodeManaged ? "Chưa kết thúc" : "Không có dữ liệu kết thúc cho bản ghi cũ"}</time></div></li></ol><p className="alert-detail-note">Đọc thông báo không thay đổi trạng thái cảnh báo. Khi mẫu đo trở lại khoảng an toàn, đợt được tự động kết thúc.</p></article>
		</div>
	</section>;
}

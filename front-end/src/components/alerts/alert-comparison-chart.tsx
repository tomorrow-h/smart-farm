import { useEffect, useState } from "react";
import { Chart as ChartJS, LinearScale, PointElement, LineElement, Tooltip, Legend, Filler, type ChartOptions } from "chart.js";
import annotationPlugin from "chartjs-plugin-annotation";
import { Line } from "react-chartjs-2";
import { services, type Alert } from "@/api/client";
import { alertInstant, alertTime, alertUnit, reducePlotSamples, vietnamDateTime } from "@/lib/alerts";

ChartJS.register(LinearScale, PointElement, LineElement, Tooltip, Legend, Filler, annotationPlugin);
const timeLabel = (value: number) => new Date(value).toLocaleTimeString("vi-VN", { timeZone: "Asia/Ho_Chi_Minh", hour: "2-digit", minute: "2-digit" });

export function AlertComparisonChart({ alert }: { alert: Alert }) {
	const [minutes, setMinutes] = useState(60);
	const [points, setPoints] = useState<{ x: number; y: number }[]>([]);
	const [rawCount, setRawCount] = useState(0);
	const [loading, setLoading] = useState(true);
	const [error, setError] = useState("");
	const [retry, setRetry] = useState(0);
	const anchor = alert.lastViolatedAt ?? alert.triggeredAt;
	useEffect(() => {
		let alive = true;
		setError(""); setLoading(true);
		if (!alert.parameter || !anchor || !Number.isFinite(alertInstant(anchor))) {
			setPoints([]); setLoading(false); setError("Cảnh báo chưa có đủ thông số và thời gian để vẽ biểu đồ.");
			return;
		}
		const end = Math.min(Date.now(), alertInstant(anchor) + 5 * 60000);
		void services.readings.chart(alert.deviceId, alert.parameter, vietnamDateTime(end - minutes * 60000), vietnamDateTime(end)).then(result => {
			if (!alive) return;
			const all = result.map(reading => ({ x: alertInstant(reading.recordedAt), y: Number(reading.value) })).filter(point => Number.isFinite(point.x) && Number.isFinite(point.y)).sort((a, b) => a.x - b.x);
			setPoints(reducePlotSamples(all)); setRawCount(all.length);
		}).catch(() => { if (alive) setError("Không tải được lịch sử đo. Giá trị vi phạm cuối vẫn được hiển thị bên trên."); }).finally(() => { if (alive) setLoading(false); });
		return () => { alive = false; };
	}, [alert.deviceId, alert.parameter, anchor, minutes, retry]);
	const lower = alert.minValue == null ? null : Number(alert.minValue);
	const upper = alert.maxValue == null ? null : Number(alert.maxValue);
	const unit = alertUnit(alert.parameter);
	const extrema = [...points.map(point => point.y), ...[lower, upper, alert.value].filter((value): value is number => value != null && Number.isFinite(value))];
	const minimum = extrema.length ? Math.min(...extrema) : 0;
	const maximum = extrema.length ? Math.max(...extrema) : 100;
	const margin = Math.max(1, (maximum - minimum) * .15);
	const options: ChartOptions<"line"> = {
		responsive: true, maintainAspectRatio: false, animation: false, parsing: false,
		interaction: { mode: "nearest", intersect: false },
		plugins: {
			legend: { labels: { color: "#b5c9bf", font: { size: 11 }, boxWidth: 12 } },
			tooltip: { callbacks: { title: items => items[0]?.parsed.x != null ? alertTime(new Date(items[0].parsed.x).toISOString()) : "", label: item => `${item.dataset.label}: ${Number(item.parsed.y).toLocaleString("vi-VN", { maximumFractionDigits: 2 })} ${unit}` } },
			annotation: { annotations: {
				minimum: { type: "line", display: lower != null, yMin: lower ?? 0, yMax: lower ?? 0, borderColor: "#7ec6df", borderDash: [6, 4], borderWidth: 1.5, label: { display: true, content: `Tối thiểu: ${lower} ${unit}`, position: "start", backgroundColor: "#182c32", color: "#a5d8e9", font: { size: 10 } } },
				maximum: { type: "line", display: upper != null, yMin: upper ?? 0, yMax: upper ?? 0, borderColor: "#e8b676", borderDash: [6, 4], borderWidth: 1.5, label: { display: true, content: `Tối đa: ${upper} ${unit}`, position: "end", backgroundColor: "#352d23", color: "#e8c291", font: { size: 10 } } },
			} },
		},
		scales: {
			x: { type: "linear", ticks: { color: "#95aaa9", maxTicksLimit: 6, callback: value => timeLabel(Number(value)) }, grid: { color: "#29403744" } },
			y: { min: Math.floor((minimum - margin) * 100) / 100, max: Math.ceil((maximum + margin) * 100) / 100, ticks: { color: "#95aaa9", callback: value => `${Number(value).toLocaleString("vi-VN", { maximumFractionDigits: 2 })} ${unit}` }, grid: { color: "#29403777" } },
		},
	};
	const last = anchor && alert.value != null ? [{ x: alertInstant(anchor), y: Number(alert.value) }] : [];
	return <article className="alert-detail-card alert-comparison">
		<header><div><h2>Dữ liệu đo và hai ngưỡng</h2><p>Đối chiếu quanh lần vi phạm cuối · UTC+7</p></div><label><span className="dashboard-sr-only">Khoảng thời gian biểu đồ</span><select value={minutes} onChange={event => setMinutes(Number(event.target.value))}><option value={15}>15 phút</option><option value={60}>1 giờ</option><option value={180}>3 giờ</option></select></label></header>
		<div className="alert-comparison__legend"><span className="is-min">Ngưỡng tối thiểu: {lower ?? "—"} {unit}</span><span className="is-max">Ngưỡng tối đa: {upper ?? "—"} {unit}</span></div>
		{error ? <p className="alert-chart-feedback" role="status">{error} <button type="button" onClick={() => setRetry(value => value + 1)}>Thử lại</button></p> : loading && !points.length ? <p className="alert-chart-feedback" role="status">Đang tải biểu đồ…</p> : !points.length ? <p className="alert-chart-feedback">Không có dữ liệu đo trong khoảng này. Chọn khoảng thời gian khác để đối chiếu.</p> : <div className="alert-comparison__canvas" aria-busy={loading}><Line options={options} data={{ datasets: [
			{ label: "Dữ liệu cảm biến", data: points, borderColor: "#72dfb0", backgroundColor: "#72dfb010", borderWidth: 2, pointRadius: points.length > 80 ? 0 : 2, fill: true, tension: 0 },
			{ label: "Vi phạm cuối", data: last, borderColor: "#f5a299", backgroundColor: "#f5a299", pointRadius: 5, pointHoverRadius: 7, showLine: false },
		] }} role="img" aria-label={`Biểu đồ dữ liệu cảm biến với ngưỡng tối thiểu ${lower ?? "chưa có"} và tối đa ${upper ?? "chưa có"} ${unit}`} /></div>}
		<p className="alert-detail-note">{alert.thresholdSnapshot ? "Hai đường ngưỡng được lưu tại thời điểm bắt đầu đợt cảnh báo." : "Cảnh báo lịch sử: ngưỡng tham chiếu hiện tại, không phải ảnh chụp ngưỡng tại thời điểm phát sinh."} {rawCount > points.length ? `Biểu đồ rút gọn ${rawCount} mẫu thành ${points.length} điểm, giữ các giá trị cực trị.` : ""}</p>
	</article>;
}

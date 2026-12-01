import { useCallback, useEffect, useState } from "react";
import { useSearchParams } from "react-router-dom";
import { services, type Device, type DeviceSchedule } from "@/api/client";
import { ScheduleForm, weekdays } from "@/components/device-control/schedule-form";
import { ConfirmDialog } from "@/components/dialog/confirm-dialog";
import ServiceState from "@/components/feedback/service-state";
import { useAuth } from "@/hook/auth-context";
import { useNotice } from "@/hook/use-notice";
import { hasPermission } from "@/lib/permissions";
import "@/components/styles/form.css";
import "@/components/styles/button.css";
import "./device-schedules.css";

export default function DeviceSchedules() {
	const { user } = useAuth();
	const notice = useNotice();
	const [params] = useSearchParams();
	const canEdit = hasPermission(user?.role ?? null, "controlPower");
	const [schedules, setSchedules] = useState<DeviceSchedule[]>([]);
	const [devices, setDevices] = useState<Device[]>([]);
	const [deviceFilter, setDeviceFilter] = useState(params.get("device") ?? "");
	const [loading, setLoading] = useState(true);
	const [error, setError] = useState<unknown>(null);
	const [formOpen, setFormOpen] = useState(false);
	const [editing, setEditing] = useState<DeviceSchedule | null>(null);
	const [deleting, setDeleting] = useState<DeviceSchedule | null>(null);
	const [busyId, setBusyId] = useState("");
	const reload = useCallback(async () => {
		const [result, inventory] = await Promise.all([services.deviceSchedules.list(), services.devices.listAll()]);
		setSchedules(result);
		setDevices(inventory.filter(device => device.deviceType === "ACTUATOR"));
		setError(null);
	}, []);
	useEffect(() => {
		let active = true;
		async function load() {
			try {
				const [rules, result] = await Promise.all([services.deviceSchedules.list(), services.devices.listAll()]);
				if (active) { setSchedules(rules); setDevices(result.filter(device => device.deviceType === "ACTUATOR")); }
			} catch (reason) { if (active) setError(reason); }
			finally { if (active) setLoading(false); }
		}
		void load();
		return () => { active = false; };
	}, []);
	useEffect(() => {
		let alive = true, fetching = false;
		const timer = window.setInterval(async () => {
			if (fetching) return;
			fetching = true;
			try { const rules = await services.deviceSchedules.list(); if (alive) { setSchedules(rules); setError(null); } }
			catch (reason) { if (alive) setError(reason); }
			finally { fetching = false; }
		}, 15000);
		return () => { alive = false; window.clearInterval(timer); };
	}, []);
	async function toggle(schedule: DeviceSchedule) {
		if (busyId) return;
		setBusyId(schedule.id);
		try {
			const saved = await services.deviceSchedules.status(schedule.id, !schedule.enabled);
			setSchedules(current => current.map(item => item.id === saved.id ? saved : item));
			notice.success(saved.enabled ? "Đã bật lịch tưới." : "Đã tạm dừng lịch tưới.");
		} catch (reason) { notice.error(String(reason)); }
		finally { setBusyId(""); }
	}
	async function remove() {
		if (!deleting || busyId) return;
		setBusyId(deleting.id);
		try {
			await services.deviceSchedules.remove(deleting.id);
			setSchedules(current => current.filter(item => item.id !== deleting.id));
			setDeleting(null); notice.success("Đã xóa lịch tưới.");
		} catch (reason) { notice.error(String(reason)); }
		finally { setBusyId(""); }
	}
	if (loading) return <ServiceState loading />;
	if (error && !schedules.length) return <ServiceState error={error} onRetry={() => void reload().catch(setError)} />;
	const visible = schedules.filter(schedule => !deviceFilter || schedule.deviceId === deviceFilter);
	return (
		<section className="schedule-page">
			<header className="schedule-page__heading"><div><p className="dashboard-eyebrow">CHĂM VƯỜN THEO NHỊP CỦA BẠN</p><h1>Lịch tưới tự động</h1><p>Hẹn giờ bật / tắt máy bơm, van tưới và thiết bị điều khiển.</p></div>{canEdit && <button className="c-button--primary" disabled={!devices.length} onClick={() => { setEditing(null); setFormOpen(true); }}>+ Tạo lịch tưới</button>}</header>
			<div className="schedule-overview"><article><span>Tổng số lịch</span><strong>{schedules.length}</strong></article><article><span>Đang kích hoạt</span><strong>{schedules.filter(item => item.enabled).length}</strong></article><article><span>Trong khung giờ tưới</span><strong>{schedules.filter(item => item.activeNow).length}</strong></article></div>
			<aside className="schedule-info"><span aria-hidden="true">◷</span><p><strong>Giờ Việt Nam · UTC+7</strong><br />Server chạy lịch ngay cả khi bạn đóng trình duyệt. Lịch đang bật được ưu tiên hơn quy tắc ngưỡng và lệnh thủ công; lịch trùng giờ được gộp. Thay đổi có hiệu lực trong khoảng 15 giây.</p></aside>
			{error != null && <p className="register-error" role="alert">Không cập nhật được lịch mới nhất. <button type="button" onClick={() => void reload().catch(setError)}>Thử lại</button></p>}
			<div className="schedule-toolbar"><h2>Lịch đã thiết lập <span>{visible.length}</span></h2><label><span className="dashboard-sr-only">Lọc theo thiết bị</span><select value={deviceFilter} onChange={e => setDeviceFilter(e.target.value)}><option value="">Tất cả thiết bị</option>{devices.map(device => <option key={device.id} value={device.id}>{device.name}</option>)}</select></label></div>
			<div className="schedule-grid">{visible.map(schedule => <article className={`schedule-card${schedule.enabled ? " is-enabled" : ""}`} key={schedule.id}>
				<div className="schedule-card__top"><span className="schedule-card__icon" aria-hidden="true">◷</span><div><h3>{schedule.name}</h3><p>{schedule.deviceName}</p></div><button className="schedule-switch" role="switch" aria-checked={schedule.enabled} aria-label={`${schedule.enabled ? "Tạm dừng" : "Bật"} ${schedule.name}`} disabled={!canEdit || Boolean(busyId)} onClick={() => void toggle(schedule)}><span /></button></div>
				<div className="schedule-card__time"><div><small>BẬT THIẾT BỊ</small><strong>{schedule.startTime}</strong></div><span aria-hidden="true">→</span><div><small>TẮT THIẾT BỊ</small><strong>{schedule.endTime}</strong></div></div>
				{schedule.endTime < schedule.startTime && <p className="schedule-card__overnight">Tắt vào ngày hôm sau</p>}
				<div className="schedule-card__days" aria-label="Ngày bắt đầu tưới">{weekdays.map((day, index) => <span key={day} className={schedule.daysOfWeek.includes(index + 1) ? "is-selected" : ""}>{day}</span>)}</div>
				<p className="schedule-card__state">{schedule.enabled ? schedule.activeNow ? "● Trong khung giờ tưới" : "● Đang chờ đến giờ" : "○ Đã tạm dừng"}</p>
				{schedule.lastError && <p className="schedule-card__error" role="status">Chưa gửi được lệnh: {schedule.lastError}. Server sẽ thử lại.</p>}
				{schedule.lastCommandAt && <p className="schedule-card__last">Lệnh gần nhất: {schedule.lastCommandOn ? "BẬT" : "TẮT"} · {new Date(schedule.lastCommandAt).toLocaleString("vi-VN")}<br />Chưa xác nhận trạng thái phần cứng.</p>}
				{canEdit && <footer><button disabled={Boolean(busyId)} onClick={() => { setEditing(schedule); setFormOpen(true); }}>Chỉnh sửa</button><button className="is-danger" disabled={Boolean(busyId)} onClick={() => setDeleting(schedule)}>Xóa lịch</button></footer>}
			</article>)}</div>
			{!visible.length && <div className="schedule-empty"><span aria-hidden="true">◷</span><h3>{deviceFilter ? "Chưa có lịch cho thiết bị này" : "Khu vườn chưa có lịch tưới"}</h3><p>{devices.length ? "Tạo lịch đầu tiên để bật và tắt thiết bị theo giờ bạn chọn." : "Đăng ký thiết bị điều khiển và liên kết MQTT đầu ra để bắt đầu."}</p></div>}
			{formOpen && <ScheduleForm key={editing?.id ?? "new"} schedule={editing} devices={devices} defaultDeviceId={deviceFilter} onClose={() => setFormOpen(false)} onSaved={() => { setFormOpen(false); notice.success("Đã lưu lịch tưới."); void reload().catch(setError); }} />}
			{deleting && <ConfirmDialog title="Xóa lịch tưới?" description={<>Xóa <strong>{deleting.name}</strong>? Nếu không còn lịch nào trong khung giờ tưới, server sẽ gửi lệnh tắt thiết bị.</>} confirmLabel="Xóa lịch" busyLabel="Đang xóa…" busy={Boolean(busyId)} tone="danger" onCancel={() => setDeleting(null)} onConfirm={() => void remove()} />}
		</section>
	);
}

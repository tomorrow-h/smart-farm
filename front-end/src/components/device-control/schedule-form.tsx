import { useState, type FormEvent } from "react";
import { services, type Device, type DeviceSchedule, type DeviceScheduleInput } from "@/api/client";
import { Dialog } from "@/components/dialog/dialog";

export const weekdays = ["T2", "T3", "T4", "T5", "T6", "T7", "CN"];

type Props = {
	schedule: DeviceSchedule | null;
	devices: Device[];
	defaultDeviceId: string;
	onClose: () => void;
	onSaved: () => void;
};

export function ScheduleForm({ schedule, devices, defaultDeviceId, onClose, onSaved }: Props) {
	const [form, setForm] = useState<DeviceScheduleInput>(schedule ? {
		name: schedule.name, deviceId: schedule.deviceId, startTime: schedule.startTime,
		endTime: schedule.endTime, daysOfWeek: [...schedule.daysOfWeek], enabled: schedule.enabled,
	} : { name: "", deviceId: defaultDeviceId, startTime: "06:00", endTime: "06:15", daysOfWeek: [1, 2, 3, 4, 5, 6, 7], enabled: true });
	const [busy, setBusy] = useState(false);
	const [error, setError] = useState("");
	function change<K extends keyof DeviceScheduleInput>(key: K, value: DeviceScheduleInput[K]) {
		setForm(previous => ({ ...previous, [key]: value }));
		setError("");
	}
	async function submit(event: FormEvent<HTMLFormElement>) {
		event.preventDefault();
		if (busy) return;
		if (!form.name.trim() || !form.deviceId || !form.daysOfWeek.length || form.startTime === form.endTime) {
			setError("Nhập tên, chọn thiết bị và ít nhất một ngày. Giờ bật phải khác giờ tắt."); return;
		}
		setBusy(true); setError("");
		try {
			const body = { ...form, name: form.name.trim(), daysOfWeek: [...form.daysOfWeek].sort() };
			if (schedule) await services.deviceSchedules.update(schedule.id, body);
			else await services.deviceSchedules.create(body);
			onSaved();
		} catch (reason) {
			setError(reason instanceof Error ? reason.message : "Không thể lưu lịch. Vui lòng thử lại.");
		} finally { setBusy(false); }
	}
	return (
		<Dialog title={schedule ? "Chỉnh sửa lịch tưới" : "Tạo lịch tưới mới"} description="Giờ Việt Nam · UTC+7. Lịch được thực thi trên server." wide showCloseButton busy={busy} onClose={() => { if (!busy) onClose(); }}>
			<form className="c-form schedule-form" onSubmit={submit} aria-busy={busy}>
				<fieldset disabled={busy}>
					<label>Tên lịch<input name="scheduleName" value={form.name} maxLength={100} required placeholder="Tưới vườn buổi sáng" onChange={e => change("name", e.target.value)} /></label>
					<label>Thiết bị điều khiển<select name="deviceId" required value={form.deviceId} disabled={Boolean(schedule)} onChange={e => change("deviceId", e.target.value)}><option value="">Chọn máy bơm / van tưới</option>{devices.map(device => <option key={device.id} value={device.id}>{device.name}{device.status === "INACTIVE" ? " (ngừng hoạt động)" : ""}</option>)}</select></label>
					<div className="schedule-form__times"><label>Giờ bật<input name="startTime" type="time" required step={60} value={form.startTime} onChange={e => change("startTime", e.target.value)} /></label><label>Giờ tắt<input name="endTime" type="time" required step={60} value={form.endTime} onChange={e => change("endTime", e.target.value)} /></label></div>
					{form.endTime < form.startTime && <p className="schedule-form__hint">Lịch qua đêm: tắt lúc {form.endTime} vào ngày hôm sau.</p>}
					<fieldset className="schedule-days"><legend>Lặp lại vào các ngày</legend><div>{weekdays.map((day, index) => <button type="button" key={day} aria-pressed={form.daysOfWeek.includes(index + 1)} onClick={() => change("daysOfWeek", form.daysOfWeek.includes(index + 1) ? form.daysOfWeek.filter(value => value !== index + 1) : [...form.daysOfWeek, index + 1])}>{day}</button>)}</div><button className="schedule-days__all" type="button" onClick={() => change("daysOfWeek", form.daysOfWeek.length === 7 ? [] : [1, 2, 3, 4, 5, 6, 7])}>{form.daysOfWeek.length === 7 ? "Bỏ chọn tất cả" : "Chọn mỗi ngày"}</button></fieldset>
					<label className="schedule-form__enable"><input type="checkbox" checked={form.enabled} onChange={e => change("enabled", e.target.checked)} /> Kích hoạt lịch sau khi lưu</label>
				</fieldset>
				<p className="schedule-form__hint">Thiết bị cần đúng một liên kết MQTT đầu ra để nhận lệnh. Ngày được chọn là ngày bắt đầu tưới.</p>
				{error && <p className="register-error" role="alert">{error}</p>}
				<div className="c-dialog__actions"><button className="c-button--secondary" type="button" disabled={busy} onClick={onClose}>Hủy</button><button className="c-button--primary" type="submit" disabled={busy}>{busy ? "Đang lưu…" : "Lưu lịch tưới"}</button></div>
			</form>
		</Dialog>
	);
}

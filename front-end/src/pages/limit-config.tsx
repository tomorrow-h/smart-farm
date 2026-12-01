import { useMemo, useState, type FormEvent } from "react";
import ServiceState from "@/components/feedback/service-state";
import { ThresholdEditor, thresholdParameters } from "@/components/limit-config/threshold-editor";
import { AutomationEditor } from "@/components/limit-config/automation-editor";
import { useLimitConfigData } from "@/hook/limit-config/use-limit-config-data";
import { useNotice } from "@/hook/use-notice";
import { useAuth } from "@/hook/auth-context";
import { hasPermission } from "@/lib/permissions";
import { services, type Threshold } from "@/api/client";
import "./limit-config.css";

export default function LimitConfig() {
	async function createThreshold(event: FormEvent<HTMLFormElement>) {
		event.preventDefault();
		if (!canEditRules) return;
		const minValue = Number(newMin);
		const maxValue = Number(newMax);
		if (!newDevice || !newMin.trim() || !newMax.trim() ||
			!Number.isFinite(minValue) || !Number.isFinite(maxValue) || minValue >= maxValue) {
			notice.error("Chọn thiết bị và nhập ngưỡng hợp lệ.");
			return;
		}
		if (loadIssues.devices || loadIssues.thresholds ||
			!availableSensors.some(device => device.id === newDevice)) {
			notice.error("Mỗi cảm biến chỉ được có một ngưỡng.");
			return;
		}

		setAdding(true);
		try {
			await services.thresholds.create({
				deviceId: newDevice,
				parameter: newParameter,
				minValue,
				maxValue,
			});
			await reload();
			setNewDevice("");
			notice.success("Đã tạo ngưỡng.");
		} catch (error) {
			notice.error(`Không tạo được ngưỡng: ${String(error)}`);
		} finally {
			setAdding(false);
		}
	}

	const notice = useNotice();
	const { user } = useAuth();
	const canEditRules = hasPermission(user?.role ?? null, "editRules");
	const {
		devices,
		thresholds,
		automations,
		loading,
		loadIssues,
		lastUpdated,
		reload,
	} = useLimitConfigData();
	const [adding, setAdding] = useState(false);
	const [filter, setFilter] = useState("");
	const [newDevice, setNewDevice] = useState("");
	const [newParameter, setNewParameter] = useState<Threshold["parameter"]>("TEMPERATURE");
	const [newMin, setNewMin] = useState("0");
	const [newMax, setNewMax] = useState("100");

	const devicesById = useMemo(() => new Map(devices.map(device => [device.id, device])), [devices]);
	const sensors = useMemo(() => devices.filter(device => device.deviceType === "SENSOR"), [devices]);
	const actuators = useMemo(() => devices.filter(device => device.deviceType === "ACTUATOR"), [devices]);
	const sortedRules = useMemo(() => [...thresholds].sort((a, b) => {
		const first = devicesById.get(a.deviceId)?.name ?? a.deviceId;
		const second = devicesById.get(b.deviceId)?.name ?? b.deviceId;
		return first.localeCompare(second);
	}), [thresholds, devicesById]);
	const visibleRules = sortedRules.filter(rule => {
		const name = devicesById.get(rule.deviceId)?.name ?? rule.deviceId;
		return `${name} ${rule.parameter}`.toLowerCase().includes(filter.toLowerCase());
	});
	const availableSensors = sensors.filter(device =>
		!thresholds.some(rule => rule.deviceId === device.id));
	const selectedNewDevice = availableSensors.some(device => device.id === newDevice) ? newDevice : "";

	if (loading) return <ServiceState loading />;

	return (
		<section className="limit-config">
			<header className="limit-config__heading">
				<div>
					<p className="dashboard-eyebrow">AN TOÀN & TỰ ĐỘNG HÓA</p>
					<h1>Cấu hình ngưỡng</h1>
					<p>Thiết lập giới hạn an toàn và tự động chăm sóc khu vườn.</p>
				</div>
				{lastUpdated && <span className="limit-config__secondary">Cập nhật {lastUpdated}</span>}
			</header>
			{Object.keys(loadIssues).length < 3 && (
				<section className="limit-config__metrics" aria-label="Safety overview">
					{!loadIssues.devices && (
						<div>
							<strong>{devices.length}</strong>
							<span>Thiết bị đã đăng ký</span>
						</div>
					)}
					{!loadIssues.thresholds && (
						<div>
							<strong>{thresholds.filter(rule => rule.active).length}</strong>
							<span>Ngưỡng đang áp dụng</span>
						</div>
					)}
					{!loadIssues.automations && (
						<div>
							<strong>{automations.filter(rule => rule.enabled).length}</strong>
							<span>Tự động hóa đang bật</span>
						</div>
					)}
				</section>
			)}
			<div className="limit-config__workspace">
				<div className="limit-config__column">
					{canEditRules && (
						<section className="limit-config__add" aria-label="Create threshold">
							<h2>Thêm ngưỡng</h2>
							<form onSubmit={createThreshold}>
								<label>
									Cảm biến
									<select
										required
										value={selectedNewDevice}
										disabled={
											adding || availableSensors.length === 0 ||
											Boolean(loadIssues.devices) || Boolean(loadIssues.thresholds)
										}
										onChange={event => setNewDevice(event.target.value)}
									>
										<option value="">Chọn cảm biến</option>
										{availableSensors.map(device => (
											<option key={device.id} value={device.id}>
												{device.name}
											</option>
										))}
									</select>
								</label>
								<label>
									Thông số
									<select
										value={newParameter}
										onChange={event => setNewParameter(event.target.value as Threshold["parameter"])}
									>
										{thresholdParameters.map(parameter => (
											<option key={parameter.key} value={parameter.key}>
												{parameter.label}
											</option>
										))}
									</select>
								</label>
								<label>
									Tối thiểu
									<input
										type="number"
										required
										step="any"
										value={newMin}
										onChange={event => setNewMin(event.target.value)}
									/>
								</label>
								<label>
									Tối đa
									<input
										type="number"
										required
										step="any"
										value={newMax}
										onChange={event => setNewMax(event.target.value)}
									/>
								</label>
								<button
									type="submit"
									disabled={
										adding || !selectedNewDevice ||
										Boolean(loadIssues.devices) || Boolean(loadIssues.thresholds)
									}
								>
									{adding ? "Đang tạo…" : "Thêm ngưỡng"}
								</button>
							</form>
						</section>
					)}
					<section className="limit-config__rules" aria-label="Ngưỡng cảm biến">
						<div className="limit-config__rules-toolbar">
							<h2>Ngưỡng cảm biến</h2>
							<label>
								Tìm thiết bị hoặc thông số
								<input
									type="search"
									value={filter}
									onChange={event => setFilter(event.target.value)}
									placeholder="Tìm ngưỡng cảm biến..."
								/>
							</label>
						</div>
						{visibleRules.map(rule => (
							<ThresholdEditor
								key={rule.id}
								threshold={rule}
								deviceName={devicesById.get(rule.deviceId)?.name ?? rule.deviceId}
								readOnly={!canEditRules}
								onSaved={reload}
							/>
						))}
						{!loadIssues.thresholds && visibleRules.length === 0 && (
							<p>{sortedRules.length ? "Không tìm thấy ngưỡng phù hợp." : "Chưa có ngưỡng. Thêm ngưỡng để giám sát cảm biến."}</p>
						)}
					</section>
				</div>
				<div className="limit-config__column">
					{canEditRules && (
						<section className="limit-config__add" aria-label="Create automation">
							<h2>Thêm tự động hóa</h2>
							{!loadIssues.automations && (
								<AutomationEditor
									thresholds={thresholds}
									automations={automations}
									actuators={actuators}
									devicesById={devicesById}
									onSaved={reload}
								/>
							)}
						</section>
					)}
					<section className="limit-config__automations" aria-label="Quy tắc tự động hóa">
						<h2>Quy tắc tự động hóa</h2>
						{!loadIssues.automations && (
							<>
								{automations.map(rule => (
									<AutomationEditor
										key={rule.id}
										value={rule}
										readOnly={!canEditRules}
										thresholds={thresholds}
										automations={automations}
										actuators={actuators}
										devicesById={devicesById}
										onSaved={reload}
									/>
								))}
								{automations.length === 0 && <p>Chưa có quy tắc tự động hóa.</p>}
							</>
						)}
					</section>
				</div>
			</div>
		</section>
	);
}

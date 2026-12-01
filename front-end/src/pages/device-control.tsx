import DeviceChart from "@/components/device-control/device-chart";
import { DeviceHeader } from "@/components/device-control/device-header";
import { DeviceControls } from "@/components/device-control/device-controls";
import { useDevicePower } from "@/hook/device-control/use-device-power";
import { useDeviceCatalog } from "@/hook/device-control/use-device-catalog";
import { useDeviceThresholds } from "@/hook/device-control/use-device-thresholds";
import { DeviceInformation } from "@/components/device-control/device-information";
import { DeviceMeasurements } from "@/components/device-control/device-measurements";
import { DeviceSidebar } from "@/components/device-control/device-sidebar";
import { DeviceFeeds } from "@/components/device-control/device-feeds";
import { DeviceActivity } from "@/components/device-control/device-activity";
import { ConfirmDialog } from "@/components/dialog/confirm-dialog";
import { useDeviceFeeds } from "@/hook/device-control/use-device-feeds";
import { useDeviceReadings } from "@/hook/device-control/use-device-readings";
import type { Device, DeviceCategory } from "@/components/device-control/types";
import { useEffect, useState, useMemo, useRef } from "react";
import { services } from "@/api/client";
import ServiceState from "@/components/feedback/service-state";
import { useSearchParams } from "react-router-dom";
import { useNotice } from "@/hook/use-notice";
import { useAuth } from "@/hook/auth-context";
import { hasPermission } from "@/lib/permissions";
import "./device-control.css";
import "/src/components/styles/helper/utils.css";
import "/src/components/styles/layout/global.css";
import "/src/components/styles/layout/dropdown.css";
import "/src/components/styles/layout/table.css";
import "/src/components/styles/layout/toggle.css";
import "/src/components/styles/form.css";

function DeviceControl() {
	function selectDevice(device: Device) {
		setRemoveConfirmId(null);
		setSelectedDeviceId(device.id);
		setSearchParams(previous => {
			const next = new URLSearchParams(previous);
			next.set("device", device.id);
			return next;
		}, { replace: true });
	}

	function toggleCategory(category: DeviceCategory) {
		setExpandedCategories((current) => ({ ...current, [category]: !current[category] }));
	}

	async function removeDevice() {
		const id = selectedDevice?.id;
		if (!canManageDevices || !id || removeConfirmId !== id || removingId || powerBusy) return;
		setRemovingId(id);
		try {
			await services.devices.remove(id);
			removeFromList(id);
			forgetDevice(id);
			setSelectedDeviceId(current => current === id ? "" : current);
			setSearchParams(previous => {
				const next = new URLSearchParams(previous);
				if (next.get("device") === id) next.delete("device");
				return next;
			}, { replace: true });
			appliedRequestedId.current = null;
			setRemoveConfirmId(null);
			notice.success("Đã xóa thiết bị.");
		} catch (reason) {
			const detail = reason instanceof Error ? reason.message : String(reason);
			notice.error(`Không thể xóa thiết bị: ${detail}`);
		} finally {
			setRemovingId(null);
		}
	}

	const notice = useNotice();
	const { user } = useAuth();
	const canManageDevices = hasPermission(user?.role ?? null, "manageDevices");
	const canSendPower = hasPermission(user?.role ?? null, "controlPower");
	const canEditRules = hasPermission(user?.role ?? null, "editRules");
	const {
		remoteDevices,
		categories,
		statuses,
		allDevices,
		loading,
		loadError,
		removeFromList,
	} = useDeviceCatalog();
	const [removeConfirmId, setRemoveConfirmId] = useState<string | null>(null);
	const [removingId, setRemovingId] = useState<string | null>(null);
	const [searchParams, setSearchParams] = useSearchParams();
	const requestedDeviceId = searchParams.get("device");
	const [selectedDeviceId, setSelectedDeviceId] = useState(requestedDeviceId ?? "");
	const appliedRequestedId = useRef<string | null>(null);
	const [expandedCategories, setExpandedCategories] = useState<Record<DeviceCategory, boolean>>({
		SENSOR: true,
		ACTUATOR: true,
	});

	const selectedDevice = allDevices.find(device => device.id === selectedDeviceId) ?? allDevices[0] ?? null;
	const selectedCategory = (Object.keys(categories) as DeviceCategory[]).find(key =>
		categories[key].devices.some(device => device.id === selectedDevice?.id));
	const selectedApiDevice = remoteDevices.find(device =>
		(device.id || device.deviceId || device.deviceCode) === selectedDevice?.id);
	const selectedStatus = selectedDevice ? statuses.get(selectedDevice.id) : undefined;

	const {
		deviceFeeds,
		feedsForDeviceId,
		feedError,
		feedsLoading,
		feedToRemove,
		removingFeedId,
		feedRemoveError,
		feedRemoveSuccess,
		requestFeedRemoval,
		confirmFeedRemoval,
		cancelFeedRemoval,
		refreshFeeds,
	} = useDeviceFeeds(selectedDevice?.id);

	const isActuator = selectedDevice?.type === "ACTUATOR";
	const hasCommandFeed = feedsForDeviceId === selectedDevice?.id &&
		deviceFeeds.filter(feed => feed.direction === "OUTPUT").length === 1;
	const canControlPower = canSendPower && isActuator &&
		selectedStatus !== "INACTIVE" && hasCommandFeed;
	const {
		isDeviceOn,
		powerBusy,
		requestedPower,
		history,
		historyError,
		toggleDevicePower,
		forgetDevice,
	} = useDevicePower(selectedDevice?.id, canControlPower);

	const {
		latestReading,
		readingsForId,
		savedReadings,
		readingByParameter,
		selectedParameter,
		setSelectedParameter,
		readingError,
	} = useDeviceReadings(selectedDevice?.id);

	const inputParameters = useMemo(() => {
		if (feedsForDeviceId !== selectedDevice?.id) return [];
		return [...new Set(deviceFeeds
			.filter(feed => feed.direction === "INPUT")
			.map(feed => feed.parameter)
			.filter((parameter): parameter is string => Boolean(parameter))
			.map(parameter => parameter.toUpperCase()))];
	}, [deviceFeeds, feedsForDeviceId, selectedDevice?.id]);
	const readingsReady = readingsForId === selectedDevice?.id;
	const activeParameter = selectedParameter && (inputParameters.length === 0 || inputParameters.includes(selectedParameter))
		? selectedParameter : inputParameters[0] ?? (readingsReady ? latestReading?.parameter.toUpperCase() : undefined) ?? "";
	const activeReading = readingsReady
		? readingByParameter[activeParameter] ?? (inputParameters.length === 0 ? latestReading : null) : null;
	const chartReadings = useMemo(() => (readingsReady ? savedReadings : [])
		.filter(item => item.parameter.toUpperCase() === activeParameter)
		.sort((a, b) => a.recordedAt.localeCompare(b.recordedAt))
		.map(item => ({ time: new Date(item.recordedAt).toLocaleString(), value: Number(item.value) }))
		.filter(item => Number.isFinite(item.value)), [savedReadings, activeParameter, readingsReady]);

	const { selectedThreshold, setpointInput, setSetpointInput, saveThreshold } = useDeviceThresholds(
		selectedDevice?.id,
		activeParameter,
	);

	const showChart = !isActuator || inputParameters.length > 0 || chartReadings.length > 0;

	useEffect(() => {
		if (!remoteDevices.length) return;
		const deviceIds = remoteDevices.map(device =>
			device.id || device.deviceId || device.deviceCode);
		if (selectedDeviceId && deviceIds.includes(selectedDeviceId)) return;
		if (requestedDeviceId && deviceIds.includes(requestedDeviceId)) return;

		setSelectedDeviceId(deviceIds[0]);
	}, [remoteDevices, selectedDeviceId, requestedDeviceId]);

	useEffect(() => {
		const requestedDevice = allDevices.find((device) => device.id === requestedDeviceId);
		if (requestedDevice && appliedRequestedId.current !== requestedDeviceId) {
			appliedRequestedId.current = requestedDeviceId;
			setSelectedDeviceId(requestedDevice.id);

			const requestedCategory = (Object.keys(categories) as DeviceCategory[]).find((category) =>
				categories[category].devices.some((device) => device.id === requestedDevice.id)
			);
			if (requestedCategory) {
				setExpandedCategories((current) => ({ ...current, [requestedCategory]: true }));
			}
		}
	}, [requestedDeviceId, allDevices, categories]);
	useEffect(() => {
		if (selectedCategory) setExpandedCategories(previous =>
			previous[selectedCategory] ? previous : { ...previous, [selectedCategory]: true });
	}, [selectedCategory]);

	useEffect(() => {
		if (feedError) notice.error(feedError);
	}, [feedError, notice]);
	useEffect(() => {
		if (feedRemoveError) notice.error(feedRemoveError);
	}, [feedRemoveError, notice]);
	useEffect(() => {
		if (feedRemoveSuccess) notice.success(feedRemoveSuccess);
	}, [feedRemoveSuccess, notice]);
	useEffect(() => {
		if (readingError) notice.error(readingError);
	}, [readingError, notice]);
	useEffect(() => {
		if (historyError) notice.error(historyError);
	}, [historyError, notice]);

	if (loading) return <ServiceState loading />;
	if (loadError) return <ServiceState error={loadError} />;
	if (!selectedDevice) return <ServiceState empty title="Chưa có thiết bị được đăng ký" />;
	return (
		<section className="device-workspace">
			<header className="device-workspace__heading"><p className="dashboard-eyebrow">GIÁM SÁT & ĐIỀU KHIỂN</p><h1>Điều khiển thiết bị</h1><p>Chọn thiết bị để xem dữ liệu, cấu hình và gửi lệnh điều khiển.</p></header>
		<div className="c-control">
			<DeviceSidebar
				categories={categories}
				statuses={statuses}
				expanded={expandedCategories}
				selectedId={selectedDevice.id}
				onSelect={selectDevice}
				onToggle={toggleCategory}
			/>

			<div className="c-control__main">
				<DeviceHeader
					device={selectedDevice}
					apiDevice={selectedApiDevice}
					status={selectedStatus}
					isActuator={isActuator}
					isOn={isDeviceOn}
					canControl={canControlPower}
					allowPower={canSendPower}
					allowRemove={canManageDevices}
					powerBusy={powerBusy}
					removing={Boolean(removingId)}
					onPowerChange={() => void toggleDevicePower()}
					onRemove={() => setRemoveConfirmId(selectedDevice.id)}
				/>

				{canManageDevices && removeConfirmId === selectedDevice.id && (
					<ConfirmDialog
						title="Xóa thiết bị?"
						description={<>Xóa <strong>{selectedDevice.name}</strong>? Không thể hoàn tác.</>}
						confirmLabel="Xóa thiết bị"
						busyLabel="Đang xóa..."
						confirmDisabled={powerBusy}
						busy={Boolean(removingId)}
						tone="danger"
						onCancel={() => setRemoveConfirmId(null)}
						onConfirm={() => void removeDevice()}
					/>
				)}

				<div className="c-control__container">
					<DeviceInformation
						device={selectedDevice}
						apiDevice={selectedApiDevice}
						status={selectedStatus}
					/>
					<DeviceMeasurements
						isActuator={isActuator}
						feedsReady={feedsForDeviceId === selectedDevice.id}
						inputParameters={inputParameters}
						activeReading={activeReading}
						activeParameter={activeParameter}
						readingsReady={readingsReady}
						readingError={readingError}
						selectedThreshold={selectedThreshold}
						onParameterChange={setSelectedParameter}
					/>

					<DeviceControls
						isActuator={isActuator}
						isOn={isDeviceOn}
						canControl={canControlPower}
						allowPower={canSendPower}
						allowThresholdEdit={canEditRules}
						powerBusy={powerBusy}
						removing={Boolean(removingId)}
						status={selectedStatus}
						feedsLoading={feedsLoading}
						lastCommand={requestedPower[selectedDevice.id]}
						threshold={selectedThreshold}
						setpoint={setpointInput}
						onPowerChange={() => void toggleDevicePower()}
						onSetpointChange={setSetpointInput}
						onSaveThreshold={saveThreshold}
					/>

				</div>

				<DeviceFeeds
					deviceId={selectedDevice.id}
					feeds={deviceFeeds}
					feedsForDeviceId={feedsForDeviceId}
					readingByParameter={readingByParameter}
					loading={feedsLoading}
					removingFeedId={removingFeedId}
					canManage={canManageDevices}
					onRefresh={refreshFeeds}
					onRequestRemove={requestFeedRemoval}
				/>

				{canManageDevices && feedToRemove?.deviceId === selectedDevice.id && (
					<ConfirmDialog
						title="Xóa liên kết MQTT?"
						description={<>Xóa <strong>{feedToRemove.feedKey}</strong> khỏi <strong>{selectedDevice.name}</strong>?</>}
						confirmLabel="Xóa liên kết"
						busyLabel="Đang xóa..."
						busy={Boolean(removingFeedId)}
						tone="danger"
						onCancel={cancelFeedRemoval}
						onConfirm={() => void confirmFeedRemoval()}
					/>
				)}

				{showChart && (
					<section className="c-control__chart-section" aria-label="Lịch sử đo lường">
						<div className="c-control__section-heading">
							<h2>Lịch sử đo lường</h2>
							<span>{activeParameter ? activeParameter.replaceAll("_", " ") : "Dữ liệu cảm biến"}</span>
						</div>
						{chartReadings.length > 0 ? (
							<DeviceChart
								dataset={chartReadings}
								setpoint={selectedThreshold?.maxValue}
								unit={activeReading?.unit}
								device={`${selectedDevice.name}${activeParameter ? ` · ${activeParameter}` : ""}`}
							/>
						) : (
							<div className="c-control__chart-empty">
								Chưa có dữ liệu đo. Biểu đồ sẽ hiển thị khi nhận được tín hiệu từ cảm biến.
							</div>
						)}
					</section>
				)}

				<DeviceActivity history={history} />
			</div>
		</div>
		</section>
	);
}

export default DeviceControl;

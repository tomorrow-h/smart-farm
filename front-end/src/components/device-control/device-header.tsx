import type { Device as ApiDevice } from "@/api/client";
import type { Device } from "./types";
import { WorkItemIcon } from "./icons";
import { statusLabel } from "./types";
import { Link } from "react-router-dom";

type Props = {
	device: Device;
	apiDevice: ApiDevice | undefined;
	status: ApiDevice["status"] | undefined;
	isActuator: boolean;
	isOn: boolean;
	canControl: boolean;
	allowPower: boolean;
	allowRemove: boolean;
	powerBusy: boolean;
	removing: boolean;
	onPowerChange: () => void;
	onRemove: () => void;
};

export function DeviceHeader({
	device,
	apiDevice,
	status,
	isActuator,
	isOn,
	canControl,
	allowPower,
	allowRemove,
	powerBusy,
	removing,
	onPowerChange,
	onRemove,
}: Props) {
	return (
		<header className="c-control__head">
			<div className="c-control__head-details">
				<span className="c-control__head-icon" aria-hidden="true">
					<WorkItemIcon className="c-control__icon" />
				</span>
				<div className="c-control__head-text">
					<div className="c-control__device-heading">
						<h2 className="c-device__name">{device.name}</h2>
						<span className={`c-control__status-pill${status === "ONLINE" ? " c-control__status-pill--online" : ""}`}>
							<span className="c-control__status-dot" aria-hidden="true" />
							{status ? statusLabel[status] : "Chưa xác định"}
						</span>
					</div>
					<p className="c-device__description">
						{device.description || `Mã thiết bị: ${apiDevice?.deviceCode || device.id}`}
					</p>
				</div>
			</div>
			<div className="c-control__control">
				{isActuator && <Link className="iot-detail" to={`/device-schedules?device=${encodeURIComponent(device.id)}`}>Lịch bật / tắt ↗</Link>}
				{isActuator && allowPower && (
					<button
						type="button"
						className="c-control__button--large"
						onClick={onPowerChange}
						disabled={!canControl || powerBusy || removing}
					>
						{powerBusy ? "Đang gửi…" : isOn ? "Gửi lệnh TẮT" : "Gửi lệnh BẬT"}
					</button>
				)}
				{allowRemove && (
					<button
						type="button"
						className="c-control__remove-button"
						onClick={onRemove}
						title="Xóa thiết bị"
						disabled={removing || powerBusy}
					>
						Xóa thiết bị
					</button>
				)}
			</div>
		</header>
	);
}

import type { Device as ApiDevice } from "@/api/client";
import { InfoIcon } from "./icons";
import { statusLabel, type Device } from "./types";

type Props = {
	device: Device;
	apiDevice: ApiDevice | undefined;
	status: ApiDevice["status"] | undefined;
};

export function DeviceInformation({ device, apiDevice, status }: Props) {
	return (
		<div className="c-control__display">
			<div className="c-display__head">
				<InfoIcon className="c-display__icon" />
				<span className="c-display__title">Thông tin thiết bị</span>
			</div>
			<table className="l-table c-display__content">
				<tbody>
					<tr>
						<th>Loại</th>
						<td>{device.type === "SENSOR" ? "Cảm biến" : "Thiết bị điều khiển"}</td>
					</tr>
					<tr>
						<th>ID</th>
						<td>{device.id}</td>
					</tr>
					{device.location && (
						<tr>
							<th>Khu vườn</th>
							<td>{device.location}</td>
						</tr>
					)}
					{device.description && (
						<tr>
							<th>Mô tả</th>
							<td>{device.description}</td>
						</tr>
					)}
					{status && (
						<tr>
							<th>Trạng thái kết nối</th>
							<td>{statusLabel[status]}</td>
						</tr>
					)}
					<tr>
						<th>Tín hiệu gần nhất</th>
						<td>
							{apiDevice?.lastSeenAt
								? new Date(apiDevice.lastSeenAt).toLocaleString()
								: "Chưa nhận được tín hiệu"}
						</td>
					</tr>
					{device.lastUpdated && (
						<tr>
							<th>Cập nhật gần nhất</th>
							<td>{new Date(device.lastUpdated).toLocaleString()}</td>
						</tr>
					)}
				</tbody>
			</table>
		</div>
	);
}

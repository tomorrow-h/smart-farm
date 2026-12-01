import type { DeviceRecord } from "./types";

type Props = {
	history: DeviceRecord[];
};

export function DeviceActivity({ history }: Props) {
	return (
		<section className="c-control__records">
			<div className="c-control__section-heading">
				<h2>Hoạt động gần đây</h2>
				<span>Sensor events and control commands</span>
			</div>
			<div className="c-control__records-scroll">
				<table className="l-table c-device__records">
					<thead>
						<tr>
							<th>Thời gian</th>
							<th>Người dùng</th>
							<th>Thao tác</th>
							<th>Giá trị</th>
							<th>Trạng thái</th>
						</tr>
					</thead>
					<tbody>
						{history.map((log) => (
							<tr key={log.id}>
								<td className="l-table__data">{log.time ? new Date(log.time).toLocaleString() : "—"}</td>
								<td className="l-table__data">{log.actor}</td>
								<td className="l-table__data">{log.action}</td>
								<td className="l-table__data">{log.value}</td>
								<td className="l-table__data">{log.status}</td>
							</tr>
						))}
						{history.length === 0 && (
							<tr>
								<td colSpan={5} className="l-table__data">
									No sensor measurements or user commands recorded for this device yet.
								</td>
							</tr>
						)}
					</tbody>
				</table>
			</div>
		</section>
	);
}

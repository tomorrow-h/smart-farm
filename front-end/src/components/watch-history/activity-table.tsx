import type { HistoryActivity } from "@/lib/history";

type Props = {
	activities: HistoryActivity[];
	onOpenDevice: (deviceId: string) => void;
};

const activityLabels: Record<HistoryActivity["activity"], string> = {
	Power: "Điều khiển",
	Setpoint: "Cài đặt",
	Sensor: "Cảm biến",
	Alert: "Cảnh báo",
};

function readableTime(value: string): string {
	const date = new Date(value);
	return Number.isNaN(date.getTime())
		? value
		: date.toLocaleString("vi-VN", { dateStyle: "short", timeStyle: "short" });
}

export function ActivityTable({ activities, onOpenDevice }: Props) {
	return (
		<section className="c-timeline">
			<table className="c-timeline__table">
				<thead>
					<tr>
						<th scope="col">Thiết bị</th>
						<th scope="col">Hoạt động</th>
						<th scope="col">Thao tác</th>
					</tr>
				</thead>
				<tbody>
					{activities.length === 0 && (
						<tr>
							<td className="c-timeline__empty" colSpan={3}>Chưa có hoạt động.</td>
						</tr>
					)}
					{activities.map(activity => (
						<tr key={activity.id}>
							<td>
								<div className="c-timeline__device">{activity.device}</div>
								<time className="c-timeline__time" dateTime={activity.time}>
									{readableTime(activity.time)}
								</time>
							</td>
							<td>
								<div className="c-timeline__content">{activity.content}</div>
								<div className="c-timeline__details">
									<span className={`c-timeline__activity c-timeline__activity--${activity.activity.toLowerCase()}`}>
										{activityLabels[activity.activity]}
									</span>
									{activity.actor !== "Device (MQTT)" && (
										<span className="c-timeline__actor">{activity.actor}</span>
									)}
								</div>
							</td>
							<td className="c-timeline__action">
								<button
									type="button"
									className="c-button--secondary c-timeline__control"
									disabled={!activity.deviceId}
									aria-label={`Mở điều khiển ${activity.device}`}
									onClick={() => onOpenDevice(activity.deviceId)}
								>
									Mở
								</button>
							</td>
						</tr>
					))}
				</tbody>
			</table>
		</section>
	);
}

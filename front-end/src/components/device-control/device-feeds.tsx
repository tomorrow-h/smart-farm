import { Link } from "react-router-dom";
import type { DeviceFeed, SensorReading } from "@/api/client";

type Props = {
	deviceId: string;
	feeds: DeviceFeed[];
	feedsForDeviceId: string | null;
	readingByParameter: Record<string, SensorReading>;
	loading: boolean;
	removingFeedId: string | null;
	canManage: boolean;
	onRefresh: () => void;
	onRequestRemove: (feed: DeviceFeed) => void;
};

export function DeviceFeeds({
	deviceId,
	feeds,
	feedsForDeviceId,
	readingByParameter,
	loading,
	removingFeedId,
	canManage,
	onRefresh,
	onRequestRemove,
}: Props) {
	return (
		<section className="c-control__feeds" aria-labelledby="c-control-feeds-title">
			<div className="c-control__feeds-heading">
				<h2 id="c-control-feeds-title">MQTT feeds</h2>
				{canManage && (
					<Link to={`/iot-management/register-devices?device=${encodeURIComponent(deviceId)}`}>
						Thêm feed
					</Link>
				)}
				<button type="button" onClick={onRefresh} disabled={loading}>
					{loading ? "Đang tải…" : "Làm mới"}
				</button>
			</div>

			{loading && <p className="c-control__feeds-empty" role="status">Đang tải MQTT feeds…</p>}

			{!loading && feedsForDeviceId === deviceId && feeds.length === 0 && (
				<p className="c-control__feeds-empty">
					Chưa có MQTT feed.
				</p>
			)}

			{!loading && feedsForDeviceId === deviceId && feeds.length > 0 && (
				<div className="c-control__feeds-scroll">
					<table className="c-control__feeds-table">
						<thead>
							<tr>
								<th>Nhóm</th>
								<th>Feed key</th>
								<th>Hướng</th>
								<th>Thông số</th>
								<th>Đơn vị</th>
								<th>Giá trị mới nhất</th>
								{canManage && <th>Thao tác</th>}
							</tr>
						</thead>
						<tbody>
							{feeds.map((feed) => {
								const reading = feed.parameter
									? readingByParameter[feed.parameter.toUpperCase()]
									: undefined;
								const latestValue = feed.direction === "OUTPUT"
									? "Lệnh điều khiển"
									: reading
										? `${reading.value} ${reading.unit ?? ""}`.trim()
										: "Chưa có dữ liệu";

								return (
									<tr key={feed.id}>
										<td>{feed.groupKey}</td>
										<td><code>{feed.feedKey}</code></td>
										<td>{feed.direction}</td>
										<td>{feed.parameter ?? feed.commandType ?? "—"}</td>
										<td>{reading?.unit ?? "—"}</td>
										<td>{latestValue}</td>
										{canManage && (
											<td>
												<button
													type="button"
													className="c-control__feed-remove-button"
													title={`Xóa liên kết MQTT ${feed.feedKey}`}
													disabled={Boolean(removingFeedId) || !feed.id}
													onClick={() => onRequestRemove(feed)}
												>
													Xóa feed
												</button>
											</td>
										)}
									</tr>
								);
							})}
						</tbody>
					</table>
				</div>
			)}

		</section>
	);
}

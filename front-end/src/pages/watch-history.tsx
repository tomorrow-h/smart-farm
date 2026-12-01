import { useMemo, useState } from "react";
import { useNavigate } from "react-router-dom";
import { ActivityTable } from "@/components/watch-history/activity-table";
import ServiceState from "@/components/feedback/service-state";
import { useActivityHistory } from "@/hook/watch-history/use-activity-history";
import { useNotice } from "@/hook/use-notice";
import "@/components/styles/button.css";
import "./watch-history.css";

function WatchHistory() {
	function exportCsv() {
		const escapeCsv = (value: string) => `"${value.replaceAll('"', '""')}"`;
		const rows = [
			["Time", "Device", "Actor", "Activity", "Content", "Status"],
			...visibleActivities.map(({ time, device, actor, activity, content, status }) => [
				time, device, actor, activity, content, status,
			]),
		];
		const csv = `\uFEFF${rows.map(row => row.map(escapeCsv).join(",")).join("\r\n")}`;
		const url = URL.createObjectURL(new Blob([csv], { type: "text/csv;charset=utf-8;" }));
		const link = document.createElement("a");
		link.href = url;
		link.download = "activity-history.csv";
		link.click();
		URL.revokeObjectURL(url);
	}

	function resetFilters() {
		setSearch("");
		setDeviceFilter("all");
		setActivityFilter("all");
		setStatusFilter("all");
	}

	function openDevice(deviceId: string) {
		navigate(`/device-control?device=${encodeURIComponent(deviceId)}`);
	}

	function handleRefresh() {
		void refresh().catch(reason => notice.error(String(reason)));
	}

	const navigate = useNavigate();
	const notice = useNotice();
	const { activities, loading, error, lastUpdated, refresh } = useActivityHistory();
	const [filtersOpen, setFiltersOpen] = useState(false);
	const [search, setSearch] = useState("");
	const [deviceFilter, setDeviceFilter] = useState("all");
	const [activityFilter, setActivityFilter] = useState("all");
	const [statusFilter, setStatusFilter] = useState("all");

	const deviceOptions = useMemo(
		() => [...new Set(activities.map(activity => activity.device))].filter(name => name !== "—"),
		[activities],
	);
	const visibleActivities = useMemo(() => {
		const query = search.trim().toLocaleLowerCase();
		return activities.filter(activity => {
			const details = `${activity.device} ${activity.actor} ${activity.content} ${activity.activity}`;
			return (!query || details.toLocaleLowerCase().includes(query))
				&& (deviceFilter === "all" || activity.device === deviceFilter)
				&& (activityFilter === "all" || activity.activity === activityFilter)
				&& (statusFilter === "all" || activity.status === statusFilter);
		});
	}, [activities, search, deviceFilter, activityFilter, statusFilter]);

	if (loading) return <ServiceState loading />;
	if (error) return <ServiceState error={error} />;

	return (
		<div className="c-history">
			<header className="c-history__header">
				<h1>Lịch sử hoạt động</h1>
				<div className="c-history__toolbar">
					<button type="button" className="c-button--secondary" onClick={handleRefresh}>
						Làm mới
					</button>
					<button
						type="button"
						className="c-button--secondary"
						onClick={exportCsv}
						disabled={visibleActivities.length === 0}
					>
						Xuất CSV
					</button>
					<button
						type="button"
						className="c-button--secondary"
						aria-expanded={filtersOpen}
						onClick={() => setFiltersOpen(open => !open)}
					>
						Bộ lọc
					</button>
				</div>
			</header>

			<p className="c-history__updated">
				{lastUpdated ? `Cập nhật ${lastUpdated} · ` : ""}15 giây/lần · {visibleActivities.length} kết quả
			</p>

			{filtersOpen && (
				<section className="c-history__filters" aria-label="Lọc lịch sử hoạt động">
					<label className="c-history__filter-field c-history__filter-field--search">
						Tìm kiếm
						<input
							type="search"
							value={search}
							onChange={event => setSearch(event.target.value)}
							placeholder="Thiết bị, người dùng, nội dung..."
						/>
					</label>
					<label className="c-history__filter-field">
						Thiết bị
						<select value={deviceFilter} onChange={event => setDeviceFilter(event.target.value)}>
							<option value="all">Tất cả thiết bị</option>
							{deviceOptions.map(name => (
								<option key={name} value={name}>{name}</option>
							))}
						</select>
					</label>
					<label className="c-history__filter-field">
						Hoạt động
						<select value={activityFilter} onChange={event => setActivityFilter(event.target.value)}>
							<option value="all">Tất cả hoạt động</option>
							<option>Power</option>
							<option>Setpoint</option>
							<option>Sensor</option>
							<option>Alert</option>
						</select>
					</label>
					<label className="c-history__filter-field">
						Trạng thái
						<select value={statusFilter} onChange={event => setStatusFilter(event.target.value)}>
							<option value="all">Tất cả</option>
							<option>Recorded</option>
						</select>
					</label>
					<button type="button" className="c-button--secondary" onClick={resetFilters}>
						Xóa lọc
					</button>
				</section>
			)}

			<ActivityTable activities={visibleActivities} onOpenDevice={openDevice} />
		</div>
	);
}

export default WatchHistory;

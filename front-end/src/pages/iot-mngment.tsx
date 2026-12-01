import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { asList, services, type Device } from "@/api/client";
import { DeviceList } from "@/components/iot-management/device-list";
import ServiceState from "@/components/feedback/service-state";
import { useAuth } from "@/hook/auth-context";
import { hasPermission } from "@/lib/permissions";
import "./iot-mngment.css";

function IotManagement() {
	const navigate = useNavigate();
	const { user } = useAuth();
	const canManageDevices = hasPermission(user?.role ?? null, "manageDevices");
	const [devices, setDevices] = useState<Device[]>([]);
	const [error, setError] = useState<unknown>(null);
	const [loading, setLoading] = useState(true);

	const onlineCount = devices.filter(device => device.status === "ONLINE").length;
	const offlineCount = devices.filter(device => device.status === "OFFLINE").length;
	const errorCount = devices.filter(device => device.status === "ERROR").length;
	const onlinePercentage = devices.length
		? Math.round(onlineCount / devices.length * 100)
		: 0;

	useEffect(() => {
		let active = true;

		services.devices.list()
			.then(result => {
				if (active) setDevices(asList(result));
			})
			.catch(reason => {
				if (active) setError(String(reason));
			})
			.finally(() => {
				if (active) setLoading(false);
			});

		return () => {
			active = false;
		};
	}, []);

	if (loading) return <ServiceState loading />;
	if (error) return <ServiceState error={error} />;

	return (
		<div className="iot-mngment">
			<header className="iot-mngment__heading">
				<div><p className="dashboard-eyebrow">HỆ THỐNG AGRIPULSE</p><h1>Thiết bị IoT</h1><p>Theo dõi kết nối và quản lý thiết bị trong khu vườn của bạn.</p></div>
			{canManageDevices && (
				<div className="action-options">
					<button
						className="general"
						onClick={() => navigate("./register-devices")}
					>
						+ Đăng kí thiết bị
					</button>
				</div>
			)}
			</header>
			<div className="info-region">
				<div className="report-summary">
					<div className="nr-devices">
						<span className="name">Tổng số thiết bị</span>
						<span className="current">{devices.length}</span>
						<span className="cmp">Dữ liệu hiện tại</span>
					</div>
					<div className="nr-online">
						<span className="name">Đang kết nối</span>
						<span className="current">{onlineCount}</span>
						<span className="cmp">{onlinePercentage}% kết nối</span>
					</div>
					<div className="nr-offline">
						<span className="name">Mất kết nối</span>
						<span className="current">{offlineCount}</span>
						<span className="cmp">Cần kiểm tra</span>
					</div>
					<div className="alert-config">
						<span className="name">Cảnh báo cấu hình</span>
						<span className="current">{errorCount}</span>
						<span className="cmp">Thiết bị này cần cập nhật</span>
					</div>
				</div>
				<DeviceList devices={devices} />
			</div>
		</div>
	);
}

export default IotManagement;

import { NavLink } from "react-router-dom";
import { HistoryIcon, LimitIcon, DeviceIcon, IoTIcon, AccountIcon } from "@/assets/icon";
import { useAuth } from "@/hook/auth-context";
import { hasPermission } from "@/lib/permissions";
import "@/components/styles/helper/margin-padding.css";
import "@/components/styles/helper/utils.css";
import "@/components/styles/layout/global.css";
import "./sidebar.css";

function anchorClass({ isActive }: { isActive: boolean }) {
	return isActive
		? "c-anchor-list__anchor is-active-anchor"
		: "c-anchor-list__anchor";
}

function Sidebar() {
	const { user } = useAuth();

	return (
		<aside className="c-navigation">
			<NavLink to="/" className="c-navigation__header">
				<img src="/favicon-32x32.png" className="c-navigation__logo" alt="" />
				<span className="l-name-tag">
					<span className="c-navigation__headname">AgriPulse</span>
					<span className="c-navigation__headname--sub">
						Smart farming workspace
					</span>
				</span>
			</NavLink>
			<nav aria-label="Điều hướng chính" className="h-disable-list-style c-anchor-list h-font-size-16">
				<span className="c-navigation__section">KHÔNG GIAN QUẢN LÝ</span>
				<NavLink className={anchorClass} to="/watch-history">
					<HistoryIcon className="c-anchor__anchor-icon" />
					Lịch sử đo lường
				</NavLink>
				<NavLink className={anchorClass} to="/alerts">
					<svg className="c-anchor__anchor-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.6" aria-hidden="true"><path d="M12 3 2 20h20L12 3Z" /><path d="M12 9v5m0 2v1" /></svg>
					Cảnh báo
				</NavLink>
				{hasPermission(user?.role ?? null, "editRules") && (
					<NavLink className={anchorClass} to="/limit-config">
						<LimitIcon className="c-anchor__anchor-icon" />
						Cấu hình ngưỡng
					</NavLink>
				)}
				<NavLink className={anchorClass} to="/device-control">
					<DeviceIcon className="c-anchor__anchor-icon" />
					Điều khiển thiết bị
				</NavLink>
				<NavLink className={anchorClass} to="/iot-management">
					<IoTIcon className="c-anchor__anchor-icon" />
					Thiết bị IoT
				</NavLink>
				<NavLink className={anchorClass} to="/device-schedules">
					<svg className="c-anchor__anchor-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.6" aria-hidden="true"><circle cx="12" cy="12" r="9" /><path d="M12 7v5l3 2" /></svg>
					Lịch tưới tự động
				</NavLink>
				{hasPermission(user?.role ?? null, "manageAccounts") && (
					<NavLink className={anchorClass} to="/acc-mngmnt">
						<AccountIcon className="c-anchor__anchor-icon" />
						Quản lý tài khoản
					</NavLink>
				)}
			</nav>
			<div className="c-navigation__footer"><span>✳</span><div><strong>Connected to nature.</strong><small>AgriPulse IoT Platform</small></div></div>
		</aside>
	);
}

export default Sidebar;

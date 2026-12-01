import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { useAuth } from "@/hook/auth-context";
import { useNotice } from "@/hook/use-notice";
import { BrokerIcon } from "@/assets/icon";
import { NotificationBell } from "@/components/alerts/notification-bell";
import "./header.css";
import "@/components/styles/helper/margin-padding.css";
import "@/components/styles/layout/global.css";
import "@/components/styles/layout/dropdown.css";

function Broker() {
	return (
		<div className="c-header-area">
			<BrokerIcon className="c-header-area__icon" />
			<div className="l-name-tag">
				<span className="c-header-area__name">Broker:</span>
				<span className="h-font-size-16" title="MQTT connection is handled by the backend">
					Adafruit IO · via backend
				</span>
			</div>
		</div>
	);
}

function UserCard() {
	async function handleLogout() {
		if (loggingOut) return;

		setLoggingOut(true);
		try {
			await logout();
		} catch {
			notice.error("Không thể kết thúc phiên trên máy chủ. Bạn đã đăng xuất khỏi thiết bị này.");
		} finally {
			navigate("/", { replace: true });
		}
	}

	const { user, logout } = useAuth();
	const navigate = useNavigate();
	const notice = useNotice();
	const [loggingOut, setLoggingOut] = useState(false);

	return (
		<details className="c-user-card">
			<summary className="c-user-card__trigger" aria-label="Tài khoản">
				<div className="l-name-tag">
					<span title={user?.username ?? ""}>{user?.username || "Signed in"}</span>
					<span className="c-user-card__role">SmartFarm account</span>
				</div>
				<img className="c-user-card__icon" src="/favicon-16x16.png" alt="" />
			</summary>
			<div className="c-user-card__menu">
				<button
					type="button"
					className="c-user-card__logout"
					disabled={loggingOut}
					onClick={() => void handleLogout()}
				>
					{loggingOut ? "Đang đăng xuất..." : "Đăng xuất"}
				</button>
			</div>
		</details>
	);
}

function Header() {
	return (
		<div className="c-page-header">
			<Broker />
			<NotificationBell />
			<UserCard />
		</div>
	);
}

export default Header;

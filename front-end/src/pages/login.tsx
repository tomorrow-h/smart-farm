import { Link, useLocation, useNavigate } from "react-router-dom";
import { LoginForm } from "@/components/login/loginForm";
import { RegisterForm } from "@/components/login/register-form";
import { useAuth } from "@/hook/auth-context";
import { getRedirectPath } from "@/lib/util/path";
import "@/components/styles/form.css";
import "@/components/styles/button.css";
import "@/components/styles/heading.css";
import "@/components/styles/container.css";
import "@/pages/login.css";

function LoginPage() {
	async function handleLogin(username: string, password: string) {
		await login(username, password);
		navigate(getRedirectPath(from), { replace: true });
	}

	const { login } = useAuth();
	const navigate = useNavigate();
	const { state, pathname } = useLocation();
	const registering = pathname === "/register";
	const from = (state as { from?: unknown } | null)?.from;

	return (
		<main className="login-shell">
			<section className="login-story" aria-labelledby="login-story-title">
				<a className="login-brand" href="/"> <span className="login-brand__mark">✳</span> AgriPulse <span>SMART FARM</span></a>
				<div className="login-story__copy">
					<p className="login-eyebrow">GROW SMARTER. LIVE GREENER.</p>
					<h1 id="login-story-title">Chăm vườn thông minh.<br /><em>An tâm mỗi ngày.</em></h1>
					<p>Kết nối khu vườn của bạn. Theo dõi môi trường, điều khiển thiết bị và tự động hóa chăm sóc trên cùng một nền tảng.</p>
					<div className="login-features"><span>01 / Giám sát môi trường</span><span>02 / Điều khiển từ xa</span><span>03 / Tự động hóa</span></div>
				</div>
				<div className="login-story__footer"><span>AGRICULTURE, CONNECTED.</span><span>AgriPulse IoT Platform</span></div>
			</section>
			<section className="login-page">
				<div className="login-form-wrap">
					<p className="login-eyebrow">KHÔNG GIAN LÀM VIỆC CỦA BẠN</p>
					<h2>{registering ? "Tạo tài khoản mới" : "Chào mừng trở lại"}</h2>
					<p className="login-description">{registering ? "Bắt đầu hành trình chăm vườn cùng AgriPulse." : "Đăng nhập để chăm sóc khu vườn của bạn."}</p>
					{registering ? <RegisterForm /> : <LoginForm onLogin={handleLogin} />}
					<p className="login-help">
						{registering ? "Đã có tài khoản? " : "Chưa có tài khoản? "}
						<Link to={registering ? "/" : "/register"} state={state}>{registering ? "Đăng nhập" : "Đăng ký ngay"}</Link>
					</p>
				</div>
				<p className="login-copyright">AgriPulse · Smart farming, made simple.</p>
			</section>
		</main>
	);
}

export default LoginPage;

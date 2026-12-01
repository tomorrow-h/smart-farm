import { useState, type FormEvent } from "react";
import { useLocation, useNavigate } from "react-router-dom";
import { services } from "@/api/client";
import { useNotice } from "@/hook/use-notice";
import { validateCreateUser } from "@/lib/util/user";

export function RegisterForm() {
	const navigate = useNavigate();
	const { state } = useLocation();
	const notice = useNotice();
	const [busy, setBusy] = useState(false);
	const [error, setError] = useState("");
	const [form, setForm] = useState({ fullName: "", username: "", email: "", phone: "", password: "", confirmPassword: "" });
	function update(key: keyof typeof form, value: string) {
		setForm(current => ({ ...current, [key]: value }));
		setError("");
	}
	async function submit(event: FormEvent<HTMLFormElement>) {
		event.preventDefault();
		if (busy) return;
		const username = form.username.trim();
		const fullName = form.fullName.trim();
		const email = form.email.trim();
		const phone = form.phone.trim();
		const invalid = validateCreateUser(username, form.password, email)
			|| (!fullName ? "Vui lòng nhập họ và tên." : null)
			|| (phone && !/^\d{4,20}$/.test(phone) ? "Số điện thoại phải có 4–20 chữ số." : null)
			|| (form.password !== form.confirmPassword ? "Mật khẩu xác nhận chưa khớp." : null);
		if (invalid) { setError(invalid); return; }
		setBusy(true);
		setError("");
		try {
			await services.auth.register({ username, fullName, email, password: form.password, ...(phone ? { phone } : {}) });
			notice.success("Đăng ký thành công. Bạn có thể đăng nhập ngay.");
			navigate("/", { replace: true, state });
		} catch (reason) {
			setError(reason instanceof Error ? reason.message : "Không thể đăng ký. Vui lòng thử lại.");
		} finally { setBusy(false); }
	}
	return (
		<form className="c-form register-form" onSubmit={submit} aria-busy={busy}>
			<fieldset disabled={busy}>
				<label>Họ và tên<input name="fullName" autoComplete="name" required maxLength={100} value={form.fullName} onChange={e => update("fullName", e.target.value)} placeholder="Nguyễn Văn An" /></label>
				<label>Tên đăng nhập<input name="username" autoComplete="username" required minLength={3} maxLength={50} value={form.username} onChange={e => update("username", e.target.value)} placeholder="nguyenvanan" /></label>
				<label>Email<input name="email" type="email" autoComplete="email" required value={form.email} onChange={e => update("email", e.target.value)} placeholder="ban@example.com" /></label>
				<label>Số điện thoại <small>(không bắt buộc)</small><input name="phone" type="tel" autoComplete="tel" value={form.phone} onChange={e => update("phone", e.target.value)} placeholder="0901234567" /></label>
				<label>Mật khẩu<input name="password" type="password" autoComplete="new-password" required minLength={8} maxLength={50} aria-describedby="register-password-hint" value={form.password} onChange={e => update("password", e.target.value)} /></label>
				<p id="register-password-hint" className="register-hint">8–50 ký tự, gồm chữ hoa, chữ thường và số. Không dùng dấu hoặc ký tự đặc biệt.</p>
				<label>Xác nhận mật khẩu<input name="confirmPassword" type="password" autoComplete="new-password" required value={form.confirmPassword} onChange={e => update("confirmPassword", e.target.value)} /></label>
			</fieldset>
			{error && <p className="register-error" role="alert">{error}</p>}
			<button className="c-button--primary" disabled={busy} type="submit">{busy ? "Đang tạo tài khoản..." : "Tạo tài khoản →"}</button>
		</form>
	);
}

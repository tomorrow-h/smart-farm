import { useState, type FormEvent } from "react";
import { useNotice } from "@/hook/use-notice";

type Props = {
	onLogin: (username: string, password: string) => Promise<void>;
};

export function LoginForm({ onLogin }: Props) {
	async function handleSubmit(event: FormEvent<HTMLFormElement>) {
		event.preventDefault();
		setBusy(true);

		try {
			await onLogin(username, password);
		} catch (error) {
			notice.error(error instanceof Error ? error.message : String(error));
		} finally {
			setBusy(false);
		}
	}

	const notice = useNotice();
	const [username, setUsername] = useState("");
	const [password, setPassword] = useState("");
	const [busy, setBusy] = useState(false);

	return (
		<form className="c-form" onSubmit={handleSubmit}>
			<label htmlFor="username">
				<span>Tên đăng nhập</span>
				<input
					id="username"
					name="username"
					autoComplete="username"
					placeholder="Nhập tên đăng nhập"
					value={username}
					onChange={event => setUsername(event.target.value)}
					required
				/>
			</label>
			<label htmlFor="password">
				<span>Mật khẩu</span>
				<input
					id="password"
					name="password"
					type="password"
					autoComplete="current-password"
					placeholder="Nhập mật khẩu"
					value={password}
					onChange={event => setPassword(event.target.value)}
					required
				/>
			</label>
			<div className="c-container--form-actions">
				<button type="submit" disabled={busy} className="c-button--primary">
					{busy ? "Đang đăng nhập..." : "Đăng nhập →"}
				</button>
			</div>
		</form>
	);
}

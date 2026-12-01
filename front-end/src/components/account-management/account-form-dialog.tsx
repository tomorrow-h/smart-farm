import { useState, type FormEvent } from "react";
import { ApiError, services } from "@/api/client";
import { Dialog } from "@/components/dialog/dialog";
import { useNotice } from "@/hook/use-notice";
import { validateCreateUser, validateEmail } from "@/lib/util/user";
import { roleCode } from "./transform";
import type { Account, AccountForm, AccountRole } from "./types";

const emptyForm: AccountForm = {
	name: "",
	email: "",
	phone: "",
	role: "Người vận hành",
};

type Props = {
	account: Account | null;
	onClose: () => void;
	onSaved: (message: string) => Promise<void>;
};

export function AccountFormDialog({ account, onClose, onSaved }: Props) {
	async function handleSubmit(event: FormEvent<HTMLFormElement>) {
		event.preventDefault();
		if (submitting) return;
		const name = form.name.trim();
		const email = form.email.trim();
		const phone = form.phone.trim();
		const login = username.trim();

		if (!name) {
			notice.error("Vui lòng nhập họ và tên.");
			return;
		}
		if (editingId === null) {
			const validationError = validateCreateUser(login, password, email);
			if (validationError) {
				notice.error(validationError);
				return;
			}
		} else if (!validateEmail(email)) {
			notice.error("Email không đúng định dạng được backend hỗ trợ.");
			return;
		}

		if (phone && !/^\d{4,20}$/.test(phone)) {
			notice.error("Số điện thoại phải có từ 4 đến 20 chữ số.");
			return;
		}
		if (editingId !== null && account?.phone && !phone) {
			notice.error("API hiện tại không hỗ trợ xóa số điện thoại.");
			return;
		}

		setSubmitting(true);
		try {
			if (editingId === null) {
				await services.users.create({
					username: login,
					password,
					fullName: name,
					email,
					...(phone ? { phone } : {}),
					role: roleCode(form.role),
				});
			} else {
				await services.users.update(editingId, {
					fullName: name,
					email,
					...(phone ? { phone } : {}),
				});
				if (form.role !== account?.role) {
					await services.users.role(editingId, roleCode(form.role));
				}
			}
			await onSaved(editingId === null ? "Đã tạo tài khoản." : "Đã cập nhật tài khoản.");
		} catch (reason) {
			const message = reason instanceof Error ? reason.message : String(reason);
			const invalidRequest = reason instanceof ApiError && reason.statusCode === 400;
			notice.error(invalidRequest
				? "Thông tin không hợp lệ hoặc tài khoản đã tồn tại."
				: message);
		} finally {
			setSubmitting(false);
		}
	}

	function closeIfIdle() {
		if (!submitting) onClose();
	}

	const notice = useNotice();
	const editingId = account?.id ?? null;
	const [form, setForm] = useState<AccountForm>(account
		? {
			name: account.name ?? "",
			email: account.email ?? "",
			phone: account.phone ?? "",
			role: account.role,
		}
		: emptyForm);
	const [username, setUsername] = useState("");
	const [password, setPassword] = useState("");
	const [submitting, setSubmitting] = useState(false);

	return (
		<Dialog
			title={editingId === null ? "Thêm tài khoản" : "Chỉnh sửa tài khoản"}
			description="Nhập thông tin tài khoản."
			busy={submitting}
			wide
			showCloseButton
			onClose={closeIfIdle}
		>
			<form onSubmit={handleSubmit} className="c-form">
				{editingId === null && (
					<>
						<label>
							Tên đăng nhập
							<input
								value={username}
								onChange={(event) => setUsername(event.target.value)}
								required
								minLength={3}
								maxLength={50}
								autoComplete="off"
								placeholder="Ví dụ: nhanvien_01"
							/>
							<small className="account-management__field-hint">
								3–50 ký tự: chữ cái không dấu, số và dấu gạch dưới (_).
							</small>
						</label>
						<label>
							Mật khẩu
							<input
								value={password}
								onChange={(event) => setPassword(event.target.value)}
								type="password"
								required
								minLength={8}
								maxLength={50}
								autoComplete="new-password"
								aria-describedby="account-password-hint"
							/>
							<small
								className="account-management__field-hint"
								id="account-password-hint"
							>
								8–50 ký tự, phải có chữ hoa, chữ thường và số.
								Không dùng ký tự đặc biệt hoặc chữ có dấu.
							</small>
						</label>
					</>
				)}
				<label>
					Họ và tên
					<input
						value={form.name}
						onChange={(event) => {
							setForm({ ...form, name: event.target.value });
						}}
						required
						maxLength={100}
						placeholder="Nhập họ và tên"
					/>
				</label>
				<label>
					Email
					<input
						type="email"
						value={form.email}
						onChange={(event) => {
							setForm({ ...form, email: event.target.value });
						}}
						required
						maxLength={254}
						placeholder="name@example.com"
					/>
				</label>
				<label>
					Số điện thoại (tùy chọn)
					<input
						type="tel"
						value={form.phone}
						onChange={(event) => {
							setForm({ ...form, phone: event.target.value });
						}}
						pattern="[0-9]{4,20}"
						placeholder="Nhập số điện thoại"
					/>
				</label>
				<label>
					Vai trò
					<select
						value={form.role}
						onChange={(event) => {
							setForm({ ...form, role: event.target.value as AccountRole });
						}}
					>
						<option>Quản trị viên</option>
						<option>Kỹ thuật viên</option>
						<option>Người vận hành</option>
					</select>
				</label>
				<div className="c-container--form-actions">
					<button
						type="button"
						className="c-button--secondary"
						disabled={submitting}
						onClick={closeIfIdle}
					>
						Hủy
					</button>
					<button
						type="submit"
						className="c-button--primary"
						disabled={submitting}
					>
						{submitting
							? "Đang lưu..."
							: editingId === null ? "Tạo tài khoản" : "Lưu thay đổi"}
					</button>
				</div>
			</form>
		</Dialog>
	);
}

import type { Account } from "./types";

export function AccountSummary({ accounts }: { accounts: Account[]; }) {
	return (
		<div className="c-summary account-management__summary" aria-label="Tổng quan tài khoản">
			<article className="c-summary__card">
				<span>Tổng tài khoản</span>
				<strong>{accounts.length}</strong>
				<small>Được quản lý trong hệ thống</small>
			</article>
			<article className="c-summary__card">
				<span>Đang hoạt động</span>
				<strong>{accounts.filter((account) => account.status === "Hoạt động").length}</strong>
				<small className="c-summary__positive">Có thể truy cập hệ thống</small>
			</article>
			<article className="c-summary__card">
				<span>Đã khóa</span>
				<strong>{accounts.filter((account) => account.status === "Đã khóa").length}</strong>
				<small className="c-summary__muted">Không thể đăng nhập</small>
			</article>
			<article className="c-summary__card">
				<span>Vai trò quản trị</span>
				<strong>{accounts.filter((account) => account.role === "Quản trị viên").length}</strong>
				<small className="c-summary__muted">Quyền truy cập cao nhất</small>
			</article>
		</div>
	);
}

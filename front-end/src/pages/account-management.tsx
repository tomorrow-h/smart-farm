import { useEffect, useMemo, useState } from "react";
import { services } from "@/api/client";
import { AccountFormDialog } from "@/components/account-management/account-form-dialog";
import { AccountSummary } from "@/components/account-management/account-summary";
import { ConfirmDialog } from "@/components/dialog/confirm-dialog";
import { TableListContent } from "@/components/account-management/table-content";
import { TableListHeading } from "@/components/account-management/table-heading";
import { Pagination } from "@/components/pagination/pagination";
import { getPagination } from "@/lib/pagination";
import type { Account, AccountFilters } from "@/components/account-management/types";
import ServiceState from "@/components/feedback/service-state";
import PagePanel from "@/components/layout/page-panel";
import { useAccMngReload } from "@/hook/account-management";
import { useNotice } from "@/hook/use-notice";
import { useAuth } from "@/hook/auth-context";
import "./account-management.css";
import "@/components/styles/layout/table.css";
import "@/components/styles/container.css";
import "@/components/styles/button.css";
import "@/components/styles/heading.css";
import "@/components/styles/summary.css";
import "@/components/styles/form.css";

const initialFilters: AccountFilters = {
	search: "",
	role: "Tất cả vai trò",
	status: "Tất cả trạng thái",
};

function AccountManagement() {
	function openCreateForm() {
		setEditingAccount(null);
		setFormOpen(true);
	}

	function openEditForm(account: Account) {
		setEditingAccount(account);
		setFormOpen(true);
	}

	async function handleSaved(message: string) {
		setFormOpen(false);
		notice.success(message);

		try {
			await reload();
		} catch (reason) {
			const details = reason instanceof Error ? reason.message : String(reason);
			notice.error(`Đã lưu nhưng không thể làm mới danh sách: ${details}`);
		}
	}

	function openStatusDialog(account: Account) {
		if (!account.id || account.username === signedInUser?.username || account.status === "-") {
			return;
		}

		setStatusTarget(account);
	}

	function closeStatusDialog() {
		if (statusPending) return;

		setStatusTarget(null);
	}

	async function confirmStatusChange() {
		if (!statusTarget?.id || statusPending) return;

		const account = statusTarget;
		if (account.username === signedInUser?.username || account.status === "-") {
			return;
		}

		const nextActive = account.status !== "Hoạt động";
		setStatusPending(true);

		try {
			await services.users.status(account.id, nextActive);

			setAccounts((previous) => previous.map((item) => (
				item.id === account.id
					? { ...item, status: nextActive ? "Hoạt động" : "Đã khóa" }
					: item
			)));
			setStatusTarget(null);
			notice.success(nextActive ? "Đã mở khóa tài khoản." : "Đã tạm khóa tài khoản.");

			try {
				await reload();
			} catch (reason) {
				const details = reason instanceof Error ? reason.message : String(reason);
				notice.error(`Đã cập nhật nhưng không thể làm mới danh sách: ${details}`);
			}
		} catch (reason) {
			notice.error(reason instanceof Error ? reason.message : String(reason));
		} finally {
			setStatusPending(false);
		}
	}

	const { user: signedInUser } = useAuth();
	const notice = useNotice();
	const [accounts, setAccounts] = useState<Account[]>([]);
	const [filters, setFilters] = useState<AccountFilters>(initialFilters);
	const [page, setPage] = useState(1);
	const [pageSize, setPageSize] = useState(10);
	const [formOpen, setFormOpen] = useState(false);
	const [editingAccount, setEditingAccount] = useState<Account | null>(null);
	const [loading, setLoading] = useState(true);
	const [loadError, setLoadError] = useState<unknown>(null);
	const [statusTarget, setStatusTarget] = useState<Account | null>(null);
	const [statusPending, setStatusPending] = useState(false);
	const reload = useAccMngReload(setAccounts);

	const visibleAccounts = useMemo(() => {
		const query = filters.search.trim().toLocaleLowerCase();

		return accounts.filter((account) => {
			const accountText = `${account.name} ${account.username ?? ""} ${account.email} ${account.phone}`;
			const matchesSearch = !query || accountText.toLocaleLowerCase().includes(query);
			const matchesRole = filters.role === "Tất cả vai trò" || account.role === filters.role;
			const matchesStatus = filters.status === "Tất cả trạng thái" || account.status === filters.status;

			return matchesSearch && matchesRole && matchesStatus;
		});
	}, [accounts, filters]);
	const { currentPage } = getPagination(page, pageSize, visibleAccounts.length);
	const pageAccounts = visibleAccounts.slice((currentPage - 1) * pageSize, currentPage * pageSize);
	const updateFilters: typeof setFilters = (next) => {
		setFilters(next);
		setPage(1);
	};

	useEffect(() => {
		let alive = true;

		reload()
			.catch((error) => {
				if (alive) setLoadError(error);
			})
			.finally(() => {
				if (alive) setLoading(false);
			});

		return () => {
			alive = false;
		};
	}, [reload]);

	if (loading) {
		return (
			<PagePanel>
				<ServiceState loading />
			</PagePanel>
		);
	}

	if (loadError) {
		return (
			<PagePanel>
				<ServiceState error={loadError} />
			</PagePanel>
		);
	}

	return (
		<PagePanel>
			<section className="account-management">
				<header className="c-heading">
					<div>
						<p className="c-heading__eyebrow">HỆ THỐNG AGRIPULSE</p>
						<h1>Quản lý tài khoản</h1>
						<p className="c-heading__description">
							Quản lý người dùng, vai trò và quyền truy cập vào hệ thống.
						</p>
					</div>
					<button
						className="c-heading__button c-button--primary"
						type="button"
						onClick={openCreateForm}
					>
						+ Thêm tài khoản
					</button>
				</header>

				<AccountSummary accounts={accounts} />

				<section className="account-management__table-panel">
					<TableListHeading
						filters={filters}
						setFilters={updateFilters}
						visibleCount={visibleAccounts.length}
						totalCount={accounts.length}
					/>
					<div className="account-management__table-container">
						<table className="account-management__table">
							<caption className="account-management__sr-only">Danh sách người dùng trong hệ thống AgriPulse</caption>
							<thead>
								<tr>
									<th className="l-table__data">Người dùng</th>
									<th className="l-table__data">Vai trò</th>
									<th className="l-table__data">Trạng thái</th>
									<th className="l-table__data">Hoạt động gần nhất</th>
									<th className="l-table__data">Thao tác</th>
								</tr>
							</thead>
							<tbody>
								<TableListContent
									accounts={pageAccounts}
									signedInUsername={signedInUser?.username}
									onEdit={openEditForm}
									onChangeStatus={openStatusDialog}
								/>
								{visibleAccounts.length === 0 && (
									<tr>
										<td className="account-management__empty l-table__data" colSpan={5}>
											Không tìm thấy tài khoản phù hợp.
										</td>
									</tr>
								)}
							</tbody>
						</table>
					</div>
					<Pagination page={currentPage} pageSize={pageSize} total={visibleAccounts.length}
						onPageChange={setPage} onPageSizeChange={size => { setPageSize(size); setPage(1); }} />
				</section>

				{statusTarget && (
					<ConfirmDialog
						title={statusTarget.status === "Hoạt động"
							? "Khóa tài khoản?"
							: "Mở khóa tài khoản?"}
						description={(
							<>
								<strong>{statusTarget.name}</strong> sẽ {statusTarget.status === "Hoạt động"
									? "bị khóa tạm thời."
									: "được mở khóa."}
							</>
						)}
						confirmLabel={statusTarget.status === "Hoạt động" ? "Khóa" : "Mở khóa"}
						busyLabel={statusTarget.status === "Hoạt động"
							? "Đang khóa..."
							: "Đang mở khóa..."}
						tone={statusTarget.status === "Hoạt động" ? "danger" : "success"}
						busy={statusPending}
						onCancel={closeStatusDialog}
						onConfirm={confirmStatusChange}
					/>
				)}
				{formOpen && (
					<AccountFormDialog
						key={editingAccount?.id ?? "create"}
						account={editingAccount}
						onClose={() => setFormOpen(false)}
						onSaved={handleSaved}
					/>
				)}
			</section>
		</PagePanel>
	);
}

export default AccountManagement;

import type { Account } from "./types";

type Props = {
	accounts: Account[];
	signedInUsername?: string;
	onEdit: (account: Account) => void;
	onChangeStatus: (account: Account) => void;
};

export function TableListContent({
	accounts,
	signedInUsername,
	onEdit,
	onChangeStatus,
}: Props) {
	return accounts.map((account) => {
		const isCurrentUser = account.username === signedInUsername;
		const isActive = account.status === "Hoạt động";
		const canChangeStatus = Boolean(account.id) && !isCurrentUser && account.status !== "-";

		return (
			<tr key={account.id || account.username || account.email}>
				<td className="l-table__data">
					<div className="account-management__identity">
						<span className="account-management__avatar" aria-hidden="true">
							{account.name.trim().split(/\s+/).at(-1)?.charAt(0)}
						</span>
						<span>
							<strong>{account.name}</strong>
							<small>{account.email}</small>
							{account.phone && <small>{account.phone}</small>}
						</span>
					</div>
				</td>
				<td className="l-table__data">
					<span className="account-management__role">{account.role}</span>
				</td>
				<td className="l-table__data">
					<span className={`account-management__status ${isActive ? "is-active" : "is-locked"}`}>
						<span />
						{account.status}
					</span>
				</td>
				<td className="l-table__data">{account.lastActive}</td>
				<td className="l-table__data">
					<div className="account-management__row-actions">
						<button
							type="button"
							disabled={!account.id}
							onClick={() => onEdit(account)}
						>
							Sửa
						</button>
						<button
							type="button"
							disabled={!canChangeStatus}
							className={isActive ? "is-danger" : "is-enable"}
							title={isCurrentUser ? "Không thể khóa tài khoản đang đăng nhập" : undefined}
							onClick={() => onChangeStatus(account)}
						>
							{isActive ? "Khóa" : "Mở khóa"}
						</button>
					</div>
				</td>
			</tr>
		);
	});
}

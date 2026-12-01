import type { Dispatch, SetStateAction } from "react";
import type { AccountFilters } from "./types";

type Props = {
	filters: AccountFilters;
	setFilters: Dispatch<SetStateAction<AccountFilters>>;
	visibleCount: number;
	totalCount: number;
};

export function TableListHeading({
	filters,
	setFilters,
	visibleCount,
	totalCount,
}: Props) {
	function updateFilter(key: keyof AccountFilters, value: string) {
		setFilters((current) => ({ ...current, [key]: value }));
	}

	return (
		<div className="c-heading">
			<div>
				<h2>Danh sách tài khoản</h2>
				<p>{visibleCount} / {totalCount} tài khoản</p>
			</div>
			<div className="c-container--filter">
				<label>
					<span className="account-management__sr-only">Tìm tài khoản</span>
					<input
						type="search"
						value={filters.search}
						onChange={(event) => updateFilter("search", event.target.value)}
						placeholder="Tìm tên, email, tài khoản..."
					/>
				</label>
				<label>
					<span className="account-management__sr-only">Lọc theo vai trò</span>
					<select value={filters.role} onChange={(event) => updateFilter("role", event.target.value)}>
						<option>Tất cả vai trò</option>
						<option>Quản trị viên</option>
						<option>Kỹ thuật viên</option>
						<option>Người vận hành</option>
					</select>
				</label>
				<label>
					<span className="account-management__sr-only">Lọc theo trạng thái</span>
					<select
						value={filters.status}
						onChange={(event) => updateFilter("status", event.target.value)}
					>
						<option>Tất cả trạng thái</option>
						<option>Hoạt động</option>
						<option>Đã khóa</option>
					</select>
				</label>
				<button className="account-management__reset" type="button"
					disabled={!filters.search && filters.role === "Tất cả vai trò" && filters.status === "Tất cả trạng thái"}
					onClick={() => setFilters({ search: "", role: "Tất cả vai trò", status: "Tất cả trạng thái" })}>Xóa bộ lọc</button>
			</div>
		</div>
	);
}

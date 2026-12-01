export type AccountRole = "Quản trị viên" | "Kỹ thuật viên" | "Người vận hành";
export type AccountStatus = "Hoạt động" | "Đã khóa" | "-";
export type Account = {
	id: string;
	name: string;
	username?: string;
	email: string;
	phone: string;
	role: AccountRole;
	status: AccountStatus;
	lastActive: string;
};
export type AccountForm = Pick<Account, "name" | "email" | "phone" | "role">;

export type AccountFilters = {
	search: string;
	role: string;
	status: string;
};

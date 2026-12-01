import type { User } from "@/api/client";
import type { Account, AccountRole, AccountStatus } from "./types";

const roleLabels: Record<string, AccountRole> = {
	ADMIN: "Quản trị viên",
	FARMER: "Người vận hành",
	IOT: "Kỹ thuật viên",
};

const roleCodes: Record<AccountRole, string> = {
	"Quản trị viên": "ADMIN",
	"Người vận hành": "FARMER",
	"Kỹ thuật viên": "IOT",
};

export function toAccountStatus(isActive: User["active"] | undefined): AccountStatus {
	if (isActive == null) return "-";
	return isActive ? "Hoạt động" : "Đã khóa";
}

export function roleLabel(role: string): AccountRole {
	return roleLabels[role] ?? "Người vận hành";
}

export function roleCode(role: AccountRole): string {
	return roleCodes[role];
}

export function toAccount(user: User): Account {
	return {
		id: user.id ?? "",
		name: user.fullName ?? user.username,
		username: user.username,
		email: user.email ?? "",
		phone: user.phone ?? "",
		role: roleLabel(typeof user.role === "string" ? user.role : user.role?.name ?? "FARMER"),
		status: toAccountStatus(user.active),
		lastActive: user.lastActive ?? "—",
	};
}

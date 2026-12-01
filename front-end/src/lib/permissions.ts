export type Role = "ADMIN" | "IOT" | "FARMER";
export type Permission = "manageAccounts" | "manageDevices" | "controlPower" | "editRules";

const allowedRoles: Record<Permission, Role[]> = {
	manageAccounts: ["ADMIN"],
	manageDevices: ["ADMIN"],
	controlPower: ["ADMIN", "IOT"],
	editRules: ["ADMIN", "FARMER"],
};

export function hasPermission(role: Role | null, permission: Permission): boolean {
	return role !== null && allowedRoles[permission].includes(role);
}

function parseRole(value: unknown): Role | null {
	return value === "ADMIN" || value === "IOT" || value === "FARMER" ? value : null;
}

export function roleFromToken(token: string | null): Role | null {
	if (!token) return null;

	try {
		const payload = token.split(".")[1];
		const encoded = payload.replace(/-/g, "+").replace(/_/g, "/");
		const claims: { role?: unknown } = JSON.parse(atob(encoded));
		return parseRole(claims.role);
	} catch {
		return null;
	}
}

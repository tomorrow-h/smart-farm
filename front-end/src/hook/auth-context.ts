import { createContext, useContext } from "react";
import type { Role } from "@/lib/permissions";

export type AuthUser = {
	username: string;
	role: Role | null;
};

type AuthContextValue = {
	user: AuthUser | null;
	loading: boolean;
	login: (username: string, password: string) => Promise<void>;
	logout: () => Promise<void>;
};

export const AuthContext = createContext<AuthContextValue | null>(null);

export function useAuth() {
	const value = useContext(AuthContext);
	if (!value) throw new Error("useAuth must be used within an AuthProvider");
	return value;
}

import { useCallback, useState, type ReactNode } from "react";
import { services, session } from "@/api/client";
import { AuthContext, type AuthUser } from "./auth-context";
import { roleFromToken } from "@/lib/permissions";

export function AuthProvider({ children }: { children: ReactNode }) {
	const [user, setUser] = useState<AuthUser | null>(() =>
		session.accessToken
			? {
				username: sessionStorage.getItem("smartfarm.username") ?? "",
				role: roleFromToken(session.accessToken),
			}
			: null
	);

	const login = useCallback(async (username: string, password: string) => {
		const tokens = await services.auth.login(username, password);
		session.save(tokens);
		sessionStorage.setItem("smartfarm.username", username);
		setUser({ username, role: roleFromToken(tokens.accessToken) });
	}, []);

	const logout = useCallback(async () => {
		try {
			await services.auth.logout();
		} finally {
			session.clear();
			sessionStorage.removeItem("smartfarm.username");
			setUser(null);
		}
	}, []);

	return (
		<AuthContext.Provider value={{ user, login, logout, loading: false }}>
			{children}
		</AuthContext.Provider>
	);
}

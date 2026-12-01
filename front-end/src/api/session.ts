const ACCESS_KEY = "smartfarm.accessToken";
const REFRESH_KEY = "smartfarm.refreshToken";
const USERNAME_KEY = "smartfamr.username";

export type AuthTokens = {
	accessToken: string;
	refreshToken: string;
};

export function isJwt(value: unknown): value is string {
	return typeof value === "string" && /^[A-Za-z0-9_-]+\.[A-Za-z0-9_-]+\.[A-Za-z0-9_-]+$/.test(value);
}

export const session = {
	get username() {
		return sessionStorage.getItem(USERNAME_KEY);
	},
	get accessToken() {
		return sessionStorage.getItem(ACCESS_KEY);
	},
	get refreshToken() {
		return sessionStorage.getItem(REFRESH_KEY);
	},
	save(tokens: AuthTokens) {
		if (!isJwt(tokens?.accessToken) || typeof tokens.refreshToken !== "string" || !tokens.refreshToken) {
			throw new Error("Login/refresh returned invalid tokens. An access JWT is required.");
		}
		sessionStorage.setItem(ACCESS_KEY, tokens.accessToken);
		sessionStorage.setItem(REFRESH_KEY, tokens.refreshToken);
	},
	clear() {
		sessionStorage.removeItem(ACCESS_KEY);
		sessionStorage.removeItem(REFRESH_KEY);
	},
};

import { isJwt, session, type AuthTokens } from "./session";
import type { ApiResponse } from "./types";

const BASE = import.meta.env.VITE_API_BASE_URL ?? "";

export class ApiError extends Error {
	statusCode: number;

	constructor(statusCode: number, message: string) {
		super(message);
		this.statusCode = statusCode;
		this.name = "ApiError";
	}
}

// The backend rotates refresh tokens. Concurrent requests share one refresh.
let refreshInFlight: Promise<void> | null = null;

async function refreshSession(): Promise<void> {
	if (!refreshInFlight) {
		const refreshToken = session.refreshToken;
		if (!refreshToken) throw new ApiError(401, "No refresh token. Sign in again.");

		const pending = (async () => {
			const tokens = await request<AuthTokens>("/api/auth/refresh-token", {
				method: "POST",
				headers: { "Refresh-Token": refreshToken },
			}, false);

			// Ignore a refresh response if the user changed sessions meanwhile.
			if (session.refreshToken === refreshToken) session.save(tokens);
		})();

		const shared = pending.finally(() => {
			if (refreshInFlight === shared) refreshInFlight = null;
		});
		refreshInFlight = shared;
	}

	return refreshInFlight;
}

// The JWT payload is only a renewal hint; the backend verifies its signature.
function accessTokenExpiresSoon(token: string): boolean {
	try {
		const encoded = token.split(".")[1].replace(/-/g, "+").replace(/_/g, "/");
		const claims: { exp?: unknown } = JSON.parse(atob(encoded));
		return typeof claims.exp === "number" && claims.exp * 1000 <= Date.now() + 30_000;
	} catch {
		return false;
	}
}

export async function request<T>(path: string, init: RequestInit = {}, retry = true): Promise<T> {
	const authRoute = path.startsWith("/api/auth/");
	if (
		retry && !authRoute && session.refreshToken &&
		isJwt(session.accessToken) && accessTokenExpiresSoon(session.accessToken)
	) {
		try {
			await refreshSession();
		} catch {
			throw new ApiError(401, "Session expired. Please sign in again.");
		}
	}

	const headers = new Headers(init.headers);
	if (init.body !== undefined && !headers.has("Content-Type")) {
		headers.set("Content-Type", "application/json");
	}
	const access = session.accessToken;
	if (isJwt(access)) headers.set("Authorization", `Bearer ${access}`);

	let response: Response;
	try {
		response = await fetch(`${BASE}${path}`, { ...init, headers });
	} catch (error) {
		throw new ApiError(0, error instanceof Error ? error.message : "Network request failed");
	}

	// Retry once after refresh, even if the newly minted JWT is identical.
	if (response.status === 401 && retry && !authRoute) {
		if (isJwt(session.accessToken) && session.accessToken !== access) {
			return request<T>(path, init, false);
		}
		if (session.refreshToken) {
			const oldRefresh = session.refreshToken;
			try {
				await refreshSession();
				if (isJwt(session.accessToken)) return request<T>(path, init, false);
			} catch {
				// A single 401 does not always mean the access token has expired.
				if (
					session.refreshToken === oldRefresh &&
					(!isJwt(access) || accessTokenExpiresSoon(access))
				) {
					session.clear();
				}
			}
		}
		throw new ApiError(401, `${(init.method ?? "GET").toUpperCase()} ${path}: HTTP 401. The backend rejected authentication for this endpoint.`);
	}

	// A successful DELETE may return an empty body.
	if (response.status === 204 && response.ok) return undefined as T;
	const body: ApiResponse<T> | null = await response.json().catch(() => null);
	if (response.ok && !body && init.method === "DELETE") return undefined as T;
	if (!response.ok || !body) {
		throw new ApiError(response.status, `${(init.method ?? "GET").toUpperCase()} ${path}: HTTP ${response.status}${body?.message ? ` — ${body.message}` : ""}`);
	}
	if (body.status?.toLowerCase() === "error") {
		throw new ApiError(response.status, `${(init.method ?? "GET").toUpperCase()} ${path}: ${body.message || "API error"}`);
	}
	return body.data;
}

export const api = {
	get: <T>(path: string) => request<T>(path),
	post: <T>(path: string, body: unknown) => request<T>(path, { method: "POST", body: JSON.stringify(body) }),
	put: <T>(path: string, body: unknown) => request<T>(path, { method: "PUT", body: JSON.stringify(body) }),
	patch: <T>(path: string, body: unknown) => request<T>(path, { method: "PATCH", body: JSON.stringify(body) }),
	delete: <T>(path: string) => request<T>(path, { method: "DELETE" }),
};

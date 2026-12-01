export function getRedirectPath(from: unknown): string {
	if (
		typeof from === "string" &&
		from.startsWith("/") &&
		!from.startsWith("//") &&
		from !== "/"
	) {
		return from;
	}

	return "/device-control";
}

import type { Page } from "./types";

export function asList<T>(value: T[] | Page<T> | null | undefined): T[] {
	if (Array.isArray(value)) return value;
	return value?.content ?? value?.items ?? value?.data ?? [];
}

export function generateGardenCode(): string {
	const random = new Uint8Array(5);
	crypto.getRandomValues(random);
	return "G" + Array.from(random, byte => byte.toString(16).padStart(2, "0"))
		.join("").slice(0, 9).toUpperCase();
}

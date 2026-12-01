export function getPagination(page: number, pageSize: number, total: number) {
	const size = Math.max(1, Math.floor(pageSize));
	const count = Math.max(0, Math.floor(total));
	const totalPages = Math.max(1, Math.ceil(count / size));
	const currentPage = Math.max(1, Math.min(Math.floor(page), totalPages));
	const candidates = new Set([1, totalPages, currentPage - 1, currentPage, currentPage + 1]);
	if (currentPage <= 3) { candidates.add(2); candidates.add(3); candidates.add(4); }
	if (currentPage >= totalPages - 2) { candidates.add(totalPages - 1); candidates.add(totalPages - 2); candidates.add(totalPages - 3); }
	const pages: (number | "…")[] = [];
	for (const item of [...candidates].filter(n => n > 0 && n <= totalPages).sort((a, b) => a - b)) {
		const previous = pages.at(-1);
		if (typeof previous === "number" && item - previous === 2) pages.push(previous + 1);
		else if (typeof previous === "number" && item - previous > 2) pages.push("…");
		pages.push(item);
	}
	return { currentPage, totalPages, pages, start: count ? (currentPage - 1) * size + 1 : 0, end: Math.min(currentPage * size, count) };
}

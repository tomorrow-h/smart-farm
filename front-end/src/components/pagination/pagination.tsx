import { getPagination } from "@/lib/pagination";
import "./pagination.css";

type Props = {
	page: number;
	pageSize: number;
	total: number;
	onPageChange: (page: number) => void;
	onPageSizeChange: (size: number) => void;
	disabled?: boolean;
};

export function Pagination({ page, pageSize, total, onPageChange, onPageSizeChange, disabled = false }: Props) {
	const { currentPage, totalPages, start, end, pages } = getPagination(page, pageSize, total);
	return (
		<div className="pagination">
			<p className="pagination__count" aria-live="polite">Hiển thị <strong>{start}–{end}</strong> / <strong>{total}</strong> kết quả</p>
			<label className="pagination__size">Số dòng
				<select value={pageSize} disabled={disabled} onChange={e => onPageSizeChange(Number(e.target.value))}>
					{[10, 20, 50].map(size => <option key={size} value={size}>{size}</option>)}
				</select>
			</label>
			<nav className="pagination__nav" aria-label="Phân trang">
				<button type="button" aria-label="Trang trước" disabled={disabled || currentPage === 1} onClick={() => onPageChange(currentPage - 1)}>‹</button>
				{pages.map((item, index) => item === "…"
					? <span className="pagination__ellipsis" key={`gap-${index}`} aria-hidden="true">…</span>
					: <button type="button" key={item} aria-label={`Trang ${item}`} aria-current={item === currentPage ? "page" : undefined} disabled={disabled} onClick={() => onPageChange(item)}>{item}</button>)}
				<button type="button" aria-label="Trang sau" disabled={disabled || currentPage === totalPages} onClick={() => onPageChange(currentPage + 1)}>›</button>
			</nav>
		</div>
	);
}

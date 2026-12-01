import { useCallback, useEffect, useMemo, useRef, useState, type ReactNode } from "react";
import { NoticeContext, type NoticeActions } from "./notice-context";
import "./global.css";

type NoticeItem = {
	id: number;
	type: "error" | "status";
	message: string;
};

export function NoticeProvider({ children }: { children: ReactNode }) {
	const [items, setItems] = useState<NoticeItem[]>([]);
	const nextId = useRef(0);
	const timers = useRef(new Map<number, number>());

	const show = useCallback((type: NoticeItem["type"], message: string) => {
		if (!message.trim()) return;
		const id = ++nextId.current;
		setItems(current => [...current.slice(-3), { id, type, message }]);
		const timer = window.setTimeout(() => {
			setItems(current => current.filter(item => item.id !== id));
			timers.current.delete(id);
		}, 5000);
		timers.current.set(id, timer);
	}, []);

	const actions = useMemo<NoticeActions>(() => ({
		success: message => show("status", message),
		error: message => show("error", message),
	}), [show]);

	useEffect(() => {
		const pending = timers.current;
		return () => {
			pending.forEach(timer => window.clearTimeout(timer));
			pending.clear();
		};
	}, []);

	return (
		<NoticeContext.Provider value={actions}>
			{children}
			<div className="notice-tab">
				{items.map(item => (
					<div
						key={item.id}
						className={`notice--${item.type}`}
						role={item.type === "error" ? "alert" : "status"}
					>
						{item.message}
					</div>
				))}
			</div>
		</NoticeContext.Provider>
	);
}

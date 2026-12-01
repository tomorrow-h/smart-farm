import { createContext, useContext } from "react";
import type { Alert } from "@/api/client";

export type AlertFeed = {
	alerts: Alert[];
	loading: boolean;
	error: string;
	revision: string;
	unreadCount: number;
	isRead: (id: string) => boolean;
	markRead: (id: string) => void;
	markAllRead: () => void;
};
export const AlertContext = createContext<AlertFeed | null>(null);
export function useAlerts() {
	const feed = useContext(AlertContext);
	if (!feed) throw new Error("AlertProvider is missing");
	return feed;
}

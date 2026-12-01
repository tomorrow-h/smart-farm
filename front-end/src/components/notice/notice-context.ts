import { createContext } from "react";

export type NoticeActions = {
	success: (message: string) => void;
	error: (message: string) => void;
};

export const NoticeContext = createContext<NoticeActions | null>(null);

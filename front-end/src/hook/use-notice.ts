import { useContext } from "react";
import { NoticeContext } from "@/components/notice/notice-context";

export function useNotice() {
	const notice = useContext(NoticeContext);
	if (!notice) throw new Error("NoticeProvider is missing");
	return notice;
}

import type { ReactNode } from "react";
import Header from "@/components/layout/header";
import Sidebar from "@/components/layout/sidebar";
import "./page-panel.css";

function PagePanel({ children }: { children: ReactNode }) {
	return (
		<div className="c-panel">
			<div className="c-panel__sidebar">
				<Sidebar />
			</div>
			<div className="c-panel__header">
				<Header />
			</div>
			<main className="c-panel__content">
				{children}
			</main>
		</div>
	);
}

export default PagePanel;

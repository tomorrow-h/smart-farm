import { useCallback, useEffect, useRef, useState } from "react";
import {
	ApiError,
	asList,
	services,
	type AutomationRule,
	type Device,
	type Threshold,
} from "@/api/client";
import { useNotice } from "@/hook/use-notice";

type LoadSection = "devices" | "thresholds" | "automations";
type LoadIssues = Partial<Record<LoadSection, string>>;

function describeRequestFailure(path: string, reason: unknown): string {
	const status = reason instanceof ApiError ? `HTTP ${reason.statusCode}` : "Request failed";
	const message = reason instanceof Error ? reason.message : String(reason);
	return `${path} — ${status}: ${message}`;
}

export function useLimitConfigData() {
	const notice = useNotice();
	const lastLoadIssue = useRef("");
	const [devices, setDevices] = useState<Device[]>([]);
	const [thresholds, setThresholds] = useState<Threshold[]>([]);
	const [automations, setAutomations] = useState<AutomationRule[]>([]);
	const [loading, setLoading] = useState(true);
	const [loadIssues, setLoadIssues] = useState<LoadIssues>({});
	const [lastUpdated, setLastUpdated] = useState("");

	const reload = useCallback(async () => {
		const [deviceResult, thresholdResult, automationResult] = await Promise.allSettled([
			services.devices.list(),
			services.thresholds.list(),
			services.automationRules.list(),
		]);
		const issues: LoadIssues = {};

		if (deviceResult.status === "fulfilled") {
			setDevices(asList(deviceResult.value));
		} else {
			issues.devices = describeRequestFailure("GET /api/devices", deviceResult.reason);
		}
		if (thresholdResult.status === "fulfilled") {
			setThresholds(asList(thresholdResult.value));
		} else {
			issues.thresholds = describeRequestFailure("GET /api/api/thresholds", thresholdResult.reason);
		}
		if (automationResult.status === "fulfilled") {
			setAutomations(asList(automationResult.value));
		} else {
			issues.automations = describeRequestFailure("GET /api/api/automation-rules", automationResult.reason);
		}

		setLoadIssues(issues);
		const failedSections = Object.keys(issues).join(", ");
		if (failedSections && failedSections !== lastLoadIssue.current) {
			notice.error(`Không tải được dữ liệu: ${failedSections}.`);
		}
		lastLoadIssue.current = failedSections;
		if (deviceResult.status === "fulfilled" ||
			thresholdResult.status === "fulfilled" ||
			automationResult.status === "fulfilled") {
			setLastUpdated(new Date().toLocaleTimeString());
		}
	}, [notice]);

	useEffect(() => {
		let active = true;
		let fetching = false;

		async function refresh() {
			if (fetching) return;
			fetching = true;
			try {
				await reload();
			} finally {
				fetching = false;
				if (active) setLoading(false);
			}
		}

		void refresh();
		const timer = window.setInterval(() => void refresh(), 15000);
		return () => {
			active = false;
			window.clearInterval(timer);
		};
	}, [reload]);

	return {
		devices,
		thresholds,
		automations,
		loading,
		loadIssues,
		lastUpdated,
		reload,
	};
}

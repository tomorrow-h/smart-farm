import { useEffect, useState } from "react";
import { asList, services, type DeviceFeed } from "@/api/client";

type FeedToRemove = {
	deviceId: string;
	feedId: string;
	feedKey: string;
};

export function useDeviceFeeds(deviceId: string | undefined) {
	function requestFeedRemoval(feed: DeviceFeed) {
		if (!deviceId) return;
		setFeedRemoveError("");
		setFeedRemoveSuccess("");
		setFeedToRemove({
			deviceId,
			feedId: feed.id,
			feedKey: feed.feedKey,
		});
	}

	async function confirmFeedRemoval() {
		const target = feedToRemove;
		if (!target || removingFeedId || target.deviceId !== deviceId) return;

		setRemovingFeedId(target.feedId);
		setFeedRemoveError("");
		setFeedRemoveSuccess("");
		try {
			await services.devices.feedRemove(target.deviceId, target.feedId);
			setDeviceFeeds(previous => previous.filter(feed => feed.id !== target.feedId));
			setFeedToRemove(null);
			setFeedRemoveSuccess(`Đã xóa MQTT feed ${target.feedKey}.`);
			setFeedsRefresh(value => value + 1);
		} catch (reason) {
			const detail = reason instanceof Error ? reason.message : String(reason);
			setFeedRemoveError(`Không thể xóa feed ${target.feedKey}: ${detail}`);
		} finally {
			setRemovingFeedId(null);
		}
	}

	const [deviceFeeds, setDeviceFeeds] = useState<DeviceFeed[]>([]);
	const [feedsRefresh, setFeedsRefresh] = useState(0);
	const [feedsForDeviceId, setFeedsForDeviceId] = useState<string | null>(null);
	const [feedError, setFeedError] = useState("");
	const [feedsLoading, setFeedsLoading] = useState(true);
	const [feedToRemove, setFeedToRemove] = useState<FeedToRemove | null>(null);
	const [removingFeedId, setRemovingFeedId] = useState<string | null>(null);
	const [feedRemoveError, setFeedRemoveError] = useState("");
	const [feedRemoveSuccess, setFeedRemoveSuccess] = useState("");

	useEffect(() => {
		setFeedToRemove(null);
		setFeedRemoveError("");
		setFeedRemoveSuccess("");
	}, [deviceId]);

	useEffect(() => {
		if (!deviceId) {
			setFeedsForDeviceId(null);
			setFeedsLoading(false);
			return;
		}

		let active = true;
		setFeedsLoading(true);
		setFeedsForDeviceId(null);
		setDeviceFeeds([]);
		setFeedError("");

		services.devices.feeds(deviceId)
			.then(items => {
				if (!active) return;
				setDeviceFeeds(asList(items).filter(feed => !feed.deviceId || feed.deviceId === deviceId));
				setFeedsForDeviceId(deviceId);
			})
			.catch(reason => {
				if (active) {
					setFeedError(`Không tải được MQTT feeds: ${reason instanceof Error ? reason.message : String(reason)}`);
				}
			})
			.finally(() => {
				if (active) setFeedsLoading(false);
			});

		return () => {
			active = false;
		};
	}, [deviceId, feedsRefresh]);

	return {
		deviceFeeds,
		feedsForDeviceId,
		feedError,
		feedsLoading,
		feedToRemove,
		removingFeedId,
		feedRemoveError,
		feedRemoveSuccess,
		requestFeedRemoval,
		confirmFeedRemoval,
		cancelFeedRemoval: () => setFeedToRemove(null),
		refreshFeeds: () => setFeedsRefresh(value => value + 1),
	};
}

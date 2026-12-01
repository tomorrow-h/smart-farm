import { useEffect, useState, type FormEvent } from "react";
import { useNavigate, useSearchParams } from "react-router-dom";
import { ApiError, asList, services } from "@/api/client";
import { useNotice } from "@/hook/use-notice";
import { useGardenRegistration } from "./use-garden-registration";
import { PENDING_FEED_KEY, readPendingFeed, type PendingFeed } from "@/lib/registration/pending";
import { ensureFeedMapping, findDeviceByCode } from "@/lib/registration/requests";

const emptyDraft: PendingFeed = {
	deviceId: null,
	deviceCode: "",
	deviceName: "",
	selectedGarden: "",
	deviceType: "SENSOR",
	configureFeed: true,
	groupKey: "",
	feedKey: "",
	parameter: "TEMPERATURE",
	direction: "INPUT",
	deviceDetailsEdited: false,
	gardenEdited: false,
	creationPostStarted: false,
};

type FormField = Pick<PendingFeed,
	"deviceName" | "selectedGarden" | "deviceType" |
	"configureFeed" | "groupKey" | "feedKey" | "parameter" | "direction"
>;

function errorMessage(error: unknown): string {
	if (error instanceof ApiError) return `HTTP ${error.statusCode}: ${error.message}`;
	if (error instanceof Error) return error.message;
	return String(error);
}

export function useDeviceRegistration() {
	function updateField<Key extends keyof FormField>(key: Key, value: FormField[Key]) {
		setDraft(current => {
			const next = { ...current, [key]: value };
			if (key === "deviceType") {
				next.direction = value === "SENSOR" ? "INPUT" : "OUTPUT";
				next.parameter = value === "SENSOR" ? "TEMPERATURE" : "POWER";
			}
			if (current.deviceId && key === "deviceName") {
				next.deviceDetailsEdited = true;
			}
			if (current.deviceId && key === "selectedGarden") {
				next.gardenEdited = true;
			}
			return next;
		});
	}

	function startDifferentDevice() {
		setDraft({ ...emptyDraft });
		setReauthRequired(false);
		sessionStorage.removeItem(PENDING_FEED_KEY);
		setSearchParams({}, { replace: true });
	}

	async function resolveDevice(name: string, setStage: (stage: string) => void) {
		const code = name;
		if (draft.creationPostStarted && draft.deviceCode && draft.deviceCode !== code) {
			setStage("checking earlier device registration (GET /api/devices)");
			if (await findDeviceByCode(draft.deviceCode)) {
				throw new Error("A previous registration may have created this device with a different code. Check IoT Management first.");
			}
		}

		setStage("checking device code (GET /api/devices)");
		const existing = await findDeviceByCode(code);
		if (existing) {
			if (!draft.creationPostStarted || draft.deviceCode !== code) {
				throw new Error(`Device code "${code}" is already in use. Choose another device name.`);
			}
			if (existing.name !== name || existing.gardenId !== draft.selectedGarden ||
				existing.deviceType !== draft.deviceType) {
				throw new Error("An existing device with this code does not match the saved registration. Check IoT Management first.");
			}
			const id = existing.id || existing.deviceId;
			if (!id) throw new Error("The existing device response had no ID.");
			setDraft(current => ({ ...current, deviceId: id }));
			return { id, code };
		}

		// Persist the pending attempt before POST; a lost response must not create duplicates.
		setDraft(current => ({ ...current, deviceCode: code, creationPostStarted: true }));
		sessionStorage.setItem(PENDING_FEED_KEY, JSON.stringify({
			...draft,
			deviceId: null,
			deviceCode: code,
			deviceDetailsEdited: false,
			gardenEdited: false,
			creationPostStarted: true,
		} satisfies PendingFeed));
		setStage("creating device (POST /api/devices)");
		const created = await services.devices.create({
			name,
			deviceCode: code,
			deviceType: draft.deviceType,
			gardenId: draft.selectedGarden,
		});
		const id = created.id || created.deviceId;
		if (!id) throw new Error("The backend did not return the created device ID.");
		const serverCode = created.deviceCode || code;
		setDraft(current => ({ ...current, deviceId: id, deviceCode: serverCode }));
		return { id, code: serverCode };
	}

	async function handleDeviceSubmit(event: FormEvent<HTMLFormElement>) {
		event.preventDefault();
		if (saving) return;
		setReauthRequired(false);

		const name = draft.deviceName.trim();
		if ((!draft.deviceId && (!name || !draft.selectedGarden)) || (draft.configureFeed &&
			(!draft.groupKey.trim() || !draft.feedKey.trim() || !draft.parameter.trim()))) {
			notice.error("Complete the required device, garden and MQTT feed fields.");
			return;
		}
		if (!draft.deviceId && name.length > 10) {
			notice.error("Device name must be at most 10 characters because deviceCode must match the name.");
			return;
		}

		let deviceId = draft.deviceId;
		let deviceCode = deviceId ? draft.deviceCode : name;
		let detailsPending = draft.deviceDetailsEdited ?? false;
		let gardenPending = draft.gardenEdited ?? false;
		let stage = "validating registration";
		const setStage = (next: string) => { stage = next; };
		setSaving(true);

		try {
			if (!deviceId) {
				const device = await resolveDevice(name, setStage);
				deviceId = device.id;
				deviceCode = device.code;
			} else {
				if (detailsPending) {
					setStage(`updating device (PUT /api/devices/${deviceId})`);
					await services.devices.update(deviceId, { name });
					detailsPending = false;
					setDraft(current => ({ ...current, deviceDetailsEdited: false }));
				}
				if (gardenPending) {
					setStage(`assigning garden (PATCH /api/devices/${deviceId}/garden)`);
					await services.devices.assignGarden(deviceId, draft.selectedGarden);
					gardenPending = false;
					setDraft(current => ({ ...current, gardenEdited: false }));
				}
			}

			if (draft.configureFeed) await ensureFeedMapping(deviceId, draft, setStage);
			sessionStorage.removeItem(PENDING_FEED_KEY);
			navigate(requestedId
				? `/device-control?device=${encodeURIComponent(requestedId)}`
				: "/iot-management");
		} catch (error) {
			const rejectedCreate = stage === "creating device (POST /api/devices)" &&
				error instanceof ApiError && error.statusCode >= 400 && error.statusCode < 500;
			const saved: PendingFeed = {
				...draft,
				deviceId,
				deviceCode,
				deviceDetailsEdited: detailsPending,
				gardenEdited: gardenPending,
				creationPostStarted: !rejectedCreate && (draft.creationPostStarted ||
					stage === "creating device (POST /api/devices)"),
			};
			setDraft(saved);
			sessionStorage.setItem(PENDING_FEED_KEY, JSON.stringify(saved));

			if (error instanceof ApiError && error.statusCode === 401) {
				setReauthRequired(true);
				notice.error(`HTTP 401 while ${stage}. Sign in again. ${deviceId
					? "The device was already created and will not be recreated on retry."
					: "Device creation was not confirmed; check IoT Management before retrying."}`);
			} else {
				const hint = stage === "creating device (POST /api/devices)" &&
					error instanceof ApiError && [400, 422].includes(error.statusCode)
					? " The request included deviceCode equal to the device name; check for a duplicate code or other validation errors."
					: "";
				notice.error(`${stage}: ${errorMessage(error)}${hint}${!deviceId
					? " If the request timed out, check IoT Management before retrying to avoid duplicates."
					: " The existing device will be reused when you retry."}`);
			}
		} finally {
			setSaving(false);
		}
	}

	const navigate = useNavigate();
	const notice = useNotice();
	const [searchParams, setSearchParams] = useSearchParams();
	const requestedId = searchParams.get("device");
	const [pendingFeed] = useState(() => {
		const saved = readPendingFeed();
		return requestedId && saved?.deviceId !== requestedId ? null : saved;
	});
	const [draft, setDraft] = useState<PendingFeed>(() => ({
		...emptyDraft,
		...pendingFeed,
	}));
	const [reauthRequired, setReauthRequired] = useState(false);
	const [saving, setSaving] = useState(false);
	const [loadingExisting, setLoadingExisting] = useState(Boolean(requestedId && !pendingFeed));
	const {
		gardens,
		newGardenName,
		setNewGardenName,
		creatingGarden,
		loading,
		loadError,
		handleGardenSubmit,
	} = useGardenRegistration(garden => {
		setDraft(current => ({
			...current,
			selectedGarden: garden.id,
			gardenEdited: Boolean(current.deviceId) || current.gardenEdited,
		}));
	});

	useEffect(() => {
		if (!requestedId || pendingFeed) return;
		let active = true;

		services.devices.list(0, 100)
			.then(result => {
				if (!active) return;
				const device = asList(result).find(item =>
					item.id === requestedId || item.deviceId === requestedId);
				if (!device) throw new Error("Device not found. Open its details from IoT Management again.");
				setDraft(current => ({
					...current,
					deviceId: device.id || device.deviceId || null,
					deviceCode: device.deviceCode,
					deviceName: device.name,
					deviceType: device.deviceType,
					selectedGarden: device.gardenId ?? "",
					direction: device.deviceType === "ACTUATOR" ? "OUTPUT" : "INPUT",
					parameter: device.deviceType === "ACTUATOR" ? "POWER" : "TEMPERATURE",
				}));
			})
			.catch(error => {
				if (active) notice.error(`Cannot load existing device: ${String(error)}`);
			})
			.finally(() => {
				if (active) setLoadingExisting(false);
			});

		return () => {
			active = false;
		};
	}, [requestedId, pendingFeed, notice]);

	return {
		draft,
		updateField,
		gardens,
		newGardenName,
		setNewGardenName,
		creatingGarden,
		loading,
		loadError,
		loadingExisting,
		reauthRequired,
		saving,
		handleGardenSubmit,
		handleDeviceSubmit,
		startDifferentDevice,
		signInAgain: () => navigate("/", { state: { from: "/iot-management/register-devices" } }),
	};
}

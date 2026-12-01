import { useEffect, useState, type FormEvent } from "react";
import { ApiError, asList, generateGardenCode, services, type Garden } from "@/api/client";
import { useNotice } from "@/hook/use-notice";
import {
	PENDING_GARDEN_KEY,
	readPendingGarden,
	type PendingGarden,
} from "@/lib/registration/pending";

export function useGardenRegistration(onCreated: (garden: Garden) => void) {
	async function handleGardenSubmit(event: FormEvent<HTMLFormElement>) {
		event.preventDefault();
		setCreatingGarden(true);

		try {
			const name = newGardenName.trim();
			if (!name) throw new Error("Enter a garden name.");

			const pending = readPendingGarden();
			if (pending?.postStarted && pending.name !== name) {
				throw new Error("An earlier garden request may still have succeeded. Retry with the original garden name or check your garden list first.");
			}

			const code = pending?.name === name ? pending.code : generateGardenCode();
			const knownGardens = pending?.postStarted
				? asList(await services.gardens.list())
				: gardens;

			if (pending?.postStarted && knownGardens.some(g => g.code === code && g.name !== name)) {
				throw new Error("The saved garden code belongs to a different garden. Check your gardens before retrying.");
			}

			let garden = pending?.postStarted
				? knownGardens.find(g => g.code === code && g.name === name)
				: undefined;

			if (!garden) {
				// Record the attempt before POST to avoid creating a duplicate on retry.
				sessionStorage.setItem(PENDING_GARDEN_KEY, JSON.stringify({
					name,
					code,
					postStarted: true,
				} satisfies PendingGarden));
				garden = await services.gardens.create({ name, code });
			}

			if (!garden.id) throw new Error("The backend did not return the created garden ID.");
			const createdGarden = garden;
			setGardens(items => items.some(item => item.id === createdGarden.id)
				? items : [...items, createdGarden]);
			onCreated(createdGarden);
			setNewGardenName("");
			sessionStorage.removeItem(PENDING_GARDEN_KEY);
		} catch (error) {
			if (error instanceof ApiError && error.statusCode >= 400 && error.statusCode < 500) {
				sessionStorage.removeItem(PENDING_GARDEN_KEY);
			}
			const detail = error instanceof ApiError
				? `HTTP ${error.statusCode}: ${error.message}`
				: error instanceof Error ? error.message : String(error);
			notice.error(`Could not create garden: ${detail}`);
		} finally {
			setCreatingGarden(false);
		}
	}

	const notice = useNotice();
	const [gardens, setGardens] = useState<Garden[]>([]);
	const [newGardenName, setNewGardenName] = useState("");
	const [creatingGarden, setCreatingGarden] = useState(false);
	const [loading, setLoading] = useState(true);
	const [loadError, setLoadError] = useState<unknown>(null);

	useEffect(() => {
		let active = true;
		services.gardens.list()
			.then(data => {
				if (active) setGardens(asList(data));
			})
			.catch(error => {
				if (active) setLoadError(error);
			})
			.finally(() => {
				if (active) setLoading(false);
			});

		return () => {
			active = false;
		};
	}, []);

	return {
		gardens,
		newGardenName,
		setNewGardenName,
		creatingGarden,
		loading,
		loadError,
		handleGardenSubmit,
	};
}

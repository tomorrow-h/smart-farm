import { useCallback, type Dispatch, type SetStateAction } from "react";
import { services, asList } from "@/api/client";
import { toAccount } from "@/components/account-management/transform";
import type { Account } from "@/components/account-management/types";

export function useAccMngReload(setAccounts: Dispatch<SetStateAction<Account[]>>) {
	return useCallback(async () => {
		// Load the complete inventory so filtering and summary counts include users
		// beyond the API's first page. The UI paginates the filtered inventory.
		const users = [];
		const batchSize = 100;
		for (let page = 0; ; page++) {
			const result = await services.users.list(page, batchSize);
			const batch = asList(result);
			users.push(...batch);
			if (Array.isArray(result) || batch.length === 0) break;
			if (result.totalElements !== undefined ? users.length >= result.totalElements : batch.length < batchSize) break;
		}
		setAccounts(users.map(toAccount));
	}, [setAccounts]);
}

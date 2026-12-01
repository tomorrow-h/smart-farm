import { Link } from "react-router-dom";
import { ApiError } from "@/api/client";
import "./service-state.css";

type Props = {
	error?: unknown;
	title?: string;
	empty?: boolean;
	loading?: boolean;
	onRetry?: () => void;
};

export default function ServiceState({ error, title, empty = false, loading = false, onRetry }: Props) {
	const status = error instanceof ApiError ? error.statusCode : undefined;
	const unauthorized = status === 401 || status === 403;
	const unavailable = status === 0 || (status !== undefined && status >= 500);

	let heading = "Unable to load this page";
	let explanation = "The server rejected this request. You can retry or review the details below.";

	if (loading) {
		heading = "Loading SmartFarm data";
		explanation = "Please wait while the requested data is loaded.";
	} else if (empty) {
		heading = "Nothing to display yet";
		explanation = "There are no records to display here yet.";
	} else if (unauthorized) {
		heading = "Access to this page is unavailable";
		explanation = "Your session may have expired or your account may not have permission.";
	} else if (unavailable) {
		heading = "Cannot connect to SmartFarm server";
		explanation = "The server maybe off. Try again?";
	}

	const detailsError = error instanceof Error ? error.message : "Unexpected errors";

	return (
		<section
			className="service-state"
			role={error ? "alert" : "status"}
			aria-live={error ? "assertive" : "polite"}
		>
			<div className="service-state__panel">
				<div className="service-state__symbol" aria-hidden="true">
					{loading ? "…" : empty ? "–" : "!"}
				</div>
				<p className="service-state__eyebrow">
					SMARTFARM &middot; {loading ? "LOADING" : empty ? "EMPTY" : "SERVICE STATUS"}
				</p>
				<h1>{title ?? heading}</h1>
				<p className="service-state__description">{explanation}</p>
				{Boolean(error) && detailsError && (
					<div className="service-state__detailsError">
						<strong>Details:</strong>
						<code>{detailsError}</code>
					</div>
				)}
				{Boolean(error) && (
					<div className="service-state__actions">
						<button
							type="button"
							onClick={onRetry ?? (() => window.location.reload())}
						>
							Retry connection
						</button>
						{unauthorized && <Link to="/">Go to sign in</Link>}
					</div>
				)}
			</div>
		</section>
	);
}

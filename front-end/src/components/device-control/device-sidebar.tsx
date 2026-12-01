import type { Device as ApiDevice } from "@/api/client";
import { DownIcon, ListIcon } from "./icons";
import { statusLabel, type Device, type DeviceCategory, type DeviceGroup } from "./types";

type Props = {
	categories: Record<DeviceCategory, DeviceGroup>;
	statuses: Map<string, ApiDevice["status"]>;
	expanded: Record<DeviceCategory, boolean>;
	selectedId: string;
	onSelect: (device: Device) => void;
	onToggle: (category: DeviceCategory) => void;
};

export function DeviceSidebar({
	categories,
	statuses,
	expanded,
	selectedId,
	onSelect,
	onToggle,
}: Props) {
	return (
		<aside className="c-control__panel" aria-label="Device categories">
			<p className="c-control__list-heading">DANH SÁCH THIẾT BỊ</p>
			{(Object.keys(categories) as DeviceCategory[]).map(categoryKey => {
				const category = categories[categoryKey];
				const isExpanded = expanded[categoryKey];

				return (
					<section className="c-control__device-container" key={categoryKey}>
						<div className="c-control__category l-area">
							<ListIcon className="c-control__icon" />
							<span className="c-control__category-label">{category.label}</span>
							<span className="c-control__category-count">{category.devices.length}</span>
							<button
								type="button"
								className={`c-control__button--dropdown l-dropdown__button${isExpanded ? " c-control__button--dropdown-expanded" : ""}`}
								aria-label={`${isExpanded ? "Collapse" : "Expand"} ${category.label} devices`}
								aria-expanded={isExpanded}
								onClick={() => onToggle(categoryKey)}
							>
								<DownIcon className="c-control__icon" />
							</button>
						</div>
						{isExpanded && (
							<ul className="c-control__list h-disable-list-style">
								{category.devices.map(device => {
									const isSelected = selectedId === device.id;
									const status = statuses.get(device.id);

									return (
										<li className="c-control__list-entry" key={device.id}>
											<button
												type="button"
												className={`c-control__item${isSelected ? " c-control__item--active" : ""}`}
												aria-current={isSelected ? "true" : undefined}
												onClick={() => onSelect(device)}
											>
												<span
													className={`c-device__status${status === "ONLINE" ? " c-device__status--online" : " c-device__status--offline"}`}
													aria-hidden="true"
												/>
												<span className="l-name-tag">
													<span className="c-device__name">{device.name}</span>
													<span className="c-device__status--long">
														{status ? statusLabel[status] : "—"}
													</span>
												</span>
											</button>
										</li>
									);
								})}
							</ul>
						)}
					</section>
				);
			})}
		</aside>
	);
}

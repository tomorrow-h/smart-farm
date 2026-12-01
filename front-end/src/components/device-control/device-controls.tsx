import type { FormEvent } from "react";
import type { Threshold } from "@/api/client";
import { GearIcon } from "./icons";

type Props = {
	isActuator: boolean;
	isOn: boolean;
	canControl: boolean;
	allowPower: boolean;
	allowThresholdEdit: boolean;
	powerBusy: boolean;
	removing: boolean;
	status: string | undefined;
	feedsLoading: boolean;
	lastCommand: boolean | undefined;
	threshold: Threshold | undefined;
	setpoint: string;
	onPowerChange: () => void;
	onSetpointChange: (value: string) => void;
	onSaveThreshold: (event: FormEvent<HTMLFormElement>) => void;
};

export function DeviceControls({
	isActuator,
	isOn,
	canControl,
	allowPower,
	allowThresholdEdit,
	powerBusy,
	removing,
	status,
	feedsLoading,
	lastCommand,
	threshold,
	setpoint,
	onPowerChange,
	onSetpointChange,
	onSaveThreshold,
}: Props) {
	return (
		<div className="c-control__display">
			<div className="c-display__head">
				<GearIcon className="c-display__icon" />
				<span className="c-display__title">Bảng điều khiển</span>
			</div>
			<div className="c-control__power-row">
				<div className="c-control__power-description">
					<strong>Nguồn thiết bị</strong>
					<small>
						{isActuator && allowPower
							? "Gửi lệnh bật hoặc tắt thiết bị"
							: "Chỉ xem"}
					</small>
				</div>
				{isActuator && allowPower ? (
					<div className={`c-toggle${isOn ? " c-toggle--on" : ""}`}>
						<input
							id="power"
							name="power"
							type="checkbox"
							className="c-toggle__input"
							aria-label="Send device power command"
							checked={isOn}
							onChange={onPowerChange}
							disabled={!canControl || powerBusy || removing}
						/>
					</div>
				) : (
					<span className="c-control__readonly-tag">Chỉ xem</span>
				)}
			</div>
			{isActuator && allowPower && (
				<p className="c-control__power-hint">
					{lastCommand === undefined
						? "Hardware state not confirmed; the switch sends a command."
						: `Last command: ${lastCommand ? "ON" : "OFF"} · Hardware state not confirmed.`}
				</p>
			)}
			{isActuator && allowPower && !canControl && (
				<p className="c-control__inline-note">
					{status === "INACTIVE"
						? "Device is inactive."
						: feedsLoading ? "Checking command feed…" : "Configure one OUTPUT feed to enable control."}
				</p>
			)}
			{threshold && (
				<form className="c-control__threshold-form" onSubmit={onSaveThreshold}>
					<label htmlFor="setpoint">Ngưỡng tối đa</label>
					<div className="c-control__threshold-fields">
						<input
							id="setpoint"
							name="setpoint"
							type="number"
							className="c-display__setpoint"
							min={threshold.minValue}
							step="any"
							inputMode="decimal"
							value={setpoint}
							disabled={!allowThresholdEdit}
							onChange={event => onSetpointChange(event.target.value)}
							aria-describedby="setpoint-help"
						/>
						{allowThresholdEdit && (
							<button type="submit" className="c-display__button c-display__form-submit">
								Lưu
							</button>
						)}
					</div>
					<small id="setpoint-help" className="c-display__setpoint-help">
						Tối thiểu: {threshold.minValue}
					</small>
				</form>
			)}
		</div>
	);
}

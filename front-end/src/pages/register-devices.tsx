import { useDeviceRegistration } from "@/hook/register-devices/use-device-registration";
import ServiceState from "@/components/feedback/service-state";
import "./register-devices.css";

export default function RegisterDevices() {
	const {
		draft,
		updateField,
		gardens,
		reauthRequired,
		saving,
		loading,
		loadingExisting,
		loadError,
		newGardenName,
		setNewGardenName,
		creatingGarden,
		handleGardenSubmit,
		handleDeviceSubmit,
		startDifferentDevice,
		signInAgain,
	} = useDeviceRegistration();

	const {
		deviceName,
		deviceType,
		selectedGarden,
		configureFeed,
		groupKey,
		feedKey,
		parameter,
		direction,
		deviceId: createdDeviceId,
	} = draft;

	if (loading || loadingExisting) return <ServiceState loading />;
	if (loadError) return <ServiceState error={loadError} />;

	return (
		<div className="register-devices">
			<span className="header"> Thêm thiết bị mới vào gateway và cấu hình kết nối </span>
			<form className="register-devices__garden-form" onSubmit={handleGardenSubmit}>
				<strong>Create a garden</strong>
				<input
					aria-label="New garden name"
					placeholder="Garden name"
					required
					maxLength={255}
					value={newGardenName}
					onChange={event => setNewGardenName(event.target.value)}
				/>
				<button type="submit" disabled={creatingGarden}>
					{creatingGarden ? "Creating…" : "Add garden"}
				</button>
				{!gardens.length && <span>No gardens yet. Create one before registering a device.</span>}
			</form>

			{reauthRequired && (
				<button type="button" className="register-devices__reauth-button" onClick={signInAgain}>
					Đăng nhập lại
				</button>
			)}

			<div className="main-display">
				<form id="device-form" onSubmit={handleDeviceSubmit}>
					<fieldset className="device-register">
						<legend> Thông tin thiết bị </legend>
						<div className="device-name">
							<label htmlFor="device-name"> Device name </label>
							<input
								id="device-name"
								name="device-name"
								type="text"
								placeholder="Enter device name here"
								value={deviceName}
								onChange={event => updateField("deviceName", event.target.value)}
								maxLength={createdDeviceId ? 255 : 10}
								required
							/>
							{!createdDeviceId && <small>Maximum 10 characters. Device code is the same as device name.</small>}
						</div>
						<div className="device-type">
							<label htmlFor="device-type"> Device type</label>
							<select
								id="device-type"
								name="device-type"
								value={deviceType}
								onChange={event => updateField("deviceType", event.target.value as "SENSOR" | "ACTUATOR")}
								disabled={Boolean(createdDeviceId)}
								required
							>
								<option value="SENSOR">SENSOR</option>
								<option value="ACTUATOR">ACTUATOR</option>
							</select>
						</div>
						<div className="device-location">
							<label htmlFor="device-location"> Device location </label>
							<select
								id="device-location"
								name="device-location"
								required={!createdDeviceId}
								value={selectedGarden}
								onChange={event => updateField("selectedGarden", event.target.value)}
							>
								<option value="">Select garden</option>
								{gardens.map(garden => (
									<option key={garden.id} value={garden.id}>
										{garden.name}
									</option>
								))}
							</select>
						</div>
					</fieldset>

					<fieldset className="msg-register">
						<legend>Adafruit MQTT feed</legend>
						<label className="register-devices__check">
							<input
								type="checkbox"
								checked={configureFeed}
								onChange={event => updateField("configureFeed", event.target.checked)}
							/>
								Register MQTT feed for this device
						</label>
						{configureFeed && (
							<div className="register-devices__feed-fields">
								<label>
									Group key
									<input
										value={groupKey}
										onChange={event => updateField("groupKey", event.target.value)}
										pattern="[a-zA-Z0-9_\-]+"
										maxLength={100}
										required
										placeholder="e.g. state"
									/>
								</label>
								<label>
									Feed key (full Adafruit key)
									<input
										value={feedKey}
										onChange={event => updateField("feedKey", event.target.value)}
										pattern="[a-zA-Z0-9_.\-]+"
										maxLength={100}
										required
										placeholder="e.g. state.pump-p1"
									/>
								</label>
								<label>
									{deviceType === "ACTUATOR" ? "Command type" : "Parameter"}
									<input
										value={parameter}
										onChange={event => updateField("parameter", event.target.value)}
										maxLength={50}
										required
										placeholder={deviceType === "ACTUATOR" ? "e.g. POWER" : "e.g. TEMPERATURE"}
									/>
								</label>
								<label>
									Direction
									<select
										value={direction}
										onChange={event => updateField("direction", event.target.value as "INPUT" | "OUTPUT")}
									>
										<option value="INPUT">INPUT (measurements)</option>
										<option value="OUTPUT">OUTPUT (commands)</option>
									</select>
								</label>
								<small>These mappings are stored in the database; MQTT topic names are not hardcoded in Java.</small>
							</div>
						)}
					</fieldset>

					<div className="register-devices__actions">
						{createdDeviceId && (
							<button
								type="button"
								className="register-devices__new-device"
								onClick={startDifferentDevice}
								disabled={saving}
							>
								Register another device
							</button>
						)}
						<button
							type="submit"
							className="save"
							form="device-form"
							disabled={saving || (!createdDeviceId && !gardens.length)}
						>
							{saving ? "Saving…" : createdDeviceId ? "Save device and feed" : "Register device"}
						</button>
					</div>
				</form>
			</div>
		</div>
	);
}

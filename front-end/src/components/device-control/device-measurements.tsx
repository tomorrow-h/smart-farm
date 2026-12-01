import type { SensorReading, Threshold } from "@/api/client";
import { PencilIcon } from "./icons";

type Props = {
	isActuator: boolean;
	feedsReady: boolean;
	inputParameters: string[];
	activeReading: SensorReading | null;
	activeParameter: string;
	readingsReady: boolean;
	readingError: string;
	selectedThreshold: Threshold | undefined;
	onParameterChange: (value: string) => void;
};

export function DeviceMeasurements({
	isActuator,
	feedsReady,
	inputParameters,
	activeReading,
	activeParameter,
	readingsReady,
	readingError,
	selectedThreshold,
	onParameterChange,
}: Props) {
	return (
		<div className="c-control__display">
			<div className="c-display__head">
				<PencilIcon className="c-display__icon" />
				<span className="c-display__title">Dữ liệu cảm biến</span>
			</div>
			{isActuator && feedsReady && inputParameters.length === 0 ? (
				<div className="c-control__empty-card">
					<strong>Chưa cấu hình dữ liệu đo</strong>
					<span>Thiết bị này chưa có luồng dữ liệu cảm biến đầu vào.</span>
				</div>
			) : (
				<table className="l-table c-display__content">
					<tbody>
						<tr>
							<th>Giá trị mới nhất</th>
							<td className="c-control__reading-value">
								{activeReading
									? `${activeReading.value} ${activeReading.unit ?? ""}`
									: readingError ? "Không khả dụng" : readingsReady ? "Chưa có dữ liệu" : "Đang tải…"}
							</td>
						</tr>
						{activeParameter && (
							<tr><th>Thông số</th><td>{activeParameter.replaceAll("_", " ")}</td></tr>
						)}
						{inputParameters.length > 1 && (
							<tr>
								<th><label htmlFor="reading-parameter">Chỉ số đo</label></th>
								<td>
									<select
										id="reading-parameter"
										value={activeParameter}
										onChange={event => onParameterChange(event.target.value)}
									>
										{inputParameters.map(parameter => (
											<option key={parameter} value={parameter}>
												{parameter.replaceAll("_", " ")}
											</option>
										))}
									</select>
								</td>
							</tr>
						)}
						{activeReading && (
							<tr>
								<th>Thời điểm đo</th>
								<td>{new Date(activeReading.recordedAt).toLocaleString()}</td>
							</tr>
						)}
						{selectedThreshold && (
							<tr><th>Ngưỡng tối đa</th><td>{selectedThreshold.maxValue}</td></tr>
						)}
					</tbody>
				</table>
			)}
		</div>
	);
}

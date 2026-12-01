import { useMemo } from "react";
import {
	Chart as ChartJS,
	Title,
	CategoryScale,
	LinearScale,
	PointElement,
	LineElement,
	Filler,
	Tooltip,
	Legend,
	type ChartOptions,
	type ScriptableContext,
} from "chart.js";
import { Line } from "react-chartjs-2";
import annotationPlugin from "chartjs-plugin-annotation";

ChartJS.register(Title, CategoryScale, LinearScale, PointElement, LineElement, Filler, Tooltip, Legend, annotationPlugin);

export type DeviceReading = {
	time: string;
	value: number;
};

type Props = {
	device: string;
	dataset: DeviceReading[];
	setpoint?: number | null;
	unit?: string;
};

export default function DeviceChart({ device, dataset, setpoint, unit }: Props) {
	const data = useMemo(() => ({
		labels: dataset.map(reading => reading.time),
		datasets: [{
			label: device,
			data: dataset.map(reading => reading.value),
			borderColor: "#42e6ad",
			borderWidth: 2,
			pointRadius: 4,
			pointBackgroundColor: "#42e6ad",
			tension: 0.15,
			fill: true,
			backgroundColor: (context: ScriptableContext<"line">) => {
				const { ctx, chartArea } = context.chart;
				if (!chartArea) return "rgba(66,230,173,0.15)";

				const gradient = ctx.createLinearGradient(0, chartArea.top, 0, chartArea.bottom);
				gradient.addColorStop(0, "#42e6ad59");
				gradient.addColorStop(1, "#42e6ad03");
				return gradient;
			},
		}],
	}), [dataset, device]);

	const options: ChartOptions<"line"> = {
		responsive: true,
		maintainAspectRatio: false,
		plugins: {
			title: {
				display: true,
				text: `${device}'s readings`,
				color: "#aab4c5",
				font: { size: 16, weight: "bold" },
				padding: { top: 8, bottom: 16 },
			},
			legend: { display: false },
			annotation: {
				annotations: {
					setpoint: {
						display: setpoint !== null && setpoint !== undefined && Number.isFinite(setpoint),
						type: "line",
						yMin: setpoint ?? 0,
						yMax: setpoint ?? 0,
						borderColor: "#f59e0b",
						borderWidth: 1.5,
						borderDash: [5, 4],
						label: {
							display: true,
							content: `Setpoint: ${setpoint ?? "—"}`,
							position: "end",
							backgroundColor: "#252a35",
							color: "#f59e0b",
						},
					},
				},
			},
		},
		scales: {
			x: {
				grid: { display: false },
				ticks: { color: "#aab4c5" },
			},
			y: {
				min: dataset.length ? Math.min(...dataset.map(reading => reading.value)) - 10 : 0,
				max: dataset.length ? Math.max(...dataset.map(reading => reading.value)) + 10 : 100,
				grid: { display: false },
				ticks: {
					color: "#aab4c5",
					callback: value => `${value}${unit ? ` ${unit}` : ""}`,
				},
			},
		},
	};

	return (
		<div className="c-control__chart">
			<Line data={data} options={options} />
		</div>
	);
}

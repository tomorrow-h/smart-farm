import { useMemo, useState } from "react";
import { Link } from "react-router-dom";
import type { Device } from "@/api/client";
import { Pagination } from "@/components/pagination/pagination";
import { getPagination } from "@/lib/pagination";

const statuses: Record<string, string> = { ONLINE: "Đang kết nối", OFFLINE: "Mất kết nối", ERROR: "Lỗi thiết bị", INACTIVE: "Ngừng hoạt động" };
export function DeviceList({ devices }: { devices: Device[] }) {
 const [query, setQuery] = useState("");
 const [status, setStatus] = useState("");
 const [page, setPage] = useState(1);
 const [pageSize, setPageSize] = useState(10);
 const filtered = useMemo(() => devices.filter(device =>
  (!status || device.status === status) && `${device.name} ${device.deviceCode} ${device.gardenName ?? ""}`.toLocaleLowerCase().includes(query.trim().toLocaleLowerCase())
 ), [devices, query, status]);
 const { currentPage } = getPagination(page, pageSize, filtered.length);
 const visible = filtered.slice((currentPage - 1) * pageSize, currentPage * pageSize);
 return (
  <section className="report-table" aria-labelledby="device-list-title">
   <div className="report-header">
    <div><h2 id="device-list-title">Danh sách thiết bị</h2><p className="nr-devices">{filtered.length} / {devices.length} thiết bị</p></div>
    <div className="iot-filters">
     <label><span className="dashboard-sr-only">Tìm thiết bị</span><input type="search" value={query} placeholder="Tìm tên, mã thiết bị, khu vườn..." onChange={e => { setQuery(e.target.value); setPage(1); }} /></label>
     <label><span className="dashboard-sr-only">Trạng thái kết nối</span><select value={status} onChange={e => { setStatus(e.target.value); setPage(1); }}><option value="">Tất cả trạng thái</option>{Object.entries(statuses).map(([key, text]) => <option key={key} value={key}>{text}</option>)}</select></label>
    </div>
   </div>
   <div className="iot-table-scroll">
    <table className="iot-table">
     <caption className="dashboard-sr-only">Các thiết bị đã đăng ký trong hệ thống</caption>
     <thead><tr><th scope="col">Thiết bị</th><th scope="col">Loại</th><th scope="col">Khu vườn</th><th scope="col">Trạng thái</th><th scope="col">Tín hiệu gần nhất</th><th scope="col">Thao tác</th></tr></thead>
     <tbody>{visible.map(device => (
      <tr key={device.id || device.deviceId}>
       <td><div className="iot-device"><span className={`iot-device__icon ${device.deviceType === "ACTUATOR" ? "is-actuator" : ""}`} aria-hidden="true">{device.deviceType === "SENSOR" ? "◉" : "⌘"}</span><div><strong>{device.name}</strong><small>{device.deviceCode}</small></div></div></td>
       <td><span className="iot-type">{device.deviceType === "SENSOR" ? "Cảm biến" : "Điều khiển"}</span></td>
       <td>{device.gardenName ?? device.gardenId ?? "Chưa phân vườn"}</td>
       <td><span className={`iot-status iot-status--${device.status.toLowerCase()}`}><i aria-hidden="true" />{statuses[device.status] ?? device.status}</span></td>
       <td>{device.lastSeenAt ? new Date(device.lastSeenAt).toLocaleString("vi-VN") : "Chưa nhận tín hiệu"}</td>
       <td><Link className="iot-detail" to={`/device-control?device=${encodeURIComponent(device.id || device.deviceId || device.deviceCode)}`}>Chi tiết ↗</Link></td>
      </tr>
     ))}{visible.length === 0 && <tr><td colSpan={6} className="iot-mngment__empty">{devices.length ? "Không tìm thấy thiết bị phù hợp." : "Chưa có thiết bị. Đăng ký thiết bị để bắt đầu giám sát."}</td></tr>}</tbody>
    </table>
   </div>
   <Pagination page={currentPage} pageSize={pageSize} total={filtered.length} onPageChange={setPage} onPageSizeChange={size => { setPageSize(size); setPage(1); }} />
  </section>
 );
}

import { lazy, Suspense, type ReactNode } from "react";
import { Routes, Route, Navigate, Outlet, useLocation } from "react-router-dom";
import { useAuth } from "@/hook/auth-context";
import PagePanel from "@/components/layout/page-panel";
import ServiceState from "@/components/feedback/service-state";
import { hasPermission, type Permission } from "@/lib/permissions";

const LoginPage = lazy(() => import("@/pages/login"));
const WatchHistory = lazy(() => import("@/pages/watch-history"));
const Alerts = lazy(() => import("@/pages/alerts"));
const AlertDetail = lazy(() => import("@/pages/alert-detail"));
const LimitConfig = lazy(() => import("@/pages/limit-config"));
const DeviceControl = lazy(() => import("@/pages/device-control"));
const DeviceSchedules = lazy(() => import("@/pages/device-schedules"));
const IoTManagement = lazy(() => import("@/pages/iot-mngment"));
const RegisterDevices = lazy(() => import("@/pages/register-devices"));
const AccountManagement = lazy(() => import("@/pages/account-management"));

function RequireAuth({ children }: { children: ReactNode }) {
	const { user } = useAuth();
	const location = useLocation();

	return user
		? <>{children}</>
		: <Navigate to="/" replace state={{ from: location.pathname }} />;
}

function RequirePermission({ permission, children }: { permission: Permission; children: ReactNode }) {
	const { user } = useAuth();

	return hasPermission(user?.role ?? null, permission)
		? <>{children}</>
		: <Navigate to="/watch-history" replace />;
}

function AppRoutes() {
	return (
		<Suspense fallback={<ServiceState loading />}>
			<Routes>
				<Route path="/" element={<LoginPage />} />
				<Route path="/register" element={<LoginPage />} />
				<Route
					element={
						<RequireAuth>
							<PagePanel>
								<Outlet />
							</PagePanel>
						</RequireAuth>
					}
				>
					<Route path="/watch-history" element={<WatchHistory />} />
					<Route path="/alerts" element={<Alerts />} />
					<Route path="/alerts/:alertId" element={<AlertDetail />} />
					<Route
						path="/limit-config"
						element={
							<RequirePermission permission="editRules">
								<LimitConfig />
							</RequirePermission>
						}
					/>
					<Route path="/device-control" element={<DeviceControl />} />
					<Route path="/device-schedules" element={<DeviceSchedules />} />
					<Route path="/iot-management" element={<IoTManagement />} />
					<Route
						path="/iot-management/register-devices"
						element={
							<RequirePermission permission="manageDevices">
								<RegisterDevices />
							</RequirePermission>
						}
					/>
				</Route>
				<Route
					path="/acc-mngmnt"
					element={
						<RequireAuth>
							<RequirePermission permission="manageAccounts">
								<AccountManagement />
							</RequirePermission>
						</RequireAuth>
					}
				/>
				<Route path="*" element={<ServiceState empty title="Page not found" />} />
			</Routes>
		</Suspense>
	);
}

export default AppRoutes;
